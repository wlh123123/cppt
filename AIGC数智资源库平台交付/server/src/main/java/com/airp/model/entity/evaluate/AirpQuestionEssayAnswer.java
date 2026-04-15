package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpEvaluateQuestionEssayAnswer
 *
 * <p>问答题参考答案实体，映射表 airp_question_essay_answer。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_essay_answer")
public class AirpQuestionEssayAnswer {
    private static final long serialVersionUID = 1L;

    /** 答案ID */
    @TableId(type = IdType.AUTO)
    private Long answerId;

    /** 题目ID */
    private Long questionId;

    /** 参考答案（富文本） */
    private String referenceAnswer;
}

