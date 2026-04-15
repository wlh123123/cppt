package cn.zhijiaoqiao.cppt.ai;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * AI 配置（阶段 A/B）：
 * - 不绑定任何厂商，采用 OpenAI-compatible Chat Completions 协议
 * - 通过配置切换 baseUrl/model/apiKey 即可替换模型服务
 */
@Data
@ConfigurationProperties(prefix = "cppt.ai")
public class AiProperties {
  private boolean enabled = false;
  private String baseUrl = "";
  private String apiKey = "";
  private String model = "";
  private int timeoutMs = 60000;
  private int maxRetries = 1;
}

