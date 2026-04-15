package com.airp.common.core.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.util.Date;

/**
 * BaseEntity
 * 
 * <p>实体通用基类，提供创建/更新审计字段、搜索值、备注与扩展参数</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Setter
@Getter
public class BaseEntity implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 搜索值（前端查询参数，非数据库字段） */
    @TableField(exist = false)
    private String searchValue;

    /** 创建者 */
    private String createBy;

    /** 创建者用户名 */
    private String createUser;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新者用户名 */
    private String updateUser;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 备注 */
    private String remark;

    /** 请求参数（用于传递额外参数，非数据库字段） */
    @TableField(exist = false)
    private String params;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("searchValue", getSearchValue())
            .append("createBy", getCreateBy())
            .append("createUser", getCreateUser())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateUser", getUpdateUser())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .append("params", getParams())
            .toString();
    }
} 