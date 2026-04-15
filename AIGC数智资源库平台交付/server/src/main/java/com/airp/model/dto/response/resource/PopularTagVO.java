package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * PopularTagVO
 *
 * <p>热门标签视图对象：用于返回标签的基础信息及引用数量。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("热门标签信息")
public class PopularTagVO extends BaseResponseVO {

    @ApiModelProperty("标签ID")
    private Long tagId;

    @ApiModelProperty("标签名称")
    private String tagName;

    @ApiModelProperty("父级标签ID")
    private Long parentId;

    @ApiModelProperty("标签描述")
    private String description;

    @ApiModelProperty("标签颜色")
    private String tagColor;

    @ApiModelProperty("引用数量")
    private Integer resourceCount;
}







































