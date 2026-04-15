package cn.zhijiaoqiao.cppt.mapper;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AssessmentScopeRuleMapper extends BaseMapper<AssessmentScopeRuleEntity> {
  @Select("SELECT COALESCE(MAX(scope_version), 0) FROM assessment_scope_rule WHERE assessment_id = #{assessmentId}")
  Integer selectMaxScopeVersion(@Param("assessmentId") String assessmentId);

  @Select("SELECT * FROM assessment_scope_rule WHERE assessment_id = #{assessmentId} AND scope_version = #{scopeVersion} ORDER BY id ASC")
  List<AssessmentScopeRuleEntity> listByAssessmentIdAndVersion(@Param("assessmentId") String assessmentId, @Param("scopeVersion") Integer scopeVersion);

  @Select({
      "<script>",
      "SELECT r.*",
      "FROM assessment_scope_rule r",
      "JOIN assessment_scope_version v",
      "  ON v.assessment_id = r.assessment_id",
      " AND v.version = r.scope_version",
      " AND v.is_current = 1",
      "WHERE r.assessment_id = #{assessmentId}",
      "ORDER BY r.id ASC",
      "</script>"
  })
  List<AssessmentScopeRuleEntity> listCurrentByAssessmentId(@Param("assessmentId") String assessmentId);

  @Select({
      "<script>",
      "SELECT DISTINCT assessment_id",
      "FROM assessment_scope_rule r",
      "JOIN assessment_scope_version v",
      "  ON v.assessment_id = r.assessment_id",
      " AND v.version = r.scope_version",
      " AND v.is_current = 1",
      "WHERE",
      "  (r.rule_type = 'all')",
      "  OR (r.rule_type = 'user' AND r.ref_key = #{username})",
      "  <if test='classId != null'>OR (r.rule_type = 'class' AND r.ref_id = #{classId})</if>",
      "  <if test='majorId != null'>OR (r.rule_type = 'major' AND r.ref_id = #{majorId})</if>",
      "  <if test='collegeId != null'>OR (r.rule_type = 'college' AND r.ref_id = #{collegeId})</if>",
      "</script>"
  })
  List<String> selectAssessmentIdsForUser(
      @Param("username") String username,
      @Param("classId") Long classId,
      @Param("majorId") Long majorId,
      @Param("collegeId") Long collegeId);
}
