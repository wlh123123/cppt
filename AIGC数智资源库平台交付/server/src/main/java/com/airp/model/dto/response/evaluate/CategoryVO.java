package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 分组VO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("分组VO")
@Data
public class CategoryVO extends BaseResponseVO {

    /** 分组ID */
    @ApiModelProperty("分组ID")
    private Long categoryId;

    /** 分组名称 */
    @ApiModelProperty("分组名称")
    private String categoryName;

    /** 父分组ID */
    @ApiModelProperty("父分组ID")
    private Long parentId;

    /** 排序 */
    @ApiModelProperty("排序")
    private Integer sortOrder;

    /** 子节点列表 */
    @ApiModelProperty("子节点列表")
    private List<CategoryVO> children;
}

