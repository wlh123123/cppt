package cn.zhijiaoqiao.cppt.dto.jobmodel;

import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.Data;
import com.fasterxml.jackson.databind.JsonNode;

@Data
public class JobModelVersionUpdateReq {
  private String modelName;
  private String jobName;
  private String versionNo;
  private Boolean enabled;
  private JsonNode interestProfile;

  @NotNull
  private List<JobModelAbilityDto> abilities;
}
