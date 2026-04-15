package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 课程概述请求DTO
 * 
 * @author airp
 */
@ApiModel("课程概述请求")
@Data
public class CourseSummaryRequest {
    
    /**
     * 课程ID
     */
    @ApiModelProperty("课程ID")
    @NotNull(message = "课程ID不能为空")
    private Long courseId;
    
    /**
     * 课程概述
     */
    @ApiModelProperty("课程概述")
    @NotBlank(message = "课程概述不能为空")
    @Size(min = 10, max = 1000, message = "课程概述长度在10到1000个字符之间")
    private String courseOverview;

    /**
     * 课程关键词（逗号分隔，可选）
     */
    @ApiModelProperty("课程关键词（逗号分隔，可选）")
    @Size(max = 200, message = "课程关键词长度不能超过200个字符")
    private String courseKeywords;
    
    /**
     * 授课目标
     */
    @ApiModelProperty("授课目标")
    @NotBlank(message = "授课目标不能为空")
    @Size(min = 10, max = 1000, message = "授课目标长度在10到1000个字符之间")
    private String teachingObjectives;
    
    /**
     * 预备知识
     */
    @ApiModelProperty("预备知识")
    @NotBlank(message = "预备知识不能为空")
    @Size(min = 5, max = 1000, message = "预备知识长度在5到1000个字符之间")
    private String prerequisiteKnowledge;
    
    /**
     * 参考资料
     */
    @ApiModelProperty("参考资料")
    @NotBlank(message = "参考资料不能为空")
    @Size(min = 10, max = 1000, message = "参考资料长度在10到1000个字符之间")
    private String references;
    
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    /**
     * 教学团队（可选，多人）
     */
    @ApiModelProperty("教学团队（可选，多人）")
    private List<TeacherDTO> teachers;

    /**
     * 教师DTO
     */
    @ApiModel("教师DTO")
    @Data
    public static class TeacherDTO {

        /**
         * 教师ID
         */
        @ApiModelProperty("教师ID")
        @Size(max = 100, message = "教师ID长度不能超过100个字符")
        private String teacherId;

        /**
         * 姓名
         */
        @ApiModelProperty("姓名")
        @Size(max = 100, message = "姓名长度不能超过100个字符")
        private String name;

        /**
         * 用户名
         */
        @ApiModelProperty("用户名")
        @Size(max = 100, message = "用户名长度不能超过100个字符")
        private String username;

        /**
         * 角色名称
         */
        @ApiModelProperty("角色名称")
        @Size(max = 100, message = "角色名称长度不能超过100个字符")
        private String roleName;

        /**
         * 部门名称
         */
        @ApiModelProperty("部门名称")
        @Size(max = 200, message = "部门名称长度不能超过200个字符")
        private String deptName;

        /**
         * 头像URL
         */
        @ApiModelProperty("头像URL")
        @Size(max = 500, message = "头像URL长度不能超过500个字符")
        private String headUrl;

        /**
         * 排序
         */
        @ApiModelProperty("排序")
        private Integer sortOrder;
    }
    
    public CourseSummaryRequest() {
    }
}