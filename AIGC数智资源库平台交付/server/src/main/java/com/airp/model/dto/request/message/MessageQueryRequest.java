package com.airp.model.dto.request.message;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * MessageQueryRequest
 *
 * <p>用户消息查询请求 DTO。</p>
 */
@ApiModel("用户消息查询请求")
@Data
public class MessageQueryRequest {

    @ApiModelProperty("是否已读：0-未读，1-已读，不传则查询全部")
    private Integer isRead;

    @ApiModelProperty("页码（从1开始，默认1）")
    private Integer page = 1;

    @ApiModelProperty("每页大小（默认20，最大100）")
    private Integer pageSize = 20;
}

