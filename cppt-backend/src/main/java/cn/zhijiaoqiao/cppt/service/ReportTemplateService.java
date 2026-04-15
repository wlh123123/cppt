package cn.zhijiaoqiao.cppt.service;

import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateDto;
import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateUpdateReq;
import java.util.List;

public interface ReportTemplateService {
  List<ReportTemplateDto> list(String type, String dimension, String q);

  ReportTemplateDto get(Long id);

  ReportTemplateDto create(String name, String type, String dimension);

  ReportTemplateDto update(Long id, ReportTemplateUpdateReq req);

  void setDefault(Long id);

  void cancelDefault(Long id);

  void delete(Long id);

  void ensureSeeded();
}
