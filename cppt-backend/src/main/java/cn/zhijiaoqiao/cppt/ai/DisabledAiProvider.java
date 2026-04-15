package cn.zhijiaoqiao.cppt.ai;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * AI 未开启时的兜底 Provider：
 * - 保证系统可启动、接口可返回“未开启/未配置”的明确错误
 */
@Component
@ConditionalOnProperty(prefix = "cppt.ai", name = "enabled", havingValue = "false", matchIfMissing = true)
public class DisabledAiProvider implements AiProvider {
  @Override
  public String chatToJson(String systemPrompt, String userPrompt) {
    throw new BusinessException(50070, "AI 未开启");
  }
}

