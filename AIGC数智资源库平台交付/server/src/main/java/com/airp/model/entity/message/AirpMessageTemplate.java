package com.airp.model.entity.message;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpMessageTemplate
 *
 * <p>消息模板实体，对应表 {@code airp_message_template}。</p>
 */
@Getter
@Setter
@TableName("airp_message_template")
public class AirpMessageTemplate extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 模板ID */
    @TableId(type = IdType.AUTO)
    private Long templateId;

    /** 消息类型 */
    private String messageType;

    /** 模板名称 */
    private String templateName;

    /** 模板内容 */
    private String templateContent;

    /** 删除标志：0-存在、2-删除 */
    private String delFlag;
}











































