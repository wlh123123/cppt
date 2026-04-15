package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpHomework;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业基本信息Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpHomeworkMapper extends BaseMapper<AirpHomework> {
    
    /**
     * 查询作业列表
     * 
     * @param categoryIds 分组ID列表（用于IN查询，null表示查询所有）
     * @param keyword 关键词
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @return 作业集合
     */
    List<AirpHomework> selectHomeworkList(@Param("categoryIds") List<Long> categoryIds,
                                          @Param("keyword") String keyword,
                                          @Param("sortField") String sortField,
                                          @Param("sortOrder") Integer sortOrder);

    /**
     * 根据ID查询作业
     * 
     * @param homeworkId 作业ID
     * @return 作业
     */
    AirpHomework selectHomeworkById(Long homeworkId);

    /**
     * 新增作业
     * 
     * @param homework 作业
     * @return 结果
     */
    int insertHomework(AirpHomework homework);

    /**
     * 修改作业
     * 
     * @param homework 作业
     * @return 结果
     */
    int updateHomework(AirpHomework homework);

    /**
     * 删除作业
     * 
     * @param homeworkId 作业ID
     * @return 结果
     */
    int deleteHomeworkById(Long homeworkId);

    /**
     * 批量删除作业
     * 
     * @param homeworkIds 需要删除的数据ID
     * @return 结果
     */
    int deleteHomeworkByIds(@Param("homeworkIds") List<Long> homeworkIds);
    
    /**
     * 根据分组ID集合查询作业ID
     *
     * @param groupIds 分组ID集合
     * @return 作业ID列表
     */
    List<Long> selectHomeworkIdsByGroupIds(@Param("groupIds") List<Long> groupIds);
}

