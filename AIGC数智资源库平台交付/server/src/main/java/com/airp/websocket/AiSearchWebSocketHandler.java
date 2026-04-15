package com.airp.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.airp.model.entity.resource.AirpAiSearchMessage;
import com.airp.service.biz.resource.AirpResourceAISearchService;
import com.airp.common.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI检索WebSocket处理器
 * 
 * @author airp
 * @since 2025-10-22
 */
@Component
public class AiSearchWebSocketHandler implements WebSocketHandler {
    
    private static final Logger log = LoggerFactory.getLogger(AiSearchWebSocketHandler.class);
    
    @Autowired
    private AirpResourceAISearchService airpResourceAISearchService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 存储用户会话
    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = getUserIdFromSession(session);
        userSessions.put(userId, session);
        log.info("AI检索WebSocket连接建立，用户ID: {}", userId);
        
        // 发送连接成功消息
        sendMessage(session, createMessage("system", "连接成功，可以开始AI检索对话"));
    }
    
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        if (message instanceof TextMessage) {
            String payload = ((TextMessage) message).getPayload();
            log.info("收到AI检索消息: {}", payload);
            
            try {
                // 解析消息
                Map<String, Object> messageData = objectMapper.readValue(payload, Map.class);
                String type = (String) messageData.get("type");
                
                if ("chat".equals(type)) {
                    handleChatMessage(session, messageData);
                } else if ("create_conversation".equals(type)) {
                    handleCreateConversation(session, messageData);
                } else if ("load_conversation".equals(type)) {
                    handleLoadConversation(session, messageData);
                }
                
            } catch (Exception e) {
                log.error("处理WebSocket消息失败", e);
                sendMessage(session, createMessage("error", "消息处理失败: " + e.getMessage()));
            }
        }
    }
    
    /**
     * 处理聊天消息
     */
    private void handleChatMessage(WebSocketSession session, Map<String, Object> messageData) {
        String userId = getUserIdFromSession(session);
        String question = (String) messageData.get("question");
        Long conversationId = messageData.get("conversationId") != null ? 
            Long.valueOf(messageData.get("conversationId").toString()) : null;
        Boolean deepThinking = (Boolean) messageData.getOrDefault("deepThinking", false);
        
        try {
            // 发送处理中状态
            sendMessage(session, createMessage("processing", "正在处理您的问题..."));
            
            // 调用AI检索服务
            AirpResourceAISearchService.ChatResult result = airpResourceAISearchService.processChatMessage(
                question, conversationId, deepThinking);
            
            // 发送AI回复
            Map<String, Object> aiResponse = createMessage("ai_response", result.getContent());
            aiResponse.put("messageId", result.getMessageId());
            aiResponse.put("conversationId", result.getConversationId());
            aiResponse.put("documents", result.getDocuments());
            
            sendMessage(session, aiResponse);
            
        } catch (Exception e) {
            log.error("处理聊天消息失败", e);
            sendMessage(session, createMessage("error", "AI检索失败: " + e.getMessage()));
        }
    }
    
    /**
     * 处理创建对话
     */
    private void handleCreateConversation(WebSocketSession session, Map<String, Object> messageData) {
        String userId = getUserIdFromSession(session);
        String title = (String) messageData.getOrDefault("title", "新对话");
        
        try {
            Long conversationId = airpResourceAISearchService.createConversation(title);
            Map<String, Object> response = createMessage("conversation_created", "对话创建成功");
            response.put("conversationId", conversationId);
            sendMessage(session, response);
            
        } catch (Exception e) {
            log.error("创建对话失败", e);
            sendMessage(session, createMessage("error", "创建对话失败: " + e.getMessage()));
        }
    }
    
    /**
     * 处理加载对话
     */
    private void handleLoadConversation(WebSocketSession session, Map<String, Object> messageData) {
        String userId = getUserIdFromSession(session);
        Long conversationId = Long.valueOf(messageData.get("conversationId").toString());
        
        try {
            List<AirpAiSearchMessage> messages = airpResourceAISearchService.getConversationMessages(conversationId);
            Map<String, Object> response = createMessage("conversation_loaded", "对话加载成功");
            response.put("messages", messages);
            sendMessage(session, response);
            
        } catch (Exception e) {
            log.error("加载对话失败", e);
            sendMessage(session, createMessage("error", "加载对话失败: " + e.getMessage()));
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket传输错误", exception);
        String userId = getUserIdFromSession(session);
        userSessions.remove(userId);
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        String userId = getUserIdFromSession(session);
        userSessions.remove(userId);
        log.info("AI检索WebSocket连接关闭，用户ID: {}", userId);
    }
    
    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
    
    /**
     * 从会话中获取用户ID
     */
    private String getUserIdFromSession(WebSocketSession session) {
        try {
            return SecurityUtils.getUserId().toString();
        } catch (Exception e) {
            return "anonymous";
        }
    }
    
    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, Map<String, Object> message) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(jsonMessage));
        } catch (IOException e) {
            log.error("发送WebSocket消息失败", e);
        }
    }
    
    /**
     * 创建消息对象
     */
    private Map<String, Object> createMessage(String type, String content) {
        Map<String, Object> message = new ConcurrentHashMap<>();
        message.put("type", type);
        message.put("content", content);
        message.put("timestamp", System.currentTimeMillis());
        return message;
    }
}
