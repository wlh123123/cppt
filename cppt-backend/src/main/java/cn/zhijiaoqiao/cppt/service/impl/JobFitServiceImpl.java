package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.JobModelAbilityEntity;
import cn.zhijiaoqiao.cppt.domain.entity.JobModelVersionEntity;
import cn.zhijiaoqiao.cppt.mapper.JobModelAbilityMapper;
import cn.zhijiaoqiao.cppt.mapper.JobModelVersionMapper;
import cn.zhijiaoqiao.cppt.service.JobFitService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobFitServiceImpl implements JobFitService {
  private final JobModelVersionMapper versionMapper;
  private final JobModelAbilityMapper abilityMapper;
  private final ObjectMapper objectMapper;

  @Override
  public JsonNode computeJobFit(String modelId, JsonNode markingPaper, JsonNode responses, JsonNode markingScores) {
    Long mid = parseLong(modelId);
    if (mid == null) return null;
    if (markingPaper == null || responses == null) return null;
    JsonNode questions = markingPaper.get("questions");
    if (questions == null || !questions.isArray()) return null;

    JobModelVersionEntity v = versionMapper.selectOne(Wrappers.lambdaQuery(JobModelVersionEntity.class)
        .eq(JobModelVersionEntity::getModelId, mid)
        .orderByDesc(JobModelVersionEntity::getId)
        .last("limit 1"));
    if (v == null) return null;
    List<JobModelAbilityEntity> abilities = abilityMapper.selectList(Wrappers.lambdaQuery(JobModelAbilityEntity.class)
        .eq(JobModelAbilityEntity::getVersionId, v.getId())
        .eq(JobModelAbilityEntity::getActive, 1)
        .orderByAsc(JobModelAbilityEntity::getSortNo)
        .orderByAsc(JobModelAbilityEntity::getId));
    if (abilities == null || abilities.isEmpty()) return null;

    Map<String, AbilityMeta> meta = new HashMap<>();
    BigDecimal activeWeightSum = BigDecimal.ZERO;
    for (JobModelAbilityEntity a : abilities) {
      if (a == null) continue;
      String code = String.valueOf(a.getAbilityCode() == null ? "" : a.getAbilityCode()).trim();
      if (code.isEmpty()) continue;
      BigDecimal w = a.getWeight() == null ? BigDecimal.ZERO : a.getWeight();
      meta.put(code, new AbilityMeta(code, a.getDim(), a.getName(), w));
      activeWeightSum = activeWeightSum.add(w);
    }
    if (activeWeightSum.compareTo(BigDecimal.ZERO) <= 0) return null;

    Map<String, BigDecimal> earnedByAbility = new HashMap<>();
    Map<String, BigDecimal> totalByAbility = new HashMap<>();
    Set<String> measured = new HashSet<>();

    ObjectNode respMap = toRespMap(responses);
    ObjectNode msMap = (markingScores != null && markingScores.isObject()) ? (ObjectNode) markingScores : objectMapper.createObjectNode();

    for (JsonNode q : questions) {
      if (q == null) continue;
      String abilityId = String.valueOf(q.path("abilityId").asText(q.path("tagId").asText(""))).trim();
      if (abilityId.isEmpty()) continue;
      AbilityMeta am = meta.get(abilityId);
      if (am == null) continue;

      BigDecimal max = bd(q.path("score").asText("0"));
      if (max.compareTo(BigDecimal.ZERO) <= 0) continue;

      String qid = q.path("id").asText("");
      if (qid.trim().isEmpty()) continue;

      BigDecimal earned = BigDecimal.ZERO;
      String type = q.path("type").asText("");
      if (isObjective(type)) {
        JsonNode gotNode = respMap.get(qid);
        if (gotNode != null && !gotNode.isNull()) {
          String got = gotNode.isTextual() ? gotNode.asText() : gotNode.toString();
          earned = scoreOne(q, got, max);
        }
      } else {
        JsonNode s = msMap.get(qid);
        if (s != null && !s.isNull()) {
          earned = bd(s.asText("0"));
          if (earned.compareTo(BigDecimal.ZERO) < 0) earned = BigDecimal.ZERO;
          if (earned.compareTo(max) > 0) earned = max;
        }
      }

      earnedByAbility.put(abilityId, earnedByAbility.getOrDefault(abilityId, BigDecimal.ZERO).add(earned));
      totalByAbility.put(abilityId, totalByAbility.getOrDefault(abilityId, BigDecimal.ZERO).add(max));
      measured.add(abilityId);
    }

    BigDecimal coverageWeight = BigDecimal.ZERO;
    BigDecimal weightedSum = BigDecimal.ZERO;

    Map<String, DimAgg> dimAgg = new HashMap<>();
    ArrayNode byAbility = objectMapper.createArrayNode();

    for (String aid : measured) {
      AbilityMeta am = meta.get(aid);
      if (am == null) continue;
      BigDecimal tot = totalByAbility.getOrDefault(aid, BigDecimal.ZERO);
      if (tot.compareTo(BigDecimal.ZERO) <= 0) continue;
      BigDecimal got = earnedByAbility.getOrDefault(aid, BigDecimal.ZERO);
      BigDecimal si = got.multiply(BigDecimal.valueOf(100)).divide(tot, 4, RoundingMode.HALF_UP);
      BigDecimal w = am.weight == null ? BigDecimal.ZERO : am.weight;
      if (w.compareTo(BigDecimal.ZERO) <= 0) continue;
      coverageWeight = coverageWeight.add(w);
      weightedSum = weightedSum.add(si.multiply(w));

      String dim = String.valueOf(am.dim == null ? "" : am.dim).trim();
      if (!dim.isEmpty()) {
        DimAgg agg = dimAgg.getOrDefault(dim, new DimAgg());
        agg.sumW = agg.sumW.add(w);
        agg.sumSW = agg.sumSW.add(si.multiply(w));
        dimAgg.put(dim, agg);
      }

      ObjectNode row = objectMapper.createObjectNode();
      row.put("abilityId", aid);
      row.put("dim", am.dim == null ? "" : am.dim);
      row.put("name", am.name == null ? "" : am.name);
      row.put("weight", w.doubleValue());
      row.put("scorePct", si.setScale(2, RoundingMode.HALF_UP).doubleValue());
      row.put("earned", got.setScale(2, RoundingMode.HALF_UP).doubleValue());
      row.put("total", tot.setScale(2, RoundingMode.HALF_UP).doubleValue());
      byAbility.add(row);
    }

    ObjectNode out = objectMapper.createObjectNode();
    out.put("modelId", mid);
    out.put("activeWeight", activeWeightSum.setScale(2, RoundingMode.HALF_UP).doubleValue());
    out.put("coverageWeight", coverageWeight.setScale(2, RoundingMode.HALF_UP).doubleValue());
    double coveragePct = coverageWeight.compareTo(BigDecimal.ZERO) <= 0
        ? 0
        : coverageWeight.multiply(BigDecimal.valueOf(100)).divide(activeWeightSum, 2, RoundingMode.HALF_UP).doubleValue();
    out.put("coveragePct", coveragePct);
    if (coverageWeight.compareTo(BigDecimal.ZERO) <= 0) {
      out.putNull("fitOverall");
    } else {
      out.put("fitOverall", weightedSum.divide(coverageWeight, 2, RoundingMode.HALF_UP).doubleValue());
    }

    ArrayNode byDim = objectMapper.createArrayNode();
    dimAgg.forEach((dim, agg) -> {
      if (agg.sumW.compareTo(BigDecimal.ZERO) <= 0) return;
      ObjectNode d = objectMapper.createObjectNode();
      d.put("dim", dim);
      d.put("weight", agg.sumW.setScale(2, RoundingMode.HALF_UP).doubleValue());
      d.put("fit", agg.sumSW.divide(agg.sumW, 2, RoundingMode.HALF_UP).doubleValue());
      byDim.add(d);
    });

    out.set("byAbility", byAbility);
    out.set("byDim", byDim);
    return out;
  }

  private static class AbilityMeta {
    private final String id;
    private final String dim;
    private final String name;
    private final BigDecimal weight;

    private AbilityMeta(String id, String dim, String name, BigDecimal weight) {
      this.id = id;
      this.dim = dim;
      this.name = name;
      this.weight = weight;
    }
  }

  private static class DimAgg {
    private BigDecimal sumW = BigDecimal.ZERO;
    private BigDecimal sumSW = BigDecimal.ZERO;
  }

  private ObjectNode toRespMap(JsonNode responses) {
    ObjectNode respMap = objectMapper.createObjectNode();
    if (responses == null) return respMap;
    if (responses.isArray()) {
      for (JsonNode r : responses) {
        String qid = r.path("questionId").asText();
        if (qid == null || qid.trim().isEmpty()) continue;
        respMap.set(qid, r.get("value"));
      }
      return respMap;
    }
    if (responses.isObject()) {
      respMap.setAll((ObjectNode) responses);
    }
    return respMap;
  }

  private static Long parseLong(String v) {
    try {
      String s = String.valueOf(v == null ? "" : v).trim();
      if (s.isEmpty()) return null;
      return Long.parseLong(s);
    } catch (Exception ex) {
      return null;
    }
  }

  private static BigDecimal bd(String s) {
    try {
      return new BigDecimal(String.valueOf(s == null ? "0" : s).trim());
    } catch (Exception ex) {
      return BigDecimal.ZERO;
    }
  }

  private static boolean isObjective(String type) {
    String t = String.valueOf(type == null ? "" : type).trim();
    return "single".equals(t) || "multi".equals(t) || "judge".equals(t) || "blank".equals(t);
  }

  private static String normText(String v) {
    return String.valueOf(v == null ? "" : v).trim().toLowerCase().replaceAll("\\s+", "").replaceAll("[，、;；]", ",");
  }

  private static Set<String> parseChoiceSet(String v) {
    String s = normText(v);
    Set<String> out = new HashSet<>();
    if (s.isEmpty()) return out;
    String[] parts = s.split(",");
    for (String p : parts) {
      String x = p.trim();
      if (!x.isEmpty()) out.add(x);
    }
    return out;
  }

  private static List<String> parseBlankAnswers(String v) {
    String raw = String.valueOf(v == null ? "" : v).trim();
    if (raw.isEmpty()) return java.util.Collections.emptyList();
    return java.util.Arrays.stream(raw.split("[|,，;；]"))
        .map(String::trim)
        .filter(x -> !x.isEmpty())
        .collect(Collectors.toList());
  }

  private static Boolean toBool(JsonNode n) {
    if (n == null || n.isNull()) return null;
    if (n.isBoolean()) return n.booleanValue();
    return toBool(n.asText());
  }

  private static Boolean toBool(String v) {
    String s = String.valueOf(v == null ? "" : v).trim();
    if ("true".equals(s) || "1".equals(s) || "正确".equals(s)) return true;
    if ("false".equals(s) || "0".equals(s) || "错误".equals(s)) return false;
    return null;
  }

  private BigDecimal scoreOne(JsonNode q, String gotRaw, BigDecimal max) {
    String type = q.path("type").asText();
    if ("judge".equals(type)) {
      Boolean exp = toBool(q.get("answer"));
      Boolean got = toBool(gotRaw);
      if (exp == null || got == null) return BigDecimal.ZERO;
      return exp.equals(got) ? max : BigDecimal.ZERO;
    }
    if ("blank".equals(type)) {
      String expected = q.path("answer").asText("");
      if (expected.trim().isEmpty()) return BigDecimal.ZERO;
      String got = normText(gotRaw);
      if (got.isEmpty()) return BigDecimal.ZERO;
      for (String e : parseBlankAnswers(expected)) {
        if (normText(e).equals(got)) return max;
      }
      return BigDecimal.ZERO;
    }
    if ("multi".equals(type)) {
      String expected = q.path("answer").asText("");
      if (expected.trim().isEmpty()) return BigDecimal.ZERO;
      Set<String> expectedSet = parseChoiceSet(expected);
      Set<String> gotSet = parseChoiceSet(gotRaw);
      if (expectedSet.isEmpty() || gotSet.isEmpty()) return BigDecimal.ZERO;
      for (String x : gotSet) {
        if (!expectedSet.contains(x)) return BigDecimal.ZERO;
      }
      boolean missed = false;
      for (String x : expectedSet) {
        if (!gotSet.contains(x)) {
          missed = true;
          break;
        }
      }
      if (!missed) return max;
      JsonNode ms = q.get("multiScoring");
      String missMode = ms != null && "partial".equals(ms.path("missMode").asText()) ? "partial" : "strict";
      if (!"partial".equals(missMode)) return BigDecimal.ZERO;
      double pct = ms == null ? 0 : ms.path("missPercent").asDouble(0);
      double p = Math.max(0, Math.min(100, pct));
      return max.multiply(BigDecimal.valueOf(p)).divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);
    }
    if ("single".equals(type)) {
      String expected = q.path("answer").asText("");
      String exp = normText(expected);
      String got = normText(gotRaw);
      if (exp.isEmpty() || got.isEmpty()) return BigDecimal.ZERO;
      return exp.equals(got) ? max : BigDecimal.ZERO;
    }
    return BigDecimal.ZERO;
  }
}
