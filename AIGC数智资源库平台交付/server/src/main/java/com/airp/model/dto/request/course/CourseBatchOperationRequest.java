package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量课程操作请求
 *
 * <p>统一支持：发布 / 取消发布 / 收藏 / 取消收藏</p>
 */
@Data
@ApiModel("批量课程操作请求")
public class CourseBatchOperationRequest {

    @ApiModelProperty(value = "操作类型：publish | unpublish | favorite_add | favorite_cancel", required = true)
    @NotNull(message = "action 不能为空")
    private String action;

    @ApiModelProperty(value = "课程ID列表", required = true)
    @NotEmpty(message = "courseIds 不能为空")
    private List<Long> courseIds;
}


