package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseCatalogHomeworkSetting
 * 
 * <p>课程目录-作业设置实体，映射表 airp_course_catalog_homework_setting。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_course_catalog_homework_setting")
public class AirpCourseCatalogHomeworkSetting extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 目录ID */
    private Long catalogId;
    /** 截止时间（字符串表示） */
    private String deadline;
    /** 任务单位（如：题/分/次） */
    private String taskUnit;
    /** 允许重新提交（0 否，1 是） */
    private Integer allowResubmission;
    /** 截止前提醒开关（0 否，1 是） */
    private Integer remindBeforeEndEnabled;
    /** 截止前提醒小时数 */
    private Integer remindBeforeEndHours;
    /** 间隔提醒开关（0 否，1 是） */
    private Integer remindIntervalEnabled;
    /** 间隔提醒小时数 */
    private Integer remindIntervalHours;
    /** 及格分 */
    private Integer passingScore;
    /** 截止前允许重做（0 否，1 是） */
    private Integer allowRedoBeforeDeadline;
    /** 重做次数上限 */
    private Integer redoTimes;
    /** 最佳分取最高（0 否，1 是） */
    private Integer bestScoreHighest;
    /** 评分前允许查看答案（0 否，1 是） */
    private Integer allowViewAnswersBeforeGrade;
    /** 允许查看得分（0 否，1 是） */
    private Integer allowViewScore;
    /** 重做时显示对错（0 否，1 是） */
    private Integer showCorrectnessOnRedo;
    /** 打乱题目顺序（0 否，1 是） */
    private Integer shuffleQuestions;
    /** 删除标记（0 正常，2 删除） */
    private String delFlag;

}

