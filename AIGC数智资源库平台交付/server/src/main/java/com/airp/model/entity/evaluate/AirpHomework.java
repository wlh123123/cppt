package com.airp.model.entity.evaluate;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * AirpEvaluateHomework
 *
 * <p>作业基本信息实体，映射表 airp_homework。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_homework")
public class AirpHomework extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 作业ID */
    @TableId(type = IdType.AUTO)
    private Long homeworkId;

    /** 作业标题 */
    private String homeworkTitle;

    /** 作业描述内容 */
    private String homeworkContent;

    /** 所属分组ID */
    private Long groupId;

    /** 作业总分 */
    private BigDecimal totalScore;

    /** 引用状态（0:未引用, 1:已引用） */
    private Integer referenceStatus;

    /** 引用次数 */
    private Integer referenceCount;

    /** 题目数量 */
    private Integer questionCount;

    /** 状态（0:停用, 1:启用） */
    private Integer status;

    /** 删除标志（0=存在 2=删除） */
    private Integer delFlag;

    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;

    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;
}

