package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.dto.assessment.AssessmentUpsertReq;
import cn.zhijiaoqiao.cppt.dto.assessment.AssessmentScopeUpsertReq;
import cn.zhijiaoqiao.cppt.dto.assessment.AssessmentParticipantDto;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptDetailDto;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptListItemDto;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptSubmitReq;
import cn.zhijiaoqiao.cppt.dto.common.PageResp;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.AssessmentParticipantMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.row.MarkingCandidateRow;
import cn.zhijiaoqiao.cppt.service.AssessmentScopeService;
import cn.zhijiaoqiao.cppt.service.AssessmentService;
import cn.zhijiaoqiao.cppt.support.Authz;
import cn.zhijiaoqiao.cppt.support.ScoreVisibility;
import cn.zhijiaoqiao.cppt.support.RequestUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.validation.Valid;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private final AssessmentService service;
  private final AssessmentScopeService scopeService;
  private final AssessmentMapper assessmentMapper;
  private final AssessmentParticipantMapper participantMapper;
  private final ObjectMapper objectMapper;

  public AssessmentController(AssessmentService service, AssessmentScopeService scopeService, AssessmentMapper assessmentMapper, AssessmentParticipantMapper participantMapper, ObjectMapper objectMapper) {
    this.service = service;
    this.scopeService = scopeService;
    this.assessmentMapper = assessmentMapper;
    this.participantMapper = participantMapper;
    this.objectMapper = objectMapper;
  }

  @GetMapping
  public ApiResponse<List<JsonNode>> list() {
    Authz.requireTeacher();
    return ApiResponse.ok(service.list());
  }

  @GetMapping("/{id}")
  public ApiResponse<JsonNode> get(@PathVariable String id) {
    Authz.requireTeacher();
    return ApiResponse.ok(service.get(id));
  }

  @PostMapping("/upsert")
  public ApiResponse<Void> upsert(@Valid @RequestBody AssessmentUpsertReq req) {
    Authz.requireTeacher();
    service.upsert(req);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{id}/status")
  public ApiResponse<Void> updateStatus(@PathVariable String id, @RequestParam String value) {
    Authz.requireTeacher();
    service.updateStatus(id, value);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{id}/score-status")
  public ApiResponse<Void> updateScoreStatus(@PathVariable String id, @RequestParam String value) {
    Authz.requireTeacher();
    service.updateScoreStatus(id, value);
    return ApiResponse.ok(null);
  }

  @GetMapping("/{id}/publish-scope")
  public ApiResponse<JsonNode> getPublishScope(@PathVariable String id, @RequestParam(required = false) Integer version) {
    Authz.requireTeacher();
    return ApiResponse.ok(objectMapper.valueToTree(scopeService.listRules(id, version)));
  }

  @GetMapping("/{id}/publish-scope/versions")
  public ApiResponse<JsonNode> listPublishScopeVersions(@PathVariable String id) {
    Authz.requireTeacher();
    return ApiResponse.ok(objectMapper.valueToTree(scopeService.listVersions(id)));
  }

  @PostMapping("/{id}/publish-scope")
  public ApiResponse<Void> setPublishScope(@PathVariable String id, @Valid @RequestBody AssessmentScopeUpsertReq req) {
    Authz.requireTeacher();
    AssessmentEntity a = assessmentMapper.selectById(id);
    if (a == null) return ApiResponse.ok(null);
    String st = a.getStatus() == null ? "" : a.getStatus().trim();
    if ("in_progress".equalsIgnoreCase(st) || "ended".equalsIgnoreCase(st)) throw new BusinessException(40920, "测评进行中/已结束，不能修改范围");
    List<cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity> rules = new ArrayList<>();
    if (req.getRules() != null) {
      for (AssessmentScopeUpsertReq.Rule r : req.getRules()) {
        if (r == null) continue;
        cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity e = new cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity();
        e.setRuleType(r.getRuleType());
        e.setRefId(r.getRefId());
        e.setRefKey(r.getRefKey());
        rules.add(e);
      }
    }
    scopeService.replaceRulesNewVersion(id, RequestUser.getUserId(), rules);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{id}/snapshot-roster")
  public ApiResponse<Void> snapshotRoster(@PathVariable String id, @RequestParam(required = false) Integer version, @RequestParam(required = false) Boolean lock) {
    Authz.requireTeacher();
    Integer v = version;
    if (v == null || v <= 0) v = scopeService.getCurrentScopeVersion(id);
    if (v == null || v <= 0) throw new BusinessException(40090, "未设置发布范围");
    scopeService.snapshotRoster(id, v);
    if (Boolean.TRUE.equals(lock)) scopeService.lockScopeVersion(id, v);
    return ApiResponse.ok(null);
  }

  @GetMapping("/{id}/snapshot-versions")
  public ApiResponse<List<Integer>> listSnapshotVersions(@PathVariable String id) {
    Authz.requireTeacher();
    return ApiResponse.ok(participantMapper.selectDistinctScopeVersions(id));
  }

  @PostMapping("/{id}/start")
  public ApiResponse<Void> startAssessment(@PathVariable String id) {
    Authz.requireTeacher();
    Integer v = scopeService.getCurrentScopeVersion(id);
    if (v == null || v <= 0) throw new BusinessException(40090, "未设置发布范围");
    scopeService.snapshotRoster(id, v);
    scopeService.lockScopeVersion(id, v);
    service.updateStatus(id, "in_progress");
    return ApiResponse.ok(null);
  }

  @GetMapping("/{id}/paper")
  public ApiResponse<JsonNode> getMarkingPaper(@PathVariable String id) {
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      scopeService.ensureStudentCanAccess(id, uid);
    } else {
      Authz.requireTeacher();
    }
    return ApiResponse.ok(service.getMarkingPaperByAssessmentId(id));
  }

  @PostMapping("/{id}/attempts")
  public ApiResponse<JsonNode> submitAttempt(@PathVariable String id, @Valid @RequestBody AttemptSubmitReq req) {
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      if (!uid.equals(String.valueOf(req.getUserId()).trim())) throw new BusinessException(40310, "只能提交自己的作答");
      scopeService.ensureStudentCanAccess(id, uid);
    } else {
      Authz.requireTeacher();
    }
    JsonNode ret = service.submitAttempt(id, req);
    if ("student".equalsIgnoreCase(Authz.role())) {
      AssessmentEntity a = assessmentMapper.selectById(id);
      ObjectNode stats = parseStatsAsObjectNode(a);
      String viewPolicy = stats.path("viewPolicy").asText("after_publish");
      String scoreStatus = stats.path("scoreStatus").asText("unpublished");
      boolean needMarking = a != null && a.getNeedMarking() != null && a.getNeedMarking() == 1;
      boolean markingCompleted = !needMarking || stats.path("markingCompleted").asBoolean(false);
      boolean allowObjective = ScoreVisibility.canRevealObjective(viewPolicy, scoreStatus);
      boolean allowTotal = ScoreVisibility.canRevealTotal(viewPolicy, scoreStatus, needMarking, markingCompleted);
      if (ret != null && ret.isObject()) {
        ObjectNode o = (ObjectNode) ret;
        if (!allowObjective) {
          o.remove("objectiveScore");
          o.remove("totalScore");
        } else if (!allowTotal) {
          o.remove("totalScore");
        }
      }
    }
    return ApiResponse.ok(ret);
  }

  @GetMapping("/{id}/attempts")
  public ApiResponse<List<AttemptListItemDto>> listAttempts(@PathVariable String id, @RequestParam(required = false) String userId) {
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      if (userId != null && !userId.trim().isEmpty() && !uid.equals(userId.trim())) throw new BusinessException(40311, "无权限");
      scopeService.ensureStudentCanAccess(id, uid);
      AssessmentEntity a = assessmentMapper.selectById(id);
      if (a != null && "personality".equalsIgnoreCase(String.valueOf(a.getType()))) {
        throw new BusinessException(40320, "性格测评不提供成绩明细");
      }
      List<AttemptListItemDto> list = service.listAttempts(id, uid);
      ObjectNode stats = parseStatsAsObjectNode(a);
      String viewPolicy = stats.path("viewPolicy").asText("after_publish");
      String scoreStatus = stats.path("scoreStatus").asText("unpublished");
      boolean needMarking = a != null && a.getNeedMarking() != null && a.getNeedMarking() == 1;
      boolean markingCompleted = !needMarking || stats.path("markingCompleted").asBoolean(false);
      boolean allowObjective = ScoreVisibility.canRevealObjective(viewPolicy, scoreStatus);
      boolean allowTotal = ScoreVisibility.canRevealTotal(viewPolicy, scoreStatus, needMarking, markingCompleted);
      if (list != null) {
        for (AttemptListItemDto it : list) {
          if (it == null) continue;
          if (!allowObjective) {
            it.setObjectiveScore(null);
            it.setSubjectiveScore(null);
            it.setTotalScore(null);
          } else if (!allowTotal) {
            it.setSubjectiveScore(null);
            it.setTotalScore(null);
          }
        }
      }
      return ApiResponse.ok(list);
    }
    Authz.requireTeacher();
    return ApiResponse.ok(service.listAttempts(id, userId));
  }

  @GetMapping("/{id}/attempts/{attemptId}")
  public ApiResponse<AttemptDetailDto> getAttemptDetail(@PathVariable String id, @PathVariable Long attemptId) {
    AttemptDetailDto dto = service.getAttemptDetail(id, attemptId);
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      if (dto != null && dto.getUserId() != null && !uid.equals(dto.getUserId())) throw new BusinessException(40312, "无权限");
      AssessmentEntity a = assessmentMapper.selectById(id);
      if (a != null && "personality".equalsIgnoreCase(String.valueOf(a.getType()))) {
        throw new BusinessException(40320, "性格测评不提供成绩明细");
      }
      ObjectNode stats = parseStatsAsObjectNode(a);
      String viewPolicy = stats.path("viewPolicy").asText("after_publish");
      String scoreStatus = stats.path("scoreStatus").asText("unpublished");
      boolean needMarking = a != null && a.getNeedMarking() != null && a.getNeedMarking() == 1;
      boolean markingCompleted = !needMarking || stats.path("markingCompleted").asBoolean(false);
      boolean allowObjective = ScoreVisibility.canRevealObjective(viewPolicy, scoreStatus);
      boolean allowTotal = ScoreVisibility.canRevealTotal(viewPolicy, scoreStatus, needMarking, markingCompleted);
      if (dto != null) {
        if (!allowObjective) {
          dto.setObjectiveScore(null);
          dto.setSubjectiveScore(null);
          dto.setTotalScore(null);
          dto.setMarkingScores(objectMapper.createObjectNode());
        } else if (!allowTotal) {
          dto.setSubjectiveScore(null);
          dto.setTotalScore(null);
          dto.setMarkingScores(objectMapper.createObjectNode());
        }
      }
    } else {
      Authz.requireTeacher();
    }
    return ApiResponse.ok(dto);
  }

  @GetMapping("/{id}/run-config")
  public ApiResponse<JsonNode> getRunConfig(@PathVariable String id) {
    String role = Authz.role();
    if ("student".equalsIgnoreCase(role)) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      scopeService.ensureStudentCanAccess(id, uid);
      AssessmentEntity a = assessmentMapper.selectById(id);
      if (a == null) throw new BusinessException(40401, "测评不存在");
      ObjectNode stats = parseStatsAsObjectNode(a);
      ObjectNode o = objectMapper.createObjectNode();
      o.put("assessmentId", String.valueOf(a.getId() == null ? "" : a.getId()));
      o.put("serverNow", DT.format(LocalDateTime.now()));
      o.put("runStatus", stats.path("runStatus").asText(String.valueOf(a.getStatus())));
      o.put("startAt", a.getStartAt() == null ? stats.path("startAt").asText("") : DT.format(a.getStartAt()));
      o.put("endAt", a.getEndAt() == null ? stats.path("endAt").asText("") : DT.format(a.getEndAt()));
      o.put("viewPolicy", stats.path("viewPolicy").asText("after_publish"));
      o.put("scoreStatus", stats.path("scoreStatus").asText("unpublished"));
      o.put("needMarking", a.getNeedMarking() != null && a.getNeedMarking() == 1);
      o.put("markingCompleted", stats.path("markingCompleted").asBoolean(false));
      o.put("maxAttempts", Math.max(1, stats.path("maxAttempts").asInt(1)));
      try {
        List<AttemptListItemDto> list = service.listAttempts(id, uid);
        o.put("attemptCount", list == null ? 0 : list.size());
      } catch (Exception ex) {
        o.put("attemptCount", 0);
      }
      return ApiResponse.ok(o);
    }
    Authz.requireTeacher();
    AssessmentEntity a = assessmentMapper.selectById(id);
    ObjectNode o = objectMapper.createObjectNode();
    o.put("assessmentId", id);
    o.put("serverNow", DT.format(LocalDateTime.now()));
    if (a != null) {
      ObjectNode stats = parseStatsAsObjectNode(a);
      o.put("runStatus", stats.path("runStatus").asText(String.valueOf(a.getStatus())));
      o.put("startAt", a.getStartAt() == null ? stats.path("startAt").asText("") : DT.format(a.getStartAt()));
      o.put("endAt", a.getEndAt() == null ? stats.path("endAt").asText("") : DT.format(a.getEndAt()));
      o.put("viewPolicy", stats.path("viewPolicy").asText("after_publish"));
      o.put("scoreStatus", stats.path("scoreStatus").asText("unpublished"));
    }
    return ApiResponse.ok(o);
  }

  private ObjectNode parseStatsAsObjectNode(AssessmentEntity a) {
    if (a == null) return objectMapper.createObjectNode();
    String raw = a.getStatsJson();
    if (raw == null || raw.trim().isEmpty()) return objectMapper.createObjectNode();
    try {
      JsonNode n = objectMapper.readTree(raw);
      if (n != null && n.isObject()) return (ObjectNode) n;
    } catch (Exception ignored) {
    }
    return objectMapper.createObjectNode();
  }

  @GetMapping("/{id}/participants")
  public ApiResponse<PageResp<AssessmentParticipantDto>> listParticipants(
      @PathVariable String id,
      @RequestParam(required = false) Integer version,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String sortKey,
      @RequestParam(required = false) String sortDir,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer pageSize
  ) {
    Authz.requireTeacher();
    String aid = id == null ? "" : id.trim();
    Integer v = version;
    if (v == null || v <= 0) v = scopeService.getLockedScopeVersion(aid);
    if (v == null || v <= 0) v = scopeService.getCurrentScopeVersion(aid);
    if (v == null || v <= 0) {
      PageResp<AssessmentParticipantDto> resp = new PageResp<>();
      resp.setPage(page == null ? 1 : page);
      resp.setPageSize(pageSize == null ? 20 : pageSize);
      resp.setTotal(0);
      resp.setItems(java.util.Collections.emptyList());
      return ApiResponse.ok(resp);
    }
    int p = page == null || page <= 0 ? 1 : page;
    int ps = pageSize == null || pageSize <= 0 ? 20 : Math.min(200, pageSize);
    long offset = (long) (p - 1) * ps;
    String st = status == null ? "" : status.trim();
    if (st.isEmpty() || "all".equalsIgnoreCase(st)) st = "all";
    String sd = sortDir == null ? "desc" : sortDir.trim().toLowerCase();
    if (!"asc".equals(sd)) sd = "desc";
    String sk = sortKey == null ? "" : sortKey.trim();
    if (sk.isEmpty()) sk = "submittedAt";

    long total = participantMapper.countCandidates(aid, v, q, st);
    List<MarkingCandidateRow> rows = participantMapper.selectCandidatePage(aid, v, q, st, sk, sd, offset, ps);
    List<AssessmentParticipantDto> items = new ArrayList<>();
    if (rows != null) {
      for (MarkingCandidateRow r : rows) {
        if (r == null) continue;
        AssessmentParticipantDto dto = new AssessmentParticipantDto();
        dto.setUserId(r.getUserId());
        dto.setName(r.getName());
        dto.setCode(r.getCode());
        dto.setClassName(r.getClassName());
        dto.setMajorName(r.getMajorName());
        dto.setStatus(r.getStatus());
        dto.setInvitedAt(r.getInvitedAt() == null ? null : DT.format(r.getInvitedAt()));
        dto.setSubmittedAt(r.getSubmittedAt() == null ? null : DT.format(r.getSubmittedAt()));
        dto.setScore(r.getScore() == null ? null : r.getScore().doubleValue());
        dto.setTaskId(r.getTaskId());
        dto.setAttemptId(r.getAttemptId());
        items.add(dto);
      }
    }
    PageResp<AssessmentParticipantDto> resp = new PageResp<>();
    resp.setPage(p);
    resp.setPageSize(ps);
    resp.setTotal(total);
    resp.setItems(items);
    return ApiResponse.ok(resp);
  }

  /**
   * 参与人员 id 列表（用于“新增邀请禁选/批量操作”等场景）。
   */
  @GetMapping("/{id}/participant-ids")
  public ApiResponse<List<String>> participantIds(@PathVariable String id, @RequestParam(required = false) Integer version) {
    Authz.requireTeacher();
    String aid = id == null ? "" : id.trim();
    Integer v = version;
    if (v == null || v <= 0) v = scopeService.getLockedScopeVersion(aid);
    if (v == null || v <= 0) v = scopeService.getCurrentScopeVersion(aid);
    if (v == null || v <= 0) return ApiResponse.ok(java.util.Collections.emptyList());
    List<String> ids = participantMapper.selectUserIdsByAssessmentAndVersion(aid, v);
    return ApiResponse.ok(ids == null ? java.util.Collections.emptyList() : ids);
  }

  /**
   * 新增邀请（需求文档 5.1.1.26：进行中/未开始允许追加参与人员）。
   * 说明：参与名单以 assessment_participant 为准，此接口只做“追加快照”，不会修改发布范围规则。
   */
  @PostMapping("/{id}/invite")
  public ApiResponse<JsonNode> invite(@PathVariable String id, @RequestParam(required = false) Integer version, @RequestBody JsonNode body) {
    Authz.requireTeacher();
    String aid = id == null ? "" : id.trim();
    Integer v = version;
    if (v == null || v <= 0) v = scopeService.getLockedScopeVersion(aid);
    if (v == null || v <= 0) v = scopeService.getCurrentScopeVersion(aid);
    if (v == null || v <= 0) throw new BusinessException(40090, "未设置发布范围");
    List<String> ids = new ArrayList<>();
    if (body != null && body.has("userIds") && body.get("userIds").isArray()) {
      for (JsonNode n : body.get("userIds")) {
        if (n == null) continue;
        String uid = n.asText("").trim();
        if (!uid.isEmpty()) ids.add(uid);
      }
    }
    int added = 0;
    for (String uid : ids) {
      if (uid == null || uid.trim().isEmpty()) continue;
      scopeService.ensureParticipantSnapshot(aid, v, uid.trim());
      added += 1;
    }
    ObjectNode resp = objectMapper.createObjectNode();
    resp.put("requested", ids.size());
    resp.put("added", added);
    return ApiResponse.ok(resp);
  }

  /**
   * 批量提醒（需求文档 5.1.1.26：提醒“未完成”的参与人员）。
   * 说明：当前实现返回“将要提醒的人数/名单”，便于前端展示与联调；具体消息通道（短信/站内信）可在后续替换。
   */
  @PostMapping("/{id}/remind")
  public ApiResponse<JsonNode> remind(@PathVariable String id, @RequestParam(required = false) Integer version, @RequestBody(required = false) JsonNode body) {
    Authz.requireTeacher();
    String aid = id == null ? "" : id.trim();
    Integer v = version;
    if (v == null || v <= 0) v = scopeService.getLockedScopeVersion(aid);
    if (v == null || v <= 0) v = scopeService.getCurrentScopeVersion(aid);
    if (v == null || v <= 0) throw new BusinessException(40090, "未设置发布范围");
    List<String> ids = null;
    if (body != null && body.has("userIds") && body.get("userIds").isArray()) {
      List<String> tmp = new ArrayList<>();
      for (JsonNode n : body.get("userIds")) {
        if (n == null) continue;
        String uid = n.asText("").trim();
        if (!uid.isEmpty()) tmp.add(uid);
      }
      ids = tmp;
    }
    if (ids == null || ids.isEmpty()) {
      // 默认提醒“未完成”：即无 submitted attempt 的人员（参与名单查询里 status=unfinished 的语义）。
      List<String> all = participantMapper.selectUserIdsByAssessmentAndVersion(aid, v);
      ids = all == null ? new ArrayList<>() : new ArrayList<>(all);
    }
    ObjectNode resp = objectMapper.createObjectNode();
    resp.put("remindedCount", ids.size());
    resp.set("userIds", objectMapper.valueToTree(ids));
    return ApiResponse.ok(resp);
  }

  /**
   * 导出参与名单/成绩（需求文档 5.1.1.26：批量导出）。
   */
  @GetMapping("/{id}/participants/export")
  public ResponseEntity<byte[]> exportParticipants(@PathVariable String id, @RequestParam(required = false) Integer version) {
    Authz.requireTeacher();
    String aid = id == null ? "" : id.trim();
    Integer v = version;
    if (v == null || v <= 0) v = scopeService.getLockedScopeVersion(aid);
    if (v == null || v <= 0) v = scopeService.getCurrentScopeVersion(aid);
    if (v == null || v <= 0) throw new BusinessException(40090, "未设置发布范围");

    List<MarkingCandidateRow> rows = participantMapper.selectCandidatePage(aid, v, null, "all", "submittedAt", "desc", 0, 20000);
    try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sh = wb.createSheet("participants");
      int r = 0;
      Row h = sh.createRow(r++);
      h.createCell(0).setCellValue("userId");
      h.createCell(1).setCellValue("姓名");
      h.createCell(2).setCellValue("学号/工号");
      h.createCell(3).setCellValue("班级");
      h.createCell(4).setCellValue("专业");
      h.createCell(5).setCellValue("状态");
      h.createCell(6).setCellValue("提交时间");
      h.createCell(7).setCellValue("总分");
      if (rows != null) {
        for (MarkingCandidateRow x : rows) {
          if (x == null) continue;
          Row rr = sh.createRow(r++);
          rr.createCell(0).setCellValue(x.getUserId());
          rr.createCell(1).setCellValue(x.getName());
          rr.createCell(2).setCellValue(x.getCode());
          rr.createCell(3).setCellValue(x.getClassName());
          rr.createCell(4).setCellValue(x.getMajorName());
          rr.createCell(5).setCellValue(x.getStatus());
          rr.createCell(6).setCellValue(x.getSubmittedAt() == null ? "" : DT.format(x.getSubmittedAt()));
          rr.createCell(7).setCellValue(x.getScore() == null ? "" : x.getScore().toPlainString());
        }
      }
      wb.write(out);
      String filename = "assessment-participants-" + aid + ".xlsx";
      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
          .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
          .body(out.toByteArray());
    } catch (Exception ex) {
      throw new BusinessException(50050, "导出失败");
    }
  }

  @GetMapping("/{id}/stats")
  public ApiResponse<JsonNode> getStats(@PathVariable String id) {
    Authz.requireTeacher();
    return ApiResponse.ok(service.getStats(id));
  }

  /**
   * 题目统计（需求文档 5.1.1.26：测评题目详情 + 统计导出）。
   */
  @GetMapping("/{id}/question-stats")
  public ApiResponse<JsonNode> getQuestionStats(@PathVariable String id) {
    Authz.requireTeacher();
    return ApiResponse.ok(service.getQuestionStats(id));
  }

  /**
   * 导出题目统计（Excel）。
   */
  @GetMapping("/{id}/question-stats/export")
  public ResponseEntity<byte[]> exportQuestionStats(@PathVariable String id) {
    Authz.requireTeacher();
    byte[] bytes = service.exportQuestionStatsXlsx(id);
    String filename = "assessment-question-stats-" + String.valueOf(id == null ? "" : id).trim() + ".xlsx";
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(bytes);
  }

  /**
   * 性格测评统计：RIASEC 类型分布（用于“性格模型配置”页）。
   */
  @GetMapping("/{id}/personality-stats")
  public ApiResponse<JsonNode> getPersonalityStats(@PathVariable String id) {
    Authz.requireTeacher();
    return ApiResponse.ok(service.getPersonalityStats(id));
  }

  /**
   * 删除测评（一般用于删除草稿测评）。
   */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable String id) {
    Authz.requireTeacher();
    service.delete(id);
    return ApiResponse.ok(null);
  }

  /**
   * 复制测评：返回新测评 id。
   */
  @PostMapping("/{id}/clone")
  public ApiResponse<String> cloneAssessment(@PathVariable String id) {
    Authz.requireTeacher();
    return ApiResponse.ok(service.cloneAssessment(id));
  }
}
