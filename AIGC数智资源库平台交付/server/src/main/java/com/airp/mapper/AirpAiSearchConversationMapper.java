package com.airp.mapper;

import com.airp.model.entity.resource.AirpAiSearchConversation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI检索对话历史Mapper接口
 * 
 * @author airp
 * @since 2025-10-22
 */
@Mapper
public interface AirpAiSearchConversationMapper {
    
    /**
     * 查询AI检索对话历史列表
     * 
     * @param conversation AI检索对话历史
     * @return AI检索对话历史集合
     */
    List<AirpAiSearchConversation> selectAirpAiSearchConversationList(AirpAiSearchConversation conversation);
    
    /**
     * 新增AI检索对话历史
     * 
     * @param conversation AI检索对话历史
     * @return 结果
     */
    int insertAirpAiSearchConversation(AirpAiSearchConversation conversation);
    
    /**
     * 修改AI检索对话历史
     * 
     * @param conversation AI检索对话历史
     * @return 结果
     */
    int updateAirpAiSearchConversation(AirpAiSearchConversation conversation);
    
    /**
     * 删除AI检索对话历史
     * 
     * @param conversationId 对话ID
     * @return 结果
     */
    int deleteAirpAiSearchConversationById(Long conversationId);
    
    /**
     * 批量删除AI检索对话历史
     * 
     * @param conversationIds 需要删除的数据ID
     * @return 结果
     */
    int deleteAirpAiSearchConversationByIds(Long[] conversationIds);
    
    /**
     * 根据创建者查询对话列表
     * 
     * @param createBy 创建者
     * @return 对话列表
     */
    List<AirpAiSearchConversation> selectConversationsByCreateBy(@Param("createBy") String createBy);
}



