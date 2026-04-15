package cn.zhijiaoqiao.cppt.ai;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.material.MaterialTextDto;
import cn.zhijiaoqiao.cppt.material.MaterialTextService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 阶段 A/B：AI 题目生成服务。
 *
 * 关键约束：
 * - 返回结构必须与前端题库预览页兼容（questions[] 直接可渲染）
 * - 输出必须通过后端强校验；否则不返回草稿（避免“看起来生成了但入不了库”）
 * - 不在该服务中直接写入题库；入库由前端确认后调用 /api/questions/upsert 完成
 */
@Service
@RequiredArgsConstructor
public class AiQuestionService {
  private final AiProperties props;
  private final AiProvider provider;
  private final ObjectMapper objectMapper;
  private final MaterialTextService materialTextService;

  public ObjectNode generateDraft(JsonNode req) {
    ensureEnabled();
    ObjectNode cfg = req != null && req.isObject() ? (ObjectNode) req : objectMapper.createObjectNode();
    ArrayNode slots = cfg.has("slots") && cfg.get("slots").isArray() ? (ArrayNode) cfg.get("slots") : null;
    int total = slots != null ? slots.size() : cfg.path("count").asInt(5);
    if (total <= 0) total = 5;
    if (slots != null && total > 50) throw new BusinessException(40095, "slots 数量过大（最多 50）");
    if (slots == null && total > 50) total = 50;

    List<String> materialRefIds = new ArrayList<>();
    if (slots != null) {
      for (JsonNode s : slots) {
        if (s == null || !s.isObject()) continue;
        String src = s.path("source").asText("");
        String refId = s.path("materialRefId").asText("");
        if (refId.trim().isEmpty()) continue;
        if ("material".equals(src) || "upload".equals(src)) materialRefIds.add(refId.trim());
      }
    } else {
      if (cfg.has("materialRefIds") && cfg.get("materialRefIds").isArray()) {
        for (JsonNode x : cfg.get("materialRefIds")) {
          String v = x == null ? "" : x.asText("");
          if (!v.trim().isEmpty()) materialRefIds.add(v.trim());
        }
      }
    }
    materialRefIds = dedupe(materialRefIds);
    List<MaterialTextDto> materialTexts = materialRefIds.isEmpty()
        ? new ArrayList<>()
        : materialTextService.resolveText(materialRefIds);
    ObjectNode materialTextById = objectMapper.createObjectNode();
    for (MaterialTextDto t : materialTexts) {
      if (t == null) continue;
      String id = String.valueOf(t.getRefId() == null ? "" : t.getRefId()).trim();
      if (id.isEmpty()) continue;
      ObjectNode node = objectMapper.createObjectNode();
      node.put("status", String.valueOf(t.getStatus() == null ? "" : t.getStatus()));
      node.put("summary", String.valueOf(t.getSummary() == null ? "" : t.getSummary()));
      ArrayNode ex = objectMapper.createArrayNode();
      if (t.getExcerpts() != null) t.getExcerpts().forEach(x -> ex.add(String.valueOf(x == null ? "" : x)));
      node.set("excerpts", ex);
      materialTextById.set(id, node);
    }

    String systemPrompt = buildSystemPrompt();
    String userPrompt = slots != null
        ? buildUserPromptBySlots(cfg, slots, materialTextById)
        : buildUserPrompt(cfg, total, materialTexts);

    String raw = callWithRetries(systemPrompt, userPrompt);
    ObjectNode draft = parseDraftJson(raw);
    ArrayNode questions = ensureQuestionsArray(draft);
    validateQuestionsBasic(questions);
    if (slots != null) validateQuestionsAgainstSlots(questions, slots);
    else validateQuestionsAgainstConfig(questions, cfg);

    ObjectNode out = objectMapper.createObjectNode();
    out.put("batchId", "ai-" + System.currentTimeMillis());
    out.set("questions", questions);
    ArrayNode skipped = objectMapper.createArrayNode();
    for (MaterialTextDto t : materialTexts) {
      if (t == null) continue;
      if (!"ok".equalsIgnoreCase(String.valueOf(t.getStatus()))) skipped.add(t.getRefId());
    }
    out.set("skippedMaterialRefIds", skipped);
    return out;
  }

