package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 题型数量统计请求
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("题型数量统计请求")
@Data
public class QuestionStatisticsRequest {

    /**
     * 分组ID列表
     */
    @ApiModelProperty("分组ID列表")
    private List<Long> categoryIds;
}


