package com.airp.model.external.org.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

/**
 * 组织用户（教师/学生）
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrgUser {
    private String id;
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
    private List<DeptNode> deptList;
    private List<RoleInfo> roleList;
    private List<PostInfo> postList;
    private String userType;
    private String userInfo;
    private String jobTitle;
    private String position;
    private Integer deleted;
}

