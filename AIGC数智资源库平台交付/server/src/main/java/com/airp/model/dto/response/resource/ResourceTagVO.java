package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 资源标签关联VO
 * 用于前端展示资源关联的标签信息
 * 
 * @author airp
 */
@ApiModel("资源标签关联VO")
@Data
public class ResourceTagVO extends BaseResponseVO {
    
    /** 关联ID */
    @ApiModelProperty("关联ID")
    private Long relationId;
    
    /** 标签ID */
    @ApiModelProperty("标签ID")
    private Long tagId;
    
    /** 标签名称 */
    @ApiModelProperty("标签名称")
    private String tagName;
    
    /** 标签颜色 */
    @ApiModelProperty("标签颜色")
    private String tagColor;
    
    /** 标签描述 */
    @ApiModelProperty("标签描述")
    private String description;
    
    /** 关联时间 */
    @ApiModelProperty("关联时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date relationTime;
}