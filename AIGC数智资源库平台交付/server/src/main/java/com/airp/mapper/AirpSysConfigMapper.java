package com.airp.mapper;

import com.airp.model.entity.config.AirpSysConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AirpSysConfigMapper
 *
 * <p>配置中心 Mapper：提供配置项查询与更新能力。</p>
 */
public interface AirpSysConfigMapper {

    /**
     * 查询配置列表，可根据 configKey 过滤。
     *
     * @param configKey 配置项标识
     * @return 配置列表
     */
    List<AirpSysConfig> selectConfigs(@Param("configKey") String configKey);

    /**
     * 根据配置项更新内容。
     *
     * @param config 配置实体
     * @return 影响行数
     */
    int updateConfig(AirpSysConfig config);
}







































