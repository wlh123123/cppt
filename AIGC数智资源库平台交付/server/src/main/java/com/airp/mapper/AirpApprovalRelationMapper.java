package com.airp.mapper;

import com.airp.model.entity.approve.AirpApprovalRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 资源审批关联表Mapper接口
 * 
 * @author Adam_
 * @date 2025-12-22
 */
public interface AirpApprovalRelationMapper extends BaseMapper<AirpApprovalRelation> {
    
    /**
     * 根据资源ID查询审批关联记录
     * 
     * @param resourceId 资源ID
     * @return 审批关联记录
     */
    AirpApprovalRelation selectByResourceId(@Param("resourceId") Long resourceId);
    
    /**
     * 根据流程任务ID查询审批关联记录
     * 
     * @param deployTaskId 流程任务ID
     * @return 审批关联记录
     */
    AirpApprovalRelation selectByDeployTaskId(@Param("deployTaskId") String deployTaskId);
    
    /**
     * 新增审批关联记录
     * 
     * @param relation 审批关联记录
     * @return 结果
     */
    int insertRelation(AirpApprovalRelation relation);
    
    /**
     * 更新审批关联记录
     * 
     * @param relation 审批关联记录
     * @return 结果
     */
    int updateRelation(AirpApprovalRelation relation);
    
    /**
     * 根据资源ID和流程任务ID更新审批状态
     * 
     * @param resourceId 资源ID
     * @param deployTaskId 流程任务ID
     * @param approvalStatus 审批状态
     * @return 结果
     */
    int updateApprovalStatus(@Param("resourceId") Long resourceId, 
                             @Param("deployTaskId") String deployTaskId,
                             @Param("approvalStatus") String approvalStatus);
}



















