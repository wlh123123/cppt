package com.airp.model.entity.message;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * AirpMessageReceive
 *
 * <p>消息接收记录实体，对应表 {@code airp_message_receive}。</p>
 *
 * @author
 * @since 2025/11/10
 */
@Getter
@Setter
@TableName("airp_message_receive")
public class AirpMessageReceive implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 接收记录ID */
    @TableId(type = IdType.AUTO)
    private Long receiveId;

    /** 消息ID */
    private Long messageId;

    /** 接收者用户ID */
    private String receiverId;

    /** 是否已读：0-未读、1-已读 */
    private Integer isRead;

    /** 阅读时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

    /** 删除标志：0-存在、2-删除 */
    private String delFlag;

    /** 删除时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deleteTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 关联的消息实体（非数据库字段） */
    @TableField(exist = false)
    private AirpMessage message;
}












































