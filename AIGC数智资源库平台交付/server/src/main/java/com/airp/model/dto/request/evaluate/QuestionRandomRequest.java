package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 随机抽题请求
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("随机抽题请求")
@Data
public class QuestionRandomRequest {

    /**
     * 分组ID列表
     */
    @ApiModelProperty("分组ID列表")
    private List<Long> categoryIds;

    /**
     * 题型数量映射（题型 -> 数量）
     */
    @ApiModelProperty("题型数量映射（题型 -> 数量）")
    private Map<String, Integer> questionCounts;
}


