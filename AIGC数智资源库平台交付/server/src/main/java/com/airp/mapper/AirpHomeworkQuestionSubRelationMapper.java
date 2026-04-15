package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpHomeworkQuestionSubRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业题目子项关联 Mapper
 */
@Mapper
public interface AirpHomeworkQuestionSubRelationMapper extends BaseMapper<AirpHomeworkQuestionSubRelation> {

    /**
     * 根据作业ID删除全部子项关联
     */
    int deleteByHomeworkId(@Param("homeworkId") Long homeworkId);

    /**
     * 批量插入作业子项关联
     */
    int batchInsert(@Param("relations") List<AirpHomeworkQuestionSubRelation> relations);

    /**
     * 查询指定作业题目的子项关联
     */
    List<AirpHomeworkQuestionSubRelation> selectByHomeworkIdAndQuestionId(@Param("homeworkId") Long homeworkId,
                                                                          @Param("questionId") Long questionId);

    /**
     * 查询作业下全部子项关联
     */
    List<AirpHomeworkQuestionSubRelation> selectByHomeworkId(@Param("homeworkId") Long homeworkId);
}


