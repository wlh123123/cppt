package com.airp.model.external.org;

import com.airp.model.external.org.service.OrgUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * OrgUserVO
 *
 * <p>组织架构中的用户对象（教师/学生）</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/26
 */
@Data
public class OrgUserVO {
    private String id;
    private String name;
    private String username;
    private String phone;
    private String deptName;
    private String roleName;
    private String headUrl;
    private String type;
    private String userType;
    private String userInfo;
    private String jobTitle;
    private String position;

    //扩展字段，为了和OrgTeacherVo兼容
    private String introduction;
    private List<String> titles;

    public OrgUserVO() {
    }

    public OrgUserVO(OrgUser user) {
        this.id = user.getId();
        this.name = user.getName();
        this.username = user.getUsername();
        this.phone = user.getPhone();
        this.deptName = user.getDeptName();
        this.roleName = user.getRoleName();
        this.headUrl = user.getHeadUrl();
        this.type = user.getType();
        this.userType = user.getUserType();
        this.userInfo = user.getUserInfo();
        this.jobTitle = user.getJobTitle();
        this.position = user.getPosition();
        this.introduction = user.getUserInfo();
        String jobTitle = user.getJobTitle();
        this.titles = jobTitle == null || jobTitle.isEmpty()
                ? null
                : Collections.singletonList(jobTitle);
    }
}

