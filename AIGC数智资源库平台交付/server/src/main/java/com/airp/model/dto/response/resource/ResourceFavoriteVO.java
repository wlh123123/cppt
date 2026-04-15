package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 资源收藏VO
 * 用于资源收藏列表查询返回
 *
 * @author airp
 */
@ApiModel("资源收藏VO")
@Data
public class ResourceFavoriteVO extends BaseResponseVO {

    /**
     * 收藏ID
     */
    @ApiModelProperty("收藏ID")
    private Long favoriteId;

    /**
     * 资源ID
     */
    @ApiModelProperty("资源ID")
    private Long resourceId;

    /**
     * 资源类型
     */
    @ApiModelProperty("资源类型")
    private String resourceType;

    /**
     * 资源名称
     */
    @ApiModelProperty("资源名称")
    private String resourceName;

    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String fileType;

    /**
     * 文件大小(字节)
     */
    @ApiModelProperty("文件大小(字节)")
    private Long fileSize;

    /**
     * 资源路径
     */
    @ApiModelProperty("资源路径")
    private String resourcePath;

    /**
     * 资源库ID
     */
    @ApiModelProperty("资源库ID")
    private Long resourceLibraryId;

    /**
     * 资源库名称
     */
    @ApiModelProperty("资源库名称")
    private String resourceLibraryName;

    /**
     * 收藏时间
     */
    @ApiModelProperty("收藏时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date favoriteTime;

    /**
     * 状态
     */
    @ApiModelProperty("状态")
    private String status;
}




















































