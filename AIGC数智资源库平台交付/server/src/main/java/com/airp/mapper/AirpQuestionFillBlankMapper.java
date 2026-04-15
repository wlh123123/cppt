package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionFillBlank;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 填空题空位Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionFillBlankMapper extends BaseMapper<AirpQuestionFillBlank> {
    
    /**
     * 根据题目ID查询空位列表
     * 
     * @param questionId 题目ID
     * @return 空位列表
     */
    List<AirpQuestionFillBlank> selectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * 批量新增空位
     * 
     * @param blanks 空位列表
     * @return 结果
     */
    int batchInsert(@Param("blanks") List<AirpQuestionFillBlank> blanks);
    
    /**
     * 根据题目ID删除所有空位
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);

    /**
     * 根据空位ID集合查询
     */
    List<AirpQuestionFillBlank> selectByBlankIds(@Param("blankIds") List<Long> blankIds);
}





















