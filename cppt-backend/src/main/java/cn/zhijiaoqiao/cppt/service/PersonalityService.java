package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * 性格测评（RIASEC）计算。
 * 说明：
 * - 本系统的性格测评试卷在底层维护（题目固定），这里按固定题号映射到 R/I/A/S/E/C 维度。
 * - 为避免引入额外表结构，结果不强制落库；可按 attempt 的 responses 动态计算。
 */
public interface PersonalityService {
  /**
   * @param responses 作答数组：[{questionId,value}]
   * @return {score:{R,I,A,S,E,C}, pct:{R..C}, topCode:"RIA", updatedAt:"..."}
   */
  JsonNode computeProfile(JsonNode responses);

  /**
   * 聚合统计：按每个学生的“最后一次/最好一次”（由 attemptStrategy 控制）生成类型分布。
   */
  JsonNode computeTypeDist(Iterable<JsonNode> attempts, String attemptStrategy);
}

