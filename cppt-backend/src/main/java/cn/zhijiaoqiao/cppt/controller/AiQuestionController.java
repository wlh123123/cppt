package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.ai.AiQuestionService;
import cn.zhijiaoqiao.cppt.ai.AiTaskStore;
import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 出题（阶段 A/B）：
 * - A：同步生成 /generate
 * - B：后台生成 tasks + 轮询进度
 */
@RestController
@RequestMapping("/api/ai/questions")
public class AiQuestionController {
  private final AiQuestionService service;
  private final AiTaskStore taskStore;
  private final ObjectMapper objectMapper;

  public AiQuestionController(AiQuestionService service, AiTaskStore taskStore, ObjectMapper objectMapper) {
    this.service = service;
    this.taskStore = taskStore;
    this.objectMapper = objectMapper;
  }

  /**
   * 阶段 A：同步生成（“确定生成”按钮）。
   */
  @PostMapping("/generate")
  public ApiResponse<JsonNode> generate(@RequestBody JsonNode req) {
    return ApiResponse.ok(service.generateDraft(req));
  }

  /**
   * 阶段 B：创建后台任务（“后台生成”按钮）。
   */
  @PostMapping("/tasks")
  public ApiResponse<JsonNode> createTask(@RequestBody JsonNode req) {
    ObjectNode body = req != null && req.isObject() ? (ObjectNode) req : objectMapper.createObjectNode();
    String id = taskStore.create(body);
    ObjectNode out = objectMapper.createObjectNode();
    out.put("taskId", id);
    return ApiResponse.ok(out);
  }

  /**
   * 阶段 B：轮询任务状态与进度。
   */
  @GetMapping("/tasks/{taskId}")
  public ApiResponse<JsonNode> getTask(@PathVariable String taskId) {
    return ApiResponse.ok(taskStore.get(taskId));
  }
}

