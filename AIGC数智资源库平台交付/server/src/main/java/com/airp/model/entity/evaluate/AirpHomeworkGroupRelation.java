package com.airp.model.entity.evaluate;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpHomeworkGroupRelation
 *
 * <p>作业分组关联实体，映射表 airp_homework_group_relation。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Getter
@Setter
@TableName("airp_homework_group_relation")
public class AirpHomeworkGroupRelation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @TableId(type = IdType.AUTO)
    private Long relationId;

    /** 作业ID */
    private Long homeworkId;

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
    
    /** 创建人（继承自BaseEntity，但此表没有create_user字段，排除持久化） */
    @TableField(exist = false)
    private String createUser;
    
    /** 更新者（继承自BaseEntity，但此表没有update_by字段，排除持久化） */
    @TableField(exist = false)
    private String updateBy;
    
    /** 更新人（继承自BaseEntity，但此表没有update_user字段，排除持久化） */
    @TableField(exist = false)
    private String updateUser;
    
    /** 更新时间（继承自BaseEntity，但此表没有update_time字段，排除持久化） */
    @TableField(exist = false)
    private java.util.Date updateTime;
}
