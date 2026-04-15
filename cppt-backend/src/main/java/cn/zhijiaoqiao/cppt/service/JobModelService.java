package cn.zhijiaoqiao.cppt.service;

import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelListItemDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelAbilityDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionDetailDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelUpdateReq;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionUpdateReq;
import java.util.List;

public interface JobModelService {
  List<JobModelListItemDto> list(String q, String enabled, String type);

  JobModelVersionDetailDto createModel(String name, String jobId, String jobName, String modelType, String versionNo, Boolean enabled,
      List<JobModelAbilityDto> abilities);

  void updateModel(Long modelId, JobModelUpdateReq req);

  Long copyModel(Long fromModelId, String name, String versionNo);

  void deleteModel(Long modelId);

  JobModelVersionDetailDto getVersion(Long versionId);

  JobModelVersionDetailDto updateVersion(Long versionId, JobModelVersionUpdateReq req);

  void ensureSeeded();
}
