package com.airp.model.entity.config;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpSysConfig
 *
 * <p>系统配置实体，存储配置项键值及审计信息。</p>
 */
@Getter
@Setter
@TableName("airp_sys_config")
public class AirpSysConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 配置项标识
     */
    private String configKey;

    /**
     * 配置内容（JSON 字符串）
     */
    private String configContent;

    /**
     * 删除标记
     */
    private String delFlag;
}







































