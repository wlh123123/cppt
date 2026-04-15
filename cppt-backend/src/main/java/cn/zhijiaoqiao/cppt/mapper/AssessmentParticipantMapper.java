package cn.zhijiaoqiao.cppt.mapper;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentParticipantEntity;
import cn.zhijiaoqiao.cppt.mapper.row.MarkingCandidateRow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AssessmentParticipantMapper extends BaseMapper<AssessmentParticipantEntity> {
  @Delete("DELETE FROM assessment_participant WHERE assessment_id = #{assessmentId}")
  int deleteByAssessmentId(@Param("assessmentId") String assessmentId);

  @Delete("DELETE FROM assessment_participant WHERE assessment_id = #{assessmentId} AND scope_version = #{scopeVersion}")
  int deleteByAssessmentIdAndVersion(@Param("assessmentId") String assessmentId, @Param("scopeVersion") Integer scopeVersion);

  @Insert({
      "<script>",
      "INSERT INTO assessment_participant (assessment_id, scope_version, user_id, name, code, class_name, major_name)",
      "VALUES",
      "<foreach collection='items' item='it' separator=','>",
      "(",
      "  #{it.assessmentId},",
      "  #{it.scopeVersion},",
      "  #{it.userId},",
      "  #{it.name},",
      "  #{it.code},",
      "  #{it.className},",
      "  #{it.majorName}",
      ")",
      "</foreach>",
      "</script>"
  })
  int insertBatch(@Param("items") List<AssessmentParticipantEntity> items);

  @Select("SELECT DISTINCT assessment_id FROM assessment_participant WHERE user_id = #{userId}")
  List<String> selectAssessmentIdsByUser(@Param("userId") String userId);

  @Select("SELECT COALESCE(MAX(scope_version), 0) FROM assessment_participant WHERE assessment_id = #{assessmentId}")
  Integer selectMaxScopeVersion(@Param("assessmentId") String assessmentId);

  @Select("SELECT DISTINCT scope_version FROM assessment_participant WHERE assessment_id = #{assessmentId} ORDER BY scope_version DESC")
  List<Integer> selectDistinctScopeVersions(@Param("assessmentId") String assessmentId);

  @Select("SELECT user_id FROM assessment_participant WHERE assessment_id = #{assessmentId} AND scope_version = #{scopeVersion}")
  List<String> selectUserIdsByAssessmentAndVersion(@Param("assessmentId") String assessmentId, @Param("scopeVersion") Integer scopeVersion);

  @Select({
      "<script>",
      "SELECT",
      "  p.user_id AS userId,",
      "  p.name AS name,",
      "  p.code AS code,",
      "  p.class_name AS className,",
      "  p.major_name AS majorName,",
      "  CASE",
      "    WHEN at.id IS NULL THEN 'unfinished'",
      "    WHEN mt.status IN ('pending','in_progress') THEN 'to_review'",
      "    ELSE 'done'",
      "  END AS status,",
      "  p.created_at AS invitedAt,",
      "  at.submitted_at AS submittedAt,",
      "  at.total_score AS score,",
      "  mt.id AS taskId,",
      "  at.id AS attemptId",
      "FROM assessment_participant p",
      "LEFT JOIN (",
      "  SELECT MAX(id) AS id, user_id",
      "  FROM attempt",
      "  WHERE assessment_id = #{assessmentId} AND status = 'submitted'",
      "  GROUP BY user_id",
      ") latest ON latest.user_id = p.user_id",
      "LEFT JOIN attempt at ON at.id = latest.id",
      "LEFT JOIN marking_task mt ON mt.attempt_id = at.id",
      "WHERE p.assessment_id = #{assessmentId}",
      "  AND p.scope_version = #{scopeVersion}",
      "  <if test='q != null and q != \"\"'>",
      "    AND (p.name LIKE CONCAT('%', #{q}, '%')",
      "      OR p.code LIKE CONCAT('%', #{q}, '%')",
      "      OR p.user_id LIKE CONCAT('%', #{q}, '%'))",
      "  </if>",
      "  <if test='status == \"unfinished\"'>AND at.id IS NULL</if>",
      "  <if test='status == \"to_review\"'>AND mt.status IN ('pending','in_progress')</if>",
      "  <if test='status == \"done\"'>AND at.id IS NOT NULL AND (mt.status IS NULL OR mt.status NOT IN ('pending','in_progress'))</if>",
      "ORDER BY",
      "  <choose>",
      "    <when test='sortKey == \"status\"'>",
      "      CASE",
      "        WHEN at.id IS NOT NULL AND mt.status IN ('pending','in_progress') THEN 0",
      "        WHEN at.id IS NOT NULL THEN 1",
      "        ELSE 2",
      "      END",
      "    </when>",
      "    <when test='sortKey == \"score\"'>at.total_score</when>",
      "    <when test='sortKey == \"submittedAt\"'>at.submitted_at</when>",
      "    <otherwise>at.submitted_at</otherwise>",
      "  </choose>",
      "  <choose>",
      "    <when test='sortDir == \"asc\"'>ASC</when>",
      "    <otherwise>DESC</otherwise>",
      "  </choose>,",
      "  p.user_id ASC",
      "LIMIT #{limit} OFFSET #{offset}",
      "</script>"
  })
  List<MarkingCandidateRow> selectCandidatePage(
      @Param("assessmentId") String assessmentId,
      @Param("scopeVersion") Integer scopeVersion,
      @Param("q") String q,
      @Param("status") String status,
      @Param("sortKey") String sortKey,
      @Param("sortDir") String sortDir,
      @Param("offset") long offset,
      @Param("limit") long limit);

  @Select({
      "<script>",
      "SELECT COUNT(1)",
      "FROM assessment_participant p",
      "LEFT JOIN (",
      "  SELECT MAX(id) AS id, user_id",
      "  FROM attempt",
      "  WHERE assessment_id = #{assessmentId} AND status = 'submitted'",
      "  GROUP BY user_id",
      ") latest ON latest.user_id = p.user_id",
      "LEFT JOIN attempt at ON at.id = latest.id",
      "LEFT JOIN marking_task mt ON mt.attempt_id = at.id",
      "WHERE p.assessment_id = #{assessmentId}",
      "  AND p.scope_version = #{scopeVersion}",
      "  <if test='q != null and q != \"\"'>",
      "    AND (p.name LIKE CONCAT('%', #{q}, '%')",
      "      OR p.code LIKE CONCAT('%', #{q}, '%')",
      "      OR p.user_id LIKE CONCAT('%', #{q}, '%'))",
      "  </if>",
      "  <if test='status == \"unfinished\"'>AND at.id IS NULL</if>",
      "  <if test='status == \"to_review\"'>AND mt.status IN ('pending','in_progress')</if>",
      "  <if test='status == \"done\"'>AND at.id IS NOT NULL AND (mt.status IS NULL OR mt.status NOT IN ('pending','in_progress'))</if>",
      "</script>"
  })
  long countCandidates(
      @Param("assessmentId") String assessmentId,
      @Param("scopeVersion") Integer scopeVersion,
      @Param("q") String q,
      @Param("status") String status);
}
