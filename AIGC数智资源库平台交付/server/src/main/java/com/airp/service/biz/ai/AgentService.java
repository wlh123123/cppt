package com.airp.service.biz.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Agent服务接口调用类
 * 
 * @author airp
 * @since 2025-10-22
 */
@Service("aiAgentService")
public class AgentService {
    
    private static final Logger log = LoggerFactory.getLogger(AgentService.class);
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${agent.service.url:http://localhost:8080}")
    private String agentServiceUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 调用AgentController的资料检索接口
     */
    public SearchResponse searchResources(SearchRequest request) {
        try {
            String url = agentServiceUrl + "/api/agent/search";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<SearchRequest> entity = new HttpEntity<>(request, headers);
            
            log.info("调用Agent接口: {}", url);
            log.info("请求参数: {}", objectMapper.writeValueAsString(request));
            
            ResponseEntity<SearchResponse> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, SearchResponse.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                log.info("Agent接口调用成功");
                return response.getBody();
            } else {
                log.error("Agent接口调用失败，状态码: {}", response.getStatusCode());
                throw new RuntimeException("Agent接口调用失败");
            }
            
        } catch (Exception e) {
            log.error("调用Agent接口异常", e);
            throw new RuntimeException("调用Agent接口失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 搜索请求类
     */
    public static class SearchRequest {
        private String question;
        private Boolean deepThinking;
        
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        
        public Boolean getDeepThinking() { return deepThinking; }
        public void setDeepThinking(Boolean deepThinking) { this.deepThinking = deepThinking; }
    }
    
    /**
     * 搜索响应类
     */
    public static class SearchResponse {
        private String content;
        private List<String> knowledgeBaseIds;
        private List<DocumentInfo> documents;
        
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        
        public List<String> getKnowledgeBaseIds() { return knowledgeBaseIds; }
        public void setKnowledgeBaseIds(List<String> knowledgeBaseIds) { this.knowledgeBaseIds = knowledgeBaseIds; }
        
        public List<DocumentInfo> getDocuments() { return documents; }
        public void setDocuments(List<DocumentInfo> documents) { this.documents = documents; }
    }
    
    /**
     * 文档信息类
     */
    public static class DocumentInfo {
        private String knowledgeBaseId;
        private String documentName;
        private String storagePath;
        private String matchScore;
        private List<String> matchKeywords;
        
        public String getKnowledgeBaseId() { return knowledgeBaseId; }
        public void setKnowledgeBaseId(String knowledgeBaseId) { this.knowledgeBaseId = knowledgeBaseId; }
        
        public String getDocumentName() { return documentName; }
        public void setDocumentName(String documentName) { this.documentName = documentName; }
        
        public String getStoragePath() { return storagePath; }
        public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
        
        public String getMatchScore() { return matchScore; }
        public void setMatchScore(String matchScore) { this.matchScore = matchScore; }
        
        public List<String> getMatchKeywords() { return matchKeywords; }
        public void setMatchKeywords(List<String> matchKeywords) { this.matchKeywords = matchKeywords; }
    }
}
