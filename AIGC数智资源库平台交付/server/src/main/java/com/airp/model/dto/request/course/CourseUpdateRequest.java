package com.airp.model.dto.request.course;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 更新课程请求对象
 *
 * @author airp
 */
@ApiModel("更新课程请求")
@Data
public class CourseUpdateRequest {

    /**
     * 课程名称
     */
    @ApiModelProperty("课程名称")
    @Size(max = 200, message = "课程名称长度不能超过200个字符")
    private String courseName;

    /**
     * 课程分类ID
     */
    @ApiModelProperty("课程分类ID")
    @Size(max = 100, message = "课程分类ID长度不能超过100个字符")
    private String courseCategoryId;

    /**
     * 课程类型：0=普通课程，1=微课
     */
    @ApiModelProperty("课程类型：0=普通课程，1=微课")
    @Size(max = 1, message = "课程类型长度不能超过1个字符")
    private String courseType;

    /**
     * 课程分类
     */
    @ApiModelProperty("课程分类")
    @Size(max = 100, message = "课程分类长度不能超过100个字符")
    private String courseCategory;

    /**
     * 学科分类
     */
    @ApiModelProperty("学科分类")
    @Size(max = 100, message = "学科分类长度不能超过100个字符")
    private String subjectCategory;

    /**
     * 课程封面图片路径
     */
    @ApiModelProperty("课程封面图片路径")
    @Size(max = 500, message = "课程封面图片路径长度不能超过500个字符")
    private String courseCover;

    /**
     * 宣传视频存储路径
     */
    @ApiModelProperty("宣传视频存储路径")
    @Size(max = 500, message = "宣传视频存储路径长度不能超过500个字符")
    private String promoVideo;

    /**
     * 课程开始日期
     */
    @ApiModelProperty("课程开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    /**
     * 课程结束日期
     */
    @ApiModelProperty("课程结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    /**
     * 学分设置
     */
    @ApiModelProperty("学分设置")
    private BigDecimal creditSetting;

    /**
     * 学时设置
     */
    @ApiModelProperty("学时设置")
    private Integer creditHoursSetting;

    /**
     * 课程公开设置：全网公开/范围公开/不公开
     */
    @ApiModelProperty("课程公开设置：全网公开/范围公开/不公开")
    @Size(max = 1, message = "课程公开设置长度不能超过1个字符")
    private String publicSetting;

    /**
     * 公开范围的组织架构ID列表（dept_id 列表）
     */
    @ApiModelProperty("公开范围的组织架构ID列表（dept_id 列表）")
    private List<String> publicSettingIds;

    /**
     * 资源权限设置：仅查看/可查看和下载
     */
    @ApiModelProperty("资源权限设置：仅查看/可查看和下载")
    @Size(max = 1, message = "资源权限设置长度不能超过1个字符")
    private String resourcePermission;

    /**
     * 课程结束后允许查看：0-否，1-是
     */
    @ApiModelProperty("课程结束后允许查看：0-否，1-是")
    @Size(max = 1, message = "课程结束后允许查看长度不能超过1个字符")
    private String allowViewAfterEnd;

    /**
     * 课程允许被引用：0-否，1-是
     */
    @ApiModelProperty("课程允许被引用：0-否，1-是")
    @Size(max = 1, message = "课程允许被引用长度不能超过1个字符")
    private String allowReference;

    /**
     * 发布状态：0-待发布，1-已上架，2-已下架
     */
    @ApiModelProperty("发布状态：0-待发布，1-已上架，2-已下架")
    @Size(max = 1, message = "发布状态长度不能超过1个字符")
    private String publishStatus;

    /**
     * 引用来源课程ID，表示该课程是从哪个课程引用过来的
     */
    @ApiModelProperty("引用来源课程ID，表示该课程是从哪个课程引用过来的")
    private Long sourceCourseId;

    /**
     * 课程描述
     */
    @ApiModelProperty("课程描述")
    @Size(max = 5000, message = "课程描述长度不能超过5000个字符")
    private String description;

    /**
     * 课程概述
     */
    @ApiModelProperty("课程概述")
    @Size(max = 5000, message = "课程概述长度不能超过5000个字符")
    private String courseOverview;

    /**
     * 课程关键词，JSON数组格式
     */
    @ApiModelProperty("课程关键词，JSON数组格式")
    private List<String> courseKeywords;

    /**
     * 授课目标
     */
    @ApiModelProperty("授课目标")
    @Size(max = 5000, message = "授课目标长度不能超过5000个字符")
    private String teachingObjectives;

    /**
     * 预备知识
     */
    @ApiModelProperty("预备知识")
    @Size(max = 5000, message = "预备知识长度不能超过5000个字符")
    private String prerequisiteKnowledge;

    /**
     * 参考资料
     */
    @ApiModelProperty("参考资料")
    @Size(max = 5000, message = "参考资料长度不能超过5000个字符")
    private String summaryReferences;
}



