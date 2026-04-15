package com.airp.mapper;

import com.airp.model.entity.AirpActivityLog;
import java.util.List;
import java.util.Map;

public interface AirpActivityLogMapper {
    int insert(AirpActivityLog log);
    List<Map<String, Object>> selectRecent(Map<String, Object> params);
}










































