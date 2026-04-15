package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;

public interface JobFitService {
  JsonNode computeJobFit(String modelId, JsonNode markingPaper, JsonNode responses, JsonNode markingScores);
}

