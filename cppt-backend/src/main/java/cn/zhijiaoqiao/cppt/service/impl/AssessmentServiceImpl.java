package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentParticipantEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AttemptEntity;
import cn.zhijiaoqiao.cppt.domain.entity.MarkingRecordEntity;
import cn.zhijiaoqiao.cppt.domain.entity.MarkingTaskEntity;
import cn.zhijiaoqiao.cppt.dto.assessment.AssessmentUpsertReq;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptDetailDto;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptListItemDto;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptSubmitReq;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.AssessmentParticipantMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.AttemptMapper;
import cn.zhijiaoqiao.cppt.mapper.MarkingRecordMapper;
import cn.zhijiaoqiao.cppt.mapper.MarkingTaskMapper;
import cn.zhijiaoqiao.cppt.mapper.WrongItemMapper;
import cn.zhijiaoqiao.cppt.service.AssessmentScopeService;
import cn.zhijiaoqiao.cppt.service.AssessmentService;
import cn.zhijiaoqiao.cppt.service.JobFitService;
import cn.zhijiaoqiao.cppt.service.PaperService;
import cn.zhijiaoqiao.cppt.service.PersonalityService;
import cn.zhijiaoqiao.cppt.service.WrongItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final AssessmentMapper assessmentMapper;
  private final AssessmentParticipantMapper participantMapper;
  private final AttemptMapper attemptMapper;
  private final MarkingTaskMapper markingTaskMapper;
  private final MarkingRecordMapper markingRecordMapper;
  private final AssessmentScopeService scopeService;
  private final PaperService paperService;
  private final JobFitService jobFitService;
  private final WrongItemService wrongItemService;
  private final PersonalityService personalityService;
  private final WrongItemMapper wrongItemMapper;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional
  public void upsert(AssessmentUpsertReq req) {
    AssessmentEntity e = assessmentMapper.selectById(req.getId());
    if (e == null) {
      e = new AssessmentEntity();
      e.setId(req.getId());
    }
    e.setName(req.getName());
    e.setType(req.getType());
    e.setRequired(Boolean.TRUE.equals(req.getRequired()) ? 1 : 0);
    e.setScope(req.getScope());
    e.setStatus(req.getStatus());
    e.setTestType(req.getTestType());
    e.setTestId(req.getTestId());
    e.setTestName(req.getTestName());
    e.setNeedMarking(Boolean.TRUE.equals(req.getNeedMarking()) ? 1 : 0);
    e.setParticipantsJson(req.getParticipants().toString());
    e.setStatsJson(mergeStatsJson(e.getStatsJson(), req.getRaw()));
    e.setStartAt(parseDt(req.getStartAt()));
    e.setEndAt(parseDt(req.getEndAt()));

    if (assessmentMapper.selectById(e.getId()) == null) {
      assessmentMapper.insert(e);
    } else {
      assessmentMapper.updateById(e);
    }

    // 真实生产：参与人列表落库为独立表，支撑阅卷/统计的分页查询与索引检索。
    syncParticipants(e.getId(), req.getParticipants());
  }

  private void syncParticipants(String assessmentId, JsonNode participants) {
    if (assessmentId == null || assessmentId.trim().isEmpty()) return;
    if (participants == null || !participants.isArray() || participants.size() == 0) return;
    participantMapper.deleteByAssessmentIdAndVersion(assessmentId, 0);

    List<AssessmentParticipantEntity> items = new ArrayList<>();
    participants.forEach(p -> {
      if (p == null || !p.isObject()) return;
      String uid = p.path("id").asText("");
      if (uid == null || uid.trim().isEmpty()) return;
      AssessmentParticipantEntity e = new AssessmentParticipantEntity();
      e.setAssessmentId(assessmentId);
      e.setScopeVersion(0);
      e.setUserId(uid.trim());
      e.setName(p.path("name").asText(null));
      e.setCode(p.path("code").asText(null));
      e.setClassName(p.path("className").asText(null));
      e.setMajorName(p.path("majorName").asText(null));
      items.add(e);
    });
    if (items.isEmpty()) return;

    int batchSize = 500;
    for (int i = 0; i < items.size(); i += batchSize) {
      List<AssessmentParticipantEntity> sub = items.subList(i, Math.min(i + batchSize, items.size()));
      participantMapper.insertBatch(sub);
    }
  }

  @Override
  public List<JsonNode> list() {
    List<AssessmentEntity> list = assessmentMapper.selectList(
        Wrappers.lambdaQuery(AssessmentEntity.class).orderByDesc(AssessmentEntity::getUpdatedAt));
    List<JsonNode> out = new ArrayList<>();
    for (AssessmentEntity e : list) {
      out.add(toDto(e, false));
    }
    return out;
  }

  @Override
  public JsonNode get(String id) {
    AssessmentEntity e = assessmentMapper.selectById(id);
    if (e == null) {
      return null;
    }
    return toDto(e, true);
  }

  @Override
  @Transactional
  public void updateStatus(String id, String status) {
    AssessmentEntity e = assessmentMapper.selectById(id);
    if (e == null) {
      return;
    }
    // 状态写入：
    // - status 字段用于后端快速筛选
    // - stats_json.runStatus/status 用于前端展示与业务校验（提交作答/发布成绩等）
    String next = status == null ? "" : status.trim();
    if (next.isEmpty()) return;
    e.setStatus(next);
    ObjectNode stats = loadOrInitStats(e);
    stats.put("runStatus", next);
    stats.put("status", next);

    // 关键状态的时间/标志同步：
    // - in_progress：若未设置 startAt，则用当前时间作为开始时间（便于“手动开始”）
    // - ended：若未设置 endAt，则用当前时间作为结束时间；并尝试标记 markingCompleted
    if ("in_progress".equalsIgnoreCase(next)) {
      if (stats.path("scopeVersionLocked").asInt(0) <= 0) {
        throw new BusinessException(40921, "未锁定发布范围版本，请先生成快照名册");
      }
      if (e.getStartAt() == null) {
        e.setStartAt(LocalDateTime.now());
      }
      if (e.getStartAt() != null) stats.put("startAt", DT.format(e.getStartAt()));
    }
    if ("ended".equalsIgnoreCase(next)) {
      if (e.getEndAt() == null) {
        e.setEndAt(LocalDateTime.now());
      }
      if (e.getEndAt() != null) stats.put("endAt", DT.format(e.getEndAt()));
      boolean needMarking = Objects.equals(e.getNeedMarking(), 1);
      if (!needMarking) {
        stats.put("markingCompleted", true);
      } else {
        Long pending = markingTaskMapper.selectCount(Wrappers.lambdaQuery(MarkingTaskEntity.class)
            .eq(MarkingTaskEntity::getAssessmentId, e.getId())
            .in(MarkingTaskEntity::getStatus, java.util.Arrays.asList("pending", "in_progress")));
        stats.put("markingCompleted", pending == null || pending <= 0);
      }
    }
    e.setStatsJson(stats.toString());
    assessmentMapper.updateById(e);
  }

  @Override
  @Transactional
  public void updateScoreStatus(String id, String scoreStatus) {
    AssessmentEntity e = assessmentMapper.selectById(id);
    if (e == null) return;
    ObjectNode stats = loadOrInitStats(e);
    String next = "published".equalsIgnoreCase(scoreStatus) ? "published" : "unpublished";
    // 需求文档 5.1.1.26 / 5.2.1.2：
    // - 成绩发布必须满足：测评已结束；若存在主观题则需全部阅卷完成。
    // - 学生端成绩可见性以 scoreStatus=published 为准。
    if ("published".equals(next)) {
      String runStatus = stats.path("runStatus").asText(stats.path("status").asText(String.valueOf(e.getStatus())));
      LocalDateTime endAt = e.getEndAt();
      LocalDateTime now = LocalDateTime.now();
      boolean endedByStatus = "ended".equalsIgnoreCase(runStatus) || "score_published".equalsIgnoreCase(runStatus);
      boolean endedByTime = endAt != null && !now.isBefore(endAt);
      if (!endedByStatus && !endedByTime) {
        throw new BusinessException(40930, "测评未结束，不能发布成绩");
      }
      boolean needMarking = Objects.equals(e.getNeedMarking(), 1) || stats.path("needMarking").asBoolean(false);
      if (needMarking) {
        Long pending = markingTaskMapper.selectCount(Wrappers.lambdaQuery(MarkingTaskEntity.class)
            .eq(MarkingTaskEntity::getAssessmentId, e.getId())
            .in(MarkingTaskEntity::getStatus, java.util.Arrays.asList("pending", "in_progress")));
        if (pending != null && pending > 0) {
          throw new BusinessException(40931, "存在未完成阅卷，不能发布成绩");
        }
        stats.put("markingCompleted", true);
      }
    }
    stats.put("scoreStatus", next);
    if ("published".equals(next)) {
      stats.put("status", "score_published");
    } else {
      stats.put("status", stats.path("runStatus").asText(stats.path("status").asText("unpublished")));
    }
    e.setStatsJson(stats.toString());
    assessmentMapper.updateById(e);
  }

  @Override
  public JsonNode getMarkingPaperByAssessmentId(String assessmentId) {
    AssessmentEntity a = assessmentMapper.selectById(assessmentId);
    if (a == null) {
      return null;
    }
    return paperService.getMarkingPaper(a.getTestId());
  }

  @Override
  @Transactional
  public JsonNode submitAttempt(String assessmentId, AttemptSubmitReq req) {
    AssessmentEntity a = assessmentMapper.selectById(assessmentId);
    if (a == null) {
      return null;
    }
    ObjectNode stats = loadOrInitStats(a);
    validateCanSubmit(stats);
    enforceAttemptLimit(assessmentId, req.getUserId(), stats);

    JsonNode mp = paperService.getMarkingPaper(a.getTestId());
    BigDecimal objective = scoreObjective(mp, req.getResponses());
    AttemptEntity at = new AttemptEntity();
    at.setAssessmentId(assessmentId);
    at.setUserId(req.getUserId());
    at.setStatus("submitted");
    at.setStartedAt(null);
    at.setSubmittedAt(LocalDateTime.now());
    at.setObjectiveScore(objective);
    at.setSubjectiveScore(new BigDecimal("0.00"));
    at.setTotalScore(objective);
    at.setAnswersJson(req.getResponses().toString());
    at.setMarkingScoresJson(objectMapper.createObjectNode().toString());
    attemptMapper.insert(at);
    scopeService.ensureParticipantSnapshot(assessmentId, null, req.getUserId());

    try {
      if ("job".equalsIgnoreCase(String.valueOf(a.getType()))) {
        JsonNode paper = paperService.getPaper(a.getTestId());
        String modelId = paper == null ? null : paper.path("modelId").asText(null);
        JsonNode jf = jobFitService.computeJobFit(modelId, mp, req.getResponses(), objectMapper.createObjectNode());
        if (jf != null && !jf.isNull()) {
          at.setJobFitJson(jf.toString());
          BigDecimal fitOverall = new BigDecimal(jf.path("fitOverall").asText("0")).setScale(2, RoundingMode.HALF_UP);
          BigDecimal cov = new BigDecimal(jf.path("coveragePct").asText("0")).setScale(2, RoundingMode.HALF_UP);
          at.setFitOverall(fitOverall);
          at.setCoveragePct(cov);
          attemptMapper.updateById(at);
        }
      }
    } catch (Exception ignored) {
    }
    try {
      wrongItemService.refreshByAttempt(assessmentId, req.getUserId(), at.getId(), mp, req.getResponses(), objectMapper.createObjectNode());
    } catch (Exception ignored) {
    }

    boolean needMarking = Objects.equals(a.getNeedMarking(), 1);
    if (needMarking) {
      MarkingTaskEntity t = new MarkingTaskEntity();
      t.setAssessmentId(assessmentId);
      t.setAttemptId(at.getId());
      t.setStatus("pending");
      markingTaskMapper.insert(t);
    }

    updateStatsAfterSubmitAttempt(a, at, needMarking);
    try {
      recomputeAndPersistAnalytics(assessmentId);
    } catch (Exception ignored) {
    }

    ObjectNode result = objectMapper.createObjectNode();
    result.put("attemptId", at.getId());
    result.put("objectiveScore", objective.doubleValue());
    result.put("totalScore", at.getTotalScore().doubleValue());
    result.put("needMarking", needMarking);
    return result;
  }

  @Override
  public List<AttemptListItemDto> listAttempts(String assessmentId, String userId) {
    if (assessmentId == null || assessmentId.trim().isEmpty()) return new ArrayList<>();
    LambdaQueryWrapper<AttemptEntity> qw = Wrappers.lambdaQuery(AttemptEntity.class)
        .eq(AttemptEntity::getAssessmentId, assessmentId);
    if (userId != null && !userId.trim().isEmpty()) {
      qw.eq(AttemptEntity::getUserId, userId.trim());
    }
    qw.orderByDesc(AttemptEntity::getId);
    List<AttemptEntity> list = attemptMapper.selectList(qw);
    List<AttemptListItemDto> out = new ArrayList<>();
    for (AttemptEntity at : list) {
      MarkingTaskEntity t = markingTaskMapper.selectOne(Wrappers.lambdaQuery(MarkingTaskEntity.class)
          .eq(MarkingTaskEntity::getAttemptId, at.getId())
          .orderByDesc(MarkingTaskEntity::getId)
          .last("limit 1"));
      AttemptListItemDto dto = new AttemptListItemDto();
      dto.setAttemptId(at.getId());
      dto.setAssessmentId(at.getAssessmentId());
      dto.setUserId(at.getUserId());
      dto.setStatus(at.getStatus());
      dto.setSubmittedAt(at.getSubmittedAt() == null ? null : DT.format(at.getSubmittedAt()));
      dto.setObjectiveScore(at.getObjectiveScore() == null ? null : at.getObjectiveScore().doubleValue());
      dto.setSubjectiveScore(at.getSubjectiveScore() == null ? null : at.getSubjectiveScore().doubleValue());
      dto.setTotalScore(at.getTotalScore() == null ? null : at.getTotalScore().doubleValue());
      if (t != null) {
        dto.setMarkingTaskId(t.getId());
        dto.setMarkingStatus(t.getStatus());
      }
      out.add(dto);
    }
    return out;
  }

  @Override
  public AttemptDetailDto getAttemptDetail(String assessmentId, Long attemptId) {
    if (assessmentId == null || assessmentId.trim().isEmpty() || attemptId == null) return null;
    AssessmentEntity ae = assessmentMapper.selectById(assessmentId);
    AttemptEntity at = attemptMapper.selectById(attemptId);
    if (at == null) return null;
    if (!assessmentId.equals(at.getAssessmentId())) return null;
    MarkingTaskEntity t = markingTaskMapper.selectOne(Wrappers.lambdaQuery(MarkingTaskEntity.class)
        .eq(MarkingTaskEntity::getAttemptId, attemptId)
        .orderByDesc(MarkingTaskEntity::getId)
        .last("limit 1"));
    JsonNode scores = objectMapper.createObjectNode();
    if (t != null) {
      MarkingRecordEntity r = markingRecordMapper.selectOne(Wrappers.lambdaQuery(MarkingRecordEntity.class)
          .eq(MarkingRecordEntity::getTaskId, t.getId())
          .orderByDesc(MarkingRecordEntity::getId)
          .last("limit 1"));
      if (r != null && r.getScoresJson() != null && !r.getScoresJson().trim().isEmpty()) {
        try {
          scores = objectMapper.readTree(r.getScoresJson());
        } catch (Exception ignored) {
        }
      }
    }
    AttemptDetailDto dto = new AttemptDetailDto();
    dto.setAttemptId(at.getId());
    dto.setAssessmentId(at.getAssessmentId());
    dto.setUserId(at.getUserId());
    dto.setSubmittedAt(at.getSubmittedAt() == null ? null : DT.format(at.getSubmittedAt()));
    dto.setObjectiveScore(at.getObjectiveScore() == null ? null : at.getObjectiveScore().doubleValue());
    dto.setSubjectiveScore(at.getSubjectiveScore() == null ? null : at.getSubjectiveScore().doubleValue());
    dto.setTotalScore(at.getTotalScore() == null ? null : at.getTotalScore().doubleValue());
    dto.setResponses(parseJson(at.getAnswersJson()));
    dto.setMarkingScores(scores);
    try {
      if (ae != null && "job".equalsIgnoreCase(String.valueOf(ae.getType()))) {
        if (at.getJobFitJson() != null && !at.getJobFitJson().trim().isEmpty()) {
          try {
            dto.setJobFit(objectMapper.readTree(at.getJobFitJson()));
          } catch (Exception ignored2) {
          }
        }
        if (dto.getJobFit() == null) {
          JsonNode paper = paperService.getPaper(ae.getTestId());
          String modelId = paper == null ? null : paper.path("modelId").asText(null);
          JsonNode mp = paperService.getMarkingPaper(ae.getTestId());
          dto.setJobFit(jobFitService.computeJobFit(modelId, mp, dto.getResponses(), scores));
        }
      }
    } catch (Exception ignored) {
    }
    try {
      if ("personality".equalsIgnoreCase(String.valueOf(ae.getType()))) {
        // 性格测评：按固定题号映射动态计算 RIASEC 结果（试卷由底层维护）。
        dto.setPersonality(personalityService.computeProfile(dto.getResponses()));
      }
    } catch (Exception ignored) {
    }
    return dto;
  }

  @Override
  public JsonNode getStats(String assessmentId) {
    if (assessmentId == null || assessmentId.trim().isEmpty()) return null;
    AssessmentEntity a = assessmentMapper.selectById(assessmentId.trim());
    if (a == null) return null;
    ObjectNode stats = loadOrInitStats(a);
    JsonNode analytics = stats.get("analytics");
    if (analytics != null && analytics.isObject()) return analytics;
    return recomputeAndPersistAnalytics(assessmentId.trim());
  }

  @Override
  public JsonNode recomputeStats(String assessmentId) {
    if (assessmentId == null || assessmentId.trim().isEmpty()) return null;
    return recomputeAndPersistAnalytics(assessmentId.trim());
  }

  @Override
  public JsonNode getQuestionStats(String assessmentId) {
    if (assessmentId == null || assessmentId.trim().isEmpty()) return objectMapper.createArrayNode();
    AssessmentEntity a = assessmentMapper.selectById(assessmentId.trim());
    if (a == null) return objectMapper.createArrayNode();

    String strategy = "last";
    try {
      ObjectNode stats = loadOrInitStats(a);
      strategy = stats.path("attemptStrategy").asText("last");
    } catch (Exception ignored) {
    }

    JsonNode mp = paperService.getMarkingPaper(a.getTestId());
    JsonNode questions = mp == null ? null : mp.get("questions");
    if (questions == null || !questions.isArray()) return objectMapper.createArrayNode();

    List<AttemptEntity> attempts = attemptMapper.selectList(Wrappers.lambdaQuery(AttemptEntity.class)
        .eq(AttemptEntity::getAssessmentId, assessmentId.trim())
        .orderByDesc(AttemptEntity::getId));
    List<AttemptEntity> picked = pickAttemptsByStrategy(attempts, strategy);

    ArrayNode out = objectMapper.createArrayNode();
    int no = 1;
    for (JsonNode q : questions) {
      if (q == null || q.isNull()) continue;
      String qid = q.path("id").asText("");
      if (qid.trim().isEmpty()) continue;
      String type = q.path("type").asText("");
      BigDecimal max = new BigDecimal(q.path("score").asText("0"));

      ObjectNode row = objectMapper.createObjectNode();
      row.put("no", no++);
      row.put("questionId", qid);
      row.put("type", type);
      row.put("score", max.doubleValue());
      row.put("stem", q.path("stem").asText(q.path("title").asText("")));
      row.set("options", q.get("options") == null ? objectMapper.createArrayNode() : q.get("options"));
      row.set("answer", q.get("answer") == null ? objectMapper.nullNode() : q.get("answer"));

      int answered = 0;
      int correct = 0;
      BigDecimal sumScore = BigDecimal.ZERO;

      ObjectNode dist = objectMapper.createObjectNode();
      ObjectNode optionCnt = objectMapper.createObjectNode();
      Map<String, Integer> blankCnt = new HashMap<>();
      Map<String, Integer> comboCnt = new HashMap<>();

      if (isObjective(type) && max.compareTo(BigDecimal.ZERO) > 0) {
        for (AttemptEntity at : picked) {
          if (at == null) continue;
          ObjectNode resp = parseResponsesToMap(parseJson(at.getAnswersJson()));
          JsonNode gotNode = resp.get(qid);
          if (gotNode == null || gotNode.isNull()) continue;
          String got = gotNode.isTextual() ? gotNode.asText() : gotNode.toString();
          if (String.valueOf(got).trim().isEmpty()) continue;
          answered += 1;
          BigDecimal s = scoreOne(q, got, max);
          sumScore = sumScore.add(s);
          if (s.compareTo(max) >= 0) correct += 1;

          // 题目统计（需求文档 5.1.1.26）：
          // - single/judge：统计选项命中人数
          // - multi：统计各选项被选择次数 + 组合分布
          // - blank：统计 Top 填空答案
          String t = String.valueOf(type);
          if ("single".equals(t) || "judge".equals(t)) {
            String key = normText(got);
            if (!key.isEmpty()) optionCnt.put(key, optionCnt.path(key).asInt(0) + 1);
          } else if ("multi".equals(t)) {
            java.util.Set<String> set = parseChoiceSet(got);
            String combo = String.join(",", set.stream().sorted().collect(java.util.stream.Collectors.toList()));
            if (!combo.isEmpty()) comboCnt.put(combo, comboCnt.getOrDefault(combo, 0) + 1);
            for (String k : set) {
              if (k == null || k.trim().isEmpty()) continue;
              optionCnt.put(k, optionCnt.path(k).asInt(0) + 1);
            }
          } else if ("blank".equals(t)) {
            String key = String.valueOf(got).trim();
            if (!key.isEmpty()) blankCnt.put(key, blankCnt.getOrDefault(key, 0) + 1);
          }
        }
      }

      row.put("answerCount", answered);
      row.put("correctCount", correct);
      row.put("correctRate", answered <= 0 ? 0.0 : (correct * 100.0 / answered));
      row.put("avgScore", answered <= 0 ? 0.0 : sumScore.divide(BigDecimal.valueOf(answered), 2, RoundingMode.HALF_UP).doubleValue());

      if (optionCnt.size() > 0) dist.set("optionCounts", optionCnt);
      if (comboCnt.size() > 0) dist.set("comboCounts", objectMapper.valueToTree(comboCnt));
      if (blankCnt.size() > 0) {
        List<Map.Entry<String, Integer>> top = blankCnt.entrySet().stream()
            .sorted((a1, a2) -> Integer.compare(a2.getValue(), a1.getValue()))
            .limit(8)
            .collect(java.util.stream.Collectors.toList());
        ArrayNode tops = objectMapper.createArrayNode();
        for (Map.Entry<String, Integer> en : top) {
          ObjectNode t = objectMapper.createObjectNode();
          t.put("value", en.getKey());
          t.put("count", en.getValue());
          tops.add(t);
        }
        dist.set("topAnswers", tops);
      }
      row.set("dist", dist);
      out.add(row);
    }
    return out;
  }

  @Override
  public byte[] exportQuestionStatsXlsx(String assessmentId) {
    ArrayNode rows = objectMapper.createArrayNode();
    try {
      JsonNode n = getQuestionStats(assessmentId);
      if (n != null && n.isArray()) rows = (ArrayNode) n;
    } catch (Exception ignored) {
    }
    try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sh = wb.createSheet("question-stats");
      int r = 0;
      Row h = sh.createRow(r++);
      h.createCell(0).setCellValue("题号");
      h.createCell(1).setCellValue("questionId");
      h.createCell(2).setCellValue("题型");
      h.createCell(3).setCellValue("分值");
      h.createCell(4).setCellValue("题干");
      h.createCell(5).setCellValue("作答人数");
      h.createCell(6).setCellValue("正确人数");
      h.createCell(7).setCellValue("正确率(%)");
      h.createCell(8).setCellValue("平均分");
      h.createCell(9).setCellValue("dist");
      for (JsonNode row : rows) {
        if (row == null || !row.isObject()) continue;
        Row rr = sh.createRow(r++);
        rr.createCell(0).setCellValue(row.path("no").asInt(0));
        rr.createCell(1).setCellValue(row.path("questionId").asText(""));
        rr.createCell(2).setCellValue(row.path("type").asText(""));
        rr.createCell(3).setCellValue(row.path("score").asDouble(0));
        rr.createCell(4).setCellValue(row.path("stem").asText(""));
        rr.createCell(5).setCellValue(row.path("answerCount").asInt(0));
        rr.createCell(6).setCellValue(row.path("correctCount").asInt(0));
        rr.createCell(7).setCellValue(row.path("correctRate").asDouble(0));
        rr.createCell(8).setCellValue(row.path("avgScore").asDouble(0));
        rr.createCell(9).setCellValue(row.path("dist").isMissingNode() ? "" : row.path("dist").toString());
      }
      wb.write(out);
      return out.toByteArray();
    } catch (Exception ex) {
      throw new BusinessException(50050, "导出失败");
    }
  }

  @Override
  public JsonNode getPersonalityStats(String assessmentId) {
    if (assessmentId == null || assessmentId.trim().isEmpty()) return null;
    AssessmentEntity a = assessmentMapper.selectById(assessmentId.trim());
    if (a == null) return null;
    if (!"personality".equalsIgnoreCase(String.valueOf(a.getType()))) return objectMapper.createObjectNode();

    String strategy = "last";
    try {
      ObjectNode stats = loadOrInitStats(a);
      strategy = stats.path("attemptStrategy").asText("last");
    } catch (Exception ignored) {
    }

    List<AttemptEntity> list = attemptMapper.selectList(Wrappers.lambdaQuery(AttemptEntity.class)
        .eq(AttemptEntity::getAssessmentId, assessmentId.trim())
        .orderByDesc(AttemptEntity::getId));
    ArrayNode attempts = objectMapper.createArrayNode();
    for (AttemptEntity at : list) {
      if (at == null) continue;
      ObjectNode o = objectMapper.createObjectNode();
      o.put("attemptId", at.getId());
      o.put("userId", at.getUserId());
      o.put("totalScore", at.getTotalScore() == null ? 0 : at.getTotalScore().doubleValue());
      o.set("responses", parseJson(at.getAnswersJson()));
      attempts.add(o);
    }
    return personalityService.computeTypeDist(attempts, strategy);
  }

  @Override
  @Transactional
  public void delete(String id) {
    if (id == null || id.trim().isEmpty()) return;
    assessmentMapper.deleteById(id.trim());
  }

  @Override
  @Transactional
  public String cloneAssessment(String id) {
    if (id == null || id.trim().isEmpty()) return null;
    AssessmentEntity src = assessmentMapper.selectById(id.trim());
    if (src == null) return null;

    String newId = "am-" + System.currentTimeMillis();
    AssessmentEntity e = new AssessmentEntity();
    e.setId(newId);
    e.setName((src.getName() == null ? "" : src.getName()) + "（复制）");
    e.setType(src.getType());
    e.setRequired(src.getRequired());
    e.setScope(src.getScope());
    e.setStatus("draft");
    e.setTestType(src.getTestType());
    e.setTestId(src.getTestId());
    e.setTestName(src.getTestName());
    e.setNeedMarking(src.getNeedMarking());
    e.setStartAt(null);
    e.setEndAt(null);

    // 复制参与人：保留名单信息，但重置状态为 not_started（不继承原测评作答状态/得分）
    ArrayNode srcPeople = objectMapper.createArrayNode();
    try {
      if (src.getParticipantsJson() != null && !src.getParticipantsJson().trim().isEmpty()) {
        JsonNode n = objectMapper.readTree(src.getParticipantsJson());
        if (n != null && n.isArray()) srcPeople = (ArrayNode) n;
      }
    } catch (Exception ignored) {
    }
    ArrayNode people = objectMapper.createArrayNode();
    for (JsonNode p : srcPeople) {
      if (p == null || !p.isObject()) continue;
      ObjectNode o = (ObjectNode) p.deepCopy();
      o.put("status", "not_started");
      o.remove(Arrays.asList("submittedAt", "score", "reviewed", "marked", "lastAttemptId"));
      people.add(o);
    }
    e.setParticipantsJson(people.toString());

    // 复制 stats_json：保留配置项（次数/规则/阅卷配置等），并做必要重置
    ObjectNode stats = loadOrInitStats(src);
    stats.put("id", newId);
    stats.put("name", e.getName());
    stats.put("runStatus", "draft");
    stats.put("status", "draft");
    stats.put("scoreStatus", "unpublished");
    stats.put("startAt", "");
    stats.put("endAt", "");
    stats.set("people", people);
    stats.put("markingCompleted", false);
    e.setStatsJson(stats.toString());

    assessmentMapper.insert(e);
    return newId;
  }

  private JsonNode toDto(AssessmentEntity e, boolean includeParticipants) {
    if (e.getStatsJson() != null && !e.getStatsJson().trim().isEmpty()) {
      try {
        return objectMapper.readTree(e.getStatsJson());
      } catch (Exception ignored) {
      }
    }
    ObjectNode o = objectMapper.createObjectNode();
    o.put("id", e.getId());
    o.put("name", e.getName());
    o.put("type", e.getType());
    o.put("required", Objects.equals(e.getRequired(), 1));
    o.put("scope", e.getScope());
    o.put("status", e.getStatus());
    o.put("testType", e.getTestType());
    o.put("testId", e.getTestId());
    o.put("testName", e.getTestName());
    o.put("startAt", e.getStartAt() == null ? null : DT.format(e.getStartAt()));
    o.put("endAt", e.getEndAt() == null ? null : DT.format(e.getEndAt()));
    o.put("createdAt", e.getCreatedAt() == null ? null : DT.format(e.getCreatedAt()));
    o.put("needMarking", Objects.equals(e.getNeedMarking(), 1));
    if (includeParticipants) {
      o.set("participants", parseJson(e.getParticipantsJson()));
    }
    return o;
  }

  private JsonNode parseJson(String raw) {
    if (raw == null || raw.trim().isEmpty()) {
      return objectMapper.createArrayNode();
    }
    try {
      return objectMapper.readTree(raw);
    } catch (Exception ex) {
      return objectMapper.createArrayNode();
    }
  }

  /**
   * stats_json 是前端原型的“测评对象完整结构”。为了让测评管理页能实时展示作答进度/得分，
   * 在后端侧同步更新该 JSON 的 people 字段（按 userId 匹配）。
   */
  private void updateStatsAfterSubmitAttempt(AssessmentEntity a, AttemptEntity at, boolean needMarking) {
    try {
      ObjectNode stats = loadOrInitStats(a);
      ArrayNode people = getOrInitPeople(stats);
      ObjectNode p = findOrAppendPerson(people, at.getUserId());
      p.put("id", at.getUserId());
      if (!p.hasNonNull("name")) {
        p.put("name", at.getUserId());
      }
      p.put("status", needMarking ? "to_mark" : "submitted");
      p.put("submittedAt", at.getSubmittedAt() == null ? null : DT.format(at.getSubmittedAt()));
      p.put("lastAttemptId", at.getId());
      if (!needMarking) {
        // 无需阅卷：客观题自动判分后即可回写得分
        double newScore = at.getTotalScore() == null ? 0 : at.getTotalScore().doubleValue();
        String strategy = String.valueOf(stats.path("attemptStrategy").asText("last")).toLowerCase();
        if ("best".equals(strategy)) {
          double oldScore = p.path("score").asDouble(0);
          p.put("score", Math.max(oldScore, newScore));
        } else {
          p.put("score", newScore);
        }
      }
      stats.put("needMarking", needMarking);
      if (needMarking) {
        stats.put("runStatus", "marking");
        stats.put("status", "marking");
        stats.put("markingCompleted", false);
      }
      a.setStatsJson(stats.toString());
      assessmentMapper.updateById(a);
    } catch (Exception ignored) {
    }
  }

  /**
   * 测评作答权限校验：
   * - draft/not_started/ended：不允许提交
   * - in_progress/marking：允许提交（marking 表示有主观题待批阅，仍可继续补交/重考：由 maxAttempts 决定）
   */
  private void validateCanSubmit(ObjectNode stats) {
    String runStatus = stats.path("runStatus").asText(stats.path("status").asText("not_started"));
    String rs = String.valueOf(runStatus).toLowerCase();
    if ("ended".equals(rs)) {
      throw new BusinessException(40011, "测评已结束，无法提交作答");
    }

    // 时间窗口校验：
    // - startAt/endAt 来自测评配置（stats_json），格式为 yyyy-MM-dd HH:mm
    // - runStatus 可能因前端未刷新而滞后，因此以时间窗口为准进行最终判定
    LocalDateTime startAt = parseDt(stats.path("startAt").asText(null));
    LocalDateTime endAt = parseDt(stats.path("endAt").asText(null));
    LocalDateTime now = LocalDateTime.now();
    if (startAt != null && now.isBefore(startAt)) {
      throw new BusinessException(40013, "未到测评开始时间，无法提交作答");
    }
    if (endAt != null && now.isAfter(endAt)) {
      throw new BusinessException(40014, "已超过测评结束时间，无法提交作答");
    }

    // draft：永远不允许提交（即使时间窗口满足）
    if ("draft".equals(rs)) {
      throw new BusinessException(40010, "测评未开始，无法提交作答");
    }
    // 若 runStatus 仍为 not_started 且没有 startAt 配置，则认为未开始
    if ("not_started".equals(rs) && startAt == null) {
      throw new BusinessException(40010, "测评未开始，无法提交作答");
    }
  }

  /**
   * 作答次数限制：
   * - 默认 maxAttempts=1
   * - 超出后返回业务错误，前端会 toast 显示 message
   */
  private void enforceAttemptLimit(String assessmentId, String userId, ObjectNode stats) {
    int maxAttempts = stats.path("maxAttempts").asInt(1);
    if (maxAttempts <= 0) maxAttempts = 1;
    Long count = attemptMapper.selectCount(Wrappers.lambdaQuery(AttemptEntity.class)
        .eq(AttemptEntity::getAssessmentId, assessmentId)
        .eq(AttemptEntity::getUserId, userId));
    long used = count == null ? 0 : count;
    if (used >= maxAttempts) {
      throw new BusinessException(40012, "已达到最大作答次数，无法再次提交");
    }
  }

  private ObjectNode loadOrInitStats(AssessmentEntity a) {
    if (a.getStatsJson() != null && !a.getStatsJson().trim().isEmpty()) {
      try {
        JsonNode n = objectMapper.readTree(a.getStatsJson());
        if (n != null && n.isObject()) return (ObjectNode) n;
      } catch (Exception ignored) {
      }
    }
    ObjectNode o = objectMapper.createObjectNode();
    o.put("id", a.getId());
    o.put("name", a.getName());
    o.put("type", a.getType());
    o.put("required", Objects.equals(a.getRequired(), 1));
    o.put("runStatus", a.getStatus());
    o.put("scoreStatus", "unpublished");
    o.put("status", a.getStatus());
    ObjectNode content = objectMapper.createObjectNode();
    content.put("testType", a.getTestType());
    content.put("testId", a.getTestId());
    content.put("testName", a.getTestName());
    o.set("content", content);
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

  private String mergeStatsJson(String oldJson, JsonNode incomingRaw) {
    ObjectNode next = objectMapper.createObjectNode();
    if (incomingRaw != null && incomingRaw.isObject()) {
      next = (ObjectNode) incomingRaw.deepCopy();
    }
    if (oldJson != null && !oldJson.trim().isEmpty()) {
      try {
        JsonNode old = objectMapper.readTree(oldJson);
        if (old != null && old.isObject()) {
          JsonNode oldAnalytics = old.get("analytics");
          if (oldAnalytics != null && !next.has("analytics")) {
            next.set("analytics", oldAnalytics);
          }
        }
      } catch (Exception ignored) {
      }
    }
    return next.isEmpty() ? null : next.toString();
  }

  private JsonNode recomputeAndPersistAnalytics(String assessmentId) {
    AssessmentEntity a = assessmentMapper.selectById(assessmentId);
    if (a == null) return null;
    ObjectNode stats = loadOrInitStats(a);
    String strategy = String.valueOf(stats.path("attemptStrategy").asText("last")).toLowerCase();
    List<AttemptEntity> attempts = attemptMapper.selectList(Wrappers.lambdaQuery(AttemptEntity.class)
        .eq(AttemptEntity::getAssessmentId, assessmentId)
        .orderByDesc(AttemptEntity::getId));

    Map<String, AttemptEntity> picked = new HashMap<>();
    for (AttemptEntity at : attempts) {
      if (at == null) continue;
      String uid = String.valueOf(at.getUserId() == null ? "" : at.getUserId()).trim();
      if (uid.isEmpty()) continue;
      AttemptEntity cur = picked.get(uid);
      if (cur == null) {
        picked.put(uid, at);
        continue;
      }
      if ("best".equals(strategy)) {
        BigDecimal a1 = cur.getTotalScore() == null ? BigDecimal.ZERO : cur.getTotalScore();
        BigDecimal a2 = at.getTotalScore() == null ? BigDecimal.ZERO : at.getTotalScore();
        if (a2.compareTo(a1) > 0) picked.put(uid, at);
      }
    }

    List<AttemptEntity> finalList = new ArrayList<>(picked.values());
    int submittedCount = finalList.size();
    BigDecimal sum = BigDecimal.ZERO;
    BigDecimal min = null;
    BigDecimal max = null;
    int[] buckets = new int[5];
    BigDecimal fitSum = BigDecimal.ZERO;
    int fitCnt = 0;
    BigDecimal covSum = BigDecimal.ZERO;
    int covCnt = 0;
    Map<String, BigDecimal> dimSum = new HashMap<>();
    Map<String, Integer> dimCnt = new HashMap<>();

    for (AttemptEntity at : finalList) {
      BigDecimal total = at.getTotalScore() == null ? BigDecimal.ZERO : at.getTotalScore();
      sum = sum.add(total);
      if (min == null || total.compareTo(min) < 0) min = total;
      if (max == null || total.compareTo(max) > 0) max = total;
      double sc = total.doubleValue();
      if (sc < 60) buckets[0] += 1;
      else if (sc < 70) buckets[1] += 1;
      else if (sc < 80) buckets[2] += 1;
      else if (sc < 90) buckets[3] += 1;
      else buckets[4] += 1;

      if (at.getFitOverall() != null) {
        fitSum = fitSum.add(at.getFitOverall());
        fitCnt += 1;
      }
      if (at.getCoveragePct() != null) {
        covSum = covSum.add(at.getCoveragePct());
        covCnt += 1;
      }
      if (at.getJobFitJson() != null && !at.getJobFitJson().trim().isEmpty()) {
        try {
          JsonNode jf = objectMapper.readTree(at.getJobFitJson());
          JsonNode byDim = jf.get("byDim");
          if (byDim != null && byDim.isArray()) {
            for (JsonNode d : byDim) {
              String dim = d.path("dim").asText("");
              if (dim.trim().isEmpty()) continue;
              BigDecimal v = new BigDecimal(d.path("fit").asText("0"));
              dimSum.put(dim, dimSum.getOrDefault(dim, BigDecimal.ZERO).add(v));
              dimCnt.put(dim, dimCnt.getOrDefault(dim, 0) + 1);
            }
          }
        } catch (Exception ignored) {
        }
      }
    }

    int participantCount = stats.path("people").isArray() ? stats.path("people").size() : submittedCount;
    ObjectNode analytics = objectMapper.createObjectNode();
    analytics.put("assessmentId", assessmentId);
    analytics.put("participantCount", participantCount);
    analytics.put("submittedCount", submittedCount);
    analytics.put("avgScore", submittedCount == 0 ? 0 : sum.divide(new BigDecimal(submittedCount), 2, RoundingMode.HALF_UP).doubleValue());
    analytics.put("minScore", min == null ? 0 : min.doubleValue());
    analytics.put("maxScore", max == null ? 0 : max.doubleValue());
    ArrayNode dist = objectMapper.createArrayNode();
    dist.add(bucketRow("<60", buckets[0]));
    dist.add(bucketRow("60-69", buckets[1]));
    dist.add(bucketRow("70-79", buckets[2]));
    dist.add(bucketRow("80-89", buckets[3]));
    dist.add(bucketRow("90+", buckets[4]));
    analytics.set("scoreDist", dist);
    if ("job".equalsIgnoreCase(String.valueOf(a.getType()))) {
      if (fitCnt > 0) analytics.put("avgFitOverall", fitSum.divide(new BigDecimal(fitCnt), 2, RoundingMode.HALF_UP).doubleValue());
      else analytics.putNull("avgFitOverall");
      if (covCnt > 0) analytics.put("avgCoveragePct", covSum.divide(new BigDecimal(covCnt), 2, RoundingMode.HALF_UP).doubleValue());
      else analytics.putNull("avgCoveragePct");
      ArrayNode dims = objectMapper.createArrayNode();
      for (Map.Entry<String, BigDecimal> en : dimSum.entrySet()) {
        String dim = en.getKey();
        int c = dimCnt.getOrDefault(dim, 0);
        if (c <= 0) continue;
        ObjectNode row = objectMapper.createObjectNode();
        row.put("dim", dim);
        row.put("avgFit", en.getValue().divide(new BigDecimal(c), 2, RoundingMode.HALF_UP).doubleValue());
        dims.add(row);
      }
      analytics.set("fitByDim", dims);
    }
    analytics.put("updatedAt", DT.format(LocalDateTime.now()));

    stats.set("analytics", analytics);
    a.setStatsJson(stats.toString());
    assessmentMapper.updateById(a);
    return analytics;
  }

  private ObjectNode bucketRow(String label, int count) {
    ObjectNode o = objectMapper.createObjectNode();
    o.put("label", label);
    o.put("count", count);
    return o;
  }

  private static LocalDateTime parseDt(String raw) {
    if (raw == null) return null;
    String s = raw.trim();
    if (s.isEmpty() || "--".equals(s)) return null;
    try {
      return LocalDateTime.parse(s, DT);
    } catch (Exception ex) {
      return null;
    }
  }

  private BigDecimal scoreObjective(JsonNode markingPaper, JsonNode responses) {
    if (markingPaper == null || responses == null) {
      return new BigDecimal("0.00");
    }
    JsonNode questions = markingPaper.get("questions");
    if (questions == null || !questions.isArray()) {
      return new BigDecimal("0.00");
    }
    ObjectNode respMap = objectMapper.createObjectNode();
    if (responses.isArray()) {
      for (JsonNode r : responses) {
        String qid = r.path("questionId").asText();
        if (qid == null || qid.trim().isEmpty()) continue;
        respMap.set(qid, r.get("value"));
      }
    } else if (responses.isObject()) {
      respMap.setAll((ObjectNode) responses);
    }
    BigDecimal total = BigDecimal.ZERO;
    for (JsonNode q : questions) {
      String type = q.path("type").asText();
      if (!isObjective(type)) continue;
      BigDecimal max = new BigDecimal(q.path("score").asText("0"));
      if (max.compareTo(BigDecimal.ZERO) <= 0) continue;
      String qid = q.path("id").asText();
      JsonNode gotNode = respMap.get(qid);
      if (gotNode == null || gotNode.isNull()) continue;
      String got = gotNode.isTextual() ? gotNode.asText() : gotNode.toString();
      JsonNode expNode = q.get("answer");
      if (expNode == null || expNode.isNull()) continue;
      BigDecimal s = scoreOne(q, got, max);
      total = total.add(s);
    }
    return total.setScale(2, BigDecimal.ROUND_HALF_UP);
  }

  private static boolean isObjective(String type) {
    String t = String.valueOf(type);
    return "single".equals(t) || "multi".equals(t) || "judge".equals(t) || "blank".equals(t);
  }

  private BigDecimal scoreOne(JsonNode q, String gotRaw, BigDecimal max) {
    String type = q.path("type").asText();
    if ("judge".equals(type)) {
      Boolean exp = toBool(q.get("answer"));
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
      java.util.Set<String> expectedSet = parseChoiceSet(expected);
      java.util.Set<String> gotSet = parseChoiceSet(gotRaw);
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
      return max.multiply(BigDecimal.valueOf(p)).divide(BigDecimal.valueOf(100), 1, BigDecimal.ROUND_HALF_UP);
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

  private static String normText(String v) {
    return String.valueOf(v == null ? "" : v).trim().toLowerCase().replaceAll("\\s+", "").replaceAll("[，、;；]", ",");
  }

  private static java.util.Set<String> parseChoiceSet(String v) {
    String s = normText(v);
    java.util.Set<String> out = new java.util.HashSet<>();
    if (s.isEmpty()) return out;
    String[] parts = s.split(",");
    for (String p : parts) {
      String x = p.trim();
      if (!x.isEmpty()) out.add(x);
    }
    return out;
  }

  private static List<String> parseBlankAnswers(String v) {
    String raw = String.valueOf(v == null ? "" : v).trim();
    List<String> out = new ArrayList<>();
    if (raw.isEmpty()) return out;
    String[] parts = raw.split("[|,，;；]");
    for (String p : parts) {
      String x = p.trim();
      if (!x.isEmpty()) out.add(x);
    }
    return out;
  }

  private static Boolean toBool(JsonNode n) {
    if (n == null || n.isNull()) return null;
    if (n.isBoolean()) return n.booleanValue();
    return toBool(n.asText());
  }

  private static Boolean toBool(String v) {
    String s = String.valueOf(v == null ? "" : v).trim();
    if ("true".equals(s) || "1".equals(s) || "正确".equals(s)) return true;
    if ("false".equals(s) || "0".equals(s) || "错误".equals(s)) return false;
    return null;
  }

  private List<AttemptEntity> pickAttemptsByStrategy(List<AttemptEntity> attempts, String strategy) {
    String st = String.valueOf(strategy == null ? "" : strategy).toLowerCase();
    Map<String, AttemptEntity> picked = new HashMap<>();
    for (AttemptEntity at : attempts) {
      if (at == null) continue;
      String uid = String.valueOf(at.getUserId() == null ? "" : at.getUserId()).trim();
      if (uid.isEmpty()) continue;
      AttemptEntity cur = picked.get(uid);
      if (cur == null) {
        picked.put(uid, at);
        continue;
      }
      if ("best".equals(st)) {
        BigDecimal a1 = cur.getTotalScore() == null ? BigDecimal.ZERO : cur.getTotalScore();
        BigDecimal a2 = at.getTotalScore() == null ? BigDecimal.ZERO : at.getTotalScore();
        if (a2.compareTo(a1) > 0) picked.put(uid, at);
      }
    }
    return new ArrayList<>(picked.values());
  }

  private ObjectNode parseResponsesToMap(JsonNode responses) {
    ObjectNode respMap = objectMapper.createObjectNode();
    if (responses == null || responses.isNull()) return respMap;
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
}
