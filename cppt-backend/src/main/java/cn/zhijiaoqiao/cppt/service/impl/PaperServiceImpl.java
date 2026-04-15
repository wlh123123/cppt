package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.PaperEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AttemptEntity;
import cn.zhijiaoqiao.cppt.dto.assessment.PaperUpsertReq;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.AttemptMapper;
import cn.zhijiaoqiao.cppt.mapper.PaperMapper;
import cn.zhijiaoqiao.cppt.service.PaperService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaperServiceImpl implements PaperService {
  private final PaperMapper paperMapper;
  private final AssessmentMapper assessmentMapper;
  private final AttemptMapper attemptMapper;
  private final ObjectMapper objectMapper;
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
  private static final long GROUP_ALL = 999999L;

  @Override
  @Transactional
  public void upsert(PaperUpsertReq req) {
    String id = req.getId();
    PaperEntity e = paperMapper.selectById(id);
    Long gid = req.getGroupId() == null ? GROUP_ALL : req.getGroupId();
    String fid = req.getFolderId() == null || req.getFolderId().trim().isEmpty() ? null : req.getFolderId().trim();
    if (e == null) {
      e = new PaperEntity();
      e.setId(id);
      e.setName(req.getName());
      e.setType(req.getType());
      e.setStatus(req.getStatus());
      e.setGroupId(gid);
      e.setFolderId(fid);
      e.setContentJson(req.getPaper().toString());
      e.setMarkingJson(req.getMarkingPaper() == null ? null : req.getMarkingPaper().toString());
      paperMapper.insert(e);
      return;
    }
    if ("published".equalsIgnoreCase(String.valueOf(e.getStatus()))) {
      String nextPaper = req.getPaper() == null ? "" : req.getPaper().toString();
      String nextMarking = req.getMarkingPaper() == null ? "" : req.getMarkingPaper().toString();
      String curPaper = e.getContentJson() == null ? "" : e.getContentJson();
      String curMarking = e.getMarkingJson() == null ? "" : e.getMarkingJson();
      if (!curPaper.equals(nextPaper) || !curMarking.equals(nextMarking)) {
        throw new BusinessException(40930, "试卷已发布，不可修改");
      }
    }
    e.setName(req.getName());
    e.setType(req.getType());
    e.setStatus(req.getStatus());
    // 若前端未传 groupId/folderId，则保留原归属，避免覆盖导致试卷“跳目录”
    if (req.getGroupId() != null) e.setGroupId(gid);
    if (req.getFolderId() != null) e.setFolderId(fid);
    e.setContentJson(req.getPaper().toString());
    e.setMarkingJson(req.getMarkingPaper() == null ? null : req.getMarkingPaper().toString());
    paperMapper.updateById(e);
  }

  @Override
  @Transactional
  public void publish(PaperUpsertReq req) {
    if (req == null || req.getId() == null || req.getId().trim().isEmpty()) {
      throw new BusinessException(40040, "试卷 id 不能为空");
    }
    String id = req.getId().trim();
    PaperEntity e = paperMapper.selectById(id);
    if (e != null && "published".equalsIgnoreCase(String.valueOf(e.getStatus()))) {
      throw new BusinessException(40931, "试卷已发布");
    }
    req.setStatus("published");
    upsert(req);
  }

  @Override
  public JsonNode getPaper(String id) {
    PaperEntity e = paperMapper.selectById(id);
    if (e == null) {
      return null;
    }
    try {
      return objectMapper.readTree(e.getContentJson());
    } catch (Exception ex) {
      return null;
    }
  }

  @Override
  public JsonNode getMarkingPaper(String id) {
    PaperEntity e = paperMapper.selectById(id);
    if (e == null) {
      return null;
    }
    if (e.getMarkingJson() == null || e.getMarkingJson().trim().isEmpty()) {
      return null;
    }
    try {
      return objectMapper.readTree(e.getMarkingJson());
    } catch (Exception ex) {
      return null;
    }
  }

  @Override
  public List<JsonNode> list(String type, String status, String q, Long groupId, String folderId) {
    // 返回“试卷列表项 JSON”，前端可以直接渲染：
    // - 为避免拉取整张试卷内容，这里仅返回必要字段 + totalScore
    LambdaQueryWrapper<PaperEntity> qw = Wrappers.lambdaQuery(PaperEntity.class);
    if (type != null && !type.trim().isEmpty()) {
      qw.eq(PaperEntity::getType, type.trim());
    }
    if (status != null && !status.trim().isEmpty()) {
      qw.eq(PaperEntity::getStatus, status.trim());
    }
    if (q != null && !q.trim().isEmpty()) {
      qw.like(PaperEntity::getName, q.trim());
    }
    if (groupId != null) {
      qw.eq(PaperEntity::getGroupId, groupId);
      if (folderId == null) {
        qw.isNull(PaperEntity::getFolderId);
      } else if (!folderId.trim().isEmpty()) {
        qw.eq(PaperEntity::getFolderId, folderId.trim());
      }
    }
    qw.orderByDesc(PaperEntity::getUpdatedAt);
    List<PaperEntity> list = paperMapper.selectList(qw);
    List<JsonNode> out = new ArrayList<>();
    for (PaperEntity e : list) {
      ObjectNode o = objectMapper.createObjectNode();
      o.put("id", e.getId());
      o.put("name", e.getName());
      o.put("type", e.getType());
      o.put("status", e.getStatus());
      o.put("groupId", e.getGroupId() == null ? GROUP_ALL : e.getGroupId());
      o.put("folderId", e.getFolderId());
      o.put("createdAt", e.getCreatedAt() == null ? null : DT.format(e.getCreatedAt()));
      o.put("updatedAt", e.getUpdatedAt() == null ? null : DT.format(e.getUpdatedAt()));
      o.put("totalScore", computeTotalScoreSafe(e.getContentJson()));
      out.add(o);
    }
    return out;
  }

  @Transactional
  @Override
  public void move(List<String> ids, Long groupId, String folderId) {
    if (ids == null || ids.isEmpty()) return;
    if (groupId == null) return;
    String fid = folderId == null || folderId.trim().isEmpty() ? null : folderId.trim();
    paperMapper.update(null, Wrappers.lambdaUpdate(PaperEntity.class)
        .set(PaperEntity::getGroupId, groupId)
        .set(PaperEntity::getFolderId, fid)
        .set(PaperEntity::getUpdatedAt, LocalDateTime.now())
        .in(PaperEntity::getId, ids));
  }

  @Override
  @Transactional
  public List<String> copy(List<String> ids, Long groupId, String folderId) {
    if (ids == null || ids.isEmpty()) return new ArrayList<>();
    if (groupId == null) return new ArrayList<>();
    String fid = folderId == null || folderId.trim().isEmpty() ? null : folderId.trim();
    LocalDateTime now = LocalDateTime.now();
    List<String> out = new ArrayList<>();
    for (String id : ids) {
      String sid = id == null ? "" : id.trim();
      if (sid.isEmpty()) continue;
      PaperEntity src = paperMapper.selectById(sid);
      if (src == null) continue;
      String nid = "pap-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
      PaperEntity dst = new PaperEntity();
      dst.setId(nid);
      dst.setName(String.valueOf(src.getName() == null ? "" : src.getName()).trim() + "-副本");
      dst.setType(src.getType());
      dst.setStatus("draft");
      dst.setGroupId(groupId);
      dst.setFolderId(fid);
      dst.setContentJson(src.getContentJson());
      dst.setMarkingJson(src.getMarkingJson());
      dst.setCreatedAt(now);
      dst.setUpdatedAt(now);
      paperMapper.insert(dst);
      out.add(nid);
    }
    return out;
  }

  @Override
  public JsonNode getStats(String paperId) {
    String pid = String.valueOf(paperId == null ? "" : paperId).trim();
    ObjectNode out = objectMapper.createObjectNode();
    out.put("paperId", pid);
    if (pid.isEmpty()) return out;

    PaperEntity p = paperMapper.selectById(pid);
    if (p != null) {
      out.put("paperName", String.valueOf(p.getName() == null ? "" : p.getName()));
      out.put("paperType", String.valueOf(p.getType() == null ? "" : p.getType()));
      out.put("paperStatus", String.valueOf(p.getStatus() == null ? "" : p.getStatus()));
      out.put("paperTotalScore", computeTotalScoreSafe(p.getContentJson()));
    } else {
      out.put("paperName", "");
      out.put("paperType", "");
      out.put("paperStatus", "");
      out.put("paperTotalScore", 0);
    }

    List<AssessmentEntity> assessments = assessmentMapper.selectList(Wrappers.lambdaQuery(AssessmentEntity.class)
        .eq(AssessmentEntity::getTestId, pid));
    Set<String> assessmentIds = new HashSet<>();
    if (assessments != null) {
      for (AssessmentEntity a : assessments) {
        if (a == null) continue;
        String aid = String.valueOf(a.getId() == null ? "" : a.getId()).trim();
        if (!aid.isEmpty()) assessmentIds.add(aid);
      }
    }
    out.put("assessmentCount", assessmentIds.size());

    if (assessmentIds.isEmpty()) {
      out.put("attemptCount", 0);
      out.put("submittedCount", 0);
      out.put("participantCount", 0);
      out.putNull("avgScore");
      out.putNull("avgScorePct");
      out.set("scoreDist", objectMapper.createArrayNode());
      return out;
    }

    List<AttemptEntity> attempts = attemptMapper.selectList(Wrappers.lambdaQuery(AttemptEntity.class)
        .in(AttemptEntity::getAssessmentId, assessmentIds));
    int attemptCount = attempts == null ? 0 : attempts.size();
    int submittedCount = 0;
    Set<String> users = new HashSet<>();
    BigDecimal sum = BigDecimal.ZERO;
    int scored = 0;
    double paperTotal = out.path("paperTotalScore").asDouble(0);

    int b0 = 0, b60 = 0, b70 = 0, b80 = 0, b90 = 0;
    if (attempts != null) {
      for (AttemptEntity at : attempts) {
        if (at == null) continue;
        String uid = String.valueOf(at.getUserId() == null ? "" : at.getUserId()).trim();
        if (!uid.isEmpty()) users.add(uid);
        if ("submitted".equalsIgnoreCase(String.valueOf(at.getStatus()))) submittedCount += 1;
        if (!"submitted".equalsIgnoreCase(String.valueOf(at.getStatus()))) continue;
        if (at.getTotalScore() == null) continue;
        BigDecimal ts = at.getTotalScore();
        sum = sum.add(ts);
        scored += 1;
        if (paperTotal > 0) {
          double pct = ts.doubleValue() * 100.0 / paperTotal;
          if (pct < 60) b0 += 1;
          else if (pct < 70) b60 += 1;
          else if (pct < 80) b70 += 1;
          else if (pct < 90) b80 += 1;
          else b90 += 1;
        }
      }
    }

    out.put("attemptCount", attemptCount);
    out.put("submittedCount", submittedCount);
    out.put("participantCount", users.size());
    if (scored <= 0) {
      out.putNull("avgScore");
      out.putNull("avgScorePct");
    } else {
      BigDecimal avg = sum.divide(BigDecimal.valueOf(scored), 2, RoundingMode.HALF_UP);
      out.put("avgScore", avg.doubleValue());
      if (paperTotal > 0) out.put("avgScorePct", avg.doubleValue() * 100.0 / paperTotal);
      else out.putNull("avgScorePct");
    }

    ArrayNode dist = objectMapper.createArrayNode();
    dist.add(distRow("0-59", b0));
    dist.add(distRow("60-69", b60));
    dist.add(distRow("70-79", b70));
    dist.add(distRow("80-89", b80));
    dist.add(distRow("90-100", b90));
    out.set("scoreDist", dist);
    return out;
  }

  private ObjectNode distRow(String label, int count) {
    ObjectNode o = objectMapper.createObjectNode();
    o.put("label", label);
    o.put("count", count);
    return o;
  }

  @Override
  @Transactional
  public void delete(String id) {
    if (id == null || id.trim().isEmpty()) return;
    paperMapper.deleteById(id.trim());
  }

  private double computeTotalScoreSafe(String paperJson) {
    try {
      if (paperJson == null || paperJson.trim().isEmpty()) return 0;
      JsonNode paper = objectMapper.readTree(paperJson);
      JsonNode questions = paper.get("questions");
      if (questions == null || !questions.isArray()) return 0;
      BigDecimal total = BigDecimal.ZERO;
      for (JsonNode q : questions) {
        if (q == null) continue;
        String qt = q.path("type").asText("");
        if ("material".equals(qt)) {
          JsonNode subs = q.get("subQuestions");
          if (subs != null && subs.isArray()) {
            for (JsonNode sq : subs) {
              total = total.add(new BigDecimal(sq.path("score").asText("0")));
            }
          }
        } else {
          total = total.add(new BigDecimal(q.path("score").asText("0")));
        }
      }
      return total.setScale(1, RoundingMode.HALF_UP).doubleValue();
    } catch (Exception ex) {
      return 0;
    }
  }
}
