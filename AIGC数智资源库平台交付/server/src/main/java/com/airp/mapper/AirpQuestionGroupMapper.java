package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 题目分组Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionGroupMapper extends BaseMapper<AirpQuestionGroup> {
    
    /**
     * 查询所有分组
     * 
     * @return 分组集合
     */
    List<AirpQuestionGroup> selectAllGroups();
}









































































