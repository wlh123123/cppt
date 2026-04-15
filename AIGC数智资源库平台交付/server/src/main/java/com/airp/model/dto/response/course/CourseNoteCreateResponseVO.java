package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 课程笔记创建响应
 *
 * @author airp
 */
@ApiModel("课程笔记创建响应")
@Data
public class CourseNoteCreateResponseVO {

    @ApiModelProperty("笔记ID")
    private Long noteId;

    public CourseNoteCreateResponseVO() {
    }

    public CourseNoteCreateResponseVO(Long noteId) {
        this.noteId = noteId;
    }
}






















