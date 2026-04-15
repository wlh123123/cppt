package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionMaterialRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 材料题子题关系Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionMaterialRelationMapper extends BaseMapper<AirpQuestionMaterialRelation> {
    
    /**
     * 根据材料题ID查询子题关系列表
     * 
     * @param questionId 材料题ID
     * @return 子题关系列表
     */
    List<AirpQuestionMaterialRelation> selectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * 批量新增子题关系
     * 
     * @param relations 子题关系列表
     * @return 结果
     */
    int batchInsert(@Param("relations") List<AirpQuestionMaterialRelation> relations);
    
    /**
     * 根据材料题ID删除所有子题关系
     * 
     * @param questionId 材料题ID
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);
}








































































