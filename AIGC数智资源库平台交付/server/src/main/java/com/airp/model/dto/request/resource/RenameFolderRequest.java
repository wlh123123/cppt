package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 重命名文件夹请求DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("重命名文件夹请求")
@Data
public class RenameFolderRequest {
    
    /**
     * 新名称
     */
    @ApiModelProperty("新名称")
    @NotBlank(message = "新名称不能为空")
    @Size(min = 1, max = 255, message = "名称长度必须在1-255个字符之间")
    @Pattern(regexp = "^[^<>:\"/\\\\|?*]+$", message = "名称不能包含特殊字符: < > : \" / \\ | ? *")
    private String name;
    
    public RenameFolderRequest() {
    }
    
    public RenameFolderRequest(String name) {
        this.name = name;
    }
}