  private void ensureEnabled() {
    if (props == null || !props.isEnabled()) throw new BusinessException(50070, "AI 未开启");
  }

  private String callWithRetries(String sys, String usr) {
    int max = props.getMaxRetries() <= 0 ? 1 : props.getMaxRetries();
    BusinessException last = null;
    for (int i = 0; i <= max; i++) {
      try {
        return provider.chatToJson(sys, usr);
      } catch (BusinessException e) {
        last = e;
      }
    }
    throw last == null ? new BusinessException(50089, "AI 生成失败") : last;
  }

  private ObjectNode parseDraftJson(String raw) {
    String txt = String.valueOf(raw == null ? "" : raw).trim();
    // 模型可能包裹 ```json ...```，这里做一次容错剥离
    if (txt.startsWith("```")) {
      int a = txt.indexOf('{');
      int b = txt.lastIndexOf('}');
      if (a >= 0 && b > a) txt = txt.substring(a, b + 1);
    }
    try {
      JsonNode node = objectMapper.readTree(txt);
      if (node != null && node.isObject()) return (ObjectNode) node;
    } catch (Exception e) {
      throw new BusinessException(50084, "AI 输出不是合法 JSON");
    }
    throw new BusinessException(50085, "AI 输出结构错误");
  }

  private ArrayNode ensureQuestionsArray(ObjectNode draft) {
    JsonNode qs = draft.get("questions");
    if (qs == null || !qs.isArray()) throw new BusinessException(50086, "AI 输出缺少 questions[]");
    return (ArrayNode) qs;
  }

  private void validateQuestionsBasic(ArrayNode questions) {
    if (questions == null || questions.size() == 0) throw new BusinessException(50087, "AI 未生成任何题目");
    for (JsonNode q : questions) {
      String type = q.path("type").asText("");
      String diff = q.path("difficulty").asText("");
      if (!isValidDifficulty(diff)) throw new BusinessException(50088, "难度不合法：" + diff);
      if (!isValidType(type)) throw new BusinessException(50088, "题型不合法：" + type);

      // 规则对齐需求文档 5.1.1.3（最小必填/校验）
      if (type.equals("single")) {
        if (!q.has("options") || !q.get("options").isArray() || q.get("options").size() < 2) {
          throw new BusinessException(50088, "单选题选项至少 2 个");
        }
        if (!q.has("answer") || !q.get("answer").isArray() || q.get("answer").size() != 1) {
          throw new BusinessException(50088, "单选题必须且只能 1 个答案");
        }
      }
      if (type.equals("multi")) {
        if (!q.has("options") || !q.get("options").isArray() || q.get("options").size() < 2) {
          throw new BusinessException(50088, "多选题选项至少 2 个");
        }
        if (!q.has("answer") || !q.get("answer").isArray() || q.get("answer").size() < 1) {
          throw new BusinessException(50088, "多选题必须选择 ≥1 个答案");
        }
      }
      if (type.equals("judge")) {
        if (!q.has("answer") || !q.get("answer").isBoolean()) {
          throw new BusinessException(50088, "判断题答案必须为 boolean");
        }
      }
      if (type.equals("blank")) {
        if (!q.has("blankItems") || !q.get("blankItems").isArray() || q.get("blankItems").size() < 1) {
          throw new BusinessException(50088, "填空题至少 1 空");
        }
      }
      if (type.equals("essay")) {
        String ref = q.path("essayRefAnswer").asText("");
        String rubric = q.path("rubric").asText("");
        if (ref.trim().isEmpty() && rubric.trim().isEmpty()) {
          throw new BusinessException(50088, "问答题参考答案或要点建议至少 1 项");
        }
      }
      if (type.equals("material")) {
        throw new BusinessException(50088, "阶段 A/B 暂不支持材料题生成");
      }
    }
  }

