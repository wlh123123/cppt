package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseComment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AirpCourseCommentMapper extends BaseMapper<AirpCourseComment> {
    
    /**
     * 根据条件查询评论列表
     */
    List<AirpCourseComment> selectCommentList(
            @Param("courseId") Long courseId,
            @Param("catalogId") Long catalogId,
            @Param("resourceId") Long resourceId,
            @Param("openFlag") String openFlag,
            @Param("status") String status,
            @Param("delFlag") String delFlag);
}





