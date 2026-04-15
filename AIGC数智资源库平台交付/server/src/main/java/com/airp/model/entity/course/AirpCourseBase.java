package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * AirpCourseBase
 *
 * <p>课程基础信息实体，映射表 airp_course_base。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_course_base")
public class AirpCourseBase extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 课程ID */
    @TableId(type = IdType.AUTO)
    private Long courseId;

    /** 课程名称 */
    private String courseName;

    /** 课程分类ID */
    private String courseCategoryId;

    /** 课程类型：0=普通课程，1=微课 */
    private String courseType;

    /** 课程分类 */
    private String courseCategory;

    /** 学科分类 */
    private String subjectCategory;

    /** 课程封面图片路径 */
    private String courseCover;

    /** 宣传视频URL */
    private String promoVideo;

    /** 课程开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;

    /** 课程结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;

    /** 学分设置 */
    private BigDecimal creditSetting;

    /** 学时设置 */
    private Integer creditHoursSetting;

    /** 选课人数 */
    private Integer studentCount;

    /** 开课状态：未开始/进行中/已结束 */
    private String courseStatus;

    /** 课程公开设置：全网公开/范围公开/不公开 */
    private String publicSetting;

    /** 资源权限设置：仅查看/可查看和下载 */
    private String resourcePermission;

    /** 课程结束后允许查看：0-否，1-是 */
    private String allowViewAfterEnd;

    /** 课程允许被引用：0-否，1-是 */
    private String allowReference;

    /** 发布状态：0-待发布，1-已上架，2-已下架 */
    private String publishStatus;

    /** 引用来源课程ID，表示该课程是从哪个课程引用过来的 */
    private Long sourceCourseId;

    /** 课程描述 */
    private String description;

    /** 课程概述，描述课程的基本介绍和内容 */
    private String courseOverview;

    /** 课程关键词，逗号分隔 */
    private String courseKeywords;

    /** 授课目标，课程的教学目标和学习目标 */
    private String teachingObjectives;

    /** 预备知识，学习本课程需要的前置知识 */
    private String prerequisiteKnowledge;

    /** 参考资料，课程相关的参考书籍和资料 */
    private String summaryReferences;

    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    /** 作业提交人数（去重学生数，用于查询结果映射，非数据库字段） */
    private Integer homeworkSubmitCount;

    @Override
    public String toString() {
        return "AirpCourseBase{" +
                "courseId=" + courseId +
                ", courseName='" + courseName + '\'' +
                ", courseCategoryId='" + courseCategoryId + '\'' +
                ", courseType='" + courseType + '\'' +
                ", courseCategory='" + courseCategory + '\'' +
                ", subjectCategory='" + subjectCategory + '\'' +
                ", courseCover='" + courseCover + '\'' +
                ", promoVideo='" + promoVideo + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", creditSetting=" + creditSetting +
                ", creditHoursSetting=" + creditHoursSetting +
                ", studentCount=" + studentCount +
                ", courseStatus='" + courseStatus + '\'' +
                ", publicSetting='" + publicSetting + '\'' +
                ", resourcePermission='" + resourcePermission + '\'' +
                ", allowViewAfterEnd='" + allowViewAfterEnd + '\'' +
                ", allowReference='" + allowReference + '\'' +
                ", publishStatus='" + publishStatus + '\'' +
                ", sourceCourseId=" + sourceCourseId +
                ", description='" + description + '\'' +
                ", courseOverview='" + courseOverview + '\'' +
                ", courseKeywords='" + courseKeywords + '\'' +
                ", teachingObjectives='" + teachingObjectives + '\'' +
                ", prerequisiteKnowledge='" + prerequisiteKnowledge + '\'' +
                ", summaryReferences='" + summaryReferences + '\'' +
                ", status='" + status + '\'' +
                ", delFlag='" + delFlag + '\'' +
                '}';
    }
}