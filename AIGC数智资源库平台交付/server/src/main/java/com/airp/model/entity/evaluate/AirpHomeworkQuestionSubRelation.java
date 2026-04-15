package com.airp.model.entity.evaluate;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 作业题目子项关联实体
 *
 * <p>映射表 {@code airp_homework_question_sub_relation}，用于记录材料题子题、填空题空位等多级子项在作业中的分数与顺序。</p>
 */
@Getter
@Setter
@TableName("airp_homework_question_sub_relation")
public class AirpHomeworkQuestionSubRelation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @TableId(type = IdType.AUTO)
    private Long relationId;

    /** 作业ID */
    private Long homeworkId;

    /** 父题目ID（作业题目ID） */
    private Long questionId;

    /** 子项题目类型 */
    private String questionType;

    /** 子项ID（子题ID或空位ID） */
    private Long questionSubId;

    /** 父级子项ID（用于多级结构，例如材料题下填空题的空位） */
    private Long parentQuestionSubId;

    /** 子项在作业中的顺序 */
    private Integer homeworkOrder;

    /** 子项在作业中的分值 */
    private BigDecimal homeworkScore;
}





















































