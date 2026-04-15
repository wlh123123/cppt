package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionFillSetting;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 填空题全局评分设置Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionFillSettingMapper extends BaseMapper<AirpQuestionFillSetting> {
    
    /**
     * 根据题目ID查询评分设置
     * 
     * @param questionId 题目ID
     * @return 评分设置
     */
    AirpQuestionFillSetting selectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * 根据题目ID删除评分设置
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);
}








































































