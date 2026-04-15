package com.airp.model.dto.request.message;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * MessageOperationRequest
 *
 * <p>用户消息操作请求 DTO。</p>
 */
@ApiModel("用户消息操作请求")
@Data
public class MessageOperationRequest {

    @ApiModelProperty(value = "操作类型：READ、DELETE", required = true)
    @NotNull(message = "操作类型不能为空")
    private OperationType action;

    @ApiModelProperty(value = "接收记录ID集合（为空时表示对当前用户全部消息执行操作）")
    private List<Long> receiveIds;

    /**
     * 操作类型枚举。
     */
    public enum OperationType {
        READ,
        UNREAD,
        DELETE
    }
}

