package cn.zhijiaoqiao.cppt.material;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * 素材中心 HTTP 适配器：
 * - 通过配置指定 baseUrl + path，即可对接任意素材中心服务
 * - 由于“素材中心接口清单”可能后置确定，这里只做最通用的 JSON 约定解析
 *
 * 约定（可通过网关/素材中心调整为该格式）：
 * - 搜索：返回数组或 {data:[...]}
 * - 批量下载：返回对象或 {data:{refId:url}}
 * - 批量文本：返回数组或 {data:[...]}
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "cppt.material-center", name = "enabled", havingValue = "true")
public class HttpMaterialCenterAdapter implements MaterialCenterAdapter {
  private final MaterialCenterProperties props;
  private final ObjectMapper objectMapper;

  @Override
  public boolean configured() {
    return props != null && props.isEnabled() && props.getBaseUrl() != null && !props.getBaseUrl().trim().isEmpty();
  }

  @Override
  public List<MaterialRefDto> search(String q, String courseId, String path, Integer page, Integer pageSize) {
    ensureConfigured();
    if (props.getSearchPath() == null || props.getSearchPath().trim().isEmpty()) {
      throw new BusinessException(50031, "素材中心未配置 searchPath");
    }
    String url = UriComponentsBuilder.fromHttpUrl(join(props.getBaseUrl(), props.getSearchPath()))
        .queryParam("q", q == null ? "" : q)
        .queryParam("courseId", courseId == null ? "" : courseId)
        .queryParam("path", path == null ? "" : path)
        .queryParam("page", page == null ? "" : page)
        .queryParam("pageSize", pageSize == null ? "" : pageSize)
        .build()
        .toUriString();

    ResponseEntity<String> res = rest().getForEntity(url, String.class);
    JsonNode root = parse(res.getBody());
    JsonNode arr = root;
    if (root != null && root.isObject() && root.has("data")) arr = root.get("data");
    List<MaterialRefDto> out = new ArrayList<>();
    if (arr != null && arr.isArray()) {
      for (JsonNode n : arr) {
        MaterialRefDto d = new MaterialRefDto();
        d.setRefId(textAny(n, "refId", "id", "resourceId", "materialId", "fileId"));
        d.setName(textAny(n, "name", "title", "fileName"));
        d.setMime(textAny(n, "mime", "contentType", "type"));
        d.setUpdatedAt(textAny(n, "updatedAt", "lastModified", "updateTime"));
        d.setCourseId(textAny(n, "courseId", "course_id"));
        d.setCourseName(textAny(n, "courseName", "course_name", "course"));
        d.setPath(textAny(n, "path", "categoryPath", "dirPath", "folderPath"));
        if (d.getRefId() != null && !d.getRefId().trim().isEmpty()) out.add(d);
      }
    }
    return out;
  }

  @Override
  public Map<String, String> getDownloadUrlBatch(List<String> refIds) {
    ensureConfigured();
    if (props.getDownloadUrlBatchPath() == null || props.getDownloadUrlBatchPath().trim().isEmpty()) {
      return new HashMap<>();
    }
    String url = join(props.getBaseUrl(), props.getDownloadUrlBatchPath());
    Map<String, Object> body = new HashMap<>();
    body.put("refIds", refIds);
    HttpEntity<String> req = new HttpEntity<>(toJson(body), headers());
    ResponseEntity<String> res = rest().postForEntity(url, req, String.class);
    JsonNode root = parse(res.getBody());
    JsonNode data = root;
    if (root != null && root.isObject() && root.has("data")) data = root.get("data");
    Map<String, String> out = new HashMap<>();
    if (data != null && data.isObject()) {
      java.util.Iterator<String> it = data.fieldNames();
      while (it != null && it.hasNext()) {
        String k = it.next();
        out.put(k, data.get(k).asText(""));
      }
      return out;
    }
    if (data != null && data.isArray()) {
      for (JsonNode n : data) {
        String id = textAny(n, "refId", "id", "resourceId", "materialId", "fileId");
        String u = textAny(n, "downloadUrl", "url");
        if (id != null && !id.trim().isEmpty() && u != null && !u.trim().isEmpty()) out.put(id, u);
      }
    }
    return out;
  }

  @Override
  public Map<String, MaterialTextDto> getExtractedTextBatch(List<String> refIds) {
    ensureConfigured();
    if (props.getExtractedTextBatchPath() == null || props.getExtractedTextBatchPath().trim().isEmpty()) {
      return new HashMap<>();
    }
    String url = join(props.getBaseUrl(), props.getExtractedTextBatchPath());
    Map<String, Object> body = new HashMap<>();
    body.put("refIds", refIds);
    HttpEntity<String> req = new HttpEntity<>(toJson(body), headers());
    ResponseEntity<String> res = rest().postForEntity(url, req, String.class);
    JsonNode root = parse(res.getBody());
    JsonNode arr = root;
    if (root != null && root.isObject() && root.has("data")) arr = root.get("data");
    Map<String, MaterialTextDto> out = new HashMap<>();
    if (arr != null && arr.isArray()) {
      for (JsonNode n : arr) {
        MaterialTextDto t = new MaterialTextDto();
        t.setRefId(textAny(n, "refId", "id", "resourceId", "materialId", "fileId"));
        t.setStatus(textAny(n, "status"));
        t.setSummary(textAny(n, "summary", "summaryText"));
        t.setHash(textAny(n, "hash", "etag"));
        t.setErrorMsg(textAny(n, "errorMsg", "error"));
        if (n.has("excerpts") && n.get("excerpts").isArray()) {
          List<String> ex = new ArrayList<>();
          for (JsonNode x : n.get("excerpts")) ex.add(x.asText(""));
          t.setExcerpts(ex);
        }
        if (t.getRefId() != null && !t.getRefId().trim().isEmpty()) out.put(t.getRefId(), t);
      }
    }
    return out;
  }

  private void ensureConfigured() {
    if (!configured()) throw new BusinessException(50030, "素材中心未配置");
  }

  private RestTemplate rest() {
    return new RestTemplate();
  }

  private HttpHeaders headers() {
    HttpHeaders h = new HttpHeaders();
    h.setContentType(MediaType.APPLICATION_JSON);
    String auth = props.getAuthType() == null ? "none" : props.getAuthType().trim().toLowerCase(Locale.ROOT);
    if ("bearer".equals(auth)) {
      String token = String.valueOf(props.getBearerToken() == null ? "" : props.getBearerToken()).trim();
      if (!token.isEmpty()) h.set("Authorization", "Bearer " + token);
    }
    return h;
  }

  private String join(String base, String path) {
    String b = String.valueOf(base == null ? "" : base).trim();
    String p = String.valueOf(path == null ? "" : path).trim();
    if (b.endsWith("/")) b = b.substring(0, b.length() - 1);
    if (!p.startsWith("/")) p = "/" + p;
    return b + p;
  }

  private String toJson(Object o) {
    try {
      return objectMapper.writeValueAsString(o);
    } catch (Exception e) {
      return "{}";
    }
  }

  private JsonNode parse(String raw) {
    try {
      return raw == null ? null : objectMapper.readTree(raw);
    } catch (Exception e) {
      return null;
    }
  }

  private String textAny(JsonNode n, String... keys) {
    if (n == null || keys == null) return "";
    for (String k : keys) {
      if (k == null) continue;
      if (n.has(k) && !n.get(k).isNull()) {
        String v = n.get(k).asText("");
        if (!v.trim().isEmpty()) return v.trim();
      }
    }
    return "";
  }
}
