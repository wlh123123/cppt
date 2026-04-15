package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionEssayStandard;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 问答题评分标准Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionEssayStandardMapper extends BaseMapper<AirpQuestionEssayStandard> {
    
    /**
     * 根据题目ID查询评分标准列表
     * 
     * @param questionId 题目ID
     * @return 评分标准列表
     */
    List<AirpQuestionEssayStandard> selectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * 批量新增评分标准
     * 
     * @param standards 评分标准列表
     * @return 结果
     */
    int batchInsert(@Param("standards") List<AirpQuestionEssayStandard> standards);
    
    /**
     * 根据题目ID删除所有评分标准
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);
}








































































