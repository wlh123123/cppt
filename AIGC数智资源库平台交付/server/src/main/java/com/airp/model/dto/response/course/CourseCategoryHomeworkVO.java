package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 课程目录作业视图对象
 */
@ApiModel("课程目录作业视图对象")
@Data
public class CourseCategoryHomeworkVO {

    /** 关联关系ID */
    @ApiModelProperty("关联关系ID")
    private Long relationId;

    /** 目录ID */
    @ApiModelProperty("目录ID")
    private Long catalogId;

    /** 作业ID */
    @ApiModelProperty("作业ID")
    private Long homeworkId;

    /** 作业标题 */
    @ApiModelProperty("作业标题")
    private String homeworkTitle;

    /** 题目总数 */
    @ApiModelProperty("题目总数")
    private Integer questionCount;

    /** 总分 */
    @ApiModelProperty("总分")
    private BigDecimal totalScore;

    /** 是否必学（0否 1是） */
    @ApiModelProperty("是否必学（0否 1是）")
    private Integer isRequired;

    /** 关联知识点（字符串数组） */
    @ApiModelProperty("关联知识点（字符串数组）")
    private List<String> knowledgePoint;

    /** 学生分组列表（JSON数组对象，包含id、name） */
    @ApiModelProperty("学生分组列表（JSON数组对象，包含id、name）")
    private List<Map<String, Object>> groups;

    /** 排序值 */
    @ApiModelProperty("排序值")
    private Integer sortOrder;
}


























