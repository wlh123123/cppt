package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionDetailDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionUpdateReq;
import cn.zhijiaoqiao.cppt.service.JobModelService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/job-model-versions")
public class JobModelVersionController {
  private final JobModelService service;

  public JobModelVersionController(JobModelService service) {
    this.service = service;
  }

  @GetMapping("/{versionId}")
  public ApiResponse<JobModelVersionDetailDto> get(@PathVariable Long versionId) {
    service.ensureSeeded();
    return ApiResponse.ok(service.getVersion(versionId));
  }

  @PutMapping("/{versionId}")
  public ApiResponse<JobModelVersionDetailDto> update(@PathVariable Long versionId,
      @Valid @RequestBody JobModelVersionUpdateReq req) {
    service.ensureSeeded();
    return ApiResponse.ok(service.updateVersion(versionId, req));
  }
}

