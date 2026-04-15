package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionChoiceOption;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 选择题选项Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionChoiceOptionMapper extends BaseMapper<AirpQuestionChoiceOption> {
    
    /**
     * 根据题目ID查询选项列表
     * 
     * @param questionId 题目ID
     * @return 选项列表
     */
    List<AirpQuestionChoiceOption> selectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * 批量新增选项
     * 
     * @param options 选项列表
     * @return 结果
     */
    int batchInsert(@Param("options") List<AirpQuestionChoiceOption> options);
    
    /**
     * 根据题目ID删除所有选项
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);
}








































































