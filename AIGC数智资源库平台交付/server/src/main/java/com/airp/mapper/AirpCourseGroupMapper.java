package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程分组Mapper接口
 * 
 * @author airp
 * @date 2025-11-15
 */
@Mapper
public interface AirpCourseGroupMapper extends BaseMapper<AirpCourseGroup> {
    
    /**
     * 查询所有分组（可按课程类型过滤）
     * 
     * @param courseType 课程类型（可选，不传则查询所有）
     * @return 分组集合
     */
    List<AirpCourseGroup> selectAllGroups(@Param("courseType") String courseType);
    
    /**
     * 统计指定分组下的课程数量
     * 
     * @param groupId 分组ID
     * @return 课程数量
     */
    int countCoursesByGroupId(@Param("groupId") Long groupId);
    
    /**
     * 根据分组ID列表批量查询分组
     * 
     * @param groupIds 分组ID列表
     * @return 分组列表
     */
    List<AirpCourseGroup> selectByIds(@Param("groupIds") List<Long> groupIds);
}



