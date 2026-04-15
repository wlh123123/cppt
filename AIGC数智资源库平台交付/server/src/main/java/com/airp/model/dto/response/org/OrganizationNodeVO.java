package com.airp.model.dto.response.org;

import java.util.List;

/**
 * 组织结构节点VO
 * 
 * @author airp
 */
public class OrganizationNodeVO {
    
    /**
     * 节点ID
     */
    private Long id;
    
    /**
     * 节点名称
     */
    private String name;
    
    /**
     * 节点类型：school-学院, major-专业, class-班级
     */
    private String type;
    
    /**
     * 父节点ID
     */
    private Long parentId;
    
    /**
     * 子节点列表
     */
    private List<OrganizationNodeVO> children;
    
    /**
     * 是否展开
     */
    private Boolean expanded;
    
    /**
     * 是否选中
     */
    private Boolean checked;
    
    /**
     * 是否部分选中
     */
    private Boolean indeterminate;
    
    public OrganizationNodeVO() {}
    
    public OrganizationNodeVO(Long id, String name, String type, Long parentId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.parentId = parentId;
        this.expanded = false;
        this.checked = false;
        this.indeterminate = false;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Long getParentId() {
        return parentId;
    }
    
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
    
    public List<OrganizationNodeVO> getChildren() {
        return children;
    }
    
    public void setChildren(List<OrganizationNodeVO> children) {
        this.children = children;
    }
    
    public Boolean getExpanded() {
        return expanded;
    }
    
    public void setExpanded(Boolean expanded) {
        this.expanded = expanded;
    }
    
    public Boolean getChecked() {
        return checked;
    }
    
    public void setChecked(Boolean checked) {
        this.checked = checked;
    }
    
    public Boolean getIndeterminate() {
        return indeterminate;
    }
    
    public void setIndeterminate(Boolean indeterminate) {
        this.indeterminate = indeterminate;
    }
}