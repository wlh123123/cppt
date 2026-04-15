package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpEvaluateQuestionChoiceScoring
 *
 * <p>多选题评分设置实体，映射表 airp_question_choice_scoring。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_choice_scoring")
public class AirpQuestionChoiceScoring {
    private static final long serialVersionUID = 1L;

    /** 评分设置ID */
    @TableId(type = IdType.AUTO)
    private Long scoringId;

    /** 题目ID */
    private Long questionId;

    /** 评分模式（0=漏选不得分，1=漏选得分） */
    private Integer scoringMode;

    /** 漏选得分百分比（0-100） */
    private Integer partialCreditPercentage;
}

