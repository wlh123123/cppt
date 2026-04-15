package cn.zhijiaoqiao.cppt.dto.jobmodel;

import java.util.List;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JobModelCreateReq {
  @NotBlank
  private String name;

  private String jobId;
  private String jobName;
  private String modelType;
  private String versionNo;
  private Boolean enabled;

  private List<JobModelAbilityDto> abilities;
}

