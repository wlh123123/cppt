package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionGroupRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 题目分组关联Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionGroupRelationMapper extends BaseMapper<AirpQuestionGroupRelation> {
    
    /**
     * 根据题目ID查询分组关联
     * 
     * @param questionId 题目ID
     * @return 分组关联列表
     */
    List<AirpQuestionGroupRelation> selectByQuestionId(Long questionId);

    /**
     * 根据题目ID删除分组关联
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteByQuestionId(Long questionId);

    /**
     * 批量新增题目分组关联
     * 
     * @param relations 分组关联列表
     * @return 结果
     */
    int batchInsert(@Param("relations") List<AirpQuestionGroupRelation> relations);

    /**
     * 根据分组ID列表查询关联的题目ID列表（用于作业查询，question_id字段存储作业ID）
     * 
     * @param groupIds 分组ID列表
     * @return 题目ID列表（实际是作业ID）
     */
    List<Long> selectQuestionIdsByGroupIds(@Param("groupIds") List<Long> groupIds);
}


