package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpEvaluateQuestionFillBlankAnswer
 *
 * <p>填空题空位答案实体，映射表 airp_question_fill_blank_answer。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_fill_blank_answer")
public class AirpQuestionFillBlankAnswer {
    private static final long serialVersionUID = 1L;

    /** 答案ID */
    @TableId(type = IdType.AUTO)
    private Long answerId;

    /** 题目ID */
    private Long questionId;

    /** 空位ID */
    private Long blankId;

    /** 参考答案 */
    private String referenceAnswer;

    /** 得分权重百分比 */
    private Integer creditPercentage;

    /** 排序序号 */
    private Integer sortOrder;
}

