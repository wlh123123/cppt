package com.airp.model.entity.resource;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 资源项目实体（用于混合查询：文件夹+文件）
 * 用于接收 selectResourceItems UNION 查询的结果
 *
 * @author airp
 */
@Data
public class AirpViewResourceItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 项目类型（folder=文件夹, file=文件） */
    @TableField(exist = false)
    private String itemType;

    /** 项目ID（文件夹ID或资源ID） */
    @TableField(exist = false)
    private Long itemId;

    /** 项目名称 */
    @TableField(exist = false)
    private String itemName;

    /** 父文件夹ID */
    @TableField(exist = false)
    private Long parentId;

    /** 项目路径 */
    @TableField(exist = false)
    private String itemPath;

    /** 项目层级 */
    @TableField(exist = false)
    private Integer itemLevel;

    /** 资源库ID */
    @TableField(exist = false)
    private Long resourceLibraryId;

    /** 资源ID（仅文件有值） */
    @TableField(exist = false)
    private Long resourceId;

    /** 资源名称（仅文件有值） */
    @TableField(exist = false)
    private String resourceName;

    /** 原始文件名（仅文件有值） */
    @TableField(exist = false)
    private String originalFileName;

    /** 文件路径（仅文件有值） */
    @TableField(exist = false)
    private String filePath;

    /** 文件类型（仅文件有值） */
    @TableField(exist = false)
    private String fileType;

    /** 文件大小(字节)（仅文件有值） */
    @TableField(exist = false)
    private Long fileSize;

    /** 文件夹ID（文件的父文件夹ID，或文件夹的父文件夹ID） */
    @TableField(exist = false)
    private Long folderId;

    /** 文件夹名称（关联查询字段） */
    @TableField(exist = false)
    private String folderName;

    /** 审核状态（0待审核 1审核通过 2审核拒绝）（仅文件有值） */
    @TableField(exist = false)
    private String auditStatus;

    /** 审核人（仅文件有值） */
    @TableField(exist = false)
    private String auditBy;

    /** 审核人用户名（仅文件有值） */
    @TableField(exist = false)
    private String auditUser;

    /** 审核时间（仅文件有值） */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /** 审核备注（仅文件有值） */
    @TableField(exist = false)
    private String auditRemark;

    /** 是否收藏（0否 1是）（仅文件有值） */
    @TableField(exist = false)
    private String isFavorite;

    /** 下载次数（仅文件有值） */
    @TableField(exist = false)
    private Long downloadCount;

    /** 查看次数（仅文件有值） */
    @TableField(exist = false)
    private Long viewCount;

    /** 标签名称（逗号分隔）（仅文件有值） */
    @TableField(exist = false)
    private String tagNames;

    /** 状态（0正常 1停用） */
    @TableField(exist = false)
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    @TableField(exist = false)
    private String delFlag;

    /** 归档状态（0正常 1已归档） */
    @TableField(exist = false)
    private String archiveStatus;
}

