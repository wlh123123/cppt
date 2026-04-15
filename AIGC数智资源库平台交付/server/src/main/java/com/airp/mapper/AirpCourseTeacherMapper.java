package com.airp.mapper;

import com.airp.model.dto.response.course.CourseTeacherVO;
import com.airp.model.entity.course.AirpCourseTeacherRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AirpCourseTeacherMapper
 * 
 * <p>课程-教师关联数据访问层，提供：
 * 1. 查询：根据课程ID获取教师列表（关联 airp_course_teacher_relation 和 airp_org_teacher）
 * 2. 增删改：对 airp_course_teacher_relation 表的操作</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/28
 */
@Mapper
public interface AirpCourseTeacherMapper {

    /**
     * 关联查询课程教师信息（关联 airp_course_teacher_relation 和 airp_org_teacher）
     * 
     * @param courseId 课程ID
     * @return 教师详细信息列表
     */
    List<CourseTeacherVO> selectByCourseIdWithTeacherInfo(@Param("courseId") Long courseId);

    
    /**
     * 批量插入教师关联记录
     */
    int insertTeacherRelationBatch(@Param("list") List<AirpCourseTeacherRelation> list);
    
    /**
     * 批量删除教师关联记录（根据课程ID和教师ID列表）
     */
    int deleteTeacherRelationBatch(@Param("courseId") Long courseId, @Param("teacherIds") List<String> teacherIds);
    
    /**
     * 删除课程的所有教师关联
     */
    int deleteByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 批量更新教师负责人标记
     */
    int updateInchargeBatch(@Param("courseId") Long courseId, @Param("teacherIds") List<String> teacherIds, 
                           @Param("isIncharge") String isIncharge, @Param("updateBy") String updateBy, 
                           @Param("updateUser") String updateUser);
    
    /**
     * 根据课程ID查询教师关联记录
     * 
     * @param courseId 课程ID
     * @return 教师关联记录列表
     */
    List<AirpCourseTeacherRelation> selectTeacherRelationsByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 插入单个教师关联记录
     * 
     * @param relation 教师关联记录
     * @return 插入结果
     */
    int insertTeacherRelation(AirpCourseTeacherRelation relation);
}

