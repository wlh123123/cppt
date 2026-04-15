package com.airp.mapper.upload;

import com.airp.model.entity.upload.AirpFileUploadChunk;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文件分片Mapper接口
 * 
 * @author airp
 * @date 2025-01-18
 */
@Mapper
public interface AirpFileUploadChunkMapper extends BaseMapper<AirpFileUploadChunk> {
    
    /**
     * 根据任务ID查询所有分片
     * 
     * @param taskId 任务ID
     * @return 分片列表
     */
    List<AirpFileUploadChunk> selectByTaskId(Long taskId);

    /**
     * 根据任务ID和分片索引查询分片
     * 
     * @param taskId 任务ID
     * @param chunkIndex 分片索引
     * @return 分片信息
     */
    AirpFileUploadChunk selectByTaskIdAndIndex(@Param("taskId") Long taskId, @Param("chunkIndex") Integer chunkIndex);

    /**
     * 根据任务ID统计已上传分片数量
     * 
     * @param taskId 任务ID
     * @return 已上传分片数量
     */
    int countUploadedChunks(Long taskId);

    /**
     * 根据任务ID查询已上传的分片索引列表
     * 
     * @param taskId 任务ID
     * @return 分片索引列表
     */
    List<Integer> selectUploadedChunkIndexes(Long taskId);

    /**
     * 根据任务ID删除所有分片记录
     * 
     * @param taskId 任务ID
     * @return 删除的记录数
     */
    int deleteByTaskId(@Param("taskId") Long taskId);
}


