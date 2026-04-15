package com.airp.model.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ID响应DTO
 *
 * @author airp
 * @date 2025-10-26
 */
@Data
@ApiModel("IdResponse")
public class IdResponse {

    @ApiModelProperty("ID")
    private Long id;

    public IdResponse() {}

    public IdResponse(Long id) {
        this.id = id;
    }
}
