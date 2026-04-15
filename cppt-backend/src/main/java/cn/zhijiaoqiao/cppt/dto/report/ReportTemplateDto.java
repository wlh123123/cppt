package cn.zhijiaoqiao.cppt.dto.report;

import java.util.List;
import lombok.Data;

@Data
public class ReportTemplateDto {
  private Long id;
  private String name;
  private String type;
  private String dimension;
  private Boolean isDefault;
  private String createdAt;
  private String updatedAt;
  private List<ReportTemplateComponentDto> components;
}

