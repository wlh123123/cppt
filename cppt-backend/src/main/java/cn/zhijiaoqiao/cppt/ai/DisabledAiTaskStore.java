package cn.zhijiaoqiao.cppt.ai;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * AI 未开启时的兜底任务存储：
 * - 阶段 B 的接口仍然可调用，但会返回明确的业务错误
 */
@Component
@ConditionalOnProperty(prefix = "cppt.ai", name = "enabled", havingValue = "false", matchIfMissing = true)
public class DisabledAiTaskStore implements AiTaskStore {
  @Override
  public String create(ObjectNode request) {
    throw new BusinessException(50070, "AI 未开启");
  }

  @Override
  public ObjectNode get(String taskId) {
    throw new BusinessException(50070, "AI 未开启");
  }
}

