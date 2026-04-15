package cn.zhijiaoqiao.cppt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import cn.zhijiaoqiao.cppt.ai.AiProperties;
import cn.zhijiaoqiao.cppt.material.MaterialCenterProperties;

@SpringBootApplication
@MapperScan("cn.zhijiaoqiao.cppt.mapper")
@EnableConfigurationProperties({AiProperties.class, MaterialCenterProperties.class})
public class CpptBackendApplication {
  public static void main(String[] args) {
    SpringApplication.run(CpptBackendApplication.class, args);
  }
}
