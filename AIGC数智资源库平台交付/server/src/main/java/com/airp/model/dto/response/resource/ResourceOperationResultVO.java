package com.airp.model.dto.response.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 资源操作结果DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("资源操作结果DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResourceOperationResultVO {

    /** 操作类型：move或copy */
    @ApiModelProperty("操作类型：move或copy")
    private String action;

    /** 总数量 */
    @ApiModelProperty("总数量")
    private Integer total;

    /** 成功数量 */
    @ApiModelProperty("成功数量")
    private Integer successCount;

    /** 失败数量 */
    @ApiModelProperty("失败数量")
    private Integer failCount;

    /** 成功的资源ID列表 */
    @ApiModelProperty("成功的资源ID列表")
    private List<Long> successIds = new ArrayList<>();

    /** 失败的资源详情 */
    @ApiModelProperty("失败的资源详情")
    private List<FailedItem> failedItems = new ArrayList<>();

    /**
     * 失败项详情
     */
    @ApiModel("失败项详情")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailedItem {

        /** 资源ID */
        @ApiModelProperty("资源ID")
        private Long resourceId;

        /** 失败原因 */
        @ApiModelProperty("失败原因")
        private String reason;
    }

    /**
     * 创建结果对象
     */
    public static ResourceOperationResultVO create(String action, int total) {
        ResourceOperationResultVO result = new ResourceOperationResultVO();
        result.setAction(action);
        result.setTotal(total);
        result.setSuccessCount(0);
        result.setFailCount(0);
        return result;
    }

    /**
     * 添加成功项
     */
    public void addSuccess(Long resourceId) {
        this.successIds.add(resourceId);
        this.successCount = this.successIds.size();
    }

    /**
     * 添加失败项
     */
    public void addFailed(Long resourceId, String reason) {
        this.failedItems.add(new FailedItem(resourceId, reason));
        this.failCount = this.failedItems.size();
    }
}















