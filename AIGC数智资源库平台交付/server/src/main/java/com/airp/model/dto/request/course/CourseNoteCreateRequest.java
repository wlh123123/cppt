package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@ApiModel("创建课程笔记请求")
@Data
public class CourseNoteCreateRequest {

    @ApiModelProperty(value = "笔记内容（富文本）", required = true)
    @NotBlank(message = "content不能为空")
    @Size(max = 10000, message = "笔记内容长度不能超过10000个字符")
    private String content;

    @ApiModelProperty(value = "课程ID，0表示个人笔记", example = "0")
    private Long courseId;

    @ApiModelProperty(value = "课程目录ID，0表示不关联", example = "0")
    private Long catalogId;

    @ApiModelProperty(value = "资源ID，0表示不关联", example = "0")
    private Long resourceId;

    @ApiModelProperty(value = "作业ID，0表示不关联", example = "0")
    private Long homeworkId;

    @ApiModelProperty(value = "笔记标题，可为空")
    @Size(max = 500, message = "笔记标题长度不能超过500字符")
    private String noteTitle;

    @ApiModelProperty(value = "笔记类型：1个人笔记 / 2课程笔记，默认1", example = "1")
    @Size(max = 1, message = "笔记类型长度不能超过1个字符")
    private String noteType;

    @ApiModelProperty(value = "是否公开：0否 / 1是，默认0", example = "0")
    @Size(max = 1, message = "是否公开长度不能超过1个字符")
    private String openFlag;
}

