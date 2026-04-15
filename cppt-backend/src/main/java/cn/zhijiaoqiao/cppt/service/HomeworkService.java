package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public interface HomeworkService {
  List<JsonNode> list(String q, String status, Long groupId, String folderId);
  JsonNode get(String id);
  void upsert(JsonNode body);
  void delete(String id);
  void publish(String id);
  void move(List<String> ids, Long groupId, String folderId);
}
