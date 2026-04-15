package com.airp.model.dto.response.course;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 课程视图对象
 */
@ApiModel("课程视图对象")
@Data
public class CourseVO extends BaseResponseVO {

    /** 课程ID */
    @ApiModelProperty("课程ID")
    private Long courseId;

    /** 课程名称 */
    @ApiModelProperty("课程名称")
    private String courseName;

    /** 课程分类ID（业务字段） */
    @ApiModelProperty("课程分类ID（业务字段）")
    private String courseCategoryId;

    /** 课程类型：0=普通课程，1=微课 */
    @ApiModelProperty("课程类型：0=普通课程，1=微课")
    private String courseType;

    /** 课程分类名称/编码（业务字段） */
    @ApiModelProperty("课程分类名称/编码（业务字段）")
    private String courseCategory;

    /** 学科分类 */
    @ApiModelProperty("学科分类")
    private String subjectCategory;

    /** 课程封面URL */
    @ApiModelProperty("课程封面URL")
    private String courseCover;

    /** 课程封面预览URL（根据courseCover动态生成） */
    @ApiModelProperty("课程封面预览URL（根据courseCover动态生成）")
    private String courseCoverUrl;

    /** 宣传视频存储路径 */
    @ApiModelProperty("宣传视频存储路径")
    private String promoVideo;

    /** 宣传视频预览URL（根据promoVideo动态生成） */
    @ApiModelProperty("宣传视频预览URL（根据promoVideo动态生成）")
    private String promoVideoUrl;

    /** 开始日期（yyyy-MM-dd） */
    @ApiModelProperty("开始日期（yyyy-MM-dd）")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;

    /** 公开范围的组织列表（含名称） */
    @ApiModelProperty("公开范围的组织列表（含名称），示例：[{id:'deptId', name:'部门名'}]")
    private List<PublicSettingItem> publicSettingIds;

    @Data
    public static class PublicSettingItem {
        private String id;
        private String name;
    }

    /** 结束日期（yyyy-MM-dd） */
    @ApiModelProperty("结束日期（yyyy-MM-dd）")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;

    /** 学分设置 */
    @ApiModelProperty("学分设置")
    private BigDecimal creditSetting;

    /** 学时设置 */
    @ApiModelProperty("学时设置")
    private Integer creditHoursSetting;

    /** 选课人数 */
    @ApiModelProperty("选课人数")
    private Integer studentCount;

    /** 开课状态：未开始/进行中/已结束 */
    @ApiModelProperty("开课状态：未开始/进行中/已结束")
    private String courseStatus;

    /** 公开设置：全网公开/范围公开/不公开 */
    @ApiModelProperty("公开设置：全网公开/范围公开/不公开")
    private String publicSetting;

    /** 资源权限：仅查看/可查看和下载 */
    @ApiModelProperty("资源权限：仅查看/可查看和下载")
    private String resourcePermission;

    /** 结束后允许查看：0-否 1-是 */
    @ApiModelProperty("结束后允许查看：0-否 1-是")
    private String allowViewAfterEnd;

    /** 课程允许被引用：0-否，1-是 */
    @ApiModelProperty("课程允许被引用：0-否，1-是")
    private String allowReference;

    /** 发布状态：0-待发布，1-已上架，2-已下架 */
    @ApiModelProperty("发布状态：0-待发布，1-已上架，2-已下架")
    private String publishStatus;

    /** 引用来源课程ID，表示该课程是从哪个课程引用过来的 */
    @ApiModelProperty("引用来源课程ID，表示该课程是从哪个课程引用过来的")
    private Long sourceCourseId;

    /** 课程描述 */
    @ApiModelProperty("课程描述")
    private String description;

    /** 课程概述 */
    @ApiModelProperty("课程概述")
    private String courseOverview;

    /** 课程关键词（JSON数组） */
    @ApiModelProperty("课程关键词（JSON数组）")
    private List<String> courseKeywords;

    /** 授课目标 */
    @ApiModelProperty("授课目标")
    private String teachingObjectives;

    /** 预备知识 */
    @ApiModelProperty("预备知识")
    private String prerequisiteKnowledge;

    /** 参考资料 */
    @ApiModelProperty("参考资料")
    private String summaryReferences;

    /** 作业提交人数（去重学生数） */
    @ApiModelProperty("作业提交人数（去重学生数）")
    private Integer homeworkSubmitCount;

}


