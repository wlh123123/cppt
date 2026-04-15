package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.airp.model.dto.response.common.UserInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 资源详情VO
 * 从 BaseResponseVO 继承审计信息
 */
@ApiModel("资源详情VO")
@Data
public class ResourceDetailVO extends BaseResponseVO {
	
	@ApiModelProperty("资源ID")
	private Long resourceId;
	
	@ApiModelProperty("资源名称")
	private String resourceName;
	
	@ApiModelProperty("原始文件名")
	private String originalFileName;
	
	@ApiModelProperty("文件路径")
	private String filePath;
	
	@ApiModelProperty("文件类型")
	private String fileType;
	
	@ApiModelProperty("文件大小(字节)")
	private Long fileSize;
	
	@ApiModelProperty("所属文件夹ID")
	private Long folderId;
	
	@ApiModelProperty("资源库ID")
	private Long resourceLibraryId;
	
	@ApiModelProperty("存储ID")
	private String storageId;
	
	@ApiModelProperty("存储类型（minio或obs）")
	private String storageType;
	
	@ApiModelProperty("存储路径")
	private String storagePath;
	
	@ApiModelProperty("父存储ID")
	private String parentStorageId;
	
	@ApiModelProperty("审核状态（0待审核 1审核通过 2审核拒绝）")
	private String auditStatus;
	
	@ApiModelProperty("审核人")
	private UserInfoVO auditBy;
	
	@ApiModelProperty("审核时间（yyyy-MM-dd HH:mm:ss）")
	private String auditTime;
	
	@ApiModelProperty("审核备注")
	private String auditRemark;
	
	@ApiModelProperty("是否收藏（0否 1是）")
	private String isFavorite;
	
	@ApiModelProperty("下载次数")
	private Long downloadCount;
	
	@ApiModelProperty("查看次数")
	private Long viewCount;
	
	@ApiModelProperty("删除标志（0代表存在 2代表删除）")
	private String delFlag;
	
	@ApiModelProperty("归档状态（0正常 1已归档）")
	private String archiveStatus;
	
	@ApiModelProperty("知识库同步状态（0-未同步, 1-同步中, 2-已同步, 3-同步失败）")
	private Integer knowledgeBaseStatus;
	
	@ApiModelProperty("知识库中的文件ID")
	private String knowledgeBaseId;
	
	@ApiModelProperty("知识库同步时间（yyyy-MM-dd HH:mm:ss）")
	private String knowledgeBaseSyncTime;
	
	@ApiModelProperty("同步失败原因")
	private String knowledgeBaseErrorMsg;
	
	@ApiModelProperty("重试次数")
	private Integer retryCount;
}


















































