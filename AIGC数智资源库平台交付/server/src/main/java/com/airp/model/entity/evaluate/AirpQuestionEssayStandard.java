package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * AirpEvaluateQuestionEssayStandard
 *
 * <p>问答题评分标准实体，映射表 airp_question_essay_standard。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_essay_standard")
public class AirpQuestionEssayStandard {
    private static final long serialVersionUID = 1L;

    /** 评分标准ID */
    @TableId(type = IdType.AUTO)
    private Long standardId;

    /** 题目ID */
    private Long questionId;

    /** 评分标准内容 */
    private String standardContent;

    /** 评分标准分值 */
    private BigDecimal standardScore;

    /** 排序序号 */
    private Integer sortOrder;
}

