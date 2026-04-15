package com.airp.model.entity.resource;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * AirpResourceFavorite
 * 
 * <p>资源收藏实体，映射表 airp_resource_favorites。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_resource_favorites")
public class AirpResourceFavorite extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 收藏ID */
    @TableId(type = IdType.AUTO)
    private Long favoriteId;

    /** 资源ID */
    private Long resourceId;

    /** 资源类型 */
    private String resourceType;

    // 移除 userId/userName，使用 BaseEntity.createBy/createUser 记录用户

    /** 资源名称 */
    private String resourceName;

    /** 文件类型 */
    private String fileType;

    /** 文件大小(字节) */
    private Long fileSize;

    /** 资源路径 */
    private String resourcePath;

    /** 资源库ID */
    private Long resourceLibraryId;

    /** 资源库名称 */
    private String resourceLibraryName;

    /** 收藏时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date favoriteTime;

    /** 状态 */
    private String status;


    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("favoriteId", getFavoriteId())
            .append("resourceId", getResourceId())
            .append("resourceType", getResourceType())
            .append("resourceName", getResourceName())
            .append("fileType", getFileType())
            .append("fileSize", getFileSize())
            .append("resourcePath", getResourcePath())
            .append("resourceLibraryId", getResourceLibraryId())
            .append("resourceLibraryName", getResourceLibraryName())
            .append("favoriteTime", getFavoriteTime())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
} 