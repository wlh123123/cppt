package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public interface WrongItemService {
  void refreshByAttempt(String assessmentId, String userId, Long attemptId, JsonNode markingPaper, JsonNode responses, JsonNode markingScores);
  List<JsonNode> listByUser(String userId, String q, String type, String assessmentId, Long attemptId);
}
