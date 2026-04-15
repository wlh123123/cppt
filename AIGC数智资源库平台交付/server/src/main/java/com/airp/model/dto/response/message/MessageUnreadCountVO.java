package com.airp.model.dto.response.message;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * MessageUnreadCountVO
 *
 * <p>用户未读消息数量 VO。</p>
 */
@ApiModel("用户未读消息数量")
@Data
public class MessageUnreadCountVO extends BaseResponseVO {

    @ApiModelProperty("未读消息数量")
    private Long unreadCount;
}










































