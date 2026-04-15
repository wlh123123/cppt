package cn.zhijiaoqiao.cppt.dto.assessment;

import com.fasterxml.jackson.databind.JsonNode;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssessmentUpsertReq {
  @NotBlank
  private String id;

  @NotBlank
  private String name;

  @NotBlank
  private String type;

  private Boolean required;

  @NotBlank
  private String scope;

  @NotBlank
  private String status;

  @NotBlank
  private String testType;

  @NotBlank
  private String testId;

  @NotBlank
  private String testName;

  private String startAt;
  private String endAt;

  private Boolean needMarking;

  @NotNull
  private JsonNode participants;

  private JsonNode raw;
}
