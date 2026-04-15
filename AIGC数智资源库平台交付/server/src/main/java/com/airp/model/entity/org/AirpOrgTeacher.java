package com.airp.model.entity.org;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpOrgTeacher
 *
 * <p>组织架构教师实体，映射表 airp_org_teacher。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/26
 */
@Getter
@Setter
@TableName("airp_org_teacher")
public class AirpOrgTeacher extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;

    private String name;

    private String username;

    private String phone;

    private String email;

    private String deptName;

    private String facultyNo;

    private String roleName;

    private String postName;

    private String type;

    private String headUrl;

    private String status;

    private String delFlag;

    private String createUser;

    private String updateUser;
}

