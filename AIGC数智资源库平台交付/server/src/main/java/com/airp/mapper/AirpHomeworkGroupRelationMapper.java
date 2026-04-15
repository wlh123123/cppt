package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpHomeworkGroupRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业分组关联Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpHomeworkGroupRelationMapper extends BaseMapper<AirpHomeworkGroupRelation> {
    
    /**
     * 根据作业ID查询分组关联
     * 
     * @param homeworkId 作业ID
     * @return 分组关联列表
     */
    List<AirpHomeworkGroupRelation> selectByHomeworkId(Long homeworkId);

    /**
     * 根据作业ID删除分组关联
     * 
     * @param homeworkId 作业ID
     * @return 结果
     */
    int deleteByHomeworkId(Long homeworkId);

    /**
     * 批量新增作业分组关联
     * 
     * @param relations 分组关联列表
     * @return 结果
     */
    int batchInsert(@Param("relations") List<AirpHomeworkGroupRelation> relations);
}





























































