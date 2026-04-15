package com.airp.model.dto.response.course;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 课程笔记响应VO
 */
@ApiModel("课程笔记响应VO")
@Data
public class CourseNoteResponseVO extends BaseResponseVO {

    @ApiModelProperty("笔记ID")
    private Long noteId;

    @ApiModelProperty("学生ID")
    private String studentId;

    @ApiModelProperty("课程信息")
    private CourseInfo course;

    @ApiModelProperty("课程目录信息")
    private CatalogInfo catalog;

    @ApiModelProperty("资源信息")
    private ResourceInfo resource;

    @ApiModelProperty("作业信息")
    private HomeworkInfo homework;

    @ApiModelProperty("笔记标题")
    private String noteTitle;

    @ApiModelProperty("笔记内容")
    private String content;

    @ApiModelProperty("笔记类型")
    private Integer noteType;

    @ApiModelProperty("是否公开")
    private Integer openFlag;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("删除标志")
    private String delFlag;

    /**
     * 课程信息
     */
    @ApiModel("课程信息")
    @Data
    public static class CourseInfo {
        @ApiModelProperty("课程ID")
        private Long courseId;

        @ApiModelProperty("课程名称")
        private String courseName;
    }

    /**
     * 课程目录信息
     */
    @ApiModel("课程目录信息")
    @Data
    public static class CatalogInfo {
        @ApiModelProperty("课程目录ID")
        private Long catalogId;

        @ApiModelProperty("课程目录名称")
        private String catalogName;
    }

    /**
     * 资源信息
     */
    @ApiModel("资源信息")
    @Data
    public static class ResourceInfo {
        @ApiModelProperty("资源ID")
        private Long resourceId;

        @ApiModelProperty("资源名称")
        private String resourceName;
    }

    /**
     * 作业信息
     */
    @ApiModel("作业信息")
    @Data
    public static class HomeworkInfo {
        @ApiModelProperty("作业ID")
        private Long homeworkId;

        @ApiModelProperty("作业标题")
        private String homeworkTitle;
    }
}

