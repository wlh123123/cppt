package com.airp.mapper.upload;

import com.airp.model.entity.upload.AirpFileUploadTask;
import com.airp.model.entity.upload.AirpFileUploadChunk;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文件上传任务Mapper接口
 * 
 * @author airp
 * @date 2025-01-18
 */
@Mapper
public interface AirpFileUploadTaskMapper extends BaseMapper<AirpFileUploadTask> {
    
    /**
     * 根据任务编码查询任务
     * 
     * @param taskCode 任务编码
     * @return 任务信息
     */
    AirpFileUploadTask selectByTaskCode(String taskCode);

    /**
     * 根据文件哈希查询任务
     * 
     * @param fileHash 文件哈希
     * @return 任务列表
     */
    List<AirpFileUploadTask> selectByFileHash(String fileHash);

    /**
     * 更新任务状态
     * 
     * @param taskId 任务ID
     * @param taskStatus 任务状态
     * @return 结果
     */
    int updateTaskStatus(@Param("taskId") Long taskId, @Param("taskStatus") String taskStatus);

    /**
     * 条件更新任务状态：仅当当前状态属于允许集合时才更新（防止状态降级）。
     *
     * @param taskId 任务ID
     * @param taskStatus 目标状态
     * @param allowed 允许被覆盖的当前状态集合
     * @return 影响行数
     */
    int updateTaskStatusIfIn(@Param("taskId") Long taskId,
                             @Param("taskStatus") String taskStatus,
                             @Param("allowed") java.util.List<String> allowed);

    /**
     * 更新上传进度
     * 
     * @param taskId 任务ID
     * @param uploadedChunkCount 已上传分片数量
     * @param uploadProgress 上传进度
     * @return 结果
     */
    int updateUploadProgress(@Param("taskId") Long taskId, 
                            @Param("uploadedChunkCount") Integer uploadedChunkCount,
                            @Param("uploadProgress") java.math.BigDecimal uploadProgress);
    
    /**
     * 根据任务状态查询任务列表
     * 
     * @param taskStatus 任务状态
     * @return 任务列表
     */
    List<AirpFileUploadTask> selectByTaskStatus(@Param("taskStatus") String taskStatus);
}


