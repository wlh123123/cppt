package com.airp.model.entity.resource;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * AI检索文档结果实体类
 * 
 * @author airp
 * @since 2025-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AirpAiSearchDocument {
    
    /** 文档ID */
    private Long documentId;
    
    /** 消息ID */
    private Long messageId;
    
    /** 关联的资源ID（通过knowledge_base_id查找） */
    private Long resourceId;
    
    /** 知识库ID */
    private String knowledgeBaseId;
    
    /** 文档名称 */
    private String documentName;
    
    /** 存储路径 */
    private String storagePath;
    
    /** 匹配度（高、中、低） */
    private String matchScore;
    
    /** 匹配关键词（JSON数组） */
    private String matchKeywords;
    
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
    
    /** 匹配关键词列表（非数据库字段，从matchKeywords解析） */
    private List<String> matchKeywordsList;
    
    /** 关联的资源信息（非数据库字段） */
    private AirpResource resource;
}



