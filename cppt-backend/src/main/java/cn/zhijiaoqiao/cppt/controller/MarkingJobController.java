package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.common.PageResp;
import cn.zhijiaoqiao.cppt.service.MarkingService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marking-jobs")
public class MarkingJobController {
  private final MarkingService service;

  public MarkingJobController(MarkingService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<PageResp<JsonNode>> page(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String dateStart,
      @RequestParam(required = false) String dateEnd,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer pageSize,
      @RequestParam(required = false) String sortKey,
      @RequestParam(required = false) String sortDir) {
    return ApiResponse.ok(service.pageJobs(q, status, type, dateStart, dateEnd, page, pageSize, sortKey, sortDir));
  }

  @GetMapping("/{assessmentId}")
  public ApiResponse<JsonNode> overview(@PathVariable String assessmentId) {
    return ApiResponse.ok(service.getJobOverview(assessmentId));
  }

  @GetMapping("/{assessmentId}/candidates")
  public ApiResponse<PageResp<JsonNode>> candidates(
      @PathVariable String assessmentId,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer pageSize,
      @RequestParam(required = false) String sortKey,
      @RequestParam(required = false) String sortDir) {
    return ApiResponse.ok(service.pageCandidates(assessmentId, q, status, page, pageSize, sortKey, sortDir));
  }
}

