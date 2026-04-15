package com.airp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.course.AirpCourseCatalog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AirpCourseCatalogMapper extends BaseMapper<AirpCourseCatalog> {
    List<AirpCourseCatalog> selectByCourseId(@Param("courseId") Long courseId);
    List<AirpCourseCatalog> selectByCourseIdAndParentId(@Param("courseId") Long courseId, @Param("parentId") Long parentId);
        int deleteByIds(@Param("ids") java.util.List<Long> ids);
}

