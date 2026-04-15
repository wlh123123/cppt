package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseCatalogHomeworkSetting;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface AirpCourseCatalogHomeworkSettingMapper extends BaseMapper<AirpCourseCatalogHomeworkSetting> {
    AirpCourseCatalogHomeworkSetting selectByCatalogId(@Param("catalogId") Long catalogId);
    int upsert(AirpCourseCatalogHomeworkSetting setting);

    /**
     * 根据目录ID批量删除作业基础设置
     *
     * @param catalogIds 目录ID列表
     * @return 删除记录数
     */
    int deleteByCatalogIds(@Param("catalogIds") java.util.List<Long> catalogIds);
}

