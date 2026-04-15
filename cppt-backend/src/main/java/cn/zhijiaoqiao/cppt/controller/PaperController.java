package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.assessment.PaperUpsertReq;
import cn.zhijiaoqiao.cppt.service.PaperService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/papers")
public class PaperController {
  private final PaperService service;

  public PaperController(PaperService service) {
    this.service = service;
  }

  @PostMapping("/upsert")
  public ApiResponse<Void> upsert(@Valid @RequestBody PaperUpsertReq req) {
    service.upsert(req);
    return ApiResponse.ok(null);
  }

  @PostMapping("/publish")
  public ApiResponse<Void> publish(@Valid @RequestBody PaperUpsertReq req) {
    service.publish(req);
    return ApiResponse.ok(null);
  }

  /**
   * 试卷列表（用于试卷库列表页）：
   * - type: evaluation/normal
   * - status: draft/published
   * - q: 按试卷名称模糊搜索
   * - groupId/folderId: 用于分组/文件夹范围（需求文档 3.4、3.5）
   */
  @GetMapping
  public ApiResponse<List<JsonNode>> list(
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) Long groupId,
      @RequestParam(required = false) String folderId
  ) {
    return ApiResponse.ok(service.list(type, status, q, groupId, folderId));
  }

  @GetMapping("/{id}")
  public ApiResponse<JsonNode> get(@PathVariable String id) {
    return ApiResponse.ok(service.getPaper(id));
  }

  @GetMapping("/{id}/stats")
  public ApiResponse<JsonNode> stats(@PathVariable String id) {
    return ApiResponse.ok(service.getStats(id));
  }

  /**
   * 删除试卷（前端会限制仅草稿允许删除）。
   */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable String id) {
    service.delete(id);
    return ApiResponse.ok(null);
  }

  @PostMapping("/move")
  public ApiResponse<Void> move(@RequestBody JsonNode body) {
    List<String> ids = new ArrayList<>();
    if (body != null && body.has("ids") && body.get("ids").isArray()) {
      for (JsonNode x : body.get("ids")) {
        if (x == null || x.isNull()) continue;
        String v = x.asText("");
        if (!v.trim().isEmpty()) ids.add(v.trim());
      }
    }
    Long groupId = body != null && body.hasNonNull("groupId") ? body.get("groupId").asLong() : null;
    String folderId = body != null && body.has("folderId") && !body.get("folderId").isNull() ? body.get("folderId").asText(null) : null;
    service.move(ids, groupId, folderId);
    return ApiResponse.ok(null);
  }

  @PostMapping("/copy")
  public ApiResponse<List<String>> copy(@RequestBody JsonNode body) {
    List<String> ids = new ArrayList<>();
    if (body != null && body.has("ids") && body.get("ids").isArray()) {
      for (JsonNode x : body.get("ids")) {
        if (x == null || x.isNull()) continue;
        String v = x.asText("");
        if (!v.trim().isEmpty()) ids.add(v.trim());
      }
    }
    Long groupId = body != null && body.hasNonNull("groupId") ? body.get("groupId").asLong() : null;
    String folderId = body != null && body.has("folderId") && !body.get("folderId").isNull() ? body.get("folderId").asText(null) : null;
    return ApiResponse.ok(service.copy(ids, groupId, folderId));
  }
}
