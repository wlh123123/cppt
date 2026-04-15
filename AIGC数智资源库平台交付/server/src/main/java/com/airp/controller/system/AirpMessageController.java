package com.airp.controller.system;

import com.airp.common.core.domain.ApiResponse;
import com.airp.model.dto.request.message.MessageOperationRequest;
import com.airp.model.dto.request.message.MessageQueryRequest;
import com.airp.model.dto.request.message.MessageSendRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.message.MessageListItemVO;
import com.airp.model.dto.response.message.MessageSendResponseVO;
import com.airp.model.dto.response.message.MessageUnreadCountVO;
import com.airp.service.message.MessageManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AirpMessageController
 *
 * <p>消息中心接口。</p>
 */
@Api(tags = "消息中心")
@RestController
@RequestMapping("/api/system/messages")
@RequiredArgsConstructor
public class AirpMessageController {

    private final MessageManageService messageManageService;

    @ApiOperation(value = "发送消息", notes = "系统或用户发送消息给多个接收者")
    @PostMapping
    public ApiResponse<MessageSendResponseVO> sendMessage(@RequestBody MessageSendRequest request) {
        MessageSendResponseVO response = messageManageService.sendMessage(request);
        return ApiResponse.success(response);
    }

    @ApiOperation(value = "查询用户消息列表", notes = "根据用户ID及已读状态查询消息列表（分页）")
    @GetMapping
    public ApiResponse<PageResult<MessageListItemVO>> listMessages(MessageQueryRequest request) {
        PageResult<MessageListItemVO> result = messageManageService.queryUserMessages(request);
        return ApiResponse.success(result);
    }

    @ApiOperation(value = "用户消息操作", notes = "批量设置已读/未读或删除消息")
    @PostMapping("/operations")
    public ApiResponse<String> operateMessages(@RequestBody MessageOperationRequest request) {
        messageManageService.handleUserOperation(request);
        return ApiResponse.success("操作成功");
    }

    @ApiOperation(value = "查询未读消息数量", notes = "获取当前用户未读消息的数量")
    @GetMapping("/unreadcount")
    public ApiResponse<MessageUnreadCountVO> getUnreadMessageCount() {
        MessageUnreadCountVO response = messageManageService.getUnreadMessageCount();
        return ApiResponse.success(response);
    }
}