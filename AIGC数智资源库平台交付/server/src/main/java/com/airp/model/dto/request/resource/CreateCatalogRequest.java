package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.Valid;
import java.util.List;

/**
 * 创建编目请求
 * 
 * @author airp
 */
@ApiModel("创建编目请求")
@Data
public class CreateCatalogRequest {

    /**
     * 编目名称
     */
    @ApiModelProperty("编目名称")
    @NotBlank(message = "编目名称不能为空")
    @Size(max = 100, message = "编目名称长度不能超过100个字符")
    private String catalogName;

    /**
     * 编目描述
     */
    @ApiModelProperty("编目描述")
    @Size(max = 500, message = "编目描述长度不能超过500个字符")
    private String catalogDescription;

    /**
     * 排序字段
     */
    @ApiModelProperty("排序字段")
    private Integer sortOrder;

    /**
     * 属性列表
     */
    @ApiModelProperty("属性列表")
    @Valid
    private List<AttributeData> attributes;

    public CreateCatalogRequest() {
        this.sortOrder = 0; // 默认排序
    }

    /**
     * 属性数据内部类
     */
    @ApiModel("属性数据")
    @Data
    public static class AttributeData {

        /**
         * 属性名称
         */
        @ApiModelProperty("属性名称")
        @Size(max = 50, message = "属性名称长度不能超过50个字符")
        private String attributeName;

        /**
         * 属性类型
         */
        @ApiModelProperty("属性类型")
        @Size(max = 20, message = "属性类型长度不能超过20个字符")
        private String attributeType;

        /**
         * 默认值
         */
        @ApiModelProperty("默认值")
        @Size(max = 5000, message = "默认值长度不能超过5000个字符")
        private String defaultValue;

        /**
         * 选项列表
         */
        @ApiModelProperty("选项列表")
        private List<OptionData> options;
    }

    /**
     * 选项数据内部类
     */
    @ApiModel("选项数据")
    @Data
    public static class OptionData {

        /**
         * 选项值
         */
        @ApiModelProperty("选项值")
        @Size(max = 500, message = "选项值长度不能超过500个字符")
        private String value;
    }
}