package com.airp.model.dto.response.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 操作结果响应DTO
 *
 * @author airp
 */
@ApiModel("操作结果响应DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperationResultVO {

    /** 成功操作的记录数量 */
    @ApiModelProperty("成功操作的记录数量")
    private Integer successCount;
}











