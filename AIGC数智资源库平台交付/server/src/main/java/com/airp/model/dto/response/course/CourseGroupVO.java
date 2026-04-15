package com.airp.model.dto.response.course;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程分组VO
 *
 * @author airp
 * @date 2025-11-15
 */
@ApiModel("课程分组VO")
@Data
public class CourseGroupVO extends BaseResponseVO {

    /** 分组ID */
    @ApiModelProperty("分组ID")
    private Long groupId;

    /** 分组名称 */
    @ApiModelProperty("分组名称")
    private String groupName;

    /** 父分组ID */
    @ApiModelProperty("父分组ID")
    private Long parentId;

    /** 课程类型：course=普通课程，micro_course=微课 */
    @ApiModelProperty("课程类型：0=普通课程，1=微课")
    private String courseType;

    /** 排序 */
    @ApiModelProperty("排序")
    private Integer sortOrder;

    /** 子节点列表 */
    @ApiModelProperty("子节点列表")
    private List<CourseGroupVO> children;
}




































