package com.airp.model.entity.resource;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * 标签对象 airp_tag
 * 
 * @author airp
 * @date 2024-01-01
 */
@Getter
@Setter
@TableName("airp_tag")
public class AirpTag extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 标签ID */
    @TableId(type = IdType.AUTO)
    private Long tagId;

    /** 标签名称 */
    @NotBlank(message = "标签名称不能为空")
    @Size(max = 100, message = "标签名称长度不能超过100个字符")
    private String tagName;

    /** 父级标签ID */
    private Long parentId;

    /** 标签描述 */
    @Size(max = 500, message = "标签描述长度不能超过500个字符")
    private String description;

    /** 关联资源数量 */
    private Integer resourceCount;

    /** 标签颜色 */
    private String tagColor;

    /** 排序号 */
    @Min(value = 0, message = "排序号不能为负数")
    @Max(value = 999, message = "排序号不能超过999")
    private Integer sortOrder;

    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    /** 子标签列表 */
    private List<AirpTag> child;

    /** 父级标签名称 */
    private String parentName;

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("tagId", getTagId())
            .append("tagName", getTagName())
            .append("parentId", getParentId())
            .append("description", getDescription())
            .append("resourceCount", getResourceCount())
            .append("tagColor", getTagColor())
            .append("sortOrder", getSortOrder())
            .append("status", getStatus())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}