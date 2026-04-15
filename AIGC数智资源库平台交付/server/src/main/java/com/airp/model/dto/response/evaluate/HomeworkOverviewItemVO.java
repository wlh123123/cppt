package com.airp.model.dto.response.evaluate;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 课程作业概览列表项VO
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/29
 */
@Data
@ApiModel("课程作业概览列表项")
public class HomeworkOverviewItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("作业ID")
    private Long homeworkId;

    @ApiModelProperty("作业标题")
    private String homeworkTitle;

    @ApiModelProperty("目录ID")
    private Long catalogId;

    @ApiModelProperty("目录路径")
    private String catalogPath;

    @ApiModelProperty("开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("批阅状态（0未批阅 1批阅中 2已批阅）")
    private Integer reviewStatus;

    @ApiModelProperty("批阅完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reviewTime;

    @ApiModelProperty("已提交人数")
    private Integer submittedCount;

    @ApiModelProperty("总人数")
    private Integer totalCount;

    @ApiModelProperty("最近提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastSubmitTime;
}


