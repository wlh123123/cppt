package cn.zhijiaoqiao.cppt.dto.assessment;

import com.fasterxml.jackson.databind.JsonNode;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AttemptSubmitReq {
  @NotBlank
  private String userId;

  @NotNull
  private JsonNode responses;
}

