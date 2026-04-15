package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseNote;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AirpCourseNoteMapper extends BaseMapper<AirpCourseNote> {
    
    /**
     * 根据条件查询笔记列表
     */
    List<AirpCourseNote> selectNoteList(
            @Param("keyword") String keyword,
            @Param("courseId") Long courseId,
            @Param("catalogId") Long catalogId,
            @Param("resourceId") Long resourceId,
            @Param("noteType") String noteType,
            @Param("openFlag") String openFlag,
            @Param("status") String status,
            @Param("delFlag") String delFlag,
            @Param("studentId") String studentId,
            @Param("sortField") String sortField,
            @Param("sortOrder") String sortOrder);
}





