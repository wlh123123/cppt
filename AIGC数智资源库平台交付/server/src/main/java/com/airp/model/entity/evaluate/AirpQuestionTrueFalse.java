package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpEvaluateQuestionTrueFalse
 *
 * <p>判断题答案实体，映射表 airp_question_true_false。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_true_false")
public class AirpQuestionTrueFalse {
    private static final long serialVersionUID = 1L;

    /** 答案ID */
    @TableId(type = IdType.AUTO)
    private Long answerId;

    /** 题目ID */
    private Long questionId;

    /** 正确答案（0=否 1=是） */
    private Boolean isCorrect;
}

