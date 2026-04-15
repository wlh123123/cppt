package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseFoot;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AirpCourseFootMapper extends BaseMapper<AirpCourseFoot> {

    /**
     * 根据唯一约束查询足迹记录
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @param catalogId 目录ID
     * @param resourceId 资源ID
     * @param homeworkId 作业ID
     * @return 足迹记录，未找到返回null
     */
    AirpCourseFoot selectByUniqueKeys(@Param("studentId") String studentId,
                                      @Param("courseId") Long courseId,
                                      @Param("catalogId") Long catalogId,
                                      @Param("resourceId") Long resourceId,
                                      @Param("homeworkId") Long homeworkId);

    /**
     * 仅更新时间（以及操作者）字段
     *
     * @param footId 足迹ID
     * @param updateBy 更新者ID
     * @param updateUser 更新者用户名
     * @return 影响行数
     */
    int touch(@Param("footId") Long footId,
              @Param("updateBy") String updateBy,
              @Param("updateUser") String updateUser);

    /**
     * 统计课程被访问的学生数量（去重）
     *
     * @param courseIds 课程ID集合
     * @return courseId -> visitCount 列表
     */
    List<Map<String, Object>> countDistinctStudentsByCourseIds(@Param("courseIds") List<Long> courseIds);

    /**
     * 统计指定课程的访问学生数量（去重）
     *
     * @param courseId 课程ID
     * @return 去重后的学生数量
     */
    int countDistinctStudentsByCourseId(@Param("courseId") Long courseId);
}























