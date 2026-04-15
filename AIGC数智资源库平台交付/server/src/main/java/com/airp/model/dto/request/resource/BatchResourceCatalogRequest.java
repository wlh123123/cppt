package com.airp.model.dto.request.resource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 批量资源关联编目请求DTO
 * 支持多个资源批量关联编目
 * 
 * @author airp
 * @since 2025/10/19
 */
@ApiModel("批量资源关联编目请求")
@Data
public class BatchResourceCatalogRequest {

    /**
     * 资源ID列表（支持批量）
     */
    @ApiModelProperty("资源ID列表（支持批量）")
    @NotEmpty(message = "资源ID列表不能为空")
    private List<Long> resourceIds;

    /**
     * 编目信息列表
     */
    @ApiModelProperty("编目信息列表")
    private List<CatalogInfo> catalogs;

    /**
     * 操作类型：append-追加, overwrite-覆盖
     */
    @ApiModelProperty("操作类型：append-追加, overwrite-覆盖")
    @NotNull(message = "操作类型不能为空")
    @Pattern(regexp = "append|overwrite", message = "操作类型只能是append或overwrite")
    @Size(max = 20, message = "操作类型长度不能超过20个字符")
    private String action;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    /**
     * 编目信息内部类
     */
    @ApiModel("编目信息")
    @Data
    public static class CatalogInfo {

        /**
         * 编目ID
         */
        @ApiModelProperty("编目ID")
        @NotNull(message = "编目ID不能为空")
        private Long catalogId;

        /**
         * 编目属性值列表
         */
        @ApiModelProperty("编目属性值列表")
        private List<CatalogAttributeValue> attributeValues;

        /**
         * 备注
         */
        @ApiModelProperty("备注")
        @Size(max = 500, message = "备注长度不能超过500个字符")
        private String remark;
    }

    /**
     * 编目属性值内部类
     */
    @ApiModel("编目属性值")
    @Data
    public static class CatalogAttributeValue {

        /**
         * 属性ID
         */
        @ApiModelProperty("属性ID")
        @NotNull(message = "属性ID不能为空")
        private Long attributeId;

        /**
         * 属性值（数组形式）
         */
        @ApiModelProperty("属性值（数组形式）")
        private List<String> attributeValue;

        /**
         * 将属性值数组转换为JSON数组字符串（用于数据库存储）
         * 支持包含逗号等特殊字符的值
         * 
         * @return JSON数组字符串，如 ["河南,", "广东"]
         */
        public String getAttributeValueAsString() {
            if (attributeValue == null || attributeValue.isEmpty()) {
                return null;
            }
            
            try {
                // 使用Jackson将List转换为JSON数组字符串
                ObjectMapper mapper = new ObjectMapper();
                return mapper.writeValueAsString(attributeValue);
            } catch (JsonProcessingException e) {
                // 如果JSON转换失败，降级为逗号分隔（兼容旧逻辑）
                return String.join(",", attributeValue);
            }
        }
    }
}



