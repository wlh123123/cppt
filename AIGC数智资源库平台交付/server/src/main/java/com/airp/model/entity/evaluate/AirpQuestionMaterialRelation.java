package com.airp.model.entity.evaluate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpEvaluateQuestionMaterialRelation
 *
 * <p>材料题子题关系实体，映射表 airp_question_material_relation。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_material_relation")
public class AirpQuestionMaterialRelation {
    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @TableId(type = IdType.AUTO)
    private Long relationId;

    /** 材料题ID（父题） */
    private Long questionId;

    /** 子题目ID */
    private Long subQuestionId;

    /** 排序序号 */
    private Integer sortOrder;
}

