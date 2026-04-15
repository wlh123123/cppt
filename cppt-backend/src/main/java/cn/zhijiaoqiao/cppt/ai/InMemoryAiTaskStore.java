package cn.zhijiaoqiao.cppt.ai;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 阶段 B：后台生成任务存储（内存版，便于快速闭环验收）。
 *
 * - taskId: UUID
 * - status: pending/running/succeeded/failed
 * - progress: 0~100
 *
 * 后续如需跨进程/重启保留任务，可替换为 Redis/DB 实现，API 不变。
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "cppt.ai", name = "enabled", havingValue = "true")
public class InMemoryAiTaskStore implements AiTaskStore {
  private final AiQuestionService aiQuestionService;
  private final ObjectMapper objectMapper;
  private final Map<String, ObjectNode> store = new ConcurrentHashMap<>();
  private final ExecutorService pool = Executors.newFixedThreadPool(2);

  @Override
  public String create(ObjectNode request) {
    String id = UUID.randomUUID().toString().replace("-", "");
    ObjectNode t = objectMapper.createObjectNode();
    t.put("taskId", id);
    t.put("status", "pending");
    t.put("progress", 0);
    t.set("result", objectMapper.nullNode());
    t.put("error", "");
    store.put(id, t);

    pool.submit(() -> runTask(id, request));
    return id;
  }

  @Override
  public ObjectNode get(String taskId) {
    String id = String.valueOf(taskId == null ? "" : taskId).trim();
    if (id.isEmpty()) throw new BusinessException(40090, "taskId 不能为空");
    ObjectNode t = store.get(id);
    if (t == null) throw new BusinessException(40490, "任务不存在");
    return t;
  }

  private void runTask(String id, ObjectNode req) {
    ObjectNode t = store.get(id);
    if (t == null) return;
    try {
      t.put("status", "running");
      t.put("progress", 5);
      // 进度定义对齐文档建议：10-30 素材解析；30-90 LLM；这里只做最小可用近似
      t.put("progress", 20);
      ObjectNode draft = aiQuestionService.generateDraft(req);
      t.put("progress", 95);
      t.set("result", draft);
      t.put("status", "succeeded");
      t.put("progress", 100);
    } catch (Exception e) {
      t.put("status", "failed");
      t.put("progress", 100);
      t.put("error", e.getMessage() == null ? "任务失败" : e.getMessage());
    }
  }
}

