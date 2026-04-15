package com.airp.controller.resource;

import com.airp.common.annotation.LogRecord;
import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.entity.resource.AirpAiSearchConversation;
import com.airp.model.entity.resource.AirpAiSearchMessage;
import com.airp.service.biz.resource.AirpResourceAISearchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 资源AI检索Controller
 * 
 * @author airp
 * @since 2025-10-22
 */
@Api(tags = "资源AI检索")
@RestController
@RequestMapping("/api/resource/ai-search")
public class AirpResourceAISearchController {
    
    private static final Logger log = LoggerFactory.getLogger(AirpResourceAISearchController.class);
    
    @Autowired
    private AirpResourceAISearchService airpResourceAISearchService;
    
    /**
     * 获取用户对话列表
     */
    @ApiOperation("获取用户对话列表")
    @GetMapping("/conversations")
    public ApiResponse<List<AirpAiSearchConversation>> getConversations() {
        try {
            List<AirpAiSearchConversation> conversations = airpResourceAISearchService.getUserConversations();
            return ApiResponse.success(conversations, "获取对话列表成功");
        } catch (Exception e) {
            log.error("获取对话列表失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取对话列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建新对话
     */
    @ApiOperation("创建新对话")
    @PostMapping("/conversations")
    @LogRecord(value = "创建AI检索对话", logParams = true, logResult = true)
    public ApiResponse<Long> createConversation(@RequestBody @Valid CreateConversationRequest request) {
        try {
            Long conversationId = airpResourceAISearchService.createConversation(request.getTitle());
            return ApiResponse.success(conversationId, "创建对话成功");
        } catch (Exception e) {
            log.error("创建对话失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建对话失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取对话消息列表
     */
    @ApiOperation("获取对话消息列表")
    @GetMapping("/conversations/{conversationId}/messages")
    public ApiResponse<List<AirpAiSearchMessage>> getConversationMessages(
            @ApiParam("对话ID") @PathVariable @NotNull(message = "对话ID不能为空") Long conversationId) {
        try {
            List<AirpAiSearchMessage> messages = airpResourceAISearchService.getConversationMessages(conversationId);
            return ApiResponse.success(messages, "获取对话消息成功");
        } catch (Exception e) {
            log.error("获取对话消息失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取对话消息失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除对话
     */
    @ApiOperation("删除对话")
    @DeleteMapping("/conversations/{conversationId}")
    @LogRecord(value = "删除AI检索对话", logParams = true, logResult = true)
    public ApiResponse<Void> deleteConversation(
            @ApiParam("对话ID") @PathVariable @NotNull(message = "对话ID不能为空") Long conversationId) {
        try {
            airpResourceAISearchService.deleteConversation(conversationId);
            return ApiResponse.success("删除对话成功");
        } catch (Exception e) {
            log.error("删除对话失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除对话失败: " + e.getMessage());
        }
    }
    
    /**
     * 单次对话（HTTP接口）
     */
    @ApiOperation("单次对话")
    @PostMapping("/chat")
    @LogRecord(value = "AI检索单次对话", logParams = true, logResult = true)
    public ApiResponse<AirpResourceAISearchService.ChatResult> singleChat(@RequestBody @Valid ChatRequest request) {
        try {
            AirpResourceAISearchService.ChatResult result = airpResourceAISearchService.processChatMessage(
                request.getQuestion(), request.getConversationId(), request.getDeepThinking());
            return ApiResponse.success(result, "对话成功");
        } catch (Exception e) {
            log.error("单次对话失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "对话失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建对话请求类
     */
    public static class CreateConversationRequest {
        private String title;
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
    }
    
    /**
     * 聊天请求类
     */
    public static class ChatRequest {
        private String question;
        private Long conversationId;
        private Boolean deepThinking;
        
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        
        public Long getConversationId() { return conversationId; }
        public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
        
        public Boolean getDeepThinking() { return deepThinking; }
        public void setDeepThinking(Boolean deepThinking) { this.deepThinking = deepThinking; }
    }
}
