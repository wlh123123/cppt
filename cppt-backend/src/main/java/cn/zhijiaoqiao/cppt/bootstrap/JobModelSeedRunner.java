package cn.zhijiaoqiao.cppt.bootstrap;

import cn.zhijiaoqiao.cppt.service.JobModelService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class JobModelSeedRunner implements CommandLineRunner {
  private final JobModelService service;

  public JobModelSeedRunner(JobModelService service) {
    this.service = service;
  }

  @Override
  public void run(String... args) {
    service.ensureSeeded();
  }
}

