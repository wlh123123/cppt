package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * AirpEvaluateQuestionFillBlank
 *
 * <p>填空题空位实体，映射表 airp_question_fill_blank。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_fill_blank")
public class AirpQuestionFillBlank {
    private static final long serialVersionUID = 1L;

    /** 空位ID */
    @TableId(type = IdType.AUTO)
    private Long blankId;

    /** 题目ID */
    private Long questionId;

    /** 空位标识（空位1、空位2等） */
    private String blankName;

    /** 该空分值 */
    private BigDecimal blankScore;

    /** 评分模式（0=完全匹配才给分，1=酌情给分） */
    private Integer scoringMode;

    /** 排序序号 */
    private Integer sortOrder;
}

