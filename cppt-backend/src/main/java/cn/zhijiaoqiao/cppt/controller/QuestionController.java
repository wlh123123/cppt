package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.service.QuestionService;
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

/**
 * 题库管理接口：
 * - 前端（question-bank.js）直接发送/接收题目 JSON
 * - 后端负责落库与列表筛选
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {
  private final QuestionService service;

  public QuestionController(QuestionService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<JsonNode>> list(
      @RequestParam(required = false) Long groupId,
      @RequestParam(required = false) String folderId,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String types,
      @RequestParam(required = false) String difficulties,
      @RequestParam(required = false) String sources,
      @RequestParam(required = false) String sortKey,
      @RequestParam(required = false) String sortDir
  ) {
    return ApiResponse.ok(service.list(groupId, folderId, q, types, difficulties, sources, sortKey, sortDir));
  }

  @GetMapping("/{id}")
  public ApiResponse<JsonNode> get(@PathVariable String id) {
    return ApiResponse.ok(service.get(id));
  }

  @PostMapping("/upsert")
  public ApiResponse<Void> upsert(@RequestBody JsonNode question) {
    service.upsert(question);
    return ApiResponse.ok(null);
  }

  /**
   * 系统抽题：用于试卷/作业编辑器“从题库导入-系统抽题”。
   */
  @PostMapping("/draw")
  public ApiResponse<JsonNode> draw(@RequestBody JsonNode body) {
    return ApiResponse.ok(service.draw(body));
  }

  /**
   * 引用详情：用于题库“引用次数”点击弹窗（需求文档 5.1.1.1）。
   */
  @GetMapping("/{id}/refs")
  public ApiResponse<List<JsonNode>> listRefs(@PathVariable String id) {
    return ApiResponse.ok(service.listRefs(id));
  }

  /**
   * 批量移动：用于题库“批量移动”（需求文档 5.1.1.5）。
   */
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

  /**
   * 批量复制：用于题库“批量复制”（需求文档 5.1.1.5）。
   */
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

  /**
   * 批量删除：按规则跳过“已被引用(refCount>0)”题目（需求文档 5.1.1.1 删除限制）。
   */
  @PostMapping("/batch-delete")
  public ApiResponse<JsonNode> batchDelete(@RequestBody JsonNode body) {
    List<String> ids = new ArrayList<>();
    if (body != null && body.has("ids") && body.get("ids").isArray()) {
      for (JsonNode x : body.get("ids")) {
        if (x == null || x.isNull()) continue;
        String v = x.asText("");
        if (!v.trim().isEmpty()) ids.add(v.trim());
      }
    }
    return ApiResponse.ok(service.batchDelete(ids));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable String id) {
    service.delete(id);
    return ApiResponse.ok(null);
  }
}
