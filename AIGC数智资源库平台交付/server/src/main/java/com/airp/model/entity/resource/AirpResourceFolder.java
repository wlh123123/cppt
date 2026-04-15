package com.airp.model.entity.resource;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * AirpResourceFolder
 * 
 * <p>资源文件夹实体，映射表 airp_resource_folder，支持树结构与存储信息。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_resource_folder")
public class AirpResourceFolder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 文件夹ID */
    @TableId(type = IdType.AUTO)
    private Long folderId;

    /** 文件夹名称 */
    @NotBlank(message = "文件夹名称不能为空")
    @Size(max = 255, message = "文件夹名称长度不能超过255个字符")
    private String folderName;

    /** 父文件夹ID */
    private Long parentFolderId;

    /** 文件夹路径 */
    private String folderPath;

    /** 文件夹层级 */
    @Min(value = 0, message = "文件夹层级不能为负数")
    @Max(value = 10, message = "文件夹层级不能超过10层")
    private Integer folderLevel;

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

    /** 排序 */
    private Integer sortOrder;

    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    // 添加LocalDateTime支持

    /** 父文件夹名称 */
    private String parentFolderName;

    /** 子文件夹列表 */
    private List<AirpResourceFolder> children = new ArrayList<>();


    // LocalDateTime类型的时间字段处理
    private LocalDateTime createTimeLocal;
    private LocalDateTime updateTimeLocal;

    public LocalDateTime getCreateTimeLocal() 
    {
        return createTimeLocal;
    }

    public void setCreateTimeLocal(LocalDateTime createTime) 
    {
        this.createTimeLocal = createTime;
        if (createTime != null) {
            super.setCreateTime(java.sql.Timestamp.valueOf(createTime));
        }
    }

    public LocalDateTime getUpdateTimeLocal() 
    {
        return updateTimeLocal;
    }

    public void setUpdateTimeLocal(LocalDateTime updateTime) 
    {
        this.updateTimeLocal = updateTime;
        if (updateTime != null) {
            super.setUpdateTime(java.sql.Timestamp.valueOf(updateTime));
        }
    }

    @Override
    public String toString() {
        return "AirpResourceFolder{" +
                "folderId=" + folderId +
                ", folderName='" + folderName + '\'' +
                ", parentFolderId=" + parentFolderId +
                ", folderPath='" + folderPath + '\'' +
                ", folderLevel=" + folderLevel +
                ", resourceLibraryId=" + resourceLibraryId +
                ", storageId='" + storageId + '\'' +
                ", storageType='" + storageType + '\'' +
                ", storagePath='" + storagePath + '\'' +
                ", parentStorageId='" + parentStorageId + '\'' +
                ", sortOrder=" + sortOrder +
                ", status='" + status + '\'' +
                ", delFlag='" + delFlag + '\'' +
                ", createBy='" + getCreateBy() + '\'' +
                ", createTime=" + getCreateTime() +
                ", updateBy='" + getUpdateBy() + '\'' +
                ", updateTime=" + getUpdateTime() +
                ", remark='" + getRemark() + '\'' +
                ", createTimeLocal=" + createTimeLocal +
                ", updateTimeLocal=" + updateTimeLocal +
                ", parentFolderName='" + parentFolderName + '\'' +
                ", children=" + children +
                '}';
    }
} 