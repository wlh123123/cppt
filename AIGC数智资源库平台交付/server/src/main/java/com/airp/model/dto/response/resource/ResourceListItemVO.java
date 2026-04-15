package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.airp.model.dto.response.common.UserInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 资源列表项VO(用于资源中心我的上传、已审核、未审核等）
 * 用于资源列表查询返回
 * 
 * @author airp
 */
@ApiModel("资源列表项VO")
@Data
public class ResourceListItemVO extends BaseResponseVO {
    
    /**
     * 资源ID
     */
    @ApiModelProperty("资源ID")
    private Long resourceId;
    
    /**
     * 资源名称
     */
    @ApiModelProperty("资源名称")
    private String resourceName;
    
    /**
     * 原始文件名
     */
    @ApiModelProperty("原始文件名")
    private String originalFileName;

    /**
     * 文件路径
     */
    @ApiModelProperty("文件路径")
    private String filePath;
    
    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String fileType;
    
    /**
     * 文件大小(字节)
     */
    @ApiModelProperty("文件大小(字节)")
    private Long fileSize;
    
    /**
     * 所属文件夹ID
     */
    @ApiModelProperty("所属文件夹ID")
    private Long folderId;
    
    /**
     * 文件夹名称
     */
    @ApiModelProperty("文件夹名称")
    private String folderName;
    
    /**
     * 资源库ID
     */
    @ApiModelProperty("资源库ID")
    private Long resourceLibraryId;

    /**
     * 存储路径
     */
    @ApiModelProperty("存储路径")
    private String storagePath;
    
    /**
     * 审核状态（0待审核 1审核通过 2审核拒绝）
     */
    @ApiModelProperty("审核状态（0待审核 1审核通过 2审核拒绝）")
    private String auditStatus;
    
    /**
     * 审核人
     */
    @ApiModelProperty("审核人")
    private UserInfoVO auditBy;
    
    /**
     * 审核时间
     */
    @ApiModelProperty("审核时间")
    private String auditTime;

    /**
     * 审核备注
     */
    @ApiModelProperty("审核备注")
    private String auditRemark;
    
    /**
     * 是否收藏（0否 1是）
     */
    @ApiModelProperty("是否收藏（0否 1是）")
    private String isFavorite;
    
    /**
     * 下载次数
     */
    @ApiModelProperty("下载次数")
    private Long downloadCount;
    
    /**
     * 查看次数
     */
    @ApiModelProperty("查看次数")
    private Long viewCount;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    private String delFlag;
    
    /**
     * 归档状态（0正常 1已归档）
     */
    @ApiModelProperty("归档状态（0正常 1已归档）")
    private String archiveStatus;
}

