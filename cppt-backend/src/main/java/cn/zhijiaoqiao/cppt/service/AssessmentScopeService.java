package cn.zhijiaoqiao.cppt.service;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeVersionEntity;
import java.util.List;

public interface AssessmentScopeService {
  List<AssessmentScopeRuleEntity> listRules(String assessmentId);

  List<AssessmentScopeRuleEntity> listRules(String assessmentId, Integer scopeVersion);

  List<AssessmentScopeVersionEntity> listVersions(String assessmentId);

  Integer getCurrentScopeVersion(String assessmentId);

  Integer getLockedScopeVersion(String assessmentId);

  int replaceRulesNewVersion(String assessmentId, String createdBy, List<AssessmentScopeRuleEntity> rules);

  boolean isStudentInScope(String assessmentId, String username);

  void ensureStudentCanAccess(String assessmentId, String username);

  void snapshotRoster(String assessmentId, Integer scopeVersion);

  void lockScopeVersion(String assessmentId, Integer scopeVersion);

  void ensureParticipantSnapshot(String assessmentId, Integer scopeVersion, String username);
}
