package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionEssayAnswer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 问答题参考答案Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionEssayAnswerMapper extends BaseMapper<AirpQuestionEssayAnswer> {
    
    /**
     * 根据题目ID查询参考答案
     * 
     * @param questionId 题目ID
     * @return 参考答案
     */
    AirpQuestionEssayAnswer selectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * 根据题目ID删除参考答案
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);
}








































































