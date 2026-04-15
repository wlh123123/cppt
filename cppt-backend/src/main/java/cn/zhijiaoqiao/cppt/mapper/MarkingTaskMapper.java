package cn.zhijiaoqiao.cppt.mapper;

import cn.zhijiaoqiao.cppt.domain.entity.MarkingTaskEntity;
import cn.zhijiaoqiao.cppt.mapper.row.MarkingJobAggRow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MarkingTaskMapper extends BaseMapper<MarkingTaskEntity> {
  @Update({
      "UPDATE marking_task",
      "SET",
      "  grader_id = IFNULL(grader_id, #{graderId}),",
      "  claimed_at = IFNULL(claimed_at, NOW()),",
      "  status = CASE WHEN status = 'pending' THEN 'in_progress' ELSE status END",
      "WHERE id = #{taskId}",
      "  AND status &lt;&gt; 'done'",
      "  AND (grader_id IS NULL OR grader_id = #{graderId})"
  })
  int claimAtomic(@Param("taskId") Long taskId, @Param("graderId") String graderId);

  @Select({
      "<script>",
      "SELECT",
      "  a.id AS assessmentId,",
      "  a.name AS assessmentName,",
      "  a.type AS type,",
      "  a.scope AS scope,",
      "  ap.className AS className,",
      "  ap.majorName AS majorName,",
      "  a.start_at AS startAt,",
      "  a.end_at AS endAt,",
      "  agg.pendingCount AS pendingCount,",
      "  agg.doneCount AS doneCount,",
      "  agg.totalCount AS totalCount,",
      "  agg.updatedAt AS updatedAt",
      "FROM (",
      "  SELECT",
      "    assessment_id AS assessmentId,",
      "    SUM(CASE WHEN status IN ('pending','in_progress') THEN 1 ELSE 0 END) AS pendingCount,",
      "    SUM(CASE WHEN status = 'done' THEN 1 ELSE 0 END) AS doneCount,",
      "    COUNT(1) AS totalCount,",
      "    MAX(updated_at) AS updatedAt",
      "  FROM marking_task",
      "  GROUP BY assessment_id",
      ") agg",
      "JOIN assessment a ON a.id = agg.assessmentId",
      "LEFT JOIN (",
      "  SELECT",
      "    assessment_id,",
      "    CASE",
      "      WHEN COUNT(DISTINCT NULLIF(TRIM(class_name), '')) = 0 THEN ''",
      "      WHEN COUNT(DISTINCT NULLIF(TRIM(class_name), '')) = 1 THEN MAX(class_name)",
      "      ELSE CONCAT('多个班级(', COUNT(DISTINCT NULLIF(TRIM(class_name), '')), ')')",
      "    END AS className,",
      "    CASE",
      "      WHEN COUNT(DISTINCT NULLIF(TRIM(major_name), '')) = 0 THEN ''",
      "      WHEN COUNT(DISTINCT NULLIF(TRIM(major_name), '')) = 1 THEN MAX(major_name)",
      "      ELSE CONCAT('多个专业(', COUNT(DISTINCT NULLIF(TRIM(major_name), '')), ')')",
      "    END AS majorName",
      "  FROM assessment_participant",
      "  GROUP BY assessment_id",
      ") ap ON ap.assessment_id = a.id",
      "WHERE a.need_marking = 1",
      "  <if test='q != null and q != \"\"'>AND a.name LIKE CONCAT('%', #{q}, '%')</if>",
      "  <if test='type != null and type != \"\" and type != \"all\"'>AND a.type = #{type}</if>",
      "  <if test='startAt != null'>AND a.end_at &gt;= #{startAt}</if>",
      "  <if test='endAt != null'>AND a.start_at &lt;= #{endAt}</if>",
      "  <if test='status == \"unfinished\"'>AND agg.pendingCount &gt; 0</if>",
      "  <if test='status == \"done\"'>AND agg.pendingCount = 0 AND agg.totalCount &gt; 0</if>",
      "ORDER BY",
      "  <choose>",
      "    <when test='sortKey == \"endAt\"'>a.end_at</when>",
      "    <when test='sortKey == \"startAt\"'>a.start_at</when>",
      "    <when test='sortKey == \"pending\"'>agg.pendingCount</when>",
      "    <when test='sortKey == \"name\"'>a.name</when>",
      "    <otherwise>agg.updatedAt</otherwise>",
      "  </choose>",
      "  <choose>",
      "    <when test='sortDir == \"asc\"'>ASC</when>",
      "    <otherwise>DESC</otherwise>",
      "  </choose>",
      "LIMIT #{limit} OFFSET #{offset}",
      "</script>"
  })
  List<MarkingJobAggRow> selectJobPage(
      @Param("q") String q,
      @Param("status") String status,
      @Param("type") String type,
      @Param("startAt") LocalDateTime startAt,
      @Param("endAt") LocalDateTime endAt,
      @Param("sortKey") String sortKey,
      @Param("sortDir") String sortDir,
      @Param("offset") long offset,
      @Param("limit") long limit);

  @Select({
      "<script>",
      "SELECT COUNT(1) FROM (",
      "  SELECT a.id",
      "  FROM (",
      "    SELECT",
      "      assessment_id AS assessmentId,",
      "      SUM(CASE WHEN status IN ('pending','in_progress') THEN 1 ELSE 0 END) AS pendingCount,",
      "      COUNT(1) AS totalCount",
      "    FROM marking_task",
      "    GROUP BY assessment_id",
      "  ) agg",
      "  JOIN assessment a ON a.id = agg.assessmentId",
      "  WHERE a.need_marking = 1",
      "    <if test='q != null and q != \"\"'>AND a.name LIKE CONCAT('%', #{q}, '%')</if>",
      "    <if test='type != null and type != \"\" and type != \"all\"'>AND a.type = #{type}</if>",
      "    <if test='startAt != null'>AND a.end_at &gt;= #{startAt}</if>",
      "    <if test='endAt != null'>AND a.start_at &lt;= #{endAt}</if>",
      "    <if test='status == \"unfinished\"'>AND agg.pendingCount &gt; 0</if>",
      "    <if test='status == \"done\"'>AND agg.pendingCount = 0 AND agg.totalCount &gt; 0</if>",
      ") x",
      "</script>"
  })
  long countJobs(
      @Param("q") String q,
      @Param("status") String status,
      @Param("type") String type,
      @Param("startAt") LocalDateTime startAt,
      @Param("endAt") LocalDateTime endAt);
}
