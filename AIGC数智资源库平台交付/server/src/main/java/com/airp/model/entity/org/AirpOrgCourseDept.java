package com.airp.model.entity.org;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

@Data
public class AirpOrgCourseDept {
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
	private List<AirpOrgCourseDept> children;
	private String sourceDeptId;
	private String latitude;
	private String deptType;
	@JsonIgnore
	private String childrenJson;
}



