package cn.zhijiaoqiao.cppt.dto.report;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReportTemplateCreateReq {
  @NotBlank
  private String name;

  @NotBlank
  private String type;

  @NotBlank
  private String dimension;
}

