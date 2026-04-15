package com.airp.service.biz.resource;

import com.airp.mapper.AirpAiSearchConversationMapper;
import com.airp.mapper.AirpAiSearchMessageMapper;
import com.airp.mapper.AirpAiSearchDocumentMapper;
import com.airp.mapper.AirpResourceMapper;
import com.airp.model.entity.resource.AirpAiSearchConversation;
import com.airp.model.entity.resource.AirpAiSearchMessage;
import com.airp.model.entity.resource.AirpAiSearchDocument;
import com.airp.common.utils.SecurityUtils;
import com.airp.service.agent.AgentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 资源AI检索服务类
 * 
 * @author airp
 * @since 2025-10-22
 */
@Service
public class AirpResourceAISearchService {
    
    private static final Logger log = LoggerFactory.getLogger(AirpResourceAISearchService.class);
    
    @Autowired
    private AirpAiSearchConversationMapper conversationMapper;
    
    @Autowired
    private AirpAiSearchMessageMapper messageMapper;
    
    @Autowired
    private AirpAiSearchDocumentMapper documentMapper;
    
    @Autowired
    private AirpResourceMapper resourceMapper;
    
    @Autowired
    private AgentService agentService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 用于解析文档信息的正则表达式（支持多行匹配）
    private static final Pattern DOCUMENT_PATTERN = Pattern.compile(
        "(\\d+)\\.文档名称:\\s*([^\\n⭐]+)\\s*" +
        "⭐存储路径:\\s*([^\\n⭐]+)\\s*" +
        "⭐匹配度:\\s*([^\\n⭐]+)\\s*" +
        "⭐匹配关键词:\\s*([^\\n]+?)(?=\\n\\d+\\.|$)",
        Pattern.MULTILINE | Pattern.DOTALL
    );
    
    /**
     * 处理聊天消息
     */
    @Transactional
    public ChatResult processChatMessage(String question, Long conversationId, Boolean deepThinking) {
        try {
            // 从SecurityUtils获取用户信息
            Long userId = SecurityUtils.getUserId();
            String userName = SecurityUtils.getUsername();
            
            // 1. 保存用户消息
            AirpAiSearchMessage userMessage = new AirpAiSearchMessage();
            userMessage.setConversationId(conversationId);
            userMessage.setMessageType("user");
            userMessage.setContent(question);
            userMessage.setCreateBy(userId.toString());
            userMessage.setCreateUser(userName);
            userMessage.setCreateTime(new Date());
            userMessage.setUpdateBy(userId.toString());
            userMessage.setUpdateUser(userName);
            userMessage.setUpdateTime(new Date());
            
            messageMapper.insertAirpAiSearchMessage(userMessage);
            
            // 2. 调用AgentService的资料检索接口
            List<Map<String, Object>> searchResults = agentService.searchMaterial(question);
            
            // 3. 解析返回结果，提取content和文档信息
            String content = "";
            List<AirpAiSearchDocument> documents = new ArrayList<>();
            List<String> knowledgeBaseIds = new ArrayList<>();
            
            if (searchResults != null && !searchResults.isEmpty()) {
                // 从choices中提取message内容
                for (Map<String, Object> choice : searchResults) {
                    Object messageObj = choice.get("message");
                    if (messageObj instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> message = (Map<String, Object>) messageObj;
                        Object contentObj = message.get("content");
                        if (contentObj != null) {
                            content = contentObj.toString();
                        }
                    }
                }
                
                // 解析content中的文档信息
                if (content != null && !content.isEmpty()) {
                    documents = parseDocumentsFromContent(content);
                    // 从文档中提取knowledgeBaseIds
                    for (AirpAiSearchDocument doc : documents) {
                        if (doc.getKnowledgeBaseId() != null && !knowledgeBaseIds.contains(doc.getKnowledgeBaseId())) {
                            knowledgeBaseIds.add(doc.getKnowledgeBaseId());
                        }
                    }
                }
            }
            
            // 4. 保存AI回复消息
            AirpAiSearchMessage aiMessage = new AirpAiSearchMessage();
            aiMessage.setConversationId(conversationId);
            aiMessage.setMessageType("ai");
            aiMessage.setContent(content);
            aiMessage.setKnowledgeBaseIds(objectMapper.writeValueAsString(knowledgeBaseIds));
            aiMessage.setCreateBy(userId.toString());
            aiMessage.setCreateUser(userName);
            aiMessage.setCreateTime(new Date());
            aiMessage.setUpdateBy(userId.toString());
            aiMessage.setUpdateUser(userName);
            aiMessage.setUpdateTime(new Date());
            
            messageMapper.insertAirpAiSearchMessage(aiMessage);
            
            // 5. 保存文档结果
            for (AirpAiSearchDocument document : documents) {
                document.setMessageId(aiMessage.getMessageId());
                document.setCreateBy(userId.toString());
                document.setCreateUser(userName);
                document.setCreateTime(new Date());
                document.setUpdateBy(userId.toString());
                document.setUpdateUser(userName);
                document.setUpdateTime(new Date());
                
                // 通过knowledge_base_id查找resource_id
                if (document.getKnowledgeBaseId() != null) {
                    Long resourceId = documentMapper.selectResourceIdByKnowledgeBaseId(document.getKnowledgeBaseId());
                    document.setResourceId(resourceId);
                }
                
                documentMapper.insertAirpAiSearchDocument(document);
            }
            
            // 6. 返回结果
            ChatResult result = new ChatResult();
            result.setMessageId(aiMessage.getMessageId());
            result.setConversationId(conversationId);
            result.setContent(content);
            result.setDocuments(documents);
            
            return result;
            
        } catch (Exception e) {
            log.error("处理聊天消息失败", e);
            throw new RuntimeException("AI检索处理失败", e);
        }
    }
    
