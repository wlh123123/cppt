package com.airp.model.entity.resource;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * AirpResourceLibrary
 * 
 * <p>资源库类型实体，映射表 airp_resource_library。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_resource_library")
public class AirpResourceLibrary extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 资源库类型ID */
    @TableId(type = IdType.AUTO)
    private Long libraryId;

    /** 资源库名称 */
    @NotBlank(message = "资源库名称不能为空")
    @Size(max = 40, message = "资源库名称长度不能超过40个汉字")
    private String libraryName;

    /** 资源库描述 */
    @Size(max = 500, message = "资源库描述长度不能超过500个字符")
    private String description;

    /** 状态（0正常 1停用） */
    private String status;

    /** 显示顺序 */
    @Min(value = 0, message = "显示顺序不能为负数")
    @Max(value = 999, message = "显示顺序不能超过999")
    private Integer orderNum;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    // 重写setter/getter方法以适配LocalDateTime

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
        return "AirpResourceLibrary{" +
                "libraryId=" + libraryId +
                ", libraryName='" + libraryName + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", orderNum=" + orderNum +
                ", delFlag='" + delFlag + '\'' +
                ", createTimeLocal=" + createTimeLocal +
                ", updateTimeLocal=" + updateTimeLocal +
                "} " + super.toString();
    }
} 