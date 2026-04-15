package com.airp.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.airp.model.entity.resource.AirpResource;

/**
 * 我的上传Mapper接口
 * 
 * @author airp
 * @date 2025-01-16
 */
@Mapper
public interface AirpMyUploadsMapper {
    
    /**
     * 查询我的上传文件列表
     * 
     * @param params 查询参数
     * @return 文件列表
     */
    List<AirpResource> selectMyUploadsList(Map<String, Object> params);
    
    /**
     * 查询我的上传文件数量
     * 
     * @param params 查询参数
     * @return 文件数量
     */
    Long countMyUploads(Map<String, Object> params);
    
    /**
     * 查询待审核文件列表
     * 
     * @param params 查询参数
     * @return 文件列表
     */
    List<AirpResource> selectPendingUploads(Map<String, Object> params);
    
    /**
     * 查询待审核文件数量
     * 
     * @param params 查询参数
     * @return 文件数量
     */
    Long countPendingUploads(Map<String, Object> params);
    
    /**
     * 根据用户ID查询待审核文件数量
     * 
     * @param createBy 创建者
     * @return 文件数量
     */
    Long countPendingUploadsByUser(@Param("createBy") String createBy);
    
    /**
     * 查询已审批文件列表
     * 
     * @param params 查询参数
     * @return 文件列表
     */
    List<AirpResource> selectApprovedUploads(Map<String, Object> params);
    
    /**
     * 查询已审批文件数量
     * 
     * @param params 查询参数
     * @return 文件数量
     */
    Long countApprovedUploads(Map<String, Object> params);
    
    /**
     * 根据用户ID查询已审批文件数量
     * 
     * @param createBy 创建者
     * @return 文件数量
     */
    Long countApprovedUploadsByUser(@Param("createBy") String createBy);
    
    /**
     * 根据资源ID和用户ID查询我的上传文件
     * 
     * @param resourceId 资源ID
     * @param createBy 创建者
     * @return 资源文件
     */
    AirpResource selectMyUploadById(@Param("resourceId") Long resourceId, @Param("createBy") String createBy);
    

}