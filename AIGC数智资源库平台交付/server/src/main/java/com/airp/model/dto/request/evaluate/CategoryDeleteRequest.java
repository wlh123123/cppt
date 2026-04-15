package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 分组批量删除请求
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("分组批量删除请求")
@Data
public class CategoryDeleteRequest {

    /**
     * 分组ID列表
     */
    @ApiModelProperty("分组ID列表")
    private List<Long> categoryIds;
}


















