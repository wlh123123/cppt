package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpEvaluateQuestionFillSetting
 *
 * <p>填空题全局评分设置实体，映射表 airp_question_fill_setting。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_fill_setting")
public class AirpQuestionFillSetting {
    private static final long serialVersionUID = 1L;

    /** 设置ID */
    @TableId(type = IdType.AUTO)
    private Long settingId;

    /** 题目ID */
    private Long questionId;

    /** 不区分大小写（0否 1是） */
    private Boolean caseInsensitive;

    /** 忽略符号（0否 1是） */
    private Boolean ignoreSymbol;

    /** 答案顺序不作要求（0否 1是） */
    private Boolean ignoreAnswerOrder;
}

