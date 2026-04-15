package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseStudentGroupRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程学生分组关联Mapper接口
 * 
 * @author airp
 */
@Mapper
public interface AirpCourseStudentGroupRelationMapper {
    
    /**
     * 根据课程ID查询学生分组关联
     * 
     * @param courseId 课程ID
     * @param groupIds 分组ID数组（可选）
     * @return 关联列表
     */
    List<AirpCourseStudentGroupRelation> selectRelationsByCourseId(
            @Param("courseId") Long courseId,
            @Param("groupIds") Long[] groupIds);
    
    /**
     * 根据分组ID查询学生分组关联
     * 
     * @param groupId 分组ID
     * @return 关联列表
     */
    List<AirpCourseStudentGroupRelation> selectRelationsByGroupId(@Param("groupId") Long groupId);
    
    /**
     * 根据分组ID列表和学生ID批量查询关联关系
     * 
     * @param groupIds 分组ID列表
     * @param studentId 学生ID
     * @return 关联列表
     */
    List<AirpCourseStudentGroupRelation> selectRelationsByGroupIdsAndStudentId(
            @Param("groupIds") List<Long> groupIds,
            @Param("studentId") String studentId);
    
    /**
     * 根据学生ID查询分组关联
     * 
     * @param courseId 课程ID
     * @param studentId 学生ID
     * @return 关联信息
     */
    AirpCourseStudentGroupRelation selectRelationByStudentId(
            @Param("courseId") Long courseId,
            @Param("studentId") String studentId);
    
    /**
     * 检查学生分组关联是否已存在
     * 
     * @param courseId 课程ID
     * @param studentId 学生ID
     * @param groupId 分组ID
     * @return 如果存在返回关联信息，否则返回null
     */
    AirpCourseStudentGroupRelation selectRelationByStudentAndGroup(
            @Param("courseId") Long courseId,
            @Param("studentId") String studentId,
            @Param("groupId") Long groupId);
    
    /**
     * 新增分组关联
     * 
     * @param relation 关联信息
     * @return 结果
     */
    int insertRelation(AirpCourseStudentGroupRelation relation);
    
    /**
     * 批量新增分组关联
     * 
     * @param relations 关联信息列表
     * @return 结果
     */
    int insertRelations(List<AirpCourseStudentGroupRelation> relations);
    
    /**
     * 修改分组关联
     * 
     * @param relation 关联信息
     * @return 结果
     */
    int updateRelation(AirpCourseStudentGroupRelation relation);
    
    /**
     * 批量更新学生分组
     * 
     * @param courseId 课程ID
     * @param studentIds 学生ID数组
     * @param groupId 分组ID
     * @return 结果
     */
    int updateStudentsGroup(
            @Param("courseId") Long courseId,
            @Param("studentIds") String[] studentIds,
            @Param("groupId") Long groupId);
    
    /**
     * 删除分组关联（物理删除）
     * 
     * @param courseId 课程ID
     * @param studentIds 学生ID数组
     * @return 结果
     */
    int deleteRelationsByStudentIds(
            @Param("courseId") Long courseId,
            @Param("studentIds") String[] studentIds);
    
    /**
     * 根据分组ID删除关联（物理删除）
     * 
     * @param groupId 分组ID
     * @return 结果
     */
    int deleteRelationsByGroupId(@Param("groupId") Long groupId);
    
    /**
     * 根据课程ID和分组ID删除关联（物理删除）
     * 
     * @param courseId 课程ID
     * @param groupId 分组ID
     * @param studentIds 学生ID数组
     * @return 结果
     */
    int deleteRelationsByGroupAndStudents(
            @Param("courseId") Long courseId,
            @Param("groupId") Long groupId,
            @Param("studentIds") String[] studentIds);
    
    /**
     * 联合查询：按课程ID（可选分组）查询学生及分组明细行
     * 返回字段：student_id, student_name, username, dept_name, create_time, group_id, group_name
     */
    List<java.util.Map<String, Object>> selectStudentWithGroupRows(
            @Param("courseId") Long courseId,
            @Param("groupIds") Long[] groupIds);
    
    /**
     * 查询课程中未分组的学生（group_id为0或null）及其学生信息
     * 返回字段：student_id, student_name, username, dept_name, create_time
     */
    List<java.util.Map<String, Object>> selectUngroupedStudentsByCourseId(@Param("courseId") Long courseId);

}

