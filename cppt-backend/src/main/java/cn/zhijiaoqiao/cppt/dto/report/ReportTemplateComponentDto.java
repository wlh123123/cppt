package cn.zhijiaoqiao.cppt.dto.report;

import lombok.Data;

@Data
public class ReportTemplateComponentDto {
  private Long id;
  private String defId;
  private String title;
  private String desc;
  private String theme;
  private String chart;
  private Boolean hidden;
}

