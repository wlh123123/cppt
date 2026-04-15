package com.airp.model.dto.response.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 题目统计VO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("题目统计VO")
@Data
public class QuestionStatisticsVO {

    /** 统计列表 */
    @ApiModelProperty("统计列表")
    private List<StatisticsItem> statistics;

    /**
     * 统计项
     */
    @ApiModel("统计项")
    @Data
    public static class StatisticsItem {

        /** 题目类型 */
        @ApiModelProperty("题目类型")
        private String questionType;

        /** 数量 */
        @ApiModelProperty("数量")
        private Integer count;
    }
}






