    /**
     * 创建对话
     */
    public Long createConversation(String title) {
        // 从SecurityUtils获取用户信息
        Long userId = SecurityUtils.getUserId();
        String userName = SecurityUtils.getUsername();
        
        AirpAiSearchConversation conversation = new AirpAiSearchConversation();
        conversation.setConversationTitle(title);
        conversation.setCreateBy(userId.toString());
        conversation.setCreateUser(userName);
        conversation.setCreateTime(new Date());
        conversation.setUpdateBy(userId.toString());
        conversation.setUpdateUser(userName);
        conversation.setUpdateTime(new Date());
        conversation.setDelFlag("0");
        
        conversationMapper.insertAirpAiSearchConversation(conversation);
        return conversation.getConversationId();
    }
    
    /**
     * 获取用户对话列表
     */
    public List<AirpAiSearchConversation> getUserConversations() {
        // 从SecurityUtils获取用户信息
        String userId = SecurityUtils.getUserId().toString();
        return conversationMapper.selectConversationsByCreateBy(userId);
    }
    
    /**
     * 获取对话消息列表
     */
    public List<AirpAiSearchMessage> getConversationMessages(Long conversationId) {
        List<AirpAiSearchMessage> messages = messageMapper.selectMessagesByConversationId(conversationId);
        
        // 为每个消息加载关联的文档
        for (AirpAiSearchMessage message : messages) {
            List<AirpAiSearchDocument> documents = documentMapper.selectDocumentsByMessageId(message.getMessageId());
            message.setDocuments(documents);
        }
        
        return messages;
    }
    
    /**
     * 删除对话
     */
    @Transactional
    public void deleteConversation(Long conversationId) {
        // 删除对话（逻辑删除）
        AirpAiSearchConversation conversation = new AirpAiSearchConversation();
        conversation.setConversationId(conversationId);
        conversation.setDelFlag("1");
        conversation.setUpdateBy(SecurityUtils.getUserId().toString());
        conversation.setUpdateUser(SecurityUtils.getUserId().toString());
        conversation.setUpdateTime(new Date());
        
        conversationMapper.updateAirpAiSearchConversation(conversation);
    }
    
    /**
     * 从AI返回的content中解析文档信息
     * 
     * @param content AI返回的内容文本
     * @return 文档信息列表
     */
    private List<AirpAiSearchDocument> parseDocumentsFromContent(String content) {
        List<AirpAiSearchDocument> documents = new ArrayList<>();
        
        if (content == null || content.isEmpty()) {
            return documents;
        }
        
        try {
            // 使用正则表达式匹配文档信息
            Matcher matcher = DOCUMENT_PATTERN.matcher(content);
            while (matcher.find()) {
                AirpAiSearchDocument document = new AirpAiSearchDocument();
                
                // 文档名称
                String documentName = matcher.group(2).trim();
                document.setDocumentName(documentName);
                
                // 存储路径
                String storagePath = matcher.group(3).trim();
                document.setStoragePath(storagePath);
                
                // 匹配度
                String matchScore = matcher.group(4).trim();
                document.setMatchScore(matchScore);
                
                // 匹配关键词
                String matchKeywordsStr = matcher.group(5).trim();
                List<String> matchKeywords = Arrays.asList(matchKeywordsStr.split(",\\s*"));
                document.setMatchKeywords(objectMapper.writeValueAsString(matchKeywords));
                
                // 尝试从存储路径或其他信息中提取knowledgeBaseId
                // 这里可能需要根据实际返回格式调整
                // 暂时设置为null，后续可能需要从其他地方获取
                document.setKnowledgeBaseId(null);
                
                documents.add(document);
            }
            
            // 如果正则匹配失败，尝试其他解析方式
            if (documents.isEmpty()) {
                log.warn("无法从content中解析文档信息，content: {}", content);
            }
            
        } catch (Exception e) {
            log.error("解析文档信息失败", e);
        }
        
        return documents;
    }
    
    /**
     * 聊天结果类
     */
    public static class ChatResult {
        private Long messageId;
        private Long conversationId;
        private String content;
        private List<AirpAiSearchDocument> documents;
        
        // getters and setters
        public Long getMessageId() { return messageId; }
        public void setMessageId(Long messageId) { this.messageId = messageId; }
        
        public Long getConversationId() { return conversationId; }
        public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
        
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        
        public List<AirpAiSearchDocument> getDocuments() { return documents; }
        public void setDocuments(List<AirpAiSearchDocument> documents) { this.documents = documents; }
    }
}
