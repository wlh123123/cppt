package com.airp.model.entity.course;

import java.util.Date;

/**
 * 课程子版本实体类
 * 
 * @author airp
 * @since 2025-01-18
 */
public class AirpCourseVersion {
    
    /** 版本关系ID */
    private Long versionId;
    
    /** 原始课程ID */
    private Long originalCourseId;
    
    /** 版本课程ID */
    private Long versionCourseId;
    
    /** 父版本关系ID（用于版本链） */
    private Long parentVersionId;
    
    /** 版本号（如：1.0, 1.1, 2.0.1） */
    private String versionCode;
    
    /** 版本名称 */
    private String versionName;
    
    /** 版本描述 */
    private String versionDescription;
    
    /** 是否为当前版本：0-否，1-是 */
    private Integer isCurrent;
    
    /** 版本状态：0-草稿，1-已发布，2-已归档 */
    private Integer status;
    
    /** 删除标志（0代表存在 1代表删除） */
    private Integer delFlag;
    
    /** 创建者 */
    private String createBy;
    
    /** 创建者用户名 */
    private String createUser;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新者 */
    private String updateBy;
    
    /** 更新者用户名 */
    private String updateUser;
    
    /** 更新时间 */
    private Date updateTime;
    
    /** 备注 */
    private String remark;

    // Getters and Setters
    public Long getVersionId() {
        return versionId;
    }

    public void setVersionId(Long versionId) {
        this.versionId = versionId;
    }

    public Long getOriginalCourseId() {
        return originalCourseId;
    }

    public void setOriginalCourseId(Long originalCourseId) {
        this.originalCourseId = originalCourseId;
    }

    public Long getVersionCourseId() {
        return versionCourseId;
    }

    public void setVersionCourseId(Long versionCourseId) {
        this.versionCourseId = versionCourseId;
    }

    public Long getParentVersionId() {
        return parentVersionId;
    }

    public void setParentVersionId(Long parentVersionId) {
        this.parentVersionId = parentVersionId;
    }

    public String getVersionCode() {
        return versionCode;
    }

    public void setVersionCode(String versionCode) {
        this.versionCode = versionCode;
    }

    public String getVersionName() {
        return versionName;
    }

    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }

    public String getVersionDescription() {
        return versionDescription;
    }

    public void setVersionDescription(String versionDescription) {
        this.versionDescription = versionDescription;
    }

    public Integer getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Integer isCurrent) {
        this.isCurrent = isCurrent;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}









