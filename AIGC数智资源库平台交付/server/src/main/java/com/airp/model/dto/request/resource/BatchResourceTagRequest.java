package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 批量资源关联标签请求DTO
 * 支持多个资源批量关联标签
 * 
 * @author airp
 * @since 2025/10/19
 */
@ApiModel("批量资源关联标签请求")
@Data
public class BatchResourceTagRequest {

    /**
     * 资源ID列表（支持批量）
     */
    @ApiModelProperty("资源ID列表（支持批量）")
    @NotEmpty(message = "资源ID列表不能为空")
    private List<Long> resourceIds;

    /**
     * 标签ID列表
     *
     * <p>说明：</p>
     * <ul>
     *   <li>追加模式（append）：为空表示不追加任何标签</li>
     *   <li>覆盖模式（overwrite）：允许为空，表示清空该资源下所有标签</li>
     * </ul>
     */
    @ApiModelProperty("标签ID列表（append 时为空表示不追加，overwrite 时为空表示清空标签）")
    private List<Long> tagIds;

    /**
     * 操作类型：append-追加, overwrite-覆盖
     */
    @ApiModelProperty("操作类型：append-追加, overwrite-覆盖")
    @NotNull(message = "操作类型不能为空")
    @Pattern(regexp = "append|overwrite", message = "操作类型只能是append或overwrite")
    @Size(max = 20, message = "操作类型长度不能超过20个字符")
    private String action;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
}











