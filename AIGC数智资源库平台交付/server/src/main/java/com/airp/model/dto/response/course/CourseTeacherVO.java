package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程教师信息VO（关联查询结果）
 */
@ApiModel("课程教师信息VO")
@Data
public class CourseTeacherVO {

    /** 关联记录ID */
    @ApiModelProperty("关联记录ID")
    private Long id;

    /** 课程ID */
    @ApiModelProperty("课程ID")
    private Long courseId;

    /** 教师用户ID（与组织教师表 user_id 对应） */
    @ApiModelProperty("教师用户ID（与组织教师表 user_id 对应）")
    private String teacherId;

    /** 教师姓名 */
    @ApiModelProperty("教师姓名")
    private String teacherName;

    /** 用户名/工号 */
    @ApiModelProperty("用户名/工号")
    private String username;

    /** 手机号 */
    @ApiModelProperty("手机号")
    private String phone;

    /** 邮箱 */
    @ApiModelProperty("邮箱")
    private String email;

    /** 所属院系/部门名称 */
    @ApiModelProperty("所属院系/部门名称")
    private String deptName;

    /** 教职工号 */
    @ApiModelProperty("教职工号")
    private String facultyNo;

    /** 角色/职称名称 */
    @ApiModelProperty("角色/职称名称")
    private String roleName;

    /** 职务名称 */
    @ApiModelProperty("职务名称")
    private String postName;

    /** 头像URL */
    @ApiModelProperty("头像URL")
    private String headUrl;

    /** 是否负责人：0-否 1-是 */
    @ApiModelProperty("是否负责人：0-否 1-是")
    private String isIncharge;

    /** 个人简介 */
    @ApiModelProperty("个人简介")
    private String introduction;

    /** 职称列表（JSON数组） */
    @ApiModelProperty(value = "职称列表（JSON数组）")
    private List<String> titles;

    @com.fasterxml.jackson.annotation.JsonIgnore
    private String jobTitle;
}

