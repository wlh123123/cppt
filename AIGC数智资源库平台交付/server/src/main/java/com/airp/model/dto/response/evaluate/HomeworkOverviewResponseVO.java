package com.airp.model.dto.response.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 课程作业概览响应VO
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/29
 */
@Data
@ApiModel("课程作业概览响应")
public class HomeworkOverviewResponseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("统计摘要")
    private SummaryVO summary;

    @ApiModelProperty("作业列表")
    private List<HomeworkOverviewItemVO> items;

    @Data
    @ApiModel("统计摘要")
    public static class SummaryVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("未开始数量")
        private Integer notStarted;

        @ApiModelProperty("进行中数量")
        private Integer inProgress;

        @ApiModelProperty("已结束数量")
        private Integer ended;
    }
}











