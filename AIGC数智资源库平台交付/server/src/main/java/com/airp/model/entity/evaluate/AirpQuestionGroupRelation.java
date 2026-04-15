package com.airp.model.entity.evaluate;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpQuestionGroupRelation
 *
 * <p>题目分组关联实体，映射表 airp_question_group_relation。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_question_group_relation")
public class AirpQuestionGroupRelation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @TableId(type = IdType.AUTO)
    private Long relationId;

    /** 题目ID */
    private Long questionId;

    /** 分组ID */
    private Long groupId;

    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;

    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;

    /** 备注（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String remark;
}









































































