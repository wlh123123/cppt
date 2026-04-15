package com.airp.model.dto.response.course;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("课程评论响应VO")
@Data
public class CourseCommentResponseVO extends BaseResponseVO {

    @ApiModelProperty("评论ID")
    private Long commentId;

    @ApiModelProperty("根评论ID")
    private Long rootId;

    @ApiModelProperty("父评论ID")
    private Long parentId;

    @ApiModelProperty("被回复评论ID")
    private Long replyToId;

    @ApiModelProperty("学生ID")
    private String studentId;

    @ApiModelProperty("课程信息")
    private CourseInfo course;

    @ApiModelProperty("目录信息")
    private CatalogInfo catalog;

    @ApiModelProperty("资源信息")
    private ResourceInfo resource;

    @ApiModelProperty("作业信息")
    private HomeworkInfo homework;

    @ApiModelProperty("评论内容")
    private String content;

    @ApiModelProperty("是否公开：0否 1是")
    private Integer openFlag;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("删除标志")
    private String delFlag;

    @ApiModelProperty("点赞数")
    private Long likeCount;

    @ApiModelProperty("回复数")
    private Long replyCount;

    @ApiModel("评论课程信息")
    @Data
    public static class CourseInfo {
        @ApiModelProperty("课程ID")
        private Long courseId;

        @ApiModelProperty("课程名称")
        private String courseName;
    }

    @ApiModel("评论目录信息")
    @Data
    public static class CatalogInfo {
        @ApiModelProperty("目录ID")
        private Long catalogId;

        @ApiModelProperty("目录名称")
        private String catalogName;
    }

    @ApiModel("评论资源信息")
    @Data
    public static class ResourceInfo {
        @ApiModelProperty("资源ID")
        private Long resourceId;

        @ApiModelProperty("资源名称")
        private String resourceName;
    }

    @ApiModel("评论作业信息")
    @Data
    public static class HomeworkInfo {
        @ApiModelProperty("作业ID")
        private Long homeworkId;

        @ApiModelProperty("作业标题")
        private String homeworkTitle;
    }
}


