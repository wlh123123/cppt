package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@ApiModel("更新课程笔记请求")
@Data
public class CourseNoteUpdateRequest {

    @ApiModelProperty(value = "笔记内容（富文本）", required = true)
    @NotBlank(message = "content不能为空")
    @Size(max = 10000, message = "笔记内容长度不能超过10000个字符")
    private String content;

    @ApiModelProperty(value = "笔记标题，可为空表示清空")
    @Size(max = 500, message = "笔记标题长度不能超过500字符")
    private String noteTitle;

    @ApiModelProperty(value = "是否公开：0/1，可不传表示不更新")
    @Size(max = 1, message = "是否公开长度不能超过1个字符")
    private String openFlag;
}

