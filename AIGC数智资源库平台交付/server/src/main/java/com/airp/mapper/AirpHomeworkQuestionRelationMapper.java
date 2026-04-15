package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpHomeworkQuestionRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业题目关联Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpHomeworkQuestionRelationMapper extends BaseMapper<AirpHomeworkQuestionRelation> {
    
    /**
     * 根据作业ID查询作业题目关联列表
     * 
     * @param homeworkId 作业ID
     * @return 作业题目关联集合
     */
    List<AirpHomeworkQuestionRelation> selectByHomeworkId(Long homeworkId);

    /**
     * 根据题目ID查询作业题目关联列表（关联作业信息）
     * 
     * @param questionId 题目ID
     * @return 作业题目关联集合（包含作业信息）
     */
    List<AirpHomeworkQuestionRelation> selectByQuestionId(@Param("questionId") Long questionId);

    /**
     * 统计作业题目数量
     *
     * @param homeworkIds 作业ID集合
     * @return 作业ID与题目数量
     */
    List<java.util.Map<String, Object>> countByHomeworkIds(@Param("homeworkIds") List<Long> homeworkIds);

    /**
     * 批量新增作业题目关联
     * 
     * @param relations 作业题目关联列表
     * @return 结果
     */
    int batchInsert(@Param("relations") List<AirpHomeworkQuestionRelation> relations);

    /**
     * 根据作业ID删除所有题目关联
     * 
     * @param homeworkId 作业ID
     * @return 结果
     */
    int deleteByHomeworkId(Long homeworkId);

    /**
     * 批量删除作业题目关联
     * 
     * @param relationIds 需要删除的数据ID
     * @return 结果
     */
    int deleteByRelationIds(@Param("relationIds") List<Long> relationIds);
    
    /**
     * 统计题目被作业引用的次数
     *
     * @param questionId 题目ID
     * @return 引用数量
     */
    int countReferencesByQuestionId(@Param("questionId") Long questionId);
}

