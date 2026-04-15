package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程分类视图对象
 * 
 * @author airp
 */
@ApiModel("课程分类视图对象")
@Data
public class CourseCategoryVO {
    
    /** 分类ID */
    @ApiModelProperty("分类ID")
    private String id;
    
    /** 分类名称 */
    @ApiModelProperty("分类名称")
    private String name;
    
    /** 分类编码 */
    @ApiModelProperty("分类编码")
    private String code;
    
    /** 父级分类ID */
    @ApiModelProperty("父级分类ID")
    private String parentId;
    
    /** 分类级别：1-学院，2-专业，3-课程 */
    @ApiModelProperty("分类级别：1-学院，2-专业，3-课程")
    private Integer level;
    
    /** 排序 */
    @ApiModelProperty("排序")
    private Integer sort;
    
    /** 子分类列表 */
    @ApiModelProperty("子分类列表")
    private List<CourseCategoryVO> children;
}