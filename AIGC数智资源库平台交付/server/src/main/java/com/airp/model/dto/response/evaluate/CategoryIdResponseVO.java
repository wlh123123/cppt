package com.airp.model.dto.response.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 分组ID响应DTO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("分组ID响应DTO")
@Data
public class CategoryIdResponseVO {

    /** 分组ID */
    @ApiModelProperty("分组ID")
    private Long categoryId;

    public CategoryIdResponseVO(Long categoryId) {
        this.categoryId = categoryId;
    }
}


















