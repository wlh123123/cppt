package cn.zhijiaoqiao.cppt.bootstrap;

import cn.zhijiaoqiao.cppt.service.ReportTemplateService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ReportTemplateSeedRunner implements CommandLineRunner {
  private final ReportTemplateService service;

  public ReportTemplateSeedRunner(ReportTemplateService service) {
    this.service = service;
  }

  @Override
  public void run(String... args) {
    service.ensureSeeded();
  }
}

