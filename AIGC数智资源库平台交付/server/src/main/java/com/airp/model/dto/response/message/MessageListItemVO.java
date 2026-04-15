package com.airp.model.dto.response.message;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * MessageListItemVO
 *
 * <p>用户消息列表项 VO。</p>
 */
@ApiModel("用户消息列表项")
@Data
public class MessageListItemVO extends BaseResponseVO {

    @ApiModelProperty("接收记录ID")
    private Long receiveId;

    @ApiModelProperty("消息ID")
    private Long messageId;

    @ApiModelProperty("消息类型")
    private String messageType;

    @ApiModelProperty("消息标题")
    private String messageTitle;

    @ApiModelProperty("消息内容")
    private String messageContent;

    @ApiModelProperty("关联类型")
    private String relationType;

    @ApiModelProperty("关联对象ID")
    private Long relationId;

    @ApiModelProperty("发送者类型")
    private String senderType;

    @ApiModelProperty("发送者ID")
    private String senderId;

    @ApiModelProperty("发送者名称")
    private String senderName;

    @ApiModelProperty("优先级")
    private Integer priority;

    @ApiModelProperty("过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    @ApiModelProperty("消息状态：0-草稿、1-已发送、2-已撤回")
    private String status;

    @ApiModelProperty("是否已读：0-未读、1-已读")
    private Integer isRead;

    @ApiModelProperty("读取时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

    @ApiModelProperty("删除标志：0-存在、2-删除")
    private String delFlag;
}












































