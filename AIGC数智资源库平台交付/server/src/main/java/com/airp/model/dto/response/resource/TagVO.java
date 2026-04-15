package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 标签VO
 * 用于标签树形结构查询返回
 *
 * @author airp
 */
@ApiModel("标签VO")
@Data
public class TagVO extends BaseResponseVO {

    /**
     * 标签ID
     */
    @ApiModelProperty("标签ID")
    private Long tagId;

    /**
     * 标签名称
     */
    @ApiModelProperty("标签名称")
    private String tagName;

    /**
     * 父级标签ID
     */
    @ApiModelProperty("父级标签ID")
    private Long parentId;

    /**
     * 标签描述
     */
    @ApiModelProperty("标签描述")
    private String description;

    /**
     * 关联资源数量
     */
    @ApiModelProperty("关联资源数量")
    private Integer resourceCount;

    /**
     * 标签颜色
     */
    @ApiModelProperty("标签颜色")
    private String tagColor;

    /**
     * 排序号
     */
    @ApiModelProperty("排序号")
    private Integer sortOrder;

    /**
     * 状态（0正常 1停用）
     */
    @ApiModelProperty("状态（0正常 1停用）")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    private String delFlag;

    /**
     * 子标签列表
     */
    @ApiModelProperty("子标签列表")
    private List<TagVO> child;

    /**
     * 父级标签名称
     */
    @ApiModelProperty("父级标签名称")
    private String parentName;
}




















































