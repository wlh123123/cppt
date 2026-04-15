package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpEvalSubmission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Mapper for airp_eval_submission
 */
public interface AirpEvalSubmissionMapper extends BaseMapper<AirpEvalSubmission> {

    /**
     * 查询指定学生在某课程某作业下的最大尝试次数
     *
     * @param courseId  课程ID
     * @param homeworkId 作业ID
     * @param catalogId 目录ID
     * @param studentId  学生ID
     * @return 最大尝试次数
     */
    Integer selectMaxAttempt(@Param("courseId") Long courseId,
                             @Param("homeworkId") Long homeworkId,
                             @Param("catalogId") Long catalogId,
                             @Param("studentId") Long studentId);

    /**
     * 根据提交ID与学生ID查询提交记录
     */
    AirpEvalSubmission selectByIdAndStudent(@Param("submissionId") Long submissionId,
                                            @Param("studentId") Long studentId);

    /**
     * 查询按人批阅列表（学生及其提交记录）
     *
     * @param homeworkIds 作业ID列表（可选，空或null表示全部作业）
     * @param courseId 课程ID
     * @param catalogId 目录ID（可选，如果传入则按目录过滤）
     * @param groupId 分组ID（0或null表示全部学生，通常由前端传入；当 groupIds 不为空时可忽略）
     * @param groupIds 分组ID列表（可选，用于按多个分组过滤；当不为空时优先生效）
     * @param submissionStatus 提交状态过滤（1进行中/2已提交/4已超时等）
     * @param reviewStatusList 批阅状态过滤列表（0未批/1批阅中/2已批）
     * @param keyword 姓名/学号模糊匹配
     * @return 学生及其提交记录列表
     */
    List<Map<String, Object>> selectStudentReviewList(
            @Param("homeworkIds") java.util.List<Long> homeworkIds,
            @Param("courseId") Long courseId,
            @Param("catalogId") Long catalogId,
            @Param("groupId") Long groupId,
            @Param("groupIds") java.util.List<Long> groupIds,
            @Param("submissionStatus") Integer submissionStatus,
            @Param("reviewStatusList") java.util.List<Integer> reviewStatusList,
            @Param("keyword") String keyword);

    /**
     * 统计按人批阅摘要信息
     *
     * @param homeworkId 作业ID
     * @param courseId 课程ID
     * @param catalogId 目录ID（可选，如果传入则按目录过滤）
     * @param groupId 分组ID（0或null表示全部学生，通常由前端传入；当 groupIds 不为空时可忽略）
     * @param groupIds 分组ID列表（可选，用于按多个分组过滤；当不为空时优先生效）
     * @return 统计信息（totalStudents, submittedCount, unsubmittedCount）
     */
    Map<String, Object> selectStudentReviewSummary(
            @Param("homeworkId") Long homeworkId,
            @Param("courseId") Long courseId,
            @Param("catalogId") Long catalogId,
            @Param("groupId") Long groupId,
            @Param("groupIds") java.util.List<Long> groupIds);

    /**
     * 根据课程ID和学生ID列表删除提交记录
     * 用于删除课程关联学生时，一并删除该学生在该课程下所有作业的提交记录
     *
     * @param courseId 课程ID
     * @param studentIds 学生ID数组（String类型，需要转换为Long）
     * @return 删除的记录数
     */
    int deleteByCourseIdAndStudentIds(
            @Param("courseId") Long courseId,
            @Param("studentIds") String[] studentIds);

    /**
     * 根据课程ID、目录ID和作业ID列表删除提交记录
     * 用于删除课程关联作业时，一并删除该作业在该课程目录下所有学生的提交记录
     *
     * @param courseId 课程ID
     * @param catalogId 目录ID
     * @param homeworkIds 作业ID列表
     * @return 删除的记录数
     */
    int deleteByCourseIdAndCatalogIdAndHomeworkIds(
            @Param("courseId") Long courseId,
            @Param("catalogId") Long catalogId,
            @Param("homeworkIds") java.util.List<Long> homeworkIds);
}