  private void validateQuestionsAgainstConfig(ArrayNode questions, ObjectNode cfg) {
    boolean byAbility = cfg.path("byAbility").asBoolean(false);
    if (!byAbility) return;
    for (JsonNode q : questions) {
      String type = q.path("type").asText("");
      int tagCount = q.has("tags") && q.get("tags").isArray() ? q.get("tags").size() : 0;
      if (!"essay".equals(type)) {
        if (tagCount != 1) throw new BusinessException(50088, "客观题必须关联 1 个能力点");
      } else {
        if (tagCount < 1 || tagCount > 3) throw new BusinessException(50088, "问答题必须关联 1-3 个能力点");
      }
    }
  }

  private void validateQuestionsAgainstSlots(ArrayNode questions, ArrayNode slots) {
    if (slots == null) return;
    if (questions.size() != slots.size()) throw new BusinessException(50088, "AI 输出题目数量与计划不一致");
    for (int i = 0; i < slots.size(); i++) {
      JsonNode s = slots.get(i);
      JsonNode q = questions.get(i);
      if (s == null || !s.isObject() || q == null || !q.isObject()) throw new BusinessException(50088, "AI 输出结构错误");
      String wantType = s.path("type").asText("");
      String wantDiff = s.path("difficulty").asText("");
      String gotType = q.path("type").asText("");
      String gotDiff = q.path("difficulty").asText("");
      if (!wantType.isEmpty() && !wantType.equals(gotType)) throw new BusinessException(50088, "题型不匹配：第" + (i + 1) + "题");
      if (!wantDiff.isEmpty() && !wantDiff.equals(gotDiff)) throw new BusinessException(50088, "难度不匹配：第" + (i + 1) + "题");

      String src = s.path("source").asText("");
      if ("ability".equals(src)) {
        List<String> must = new ArrayList<>();
        if (s.has("abilityIds") && s.get("abilityIds").isArray()) {
          for (JsonNode id : s.get("abilityIds")) {
            String v = id == null ? "" : id.asText("");
            if (!v.trim().isEmpty()) must.add(v.trim());
          }
        }
        int tagCount = q.has("tags") && q.get("tags").isArray() ? q.get("tags").size() : 0;
        if (!"essay".equals(gotType)) {
          if (tagCount != 1) throw new BusinessException(50088, "客观题必须关联 1 个能力点：第" + (i + 1) + "题");
        } else {
          if (tagCount < 1 || tagCount > 3) throw new BusinessException(50088, "问答题必须关联 1-3 个能力点：第" + (i + 1) + "题");
        }
        if (!must.isEmpty() && q.has("tags") && q.get("tags").isArray()) {
          Set<String> got = new HashSet<>();
          for (JsonNode t : q.get("tags")) {
            String id = t == null ? "" : t.path("id").asText("");
            if (!id.trim().isEmpty()) got.add(id.trim());
          }
          for (String mid : must) {
            if (!got.contains(mid)) throw new BusinessException(50088, "能力点不匹配：第" + (i + 1) + "题");
          }
        }
      }
    }
  }

  private boolean isValidType(String t) {
    return "single".equals(t) || "multi".equals(t) || "judge".equals(t) || "blank".equals(t) || "essay".equals(t) || "material".equals(t);
  }

  private boolean isValidDifficulty(String d) {
    return "easy".equals(d) || "medium".equals(d) || "hard".equals(d) || "veryhard".equals(d);
  }

