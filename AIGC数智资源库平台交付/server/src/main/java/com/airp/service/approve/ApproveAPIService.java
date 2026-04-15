package com.airp.service.approve;

import com.airp.config.WorkflowEngineConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ApproveAPIService
 *
 * <p>流程审批API对接类</p>
 * <p>对接第三方流程引擎接口，包括：查询待办、发起流程、节点审批、查询详情等</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/12/22
 */
@Service
public class ApproveAPIService {

    private static final Logger logger = LoggerFactory.getLogger(ApproveAPIService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private WorkflowEngineConfig workflowConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 查询我的待办任务
     * 
     * @param current 当前页
     * @param size 每页大小
     * @param userId 用户ID（可选）
     * @return 待办任务分页结果
     */
    public WorkflowResponse<PageResult<TaskVO>> queryMyUserTasks(Integer current, Integer size, String userId) {
        String url = workflowConfig.getBaseUrl() + "/nodeExtend/queryMyUserTasks/" + current + "/" + size;
        
        logger.info("========== 查询我的待办任务 ==========");
        logger.info("请求URL: {}", url);
        logger.info("请求参数 - current: {}, size: {}, userId: {}", current, size, userId);
        
        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            if (StringUtils.hasText(userId)) {
                requestBody.put("userId", userId);
            }
            
            logger.info("请求体: {}", objectMapper.writeValueAsString(requestBody));
            
            // 构建请求头
            HttpHeaders headers = buildHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 发送请求
            ResponseEntity<WorkflowResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                WorkflowResponse.class
            );
            
            logger.info("响应状态码: {}", response.getStatusCode());
            logger.info("响应体: {}", objectMapper.writeValueAsString(response.getBody()));
            
            WorkflowResponse<PageResult<TaskVO>> result = response.getBody();
            if (result != null) {
                logger.info("响应结果 - code: {}, msg: {}, data: {}", 
                    result.getCode(), result.getMsg(), 
                    result.getData() != null ? "有数据" : "无数据");
            }
            
            logger.info("========== 查询我的待办任务完成 ==========");
            return result;
            
        } catch (Exception e) {
            logger.error("查询我的待办任务失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            throw new RuntimeException("查询我的待办任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 分页查询任务
     * 
     * @param request 查询参数
     * @return 任务分页结果
     */
    public WorkflowResponse<PageResult<DeployTaskVO>> pageListTasks(DeployTaskQueryRequest request) throws JsonProcessingException {
        String url = workflowConfig.getBaseUrl() + "/deployTask/pageList";
        
        logger.info("========== 分页查询任务 ==========");
        logger.info("请求URL: {}", url);
        logger.info("请求参数: {}", objectMapper.writeValueAsString(request));
        
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders();
            HttpEntity<DeployTaskQueryRequest> entity = new HttpEntity<>(request, headers);
            
            // 发送请求
            ResponseEntity<WorkflowResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                WorkflowResponse.class
            );
            
            logger.info("响应状态码: {}", response.getStatusCode());
            logger.info("响应体: {}", objectMapper.writeValueAsString(response.getBody()));
            
            WorkflowResponse<PageResult<DeployTaskVO>> result = response.getBody();
            if (result != null) {
                logger.info("响应结果 - code: {}, msg: {}, data: {}", 
                    result.getCode(), result.getMsg(), 
                    result.getData() != null ? "有数据" : "无数据");
            }
            
            logger.info("========== 分页查询任务完成 ==========");
            return result;
            
        } catch (Exception e) {
            logger.error("分页查询任务失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            throw new RuntimeException("分页查询任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 开始任务流程（发起审批）
     * 
     * @param request 任务保存请求
     * @return 任务信息
     */
    public WorkflowResponse<TaskSaveResponse> startTask(TaskSaveRequest request) throws JsonProcessingException {
        String url = workflowConfig.getBaseUrl() + "/deployTask/save";
        
        logger.info("========== 开始任务流程 ==========");
        logger.info("请求URL: {}", url);
        logger.info("请求参数: {}", objectMapper.writeValueAsString(request));
        
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders();
            HttpEntity<TaskSaveRequest> entity = new HttpEntity<>(request, headers);
            
            // 发送请求，获取原始字符串响应
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            logger.info("响应状态码: {}", response.getStatusCode());
            logger.info("响应体: {}", response.getBody());
            
            // 使用 ObjectMapper 手动反序列化，解决泛型类型问题
            // 配置忽略未知字段，避免因第三方接口返回新字段而报错
            ObjectMapper tempMapper = objectMapper.copy();
            tempMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            
            WorkflowResponse<TaskSaveResponse> result = tempMapper.readValue(
                response.getBody(),
                tempMapper.getTypeFactory().constructParametricType(
                    WorkflowResponse.class,
                    TaskSaveResponse.class
                )
            );
            if (result != null) {
                logger.info("响应结果 - code: {}, msg: {}", result.getCode(), result.getMsg());
                if (result.getData() != null) {
                    logger.info("任务ID: {}, 流程定义ID: {}", 
                        result.getData().getDeployTaskId(), result.getData().getReProcdefId());
                }
            }
            
            logger.info("========== 开始任务流程完成 ==========");
            return result;
            
        } catch (org.springframework.web.client.HttpServerErrorException e) {
            // 捕获 HTTP 500 错误，记录详细错误信息
            logger.error("开始任务流程失败 - HTTP 500 错误");
            logger.error("请求URL: {}", url);
            logger.error("请求体: {}", objectMapper.writeValueAsString(request));
            logger.error("响应状态码: {}", e.getStatusCode());
            logger.error("响应体: {}", e.getResponseBodyAsString());
            logger.error("错误详情: {}", e.getMessage(), e);
            throw new RuntimeException("开始任务流程失败: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            logger.error("开始任务流程失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            throw new RuntimeException("开始任务流程失败: " + e.getMessage(), e);
        }
    }

    /**
     * 节点审批（审批通过/拒绝/驳回等）
     * 
     * @param request 审批完成请求
     * @return 处理结果
     */
    public WorkflowResponse<String> completeTask(TaskCompleteRequest request) throws JsonProcessingException {
        String url = workflowConfig.getBaseUrl() + "/nodeExtend/complete";
        
        logger.info("========== 节点审批 ==========");
        logger.info("请求URL: {}", url);
        logger.info("请求参数: {}", objectMapper.writeValueAsString(request));
        
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders();
            HttpEntity<TaskCompleteRequest> entity = new HttpEntity<>(request, headers);
            
            // 发送请求
            ResponseEntity<WorkflowResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                WorkflowResponse.class
            );
            
            logger.info("响应状态码: {}", response.getStatusCode());
            logger.info("响应体: {}", objectMapper.writeValueAsString(response.getBody()));
            
            WorkflowResponse<String> result = response.getBody();
            if (result != null) {
                logger.info("响应结果 - code: {}, msg: {}, data: {}", 
                    result.getCode(), result.getMsg(), result.getData());
            }
            
            logger.info("========== 节点审批完成 ==========");
            return result;
            
        } catch (Exception e) {
            logger.error("节点审批失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            throw new RuntimeException("节点审批失败: " + e.getMessage(), e);
        }
    }

    /**
     * 查询审批详情
     * 
     * @param deployTaskId 任务ID
     * @return 审批详情
     */
    public WorkflowResponse<NodeDetailVO> getTaskDetail(String deployTaskId) {
        String url = workflowConfig.getBaseUrl() + "/deployTask/getByDeployTaskId/" + encode(deployTaskId);
        
        logger.info("========== 查询审批详情 ==========");
        logger.info("请求URL: {}", url);
        logger.info("请求参数 - deployTaskId: {}", deployTaskId);
        
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            
            // 发送请求，获取原始字符串响应
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
            );
            
            logger.info("响应状态码: {}", response.getStatusCode());
            logger.info("响应体: {}", response.getBody());
            
            // 使用 ObjectMapper 手动反序列化，解决泛型类型问题
            // 配置忽略未知字段，避免因第三方接口返回新字段而报错
            ObjectMapper tempMapper = objectMapper.copy();
            tempMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            
            WorkflowResponse<NodeDetailVO> result = tempMapper.readValue(
                response.getBody(),
                tempMapper.getTypeFactory().constructParametricType(
                    WorkflowResponse.class,
                    NodeDetailVO.class
                )
            );
            
            if (result != null) {
                logger.info("响应结果 - code: {}, msg: {}", result.getCode(), result.getMsg());
                if (result.getData() != null && result.getData().getDeployTaskVO() != null) {
                    logger.info("任务状态: {}, 当前节点: {}", 
                        result.getData().getDeployTaskVO().getTaskStatus(),
                        result.getData().getDeployTaskVO().getCurrentNodeName());
                }
            }
            
            logger.info("========== 查询审批详情完成 ==========");
            return result;
            
        } catch (Exception e) {
            logger.error("查询审批详情失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            throw new RuntimeException("查询审批详情失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取流程定义信息
     * 
     * @param deployId 流程部署ID
     * @return 流程定义信息
     */
    public WorkflowResponse<DeployExtendVO> getDefinitionInfo(String deployId) {
        // 检查 baseUrl 配置
        String baseUrl = workflowConfig.getBaseUrl();
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            String errorMsg = "流程引擎基础地址未配置，请在配置文件中设置 external.workflow-engine.base-url";
            logger.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }
        
        String url = baseUrl + "/deployExtend/getDefinitionInfo?id=" + encode(deployId);
        
        logger.info("========== 获取流程定义信息 ==========");
        logger.info("请求URL: {}", url);
        logger.info("请求参数 - deployId: {}", deployId);
        
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            
            // 发送请求，获取原始字符串响应
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
            );
            
            logger.info("响应状态码: {}", response.getStatusCode());
            logger.info("响应体: {}", response.getBody());
            
            // 使用 ObjectMapper 手动反序列化，解决泛型类型问题
            // 配置忽略未知字段，避免因第三方接口返回新字段而报错
            ObjectMapper tempMapper = objectMapper.copy();
            tempMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            
            WorkflowResponse<DeployExtendVO> result = tempMapper.readValue(
                response.getBody(),
                tempMapper.getTypeFactory().constructParametricType(
                    WorkflowResponse.class,
                    DeployExtendVO.class
                )
            );
            
            if (result != null) {
                logger.info("响应结果 - code: {}, msg: {}", result.getCode(), result.getMsg());
                if (result.getData() != null) {
                    logger.info("流程名称: {}, 表单模板ID: {}, 流程定义ID: {}", 
                        result.getData().getDeployName(),
                        result.getData().getTableFormId(),
                        result.getData().getReProcdefId());
                }
            }
            
            logger.info("========== 获取流程定义信息完成 ==========");
            return result;
            
        } catch (Exception e) {
            logger.error("获取流程定义信息失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            throw new RuntimeException("获取流程定义信息失败: " + e.getMessage(), e);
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
    public WorkflowResponse<PageResult<TaskVO>> queryHistoryTasks(Integer current, Integer size, TaskHistoryQueryRequest request) throws JsonProcessingException {
        // 注意：文档末尾接口信息不完整，这里根据常见模式实现
        // 实际接口地址可能需要根据实际情况调整
        String url = workflowConfig.getBaseUrl() + "/nodeExtend/queryHistory/" + current + "/" + size;
        
        logger.info("========== 查询已审批/我发起的任务 ==========");
        logger.info("请求URL: {}", url);
        logger.info("请求参数: {}", objectMapper.writeValueAsString(request));
        
        try {
            // 构建请求头
            HttpHeaders headers = buildHeaders();
            HttpEntity<TaskHistoryQueryRequest> entity = new HttpEntity<>(request, headers);
            
            // 发送请求
            ResponseEntity<WorkflowResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                WorkflowResponse.class
            );
            
            logger.info("响应状态码: {}", response.getStatusCode());
            logger.info("响应体: {}", objectMapper.writeValueAsString(response.getBody()));
            
            WorkflowResponse<PageResult<TaskVO>> result = response.getBody();
            if (result != null) {
                logger.info("响应结果 - code: {}, msg: {}, data: {}", 
                    result.getCode(), result.getMsg(), 
                    result.getData() != null ? "有数据" : "无数据");
            }
            
            logger.info("========== 查询已审批/我发起的任务完成 ==========");
            return result;
            
        } catch (Exception e) {
            logger.error("查询已审批/我发起的任务失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            throw new RuntimeException("查询已审批/我发起的任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建请求头
     */
    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // 添加租户Key
        if (StringUtils.hasText(workflowConfig.getTenantKey())) {
            headers.add("X-Tenant-Key", workflowConfig.getTenantKey());
        }
        
        // 添加Token（优先级：全局变量 > 配置 > 当前请求）
        String token = null;
        
        // 1. 优先从 ApproveManageService 的全局变量获取
        if (StringUtils.hasText(ApproveManageService.WORKFLOW_TOKEN)) {
            token = ApproveManageService.WORKFLOW_TOKEN;
            logger.debug("使用全局变量中的 token");
        }
        
        // 2. 如果全局变量没有，尝试从配置获取
        if (!StringUtils.hasText(token)) {
            token = workflowConfig.getSaToken();
            if (StringUtils.hasText(token)) {
                logger.debug("使用配置中的 token");
            }
        }
        
        // 3. 如果配置也没有，尝试从当前请求获取
        if (!StringUtils.hasText(token)) {
            try {
                org.springframework.web.context.request.RequestAttributes requestAttributes = 
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
                if (requestAttributes != null) {
                    javax.servlet.http.HttpServletRequest request = 
                        ((org.springframework.web.context.request.ServletRequestAttributes) requestAttributes).getRequest();
                    // 尝试从 Access-Token 请求头获取
                    token = request.getHeader("Access-Token");
                    if (!StringUtils.hasText(token)) {
                        // 尝试从 satoken 请求头获取
                        token = request.getHeader("satoken");
                    }
                    if (StringUtils.hasText(token)) {
                        logger.debug("从当前请求获取 token");
                    }
                }
            } catch (Exception e) {
                logger.debug("无法从当前请求获取 token: {}", e.getMessage());
            }
        }
        
        if (StringUtils.hasText(token)) {
            headers.add("satoken", token);
        } else {
            logger.warn("流程引擎请求缺少 token，可能导致认证失败");
        }
        
        return headers;
    }

    /**
     * URL编码
     */
    private String encode(String value) {
        if (value == null) {
            return "";
        }
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            logger.warn("URL编码失败: {}", value, e);
            return value;
        }
    }

    // ==================== 内部DTO类 ====================

    /**
     * 流程引擎统一响应格式
     */
    public static class WorkflowResponse<T> {
        private Integer code;
        private String msg;
        private T data;

        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }
    }

    /**
     * 分页结果
     */
    public static class PageResult<T> {
        private Long current;
        private Long pages;
        private Long size;
        private Long total;
        private List<T> records;

        public Long getCurrent() {
            return current;
        }

        public void setCurrent(Long current) {
            this.current = current;
        }

        public Long getPages() {
            return pages;
        }

        public void setPages(Long pages) {
            this.pages = pages;
        }

        public Long getSize() {
            return size;
        }

        public void setSize(Long size) {
            this.size = size;
        }

        public Long getTotal() {
            return total;
        }

        public void setTotal(Long total) {
            this.total = total;
        }

        public List<T> getRecords() {
            return records;
        }

        public void setRecords(List<T> records) {
            this.records = records;
        }
    }

    /**
     * 任务VO（待办任务）
     */
    public static class TaskVO {
        private String createTime;
        private String definitionName;
        private String deployId;
        private String deployTaskId;
        private String endTime;
        private String processDefinitionId;
        private String processInstanceId;
        private Integer startUserId;
        private String startUserName;
        private String status;
        private String taskDefinitionKey;
        private String taskId;
        private String taskName;
        private String userId;
        private String userName;

        // Getters and Setters
        public String getCreateTime() { return createTime; }
        public void setCreateTime(String createTime) { this.createTime = createTime; }
        public String getDefinitionName() { return definitionName; }
        public void setDefinitionName(String definitionName) { this.definitionName = definitionName; }
        public String getDeployId() { return deployId; }
        public void setDeployId(String deployId) { this.deployId = deployId; }
        public String getDeployTaskId() { return deployTaskId; }
        public void setDeployTaskId(String deployTaskId) { this.deployTaskId = deployTaskId; }
        public String getEndTime() { return endTime; }
        public void setEndTime(String endTime) { this.endTime = endTime; }
        public String getProcessDefinitionId() { return processDefinitionId; }
        public void setProcessDefinitionId(String processDefinitionId) { this.processDefinitionId = processDefinitionId; }
        public String getProcessInstanceId() { return processInstanceId; }
        public void setProcessInstanceId(String processInstanceId) { this.processInstanceId = processInstanceId; }
        public Integer getStartUserId() { return startUserId; }
        public void setStartUserId(Integer startUserId) { this.startUserId = startUserId; }
        public String getStartUserName() { return startUserName; }
        public void setStartUserName(String startUserName) { this.startUserName = startUserName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getTaskDefinitionKey() { return taskDefinitionKey; }
        public void setTaskDefinitionKey(String taskDefinitionKey) { this.taskDefinitionKey = taskDefinitionKey; }
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getTaskName() { return taskName; }
        public void setTaskName(String taskName) { this.taskName = taskName; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
    }

    /**
     * 任务查询请求（分页查询任务）
     */
    public static class DeployTaskQueryRequest {
        private Integer current;
        private Integer size;
        private String taskName;
        private String updateStartTime;
        private String updateEndTime;
        private String userId;  // 注意：userId 应该是字符串类型，因为值可能超出 Long 范围

        // Getters and Setters
        public Integer getCurrent() { return current; }
        public void setCurrent(Integer current) { this.current = current; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
        public String getTaskName() { return taskName; }
        public void setTaskName(String taskName) { this.taskName = taskName; }
        public String getUpdateStartTime() { return updateStartTime; }
        public void setUpdateStartTime(String updateStartTime) { this.updateStartTime = updateStartTime; }
        public String getUpdateEndTime() { return updateEndTime; }
        public void setUpdateEndTime(String updateEndTime) { this.updateEndTime = updateEndTime; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
    }

    /**
     * 任务VO（分页查询任务返回）
     */
    public static class DeployTaskVO {
        private List<String> approvalNodeNames;
        private String createTime;
        private String currentNodeName;
        private List<String> currentNodeUserIds;
        private List<String> currentNodeUserName;
        private String currentNodeUserNames;
        private String deployId;
        private String deployTaskId;
        private String deptId;
        private String deptName;
        private String reProcdefId;
        private String rejectComment;
        private String submitTime;
        private String taskName;
        private String taskStatus;
        private String userId;  // 注意：userId 应该是字符串类型，因为值可能超出 Integer 范围
        private String userName;
        private String userPhone;

        // Getters and Setters
        public List<String> getApprovalNodeNames() { return approvalNodeNames; }
        public void setApprovalNodeNames(List<String> approvalNodeNames) { this.approvalNodeNames = approvalNodeNames; }
        public String getCreateTime() { return createTime; }
        public void setCreateTime(String createTime) { this.createTime = createTime; }
        public String getCurrentNodeName() { return currentNodeName; }
        public void setCurrentNodeName(String currentNodeName) { this.currentNodeName = currentNodeName; }
        public List<String> getCurrentNodeUserIds() { return currentNodeUserIds; }
        public void setCurrentNodeUserIds(List<String> currentNodeUserIds) { this.currentNodeUserIds = currentNodeUserIds; }
        public List<String> getCurrentNodeUserName() { return currentNodeUserName; }
        public void setCurrentNodeUserName(List<String> currentNodeUserName) { this.currentNodeUserName = currentNodeUserName; }
        public String getCurrentNodeUserNames() { return currentNodeUserNames; }
        public void setCurrentNodeUserNames(String currentNodeUserNames) { this.currentNodeUserNames = currentNodeUserNames; }
        public String getDeployId() { return deployId; }
        public void setDeployId(String deployId) { this.deployId = deployId; }
        public String getDeployTaskId() { return deployTaskId; }
        public void setDeployTaskId(String deployTaskId) { this.deployTaskId = deployTaskId; }
        public String getDeptId() { return deptId; }
        public void setDeptId(String deptId) { this.deptId = deptId; }
        public String getDeptName() { return deptName; }
        public void setDeptName(String deptName) { this.deptName = deptName; }
        public String getReProcdefId() { return reProcdefId; }
        public void setReProcdefId(String reProcdefId) { this.reProcdefId = reProcdefId; }
        public String getRejectComment() { return rejectComment; }
        public void setRejectComment(String rejectComment) { this.rejectComment = rejectComment; }
        public String getSubmitTime() { return submitTime; }
        public void setSubmitTime(String submitTime) { this.submitTime = submitTime; }
        public String getTaskName() { return taskName; }
        public void setTaskName(String taskName) { this.taskName = taskName; }
        public String getTaskStatus() { return taskStatus; }
        public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
        public String getUserPhone() { return userPhone; }
        public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
    }

    /**
     * 任务保存请求（开始任务流程）
     */
    public static class TaskSaveRequest {
        private List<ComponentValueDTO> componentValueDTOS;
        private String deployId;
        private String submitTime;
        private String taskName;
        private String userId;  // 注意：userId 应该是字符串类型
        private Map<String, Object> variables;

        // Getters and Setters
        public List<ComponentValueDTO> getComponentValueDTOS() { return componentValueDTOS; }
        public void setComponentValueDTOS(List<ComponentValueDTO> componentValueDTOS) { this.componentValueDTOS = componentValueDTOS; }
        public String getDeployId() { return deployId; }
        public void setDeployId(String deployId) { this.deployId = deployId; }
        public String getSubmitTime() { return submitTime; }
        public void setSubmitTime(String submitTime) { this.submitTime = submitTime; }
        public String getTaskName() { return taskName; }
        public void setTaskName(String taskName) { this.taskName = taskName; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public Map<String, Object> getVariables() { return variables; }
        public void setVariables(Map<String, Object> variables) { this.variables = variables; }
    }

    /**
     * 任务保存响应
     */
    public static class TaskSaveResponse {
        private String deployId;
        private String deployTaskId;
        private String deptId;
        private Boolean isDeleted;
        private String reProcdefId;
        private String rejectComment;
        private String submitTime;
        private String taskName;
        private String taskStatus;
        private String updateBy;
        private String updateTime;
        private String userId;  // 注意：userId 应该是字符串类型，因为值可能超出 Long 范围

        // Getters and Setters
        public String getDeployId() { return deployId; }
        public void setDeployId(String deployId) { this.deployId = deployId; }
        public String getDeployTaskId() { return deployTaskId; }
        public void setDeployTaskId(String deployTaskId) { this.deployTaskId = deployTaskId; }
        public String getDeptId() { return deptId; }
        public void setDeptId(String deptId) { this.deptId = deptId; }
        public Boolean getIsDeleted() { return isDeleted; }
        public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }
        public String getReProcdefId() { return reProcdefId; }
        public void setReProcdefId(String reProcdefId) { this.reProcdefId = reProcdefId; }
        public String getRejectComment() { return rejectComment; }
        public void setRejectComment(String rejectComment) { this.rejectComment = rejectComment; }
        public String getSubmitTime() { return submitTime; }
        public void setSubmitTime(String submitTime) { this.submitTime = submitTime; }
        public String getTaskName() { return taskName; }
        public void setTaskName(String taskName) { this.taskName = taskName; }
        public String getTaskStatus() { return taskStatus; }
        public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }
        public String getUpdateBy() { return updateBy; }
        public void setUpdateBy(String updateBy) { this.updateBy = updateBy; }
        public String getUpdateTime() { return updateTime; }
        public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
    }

    /**
     * 任务完成请求（节点审批）
     */
    public static class TaskCompleteRequest {
        private String approvalResult;  // APPROVE/REJECT/RETURN/RETURN_REJECT/CANCEL
        private String assigneeType;
        private List<String> assigneeUserIds;
        private List<Integer> candidateIds;
        private String comment;
        private List<ComponentValueDTO> componentValueDTOS;
        private List<Object> fromJson;
        private String rejecteNodeId;
        private String taskId;
        private String userId;
        private Map<String, Object> variables;

        // Getters and Setters
        public String getApprovalResult() { return approvalResult; }
        public void setApprovalResult(String approvalResult) { this.approvalResult = approvalResult; }
        public String getAssigneeType() { return assigneeType; }
        public void setAssigneeType(String assigneeType) { this.assigneeType = assigneeType; }
        public List<String> getAssigneeUserIds() { return assigneeUserIds; }
        public void setAssigneeUserIds(List<String> assigneeUserIds) { this.assigneeUserIds = assigneeUserIds; }
        public List<Integer> getCandidateIds() { return candidateIds; }
        public void setCandidateIds(List<Integer> candidateIds) { this.candidateIds = candidateIds; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
        public List<ComponentValueDTO> getComponentValueDTOS() { return componentValueDTOS; }
        public void setComponentValueDTOS(List<ComponentValueDTO> componentValueDTOS) { this.componentValueDTOS = componentValueDTOS; }
        public List<Object> getFromJson() { return fromJson; }
        public void setFromJson(List<Object> fromJson) { this.fromJson = fromJson; }
        public String getRejecteNodeId() { return rejecteNodeId; }
        public void setRejecteNodeId(String rejecteNodeId) { this.rejecteNodeId = rejecteNodeId; }
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public Map<String, Object> getVariables() { return variables; }
        public void setVariables(Map<String, Object> variables) { this.variables = variables; }
    }

    /**
     * 组件值DTO
     */
    public static class ComponentValueDTO {
        private String componentId;
        private String dateValue;
        private Double decimalValue;
        private String deployTaskId;
        private String filterValue;  // 过滤值（时间格式等）
        private String formTemplateId;
        private Integer intValue;
        private String jsonValue;
        private String stringValue;
        private String tableFormId;
        private String valueId;

        // Getters and Setters
        public String getComponentId() { return componentId; }
        public void setComponentId(String componentId) { this.componentId = componentId; }
        public String getDateValue() { return dateValue; }
        public void setDateValue(String dateValue) { this.dateValue = dateValue; }
        public Double getDecimalValue() { return decimalValue; }
        public void setDecimalValue(Double decimalValue) { this.decimalValue = decimalValue; }
        public String getDeployTaskId() { return deployTaskId; }
        public void setDeployTaskId(String deployTaskId) { this.deployTaskId = deployTaskId; }
        public String getFilterValue() { return filterValue; }
        public void setFilterValue(String filterValue) { this.filterValue = filterValue; }
        public String getFormTemplateId() { return formTemplateId; }
        public void setFormTemplateId(String formTemplateId) { this.formTemplateId = formTemplateId; }
        public Integer getIntValue() { return intValue; }
        public void setIntValue(Integer intValue) { this.intValue = intValue; }
        public String getJsonValue() { return jsonValue; }
        public void setJsonValue(String jsonValue) { this.jsonValue = jsonValue; }
        public String getStringValue() { return stringValue; }
        public void setStringValue(String stringValue) { this.stringValue = stringValue; }
        public String getTableFormId() { return tableFormId; }
        public void setTableFormId(String tableFormId) { this.tableFormId = tableFormId; }
        public String getValueId() { return valueId; }
        public void setValueId(String valueId) { this.valueId = valueId; }
    }

    /**
     * 节点详情VO
     */
    public static class NodeDetailVO {
        private List<Map<String, Object>> approvalLastResult;
        private String bpmnLinkJson;
        private String bpmnNodeJson;
        private List<Object> componentJson;
        private List<ComponentValueDTO> componentValueDTOS;
        private List<Object> conditionVOS;
        private DeployExtendVO deployExtendVO;
        private DeployTaskVO deployTaskVO;
        private List<Object> fromTemplateJson;
        private List<NodeProcessInfoDTO> nodeProcessInfoDTOList;
        private String taskId;
        private String userId;

        // Getters and Setters
        public List<Map<String, Object>> getApprovalLastResult() { return approvalLastResult; }
        public void setApprovalLastResult(List<Map<String, Object>> approvalLastResult) { this.approvalLastResult = approvalLastResult; }
        public String getBpmnLinkJson() { return bpmnLinkJson; }
        public void setBpmnLinkJson(String bpmnLinkJson) { this.bpmnLinkJson = bpmnLinkJson; }
        public String getBpmnNodeJson() { return bpmnNodeJson; }
        public void setBpmnNodeJson(String bpmnNodeJson) { this.bpmnNodeJson = bpmnNodeJson; }
        public List<Object> getComponentJson() { return componentJson; }
        public void setComponentJson(List<Object> componentJson) { this.componentJson = componentJson; }
        public List<ComponentValueDTO> getComponentValueDTOS() { return componentValueDTOS; }
        public void setComponentValueDTOS(List<ComponentValueDTO> componentValueDTOS) { this.componentValueDTOS = componentValueDTOS; }
        public List<Object> getConditionVOS() { return conditionVOS; }
        public void setConditionVOS(List<Object> conditionVOS) { this.conditionVOS = conditionVOS; }
        public DeployExtendVO getDeployExtendVO() { return deployExtendVO; }
        public void setDeployExtendVO(DeployExtendVO deployExtendVO) { this.deployExtendVO = deployExtendVO; }
        public DeployTaskVO getDeployTaskVO() { return deployTaskVO; }
        public void setDeployTaskVO(DeployTaskVO deployTaskVO) { this.deployTaskVO = deployTaskVO; }
        public List<Object> getFromTemplateJson() { return fromTemplateJson; }
        public void setFromTemplateJson(List<Object> fromTemplateJson) { this.fromTemplateJson = fromTemplateJson; }
        public List<NodeProcessInfoDTO> getNodeProcessInfoDTOList() { return nodeProcessInfoDTOList; }
        public void setNodeProcessInfoDTOList(List<NodeProcessInfoDTO> nodeProcessInfoDTOList) { this.nodeProcessInfoDTOList = nodeProcessInfoDTOList; }
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
    }

    /**
     * 流程扩展VO
     */
    public static class DeployExtendVO {
        private String categoryId;
        private String createBy;
        private String createByName;
        private String createTime;
        private Boolean deployCancel;
        private String deployDesc;
        private String deployId;
        private String deployName;
        private List<Object> deployRoleRelVOS;
        private Integer deploySort;
        private String deployType;
        private String deployVersion;
        private Boolean isRefusalWrite;
        private String reProcdefId;
        private Boolean release;
        private String tableFormId;
        private String updateBy;
        private String updateName;
        private String updateTime;
        private String versionName;
        // 以下字段来自 getDefinitionInfo 接口返回
        private List<Object> componentJson;
        private String nodeLinkId;
        private List<Object> bpmnNodes;
        private List<Object> nodeLinks;
        private List<Object> nodeExtendVOList;
        private List<Object> formTemplateVOList;
        private Boolean isEnable;

        // Getters and Setters
        public String getCategoryId() { return categoryId; }
        public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
        public String getCreateBy() { return createBy; }
        public void setCreateBy(String createBy) { this.createBy = createBy; }
        public String getCreateByName() { return createByName; }
        public void setCreateByName(String createByName) { this.createByName = createByName; }
        public String getCreateTime() { return createTime; }
        public void setCreateTime(String createTime) { this.createTime = createTime; }
        public Boolean getDeployCancel() { return deployCancel; }
        public void setDeployCancel(Boolean deployCancel) { this.deployCancel = deployCancel; }
        public String getDeployDesc() { return deployDesc; }
        public void setDeployDesc(String deployDesc) { this.deployDesc = deployDesc; }
        public String getDeployId() { return deployId; }
        public void setDeployId(String deployId) { this.deployId = deployId; }
        public String getDeployName() { return deployName; }
        public void setDeployName(String deployName) { this.deployName = deployName; }
        public List<Object> getDeployRoleRelVOS() { return deployRoleRelVOS; }
        public void setDeployRoleRelVOS(List<Object> deployRoleRelVOS) { this.deployRoleRelVOS = deployRoleRelVOS; }
        public Integer getDeploySort() { return deploySort; }
        public void setDeploySort(Integer deploySort) { this.deploySort = deploySort; }
        public String getDeployType() { return deployType; }
        public void setDeployType(String deployType) { this.deployType = deployType; }
        public String getDeployVersion() { return deployVersion; }
        public void setDeployVersion(String deployVersion) { this.deployVersion = deployVersion; }
        public Boolean getIsRefusalWrite() { return isRefusalWrite; }
        public void setIsRefusalWrite(Boolean isRefusalWrite) { this.isRefusalWrite = isRefusalWrite; }
        public String getReProcdefId() { return reProcdefId; }
        public void setReProcdefId(String reProcdefId) { this.reProcdefId = reProcdefId; }
        public Boolean getRelease() { return release; }
        public void setRelease(Boolean release) { this.release = release; }
        public String getTableFormId() { return tableFormId; }
        public void setTableFormId(String tableFormId) { this.tableFormId = tableFormId; }
        public String getUpdateBy() { return updateBy; }
        public void setUpdateBy(String updateBy) { this.updateBy = updateBy; }
        public String getUpdateName() { return updateName; }
        public void setUpdateName(String updateName) { this.updateName = updateName; }
        public String getUpdateTime() { return updateTime; }
        public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }
        public String getVersionName() { return versionName; }
        public void setVersionName(String versionName) { this.versionName = versionName; }
        
        // Getters and Setters for additional fields
        public List<Object> getComponentJson() { return componentJson; }
        public void setComponentJson(List<Object> componentJson) { this.componentJson = componentJson; }
        public String getNodeLinkId() { return nodeLinkId; }
        public void setNodeLinkId(String nodeLinkId) { this.nodeLinkId = nodeLinkId; }
        public List<Object> getBpmnNodes() { return bpmnNodes; }
        public void setBpmnNodes(List<Object> bpmnNodes) { this.bpmnNodes = bpmnNodes; }
        public List<Object> getNodeLinks() { return nodeLinks; }
        public void setNodeLinks(List<Object> nodeLinks) { this.nodeLinks = nodeLinks; }
        public List<Object> getNodeExtendVOList() { return nodeExtendVOList; }
        public void setNodeExtendVOList(List<Object> nodeExtendVOList) { this.nodeExtendVOList = nodeExtendVOList; }
        public List<Object> getFormTemplateVOList() { return formTemplateVOList; }
        public void setFormTemplateVOList(List<Object> formTemplateVOList) { this.formTemplateVOList = formTemplateVOList; }
        public Boolean getIsEnable() { return isEnable; }
        public void setIsEnable(Boolean isEnable) { this.isEnable = isEnable; }
    }

    /**
     * 节点流程信息DTO
     */
    public static class NodeProcessInfoDTO {
        private String completionCondition;
        private String hiFlowElementId;
        private Boolean isCurrent;
        private Boolean isSequential;
        private String name;
        private Object nodeExtendVO;
        private List<NodeRecordVO> nodeRecordVOList;
        private String type;

        // Getters and Setters
        public String getCompletionCondition() { return completionCondition; }
        public void setCompletionCondition(String completionCondition) { this.completionCondition = completionCondition; }
        public String getHiFlowElementId() { return hiFlowElementId; }
        public void setHiFlowElementId(String hiFlowElementId) { this.hiFlowElementId = hiFlowElementId; }
        public Boolean getIsCurrent() { return isCurrent; }
        public void setIsCurrent(Boolean isCurrent) { this.isCurrent = isCurrent; }
        public Boolean getIsSequential() { return isSequential; }
        public void setIsSequential(Boolean isSequential) { this.isSequential = isSequential; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Object getNodeExtendVO() { return nodeExtendVO; }
        public void setNodeExtendVO(Object nodeExtendVO) { this.nodeExtendVO = nodeExtendVO; }
        public List<NodeRecordVO> getNodeRecordVOList() { return nodeRecordVOList; }
        public void setNodeRecordVOList(List<NodeRecordVO> nodeRecordVOList) { this.nodeRecordVOList = nodeRecordVOList; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    /**
     * 节点记录VO
     */
    public static class NodeRecordVO {
        private String approvalResult;
        private String comment;
        private String departmentId;
        private String endTime;
        private List<String> fromJson;
        private List<Object> fromPermissionJson;
        private Boolean isComplete;
        private String scope;
        private String startTime;
        private String taskId;
        private String type;
        private String userId;
        private String userName;
        private String variable;

        // Getters and Setters
        public String getApprovalResult() { return approvalResult; }
        public void setApprovalResult(String approvalResult) { this.approvalResult = approvalResult; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
        public String getDepartmentId() { return departmentId; }
        public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
        public String getEndTime() { return endTime; }
        public void setEndTime(String endTime) { this.endTime = endTime; }
        public List<String> getFromJson() { return fromJson; }
        public void setFromJson(List<String> fromJson) { this.fromJson = fromJson; }
        public List<Object> getFromPermissionJson() { return fromPermissionJson; }
        public void setFromPermissionJson(List<Object> fromPermissionJson) { this.fromPermissionJson = fromPermissionJson; }
        public Boolean getIsComplete() { return isComplete; }
        public void setIsComplete(Boolean isComplete) { this.isComplete = isComplete; }
        public String getScope() { return scope; }
        public void setScope(String scope) { this.scope = scope; }
        public String getStartTime() { return startTime; }
        public void setStartTime(String startTime) { this.startTime = startTime; }
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
        public String getVariable() { return variable; }
        public void setVariable(String variable) { this.variable = variable; }
    }

    /**
     * 任务历史查询请求
     */
    public static class TaskHistoryQueryRequest {
        private String definitionName;
        private String endTime;
        private List<String> originatorUserId;
        private String queryType;  // handle: 我处理的, originate: 我发起的
        private String startTime;
        private Boolean updateTimeSort;
        private String userId;

        // Getters and Setters
        public String getDefinitionName() { return definitionName; }
        public void setDefinitionName(String definitionName) { this.definitionName = definitionName; }
        public String getEndTime() { return endTime; }
        public void setEndTime(String endTime) { this.endTime = endTime; }
        public List<String> getOriginatorUserId() { return originatorUserId; }
        public void setOriginatorUserId(List<String> originatorUserId) { this.originatorUserId = originatorUserId; }
        public String getQueryType() { return queryType; }
        public void setQueryType(String queryType) { this.queryType = queryType; }
        public String getStartTime() { return startTime; }
        public void setStartTime(String startTime) { this.startTime = startTime; }
        public Boolean getUpdateTimeSort() { return updateTimeSort; }
        public void setUpdateTimeSort(Boolean updateTimeSort) { this.updateTimeSort = updateTimeSort; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
    }
}
