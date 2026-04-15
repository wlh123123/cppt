package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionFillBlankAnswer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 填空题空位答案Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionFillBlankAnswerMapper extends BaseMapper<AirpQuestionFillBlankAnswer> {
    
    /**
     * 根据空位ID查询答案列表
     * 
     * @param blankId 空位ID
     * @return 答案列表
     */
    List<AirpQuestionFillBlankAnswer> selectByBlankId(@Param("blankId") Long blankId);
    
    /**
     * 批量新增空位答案
     * 
     * @param answers 答案列表
     * @return 结果
     */
    int batchInsert(@Param("answers") List<AirpQuestionFillBlankAnswer> answers);
    
    /**
     * 根据空位ID删除所有答案
     * 
     * @param blankId 空位ID
     * @return 结果
     */
    int deleteByBlankId(@Param("blankId") Long blankId);
}








































































