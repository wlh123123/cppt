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
 * AirpQuestionBase
 *
 * <p>题目基础信息实体，映射表 airp_question_base。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_base")
public class AirpQuestionBase extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 题目ID */
    @TableId(type = IdType.AUTO)
    private Long questionId;

    /** 题目标题 */
    private String questionTitle;

    /** 题目内容（富文本） */
    private String questionContent;

    /** 题目类型（essay=问答、judge=判断、single_choice=单选、multiple_choice=多选、fill=填空、material=材料） */
    private String questionType;

    /** 难度等级（0=简单，1=适中，2=难，3=不限） */
    private Integer difficulty;

    /** 题目总分 */
    private BigDecimal totalScore;

    /** 解析内容（富文本） */
    private String analysisContent;

    /** 引用次数 */
    private Integer referenceCount;

    /** 状态（0正常 1停用） */
    private Integer status;

    /** 删除标志（0=存在 2=删除） */
    private Integer delFlag;

    // 查询时的关联字段
    /** 分组ID（关联字段，不映射到数据库） */
    @TableField(exist = false)
    private Long categoryId;

    /** 分组名称（关联字段，不映射到数据库） */
    @TableField(exist = false)
    private String categoryName;

    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;

    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;
}

