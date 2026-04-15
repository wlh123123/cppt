package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentParticipantEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AttemptEntity;
import cn.zhijiaoqiao.cppt.domain.entity.MarkingRecordEntity;
import cn.zhijiaoqiao.cppt.domain.entity.MarkingTaskEntity;
import cn.zhijiaoqiao.cppt.dto.common.PageResp;
import cn.zhijiaoqiao.cppt.dto.assessment.MarkingSubmitReq;
import cn.zhijiaoqiao.cppt.dto.assessment.MarkingTaskListItemDto;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.AssessmentParticipantMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.AttemptMapper;
import cn.zhijiaoqiao.cppt.mapper.MarkingRecordMapper;
import cn.zhijiaoqiao.cppt.mapper.MarkingTaskMapper;
import cn.zhijiaoqiao.cppt.mapper.row.MarkingCandidateRow;
import cn.zhijiaoqiao.cppt.mapper.row.MarkingJobAggRow;
import cn.zhijiaoqiao.cppt.service.AssessmentService;
import cn.zhijiaoqiao.cppt.service.JobFitService;
import cn.zhijiaoqiao.cppt.service.MarkingService;
import cn.zhijiaoqiao.cppt.service.PaperService;
import cn.zhijiaoqiao.cppt.service.WrongItemService;
import cn.zhijiaoqiao.cppt.support.Authz;
import cn.zhijiaoqiao.cppt.support.RequestUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MarkingServiceImpl implements MarkingService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
  private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  private final MarkingTaskMapper taskMapper;
  private final MarkingRecordMapper recordMapper;
  private final AttemptMapper attemptMapper;
  private final AssessmentMapper assessmentMapper;
  private final AssessmentParticipantMapper participantMapper;
  private final PaperService paperService;
  private final JobFitService jobFitService;
  private final AssessmentService assessmentService;
  private final WrongItemService wrongItemService;
  private final ObjectMapper objectMapper;

  @Override
  public List<MarkingTaskListItemDto> listTasks(String status) {
    LambdaQueryWrapper<MarkingTaskEntity> qw = Wrappers.lambdaQuery(MarkingTaskEntity.class);
    if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
      qw.eq(MarkingTaskEntity::getStatus, status.trim());
    }
    qw.orderByDesc(MarkingTaskEntity::getUpdatedAt);
    List<MarkingTaskEntity> tasks = taskMapper.selectList(qw);
    List<MarkingTaskListItemDto> out = new ArrayList<>();
    for (MarkingTaskEntity t : tasks) {
      AttemptEntity at = attemptMapper.selectById(t.getAttemptId());
      AssessmentEntity as = assessmentMapper.selectById(t.getAssessmentId());
      MarkingTaskListItemDto dto = new MarkingTaskListItemDto();
      dto.setTaskId(t.getId());
      dto.setAssessmentId(t.getAssessmentId());
      dto.setAssessmentName(as == null ? null : as.getName());
      dto.setAttemptId(t.getAttemptId());
      dto.setStatus(t.getStatus());
      if (at != null) {
        dto.setStudentId(at.getUserId());
        dto.setStudentName(at.getUserId());
        dto.setClassName("");
        dto.setSubmittedAt(at.getSubmittedAt() == null ? null : DT.format(at.getSubmittedAt()));
        dto.setObjectiveScore(at.getObjectiveScore() == null ? null : at.getObjectiveScore().doubleValue());
        dto.setSubjectiveScore(at.getSubjectiveScore() == null ? null : at.getSubjectiveScore().doubleValue());
        dto.setTotalScore(at.getTotalScore() == null ? null : at.getTotalScore().doubleValue());
      }
      out.add(dto);
    }
    return out;
  }

  @Override
  public JsonNode getTaskDetail(Long taskId) {
    if (taskId == null) return null;
    MarkingTaskEntity t = taskMapper.selectById(taskId);
    if (t == null) return null;
    AttemptEntity at = attemptMapper.selectById(t.getAttemptId());
    AssessmentEntity as = assessmentMapper.selectById(t.getAssessmentId());
    JsonNode mp = as == null ? null : paperService.getMarkingPaper(as.getTestId());

    ObjectNode o = objectMapper.createObjectNode();
    o.put("taskId", t.getId());
    o.put("status", t.getStatus());
    o.put("assessmentId", t.getAssessmentId());
    o.put("assessmentName", as == null ? null : as.getName());
    if (at != null) {
      o.put("attemptId", at.getId());
      o.put("userId", at.getUserId());
      o.put("submittedAt", at.getSubmittedAt() == null ? null : DT.format(at.getSubmittedAt()));
      o.put("objectiveScore", at.getObjectiveScore() == null ? 0 : at.getObjectiveScore().doubleValue());
      o.put("subjectiveScore", at.getSubjectiveScore() == null ? 0 : at.getSubjectiveScore().doubleValue());
      o.put("totalScore", at.getTotalScore() == null ? 0 : at.getTotalScore().doubleValue());
      o.set("responses", parseJson(at.getAnswersJson()));
      o.set("markingScores", parseJson(at.getMarkingScoresJson()));
    }
    o.set("markingPaper", mp == null ? objectMapper.createObjectNode() : mp);
      o.put("taskStatus", t.getStatus());
      o.put("graderId", t.getGraderId());
      o.put("claimedAt", t.getClaimedAt() == null ? null : DT.format(t.getClaimedAt()));
    return o;
  }


  @Override
  public PageResp<JsonNode> pageJobs(String q, String status, String type, String dateStart, String dateEnd, Integer page, Integer pageSize, String sortKey, String sortDir) {
    // 阅卷任务列表（按测评维度聚合），支持分页+筛选+排序（用于真实生产的数据量）。
    int p = page == null ? 1 : Math.max(1, page);
    int ps = pageSize == null ? 20 : Math.max(1, Math.min(100, pageSize));
    String st = status == null || status.trim().isEmpty() ? "all" : status.trim();
    String tp = type == null || type.trim().isEmpty() ? "all" : type.trim();
    String sk = normalizeJobSortKey(sortKey);
    String sd = "asc".equalsIgnoreCase(String.valueOf(sortDir)) ? "asc" : "desc";

    LocalDateTime startAt = parseDateStart(dateStart);
    LocalDateTime endAt = parseDateEnd(dateEnd);

    long total = taskMapper.countJobs(trimOrNull(q), st, tp, startAt, endAt);
    long offset = (long) (p - 1) * ps;
    List<MarkingJobAggRow> rows = total <= 0
        ? new ArrayList<>()
        : taskMapper.selectJobPage(trimOrNull(q), st, tp, startAt, endAt, sk, sd, offset, ps);

    List<JsonNode> items = new ArrayList<>();
    for (MarkingJobAggRow r : rows) {
      ObjectNode o = objectMapper.createObjectNode();
      o.put("assessmentId", String.valueOf(r.getAssessmentId()));
      o.put("assessmentName", r.getAssessmentName());
      o.put("type", r.getType());
      o.put("scope", r.getScope());
      o.put("className", r.getClassName() == null ? "" : r.getClassName());
      o.put("majorName", r.getMajorName() == null ? "" : r.getMajorName());
      o.put("startAt", r.getStartAt() == null ? null : DT.format(r.getStartAt()));
      o.put("endAt", r.getEndAt() == null ? null : DT.format(r.getEndAt()));
      o.put("pendingCount", r.getPendingCount());
      o.put("reviewedCount", Math.max(0, r.getTotalCount() - r.getPendingCount()));
      o.put("status", (r.getPendingCount() > 0) ? "unfinished" : "done");
      o.put("updatedAt", r.getUpdatedAt() == null ? null : DT.format(r.getUpdatedAt()));
      items.add(o);
    }

    PageResp<JsonNode> resp = new PageResp<>();
    resp.setPage(p);
    resp.setPageSize(ps);
    resp.setTotal(total);
    resp.setItems(items);
    return resp;
  }

  @Override
  public JsonNode getJobOverview(String assessmentId) {
    // 阅卷详情页头部概览：测评信息 + 需批阅/已批阅统计。
    String aid = assessmentId == null ? "" : assessmentId.trim();
    AssessmentEntity as = aid.isEmpty() ? null : assessmentMapper.selectById(aid);
    if (as == null) return objectMapper.createObjectNode();
    long pending = taskMapper.selectCount(Wrappers.lambdaQuery(MarkingTaskEntity.class)
        .eq(MarkingTaskEntity::getAssessmentId, as.getId())
        .in(MarkingTaskEntity::getStatus, java.util.Arrays.asList("pending", "in_progress")));
    long totalTasks = taskMapper.selectCount(Wrappers.lambdaQuery(MarkingTaskEntity.class)
        .eq(MarkingTaskEntity::getAssessmentId, as.getId()));
    long reviewed = Math.max(0, totalTasks - pending);

    ObjectNode o = objectMapper.createObjectNode();
    o.put("assessmentId", as.getId());
    o.put("assessmentName", as.getName());
    o.put("type", as.getType());
    o.put("scope", as.getScope());
    o.put("startAt", as.getStartAt() == null ? null : DT.format(as.getStartAt()));
    o.put("endAt", as.getEndAt() == null ? null : DT.format(as.getEndAt()));
    o.put("pendingCount", pending);
    o.put("reviewedCount", reviewed);
    o.put("needMarking", as.getNeedMarking() != null && as.getNeedMarking() == 1);
    o.put("markingCompleted", pending <= 0 && totalTasks > 0);
    return o;
  }

  @Override
  public PageResp<JsonNode> pageCandidates(String assessmentId, String q, String status, Integer page, Integer pageSize, String sortKey, String sortDir) {
    // 阅卷详情（学生列表）：真实生产模式下，必须由数据库驱动分页/筛选/排序（避免一次性加载全量参与人/作答）。
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) {
      PageResp<JsonNode> empty = new PageResp<>();
      empty.setPage(1);
      empty.setPageSize(20);
      empty.setTotal(0);
      empty.setItems(new ArrayList<>());
      return empty;
    }
    AssessmentEntity as = assessmentMapper.selectById(aid);
    if (as == null) {
      PageResp<JsonNode> empty = new PageResp<>();
      empty.setPage(1);
      empty.setPageSize(20);
      empty.setTotal(0);
      empty.setItems(new ArrayList<>());
      return empty;
    }

    int scopeV = 0;
    try {
      String rawStats = as.getStatsJson();
      if (rawStats != null && !rawStats.trim().isEmpty()) {
        JsonNode n = objectMapper.readTree(rawStats);
        scopeV = Math.max(0, n.path("scopeVersionLocked").asInt(0));
      }
    } catch (Exception ignored) {
    }
    if (scopeV <= 0) {
      Integer mv = participantMapper.selectMaxScopeVersion(aid);
      scopeV = mv == null ? 0 : Math.max(0, mv);
    }

    // 平滑升级：老数据可能只有 assessment.participantsJson，没有写入 assessment_participant 表。
    // 若发现参与人表为空，则尝试从 participantsJson 回填一次（不影响新数据写入策略）。
    try {
      Long cnt = participantMapper.selectCount(Wrappers.lambdaQuery(AssessmentParticipantEntity.class)
          .eq(AssessmentParticipantEntity::getAssessmentId, aid)
          .eq(AssessmentParticipantEntity::getScopeVersion, scopeV));
      if (cnt != null && cnt <= 0) {
        String raw = as.getParticipantsJson();
        if (raw != null && !raw.trim().isEmpty()) {
          JsonNode arr = objectMapper.readTree(raw);
          if (arr != null && arr.isArray() && arr.size() > 0) {
            List<AssessmentParticipantEntity> items = new ArrayList<>();
            for (JsonNode p0 : arr) {
              if (p0 == null || !p0.isObject()) continue;
              String uid = p0.path("id").asText("");
              if (uid == null || uid.trim().isEmpty()) continue;
              AssessmentParticipantEntity pe = new AssessmentParticipantEntity();
              pe.setAssessmentId(aid);
              pe.setScopeVersion(scopeV);
              pe.setUserId(uid.trim());
              pe.setName(p0.path("name").asText(null));
              pe.setCode(p0.path("code").asText(null));
              pe.setClassName(p0.path("className").asText(null));
              pe.setMajorName(p0.path("majorName").asText(null));
              items.add(pe);
            }
            if (!items.isEmpty()) {
              int batchSize = 500;
              for (int i = 0; i < items.size(); i += batchSize) {
                participantMapper.insertBatch(items.subList(i, Math.min(i + batchSize, items.size())));
              }
            }
          }
        }
      }
    } catch (Exception ignored) {
    }

    int p = page == null ? 1 : Math.max(1, page);
    int ps = pageSize == null ? 20 : Math.max(1, Math.min(100, pageSize));
    String st = status == null || status.trim().isEmpty() ? "all" : status.trim();
    String sk = normalizeCandidateSortKey(sortKey);
    String sd = "asc".equalsIgnoreCase(String.valueOf(sortDir)) ? "asc" : "desc";
    String query = trimOrNull(q);

    long total = participantMapper.countCandidates(aid, scopeV, query, st);
    long offset = (long) (p - 1) * ps;
    List<MarkingCandidateRow> rows = total <= 0
        ? new ArrayList<>()
        : participantMapper.selectCandidatePage(aid, scopeV, query, st, sk, sd, offset, ps);

    List<JsonNode> items = new ArrayList<>();
    for (MarkingCandidateRow r : rows) {
      ObjectNode o = objectMapper.createObjectNode();
      o.put("userId", r.getUserId());
      o.put("name", r.getName() == null || r.getName().trim().isEmpty() ? r.getUserId() : r.getName());
      o.put("code", r.getCode() == null ? "" : r.getCode());
      o.put("className", r.getClassName() == null ? "" : r.getClassName());
      o.put("majorName", r.getMajorName() == null ? "" : r.getMajorName());
      o.put("status", r.getStatus() == null ? "unfinished" : r.getStatus());
      o.put("submittedAt", r.getSubmittedAt() == null ? "" : DT.format(r.getSubmittedAt()));
      if (r.getScore() == null) o.putNull("score");
      else o.put("score", r.getScore().doubleValue());
      if (r.getTaskId() == null) o.putNull("taskId");
      else o.put("taskId", r.getTaskId());
      if (r.getAttemptId() == null) o.putNull("attemptId");
      else o.put("attemptId", r.getAttemptId());
      items.add(o);
    }

    PageResp<JsonNode> resp = new PageResp<>();
    resp.setPage(p);
    resp.setPageSize(ps);
    resp.setTotal(total);
    resp.setItems(items);
    return resp;
  }

  @Override
  @Transactional
  public JsonNode claimTask(Long taskId, String graderId) {
    Authz.requireTeacher();
    String gid = graderId == null ? "" : graderId.trim();
    if (gid.isEmpty()) gid = RequestUser.getUserId();
    if (gid.isEmpty()) throw new BusinessException(40060, "graderId 不能为空");
    int ok = taskMapper.claimAtomic(taskId, gid);
    if (ok <= 0) {
      MarkingTaskEntity cur = taskMapper.selectById(taskId);
      if (cur == null) return objectMapper.createObjectNode();
      if ("done".equalsIgnoreCase(String.valueOf(cur.getStatus()))) throw new BusinessException(40960, "任务已完成，不能再领取");
      String owner = cur.getGraderId() == null ? "" : cur.getGraderId().trim();
      if (!owner.isEmpty() && !owner.equals(gid)) throw new BusinessException(40961, "任务已被其他阅卷人领取");
      throw new BusinessException(40962, "领取失败");
    }
    MarkingTaskEntity t = taskMapper.selectById(taskId);
    if (t == null) return objectMapper.createObjectNode();

    ObjectNode out = objectMapper.createObjectNode();
    out.put("taskId", t.getId());
    out.put("status", t.getStatus());
    out.put("graderId", t.getGraderId());
    out.put("claimedAt", t.getClaimedAt() == null ? null : DT.format(t.getClaimedAt()));
    return out;
  }

  @Override
  @Transactional
  public JsonNode saveDraft(Long taskId, MarkingSubmitReq req) {
    Authz.requireTeacher();
    // 阅卷工作台的“延迟保存”：
    // - 仅保存评分草稿到 attempt.markingScoresJson 并回写主观分/总分
    // - 不写入阅卷记录、不改变任务状态（仍为 pending）
    MarkingTaskEntity t = taskMapper.selectById(taskId);
    if (t == null) return objectMapper.createObjectNode();
    AttemptEntity at = attemptMapper.selectById(t.getAttemptId());
    if (at == null) return objectMapper.createObjectNode();

    if ("done".equalsIgnoreCase(String.valueOf(t.getStatus()))) {
      throw new BusinessException(40940, "任务已完成，不能再保存草稿");
    }
    String gid = req == null ? "" : String.valueOf(req.getGraderId() == null ? "" : req.getGraderId()).trim();
    if (gid.isEmpty()) gid = RequestUser.getUserId();
    if (!gid.isEmpty()) {
      int ok = taskMapper.claimAtomic(taskId, gid);
      if (ok <= 0) throw new BusinessException(40941, "任务已被其他阅卷人领取");
    }

    BigDecimal subjective = sumScores(req.getScores());
    at.setMarkingScoresJson(req.getScores() == null ? null : req.getScores().toString());
    at.setSubjectiveScore(subjective);
    BigDecimal obj = at.getObjectiveScore() == null ? BigDecimal.ZERO : at.getObjectiveScore();
    at.setTotalScore(obj.add(subjective).setScale(2, RoundingMode.HALF_UP));
    attemptMapper.updateById(at);

    ObjectNode out = objectMapper.createObjectNode();
    out.put("taskId", t.getId());
    out.put("attemptId", at.getId());
    out.put("subjectiveScore", at.getSubjectiveScore() == null ? 0 : at.getSubjectiveScore().doubleValue());
    out.put("totalScore", at.getTotalScore() == null ? 0 : at.getTotalScore().doubleValue());
    out.set("markingScores", parseJson(at.getMarkingScoresJson()));
    return out;
  }

  @Override
  @Transactional
  public void submitMarking(Long taskId, MarkingSubmitReq req) {
    Authz.requireTeacher();
    MarkingTaskEntity t = taskMapper.selectById(taskId);
    if (t == null) return;
    AttemptEntity at = attemptMapper.selectById(t.getAttemptId());
    if (at == null) return;
    AssessmentEntity as = assessmentMapper.selectById(t.getAssessmentId());
    if (as == null) return;
    String gid = req == null ? "" : String.valueOf(req.getGraderId() == null ? "" : req.getGraderId()).trim();
    if (gid.isEmpty()) gid = RequestUser.getUserId();
    if (gid.isEmpty()) throw new BusinessException(40061, "graderId 不能为空");
    int ok = taskMapper.claimAtomic(taskId, gid);
    if (ok <= 0) throw new BusinessException(40942, "任务已被其他阅卷人领取");

    BigDecimal subjective = sumScores(req.getScores());

    MarkingRecordEntity r = new MarkingRecordEntity();
    r.setTaskId(taskId);
    r.setGraderId(req.getGraderId());
    r.setScoresJson(req.getScores().toString());
    r.setTotalScore(subjective);
    r.setCommentText(req.getComment());
    recordMapper.insert(r);

    at.setMarkingScoresJson(req.getScores() == null ? null : req.getScores().toString());
    at.setSubjectiveScore(subjective);
    BigDecimal obj = at.getObjectiveScore() == null ? BigDecimal.ZERO : at.getObjectiveScore();
    at.setTotalScore(obj.add(subjective).setScale(2, RoundingMode.HALF_UP));

    try {
      if ("job".equalsIgnoreCase(String.valueOf(as.getType()))) {
        JsonNode paper = paperService.getPaper(as.getTestId());
        String modelId = paper == null ? null : paper.path("modelId").asText(null);
        JsonNode mp = paperService.getMarkingPaper(as.getTestId());
        JsonNode responses = parseJson(at.getAnswersJson());
        JsonNode jf = jobFitService.computeJobFit(modelId, mp, responses, req.getScores());
        if (jf != null && !jf.isNull()) {
          at.setJobFitJson(jf.toString());
          at.setFitOverall(new BigDecimal(jf.path("fitOverall").asText("0")).setScale(2, RoundingMode.HALF_UP));
          at.setCoveragePct(new BigDecimal(jf.path("coveragePct").asText("0")).setScale(2, RoundingMode.HALF_UP));
        }
      }
    } catch (Exception ignored) {
    }
    attemptMapper.updateById(at);
    try {
      JsonNode mp = paperService.getMarkingPaper(as.getTestId());
      JsonNode responses = parseJson(at.getAnswersJson());
      wrongItemService.refreshByAttempt(as.getId(), at.getUserId(), at.getId(), mp, responses, req.getScores());
    } catch (Exception ignored) {
    }

    t.setStatus("done");
    t.setCompletedAt(LocalDateTime.now());
    taskMapper.updateById(t);

    syncAssessmentStatsAfterMarking(as, at);
    try {
      assessmentService.recomputeStats(as.getId());
    } catch (Exception ignored) {
    }
  }

  @Override
  @Transactional
  public void resetToPending(Long taskId) {
    Authz.requireTeacher();
    // 重新批阅：
    // - 将任务置回 pending
    // - 清空主观题评分与胜任度等派生结果
    MarkingTaskEntity t = taskMapper.selectById(taskId);
    if (t == null) return;
    AttemptEntity at = attemptMapper.selectById(t.getAttemptId());
    if (at == null) return;
    AssessmentEntity as = assessmentMapper.selectById(t.getAssessmentId());
    if (as == null) return;

    t.setStatus("pending");
    t.setGraderId(null);
    t.setClaimedAt(null);
    t.setCompletedAt(null);
    taskMapper.updateById(t);

    at.setMarkingScoresJson(null);
    at.setSubjectiveScore(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
    BigDecimal obj = at.getObjectiveScore() == null ? BigDecimal.ZERO : at.getObjectiveScore();
    at.setTotalScore(obj.setScale(2, RoundingMode.HALF_UP));
    at.setJobFitJson(null);
    at.setFitOverall(null);
    at.setCoveragePct(null);
    attemptMapper.updateById(at);

    try {
      ObjectNode stats = loadStatsAsObjectNode(as);
      ArrayNode people = getOrInitPeople(stats);
      ObjectNode p = findOrAppendPerson(people, at.getUserId());
      p.put("id", at.getUserId());
      if (!p.hasNonNull("name")) p.put("name", at.getUserId());
      p.put("status", "submitted");
      p.put("reviewed", false);
      p.put("marked", false);

      stats.put("markingCompleted", false);
      stats.put("runStatus", "marking");
      stats.put("status", "marking");
      as.setStatsJson(stats.toString());
      assessmentMapper.updateById(as);
    } catch (Exception ignored) {
    }
  }

  private JsonNode parseJson(String raw) {
    if (raw == null || raw.trim().isEmpty()) return objectMapper.createArrayNode();
    try {
      return objectMapper.readTree(raw);
    } catch (Exception ex) {
      return objectMapper.createArrayNode();
    }
  }

  private static BigDecimal sumScores(JsonNode scores) {
    if (scores == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    BigDecimal total = BigDecimal.ZERO;
    if (scores.isArray()) {
      for (JsonNode s : scores) {
        total = total.add(new BigDecimal(s.path("score").asText("0")));
      }
    } else if (scores.isObject()) {
      Iterator<String> it = scores.fieldNames();
      while (it.hasNext()) {
        String k = it.next();
        JsonNode v = scores.get(k);
        if (v == null) continue;
        total = total.add(new BigDecimal(v.asText("0")));
      }
    }
    return total.setScale(2, RoundingMode.HALF_UP);
  }

  private static String trimOrNull(String s) {
    if (s == null) return null;
    String v = s.trim();
    return v.isEmpty() ? null : v;
  }

  private static String normalizeJobSortKey(String s) {
    String k = String.valueOf(s == null ? "" : s).trim();
    if ("endAt".equals(k) || "startAt".equals(k) || "pending".equals(k) || "name".equals(k)) return k;
    return "updatedAt";
  }

  private static String normalizeCandidateSortKey(String s) {
    String k = String.valueOf(s == null ? "" : s).trim();
    if ("score".equals(k) || "status".equals(k) || "submittedAt".equals(k)) return k;
    return "submittedAt";
  }

  private static LocalDateTime parseDateStart(String s) {
    String v = s == null ? "" : s.trim();
    if (v.isEmpty()) return null;
    try {
      LocalDate d = LocalDate.parse(v, D);
      return d.atStartOfDay();
    } catch (Exception ignored) {
      return null;
    }
  }

  private static LocalDateTime parseDateEnd(String s) {
    String v = s == null ? "" : s.trim();
    if (v.isEmpty()) return null;
    try {
      LocalDate d = LocalDate.parse(v, D);
      return d.atTime(23, 59, 59);
    } catch (Exception ignored) {
      return null;
    }
  }

  private Map<String, ObjectNode> loadParticipants(AssessmentEntity as) {
    Map<String, ObjectNode> map = new LinkedHashMap<>();
    String raw = as.getParticipantsJson();
    if (raw == null || raw.trim().isEmpty()) return map;
    try {
      JsonNode n = objectMapper.readTree(raw);
      if (n == null || !n.isArray()) return map;
      for (JsonNode x : n) {
        if (x == null || !x.isObject()) continue;
        String id = x.path("id").asText("");
        if (id.trim().isEmpty()) continue;
        map.put(id, (ObjectNode) x);
      }
    } catch (Exception ignored) {
    }
    return map;
  }

  private ObjectNode buildCandidateNode(ObjectNode p0, AttemptEntity at, MarkingTaskEntity task) {
    ObjectNode o = objectMapper.createObjectNode();
    String uid = p0.path("id").asText("");
    o.put("userId", uid);
    o.put("name", p0.path("name").asText(uid));
    o.put("code", p0.path("code").asText(""));
    o.put("className", p0.path("className").asText(""));
    o.put("majorName", p0.path("majorName").asText(""));

    String uiStatus;
    if (at == null || !"submitted".equalsIgnoreCase(String.valueOf(at.getStatus()))) {
      uiStatus = "unfinished";
    } else if (task != null && "pending".equalsIgnoreCase(String.valueOf(task.getStatus()))) {
      uiStatus = "to_review";
    } else {
      uiStatus = "done";
    }
    o.put("status", uiStatus);

    o.put("submittedAt", at == null || at.getSubmittedAt() == null ? "" : DT.format(at.getSubmittedAt()));
    o.put("score", at == null || at.getTotalScore() == null ? null : at.getTotalScore().doubleValue());
    o.put("taskId", task == null ? null : task.getId());
    o.put("attemptId", at == null ? null : at.getId());
    return o;
  }

  private int statusOrder(String s) {
    // 排序口径：待批阅优先，其次完成，最后待提交。
    String v = String.valueOf(s == null ? "" : s);
    if ("to_review".equals(v)) return 0;
    if ("done".equals(v)) return 1;
    if ("unfinished".equals(v)) return 2;
    return 9;
  }

  private int compareCandidate(ObjectNode a, ObjectNode b, String sortKey, String sortDir) {
    int dir = "asc".equalsIgnoreCase(sortDir) ? 1 : -1;
    if ("status".equals(sortKey)) {
      int x = Integer.compare(statusOrder(a.path("status").asText("")), statusOrder(b.path("status").asText("")));
      if (x != 0) return x * dir;
    }
    if ("score".equals(sortKey)) {
      double av = a.path("score").asDouble(Double.NaN);
      double bv = b.path("score").asDouble(Double.NaN);
      boolean aOk = Double.isFinite(av);
      boolean bOk = Double.isFinite(bv);
      if (aOk != bOk) return aOk ? -1 : 1;
      if (aOk) {
        int x = Double.compare(av, bv);
        if (x != 0) return x * dir;
      }
    }
    if ("submittedAt".equals(sortKey)) {
      String as = a.path("submittedAt").asText("");
      String bs = b.path("submittedAt").asText("");
      int x = as.compareTo(bs);
      if (x != 0) return x * dir;
    }
    // 默认二级排序：最近提交优先（降序）
    String as = a.path("submittedAt").asText("");
    String bs = b.path("submittedAt").asText("");
    int x = bs.compareTo(as);
    if (x != 0) return x;
    return a.path("userId").asText("").compareTo(b.path("userId").asText(""));
  }

  /**
   * 同步 stats_json：
   * - 标记考生已阅卷（reviewed/marked）
   * - 回写总分 score
   * - 若该测评不存在 pending 阅卷任务，则标记 markingCompleted=true 并将 runStatus/status 置为 ended
   */
  private void syncAssessmentStatsAfterMarking(AssessmentEntity as, AttemptEntity at) {
    try {
      ObjectNode stats = loadStatsAsObjectNode(as);
      ArrayNode people = getOrInitPeople(stats);
      ObjectNode p = findOrAppendPerson(people, at.getUserId());
      p.put("id", at.getUserId());
      if (!p.hasNonNull("name")) {
        p.put("name", at.getUserId());
      }
      p.put("status", "submitted");
      p.put("reviewed", true);
      p.put("marked", true);
      // 回写得分：遵循测评配置的 attemptStrategy（best/last）
      double newScore = at.getTotalScore() == null ? 0 : at.getTotalScore().doubleValue();
      String strategy = String.valueOf(stats.path("attemptStrategy").asText("last")).toLowerCase();
      if ("best".equals(strategy)) {
        double oldScore = p.path("score").asDouble(0);
        p.put("score", Math.max(oldScore, newScore));
      } else {
        p.put("score", newScore);
      }

      Long pending = taskMapper.selectCount(Wrappers.lambdaQuery(MarkingTaskEntity.class)
          .eq(MarkingTaskEntity::getAssessmentId, as.getId())
          .eq(MarkingTaskEntity::getStatus, "pending"));
      boolean markingCompleted = pending == null || pending <= 0;
      stats.put("markingCompleted", markingCompleted);
      if (markingCompleted) {
        stats.put("runStatus", "ended");
        stats.put("status", "ended");
      } else {
        stats.put("runStatus", "marking");
        stats.put("status", "marking");
      }

      as.setStatsJson(stats.toString());
      assessmentMapper.updateById(as);
    } catch (Exception ignored) {
    }
  }

  private ObjectNode loadStatsAsObjectNode(AssessmentEntity as) {
    if (as.getStatsJson() != null && !as.getStatsJson().trim().isEmpty()) {
      try {
        JsonNode n = objectMapper.readTree(as.getStatsJson());
        if (n != null && n.isObject()) return (ObjectNode) n;
      } catch (Exception ignored) {
      }
    }
    ObjectNode o = objectMapper.createObjectNode();
    o.put("id", as.getId());
    o.put("name", as.getName());
    o.put("type", as.getType());
    o.put("runStatus", as.getStatus());
    o.put("scoreStatus", "unpublished");
    o.put("status", as.getStatus());
    o.set("people", objectMapper.createArrayNode());
    return o;
  }

  private ArrayNode getOrInitPeople(ObjectNode stats) {
    JsonNode n = stats.get("people");
    if (n != null && n.isArray()) return (ArrayNode) n;
    ArrayNode arr = objectMapper.createArrayNode();
    stats.set("people", arr);
    return arr;
  }

  private ObjectNode findOrAppendPerson(ArrayNode people, String userId) {
    for (JsonNode n : people) {
      if (n != null && n.isObject() && userId.equals(n.path("id").asText())) {
        return (ObjectNode) n;
      }
    }
    ObjectNode p = objectMapper.createObjectNode();
    people.add(p);
    return p;
  }
}
