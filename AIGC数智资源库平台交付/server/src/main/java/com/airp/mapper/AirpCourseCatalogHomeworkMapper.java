package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseCatalogHomework;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface AirpCourseCatalogHomeworkMapper extends BaseMapper<AirpCourseCatalogHomework> {

    List<Map<String, Object>> selectHomeworksByCatalogId(@Param("catalogId") Long catalogId);

    int insertBatch(@Param("list") List<AirpCourseCatalogHomework> list);

    int deleteByCatalogIdAndHomeworkIds(@Param("catalogId") Long catalogId, @Param("homeworkIds") List<Long> homeworkIds);

    int updateHomeworkSetting(@Param("id") Long id, @Param("isRequired") Integer isRequired, 
                             @Param("knowledgePoint") String knowledgePoint, 
                             @Param("groupIds") String groupIds,
                             @Param("updateBy") String updateBy, 
                             @Param("updateUser") String updateUser);
    
    Long selectRelationIdByCatalogIdAndHomeworkId(@Param("catalogId") Long catalogId, @Param("homeworkId") Long homeworkId);

    List<Map<String, Object>> selectHomeworksByClassId(@Param("classId") Long classId);

    // 调试用：检查班级作业数据
    List<Map<String, Object>> debugClassHomeworkData(@Param("classId") Long classId);

    // 按作业查询关联班级列表（distinct）
    List<Map<String, Object>> selectClassesByHomeworkId(@Param("homeworkId") Long homeworkId);

    // 根据作业ID查询引用该作业的课程目录信息（关联课程和目录信息）
    List<Map<String, Object>> selectCatalogsByHomeworkId(@Param("homeworkId") Long homeworkId);

    // 查询作业在指定班级下的学生布置目标（student 目标）
    List<Map<String, Object>> selectStudentTargetsByHomeworkAndClass(@Param("homeworkId") Long homeworkId,
                                                                     @Param("classId") Long classId);

    // removed updateRelationClassId to avoid dependency on ch.class_id
    
    /**
     * 根据课程ID查询所有目录作业关联
     * 
     * @param courseId 课程ID
     * @return 作业关联列表
     */
    List<AirpCourseCatalogHomework> selectByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 查询课程作业概览列表
     *
     * @param courseId 课程ID
     * @param catalogId 目录ID（可选，筛选某一章节）
     * @param groupId 学生分组ID（可选，缺省表示全量）
     * @param keyword 作业标题模糊搜索
     * @param status 作业进度过滤（not_started、in_progress、ended）
     * @param reviewStatus 批阅状态过滤（0未批、1批阅中、2已批）
     * @return 作业概览列表
     */
    List<java.util.Map<String, Object>> selectHomeworkOverview(
            @Param("courseId") Long courseId,
            @Param("catalogId") Long catalogId,
            @Param("groupId") Long groupId,
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("reviewStatus") Integer reviewStatus);

    /**
     * 批量更新作业排序
     * 
     * @param catalogId 目录ID
     * @param relationIds 关联ID列表（按新顺序排列）
     * @param updateBy 更新人ID
     * @param updateUser 更新人用户名
     * @return 更新的记录数
     */
    int updateSortOrderBatch(@Param("catalogId") Long catalogId, 
                             @Param("relationIds") List<Long> relationIds,
                             @Param("updateBy") String updateBy,
                             @Param("updateUser") String updateUser);
    
    /**
     * 验证关联ID是否属于指定目录
     * 
     * @param catalogId 目录ID
     * @param relationIds 关联ID列表
     * @return 实际属于该目录的关联ID数量
     */
    int countByCatalogIdAndRelationIds(@Param("catalogId") Long catalogId, 
                                       @Param("relationIds") List<Long> relationIds);
    
    /**
     * 统计作业在课程中的引用数量
     *
     * @param homeworkId 作业ID
     * @return 引用数量
     */
    int countReferencesByHomeworkId(@Param("homeworkId") Long homeworkId);

    /**
     * 根据目录ID批量删除目录-作业关联
     *
     * @param catalogIds 目录ID列表
     * @return 删除记录数
     */
    int deleteByCatalogIds(@Param("catalogIds") java.util.List<Long> catalogIds);
}

