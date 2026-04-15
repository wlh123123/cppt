package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpEvaluateQuestionChoiceOption
 *
 * <p>单选/多选题选项实体，映射表 airp_question_choice_option。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_choice_option")
public class AirpQuestionChoiceOption {
    private static final long serialVersionUID = 1L;

    /** 选项ID */
    @TableId(type = IdType.AUTO)
    private Long optionId;

    /** 题目ID */
    private Long questionId;

    /** 选项标识（A、B、C、D等） */
    private String optionKey;

    /** 选项内容（富文本） */
    private String optionContent;

    /** 是否正确答案（0=否 1=是） */
    private Boolean isCorrect;

    /** 排序序号 */
    private Integer sortOrder;
}

