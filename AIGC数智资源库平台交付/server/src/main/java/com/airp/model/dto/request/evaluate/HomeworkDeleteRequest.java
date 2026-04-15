package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 作业批量删除请求
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("作业批量删除请求")
@Data
public class HomeworkDeleteRequest {

    /**
     * 作业ID列表
     */
    @ApiModelProperty("作业ID列表")
    private List<Long> homeworkIds;
}


















