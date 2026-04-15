package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AttemptEntity;
import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentParticipantMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentScopeRuleMapper;
import cn.zhijiaoqiao.cppt.mapper.AttemptMapper;
import cn.zhijiaoqiao.cppt.mapper.UserOrgProfileMapper;
import cn.zhijiaoqiao.cppt.support.Authz;
import cn.zhijiaoqiao.cppt.support.RequestUser;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class MeController {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
  private final AssessmentParticipantMapper participantMapper;
  private final AssessmentScopeRuleMapper scopeRuleMapper;
  private final UserOrgProfileMapper profileMapper;
  private final AssessmentMapper assessmentMapper;
  private final AttemptMapper attemptMapper;
  private final ObjectMapper objectMapper;

  public MeController(AssessmentParticipantMapper participantMapper, AssessmentScopeRuleMapper scopeRuleMapper, UserOrgProfileMapper profileMapper, AssessmentMapper assessmentMapper, AttemptMapper attemptMapper, ObjectMapper objectMapper) {
    this.participantMapper = participantMapper;
    this.scopeRuleMapper = scopeRuleMapper;
    this.profileMapper = profileMapper;
    this.assessmentMapper = assessmentMapper;
    this.attemptMapper = attemptMapper;
    this.objectMapper = objectMapper;
  }

  @GetMapping("/assessments")
  public ApiResponse<JsonNode> myAssessments(@RequestParam(required = false) String scoreStatus) {
    Authz.requireStudent();
    String uid = RequestUser.getUserId();
    ArrayNode out = objectMapper.createArrayNode();
    if (uid == null || uid.trim().isEmpty()) return ApiResponse.ok(out);

    Set<String> idSet = new HashSet<>();
    List<String> snapIds = participantMapper.selectAssessmentIdsByUser(uid);
    if (snapIds != null) idSet.addAll(snapIds);
    UserOrgProfileMapper.UserOrgProfileView v = profileMapper.findViewByUsername(uid);
    Long classId = v == null ? null : v.getClassId();
    Long majorId = v == null ? null : v.getMajorId();
    Long collegeId = v == null ? null : v.getCollegeId();
    List<String> scopeIds = scopeRuleMapper.selectAssessmentIdsForUser(uid, classId, majorId, collegeId);
    if (scopeIds != null) idSet.addAll(scopeIds);
    if (idSet.isEmpty()) return ApiResponse.ok(out);

    List<AssessmentEntity> list = assessmentMapper.selectList(Wrappers.lambdaQuery(AssessmentEntity.class).in(AssessmentEntity::getId, idSet));
    LocalDateTime now = LocalDateTime.now();
    Map<String, List<AttemptEntity>> attemptsByAssessment = new HashMap<>();
    try {
      List<AttemptEntity> attempts = attemptMapper.selectList(Wrappers.lambdaQuery(AttemptEntity.class)
          .eq(AttemptEntity::getUserId, uid)
          .in(AttemptEntity::getAssessmentId, idSet)
          .orderByDesc(AttemptEntity::getId));
      if (attempts != null) {
        for (AttemptEntity a : attempts) {
          if (a == null) continue;
          String aid = a.getAssessmentId();
          if (aid == null || aid.trim().isEmpty()) continue;
          attemptsByAssessment.computeIfAbsent(aid.trim(), k -> new java.util.ArrayList<>()).add(a);
        }
      }
    } catch (Exception ignored) {
    }
    for (AssessmentEntity a : list) {
      ObjectNode o = objectMapper.createObjectNode();
      o.put("id", a.getId());
      o.put("name", a.getName());
      o.put("type", a.getType());
      o.put("testType", a.getTestType());
      o.put("testId", a.getTestId());
      o.put("testName", a.getTestName());
      o.put("startAt", a.getStartAt() == null ? "" : DT.format(a.getStartAt()));
      o.put("endAt", a.getEndAt() == null ? "" : DT.format(a.getEndAt()));
      o.put("serverNow", DT.format(now));
      o.put("required", a.getRequired() != null && a.getRequired() == 1);

      String ss = "";
      String attemptStrategy = "last";
      int maxAttempts = 1;
      boolean markingCompleted = false;
      try {
        JsonNode stats = a.getStatsJson() == null ? null : objectMapper.readTree(a.getStatsJson());
        if (stats != null) {
          ss = stats.path("scoreStatus").asText("");
          attemptStrategy = stats.path("attemptStrategy").asText("last");
          maxAttempts = stats.path("maxAttempts").asInt(1);
          markingCompleted = stats.path("markingCompleted").asBoolean(false);
        }
      } catch (Exception ignored) {
      }
      o.put("scoreStatus", ss == null ? "" : ss);
      o.put("attemptStrategy", attemptStrategy);
      if (scoreStatus != null && !scoreStatus.trim().isEmpty() && !scoreStatus.trim().equals(ss)) continue;

      String runStatus;
      boolean notStarted = a.getStartAt() != null && now.isBefore(a.getStartAt());
      boolean ended = a.getEndAt() != null && !now.isBefore(a.getEndAt());
      if (notStarted) runStatus = "not_started";
      else if (ended) {
        boolean needMarking = a.getNeedMarking() != null && a.getNeedMarking() == 1;
        runStatus = (needMarking && !markingCompleted) ? "marking" : "ended";
      } else runStatus = "in_progress";
      o.put("runStatus", runStatus);
      o.put("maxAttempts", maxAttempts);

      List<AttemptEntity> my = attemptsByAssessment.getOrDefault(String.valueOf(a.getId() == null ? "" : a.getId()).trim(), java.util.Collections.emptyList());
      o.put("attemptCount", my.size());
      ObjectNode picked = objectMapper.createObjectNode();
      if (!my.isEmpty()) {
        AttemptEntity best = my.get(0);
        if ("best".equalsIgnoreCase(String.valueOf(attemptStrategy))) {
          for (AttemptEntity at : my) {
            if (at == null) continue;
            java.math.BigDecimal s1 = best.getTotalScore() == null ? java.math.BigDecimal.ZERO : best.getTotalScore();
            java.math.BigDecimal s2 = at.getTotalScore() == null ? java.math.BigDecimal.ZERO : at.getTotalScore();
            if (s2.compareTo(s1) > 0) best = at;
          }
        }
        picked.put("attemptId", best.getId() == null ? null : best.getId());
        picked.put("submittedAt", best.getSubmittedAt() == null ? "" : DT.format(best.getSubmittedAt()));
        picked.put("totalScore", best.getTotalScore() == null ? null : best.getTotalScore().doubleValue());
      }
      o.set("pickedAttempt", picked);
      boolean canStart = "in_progress".equals(runStatus) && my.size() < Math.max(1, maxAttempts);
      o.put("canStart", canStart);
      out.add(o);
    }
    return ApiResponse.ok(out);
  }
}
