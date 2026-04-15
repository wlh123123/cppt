package cn.zhijiaoqiao.cppt.material;

import cn.zhijiaoqiao.cppt.domain.entity.MaterialTextCacheEntity;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.MaterialTextCacheMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 素材文本服务（阶段 C）：
 * - 对外提供 resolve-text/prewarm
 * - 内部优先使用素材中心“已抽取文本”（若提供），否则走下载+解析
 * - 解析结果写入 material_text_cache，供后续命中缓存加速
 */
@Service
@RequiredArgsConstructor
public class MaterialTextService {
  private final MaterialCenterAdapter adapter;
  private final MaterialTextCacheMapper cacheMapper;
  private final MaterialTextExtractor extractor;
  private final ObjectMapper objectMapper;

  public List<MaterialRefDto> search(String q, String courseId, String path, Integer page, Integer pageSize) {
    if (adapter == null || !adapter.configured()) return Collections.emptyList();
    return adapter.search(q, courseId, path, page, pageSize);
  }

  /**
   * 解析/获取素材文本：返回每个 refId 的 status + summary/excerpts。
   *
   * 约定：
   * - 若素材中心未配置：全部 failed，但不抛异常（便于 AI 生成时“跳过素材”）
   */
  public List<MaterialTextDto> resolveText(List<String> refIds) {
    if (refIds == null || refIds.isEmpty()) return new ArrayList<>();
    List<String> ids = normalizeIds(refIds);
    if (ids.isEmpty()) return new ArrayList<>();

    Map<String, MaterialTextDto> out = new HashMap<>();
    // 1) 缓存命中（ok 且 extractedAt 非空）
    List<MaterialTextCacheEntity> cached = cacheMapper.selectList(Wrappers.lambdaQuery(MaterialTextCacheEntity.class)
        .in(MaterialTextCacheEntity::getRefId, ids));
    for (MaterialTextCacheEntity e : cached) {
      if (e == null) continue;
      if (!"ok".equalsIgnoreCase(String.valueOf(e.getStatus()))) continue;
      MaterialTextDto d = new MaterialTextDto();
      d.setRefId(e.getRefId());
      d.setStatus("ok");
      d.setSummary(e.getSummaryText());
      d.setHash(e.getHash());
      d.setErrorMsg(e.getErrorMsg());
      d.setExcerpts(parseExcerpts(e.getExcerptsJson()));
      out.put(d.getRefId(), d);
    }

    // 2) 需要解析的 refIds
    List<String> misses = new ArrayList<>();
    for (String id : ids) {
      if (!out.containsKey(id)) misses.add(id);
    }

    // 3) 未配置素材中心：返回 failed（不抛异常）
    if (adapter == null || !adapter.configured()) {
      misses.forEach(id -> out.put(id, failed(id, "素材中心未配置")));
      return asList(ids, out);
    }

    // 4) 优先尝试“素材中心已抽取文本”
    try {
      Map<String, MaterialTextDto> extracted = adapter.getExtractedTextBatch(misses);
      if (extracted != null) {
        extracted.forEach((k, v) -> {
          if (v == null) return;
          if (v.getRefId() == null || v.getRefId().trim().isEmpty()) v.setRefId(k);
          if (v.getStatus() == null || v.getStatus().trim().isEmpty()) v.setStatus("ok");
          out.put(v.getRefId(), v);
        });
      }
    } catch (Exception ignored) {
    }

    // 5) 仍未命中的：走下载+解析（PDF/Office）
    List<String> toDownload = new ArrayList<>();
    for (String id : misses) {
      if (!out.containsKey(id)) toDownload.add(id);
    }
    if (!toDownload.isEmpty()) {
      Map<String, String> urls = adapter.getDownloadUrlBatch(toDownload);
      for (String id : toDownload) {
        String url = urls == null ? "" : String.valueOf(urls.getOrDefault(id, ""));
        if (url.trim().isEmpty()) {
          out.put(id, failed(id, "素材中心未返回下载链接"));
          continue;
        }
        try (InputStream in = new URL(url).openStream()) {
          // mime 不一定能拿到；此处按 url 后缀做一个粗判
          String mime = guessMime(url);
          String text = extractor.extract(mime, in);
          MaterialTextDto d = toSummaryExcerpts(id, text);
          out.put(id, d);
          persistOk(d);
        } catch (Exception e) {
          String msg = e.getMessage() == null ? "下载或解析失败" : e.getMessage();
          out.put(id, failed(id, msg));
          persistFailed(id, msg);
        }
      }
    }

    return asList(ids, out);
  }

