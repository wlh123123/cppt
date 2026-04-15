package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.HomeworkEntity;
import cn.zhijiaoqiao.cppt.mapper.HomeworkMapper;
import cn.zhijiaoqiao.cppt.service.HomeworkService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private final HomeworkMapper mapper;
  private final ObjectMapper objectMapper;

  @Override
  public List<JsonNode> list(String q, String status, Long groupId, String folderId) {
    String kw = q == null ? "" : q.trim();
    String st = status == null ? "" : status.trim().toLowerCase();
    Long gid = groupId;
    String fid = folderId == null ? null : folderId.trim();

    List<HomeworkEntity> list = mapper.selectList(Wrappers.lambdaQuery(HomeworkEntity.class)
        .like(!kw.isEmpty(), HomeworkEntity::getName, kw)
        .eq(!st.isEmpty() && !"all".equals(st), HomeworkEntity::getStatus, st)
        .eq(gid != null, HomeworkEntity::getGroupId, gid)
        .eq(fid != null && !fid.isEmpty(), HomeworkEntity::getFolderId, fid)
        .orderByDesc(HomeworkEntity::getUpdatedAt));
    List<JsonNode> out = new ArrayList<>();
    for (HomeworkEntity e : list) out.add(toSummary(e));
    return out;
  }

  @Override
  public JsonNode get(String id) {
    if (id == null || id.trim().isEmpty()) return null;
    HomeworkEntity e = mapper.selectById(id.trim());
    if (e == null) return null;
    try {
      return objectMapper.readTree(e.getContentJson());
    } catch (Exception ignored) {
      return toSummary(e);
    }
  }

  @Override
  @Transactional
  public void upsert(JsonNode body) {
    if (body == null || body.isNull()) return;
    String id = String.valueOf(body.path("id").asText("")).trim();
    if (id.isEmpty()) return;
    String name = String.valueOf(body.path("name").asText("")).trim();
    if (name.isEmpty()) return;

    HomeworkEntity e = mapper.selectById(id);
    if (e == null) {
      e = new HomeworkEntity();
      e.setId(id);
      e.setCreatedAt(LocalDateTime.now());
    }
    e.setName(name);
    e.setDescription(body.path("description").asText(null));
    e.setStatus(String.valueOf(body.path("status").asText("draft")).toLowerCase());
    e.setGroupId(body.hasNonNull("groupId") ? body.path("groupId").asLong(0) : 0L);
    e.setFolderId(body.path("folderId").isNull() ? null : body.path("folderId").asText(null));
    e.setCreator(body.path("createdBy").asText(body.path("creator").asText(null)));

    JsonNode graders = body.get("graderIds");
    if (graders != null && graders.isArray()) e.setGraderIdsJson(graders.toString());

    JsonNode paper = body.get("paper");
    if (paper != null && paper.isObject()) {
      Stats s = computeStats(paper);
      e.setQuestionCount(s.questionCount);
      e.setTotalScore(s.totalScore);
      e.setContentText(buildContentText(paper));
    } else {
      Stats s = computeStats(body);
      e.setQuestionCount(s.questionCount);
      e.setTotalScore(s.totalScore);
      e.setContentText(buildContentText(body));
    }
    e.setContentJson(body.toString());
    e.setUpdatedAt(LocalDateTime.now());
    if (mapper.selectById(id) == null) mapper.insert(e);
    else mapper.updateById(e);
  }

  @Override
  @Transactional
  public void delete(String id) {
    if (id == null || id.trim().isEmpty()) return;
    HomeworkEntity e = mapper.selectById(id.trim());
    if (e == null) return;
    if ("published".equalsIgnoreCase(String.valueOf(e.getStatus()))) return;
    mapper.deleteById(id.trim());
  }

  @Override
  @Transactional
  public void publish(String id) {
    if (id == null || id.trim().isEmpty()) return;
    HomeworkEntity e = mapper.selectById(id.trim());
    if (e == null) return;
    e.setStatus("published");
    e.setUpdatedAt(LocalDateTime.now());
    mapper.updateById(e);
  }

  @Override
  @Transactional
  public void move(List<String> ids, Long groupId, String folderId) {
    if (ids == null || ids.isEmpty()) return;
    if (groupId == null) return;
    List<String> clean = new ArrayList<>();
    for (String x : ids) {
      String v = x == null ? "" : x.trim();
      if (!v.isEmpty()) clean.add(v);
    }
    if (clean.isEmpty()) return;
    mapper.update(null, Wrappers.lambdaUpdate(HomeworkEntity.class)
        .set(HomeworkEntity::getGroupId, groupId)
        .set(HomeworkEntity::getFolderId, folderId)
        .set(HomeworkEntity::getUpdatedAt, LocalDateTime.now())
        .in(HomeworkEntity::getId, clean));
  }

  private ObjectNode toSummary(HomeworkEntity e) {
    ObjectNode o = objectMapper.createObjectNode();
    o.put("id", e.getId());
    o.put("name", e.getName());
    o.put("description", e.getDescription());
    o.put("status", e.getStatus());
    // 兼容前端原型字段：部分页面以 published(boolean) 判断发布态
    o.put("published", "published".equalsIgnoreCase(String.valueOf(e.getStatus())));
    o.put("groupId", e.getGroupId() == null ? 0 : e.getGroupId());
    o.put("folderId", e.getFolderId());
    o.put("questionCount", e.getQuestionCount() == null ? 0 : e.getQuestionCount());
    o.put("totalScore", e.getTotalScore() == null ? 0 : e.getTotalScore().doubleValue());
    o.put("refCount", e.getRefCount() == null ? 0 : e.getRefCount());
    o.put("creator", e.getCreator());
    o.put("createdAt", e.getCreatedAt() == null ? null : DT.format(e.getCreatedAt()));
    o.put("updatedAt", e.getUpdatedAt() == null ? null : DT.format(e.getUpdatedAt()));
    return o;
  }

  private static class Stats {
    private int questionCount = 0;
    private BigDecimal totalScore = BigDecimal.ZERO;
  }

  private Stats computeStats(JsonNode n) {
    Stats s = new Stats();
    JsonNode questions = n == null ? null : n.get("questions");
    if (questions == null || !questions.isArray()) return s;
    for (JsonNode q : questions) {
      if (q == null) continue;
      String type = q.path("type").asText("");
      if ("material".equals(type)) {
        JsonNode subs = q.get("subQuestions");
        if (subs != null && subs.isArray()) {
          for (JsonNode sub : subs) {
            s.questionCount += 1;
            BigDecimal score = bd(sub.path("score").asText("0"));
            if (score.compareTo(BigDecimal.ZERO) > 0) s.totalScore = s.totalScore.add(score);
          }
        }
      } else {
        s.questionCount += 1;
        BigDecimal score = bd(q.path("score").asText("0"));
        if (score.compareTo(BigDecimal.ZERO) > 0) s.totalScore = s.totalScore.add(score);
      }
    }
    s.totalScore = s.totalScore.setScale(2, RoundingMode.HALF_UP);
    return s;
  }

  private static BigDecimal bd(String s) {
    try {
      return new BigDecimal(String.valueOf(s == null ? "0" : s).trim());
    } catch (Exception ex) {
      return BigDecimal.ZERO;
    }
  }

  private String buildContentText(JsonNode n) {
    try {
      String name = n.path("name").asText("");
      String desc = n.path("description").asText("");
      return (name + " " + desc).trim();
    } catch (Exception ex) {
      return "";
    }
  }
}
