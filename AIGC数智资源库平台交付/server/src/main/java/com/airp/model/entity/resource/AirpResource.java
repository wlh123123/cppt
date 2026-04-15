package com.airp.model.entity.resource;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * AirpResource
 * 
 * <p>资源文件实体，映射表 airp_resource。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_resource")
public class AirpResource extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 资源ID */
    @TableId(type = IdType.AUTO)
    private Long resourceId;

    /** 资源名称 */
    @NotBlank(message = "资源名称不能为空")
    @Size(max = 58, message = "资源名称长度不能超过58个汉字")
    private String resourceName;

    /** 原始文件名 */
    @Size(max = 255, message = "原始文件名长度不能超过255个字符")
    private String originalFileName;

    /** 文件路径 */
    private String filePath;

    /** 文件类型 */
    private String fileType;

    /** 文件大小(字节) */
    @Min(value = 0, message = "文件大小不能为负数")
    @Max(value = 2147483647L, message = "文件大小不能超过2GB")
    private Long fileSize;

    /** 所属文件夹ID */
    private Long folderId;

    /** 资源库ID */
    private Long resourceLibraryId;

    /** 存储ID */
    private String storageId;

    /** 存储类型（minio或obs） */
    private String storageType;

    /** 存储路径 */
    private String storagePath;

    /** 父存储ID */
    private String parentStorageId;

    /** 审核状态（0待审核 1审核通过 2审核拒绝） */
    private String auditStatus;

    /** 审核人 */
    private String auditBy;

    /** 审核人用户名 */
    private String auditUser;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 是否收藏（0否 1是） */
    private String isFavorite;

    /** 下载次数 */
    private Long downloadCount;

    /** 查看次数 */
    private Long viewCount;

    /** 文件夹名称（关联查询字段，非数据库字段） */
    @TableField(exist = false)
    private String folderName;

    /** 审核人姓名（关联查询字段，非数据库字段） */
    @TableField(exist = false)
    private String auditByName;

    /** 是否递归查询（用于查询参数，不映射到数据库） */
    @TableField(exist = false)
    private Boolean recursive;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    /** 归档状态（0正常 1已归档） */
    private String archiveStatus;

    /** 知识库同步状态（0-未同步, 1-同步中, 2-已同步, 3-同步失败） */
    private Integer knowledgeBaseStatus;

    /** 知识库中的文件ID */
    private String knowledgeBaseId;

    /** 知识库同步时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date knowledgeBaseSyncTime;

    /** 同步失败原因 */
    private String knowledgeBaseErrorMsg;

    /** 重试次数 */
    private Integer retryCount;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("resourceId", getResourceId())
            .append("resourceName", getResourceName())
            .append("originalFileName", getOriginalFileName())
            .append("filePath", getFilePath())
            .append("fileType", getFileType())
            .append("fileSize", getFileSize())
            .append("folderId", getFolderId())
            .append("resourceLibraryId", getResourceLibraryId())
            .append("storageId", getStorageId())
            .append("storageType", getStorageType())
            .append("storagePath", getStoragePath())
            .append("parentStorageId", getParentStorageId())
            .append("auditStatus", getAuditStatus())
            .append("auditBy", getAuditBy())
            .append("auditUser", getAuditUser())
            .append("auditTime", getAuditTime())
            .append("auditRemark", getAuditRemark())
            .append("isFavorite", getIsFavorite())
            .append("downloadCount", getDownloadCount())
            .append("viewCount", getViewCount())
            .append("delFlag", getDelFlag())
            .append("archiveStatus", getArchiveStatus())
            .append("knowledgeBaseStatus", getKnowledgeBaseStatus())
            .append("knowledgeBaseId", getKnowledgeBaseId())
            .append("knowledgeBaseSyncTime", getKnowledgeBaseSyncTime())
            .append("knowledgeBaseErrorMsg", getKnowledgeBaseErrorMsg())
            .append("retryCount", getRetryCount())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
} 