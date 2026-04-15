package com.airp.model.dto.response.course;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程目录树形结构响应
 * 
 * @author airp
 * @date 2025-01-18
 */
@ApiModel("课程目录树形结构响应")
@Data
public class CourseCatalogTreeResponseVO extends BaseResponseVO {

    /** 目录ID */
    @ApiModelProperty("目录ID")
    private Long id;

    /** 课程ID */
    @ApiModelProperty("课程ID")
    private Long courseId;

    /** 父目录ID */
    @ApiModelProperty("父目录ID")
    private Long parentId;

    /** 目录名称 */
    @ApiModelProperty("目录名称")
    private String name;

    /** 排序 */
    @ApiModelProperty("排序")
    private Integer sortOrder;

    /** 状态 */
    @ApiModelProperty("状态")
    private String status;

    /** 子目录 */
    @ApiModelProperty("子目录")
    private List<CourseCatalogTreeResponseVO> children;

    /** 是否展开 */
    @ApiModelProperty("是否展开")
    private Boolean expanded;

    /** 是否叶子节点 */
    @ApiModelProperty("是否叶子节点")
    private Boolean leaf;
}