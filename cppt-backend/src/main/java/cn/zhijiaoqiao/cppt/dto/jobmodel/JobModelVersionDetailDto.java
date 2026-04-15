package cn.zhijiaoqiao.cppt.dto.jobmodel;

import java.util.List;
import lombok.Data;
import com.fasterxml.jackson.databind.JsonNode;

@Data
public class JobModelVersionDetailDto {
  private Long modelId;
  private Long versionId;
  private String modelName;
  private String jobName;
  private String versionNo;
  private Boolean enabled;
  private JsonNode interestProfile;
  private Integer abilityCount;
  private List<JobModelAbilityDto> abilities;
}
