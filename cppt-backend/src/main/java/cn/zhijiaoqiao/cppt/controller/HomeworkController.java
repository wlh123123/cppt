package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.service.HomeworkService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/homeworks")
public class HomeworkController {
  private final HomeworkService service;

  public HomeworkController(HomeworkService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<JsonNode>> list(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Long groupId,
      @RequestParam(required = false) String folderId
  ) {
    return ApiResponse.ok(service.list(q, status, groupId, folderId));
  }

  @GetMapping("/{id}")
  public ApiResponse<JsonNode> get(@PathVariable String id) {
    return ApiResponse.ok(service.get(id));
  }

  @PostMapping("/upsert")
  public ApiResponse<Void> upsert(@RequestBody JsonNode body) {
    service.upsert(body);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{id}/publish")
  public ApiResponse<Void> publish(@PathVariable String id) {
    service.publish(id);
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

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable String id) {
    service.delete(id);
    return ApiResponse.ok(null);
  }
}
