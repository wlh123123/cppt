package com.airp.mapper;

import com.airp.model.entity.resource.AirpAiSearchMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI检索对话消息Mapper接口
 * 
 * @author airp
 * @since 2025-10-22
 */
@Mapper
public interface AirpAiSearchMessageMapper {
    
    /**
     * 查询AI检索对话消息列表
     * 
     * @param message AI检索对话消息
     * @return AI检索对话消息集合
     */
    List<AirpAiSearchMessage> selectAirpAiSearchMessageList(AirpAiSearchMessage message);
    
    /**
     * 根据对话ID查询消息列表
     * 
     * @param conversationId 对话ID
     * @return 消息列表
     */
    List<AirpAiSearchMessage> selectMessagesByConversationId(@Param("conversationId") Long conversationId);
    
    /**
     * 新增AI检索对话消息
     * 
     * @param message AI检索对话消息
     * @return 结果
     */
    int insertAirpAiSearchMessage(AirpAiSearchMessage message);
    
    /**
     * 修改AI检索对话消息
     * 
     * @param message AI检索对话消息
     * @return 结果
     */
    int updateAirpAiSearchMessage(AirpAiSearchMessage message);
    
    /**
     * 删除AI检索对话消息
     * 
     * @param messageId 消息ID
     * @return 结果
     */
    int deleteAirpAiSearchMessageById(Long messageId);
    
    /**
     * 批量删除AI检索对话消息
     * 
     * @param messageIds 需要删除的数据ID
     * @return 结果
     */
    int deleteAirpAiSearchMessageByIds(Long[] messageIds);
}



