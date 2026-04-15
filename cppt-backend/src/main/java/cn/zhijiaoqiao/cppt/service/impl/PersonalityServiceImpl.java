package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.service.PersonalityService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PersonalityServiceImpl implements PersonalityService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private final ObjectMapper objectMapper;

  private static final String[] DIMS_BY_NO = new String[]{
      "S","R","E","A","C","I","C","I","A","A","E","S","R","R","S","E","A","C","C","I","I","R","R","E","E","S","S","E","C","I","I","A","A","A","E","R","S","E","C","C","C","I","R","R","S","E","R","R","R","A","C","S","S","A","I","I","C","I","S","E"
  };

  @Override
  public JsonNode computeProfile(JsonNode responses) {
    Map<String, Double> score = new LinkedHashMap<>();
    score.put("R", 0.0);
    score.put("I", 0.0);
    score.put("A", 0.0);
    score.put("S", 0.0);
    score.put("E", 0.0);
    score.put("C", 0.0);

    if (responses != null && responses.isArray()) {
      for (JsonNode r : responses) {
        String qid = r == null ? "" : r.path("questionId").asText("");
        if (qid == null || qid.trim().isEmpty()) continue;
        String dim = dimOfQuestionId(qid);
        if (dim == null) continue;
        JsonNode v = r.get("value");
        String raw = v == null || v.isNull() ? "" : (v.isTextual() ? v.asText("") : v.toString());
        double s = scoreChoice(raw);
        score.put(dim, round2(score.getOrDefault(dim, 0.0) + s));
      }
    }

    Map<String, Double> pct = new LinkedHashMap<>();
    Map<String, Integer> dimCnt = new HashMap<>();
    if (responses != null && responses.isArray()) {
      for (JsonNode r : responses) {
        String qid = r == null ? "" : r.path("questionId").asText("");
        String dim = dimOfQuestionId(qid);
        if (dim == null) continue;
        dimCnt.put(dim, dimCnt.getOrDefault(dim, 0) + 1);
      }
    }
    for (Map.Entry<String, Double> en : score.entrySet()) {
      int cnt = dimCnt.getOrDefault(en.getKey(), 0);
      double max = Math.max(1.0, cnt * 1.0);
      double v = Math.max(0.0, Math.min(max, en.getValue()));
      pct.put(en.getKey(), round1((v / max) * 100.0));
    }

    List<Map.Entry<String, Double>> sorted = new ArrayList<>(score.entrySet());
    sorted.sort(Comparator.<Map.Entry<String, Double>>comparingDouble(Map.Entry::getValue).reversed()
        .thenComparing(Map.Entry::getKey));
    StringBuilder top = new StringBuilder();
    for (int i = 0; i < Math.min(3, sorted.size()); i++) top.append(sorted.get(i).getKey());

    ObjectNode o = objectMapper.createObjectNode();
    o.set("score", objectMapper.valueToTree(score));
    o.set("pct", objectMapper.valueToTree(pct));
    o.put("topCode", top.toString());
    o.put("updatedAt", DT.format(LocalDateTime.now()));
    return o;
  }

  @Override
  public JsonNode computeTypeDist(Iterable<JsonNode> attempts, String attemptStrategy) {
    // attempts: [{userId,responses,totalScore,...}]，由调用方保证字段存在
    String strategy = attemptStrategy == null ? "last" : attemptStrategy.trim().toLowerCase();
    boolean best = "best".equals(strategy);

    Map<String, JsonNode> picked = new HashMap<>();
    if (attempts != null) {
      for (JsonNode at : attempts) {
        if (at == null || at.isNull()) continue;
        String uid = at.path("userId").asText("");
        if (uid.trim().isEmpty()) continue;
        JsonNode cur = picked.get(uid);
        if (cur == null) {
          picked.put(uid, at);
          continue;
        }
        if (best) {
          double a1 = sumScore(computeProfile(cur.get("responses")).path("score"));
          double a2 = sumScore(computeProfile(at.get("responses")).path("score"));
          if (a2 > a1) picked.put(uid, at);
        }
      }
    }

    Map<String, Integer> cnt = new LinkedHashMap<>();
    cnt.put("R", 0);
    cnt.put("I", 0);
    cnt.put("A", 0);
    cnt.put("S", 0);
    cnt.put("E", 0);
    cnt.put("C", 0);

    for (JsonNode at : picked.values()) {
      JsonNode profile = computeProfile(at.get("responses"));
      String top = profile.path("topCode").asText("");
      String k = top.isEmpty() ? "" : top.substring(0, 1);
      if (!cnt.containsKey(k)) continue;
      cnt.put(k, cnt.getOrDefault(k, 0) + 1);
    }

    int total = picked.size();
    ArrayNode dist = objectMapper.createArrayNode();
    for (Map.Entry<String, Integer> en : cnt.entrySet()) {
      ObjectNode row = objectMapper.createObjectNode();
      row.put("k", en.getKey());
      row.put("count", en.getValue());
      row.put("pct", total == 0 ? 0 : Math.round(en.getValue() * 1000.0 / total) / 10.0);
      dist.add(row);
    }
    ObjectNode out = objectMapper.createObjectNode();
    out.put("submittedCount", total);
    out.set("dist", dist);
    out.put("updatedAt", DT.format(LocalDateTime.now()));
    return out;
  }

  private double scoreChoice(String raw) {
    String s = raw == null ? "" : raw.trim().toUpperCase();
    if ("A".equals(s) || s.contains("非常不符合")) return 0.0;
    if ("B".equals(s) || s.contains("比较不符合")) return 0.25;
    if ("C".equals(s) || s.contains("一般")) return 0.50;
    if ("D".equals(s) || s.contains("比较符合")) return 0.75;
    if ("E".equals(s) || s.contains("非常符合")) return 1.00;
    return 0.0;
  }

  private static String dimOfQuestionId(String qidRaw) {
    if (qidRaw == null) return null;
    String qid = qidRaw.trim();
    if (!qid.startsWith("p-")) return null;
    int n;
    try {
      n = Integer.parseInt(qid.substring(2).trim());
    } catch (Exception ex) {
      return null;
    }
    if (n <= 0 || n > DIMS_BY_NO.length) return null;
    String dim = DIMS_BY_NO[n - 1];
    if (dim == null || dim.trim().isEmpty()) return null;
    return dim;
  }

  private static double sumScore(JsonNode scoreNode) {
    if (scoreNode == null || scoreNode.isNull() || !scoreNode.isObject()) return 0.0;
    double total = 0.0;
    total += scoreNode.path("R").asDouble(0.0);
    total += scoreNode.path("I").asDouble(0.0);
    total += scoreNode.path("A").asDouble(0.0);
    total += scoreNode.path("S").asDouble(0.0);
    total += scoreNode.path("E").asDouble(0.0);
    total += scoreNode.path("C").asDouble(0.0);
    return total;
  }

  private static double round2(double v) {
    return Math.round(v * 100.0) / 100.0;
  }

  private static double round1(double v) {
    return Math.round(v * 10.0) / 10.0;
  }
}
