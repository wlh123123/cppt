package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.assessment.MarkingSubmitReq;
import cn.zhijiaoqiao.cppt.dto.assessment.MarkingTaskListItemDto;
import cn.zhijiaoqiao.cppt.service.MarkingService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marking-tasks")
public class MarkingTaskController {
  private final MarkingService service;

  public MarkingTaskController(MarkingService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<MarkingTaskListItemDto>> list(@RequestParam(required = false) String status) {
    return ApiResponse.ok(service.listTasks(status));
  }

  @GetMapping("/{taskId}")
  public ApiResponse<JsonNode> detail(@PathVariable Long taskId) {
    return ApiResponse.ok(service.getTaskDetail(taskId));
  }

  @PostMapping("/{taskId}/claim")
  public ApiResponse<JsonNode> claim(@PathVariable Long taskId, @RequestParam(required = false) String graderId) {
    return ApiResponse.ok(service.claimTask(taskId, graderId));
  }

  /**
   * 阅卷工作台：评分输入的延迟保存（不改变任务状态）。
   */
  @PostMapping("/{taskId}/draft")
  public ApiResponse<JsonNode> draft(@PathVariable Long taskId, @Valid @RequestBody MarkingSubmitReq req) {
    return ApiResponse.ok(service.saveDraft(taskId, req));
  }

  /**
   * 重新批阅：将任务恢复为 pending，并清空已保存的主观题评分。
   */
  @PostMapping("/{taskId}/reset")
  public ApiResponse<Void> reset(@PathVariable Long taskId) {
    service.resetToPending(taskId);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{taskId}/submit")
  public ApiResponse<Void> submit(@PathVariable Long taskId, @Valid @RequestBody MarkingSubmitReq req) {
    service.submitMarking(taskId, req);
    return ApiResponse.ok(null);
  }
}
