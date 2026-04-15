package com.airp.mapper;

import com.airp.model.entity.message.AirpMessageTemplate;
import org.apache.ibatis.annotations.Param;

/**
 * AirpMessageTemplateMapper
 *
 * <p>消息模板表 Mapper。</p>
 */
public interface AirpMessageTemplateMapper {

    /**
     * 根据消息类型查询有效的消息模板。
     *
     * @param messageType 消息类型
     * @return 消息模板
     */
    AirpMessageTemplate selectByMessageType(@Param("messageType") String messageType);
}











































