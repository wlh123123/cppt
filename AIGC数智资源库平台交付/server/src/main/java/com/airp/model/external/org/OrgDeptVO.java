package com.airp.model.external.org;

import com.airp.model.external.org.service.DeptNode;
import lombok.Data;

/**
 * OrgDeptVO
 *
 * <p>组织架构中的部门对象</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/26
 */
@Data
public class OrgDeptVO {
    private String id;
    private String name;
    private Integer type;
    private String parentId;
    private Integer number;

    public OrgDeptVO() {
    }

    public OrgDeptVO(DeptNode node) {
        this.id = node.getId();
        this.name = node.getName();
        this.type = node.getType();
        this.parentId = node.getParentId();
        this.number = node.getNumber();
    }
}

