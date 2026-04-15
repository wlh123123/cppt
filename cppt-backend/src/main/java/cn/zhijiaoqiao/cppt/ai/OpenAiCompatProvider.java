package cn.zhijiaoqiao.cppt.ai;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URI;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * OpenAI-compatible Provider（阶段 A/B）：
 * - 通过 /v1/chat/completions 调用模型
 * - 支持绝大多数兼容服务（云厂商、本地 vLLM）
 *
 * 注意：不同兼容服务对 response_format 支持不一，因此此处采用“提示词强约束 JSON + 解析校验”的通用策略。
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "cppt.ai", name = "enabled", havingValue = "true")
public class OpenAiCompatProvider implements AiProvider {
  private final AiProperties props;
  private final ObjectMapper objectMapper;

  @Override
  public String chatToJson(String systemPrompt, String userPrompt) {
    ensureConfigured();
    String url = join(props.getBaseUrl(), "/v1/chat/completions");
    ObjectNode req = objectMapper.createObjectNode();
    req.put("model", props.getModel());
    req.put("temperature", 0.3);

    ArrayNode messages = objectMapper.createArrayNode();
    ObjectNode sys = objectMapper.createObjectNode();
    sys.put("role", "system");
    sys.put("content", systemPrompt == null ? "" : systemPrompt);
    ObjectNode usr = objectMapper.createObjectNode();
    usr.put("role", "user");
    usr.put("content", userPrompt == null ? "" : userPrompt);
    messages.add(sys);
    messages.add(usr);
    req.set("messages", messages);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("Authorization", "Bearer " + props.getApiKey());

    HttpEntity<String> entity;
    try {
      entity = new HttpEntity<>(objectMapper.writeValueAsString(req), headers);
    } catch (Exception e) {
      throw new BusinessException(50080, "AI 请求构造失败");
    }

    ResponseEntity<String> res;
    try {
      res = rest().postForEntity(URI.create(url), entity, String.class);
    } catch (Exception e) {
      throw new BusinessException(50081, "AI 请求失败：" + (e.getMessage() == null ? "" : e.getMessage()));
    }

    String body = res.getBody();
    JsonNode root;
    try {
      root = body == null ? null : objectMapper.readTree(body);
    } catch (Exception e) {
      throw new BusinessException(50082, "AI 响应解析失败");
    }
    JsonNode content = root == null ? null : root.at("/choices/0/message/content");
    String out = content == null || content.isNull() ? "" : content.asText("");
    if (out.trim().isEmpty()) throw new BusinessException(50083, "AI 响应为空");
    return out;
  }

  private void ensureConfigured() {
    if (props == null || !props.isEnabled()) throw new BusinessException(50070, "AI 未开启");
    if (props.getBaseUrl() == null || props.getBaseUrl().trim().isEmpty()) throw new BusinessException(50071, "AI baseUrl 未配置");
    if (props.getApiKey() == null || props.getApiKey().trim().isEmpty()) throw new BusinessException(50072, "AI apiKey 未配置");
    if (props.getModel() == null || props.getModel().trim().isEmpty()) throw new BusinessException(50073, "AI model 未配置");
  }

  private RestTemplate rest() {
    return new RestTemplateBuilder()
        .setConnectTimeout(Duration.ofMillis(props.getTimeoutMs()))
        .setReadTimeout(Duration.ofMillis(props.getTimeoutMs()))
        .build();
  }

  private String join(String base, String path) {
    String b = String.valueOf(base == null ? "" : base).trim();
    String p = String.valueOf(path == null ? "" : path).trim();
    if (b.endsWith("/")) b = b.substring(0, b.length() - 1);
    if (!p.startsWith("/")) p = "/" + p;
    return b + p;
  }
}

