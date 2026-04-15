package com.airp.mapper.direct;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

@Mapper
public interface DirectCourseUploadMapper {

    int updateCourseCover(@Param("courseId") Long courseId,
                          @Param("courseCover") String courseCover,
                          @Param("updateBy") String updateBy,
                          @Param("updateUser") String updateUser,
                          @Param("updateTime") Date updateTime);

    int updatePromoVideo(@Param("courseId") Long courseId,
                         @Param("promoVideo") String promoVideo,
                         @Param("updateBy") String updateBy,
                         @Param("updateUser") String updateUser,
                         @Param("updateTime") Date updateTime);
}



