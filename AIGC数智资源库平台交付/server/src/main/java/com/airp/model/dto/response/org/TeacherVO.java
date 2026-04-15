package com.airp.model.dto.response.org;

/**
 * 教师信息VO
 * 
 * @author airp
 */
public class TeacherVO {
    
    /**
     * 教师ID
     */
    private Long id;
    
    /**
     * 教师姓名
     */
    private String name;
    
    /**
     * 教师工号
     */
    private String teacherCode;
    
    /**
     * 所属学院
     */
    private String school;
    
    /**
     * 所属专业
     */
    private String major;
    
    /**
     * 职称
     */
    private String title;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 电话
     */
    private String phone;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    public TeacherVO() {}
    
    public TeacherVO(Long id, String name, String teacherCode, String school, String major, String title) {
        this.id = id;
        this.name = name;
        this.teacherCode = teacherCode;
        this.school = school;
        this.major = major;
        this.title = title;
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
    
    public String getTeacherCode() {
        return teacherCode;
    }
    
    public void setTeacherCode(String teacherCode) {
        this.teacherCode = teacherCode;
    }
    
    public String getSchool() {
        return school;
    }
    
    public void setSchool(String school) {
        this.school = school;
    }
    
    public String getMajor() {
        return major;
    }
    
    public void setMajor(String major) {
        this.major = major;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAvatar() {
        return avatar;
    }
    
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}