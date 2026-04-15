package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * AirpCourseFavorite
 *
 * <p>课程收藏实体，映射表 airp_course_favorites。</p>
 *
 * <p>说明：</p>
 * <ul>
 *   <li>是否收藏由是否存在记录决定，取消收藏即物理删除记录。</li>
 *   <li>冗余存储课程分类与课程类型（这两个字段在课程创建后不会变更）。</li>
 * </ul>
 */
@Getter
@Setter
@TableName("airp_course_favorites")
public class AirpCourseFavorite extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 收藏ID */
    @TableId(type = IdType.AUTO)
    private Long favoriteId;

    /** 课程ID */
    private Long courseId;

    /** 课程分类（冗余字段，不会修改） */
    private String courseCategory;

    /** 课程类型：0=普通课程，1=微课（冗余字段，不会修改） */
    private String courseType;

    /** 收藏时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date favoriteTime;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("favoriteId", getFavoriteId())
                .append("courseId", getCourseId())
                .append("courseCategory", getCourseCategory())
                .append("courseType", getCourseType())
                .append("favoriteTime", getFavoriteTime())
                .append("createBy", getCreateBy())
                .append("createUser", getCreateUser())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateUser", getUpdateUser())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}


































