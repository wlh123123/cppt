package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 资源库类型VO
 * 
 * @author airp
 */
@ApiModel("资源库类型VO")
@Data
public class ResourceLibraryVO extends BaseResponseVO {

    /**
     * 资源库类型ID
     */
    @ApiModelProperty("资源库类型ID")
    private Long libraryId;

    /**
     * 资源库名称
     */
    @ApiModelProperty("资源库名称")
    private String libraryName;

    /**
     * 资源库描述
     */
    @ApiModelProperty("资源库描述")
    private String description;

    /**
     * 状态（0正常 1停用）
     */
    @ApiModelProperty("状态（0正常 1停用）")
    private String status;

    /**
     * 显示顺序
     */
    @ApiModelProperty("显示顺序")
    private Integer orderNum;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    private String delFlag;
}




















































