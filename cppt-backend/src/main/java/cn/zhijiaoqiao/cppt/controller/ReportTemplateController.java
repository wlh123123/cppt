package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateCreateReq;
import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateDto;
import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateUpdateReq;
import cn.zhijiaoqiao.cppt.service.ReportTemplateService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/report-templates")
public class ReportTemplateController {
  private final ReportTemplateService service;

  public ReportTemplateController(ReportTemplateService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<ReportTemplateDto>> list(
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String dimension,
      @RequestParam(required = false) String q
  ) {
    return ApiResponse.ok(service.list(type, dimension, q));
  }

  @GetMapping("/{id}")
  public ApiResponse<ReportTemplateDto> get(@PathVariable Long id) {
    return ApiResponse.ok(service.get(id));
  }

  @PostMapping
  public ApiResponse<ReportTemplateDto> create(@Valid @RequestBody ReportTemplateCreateReq req) {
    return ApiResponse.ok(service.create(req.getName(), req.getType(), req.getDimension()));
  }

  @PutMapping("/{id}")
  public ApiResponse<ReportTemplateDto> update(@PathVariable Long id, @Valid @RequestBody ReportTemplateUpdateReq req) {
    return ApiResponse.ok(service.update(id, req));
  }

  @PostMapping("/{id}/set-default")
  public ApiResponse<Void> setDefault(@PathVariable Long id) {
    service.setDefault(id);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{id}/cancel-default")
  public ApiResponse<Void> cancelDefault(@PathVariable Long id) {
    service.cancelDefault(id);
    return ApiResponse.ok(null);
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ApiResponse.ok(null);
  }
}
