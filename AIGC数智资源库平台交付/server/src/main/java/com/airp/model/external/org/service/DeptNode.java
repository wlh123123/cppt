package com.airp.model.external.org.service;

import lombok.Data;
import java.util.List;

/**
 * 部门节点
 */
@Data
public class DeptNode {
    private String id;
    private String tenantCode;
    private String parentId;
    private String name;
    private Integer type;
    private String typeName;
    private String userDeptId;
    private Integer number;
    private Integer deleted;
    private String gmtCreate;
    private String gmtUpdate;
    private String secretKey;
    private List<DeptNode> children;
    private String sourceDeptId;
    private String latitude;
    private String deptType;
}

