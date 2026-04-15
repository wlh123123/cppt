package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.airp.model.dto.response.common.UserInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 资源项目VO（混合列表：文件夹+文件）
 * 用于资源中心主界面，同时支持文件夹和文件的展示
 * 
 * @author airp
 */
@ApiModel("资源项目VO")
@Data
public class ResourceItemVO extends BaseResponseVO {

    /**
     * 项目类型（folder=文件夹, file=文件）
     */
    @ApiModelProperty("项目类型（folder=文件夹, file=文件）")
    private String itemType;

    /**
     * 项目ID（文件夹ID或资源ID）
     */
    @ApiModelProperty("项目ID（文件夹ID或资源ID）")
    private Long itemId;

    /**
     * 项目名称
     */
    @ApiModelProperty("项目名称")
    private String itemName;

    /**
     * 父文件夹ID
     */
    @ApiModelProperty("父文件夹ID")
    private Long parentId;

    /**
     * 项目路径
     */
    @ApiModelProperty("项目路径")
    private String itemPath;

    /**
     * 项目层级
     */
    @ApiModelProperty("项目层级")
    private Integer itemLevel;

    /**
     * 资源库ID
     */
    @ApiModelProperty("资源库ID")
    private Long resourceLibraryId;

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
     * 文件类型（仅文件有值）
     */
    @ApiModelProperty("文件类型（仅文件有值）")
    private String fileType;

    /**
     * 文件大小(字节)（仅文件有值）
     */
    @ApiModelProperty("文件大小(字节)（仅文件有值）")
    private Long fileSize;

    /**
     * 原始文件名（仅文件有值）
     */
    @ApiModelProperty("原始文件名（仅文件有值）")
    private String originalFileName;

    /**
     * 审核状态（0待审核 1审核通过 2审核拒绝）（仅文件有值）
     */
    @ApiModelProperty("审核状态（0待审核 1审核通过 2审核拒绝）（仅文件有值）")
    private String auditStatus;

    /**
     * 审核人（仅文件有值）
     */
    @ApiModelProperty("审核人（仅文件有值）")
    private UserInfoVO auditBy;

    /**
     * 审核时间（仅文件有值）
     */
    @ApiModelProperty("审核时间（仅文件有值）")
    private String auditTime;

    /**
     * 审核备注（仅文件有值）
     */
    @ApiModelProperty("审核备注（仅文件有值）")
    private String auditRemark;

    /**
     * 是否收藏（0否 1是）（仅文件有值）
     */
    @ApiModelProperty("是否收藏（0否 1是）（仅文件有值）")
    private String isFavorite;

    /**
     * 下载次数（仅文件有值）
     */
    @ApiModelProperty("下载次数（仅文件有值）")
    private Long downloadCount;

    /**
     * 查看次数（仅文件有值）
     */
    @ApiModelProperty("查看次数（仅文件有值）")
    private Long viewCount;

    /**
     * 标签名称（逗号分隔）（仅文件有值）
     */
    @ApiModelProperty("标签名称（逗号分隔）（仅文件有值）")
    private String tagNames;
}

