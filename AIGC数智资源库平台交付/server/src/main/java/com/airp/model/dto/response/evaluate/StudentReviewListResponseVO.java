package com.airp.model.dto.response.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 按人批阅列表响应VO
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/29
 */
@Data
@ApiModel("按人批阅列表响应")
public class StudentReviewListResponseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("统计摘要")
    private SummaryVO summary;

    @ApiModelProperty("学生列表")
    private List<StudentReviewListItemVO> items;

    @ApiModelProperty("当前页码")
    private Integer page;

    @ApiModelProperty("每页大小")
    private Integer size;

    @ApiModelProperty("总记录数")
    private Long total;

    @Data
    @ApiModel("统计摘要")
    public static class SummaryVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("学生总人数")
        private Integer totalStudents;

        @ApiModelProperty("已提交人数")
        private Integer submittedCount;

        @ApiModelProperty("未提交人数")
        private Integer unsubmittedCount;
    }
}











