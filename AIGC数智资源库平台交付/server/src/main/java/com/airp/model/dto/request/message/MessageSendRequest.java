package com.airp.model.dto.request.message;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MessageSendRequest
 *
 * <p>发送消息请求 DTO。</p>
 */
@ApiModel("发送消息请求")
@Data
public class MessageSendRequest {

    @ApiModelProperty(value = "消息类型：upload/audit/system 等", required = true)
    private String messageType;

    @ApiModelProperty(value = "消息标题", required = false)
    private String messageTitle;

    @ApiModelProperty(value = "消息内容", required = false)
    private String messageContent;

    @ApiModelProperty("模板参数数组，顺序对应模板占位符 {0}、{1} 等")
    private List<String> messageArgs;

    @ApiModelProperty("关联类型：resource、course、homework")
    private String relationType;

    @ApiModelProperty("关联对象ID")
    private Long relationId;

    @ApiModelProperty(value = "发送者类型：SYSTEM、USER 等", required = true)
    private String senderType;

    @ApiModelProperty(value = "发送者ID（系统发送可为 system 字符串）", required = true)
    private String senderId;

    @ApiModelProperty(value = "发送者名称", required = true)
    private String senderName;

    @ApiModelProperty("优先级：1-普通、2-重要、3-紧急")
    private Integer priority = 1;

    @ApiModelProperty("过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    @ApiModelProperty(value = "接收者ID列表", required = true)
    private List<String> receiverIds;

    @ApiModelProperty("备注")
    private String remark;
}



