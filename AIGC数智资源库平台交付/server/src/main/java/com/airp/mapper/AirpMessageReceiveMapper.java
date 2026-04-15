package com.airp.mapper;

import com.airp.model.entity.message.AirpMessageReceive;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AirpMessageReceiveMapper
 *
 * <p>消息接收记录 Mapper。</p>
 */
public interface AirpMessageReceiveMapper {

    /**
     * 批量新增消息接收记录。
     *
     * @param receiveList 接收记录列表
     * @return 影响行数
     */
    int insertBatch(@Param("list") List<AirpMessageReceive> receiveList);

    /**
     * 查询用户消息列表。
     *
     * @param receiverId 接收者ID
     * @param isRead     是否已读（可为空）
     * @return 消息接收记录列表（包含消息主体信息）
     */
    List<AirpMessageReceive> selectUserMessages(@Param("receiverId") String receiverId,
                                                @Param("isRead") Integer isRead);

    /**
     * 批量更新已读状态。
     *
     * @param receiverId 接收者ID
     * @param receiveIds 接收记录ID集合
     * @param isRead     已读状态
     * @return 影响行数
     */
    int updateReadStatus(@Param("receiveIds") List<Long> receiveIds,
                         @Param("isRead") Integer isRead);

    /**
     * 将当前用户的全部消息更新为指定读取状态。
     *
     * @param receiverId 接收者ID
     * @param isRead     已读状态
     * @return 影响行数
     */
    int updateReadStatusByReceiver(@Param("receiverId") String receiverId,
                                   @Param("isRead") Integer isRead);

    /**
     * 批量逻辑删除消息。
     *
     * @param receiverId 接收者ID
     * @param receiveIds 接收记录ID集合
     * @param delFlag    删除标志
     * @return 影响行数
     */
    int updateDeleteFlag(@Param("receiveIds") List<Long> receiveIds,
                         @Param("delFlag") String delFlag);

    /**
     * 对当前用户的全部消息执行逻辑删除或恢复。
     *
     * @param receiverId 接收者ID
     * @param delFlag    删除标志
     * @return 影响行数
     */
    int updateDeleteFlagByReceiver(@Param("receiverId") String receiverId,
                                   @Param("delFlag") String delFlag);

    /**
     * 统计用户未读消息数量。
     *
     * @param receiverId 接收者ID
     * @return 未读消息数量
     */
    long countUnreadMessages(@Param("receiverId") String receiverId);
}



