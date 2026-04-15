package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelCopyReq;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelCreateReq;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelListItemDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelUpdateReq;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionDetailDto;
import cn.zhijiaoqiao.cppt.service.JobModelService;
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
@RequestMapping("/api/job-models")
public class JobModelController {
  private final JobModelService service;

  public JobModelController(JobModelService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<JobModelListItemDto>> list(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String enabled,
      @RequestParam(required = false) String type
  ) {
    service.ensureSeeded();
    return ApiResponse.ok(service.list(q, enabled, type));
  }

  @PostMapping
  public ApiResponse<JobModelVersionDetailDto> create(@Valid @RequestBody JobModelCreateReq req) {
    return ApiResponse.ok(service.createModel(
        req.getName(),
        req.getJobId(),
        req.getJobName(),
        req.getModelType(),
        req.getVersionNo(),
        req.getEnabled(),
        req.getAbilities()
    ));
  }

  @PutMapping("/{modelId}")
  public ApiResponse<Void> update(@PathVariable Long modelId, @RequestBody JobModelUpdateReq req) {
    service.updateModel(modelId, req);
    return ApiResponse.ok(null);
  }

  @PostMapping("/{modelId}/copy")
  public ApiResponse<Long> copy(@PathVariable Long modelId, @Valid @RequestBody JobModelCopyReq req) {
    return ApiResponse.ok(service.copyModel(modelId, req.getName(), req.getVersionNo()));
  }

  @DeleteMapping("/{modelId}")
  public ApiResponse<Void> delete(@PathVariable Long modelId) {
    service.deleteModel(modelId);
    return ApiResponse.ok(null);
  }
}
