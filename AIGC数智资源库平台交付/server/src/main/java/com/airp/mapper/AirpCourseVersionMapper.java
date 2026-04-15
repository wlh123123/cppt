package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程子版本Mapper接口
 *
 * @author airp
 * @since 2025-01-18
 */
@Mapper
public interface AirpCourseVersionMapper {

    /**
     * 插入课程版本记录
     *
     * @param version 课程版本实体
     * @return 插入结果
     */
    int insert(AirpCourseVersion version);

    /**
     * 根据版本ID查询
     *
     * @param versionId 版本ID
     * @return 课程版本实体
     */
    AirpCourseVersion selectByVersionId(Long versionId);

    /**
     * 根据原始课程ID和版本号查询
     *
     * @param originalCourseId 原始课程ID
     * @param versionCode 版本号
     * @return 课程版本实体
     */
    AirpCourseVersion selectByOriginalCourseIdAndVersionCode(@Param("originalCourseId") Long originalCourseId, @Param("versionCode") String versionCode);

    /**
     * 根据原始课程ID查询所有版本
     *
     * @param originalCourseId 原始课程ID
     * @return 版本列表
     */
    List<AirpCourseVersion> selectByOriginalCourseId(@Param("originalCourseId") Long originalCourseId);

    /**
     * 更新课程版本
     *
     * @param version 课程版本实体
     * @return 更新结果
     */
    int update(AirpCourseVersion version);
}
































