  private String buildSystemPrompt() {
    return ""
        + "你是一个“题库出题助手”。\n"
        + "你必须严格输出 JSON，不要输出 Markdown、不要输出解释文字。\n"
        + "JSON 根对象格式：{ \"questions\": [ ... ] }\n"
        + "每个 question 必须包含字段：\n"
        + "- type: single|multi|judge|blank|essay\n"
        + "- difficulty: easy|medium|hard|veryhard\n"
        + "- content: 纯文本题干（用于列表预览）\n"
        + "- fullContent: 富文本/HTML 题干（可与 content 相同）\n"
        + "- title: 题干摘要（<=20 字）\n"
        + "- tags: 能力点数组（按能力点出题时必须提供；元素包含 id/name/status）\n"
        + "- materials: 素材数组（可为空）\n"
        + "单选/多选必须包含 options[] 与 answer[]。\n"
        + "判断必须包含 answer(boolean)。\n"
        + "填空必须包含 blankItems[]（每个元素至少 answers[]）。\n"
        + "问答必须包含 essayRefAnswer 或 rubric。\n";
  }

  private String buildUserPrompt(ObjectNode cfg, int total, List<MaterialTextDto> materials) {
    StringBuilder sb = new StringBuilder();
    sb.append("请生成 ").append(total).append(" 道题。\n");
    sb.append("生成要求：\n");
    sb.append("- 不要生成材料题(material)。\n");
    sb.append("- 题干清晰、选项互斥、答案唯一（单选）。\n");
    sb.append("- difficulty 使用 easy/medium/hard/veryhard。\n");
    sb.append("- tags 在 byAbility=true 时必须按规则填写。\n");

    boolean byAbility = cfg.path("byAbility").asBoolean(false);
    if (byAbility) {
      sb.append("byAbility=true：客观题 tags=1，问答题 tags=1~3。\n");
      if (cfg.has("abilities") && cfg.get("abilities").isArray()) {
        sb.append("可选能力点列表：").append(cfg.get("abilities").toString()).append("\n");
      }
    }

    if (materials != null && !materials.isEmpty()) {
      sb.append("出题依据（素材摘要/片段，解析失败的素材已跳过）：\n");
      for (MaterialTextDto t : materials) {
        if (t == null) continue;
        if (!"ok".equalsIgnoreCase(String.valueOf(t.getStatus()))) continue;
        sb.append("【素材 ").append(t.getRefId()).append("】\n");
        if (t.getSummary() != null && !t.getSummary().trim().isEmpty()) {
          sb.append("摘要：").append(t.getSummary()).append("\n");
        }
        if (t.getExcerpts() != null) {
          int i = 1;
          for (String ex : t.getExcerpts()) {
            if (ex == null || ex.trim().isEmpty()) continue;
            sb.append("片段").append(i++).append("：").append(ex).append("\n");
            if (i > 3) break;
          }
        }
      }
    }

    // 输出控制：避免重复题干
    sb.append("要求题目之间不重复。\n");
    return sb.toString();
  }

  private String buildUserPromptBySlots(ObjectNode cfg, ArrayNode slots, ObjectNode materialTextById) {
    StringBuilder sb = new StringBuilder();
    sb.append("你将收到一个出题计划 slots（按顺序）。你必须严格按 slots 顺序输出 questions，数量与 slots 完全一致。\n");
    sb.append("规则：每一题的 type 与 difficulty 必须与对应 slot 完全一致。\n");
    sb.append("source=ability 时：必须输出 tags，并包含 slot.abilityIds 指定的能力点 id（客观题 1 个，问答题 1-3 个）。\n");
    sb.append("source=material 时：请结合 slot.materialRefId 对应的素材摘要/片段出题。\n");
    sb.append("source=upload 时：按上传材料出题（若无具体内容，也需按 type/difficulty 生成）。\n");
    sb.append("slots：").append(slots.toString()).append("\n");
    if (materialTextById != null && materialTextById.size() > 0) {
      sb.append("素材内容（按 refId 映射，status!=ok 的可忽略）：").append(materialTextById.toString()).append("\n");
    }
    sb.append("再次强调：只输出 JSON，根对象 {\"questions\":[...] }。\n");
    return sb.toString();
  }

  private List<String> dedupe(List<String> xs) {
    List<String> out = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (String x : xs) {
      String v = String.valueOf(x == null ? "" : x).trim();
      if (v.isEmpty()) continue;
      if (seen.add(v)) out.add(v);
    }
    return out;
  }
}