  /**
   * 预解析：当前实现为同步触发 resolveText 并返回结果。
   * 后续可替换为异步队列（阶段 B 的任务机制可复用）。
   */
  public List<MaterialTextDto> prewarm(List<String> refIds) {
    return resolveText(refIds);
  }

  private List<String> normalizeIds(List<String> ids) {
    List<String> out = new ArrayList<>();
    for (String x : ids) {
      String v = String.valueOf(x == null ? "" : x).trim();
      if (!v.isEmpty()) out.add(v);
    }
    return out;
  }

  private List<MaterialTextDto> asList(List<String> order, Map<String, MaterialTextDto> map) {
    List<MaterialTextDto> out = new ArrayList<>();
    for (String id : order) {
      MaterialTextDto t = map.get(id);
      if (t != null) out.add(t);
    }
    return out;
  }

  private MaterialTextDto failed(String refId, String msg) {
    MaterialTextDto d = new MaterialTextDto();
    d.setRefId(refId);
    d.setStatus("failed");
    d.setSummary("");
    d.setExcerpts(new ArrayList<>());
    d.setErrorMsg(msg);
    return d;
  }

  private List<String> parseExcerpts(String json) {
    try {
      if (json == null || json.trim().isEmpty()) return new ArrayList<>();
      ArrayNode arr = (ArrayNode) objectMapper.readTree(json);
      List<String> out = new ArrayList<>();
      arr.forEach(n -> out.add(n.asText("")));
      return out;
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  private MaterialTextDto toSummaryExcerpts(String refId, String text) {
    String raw = String.valueOf(text == null ? "" : text).trim();
    // 简化版摘要/片段策略：先按长度截取，后续可替换为“关键段落抽取/向量检索”
    String summary = raw.length() <= 800 ? raw : raw.substring(0, 800);
    List<String> excerpts = new ArrayList<>();
    int step = 900;
    for (int i = 0; i < raw.length() && excerpts.size() < 5; i += step) {
      int end = Math.min(raw.length(), i + step);
      String part = raw.substring(i, end).trim();
      if (!part.isEmpty()) excerpts.add(part);
    }
    MaterialTextDto d = new MaterialTextDto();
    d.setRefId(refId);
    d.setStatus("ok");
    d.setSummary(summary);
    d.setExcerpts(excerpts);
    return d;
  }

  private String guessMime(String url) {
    String u = url == null ? "" : url.toLowerCase();
    if (u.contains(".pdf")) return "application/pdf";
    if (u.contains(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    if (u.contains(".pptx")) return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
    throw new BusinessException(40062, "无法识别文件类型");
  }

  @Transactional
  private void persistOk(MaterialTextDto d) {
    if (d == null || d.getRefId() == null || d.getRefId().trim().isEmpty()) return;
    MaterialTextCacheEntity e = cacheMapper.selectById(d.getRefId());
    if (e == null) e = new MaterialTextCacheEntity();
    e.setRefId(d.getRefId());
    e.setStatus("ok");
    e.setHash(d.getHash());
    e.setSummaryText(d.getSummary());
    try {
      e.setExcerptsJson(objectMapper.writeValueAsString(d.getExcerpts()));
    } catch (Exception ex) {
      e.setExcerptsJson("[]");
    }
    e.setExtractedAt(LocalDateTime.now());
    e.setErrorMsg(d.getErrorMsg());
    if (cacheMapper.selectById(d.getRefId()) == null) cacheMapper.insert(e);
    else cacheMapper.updateById(e);
  }

  @Transactional
  private void persistFailed(String refId, String msg) {
    String id = String.valueOf(refId == null ? "" : refId).trim();
    if (id.isEmpty()) return;
    MaterialTextCacheEntity e = cacheMapper.selectById(id);
    if (e == null) {
      e = new MaterialTextCacheEntity();
      e.setRefId(id);
      e.setExcerptsJson("[]");
      e.setSummaryText("");
      e.setHash(null);
      e.setExtractedAt(null);
      e.setStatus("failed");
      e.setErrorMsg(msg);
      cacheMapper.insert(e);
      return;
    }
    e.setStatus("failed");
    e.setErrorMsg(msg);
    cacheMapper.updateById(e);
  }
}
