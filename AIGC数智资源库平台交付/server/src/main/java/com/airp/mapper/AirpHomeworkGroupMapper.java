package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpHomeworkGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 作业分组Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpHomeworkGroupMapper extends BaseMapper<AirpHomeworkGroup> {
    
    /**
     * 查询所有分组
     * 
     * @return 分组集合
     */
    List<AirpHomeworkGroup> selectAllGroups();
}









































































