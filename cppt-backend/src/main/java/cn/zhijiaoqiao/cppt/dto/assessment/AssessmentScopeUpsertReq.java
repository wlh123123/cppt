package cn.zhijiaoqiao.cppt.dto.assessment;

import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssessmentScopeUpsertReq {
  @NotNull
  private List<Rule> rules;

  @Data
  public static class Rule {
    private String ruleType;
    private Long refId;
    private String refKey;
  }
}

