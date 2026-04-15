package com.airp.controller;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.service.approve.ApproveManageService;
import com.airp.service.approve.ApproveAPIService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * ApproveController
 *
 * <p>流程审批管理：查询待办、发起流程、节点审批、查询详情等相关接口。</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/12/30
 */
@Api(tags = "流程审批管理")
@RestController
@RequestMapping("/api/approve")
public class ApproveController {
    
    @Resource
    private ApproveManageService approveManageService;
    
    /**
     * 查询我的待办任务
     * 
     * @param current 当前页，默认1
     * @param size 每页大小，默认20
     * @param userId 用户ID（可选，为空时使用当前登录用户）
     * @return 待办任务分页结果
     */
    @ApiOperation(value = "查询我的待办任务", notes = "查询当前登录用户的待办任务列表，支持分页")
    @GetMapping("/tasks/my-todo")
    public ApiResponse<ApproveAPIService.PageResult<ApproveAPIService.TaskVO>> queryMyUserTasks(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Integer current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("用户ID（可选）") @RequestParam(required = false) String userId) {
        try {
            return approveManageService.queryMyUserTasks(current, size, userId);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询待办任务失败：" + e.getMessage());
        }
    }
    
    /**
     * 分页查询任务列表
     * 
     * @param request 查询参数
     * @return 任务分页结果
     */
    @ApiOperation(value = "分页查询任务列表", notes = "支持按任务名称、更新时间、用户ID等条件查询")
    @PostMapping("/tasks/page")
    public ApiResponse<ApproveAPIService.PageResult<ApproveAPIService.DeployTaskVO>> pageListTasks(
            @RequestBody ApproveAPIService.DeployTaskQueryRequest request) {
        try {
            return approveManageService.pageListTasks(request);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "分页查询任务失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询审批详情
     * 
     * @param deployTaskId 任务ID
     * @return 审批详情
     */
    @ApiOperation(value = "查询审批详情", notes = "根据任务ID查询审批流程的详细信息")
    @GetMapping("/tasks/{deployTaskId}")
    public ApiResponse<ApproveAPIService.NodeDetailVO> getTaskDetail(
            @ApiParam("任务ID") @PathVariable String deployTaskId) {
        try {
            return approveManageService.getTaskDetail(deployTaskId);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询审批详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 发起审批流程（简化版）
     * 
     * <p>只需要传入流程部署ID，系统会自动获取流程定义信息并填充必要参数</p>
     * 
     * @param deployId 流程部署ID
     * @return 任务信息
     */
    @ApiOperation(value = "发起审批流程（简化版）", notes = "只需要传入流程部署ID，系统会自动获取流程定义信息并填充必要参数")
    @PostMapping("/tasks/start")
    public ApiResponse<ApproveAPIService.TaskSaveResponse> startTask(
            @ApiParam("流程部署ID") @RequestParam String deployId) {
        try {
            return approveManageService.startTaskByDeployId(deployId);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "发起审批流程失败：" + e.getMessage());
        }
    }
    
    /**
     * 发起资源审批流程（简化版）
     * 
     * <p>传入资源ID和流程部署ID，系统会自动获取流程定义信息并填充必要参数，并写入映射表</p>
     * 
     * @param resourceId 资源ID
     * @param deployId 流程部署ID
     * @return 任务信息
     */
    @ApiOperation(value = "发起资源审批流程（简化版）", notes = "传入资源ID和流程部署ID，系统会自动获取流程定义信息并填充必要参数，并写入映射表")
    @PostMapping("/tasks/start-resource")
    public ApiResponse<ApproveAPIService.TaskSaveResponse> startResourceApproveTask(
            @ApiParam("资源ID") @RequestParam Long resourceId,
            @ApiParam("流程部署ID") @RequestParam String deployId) {
        try {
            return approveManageService.startResourceApproveTask(resourceId, deployId);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "发起资源审批流程失败：" + e.getMessage());
        }
    }
    
    /**
     * 节点审批（审批通过/拒绝/驳回等）
     * 
     * @param request 审批完成请求
     * @return 处理结果
     */
    @ApiOperation(value = "节点审批", notes = "支持审批通过(APPROVE)、拒绝(REJECT)、驳回(RETURN)、驳回拒绝(RETURN_REJECT)、取消(CANCEL)")
    @PostMapping("/tasks/complete")
    public ApiResponse<String> completeTask(
            @RequestBody ApproveAPIService.TaskCompleteRequest request) {
        try {
            return approveManageService.completeTask(request);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "节点审批失败：" + e.getMessage());
        }
    }
    
    /**
     * 审批通过（便捷方法）
     * 
     * @param taskId 任务ID
     * @param comment 审批意见（可选）
     * @return 处理结果
     */
    @ApiOperation(value = "审批通过", notes = "便捷方法，直接审批通过任务")
    @PostMapping("/tasks/{taskId}/approve")
    public ApiResponse<String> approve(
            @ApiParam("任务ID") @PathVariable String taskId,
            @ApiParam("审批意见") @RequestParam(required = false) String comment) {
        try {
            return approveManageService.approve(taskId, comment);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "审批通过失败：" + e.getMessage());
        }
    }
    
    /**
     * 审批拒绝（便捷方法）
     * 
     * @param taskId 任务ID
     * @param comment 审批意见（可选）
     * @return 处理结果
     */
    @ApiOperation(value = "审批拒绝", notes = "便捷方法，直接拒绝任务")
    @PostMapping("/tasks/{taskId}/reject")
    public ApiResponse<String> reject(
            @ApiParam("任务ID") @PathVariable String taskId,
            @ApiParam("审批意见") @RequestParam(required = false) String comment) {
        try {
            return approveManageService.reject(taskId, comment);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "审批拒绝失败：" + e.getMessage());
        }
    }
    
    /**
     * 审批驳回（便捷方法）
     * 
     * @param taskId 任务ID
     * @param rejecteNodeId 驳回到的节点ID
     * @param comment 审批意见（可选）
     * @return 处理结果
     */
    @ApiOperation(value = "审批驳回", notes = "便捷方法，驳回任务到指定节点")
    @PostMapping("/tasks/{taskId}/return")
    public ApiResponse<String> returnTask(
            @ApiParam("任务ID") @PathVariable String taskId,
            @ApiParam("驳回到的节点ID") @RequestParam String rejecteNodeId,
            @ApiParam("审批意见") @RequestParam(required = false) String comment) {
        try {
            return approveManageService.returnTask(taskId, rejecteNodeId, comment);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "审批驳回失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询历史任务（已审批/我发起的）
     * 
     * @param current 当前页，默认1
     * @param size 每页大小，默认20
     * @param request 查询参数
     * @return 任务分页结果
     */
    @ApiOperation(value = "查询历史任务", notes = "查询已审批的任务或我发起的任务，支持分页")
    @PostMapping("/tasks/history")
    public ApiResponse<ApproveAPIService.PageResult<ApproveAPIService.TaskVO>> queryHistoryTasks(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Integer current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @RequestBody(required = false) ApproveAPIService.TaskHistoryQueryRequest request) {
        try {
            return approveManageService.queryHistoryTasks(current, size, request);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询历史任务失败：" + e.getMessage());
        }
    }
}
