package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 目录作业基础设置更新请求
 */
@ApiModel("目录作业基础设置更新请求")
@Data
public class CourseCategoryHomeworkSettingUpdateRequest {

    /**
     * 截止时间
     */
    @ApiModelProperty("截止时间")
    @Size(max = 20, message = "截止时间长度不能超过20个字符")
    private String homeworkDeadline;

    /**
     * 任务单位
     */
    @ApiModelProperty("任务单位")
    @Size(max = 32, message = "任务单位长度不能超过32个字符")
    private String homeworkTaskUnit;

    /**
     * 允许重交(0/1)
     */
    @ApiModelProperty("允许重交(0/1)")
    private Integer homeworkAllowResubmission;

    /**
     * 截止前提醒启用(0/1)
     */
    @ApiModelProperty("截止前提醒启用(0/1)")
    private Integer homeworkRemindBeforeEndEnabled;

    /**
     * 截止前提醒小时数
     */
    @ApiModelProperty("截止前提醒小时数")
    private Integer homeworkRemindBeforeEndHours;

    /**
     * 间隔提醒启用(0/1)
     */
    @ApiModelProperty("间隔提醒启用(0/1)")
    private Integer homeworkRemindIntervalEnabled;

    /**
     * 间隔提醒小时数
     */
    @ApiModelProperty("间隔提醒小时数")
    private Integer homeworkRemindIntervalHours;

    /**
     * 及格分
     */
    @ApiModelProperty("及格分")
    private Integer homeworkPassingScore;

    /**
     * 截止前允许重新作答(0/1)
     */
    @ApiModelProperty("截止前允许重新作答(0/1)")
    private Integer homeworkAllowRedoBeforeDeadline;

    /**
     * 重做次数
     */
    @ApiModelProperty("重做次数")
    private Integer homeworkRedoTimes;

    /**
     * 取最高分(0/1)
     */
    @ApiModelProperty("取最高分(0/1)")
    private Integer homeworkBestScoreHighest;

    /**
     * 批改前允许看答案(0/1)
     */
    @ApiModelProperty("批改前允许看答案(0/1)")
    private Integer homeworkAllowViewAnswersBeforeGrade;

    /**
     * 允许查看成绩(0/1)
     */
    @ApiModelProperty("允许查看成绩(0/1)")
    private Integer homeworkAllowViewScore;

    /**
     * 重做显示对错(0/1)
     */
    @ApiModelProperty("重做显示对错(0/1)")
    private Integer homeworkShowCorrectnessOnRedo;

    /**
     * 乱序(0/1)
     */
    @ApiModelProperty("乱序(0/1)")
    private Integer homeworkShuffleQuestions;
}


























