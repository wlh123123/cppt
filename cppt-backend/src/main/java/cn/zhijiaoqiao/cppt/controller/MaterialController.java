package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.material.MaterialRefDto;
import cn.zhijiaoqiao.cppt.material.MaterialTextDto;
import cn.zhijiaoqiao.cppt.material.MaterialTextService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 阶段 C：素材桥接 API（对前端稳定，不直接暴露素材中心实现细节）。
 */
@RestController
@RequestMapping("/api/materials")
public class MaterialController {
  private final MaterialTextService service;

  public MaterialController(MaterialTextService service) {
    this.service = service;
  }

  /**
   * 素材搜索：用于题库 AI 配置弹窗“按素材出题”选择素材。
   */
  @GetMapping
  public ApiResponse<List<MaterialRefDto>> search(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String courseId,
      @RequestParam(required = false) String path,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer pageSize
  ) {
    return ApiResponse.ok(service.search(q, courseId, path, page, pageSize));
  }

  /**
   * 解析素材文本：返回 summary/excerpts，用于 AI prompt 拼装。
   */
  @PostMapping("/resolve-text")
  public ApiResponse<List<MaterialTextDto>> resolveText(@RequestBody JsonNode body) {
    List<String> ids = new ArrayList<>();
    if (body != null && body.has("refIds") && body.get("refIds").isArray()) {
      for (JsonNode x : body.get("refIds")) {
        if (x == null || x.isNull()) continue;
        String v = x.asText("");
        if (!v.trim().isEmpty()) ids.add(v.trim());
      }
    }
    return ApiResponse.ok(service.resolveText(ids));
  }

  /**
   * 预解析：当前实现为同步 resolve；后续可切换为异步队列。
   */
  @PostMapping("/prewarm")
  public ApiResponse<List<MaterialTextDto>> prewarm(@RequestBody JsonNode body) {
    List<String> ids = new ArrayList<>();
    if (body != null && body.has("refIds") && body.get("refIds").isArray()) {
      for (JsonNode x : body.get("refIds")) {
        if (x == null || x.isNull()) continue;
        String v = x.asText("");
        if (!v.trim().isEmpty()) ids.add(v.trim());
      }
    }
    return ApiResponse.ok(service.prewarm(ids));
  }
}

