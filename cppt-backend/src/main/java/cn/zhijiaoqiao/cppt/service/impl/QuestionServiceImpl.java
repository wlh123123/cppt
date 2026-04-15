package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.HomeworkEntity;
import cn.zhijiaoqiao.cppt.domain.entity.PaperEntity;
import cn.zhijiaoqiao.cppt.domain.entity.QuestionEntity;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.HomeworkMapper;
import cn.zhijiaoqiao.cppt.mapper.PaperMapper;
import cn.zhijiaoqiao.cppt.mapper.QuestionMapper;
import cn.zhijiaoqiao.cppt.service.QuestionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {
  private final QuestionMapper mapper;
  private final HomeworkMapper homeworkMapper;
  private final PaperMapper paperMapper;
  private final ObjectMapper objectMapper;
  private static final long GROUP_ALL = 999999L;
  private static final long GROUP_UNGROUPED = 0L;
  // 引用次数计算会扫描作业/试卷内容，属于“可接受但不应频繁”的操作；这里做一个轻量节流
  private volatile long lastRefComputeMs = 0L;
  private static final long REF_COMPUTE_TTL_MS = 30_000L;

  @Override
  public List<JsonNode> list(Long groupId, String folderId, String q, String types, String difficulties, String sources, String sortKey, String sortDir) {
    refreshRefCountsIfNeeded(false);
    LambdaQueryWrapper<QuestionEntity> qw = Wrappers.lambdaQuery(QuestionEntity.class);
    // 筛选范围对齐（需求文档 5.1.1.1 限制说明 1）：仅对“当前分组/当前文件夹视图”生效
    // - groupId=999999 表示“全部分组视图”：不加 groupId 过滤
    // - folderId=null 表示“根目录”：在 groupId 指定且非全部视图时，需明确 is null
    Long gid = groupId;
    if (gid != null && gid.longValue() != GROUP_ALL) {
      qw.eq(QuestionEntity::getGroupId, gid);
      String fid = folderId == null ? null : folderId.trim();
      if (fid == null || fid.isEmpty()) qw.isNull(QuestionEntity::getFolderId);
      else qw.eq(QuestionEntity::getFolderId, fid);
    }

    // 列筛选（同列多选 OR）
    List<String> typeList = splitCsv(types);
    if (!typeList.isEmpty()) qw.in(QuestionEntity::getType, typeList);
    List<String> diffList = normalizeDifficultyList(difficulties);
    if (!diffList.isEmpty()) qw.in(QuestionEntity::getDifficulty, diffList);
    List<String> srcList = splitCsv(sources);
    if (!srcList.isEmpty()) qw.in(QuestionEntity::getSource, srcList);

    // 关键词匹配范围对齐（需求文档 5.1.1.1 限制说明 2）：仅题干内容模糊匹配
    if (q != null && !q.trim().isEmpty()) {
      String kw = q.trim();
      qw.like(QuestionEntity::getContentText, kw);
    }

    // 排序对齐（需求文档 5.1.1.1 字段说明 ⑦）
    String sk = String.valueOf(sortKey == null ? "" : sortKey).trim();
    String sd = String.valueOf(sortDir == null ? "" : sortDir).trim().toLowerCase();
    boolean asc = "asc".equals(sd);
    if ("refCount".equalsIgnoreCase(sk)) {
      qw.orderBy(true, asc, QuestionEntity::getRefCount);
      qw.orderByDesc(QuestionEntity::getUpdatedAt);
    } else if ("source".equalsIgnoreCase(sk)) {
      // source 的排序期望为“人工录入/AI生成”，这里固定按 MANUAL,AI 的顺序排序
      qw.last("order by field(source,'MANUAL','AI') " + (asc ? "asc" : "desc") + ", updated_at desc");
    } else {
      qw.orderBy(true, asc, QuestionEntity::getUpdatedAt);
    }

    List<QuestionEntity> list = mapper.selectList(qw);
    List<JsonNode> out = new ArrayList<>();
    for (QuestionEntity e : list) {
      JsonNode n = parseJson(e.getContentJson());
      if (n != null && n.isObject()) {
        // 列表字段对齐：refCount/updatedAt/source/difficulty/type 等以数据库冗余字段为准
        ((ObjectNode) n).put("refCount", e.getRefCount() == null ? 0 : e.getRefCount());
        ((ObjectNode) n).put("updatedAt", e.getUpdatedAt() == null ? null : e.getUpdatedAt().toString().replace('T', ' ').substring(0, 16));
        ((ObjectNode) n).put("source", e.getSource());
        ((ObjectNode) n).put("difficulty", e.getDifficulty());
        ((ObjectNode) n).put("type", e.getType());
        ((ObjectNode) n).put("group", e.getGroupId() == null ? GROUP_UNGROUPED : e.getGroupId());
        ((ObjectNode) n).put("folderId", e.getFolderId());
      }
      out.add(n);
    }
    return out;
  }

  @Override
  public JsonNode get(String id) {
    if (id == null || id.trim().isEmpty()) return null;
    QuestionEntity e = mapper.selectById(id.trim());
    if (e == null) return null;
    return parseJson(e.getContentJson());
  }

  @Override
  @Transactional
  public void upsert(JsonNode question) {
    if (question == null) return;
    String id = question.path("id").asText();
    if (id == null || id.trim().isEmpty()) {
      // 兼容前端未传 id 的场景：使用时间戳作为字符串 id
      id = String.valueOf(System.currentTimeMillis());
    }
    QuestionEntity e = mapper.selectById(id);
    if (e == null) {
      e = new QuestionEntity();
      e.setId(id);
    }

    String title = question.path("title").asText("");
    if (title.trim().isEmpty()) {
      title = question.path("content").asText("");
    }
    String type = question.path("type").asText("");
    String difficulty = question.path("difficulty").asText(null);
    int status = question.path("status").isBoolean()
        ? (question.path("status").asBoolean() ? 1 : 0)
        : question.path("status").asInt(1);
    long groupId = question.path("group").asLong(0);
    String folderId = question.path("folderId").isNull() ? null : question.path("folderId").asText(null);
    String source = question.path("source").asText(null);
    int lockFlag = question.path("lock").asBoolean(false) ? 1 : 0;
    // refCount 为“派生字段”：由作业/试卷引用情况计算，不允许由前端回写覆盖
    int refCount = e.getRefCount() == null ? 0 : e.getRefCount();
    String contentText = buildContentText(question);

    e.setTitle(title == null ? "" : title);
    e.setType(type == null ? "" : type);
    e.setDifficulty(difficulty);
    e.setStatus(status);
    e.setGroupId(groupId);
    e.setFolderId(folderId);
    e.setSource(source);
    e.setLockFlag(lockFlag);
    e.setRefCount(refCount);
    e.setContentText(contentText);
    e.setContentJson(question.toString());
    e.setUpdatedAt(LocalDateTime.now());

    if (mapper.selectById(id) == null) {
      e.setCreatedAt(LocalDateTime.now());
      mapper.insert(e);
    } else {
      mapper.updateById(e);
    }
  }

  @Override
  public JsonNode draw(JsonNode body) {
    ObjectNode out = objectMapper.createObjectNode();
    ArrayNode chosen = objectMapper.createArrayNode();
    ArrayNode relaxLogs = objectMapper.createArrayNode();
    out.set("questions", chosen);
    out.set("relaxLogs", relaxLogs);
    out.put("message", "");

    ObjectNode req = body != null && body.isObject() ? (ObjectNode) body : objectMapper.createObjectNode();
    ObjectNode qty = req.has("qty") && req.get("qty").isObject() ? (ObjectNode) req.get("qty") : objectMapper.createObjectNode();
    ObjectNode ratio = req.has("ratio") && req.get("ratio").isObject() ? (ObjectNode) req.get("ratio") : objectMapper.createObjectNode();

    Map<String, Integer> typeQty = new HashMap<>();
    int total = 0;
    for (String t : new String[] {"single", "judge", "multi", "blank", "essay", "material"}) {
      int n = qty.path(t).asInt(0);
      if (n > 0) {
        typeQty.put(t, n);
        total += n;
      }
    }
    if (total <= 0) throw new BusinessException(40030, "请至少设置一个题型的数量");
    if (total > 200) throw new BusinessException(40031, "抽题数量过大（最多 200）");

    int wSum = 0;
    for (String k : new String[] {"easy", "medium", "hard", "veryhard"}) wSum += ratio.path(k).asInt(0);
    if (wSum != 100) throw new BusinessException(40032, "难度比例总和需为 100");

    Set<Long> groupIds = new HashSet<>();
    if (req.has("groupIds") && req.get("groupIds").isArray()) {
      for (JsonNode x : req.get("groupIds")) {
        if (x == null || x.isNull()) continue;
        groupIds.add(x.asLong());
      }
    }
    String folderId = req.has("folderId") && !req.get("folderId").isNull() ? req.get("folderId").asText("") : "";
    folderId = folderId == null ? "" : folderId.trim();

    Set<String> excludeIds = new HashSet<>();
    if (req.has("excludeIds") && req.get("excludeIds").isArray()) {
      for (JsonNode x : req.get("excludeIds")) {
        if (x == null || x.isNull()) continue;
        String v = x.asText("");
        if (!v.trim().isEmpty()) excludeIds.add(v.trim());
      }
    }

    List<QuestionEntity> bank = mapper.selectList(Wrappers.lambdaQuery(QuestionEntity.class)
        .eq(QuestionEntity::getStatus, 1)
        .in(!typeQty.isEmpty(), QuestionEntity::getType, typeQty.keySet())
        .orderByDesc(QuestionEntity::getUpdatedAt));

    List<ObjectNode> plan = expandPlan(typeQty, ratio, total);
    Random rnd = new Random(System.currentTimeMillis());

    for (ObjectNode slot : plan) {
      String wantType = slot.path("type").asText("");
      String wantDiff = slot.path("difficulty").asText("");

      List<CandidateFilter> candidates = new ArrayList<>();
      candidates.add(new CandidateFilter(groupIds.isEmpty() ? null : groupIds, folderId.isEmpty() ? null : folderId, wantType, wantDiff, ""));
      candidates.add(new CandidateFilter(groupIds.isEmpty() ? null : groupIds, folderId.isEmpty() ? null : folderId, wantType, "", ""));
      if (!folderId.isEmpty()) {
        candidates.add(new CandidateFilter(groupIds.isEmpty() ? null : groupIds, null, wantType, "", "放宽条件：忽略文件夹"));
      }
      if (!groupIds.isEmpty()) {
        candidates.add(new CandidateFilter(null, null, wantType, "", "放宽条件：忽略题库范围"));
      }

      QuestionEntity picked = null;
      String log = "";
      for (CandidateFilter f : candidates) {
        List<QuestionEntity> pool = filter(bank, excludeIds, f);
        if (!pool.isEmpty()) {
          Collections.shuffle(pool, rnd);
          picked = pool.get(0);
          log = f.log;
          break;
        }
      }
      if (picked == null) continue;
      excludeIds.add(String.valueOf(picked.getId()));
      if (log != null && !log.trim().isEmpty()) relaxLogs.add(log.trim());

      ObjectNode q = toQuestionNode(picked);
      if (q != null) chosen.add(q);
    }

    if (chosen.size() == 0) out.put("message", "未抽到符合条件的题目，请调整范围或题量");
    else if (chosen.size() < total) out.put("message", "部分题目未抽到，已按规则放宽条件并尽量补齐");
    return out;
  }

  @Override
  @Transactional
  public void delete(String id) {
    if (id == null || id.trim().isEmpty()) return;
    refreshRefCountsIfNeeded(false);
    QuestionEntity e = mapper.selectById(id.trim());
    if (e == null) return;
    int ref = e.getRefCount() == null ? 0 : e.getRefCount();
    // 删除限制对齐（需求文档 5.1.1.1 限制说明 3）
    if (ref > 0) {
      throw new BusinessException(40901, "该题目已被引用（引用次数 > 0），不可删除！");
    }
    mapper.deleteById(id.trim());
  }

  private static class CandidateFilter {
    private final Set<Long> groupIds;
    private final String folderId;
    private final String type;
    private final String difficulty;
    private final String log;

    private CandidateFilter(Set<Long> groupIds, String folderId, String type, String difficulty, String log) {
      this.groupIds = groupIds;
      this.folderId = folderId;
      this.type = type;
      this.difficulty = difficulty;
      this.log = log;
    }
  }

  private List<QuestionEntity> filter(List<QuestionEntity> bank, Set<String> exclude, CandidateFilter f) {
    List<QuestionEntity> out = new ArrayList<>();
    for (QuestionEntity q : bank) {
      if (q == null) continue;
      String id = String.valueOf(q.getId());
      if (exclude.contains(id)) continue;
      if (f.type != null && !f.type.isEmpty() && !String.valueOf(q.getType()).equals(f.type)) continue;
      if (f.difficulty != null && !f.difficulty.isEmpty()) {
        if (q.getDifficulty() == null || !String.valueOf(q.getDifficulty()).equals(f.difficulty)) continue;
      }
      if (f.groupIds != null && !f.groupIds.isEmpty()) {
        Long gid = q.getGroupId();
        if (gid == null || !f.groupIds.contains(gid)) continue;
      }
      if (f.folderId != null) {
        String fid = q.getFolderId();
        if (fid == null || fid.trim().isEmpty()) {
          if (!f.folderId.isEmpty()) continue;
        } else {
          if (!fid.trim().equals(f.folderId)) continue;
        }
      }
      out.add(q);
    }
    return out;
  }

  private List<ObjectNode> expandPlan(Map<String, Integer> typeQty, ObjectNode ratio, int total) {
    List<ObjectNode> slots = new ArrayList<>();
    List<String> typeOrder = java.util.Arrays.asList("single", "judge", "multi", "blank", "essay", "material");
    for (String t : typeOrder) {
      int n = typeQty.getOrDefault(t, 0);
      for (int i = 0; i < n; i++) {
        ObjectNode s = objectMapper.createObjectNode();
        s.put("type", t);
        slots.add(s);
      }
    }

    List<String> diffs = new ArrayList<>();
    Map<String, Integer> w = new HashMap<>();
    w.put("easy", ratio.path("easy").asInt(0));
    w.put("medium", ratio.path("medium").asInt(0));
    w.put("hard", ratio.path("hard").asInt(0));
    w.put("veryhard", ratio.path("veryhard").asInt(0));
    int sum = w.values().stream().mapToInt(Integer::intValue).sum();
    if (sum <= 0) sum = 1;

    Map<String, Integer> floors = new HashMap<>();
    Map<String, Double> rem = new HashMap<>();
    int used = 0;
    for (String k : new String[] {"easy", "medium", "hard", "veryhard"}) {
      double raw = (double) total * (double) w.getOrDefault(k, 0) / (double) sum;
      int fl = (int) Math.floor(raw);
      floors.put(k, fl);
      rem.put(k, raw - fl);
      used += fl;
    }
    int left = total - used;
    List<String> keys = new ArrayList<>(java.util.Arrays.asList("easy", "medium", "hard", "veryhard"));
    keys.sort((a, b) -> Double.compare(rem.getOrDefault(b, 0.0), rem.getOrDefault(a, 0.0)));
    for (int i = 0; i < left; i++) {
      String k = keys.get(i % keys.size());
      floors.put(k, floors.getOrDefault(k, 0) + 1);
    }
    for (String k : new String[] {"easy", "medium", "hard", "veryhard"}) {
      int c = floors.getOrDefault(k, 0);
      for (int i = 0; i < c; i++) diffs.add(k);
    }
    Collections.shuffle(diffs, new Random(System.currentTimeMillis()));
    for (int i = 0; i < slots.size(); i++) {
      slots.get(i).put("difficulty", diffs.get(i));
    }
    return slots;
  }

  private ObjectNode toQuestionNode(QuestionEntity e) {
    JsonNode n = parseJson(e.getContentJson());
    if (n == null || !n.isObject()) return null;
    ObjectNode o = (ObjectNode) n;
    o.put("id", e.getId());
    o.put("type", e.getType());
    o.put("difficulty", e.getDifficulty());
    o.put("group", e.getGroupId() == null ? GROUP_UNGROUPED : e.getGroupId());
    if (e.getFolderId() == null) o.putNull("folderId");
    else o.put("folderId", e.getFolderId());
    o.put("source", e.getSource());
    return o;
  }

  @Override
  public List<JsonNode> listRefs(String questionId) {
    refreshRefCountsIfNeeded(false);
    String qid = String.valueOf(questionId == null ? "" : questionId).trim();
    if (qid.isEmpty()) return new ArrayList<>();
    List<JsonNode> out = new ArrayList<>();

    List<HomeworkEntity> homeworks = homeworkMapper.selectList(Wrappers.lambdaQuery(HomeworkEntity.class)
        .select(HomeworkEntity::getId, HomeworkEntity::getName, HomeworkEntity::getStatus, HomeworkEntity::getContentJson));
    for (HomeworkEntity hw : homeworks) {
      if (hw == null) continue;
      if (containsQuestionId(parseJson(hw.getContentJson()), qid)) {
        ObjectNode n = objectMapper.createObjectNode();
        n.put("kind", "homework");
        n.put("id", hw.getId());
        n.put("name", hw.getName());
        n.put("status", hw.getStatus());
        out.add(n);
      }
    }

    List<PaperEntity> papers = paperMapper.selectList(Wrappers.lambdaQuery(PaperEntity.class)
        .select(PaperEntity::getId, PaperEntity::getName, PaperEntity::getStatus, PaperEntity::getContentJson));
    for (PaperEntity p : papers) {
      if (p == null) continue;
      if (containsQuestionId(parseJson(p.getContentJson()), qid)) {
        ObjectNode n = objectMapper.createObjectNode();
        n.put("kind", "paper");
        n.put("id", p.getId());
        n.put("name", p.getName());
        n.put("status", p.getStatus());
        out.add(n);
      }
    }

    return out;
  }

  @Override
  @Transactional
  public void move(List<String> ids, Long groupId, String folderId) {
    if (ids == null || ids.isEmpty()) return;
    if (groupId == null) throw new BusinessException(40010, "未选择目标分组");
    String fid = folderId == null || folderId.trim().isEmpty() ? null : folderId.trim();
    // 保护分组：全部/未分组下 folderId 必须为 null（目录规则对齐 3.4）
    if (groupId.longValue() == GROUP_ALL || groupId.longValue() == GROUP_UNGROUPED) fid = null;
    mapper.update(null, Wrappers.lambdaUpdate(QuestionEntity.class)
        .set(QuestionEntity::getGroupId, groupId)
        .set(QuestionEntity::getFolderId, fid)
        .set(QuestionEntity::getUpdatedAt, LocalDateTime.now())
        .in(QuestionEntity::getId, ids));
  }

  @Override
  @Transactional
  public List<String> copy(List<String> ids, Long groupId, String folderId) {
    if (ids == null || ids.isEmpty()) return new ArrayList<>();
    if (groupId == null) throw new BusinessException(40011, "未选择目标分组");
    String fid = folderId == null || folderId.trim().isEmpty() ? null : folderId.trim();
    if (groupId.longValue() == GROUP_ALL || groupId.longValue() == GROUP_UNGROUPED) fid = null;

    List<String> out = new ArrayList<>();
    for (String id : ids) {
      if (id == null || id.trim().isEmpty()) continue;
      QuestionEntity src = mapper.selectById(id.trim());
      if (src == null) continue;
      JsonNode raw = parseJson(src.getContentJson());
      if (raw == null || !raw.isObject()) continue;

      String newId = String.valueOf(System.currentTimeMillis()) + "-" + (int) (Math.random() * 9000 + 1000);
      ObjectNode obj = (ObjectNode) raw;
      // 复制规则：新 id、新归属、refCount 清零、解锁（进入编辑弹窗继续编辑）
      obj.put("id", newId);
      obj.put("group", groupId);
      if (fid == null) obj.putNull("folderId");
      else obj.put("folderId", fid);
      obj.put("refCount", 0);
      obj.put("lock", false);

      QuestionEntity e = new QuestionEntity();
      e.setId(newId);
      e.setTitle(src.getTitle());
      e.setType(src.getType());
      e.setDifficulty(src.getDifficulty());
      e.setStatus(src.getStatus());
      e.setGroupId(groupId);
      e.setFolderId(fid);
      e.setSource(src.getSource());
      e.setLockFlag(0);
      e.setRefCount(0);
      e.setContentText(buildContentText(obj));
      e.setContentJson(obj.toString());
      e.setCreatedAt(LocalDateTime.now());
      e.setUpdatedAt(LocalDateTime.now());
      mapper.insert(e);
      out.add(newId);
    }
    return out;
  }

  @Override
  @Transactional
  public JsonNode batchDelete(List<String> ids) {
    refreshRefCountsIfNeeded(false);
    ObjectNode out = objectMapper.createObjectNode();
    ArrayNode deleted = objectMapper.createArrayNode();
    ArrayNode skipped = objectMapper.createArrayNode();
    if (ids == null || ids.isEmpty()) {
      out.set("deletedIds", deleted);
      out.set("skippedIds", skipped);
      out.put("deletedCount", 0);
      out.put("skippedCount", 0);
      return out;
    }
    for (String id : ids) {
      if (id == null || id.trim().isEmpty()) continue;
      QuestionEntity e = mapper.selectById(id.trim());
      if (e == null) continue;
      int ref = e.getRefCount() == null ? 0 : e.getRefCount();
      if (ref > 0) {
        skipped.add(id.trim());
        continue;
      }
      mapper.deleteById(id.trim());
      deleted.add(id.trim());
    }
    out.set("deletedIds", deleted);
    out.set("skippedIds", skipped);
    out.put("deletedCount", deleted.size());
    out.put("skippedCount", skipped.size());
    return out;
  }

  private JsonNode parseJson(String raw) {
    if (raw == null || raw.trim().isEmpty()) {
      return objectMapper.createObjectNode();
    }
    try {
      return objectMapper.readTree(raw);
    } catch (Exception ex) {
      return objectMapper.createObjectNode();
    }
  }

  private void refreshRefCountsIfNeeded(boolean force) {
    long now = System.currentTimeMillis();
    if (!force && now - lastRefComputeMs < REF_COMPUTE_TTL_MS) return;
    synchronized (this) {
      if (!force && now - lastRefComputeMs < REF_COMPUTE_TTL_MS) return;
      refreshRefCounts();
      lastRefComputeMs = now;
    }
  }

  @Transactional
  private void refreshRefCounts() {
    List<QuestionEntity> questions = mapper.selectList(Wrappers.lambdaQuery(QuestionEntity.class)
        .select(QuestionEntity::getId));
    Map<String, Integer> counts = new HashMap<>();
    for (QuestionEntity q : questions) {
      if (q == null || q.getId() == null) continue;
      counts.put(String.valueOf(q.getId()), 0);
    }

    List<HomeworkEntity> homeworks = homeworkMapper.selectList(Wrappers.lambdaQuery(HomeworkEntity.class)
        .select(HomeworkEntity::getContentJson));
    for (HomeworkEntity hw : homeworks) {
      if (hw == null) continue;
      Set<String> used = collectQuestionIds(parseJson(hw.getContentJson()));
      for (String qid : used) {
        if (!counts.containsKey(qid)) continue;
        counts.put(qid, counts.get(qid) + 1);
      }
    }

    List<PaperEntity> papers = paperMapper.selectList(Wrappers.lambdaQuery(PaperEntity.class)
        .select(PaperEntity::getContentJson));
    for (PaperEntity p : papers) {
      if (p == null) continue;
      Set<String> used = collectQuestionIds(parseJson(p.getContentJson()));
      for (String qid : used) {
        if (!counts.containsKey(qid)) continue;
        counts.put(qid, counts.get(qid) + 1);
      }
    }

    for (Map.Entry<String, Integer> e : counts.entrySet()) {
      mapper.update(null, Wrappers.lambdaUpdate(QuestionEntity.class)
          .set(QuestionEntity::getRefCount, e.getValue() == null ? 0 : e.getValue())
          .eq(QuestionEntity::getId, e.getKey()));
    }
  }

  private boolean containsQuestionId(JsonNode root, String qid) {
    return collectQuestionIds(root).contains(qid);
  }

  private Set<String> collectQuestionIds(JsonNode root) {
    Set<String> out = new HashSet<>();
    if (root == null) return out;
    // homework 结构：root.paper.questions；paper 结构：root.questions
    JsonNode holder = root.has("paper") && root.get("paper").isObject() ? root.get("paper") : root;
    JsonNode list = holder.get("questions");
    if (list == null || !list.isArray()) return out;
    for (JsonNode q : list) {
      if (q == null) continue;
      String type = q.path("type").asText("");
      if ("material".equalsIgnoreCase(type)) {
        JsonNode subs = q.get("subQuestions");
        if (subs != null && subs.isArray()) {
          for (JsonNode sub : subs) {
            String id = sub.path("id").asText("");
            if (!id.trim().isEmpty()) out.add(id.trim());
          }
        }
      } else {
        String id = q.path("id").asText("");
        if (!id.trim().isEmpty()) out.add(id.trim());
      }
    }
    return out;
  }

  private List<String> splitCsv(String s) {
    List<String> out = new ArrayList<>();
    if (s == null) return out;
    String raw = s.trim();
    if (raw.isEmpty()) return out;
    for (String p : raw.split(",")) {
      String v = String.valueOf(p == null ? "" : p).trim();
      if (!v.isEmpty()) out.add(v);
    }
    return out;
  }

  private List<String> normalizeDifficultyList(String difficulties) {
    List<String> raw = splitCsv(difficulties);
    List<String> out = new ArrayList<>();
    for (String d : raw) {
      String v = normalizeDifficulty(d);
      if (!v.isEmpty()) out.add(v);
    }
    return out;
  }

  private String normalizeDifficulty(String d) {
    String raw = String.valueOf(d == null ? "" : d).trim();
    if (raw.isEmpty()) return "";
    String lower = raw.toLowerCase();
    if ("简单".equals(raw) || "easy".equals(lower)) return "easy";
    if ("中等".equals(raw) || "medium".equals(lower)) return "medium";
    if ("难".equals(raw) || "困难".equals(raw) || "hard".equals(lower)) return "hard";
    if ("较难".equals(raw) || "veryhard".equals(lower) || "very_hard".equals(lower)) return "veryhard";
    return lower;
  }

  private String buildContentText(JsonNode question) {
    // 关键词匹配范围对齐：仅题干内容（含材料题子题题干）
    if (question == null || question.isNull()) return "";
    StringBuilder sb = new StringBuilder();
    String title = question.path("title").asText("");
    String content = question.path("content").asText("");
    String full = question.path("fullContent").asText("");
    appendText(sb, title);
    appendText(sb, content);
    appendText(sb, stripHtml(full));
    if ("material".equalsIgnoreCase(question.path("type").asText(""))) {
      JsonNode subs = question.get("subQuestions");
      if (subs != null && subs.isArray()) {
        for (JsonNode sub : subs) {
          appendText(sb, stripHtml(sub.path("fullContent").asText("")));
          appendText(sb, sub.path("content").asText(""));
        }
      }
    }
    return sb.toString().trim();
  }

  private void appendText(StringBuilder sb, String s) {
    String v = String.valueOf(s == null ? "" : s).trim();
    if (v.isEmpty()) return;
    if (sb.length() > 0) sb.append(' ');
    sb.append(v);
  }

  private String stripHtml(String html) {
    return String.valueOf(html == null ? "" : html).replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
  }
}
