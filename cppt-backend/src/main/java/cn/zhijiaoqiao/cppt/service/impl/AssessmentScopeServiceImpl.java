package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentParticipantEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeVersionEntity;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentParticipantMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentScopeRuleMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentScopeVersionMapper;
import cn.zhijiaoqiao.cppt.mapper.UserOrgProfileMapper;
import cn.zhijiaoqiao.cppt.service.AssessmentScopeService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssessmentScopeServiceImpl implements AssessmentScopeService {
  private final AssessmentScopeRuleMapper ruleMapper;
  private final AssessmentScopeVersionMapper versionMapper;
  private final UserOrgProfileMapper profileMapper;
  private final AssessmentParticipantMapper participantMapper;
  private final AssessmentMapper assessmentMapper;
  private final ObjectMapper objectMapper;

  @Override
  public List<AssessmentScopeRuleEntity> listRules(String assessmentId) {
    if (assessmentId == null || assessmentId.trim().isEmpty()) return java.util.Collections.emptyList();
    String aid = assessmentId.trim();
    AssessmentScopeVersionEntity cur = versionMapper.getCurrent(aid);
    if (cur != null && cur.getVersion() != null && cur.getVersion() > 0) {
      return ruleMapper.listByAssessmentIdAndVersion(aid, cur.getVersion());
    }
    Integer v = ruleMapper.selectMaxScopeVersion(aid);
    if (v == null || v <= 0) return java.util.Collections.emptyList();
    AssessmentScopeVersionEntity init = new AssessmentScopeVersionEntity();
    init.setAssessmentId(aid);
    init.setVersion(v);
    init.setIsCurrent(1);
    versionMapper.insert(init);
    return ruleMapper.listByAssessmentIdAndVersion(aid, v);
  }

  @Override
  @Transactional
  public int replaceRulesNewVersion(String assessmentId, String createdBy, List<AssessmentScopeRuleEntity> rules) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) return 0;
    Integer max = versionMapper.selectMaxVersion(aid);
    int next = (max == null ? 0 : max) + 1;
    versionMapper.update(null, Wrappers.lambdaUpdate(AssessmentScopeVersionEntity.class)
        .eq(AssessmentScopeVersionEntity::getAssessmentId, aid)
        .set(AssessmentScopeVersionEntity::getIsCurrent, 0));
    AssessmentScopeVersionEntity v = new AssessmentScopeVersionEntity();
    v.setAssessmentId(aid);
    v.setVersion(next);
    v.setIsCurrent(1);
    String by = createdBy == null ? null : createdBy.trim();
    v.setCreatedBy(by == null || by.isEmpty() ? null : by);
    versionMapper.insert(v);

    if (rules == null || rules.isEmpty()) return next;
    for (AssessmentScopeRuleEntity r : rules) {
      if (r == null) continue;
      String type = r.getRuleType() == null ? "" : r.getRuleType().trim();
      if (type.isEmpty()) continue;
      AssessmentScopeRuleEntity e = new AssessmentScopeRuleEntity();
      e.setAssessmentId(aid);
      e.setScopeVersion(next);
      e.setRuleType(type);
      e.setRefId(r.getRefId());
      String key = r.getRefKey() == null ? null : r.getRefKey().trim();
      e.setRefKey(key == null || key.isEmpty() ? null : key);
      ruleMapper.insert(e);
    }
    return next;
  }

  @Override
  public List<AssessmentScopeRuleEntity> listRules(String assessmentId, Integer scopeVersion) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) return java.util.Collections.emptyList();
    if (scopeVersion == null || scopeVersion <= 0) return listRules(aid);
    return ruleMapper.listByAssessmentIdAndVersion(aid, scopeVersion);
  }

  @Override
  public List<AssessmentScopeVersionEntity> listVersions(String assessmentId) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) return java.util.Collections.emptyList();
    return versionMapper.listByAssessmentId(aid);
  }

  @Override
  public Integer getCurrentScopeVersion(String assessmentId) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) return null;
    AssessmentScopeVersionEntity cur = versionMapper.getCurrent(aid);
    if (cur != null && cur.getVersion() != null && cur.getVersion() > 0) return cur.getVersion();
    Integer v = ruleMapper.selectMaxScopeVersion(aid);
    if (v == null || v <= 0) return null;
    AssessmentScopeVersionEntity init = new AssessmentScopeVersionEntity();
    init.setAssessmentId(aid);
    init.setVersion(v);
    init.setIsCurrent(1);
    versionMapper.insert(init);
    return v;
  }

  @Override
  public Integer getLockedScopeVersion(String assessmentId) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) return null;
    AssessmentEntity as = assessmentMapper.selectById(aid);
    if (as == null) return null;
    String raw = as.getStatsJson();
    if (raw == null || raw.trim().isEmpty()) return null;
    try {
      JsonNode n = objectMapper.readTree(raw);
      int v = n.path("scopeVersionLocked").asInt(0);
      return v <= 0 ? null : v;
    } catch (Exception ignored) {
      return null;
    }
  }

  @Override
  public boolean isStudentInScope(String assessmentId, String username) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    String u = username == null ? "" : username.trim();
    if (aid.isEmpty() || u.isEmpty()) return false;
    Integer locked = getLockedScopeVersion(aid);
    List<AssessmentScopeRuleEntity> rules = locked == null ? listRules(aid) : listRules(aid, locked);
    if (rules != null && !rules.isEmpty()) {
      if (matchesRules(rules, u)) return true;
      return false;
    }
    Long cnt = participantMapper.selectCount(Wrappers.lambdaQuery(AssessmentParticipantEntity.class)
        .eq(AssessmentParticipantEntity::getAssessmentId, aid)
        .eq(locked != null, AssessmentParticipantEntity::getScopeVersion, locked)
        .eq(AssessmentParticipantEntity::getUserId, u));
    if (cnt != null && cnt > 0) return true;

    Long rosterCnt = participantMapper.selectCount(Wrappers.lambdaQuery(AssessmentParticipantEntity.class)
        .eq(AssessmentParticipantEntity::getAssessmentId, aid)
        .eq(locked != null, AssessmentParticipantEntity::getScopeVersion, locked));
    return rosterCnt == null || rosterCnt <= 0;
  }

  @Override
  public void ensureStudentCanAccess(String assessmentId, String username) {
    if (!isStudentInScope(assessmentId, username)) throw new BusinessException(40313, "不在测评范围内");
  }

  @Override
  @Transactional
  public void snapshotRoster(String assessmentId, Integer scopeVersion) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) return;
    int v = scopeVersion == null ? 0 : scopeVersion;
    if (v <= 0) {
      Integer cur = getCurrentScopeVersion(aid);
      v = (cur == null || cur <= 0) ? 1 : cur;
    }
    Long existing = participantMapper.selectCount(Wrappers.lambdaQuery(AssessmentParticipantEntity.class)
        .eq(AssessmentParticipantEntity::getAssessmentId, aid)
        .eq(AssessmentParticipantEntity::getScopeVersion, v));
    if (existing != null && existing > 0) return;

    List<AssessmentScopeRuleEntity> rules = ruleMapper.listByAssessmentIdAndVersion(aid, v);
    if (rules == null || rules.isEmpty()) return;

    ScopeSets s = toScopeSets(rules);
    List<UserOrgProfileMapper.StudentRosterRow> rows = profileMapper.listStudentRoster(
        s.matchAll, s.usernames, s.classIds, s.majorIds, s.collegeIds);
    if (rows == null || rows.isEmpty()) return;

    List<AssessmentParticipantEntity> items = new ArrayList<>();
    for (UserOrgProfileMapper.StudentRosterRow r : rows) {
      if (r == null) continue;
      String u = r.getUsername();
      if (u == null || u.trim().isEmpty()) continue;
      AssessmentParticipantEntity p = new AssessmentParticipantEntity();
      p.setAssessmentId(aid);
      p.setScopeVersion(v);
      p.setUserId(u.trim());
      p.setName(r.getName());
      p.setCode(r.getCode());
      p.setClassName(r.getClassName());
      p.setMajorName(r.getMajorName());
      items.add(p);
    }
    if (items.isEmpty()) return;

    participantMapper.deleteByAssessmentIdAndVersion(aid, v);
    int batchSize = 500;
    for (int i = 0; i < items.size(); i += batchSize) {
      participantMapper.insertBatch(items.subList(i, Math.min(i + batchSize, items.size())));
    }
  }

  @Override
  @Transactional
  public void lockScopeVersion(String assessmentId, Integer scopeVersion) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    if (aid.isEmpty()) return;
    int v = scopeVersion == null ? 0 : scopeVersion;
    if (v <= 0) return;
    AssessmentEntity as = assessmentMapper.selectById(aid);
    if (as == null) return;
    ObjectNode stats;
    try {
      stats = as.getStatsJson() == null || as.getStatsJson().trim().isEmpty()
          ? objectMapper.createObjectNode()
          : (ObjectNode) objectMapper.readTree(as.getStatsJson());
    } catch (Exception ignored) {
      stats = objectMapper.createObjectNode();
    }
    stats.put("scopeVersionLocked", v);
    as.setStatsJson(stats.toString());
    assessmentMapper.updateById(as);
  }

  @Override
  @Transactional
  public void ensureParticipantSnapshot(String assessmentId, Integer scopeVersion, String username) {
    String aid = assessmentId == null ? "" : assessmentId.trim();
    String u = username == null ? "" : username.trim();
    if (aid.isEmpty() || u.isEmpty()) return;
    int scopeV = scopeVersion == null ? 0 : scopeVersion;
    if (scopeV <= 0) {
      Integer locked = getLockedScopeVersion(aid);
      if (locked != null && locked > 0) scopeV = locked;
      else {
        Integer cur = getCurrentScopeVersion(aid);
        scopeV = (cur == null || cur <= 0) ? 1 : cur;
      }
    }
    Long cnt = participantMapper.selectCount(Wrappers.lambdaQuery(AssessmentParticipantEntity.class)
        .eq(AssessmentParticipantEntity::getAssessmentId, aid)
        .eq(AssessmentParticipantEntity::getScopeVersion, scopeV)
        .eq(AssessmentParticipantEntity::getUserId, u));
    if (cnt != null && cnt > 0) return;

    UserOrgProfileMapper.UserOrgProfileView view = profileMapper.findViewByUsername(u);
    AssessmentParticipantEntity p = new AssessmentParticipantEntity();
    p.setAssessmentId(aid);
    p.setScopeVersion(scopeV);
    p.setUserId(u);
    if (view != null) {
      p.setName(view.getName());
      p.setCode(view.getCode());
      p.setClassName(view.getClassName());
      p.setMajorName(view.getMajorName());
    }
    participantMapper.insert(p);
  }

  private boolean matchesRules(List<AssessmentScopeRuleEntity> rules, String username) {
    UserOrgProfileMapper.UserOrgProfileView v = profileMapper.findViewByUsername(username);
    Long classId = v == null ? null : v.getClassId();
    Long majorId = v == null ? null : v.getMajorId();
    Long collegeId = v == null ? null : v.getCollegeId();
    for (AssessmentScopeRuleEntity r : rules) {
      if (r == null) continue;
      String type = r.getRuleType() == null ? "" : r.getRuleType().trim();
      if (type.isEmpty()) continue;
      if ("all".equalsIgnoreCase(type)) return true;
      if ("user".equalsIgnoreCase(type)) {
        String k = r.getRefKey() == null ? "" : r.getRefKey().trim();
        if (!k.isEmpty() && k.equals(username)) return true;
      }
      if ("class".equalsIgnoreCase(type) && classId != null && r.getRefId() != null && classId.equals(r.getRefId())) return true;
      if ("major".equalsIgnoreCase(type) && majorId != null && r.getRefId() != null && majorId.equals(r.getRefId())) return true;
      if ("college".equalsIgnoreCase(type) && collegeId != null && r.getRefId() != null && collegeId.equals(r.getRefId())) return true;
    }
    return false;
  }

  private ScopeSets toScopeSets(List<AssessmentScopeRuleEntity> rules) {
    ScopeSets s = new ScopeSets();
    for (AssessmentScopeRuleEntity r : rules) {
      if (r == null) continue;
      String type = r.getRuleType() == null ? "" : r.getRuleType().trim();
      if (type.isEmpty()) continue;
      if ("all".equalsIgnoreCase(type)) s.matchAll = true;
      if ("user".equalsIgnoreCase(type)) {
        String k = r.getRefKey() == null ? "" : r.getRefKey().trim();
        if (!k.isEmpty()) s.usernames.add(k);
      }
      if ("class".equalsIgnoreCase(type) && r.getRefId() != null) s.classIds.add(r.getRefId());
      if ("major".equalsIgnoreCase(type) && r.getRefId() != null) s.majorIds.add(r.getRefId());
      if ("college".equalsIgnoreCase(type) && r.getRefId() != null) s.collegeIds.add(r.getRefId());
    }
    return s;
  }

  private static class ScopeSets {
    boolean matchAll = false;
    List<String> usernames = new ArrayList<>();
    List<Long> classIds = new ArrayList<>();
    List<Long> majorIds = new ArrayList<>();
    List<Long> collegeIds = new ArrayList<>();
  }
}
