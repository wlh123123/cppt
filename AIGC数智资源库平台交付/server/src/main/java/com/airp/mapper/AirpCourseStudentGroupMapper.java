package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseStudentGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程学生分组Mapper接口
 * 
 * @author airp
 */
@Mapper
public interface AirpCourseStudentGroupMapper {
    
    /**
     * 根据课程ID查询分组列表
     * 
     * @param courseId 课程ID
     * @return 分组列表
     */
    List<AirpCourseStudentGroup> selectGroupsByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 根据ID查询分组
     * 
     * @param id 分组ID
     * @return 分组信息
     */
    AirpCourseStudentGroup selectGroupById(@Param("id") Long id);
    
    /**
     * 新增分组
     * 
     * @param group 分组信息
     * @return 结果
     */
    int insertGroup(AirpCourseStudentGroup group);
    
    /**
     * 修改分组
     * 
     * @param group 分组信息
     * @return 结果
     */
    int updateGroup(AirpCourseStudentGroup group);
    
    /**
     * 删除分组（逻辑删除）
     * 
     * @param ids 分组ID数组
     * @return 结果
     */
    int deleteGroupsByIds(@Param("ids") Long[] ids);
    
    /**
     * 根据课程ID删除所有分组（逻辑删除）
     * 
     * @param courseId 课程ID
     * @return 结果
     */
    int deleteGroupsByCourseId(@Param("courseId") Long courseId);
    
}
















