package com.airp.mapper;

import com.airp.model.entity.resource.AirpAiSearchDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI检索文档结果Mapper接口
 * 
 * @author airp
 * @since 2025-10-22
 */
@Mapper
public interface AirpAiSearchDocumentMapper {
    
    /**
     * 查询AI检索文档结果列表
     * 
     * @param document AI检索文档结果
     * @return AI检索文档结果集合
     */
    List<AirpAiSearchDocument> selectAirpAiSearchDocumentList(AirpAiSearchDocument document);
    
    /**
     * 根据消息ID查询文档列表
     * 
     * @param messageId 消息ID
     * @return 文档列表
     */
    List<AirpAiSearchDocument> selectDocumentsByMessageId(@Param("messageId") Long messageId);
    
    /**
     * 根据知识库ID查询资源ID
     * 
     * @param knowledgeBaseId 知识库ID
     * @return 资源ID
     */
    Long selectResourceIdByKnowledgeBaseId(@Param("knowledgeBaseId") String knowledgeBaseId);
    
    /**
     * 新增AI检索文档结果
     * 
     * @param document AI检索文档结果
     * @return 结果
     */
    int insertAirpAiSearchDocument(AirpAiSearchDocument document);
    
    /**
     * 批量新增AI检索文档结果
     * 
     * @param documents 文档列表
     * @return 结果
     */
    int batchInsertAirpAiSearchDocument(@Param("documents") List<AirpAiSearchDocument> documents);
    
    /**
     * 修改AI检索文档结果
     * 
     * @param document AI检索文档结果
     * @return 结果
     */
    int updateAirpAiSearchDocument(AirpAiSearchDocument document);
    
    /**
     * 删除AI检索文档结果
     * 
     * @param documentId 文档ID
     * @return 结果
     */
    int deleteAirpAiSearchDocumentById(Long documentId);
    
    /**
     * 根据消息ID删除文档结果
     * 
     * @param messageId 消息ID
     * @return 结果
     */
    int deleteAirpAiSearchDocumentByMessageId(@Param("messageId") Long messageId);
}



