package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionTrueFalse;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 判断题答案Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionTrueFalseMapper extends BaseMapper<AirpQuestionTrueFalse> {
    
    /**
     * 根据题目ID查询判断题答案
     * 
     * @param questionId 题目ID
     * @return 判断题答案
     */
    AirpQuestionTrueFalse selectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * 根据题目ID删除判断题答案
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);
}








































































