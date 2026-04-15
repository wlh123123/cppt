package com.airp.model.entity.resource;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * AI检索对话消息实体类
 * 
 * @author airp
 * @since 2025-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AirpAiSearchMessage {
    
    /** 消息ID */
    private Long messageId;
    
    /** 对话ID */
    private Long conversationId;
    
    /** 消息类型（user-用户消息，ai-AI回复） */
    private String messageType;
    
    /** 消息内容 */
    private String content;
    
    /** 关联的知识库ID列表（JSON数组） */
    private String knowledgeBaseIds;
    
    /** 创建者 */
    private String createBy;
    
    /** 创建用户 */
    private String createUser;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    
    /** 更新者 */
    private String updateBy;
    
    /** 更新用户 */
    private String updateUser;
    
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    
    /** 关联的文档列表（非数据库字段） */
    private List<AirpAiSearchDocument> documents;
}



