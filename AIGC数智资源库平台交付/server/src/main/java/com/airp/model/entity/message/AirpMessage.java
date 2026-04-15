package com.airp.model.entity.message;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * AirpMessage
 *
 * <p>系统消息实体，对应表 {@code airp_message}。</p>
 *
 * @author
 * @since 2025/11/10
 */
@Getter
@Setter
@TableName("airp_message")
public class AirpMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 消息ID */
    @TableId(type = IdType.AUTO)
    private Long messageId;

    /** 消息类型：upload/audit/system 等 */
    private String messageType;

    /** 消息标题 */
    private String messageTitle;

    /** 消息内容 */
    private String messageContent;

    /** 关联类型：resource、course、homework */
    private String relationType;

    /** 关联对象ID */
    private Long relationId;

    /** 发送者类型：SYSTEM、USER 等 */
    private String senderType;

    /** 发送者ID（系统发送可为 system 字符串） */
    private String senderId;

    /** 发送者名称 */
    private String senderName;

    /** 优先级：1-普通、2-重要、3-紧急 */
    private Integer priority;

    /** 过期时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    /** 状态：0-草稿、1-已发送、2-已撤回 */
    private String status;

    /** 删除标志：0-存在、2-删除 */
    private String delFlag;
}












































