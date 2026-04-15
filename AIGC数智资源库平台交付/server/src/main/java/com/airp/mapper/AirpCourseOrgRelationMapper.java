package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseOrgRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AirpCourseOrgRelationMapper {

    int deleteByCourseId(@Param("courseId") Long courseId);

    int insertBatch(@Param("list") List<AirpCourseOrgRelation> list);

    List<String> selectDeptIdsByCourseId(@Param("courseId") Long courseId);

    List<Map<String, Object>> selectDeptIdAndNameByCourseId(@Param("courseId") Long courseId);

    /**
     * 根据课程ID列表批量查询部门ID（返回 Map，key 为 courseId，value 为 deptId 列表）
     * 
     * @param courseIds 课程ID列表
     * @return 课程ID和部门ID的映射关系列表（包含 courseId 和 deptId 字段）
     */
    List<Map<String, Object>> selectDeptIdsByCourseIds(@Param("courseIds") List<Long> courseIds);
}



