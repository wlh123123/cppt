package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.service.ReportInstanceService;
import cn.zhijiaoqiao.cppt.support.Authz;
import cn.zhijiaoqiao.cppt.support.RequestUser;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/report-instances")
public class ReportInstanceController {
  private final ReportInstanceService service;

  public ReportInstanceController(ReportInstanceService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<JsonNode>> list(
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String dimension,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String studentId,
      @RequestParam(required = false) Integer isBatch,
      @RequestParam(required = false) String batchId
  ) {
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      if (studentId != null && !studentId.trim().isEmpty() && !uid.equals(studentId.trim())) throw new BusinessException(40310, "无权限");
      // 学生端只允许查看自己的、已发放（issued）的报告，避免“未发放报告提前可见”。
      return ApiResponse.ok(service.list(type, dimension, "issued", q, uid, isBatch, batchId));
    }
    Authz.requireTeacher();
    return ApiResponse.ok(service.list(type, dimension, status, q, studentId, isBatch, batchId));
  }

  @GetMapping("/{id}")
  public ApiResponse<JsonNode> get(@PathVariable String id) {
    JsonNode r = service.get(id);
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      if (r == null) return ApiResponse.ok(null);
      if (!uid.equals(r.path("studentId").asText(""))) throw new BusinessException(40310, "无权限");
      if (!"issued".equalsIgnoreCase(r.path("status").asText(""))) throw new BusinessException(40311, "报告未发放");
    } else {
      Authz.requireTeacher();
    }
    return ApiResponse.ok(r);
  }

  @PostMapping("/upsert")
  public ApiResponse<Void> upsert(@RequestBody JsonNode report) {
    Authz.requireTeacher();
    service.upsert(report);
    return ApiResponse.ok(null);
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable String id) {
    Authz.requireTeacher();
    service.delete(id);
    return ApiResponse.ok(null);
  }

  /**
   * 重新生成报告（需求文档 5.1.3.4）。
   */
  @PostMapping("/{id}/regenerate")
  public ApiResponse<Void> regenerate(@PathVariable String id) {
    Authz.requireTeacher();
    service.regenerate(id);
    return ApiResponse.ok(null);
  }

  /**
   * 下载报告 PDF（需求文档 5.2.1.3）。
   */
  @GetMapping("/{id}/pdf")
  public ResponseEntity<byte[]> pdf(@PathVariable String id) {
    JsonNode r = service.get(id);
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      if (r == null) throw new BusinessException(40410, "报告不存在");
      if (!uid.equals(r.path("studentId").asText(""))) throw new BusinessException(40310, "无权限");
      if (!"issued".equalsIgnoreCase(r.path("status").asText(""))) throw new BusinessException(40311, "报告未发放");
    } else {
      Authz.requireTeacher();
    }
    byte[] bytes = service.exportPdf(id);
    String filename = "report-" + String.valueOf(id == null ? "" : id).trim() + ".pdf";
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(MediaType.APPLICATION_PDF)
        .body(bytes);
  }
}
