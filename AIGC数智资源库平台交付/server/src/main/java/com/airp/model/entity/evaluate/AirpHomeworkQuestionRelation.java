package com.airp.model.entity.evaluate;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * AirpEvaluateHomeworkQuestionRelation
 *
 * <p>作业题目关联实体，映射表 airp_homework_question_relation。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_homework_question_relation")
public class AirpHomeworkQuestionRelation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @TableId(type = IdType.AUTO)
    private Long relationId;

    /** 作业ID */
    private Long homeworkId;

    /** 题目ID */
    private Long questionId;

    /** 题目在作业中的顺序 */
    private Integer homeworkOrder;

    /** 题目在作业中的分值 */
    private BigDecimal homeworkScore;

    /** 是否必答题（0否 1是） */
    private Boolean isRequired;

    /** 作业标题（关联查询字段，不持久化） */
    @TableField(exist = false)
    private String homeworkTitle;

    /** 作业内容（关联查询字段，不持久化） */
    @TableField(exist = false)
    private String homeworkContent;

    /** 作业总分（关联查询字段，不持久化） */
    @TableField(exist = false)
    private BigDecimal totalScore;

    /** 作业创建者ID（关联查询字段，不持久化） */
    @TableField(exist = false)
    private String homeworkCreateBy;

    /** 作业创建者用户名（关联查询字段，不持久化） */
    @TableField(exist = false)
    private String homeworkCreateUser;

    /** 作业更新者ID（关联查询字段，不持久化） */
    @TableField(exist = false)
    private String homeworkUpdateBy;

    /** 作业更新者用户名（关联查询字段，不持久化） */
    @TableField(exist = false)
    private String homeworkUpdateUser;

    /** 作业更新时间（关联查询字段，不持久化） */
    @TableField(exist = false)
    private java.util.Date homeworkUpdateTime;

    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;

    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;

    /** 备注（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String remark;
}

