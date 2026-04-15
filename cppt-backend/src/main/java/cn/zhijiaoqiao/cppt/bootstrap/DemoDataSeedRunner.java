package cn.zhijiaoqiao.cppt.bootstrap;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataSeedRunner implements ApplicationRunner {
  private final DemoDataSeeder seeder;

  @Value("${cppt.demo.seed.enabled:false}")
  private boolean enabled;

  @Override
  public void run(ApplicationArguments args) {
    if (!enabled) return;
    seeder.seedIfEmpty();
  }
}

