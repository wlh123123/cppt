package com.airp.model.entity.resource;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.airp.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCatalog
 * 
 * <p>编目实体类</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Getter
@Setter
@TableName("airp_catalog")
public class AirpCatalog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 编目ID */
    @TableId(type = IdType.AUTO)
    private Long catalogId;

    /** 编目名称 */
    private String catalogName;

    /** 编目描述 */
    private String catalogDescription;

    /** 排序字段 */
    private Integer sortOrder;

    /** 状态(0正常 1删除) */
    private String status;

    /** 搜索值 - 不存在于数据库表中 */
    @TableField(exist = false)
    private String searchValue;

    /** 备注 - 不存在于数据库表中 */
    @TableField(exist = false)
    private String remark;

    /** 请求参数 - 不存在于数据库表中 */
    @TableField(exist = false)
    private String params;

    /** 关联资源数量 - 查询时计算，不存在于数据库表中 */
    @TableField(exist = false)
    private Long resourceCount;

    public AirpCatalog() {
        super();
        // 默认正常
        this.status = "0";
        // 默认排序
        this.sortOrder = 0;
    }

    @Override
    public String toString() {
        return "AirpCatalog{" +
                "catalogId=" + catalogId +
                ", catalogName='" + catalogName + '\'' +
                ", catalogDescription='" + catalogDescription + '\'' +
                ", sortOrder=" + sortOrder +
                ", status='" + status + '\'' +
                '}';
    }
}