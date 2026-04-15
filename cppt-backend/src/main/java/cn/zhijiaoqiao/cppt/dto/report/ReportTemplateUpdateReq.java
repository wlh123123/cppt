package cn.zhijiaoqiao.cppt.dto.report;

import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReportTemplateUpdateReq {
  private String name;

  @NotNull
  private List<ReportTemplateComponentDto> components;
}

