package com.airp.mapper;

import com.airp.model.entity.message.AirpMessage;

/**
 * AirpMessageMapper
 *
 * <p>消息表 Mapper。</p>
 */
public interface AirpMessageMapper {

    /**
     * 新增消息。
     *
     * @param message 消息实体
     * @return 影响行数
     */
    int insert(AirpMessage message);

    /**
     * 根据主键查询消息。
     *
     * @param messageId 消息ID
     * @return 消息实体
     */
    AirpMessage selectById(Long messageId);
}












































