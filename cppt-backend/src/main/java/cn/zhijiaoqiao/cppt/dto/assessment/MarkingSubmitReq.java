package cn.zhijiaoqiao.cppt.dto.assessment;

import com.fasterxml.jackson.databind.JsonNode;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarkingSubmitReq {
  private String graderId;

  @NotNull
  private JsonNode scores;

  private String comment;
}
