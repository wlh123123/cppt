package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public interface LibraryService {
  List<JsonNode> listGroups(String libType);
  void upsertGroup(String libType, JsonNode body);
  void deleteGroup(String libType, Long id);

  List<JsonNode> listFolders(String libType, Long groupId);
  void upsertFolder(String libType, JsonNode body);
  void deleteFolder(String libType, String folderId);
}

