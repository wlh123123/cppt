package com.airp.service.biz.system;

import com.airp.mapper.AirpActivityLogMapper;
import com.airp.model.entity.AirpActivityLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * ActivityLogServiceImpl
 * 
 * <p>行为日志服务实现，负责异步记录系统关键行为流水。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    @Autowired
    private AirpActivityLogMapper activityLogMapper;

    /**
     * 异步记录行为日志。
     *
     * @param log 行为日志实体，为 null 时将被忽略
     */
    @Override
    @Async
    public void logAsync(AirpActivityLog log) {
        // 异步落库行为日志；入参判空，防止NPE
        if (log == null) {
            return;
        }
        activityLogMapper.insert(log);
    }
}

















