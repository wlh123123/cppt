package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.util.List;
import java.util.Map;

/**
 * 资源编目操作请求DTO
 * 支持动态编目属性值的添加、编辑和删除
 * 
 * @author airp
 */
@ApiModel("资源编目操作请求")
@Data
public class ResourceCatalogRequest {

    /**
     * 资源ID
     */
    @ApiModelProperty("资源ID")
    private Long resourceId;

    /**
     * 编目ID列表
     */
    @ApiModelProperty("编目ID列表")
    private List<Long> catalogIds;

    /**
     * 操作类型：add-添加, remove-移除, update-更新
     */
    @ApiModelProperty("操作类型：add-添加, remove-移除, update-更新")
    @Size(max = 20, message = "操作类型长度不能超过20个字符")
    private String operation;

    /**
     * 关联ID（编辑时使用）
     */
    @ApiModelProperty("关联ID（编辑时使用）")
    private Long relationId;

    /**
     * 编目ID（单个操作时使用）
     */
    @ApiModelProperty("编目ID（单个操作时使用）")
    private Long catalogId;

    /**
     * 编目属性值映射 Map<attributeId, attributeValue>
     */
    @ApiModelProperty("编目属性值映射 Map<attributeId, attributeValue>")
    private Map<Long, String> attributeValues;

    /**
     * 批量编目属性值 List<{catalogId, attributeId, attributeValue}>
     */
    @ApiModelProperty("批量编目属性值 List<{catalogId, attributeId, attributeValue}>")
    private List<CatalogAttributeValueRequest> catalogAttributeValues;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    public ResourceCatalogRequest() {
    }

    public ResourceCatalogRequest(Long resourceId, Long catalogId) {
        this.resourceId = resourceId;
        this.catalogId = catalogId;
    }

    /**
     * 编目属性值请求内部类
     */
    @ApiModel("编目属性值请求")
    @Data
    public static class CatalogAttributeValueRequest {

        /**
         * 编目ID
         */
        @ApiModelProperty("编目ID")
        private Long catalogId;
        
        /**
         * 属性ID
         */
        @ApiModelProperty("属性ID")
        private Long attributeId;
        
        /**
         * 属性值
         */
        @ApiModelProperty("属性值")
        @Size(max = 5000, message = "属性值长度不能超过5000个字符")
        private String attributeValue;
        
        /**
         * 属性值ID（编辑时使用）
         */
        @ApiModelProperty("属性值ID（编辑时使用）")
        private Long valueId;

        public CatalogAttributeValueRequest() {}

        public CatalogAttributeValueRequest(Long catalogId, Long attributeId, String attributeValue) {
            this.catalogId = catalogId;
            this.attributeId = attributeId;
            this.attributeValue = attributeValue;
        }
    }
}