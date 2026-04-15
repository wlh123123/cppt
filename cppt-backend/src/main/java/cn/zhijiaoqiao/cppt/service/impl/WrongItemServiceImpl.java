package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.WrongItemEntity;
import cn.zhijiaoqiao.cppt.mapper.WrongItemMapper;
import cn.zhijiaoqiao.cppt.service.WrongItemService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WrongItemServiceImpl implements WrongItemService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private final WrongItemMapper mapper;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional
  public void refreshByAttempt(String assessmentId, String userId, Long attemptId, JsonNode markingPaper, JsonNode responses, JsonNode markingScores) {
    String aid = String.valueOf(assessmentId == null ? "" : assessmentId).trim();
    String uid = String.valueOf(userId == null ? "" : userId).trim();
    if (aid.isEmpty() || uid.isEmpty() || attemptId == null) return;
    if (markingPaper == null || !markingPaper.has("questions")) return;

    mapper.delete(Wrappers.lambdaQuery(WrongItemEntity.class)
        .eq(WrongItemEntity::getAttemptId, attemptId));

    ObjectNode respMap = toRespMap(responses);
    ObjectNode msMap = (markingScores != null && markingScores.isObject()) ? (ObjectNode) markingScores : objectMapper.createObjectNode();

    JsonNode questions = markingPaper.get("questions");
    if (questions == null || !questions.isArray()) return;

    List<WrongItemEntity> rows = new ArrayList<>();
    LocalDateTime now = LocalDateTime.now();
    for (JsonNode q : questions) {
      if (q == null) continue;
      String qid = q.path("id").asText("");
      if (qid.trim().isEmpty()) continue;
      BigDecimal max = bd(q.path("score").asText("0"));
      if (max.compareTo(BigDecimal.ZERO) <= 0) continue;
      String type = q.path("type").asText("");
      BigDecimal earned = BigDecimal.ZERO;
      if (isObjective(type)) {
        JsonNode gotNode = respMap.get(qid);
        if (gotNode != null && !gotNode.isNull()) {
          String got = gotNode.isTextual() ? gotNode.asText() : gotNode.toString();
          earned = scoreObjective(q, got, max);
        }
      } else {
        JsonNode s = msMap.get(qid);
        if (s != null && !s.isNull()) {
          earned = bd(s.asText("0"));
        }
        if (earned.compareTo(BigDecimal.ZERO) < 0) earned = BigDecimal.ZERO;
        if (earned.compareTo(max) > 0) earned = max;
      }
      if (earned.compareTo(max) >= 0) continue;

      WrongItemEntity e = new WrongItemEntity();
      e.setUserId(uid);
      e.setAssessmentId(aid);
      e.setAttemptId(attemptId);
      e.setQuestionId(qid);
      e.setQuestionType(type);
      e.setTitle(pickTitle(q));
      e.setAbilityId(pickAbilityId(q));
      e.setDim(q.path("dim").asText(null));
      e.setMaxScore(max.setScale(2, RoundingMode.HALF_UP));
      e.setEarnedScore(earned.setScale(2, RoundingMode.HALF_UP));
      e.setCreatedAt(now);
      e.setUpdatedAt(now);
      rows.add(e);
    }
    for (WrongItemEntity e : rows) mapper.insert(e);
  }

  @Override
  public List<JsonNode> listByUser(String userId, String q, String type, String assessmentId, Long attemptId) {
    String uid = String.valueOf(userId == null ? "" : userId).trim();
    if (uid.isEmpty()) return Collections.emptyList();
    String kw = q == null ? "" : q.trim();
    String t = type == null ? "" : type.trim().toLowerCase();
    String aid = assessmentId == null ? "" : assessmentId.trim();
    List<WrongItemEntity> list = mapper.selectList(Wrappers.lambdaQuery(WrongItemEntity.class)
        .eq(WrongItemEntity::getUserId, uid)
        .eq(!aid.isEmpty(), WrongItemEntity::getAssessmentId, aid)
        .eq(attemptId != null, WrongItemEntity::getAttemptId, attemptId)
        .like(!kw.isEmpty(), WrongItemEntity::getTitle, kw)
        .eq(!t.isEmpty() && !"all".equals(t), WrongItemEntity::getQuestionType, t)
        .orderByDesc(WrongItemEntity::getUpdatedAt));
    List<JsonNode> out = new ArrayList<>();
    for (WrongItemEntity e : list) out.add(toDto(e));
    return out;
  }

  private JsonNode toDto(WrongItemEntity e) {
    ObjectNode o = objectMapper.createObjectNode();
    o.put("id", e.getId());
    o.put("userId", e.getUserId());
    o.put("assessmentId", e.getAssessmentId());
    o.put("attemptId", e.getAttemptId());
    o.put("questionId", e.getQuestionId());
    o.put("questionType", e.getQuestionType());
    o.put("title", e.getTitle());
    o.put("abilityId", e.getAbilityId());
    o.put("dim", e.getDim());
    o.put("maxScore", e.getMaxScore() == null ? 0 : e.getMaxScore().doubleValue());
    o.put("earnedScore", e.getEarnedScore() == null ? 0 : e.getEarnedScore().doubleValue());
    o.put("createdAt", e.getCreatedAt() == null ? null : DT.format(e.getCreatedAt()));
    o.put("updatedAt", e.getUpdatedAt() == null ? null : DT.format(e.getUpdatedAt()));
    return o;
  }

  private ObjectNode toRespMap(JsonNode responses) {
    ObjectNode respMap = objectMapper.createObjectNode();
    if (responses == null) return respMap;
    if (responses.isArray()) {
      for (JsonNode r : responses) {
        String qid = r.path("questionId").asText();
        if (qid == null || qid.trim().isEmpty()) continue;
        respMap.set(qid, r.get("value"));
      }
      return respMap;
    }
    if (responses.isObject()) {
      respMap.setAll((ObjectNode) responses);
    }
    return respMap;
  }

  private static boolean isObjective(String type) {
    String t = String.valueOf(type == null ? "" : type).trim();
    return "single".equals(t) || "multi".equals(t) || "judge".equals(t) || "blank".equals(t);
  }

  private static String normText(String v) {
    return String.valueOf(v == null ? "" : v).trim().toLowerCase().replaceAll("\\s+", "").replaceAll("[，、;；]", ",");
  }

  private static Set<String> parseChoiceSet(String v) {
    String s = normText(v);
    Set<String> out = new HashSet<>();
    if (s.isEmpty()) return out;
    String[] parts = s.split(",");
    for (String p : parts) {
      String x = p.trim();
      if (!x.isEmpty()) out.add(x);
    }
    return out;
  }

  private static Boolean toBool(String v) {
    String s = String.valueOf(v == null ? "" : v).trim();
    if ("true".equals(s) || "1".equals(s) || "正确".equals(s)) return true;
    if ("false".equals(s) || "0".equals(s) || "错误".equals(s)) return false;
    return null;
  }

  private static List<String> parseBlankAnswers(String v) {
    String raw = String.valueOf(v == null ? "" : v).trim();
    if (raw.isEmpty()) return java.util.Collections.emptyList();
    return java.util.Arrays.stream(raw.split("[|,，;；]"))
        .map(String::trim)
        .filter(x -> !x.isEmpty())
        .collect(java.util.stream.Collectors.toList());
  }

  private BigDecimal scoreObjective(JsonNode q, String gotRaw, BigDecimal max) {
    String type = q.path("type").asText();
    if ("judge".equals(type)) {
      Boolean exp = toBool(q.path("answer").asText(null));
      Boolean got = toBool(gotRaw);
      if (exp == null || got == null) return BigDecimal.ZERO;
      return exp.equals(got) ? max : BigDecimal.ZERO;
    }
    if ("blank".equals(type)) {
      String expected = q.path("answer").asText("");
      if (expected.trim().isEmpty()) return BigDecimal.ZERO;
      String got = normText(gotRaw);
      if (got.isEmpty()) return BigDecimal.ZERO;
      for (String e : parseBlankAnswers(expected)) {
        if (normText(e).equals(got)) return max;
      }
      return BigDecimal.ZERO;
    }
    if ("multi".equals(type)) {
      String expected = q.path("answer").asText("");
      if (expected.trim().isEmpty()) return BigDecimal.ZERO;
      Set<String> expectedSet = parseChoiceSet(expected);
      Set<String> gotSet = parseChoiceSet(gotRaw);
      if (expectedSet.isEmpty() || gotSet.isEmpty()) return BigDecimal.ZERO;
      for (String x : gotSet) {
        if (!expectedSet.contains(x)) return BigDecimal.ZERO;
      }
      boolean missed = false;
      for (String x : expectedSet) {
        if (!gotSet.contains(x)) {
          missed = true;
          break;
        }
      }
      if (!missed) return max;
      JsonNode ms = q.get("multiScoring");
      String missMode = ms != null && "partial".equals(ms.path("missMode").asText()) ? "partial" : "strict";
      if (!"partial".equals(missMode)) return BigDecimal.ZERO;
      double pct = ms == null ? 0 : ms.path("missPercent").asDouble(0);
      double p = Math.max(0, Math.min(100, pct));
      return max.multiply(BigDecimal.valueOf(p)).divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);
    }
    if ("single".equals(type)) {
      String expected = q.path("answer").asText("");
      String exp = normText(expected);
      String got = normText(gotRaw);
      if (exp.isEmpty() || got.isEmpty()) return BigDecimal.ZERO;
      return exp.equals(got) ? max : BigDecimal.ZERO;
    }
    return BigDecimal.ZERO;
  }

  private static BigDecimal bd(String s) {
    try {
      return new BigDecimal(String.valueOf(s == null ? "0" : s).trim());
    } catch (Exception ex) {
      return BigDecimal.ZERO;
    }
  }

  private static String pickTitle(JsonNode q) {
    String t = q.path("title").asText("");
    if (!t.trim().isEmpty()) return t;
    String c = q.path("content").asText("");
    if (!c.trim().isEmpty()) return c;
    String stem = q.path("stem").asText("");
    return stem.trim().isEmpty() ? null : stem;
  }

  private static String pickAbilityId(JsonNode q) {
    String a = q.path("abilityId").asText("");
    if (!a.trim().isEmpty()) return a;
    String tag = q.path("tagId").asText("");
    return tag.trim().isEmpty() ? null : tag;
  }
}
