package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 课程-组织公开范围关联实体
 */
@Getter
@Setter
@TableName("airp_course_org_relation")
public class AirpCourseOrgRelation extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String deptId;
}
































