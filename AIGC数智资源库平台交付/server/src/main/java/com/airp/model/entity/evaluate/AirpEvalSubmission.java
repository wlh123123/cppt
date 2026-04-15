package com.airp.model.entity.evaluate;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * AirpEvalSubmission
 *
 * <p>学生作业提交记录实体，映射表 airp_eval_submission。</p>
 */
@Getter
@Setter
@TableName("airp_eval_submission")
public class AirpEvalSubmission extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 提交主键ID（自增） */
    @TableId(type = IdType.AUTO)
    private Long submissionId;

    /** 学生ID（作答者） */
    private Long studentId;

    /** 作业ID */
    private Long homeworkId;

    /** 课程ID（冗余，便于统计） */
    private Long courseId;

    /** 课程目录ID（节级别，冗余） */
    private Long catalogId;

    /** 尝试次数（从1开始，代表第几次作答） */
    private Integer attemptNumber;

    /** 开始作答时间 */
    private Date startTime;

    /** 结束作答时间（如允许重做，可记录学生主动退出时间） */
    private Date endTime;

    /** 最终提交时间（点击提交按钮） */
    private Date submitTime;

    /** 本次作业总耗时（秒） */
    private Integer timeUsed;

    /** 总得分（客观题 + 主观题） */
    private BigDecimal totalScore;

    /** 客观题得分（系统或AI自动批阅） */
    private BigDecimal objectiveScore;

    /** 主观题得分（老师/人工批阅） */
    private BigDecimal subjectiveScore;

    /**
     * 提交状态（1进行中 2已提交 3已批阅 4已超时 5已放弃）
     */
    private Integer submissionStatus;

    /**
     * 批阅入口（0未指定/混合 1按人批阅 2按题批阅）
     */
    private Integer reviewMode;

    /**
     * 批阅状态（0未批阅 1批阅中 2已完成）
     */
    private Integer reviewStatus;

    /** 已批阅题目数量（用于进度统计） */
    private Integer gradedQuestionCount;

    /** 作业总题目数快照（初始化时写入） */
    private Integer totalQuestionCount;

    /** 批阅完成时间（reviewStatus 由1→2时写入） */
    private Date reviewTime;

    /** 批阅人ID */
    private String reviewBy;

    /** 批阅人姓名 */
    private String reviewUser;

    /** 整份作业教师评语 */
    private String teacherComment;

    /**
     * 作业结构快照 JSON
     */
    private String homeworkSnapshot;

    /** 最近一次同步统计的时间（供定时任务使用） */
    private Date latestSyncTime;
}

