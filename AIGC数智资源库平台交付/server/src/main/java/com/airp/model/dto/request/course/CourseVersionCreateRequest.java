package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 创建课程子版本请求DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("创建课程子版本请求")
@Data
public class CourseVersionCreateRequest {
    
    /**
     * 版本号
     */
    @ApiModelProperty("版本号")
    @NotBlank(message = "版本号不能为空")
    @Pattern(regexp = "^\\d+(\\.\\d+)*$", message = "版本号格式不正确，应为数字格式，如：1.0, 1.1, 2.0.1")
    @Size(max = 20, message = "版本号长度不能超过20个字符")
    private String versionCode;
    
    /**
     * 版本名称
     */
    @ApiModelProperty("版本名称")
    @Size(max = 100, message = "版本名称长度不能超过100个字符")
    private String versionName;
    
    /**
     * 版本描述
     */
    @ApiModelProperty("版本描述")
    @Size(max = 500, message = "版本描述长度不能超过500个字符")
    private String versionDescription;
    
    /**
     * 父版本ID
     */
    @ApiModelProperty("父版本ID")
    private Long parentVersionId;
    
    public CourseVersionCreateRequest() {
    }
}













