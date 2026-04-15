package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程目录资源返回对象
 */
@ApiModel("课程目录资源返回对象")
@Data
public class CourseCategoryResourceVO {

    /** 关联关系ID */
    @ApiModelProperty("关联关系ID")
    private Long relationId;

    /** 资源ID */
    @ApiModelProperty("资源ID")
    private Long resourceId;

    /** 资源名称（文件名） */
    @ApiModelProperty("资源名称（文件名）")
    private String resourceName;

    /** 文件类型 */
    @ApiModelProperty("文件类型")
    private String fileType;

    /** 文件大小（字节） */
    @ApiModelProperty("文件大小（字节）")
    private Long fileSize;

    /** 文件路径 */
    @ApiModelProperty("文件路径")
    private String filePath;

    /** 是否必学（0否 1是） */
    @ApiModelProperty("是否必学（0否 1是）")
    private Integer isRequired;

    /** 关联知识点（字符串数组） */
    @ApiModelProperty("关联知识点（字符串数组）")
    private List<String> knowledgePoint;

    /** 排序值 */
    @ApiModelProperty("排序值")
    private Integer sortOrder;
}



























