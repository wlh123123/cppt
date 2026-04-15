package com.airp.service.approve;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpApprovalRelationMapper;
import com.airp.mapper.AirpResourceMapper;
import com.airp.model.entity.approve.AirpApprovalRelation;
import com.airp.model.entity.resource.AirpResource;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * ApproveManageService
 *
 * <p>流程审批管理类</p>
 * <p>封装流程审批的业务逻辑，调用 ApproveAPIService 的底层API方法</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/12/22
 */
@Service
public class ApproveManageService {

    private static final Logger logger = LoggerFactory.getLogger(ApproveManageService.class);

    /**
     * 流程引擎认证Token（临时方案，后续改为通过ticket换取）
     * TODO: 后续实现通过ticket换取token的机制
     */
    public static String WORKFLOW_TOKEN = "fa98151b-5350-4a7b-9eeb-461e7d44e31e";

    @Autowired
    private ApproveAPIService approveAPIService;

    @Autowired
    private AirpApprovalRelationMapper approvalRelationMapper;

    @Autowired
    private AirpResourceMapper airpResourceMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 查询我的待办任务
     * 
     * @param current 当前页
     * @param size 每页大小
     * @param userId 用户ID（可选，为空时使用当前登录用户）
     * @return 待办任务分页结果
     */
    public ApiResponse<ApproveAPIService.PageResult<ApproveAPIService.TaskVO>> queryMyUserTasks(
            Integer current, Integer size, String userId) {
        try {
            // 参数验证
            if (current == null || current < 1) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "当前页必须大于0");
            }
            if (size == null || size < 1) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "每页大小必须大于0");
            }
            
            // 如果未指定用户ID，使用当前登录用户
            if (!StringUtils.hasText(userId)) {
                Long currentUserId = SecurityUtils.getUserId();
                if (currentUserId == null) {
                    return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未获取到当前用户信息");
                }
                userId = String.valueOf(currentUserId);
            }
            
            // 调用底层API
            ApproveAPIService.WorkflowResponse<ApproveAPIService.PageResult<ApproveAPIService.TaskVO>> response = 
                    approveAPIService.queryMyUserTasks(current, size, userId);
            
            // 处理响应
            if (response == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "流程引擎服务无响应");
            }
            
            if (response.getCode() != null && response.getCode() == 0) {
                return ApiResponse.success(response.getData(), "查询待办任务成功");
            } else {
                String errorMsg = response.getMsg() != null ? response.getMsg() : "查询待办任务失败";
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, errorMsg);
            }
            
        } catch (Exception e) {
            logger.error("查询我的待办任务失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询待办任务失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询任务
     * 
     * @param request 查询参数
     * @return 任务分页结果
     */
    public ApiResponse<ApproveAPIService.PageResult<ApproveAPIService.DeployTaskVO>> pageListTasks(
            ApproveAPIService.DeployTaskQueryRequest request) {
        try {
            // 参数验证
            if (request == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "查询参数不能为空");
            }
            if (request.getCurrent() == null || request.getCurrent() < 1) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "当前页必须大于0");
            }
            if (request.getSize() == null || request.getSize() < 1) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "每页大小必须大于0");
            }
            
            // 调用底层API
            ApproveAPIService.WorkflowResponse<ApproveAPIService.PageResult<ApproveAPIService.DeployTaskVO>> response = 
                    approveAPIService.pageListTasks(request);
            
            // 处理响应
            if (response == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "流程引擎服务无响应");
            }
            
            if (response.getCode() != null && response.getCode() == 0) {
                return ApiResponse.success(response.getData(), "分页查询任务成功");
            } else {
                String errorMsg = response.getMsg() != null ? response.getMsg() : "分页查询任务失败";
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, errorMsg);
            }
            
        } catch (JsonProcessingException e) {
            logger.error("分页查询任务失败", e);
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "请求参数序列化失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("分页查询任务失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "分页查询任务失败: " + e.getMessage());
        }
    }

    /**
     * 发起审批流程（自动获取流程定义信息）
     * 
     * <p>先调用 getDefinitionInfo 获取流程定义信息，然后用这些信息填充 startTask 的参数</p>
     * 
     * @param resourceId 资源ID（可选，如果提供则写入映射表）
     * @param deployId 流程部署ID
     * @param taskName 任务名称（可选，如果为空则使用流程定义名称）
     * @param componentValueDTOS 表单组件值列表（可选）
     * @param variables 流程变量（可选）
     * @return 任务信息
     */
    public ApiResponse<ApproveAPIService.TaskSaveResponse> startTaskWithDefinition(
            Long resourceId, String deployId, String taskName, 
            java.util.List<ApproveAPIService.ComponentValueDTO> componentValueDTOS,
            java.util.Map<String, Object> variables) {
        try {
            // 参数验证
            if (!StringUtils.hasText(deployId)) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "流程部署ID不能为空");
            }
            
            // 1. 先获取流程定义信息
            logger.info("开始获取流程定义信息 - deployId: {}", deployId);
            ApproveAPIService.WorkflowResponse<ApproveAPIService.DeployExtendVO> definitionResponse = 
                    approveAPIService.getDefinitionInfo(deployId);
            
            if (definitionResponse == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "获取流程定义信息失败：服务无响应");
            }
            
            if (definitionResponse.getCode() == null || definitionResponse.getCode() != 200) {
                String errorMsg = definitionResponse.getMsg() != null ? definitionResponse.getMsg() : "获取流程定义信息失败";
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, errorMsg);
            }
            
            ApproveAPIService.DeployExtendVO definitionInfo = definitionResponse.getData();
            if (definitionInfo == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "流程定义信息为空");
            }
            
            logger.info("成功获取流程定义信息 - 流程名称: {}, 表单模板ID: {}", 
                    definitionInfo.getDeployName(), definitionInfo.getTableFormId());
            
            // 2. 构建 TaskSaveRequest，用流程定义信息填充
            ApproveAPIService.TaskSaveRequest request = new ApproveAPIService.TaskSaveRequest();
            
            // 必填字段：从流程定义信息中获取
            request.setDeployId(deployId);
            
            // 任务名称：如果未提供，设置为空字符串（流程引擎会自动填充）
            // 根据成功请求，taskName 可以是空字符串
            if (!StringUtils.hasText(taskName)) {
                taskName = "";  // 设置为空字符串，让流程引擎自动填充
            }
            request.setTaskName(taskName);
            
            // 表单组件值：使用传入的值，如果没有则设置为空列表（避免 null）
            if (componentValueDTOS == null) {
                request.setComponentValueDTOS(new java.util.ArrayList<>());
            } else {
                request.setComponentValueDTOS(componentValueDTOS);
            }
            
            // 流程变量：使用传入的值，如果没有则设置为空 Map（避免 null）
            if (variables == null) {
                request.setVariables(new java.util.HashMap<>());
            } else {
                request.setVariables(variables);
            }
            
            // 用户ID：使用当前登录用户（注意：userId 应该是字符串类型）
            Long currentUserId = SecurityUtils.getUserId();
            if (currentUserId == null) {
                return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未获取到当前用户信息");
            }
            request.setUserId(String.valueOf(currentUserId));
            
            // 记录请求详情，便于调试
            try {
                logger.info("准备发起审批流程 - 请求详情: {}", objectMapper.writeValueAsString(request));
            } catch (Exception e) {
                logger.warn("无法序列化请求对象: {}", e.getMessage());
            }
            
            // 3. 调用 startTask 发起流程
            logger.info("使用流程定义信息发起审批流程 - deployId: {}, taskName: {}", deployId, taskName);
            ApiResponse<ApproveAPIService.TaskSaveResponse> result = startTask(request, resourceId);
            
            // 4. 如果提供了资源ID且流程发起成功，写入映射表
            if (resourceId != null && result.isSuccess() && result.getData() != null) {
                try {
                    saveResourceWorkflowMapping(resourceId, request, result.getData());
                } catch (Exception e) {
                    logger.error("写入资源审批流程映射表失败，但不影响流程发起 - resourceId: {}, deployTaskId: {}", 
                            resourceId, result.getData().getDeployTaskId(), e);
                    // 映射表写入失败不影响流程发起，只记录日志
                }
            }
            
            return result;
            
        } catch (Exception e) {
            logger.error("发起审批流程失败（自动获取流程定义信息）", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "发起审批流程失败: " + e.getMessage());
        }
    }

    /**
     * 发起审批流程
     * 
     * @param request 任务保存请求
     * @param resourceId 资源ID（可选，如果提供则写入映射表）
     * @return 任务信息
     */
    public ApiResponse<ApproveAPIService.TaskSaveResponse> startTask(
            ApproveAPIService.TaskSaveRequest request, Long resourceId) {
        try {
            // 参数验证
            if (request == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "请求参数不能为空");
            }
            if (!StringUtils.hasText(request.getDeployId())) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "流程部署ID不能为空");
            }
            // taskName 可以为空，流程引擎会自动填充（从流程定义中获取）
            if (!StringUtils.hasText(request.getUserId())) {
                // 如果未指定用户ID，使用当前登录用户（注意：userId 应该是字符串类型）
                Long currentUserId = SecurityUtils.getUserId();
                if (currentUserId == null) {
                    return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未获取到当前用户信息");
                }
                request.setUserId(String.valueOf(currentUserId));
            }
            
            // 调用底层API
            ApproveAPIService.WorkflowResponse<ApproveAPIService.TaskSaveResponse> response = 
                    approveAPIService.startTask(request);
            
            // 处理响应
            if (response == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "流程引擎服务无响应");
            }
            
            if (response.getCode() != null && response.getCode() == 0) {
                // 如果提供了资源ID且流程发起成功，写入映射表
                if (resourceId != null && response.getData() != null) {
                    try {
                        saveResourceWorkflowMapping(resourceId, request, response.getData());
                    } catch (Exception e) {
                        logger.error("写入资源审批流程映射表失败，但不影响流程发起 - resourceId: {}, deployTaskId: {}", 
                                resourceId, response.getData().getDeployTaskId(), e);
                        // 映射表写入失败不影响流程发起，只记录日志
                    }
                }
                return ApiResponse.success(response.getData(), "发起审批流程成功");
            } else {
                String errorMsg = response.getMsg() != null ? response.getMsg() : "发起审批流程失败";
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, errorMsg);
            }
            
        } catch (JsonProcessingException e) {
            logger.error("发起审批流程失败", e);
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "请求参数序列化失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("发起审批流程失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "发起审批流程失败: " + e.getMessage());
        }
    }

    /**
     * 节点审批（审批通过/拒绝/驳回等）
     * 
     * @param request 审批完成请求
     * @return 处理结果
     */
    public ApiResponse<String> completeTask(ApproveAPIService.TaskCompleteRequest request) {
        try {
            // 参数验证
            if (request == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "请求参数不能为空");
            }
            if (!StringUtils.hasText(request.getTaskId())) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "任务ID不能为空");
            }
            if (!StringUtils.hasText(request.getApprovalResult())) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "审批结果不能为空");
            }
            if (!StringUtils.hasText(request.getUserId())) {
                // 如果未指定用户ID，使用当前登录用户
                Long currentUserId = SecurityUtils.getUserId();
                if (currentUserId == null) {
                    return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未获取到当前用户信息");
                }
                request.setUserId(String.valueOf(currentUserId));
            }
            
            // 验证审批结果值
            String approvalResult = request.getApprovalResult();
            if (!approvalResult.matches("APPROVE|REJECT|RETURN|RETURN_REJECT|CANCEL")) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, 
                        "审批结果必须是: APPROVE(通过)、REJECT(拒绝)、RETURN(驳回)、RETURN_REJECT(驳回拒绝)、CANCEL(取消)");
            }
            
            // 调用底层API
            ApproveAPIService.WorkflowResponse<String> response = approveAPIService.completeTask(request);
            
            // 处理响应
            if (response == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "流程引擎服务无响应");
            }
            
            // 根据抓包，成功响应码是 200
            if (response.getCode() != null && response.getCode() == 200) {
                String resultMsg = "审批操作成功";
                if ("APPROVE".equals(approvalResult)) {
                    resultMsg = "审批通过成功";
                } else if ("REJECT".equals(approvalResult)) {
                    resultMsg = "审批拒绝成功";
                } else if ("RETURN".equals(approvalResult)) {
                    resultMsg = "审批驳回成功";
                }
                return ApiResponse.success(response.getData(), resultMsg);
            } else {
                String errorMsg = response.getMsg() != null ? response.getMsg() : "审批操作失败";
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, errorMsg);
            }
            
        } catch (JsonProcessingException e) {
            logger.error("节点审批失败", e);
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "请求参数序列化失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("节点审批失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "节点审批失败: " + e.getMessage());
        }
    }

    /**
     * 查询审批详情
     * 
     * @param deployTaskId 任务ID
     * @return 审批详情
     */
    public ApiResponse<ApproveAPIService.NodeDetailVO> getTaskDetail(String deployTaskId) {
        try {
            // 参数验证
            if (!StringUtils.hasText(deployTaskId)) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "任务ID不能为空");
            }
            
            // 调用底层API
            ApproveAPIService.WorkflowResponse<ApproveAPIService.NodeDetailVO> response = 
                    approveAPIService.getTaskDetail(deployTaskId);
            
            // 处理响应
            if (response == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "流程引擎服务无响应");
            }
            
            if (response.getCode() != null && response.getCode() == 0) {
                return ApiResponse.success(response.getData(), "查询审批详情成功");
            } else {
                String errorMsg = response.getMsg() != null ? response.getMsg() : "查询审批详情失败";
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, errorMsg);
            }
            
        } catch (Exception e) {
            logger.error("查询审批详情失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询审批详情失败: " + e.getMessage());
        }
    }

    /**
     * 查询已审批/我发起的任务
     * 
     * @param current 当前页
     * @param size 每页大小
     * @param request 查询参数
     * @return 任务分页结果
     */
    public ApiResponse<ApproveAPIService.PageResult<ApproveAPIService.TaskVO>> queryHistoryTasks(
            Integer current, Integer size, ApproveAPIService.TaskHistoryQueryRequest request) {
        try {
            // 参数验证
            if (current == null || current < 1) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "当前页必须大于0");
            }
            if (size == null || size < 1) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "每页大小必须大于0");
            }
            if (request == null) {
                request = new ApproveAPIService.TaskHistoryQueryRequest();
            }
            
            // 如果未指定用户ID，使用当前登录用户
            if (!StringUtils.hasText(request.getUserId())) {
                Long currentUserId = SecurityUtils.getUserId();
                if (currentUserId == null) {
                    return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未获取到当前用户信息");
                }
                request.setUserId(String.valueOf(currentUserId));
            }
            
            // 调用底层API
            ApproveAPIService.WorkflowResponse<ApproveAPIService.PageResult<ApproveAPIService.TaskVO>> response = 
                    approveAPIService.queryHistoryTasks(current, size, request);
            
            // 处理响应
            if (response == null) {
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, "流程引擎服务无响应");
            }
            
            if (response.getCode() != null && response.getCode() == 0) {
                return ApiResponse.success(response.getData(), "查询历史任务成功");
            } else {
                String errorMsg = response.getMsg() != null ? response.getMsg() : "查询历史任务失败";
                return ApiResponse.error(ResponseCode.EXTERNAL_SERVICE_ERROR, errorMsg);
            }
            
        } catch (JsonProcessingException e) {
            logger.error("查询历史任务失败", e);
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "请求参数序列化失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("查询历史任务失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询历史任务失败: " + e.getMessage());
        }
    }

    /**
     * 审批通过（便捷方法）
     * 
     * @param taskId 任务ID
     * @param comment 审批意见
     * @return 处理结果
     */
    public ApiResponse<String> approve(String taskId, String comment) {
        ApproveAPIService.TaskCompleteRequest request = new ApproveAPIService.TaskCompleteRequest();
        request.setTaskId(taskId);
        request.setApprovalResult("APPROVE");
        request.setComment(comment);
        return completeTask(request);
    }

    /**
     * 审批拒绝（便捷方法）
     * 
     * @param taskId 任务ID
     * @param comment 审批意见
     * @return 处理结果
     */
    public ApiResponse<String> reject(String taskId, String comment) {
        ApproveAPIService.TaskCompleteRequest request = new ApproveAPIService.TaskCompleteRequest();
        request.setTaskId(taskId);
        request.setApprovalResult("REJECT");
        request.setComment(comment);
        return completeTask(request);
    }

    /**
     * 审批驳回（便捷方法）
     * 
     * @param taskId 任务ID
     * @param rejecteNodeId 驳回到的节点ID
     * @param comment 审批意见
     * @return 处理结果
     */
    public ApiResponse<String> returnTask(String taskId, String rejecteNodeId, String comment) {
        ApproveAPIService.TaskCompleteRequest request = new ApproveAPIService.TaskCompleteRequest();
        request.setTaskId(taskId);
        request.setApprovalResult("RETURN");
        request.setRejecteNodeId(rejecteNodeId);
        request.setComment(comment);
        return completeTask(request);
    }

    /**
     * 发起审批流程（便捷方法，仅传入流程部署ID）
     * 
     * <p>自动获取流程定义信息并填充必要参数</p>
     * 
     * @param deployId 流程部署ID
     * @return 任务信息
     */
    public ApiResponse<ApproveAPIService.TaskSaveResponse> startTaskByDeployId(String deployId) {
        return startTaskWithDefinition(null, deployId, null, null, null);
    }

    /**
     * 发起审批流程（便捷方法，传入流程部署ID和任务名称）
     * 
     * <p>自动获取流程定义信息并填充必要参数</p>
     * 
     * @param deployId 流程部署ID
     * @param taskName 任务名称
     * @return 任务信息
     */
    public ApiResponse<ApproveAPIService.TaskSaveResponse> startTaskByDeployId(String deployId, String taskName) {
        return startTaskWithDefinition(null, deployId, taskName, null, null);
    }

    /**
     * 发起资源审批流程（便捷方法，传入资源ID和流程部署ID）
     * 
     * <p>自动获取流程定义信息并填充必要参数，并写入映射表</p>
     * 
     * @param resourceId 资源ID
     * @param deployId 流程部署ID
     * @return 任务信息
     */
    public ApiResponse<ApproveAPIService.TaskSaveResponse> startResourceApproveTask(Long resourceId, String deployId) {
        return startTaskWithDefinition(resourceId, deployId, null, null, null);
    }

    /**
     * 保存资源审批流程映射关系
     * 
     * @param resourceId 资源ID
     * @param request 任务保存请求
     * @param response 任务保存响应
     */
    private void saveResourceWorkflowMapping(Long resourceId, 
                                            ApproveAPIService.TaskSaveRequest request,
                                            ApproveAPIService.TaskSaveResponse response) {
        try {
            // 1. 获取资源信息（用于填充冗余字段）
            AirpResource resource = airpResourceMapper.selectAirpResourceByResourceId(resourceId);
            if (resource == null) {
                logger.warn("资源不存在，无法保存审批流程映射关系 - resourceId: {}", resourceId);
                return;
            }
            
            // 2. 检查是否已存在映射记录（根据 deployTaskId 唯一约束）
            AirpApprovalRelation existingRelation = 
                    approvalRelationMapper.selectByDeployTaskId(response.getDeployTaskId());
            
            AirpApprovalRelation relation = new AirpApprovalRelation();
            
            Long currentUserId = SecurityUtils.getUserId();
            String currentUserIdStr = currentUserId != null ? String.valueOf(currentUserId) : null;
            Date now = new Date();
            
            if (existingRelation != null) {
                // 更新现有记录
                relation.setApprovalId(existingRelation.getApprovalId());
                relation.setUpdateTime(now);
                relation.setUpdateBy(currentUserIdStr);
            } else {
                // 创建新记录
                relation.setCreateTime(now);
                relation.setCreateBy(currentUserIdStr);
            }
            
            // 3. 设置资源库侧信息（冗余存储）
            relation.setResourceId(resourceId);
            relation.setResourceName(resource.getResourceName());
            relation.setFileType(resource.getFileType());
            relation.setFileSize(resource.getFileSize());
            relation.setFolderId(resource.getFolderId());
            
            // 4. 设置发起人信息
            relation.setCreateBy(currentUserIdStr);
            relation.setCreateUser(resource.getCreateUser());
            // TODO: 获取部门信息（需要调用组织服务）
            // relation.setDeptId(...);
            // relation.setDeptName(...);
            relation.setInitiateTime(now);
            
            // 5. 设置流程引擎侧信息
            relation.setDeployId(request.getDeployId());
            relation.setDeployTaskId(response.getDeployTaskId());
            // reProcdefId 映射到 processDefinitionId（根据表设计，process_definition_id 对应接口中的 processDefinitionId）
            // 而 TaskSaveResponse 中的 reProcdefId 就是流程定义ID
            relation.setProcessDefinitionId(response.getReProcdefId());
            // processInstanceId 需要从流程引擎响应中获取，TaskSaveResponse 中没有这个字段
            // 可以在后续查询详情时更新
            relation.setSubmitTime(now);
            
            // 6. 设置审批状态（映射流程引擎状态到审批状态）
            String taskStatus = response.getTaskStatus();
            String approvalStatus = "PENDING"; // 默认待发起
            if ("0".equals(taskStatus)) {
                approvalStatus = "PENDING";
            } else if ("1".equals(taskStatus)) {
                approvalStatus = "APPROVING";
            } else if ("2".equals(taskStatus)) {
                approvalStatus = "APPROVED";
            } else if ("3".equals(taskStatus)) {
                approvalStatus = "REJECTED";
            }
            relation.setApprovalStatus(approvalStatus);
            
            // 7. 设置时间信息
            relation.setLastSyncTime(now);
            
            // 8. 设置系统字段
            relation.setStatus("0");
            relation.setDelFlag("0");
            
            // 9. 保存或更新
            if (existingRelation != null) {
                approvalRelationMapper.updateRelation(relation);
                logger.info("更新资源审批流程映射关系成功 - resourceId: {}, deployTaskId: {}, approvalId: {}", 
                        resourceId, response.getDeployTaskId(), existingRelation.getApprovalId());
            } else {
                approvalRelationMapper.insertRelation(relation);
                logger.info("保存资源审批流程映射关系成功 - resourceId: {}, deployTaskId: {}, approvalId: {}", 
                        resourceId, response.getDeployTaskId(), relation.getApprovalId());
            }
            
        } catch (Exception e) {
            logger.error("保存资源审批流程映射关系失败 - resourceId: {}, deployTaskId: {}", 
                    resourceId, response != null ? response.getDeployTaskId() : "null", e);
            throw e;
        }
    }
}
