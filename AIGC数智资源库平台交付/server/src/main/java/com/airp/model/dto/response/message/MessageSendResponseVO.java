package com.airp.model.dto.response.message;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * MessageSendResponse
 *
 * <p>发送消息响应。</p>
 */
@ApiModel("发送消息响应")
@Data
@AllArgsConstructor
public class MessageSendResponseVO {

    @ApiModelProperty("消息ID")
    private Long messageId;

    @ApiModelProperty("成功发送的接收者数量")
    private Integer receiverCount;
}












































