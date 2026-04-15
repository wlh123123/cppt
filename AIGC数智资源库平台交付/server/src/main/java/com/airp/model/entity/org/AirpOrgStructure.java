package com.airp.model.entity.org;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * AirpOrgStructure
 *
 * <p>组织架构树实体。</p>
 */
@Getter
@Setter
@TableName("airp_org_structure")
public class AirpOrgStructure extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String deptId;

    private String tenantCode;

    private String parentId;

    private String name;

    private String deptType;

    private String latitude;

    private Integer type;

    private String typeName;

    private String sourceDeptId;

    private String userDeptId;

    private Integer number;

    private String secretKey;

    private Integer deleted;

    private Date gmtCreate;

    private Date gmtUpdate;
}





































