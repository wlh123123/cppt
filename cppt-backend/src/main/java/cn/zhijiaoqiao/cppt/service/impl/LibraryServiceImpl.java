package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.LibraryFolderEntity;
import cn.zhijiaoqiao.cppt.domain.entity.LibraryGroupEntity;
import cn.zhijiaoqiao.cppt.domain.entity.HomeworkEntity;
import cn.zhijiaoqiao.cppt.domain.entity.PaperEntity;
import cn.zhijiaoqiao.cppt.domain.entity.QuestionEntity;
import cn.zhijiaoqiao.cppt.mapper.HomeworkMapper;
import cn.zhijiaoqiao.cppt.mapper.LibraryFolderMapper;
import cn.zhijiaoqiao.cppt.mapper.LibraryGroupMapper;
import cn.zhijiaoqiao.cppt.mapper.PaperMapper;
import cn.zhijiaoqiao.cppt.mapper.QuestionMapper;
import cn.zhijiaoqiao.cppt.service.LibraryService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LibraryServiceImpl implements LibraryService {
  private static final long GROUP_ALL = 999999L;
  private static final long GROUP_UNGROUPED = 0L;
  private static final String NAME_ALL = "全部";
  private static final String NAME_UNGROUPED = "未分组";

  private final LibraryGroupMapper groupMapper;
  private final LibraryFolderMapper folderMapper;
  private final QuestionMapper questionMapper;
  private final HomeworkMapper homeworkMapper;
  private final PaperMapper paperMapper;
  private final ObjectMapper objectMapper;

  @Override
  public List<JsonNode> listGroups(String libType) {
    String t = normalizeType(libType);
    List<LibraryGroupEntity> rows = groupMapper.selectList(Wrappers.lambdaQuery(LibraryGroupEntity.class)
        .eq(LibraryGroupEntity::getLibType, t)
        .orderByAsc(LibraryGroupEntity::getSortNo)
        .orderByAsc(LibraryGroupEntity::getId));
    Map<Long, ObjectNode> map = new HashMap<>();
    for (LibraryGroupEntity e : rows) {
      ObjectNode n = objectMapper.createObjectNode();
      n.put("id", e.getId());
      n.put("name", e.getName());
      n.put("parentId", e.getParentId());
      n.set("children", objectMapper.createArrayNode());
      map.put(e.getId(), n);
    }
    ObjectNode root = objectMapper.createObjectNode();
    root.put("id", GROUP_ALL);
    root.put("name", NAME_ALL);
    root.putNull("parentId");
    ArrayNode rootChildren = objectMapper.createArrayNode();
    root.set("children", rootChildren);

    ObjectNode un = objectMapper.createObjectNode();
    un.put("id", GROUP_UNGROUPED);
    un.put("name", NAME_UNGROUPED);
    un.put("parentId", GROUP_ALL);
    un.set("children", objectMapper.createArrayNode());
    rootChildren.add(un);

    for (LibraryGroupEntity e : rows) {
      ObjectNode cur = map.get(e.getId());
      if (cur == null) continue;
      Long pid = e.getParentId();
      if (pid == null || pid.equals(GROUP_ALL) || pid.equals(GROUP_UNGROUPED)) {
        rootChildren.add(cur);
      } else {
        ObjectNode p = map.get(pid);
        if (p != null && p.get("children").isArray()) {
          ((ArrayNode) p.get("children")).add(cur);
        } else {
          rootChildren.add(cur);
        }
      }
    }
    List<JsonNode> out = new ArrayList<>();
    out.add(root);
    return out;
  }

  @Override
  @Transactional
  public void upsertGroup(String libType, JsonNode body) {
    String t = normalizeType(libType);
    if (body == null || body.isNull()) return;
    Long id = body.hasNonNull("id") ? body.path("id").asLong() : null;
    Long parentId = body.hasNonNull("parentId") ? body.path("parentId").asLong() : GROUP_ALL;
    String name = String.valueOf(body.path("name").asText("")).trim();
    if (name.isEmpty()) return;
    if (GROUP_ALL == parentId) parentId = GROUP_ALL;
    if (parentId != null && parentId.equals(GROUP_UNGROUPED)) parentId = GROUP_ALL;

    if (id != null && (id.equals(GROUP_ALL) || id.equals(GROUP_UNGROUPED))) return;
    if (id == null) id = nextId();

    String normName = name.trim();
    List<LibraryGroupEntity> siblings = groupMapper.selectList(Wrappers.lambdaQuery(LibraryGroupEntity.class)
        .eq(LibraryGroupEntity::getLibType, t)
        .eq(LibraryGroupEntity::getParentId, parentId)
        .ne(LibraryGroupEntity::getId, id));
    for (LibraryGroupEntity s : siblings) {
      if (s != null && normName.equalsIgnoreCase(String.valueOf(s.getName()).trim())) {
        return;
      }
    }

    LibraryGroupEntity e = groupMapper.selectById(id);
    if (e == null) {
      e = new LibraryGroupEntity();
      e.setId(id);
      e.setCreatedAt(LocalDateTime.now());
    }
    e.setLibType(t);
    e.setParentId(parentId);
    e.setName(name);
    e.setSortNo(body.hasNonNull("sortNo") ? body.path("sortNo").asInt(0) : 0);
    e.setUpdatedAt(LocalDateTime.now());
    if (groupMapper.selectById(id) == null) groupMapper.insert(e);
    else groupMapper.updateById(e);
  }

  @Override
  @Transactional
  public void deleteGroup(String libType, Long id) {
    String t = normalizeType(libType);
    if (id == null) return;
    if (id.equals(GROUP_ALL) || id.equals(GROUP_UNGROUPED)) return;

    Set<Long> subtree = collectGroupSubtreeIds(t, id);
    if (subtree.isEmpty()) return;

    if ("question".equals(t)) {
      questionMapper.update(null, Wrappers.lambdaUpdate(QuestionEntity.class)
          .set(QuestionEntity::getGroupId, GROUP_UNGROUPED)
          .set(QuestionEntity::getFolderId, null)
          .in(QuestionEntity::getGroupId, subtree));
    } else if ("homework".equals(t)) {
      homeworkMapper.update(null, Wrappers.lambdaUpdate(HomeworkEntity.class)
          .set(HomeworkEntity::getGroupId, GROUP_UNGROUPED)
          .set(HomeworkEntity::getFolderId, null)
          .in(HomeworkEntity::getGroupId, subtree));
    } else if ("paper".equals(t)) {
      paperMapper.update(null, Wrappers.lambdaUpdate(PaperEntity.class)
          .set(PaperEntity::getGroupId, GROUP_UNGROUPED)
          .set(PaperEntity::getFolderId, null)
          .in(PaperEntity::getGroupId, subtree));
    }

    folderMapper.delete(Wrappers.lambdaQuery(LibraryFolderEntity.class)
        .eq(LibraryFolderEntity::getLibType, t)
        .in(LibraryFolderEntity::getGroupId, subtree));
    groupMapper.delete(Wrappers.lambdaQuery(LibraryGroupEntity.class)
        .eq(LibraryGroupEntity::getLibType, t)
        .in(LibraryGroupEntity::getId, subtree));
  }

  @Override
  public List<JsonNode> listFolders(String libType, Long groupId) {
    String t = normalizeType(libType);
    Long gid = groupId == null ? null : groupId;
    List<LibraryFolderEntity> rows = folderMapper.selectList(Wrappers.lambdaQuery(LibraryFolderEntity.class)
        .eq(LibraryFolderEntity::getLibType, t)
        .eq(gid != null, LibraryFolderEntity::getGroupId, gid)
        .orderByAsc(LibraryFolderEntity::getUpdatedAt)
        .orderByAsc(LibraryFolderEntity::getId));
    List<JsonNode> out = new ArrayList<>();
    for (LibraryFolderEntity e : rows) {
      ObjectNode n = objectMapper.createObjectNode();
      n.put("id", e.getId());
      n.put("groupId", e.getGroupId());
      n.put("parentId", e.getParentId());
      n.put("name", e.getName());
      out.add(n);
    }
    return out;
  }

  @Override
  @Transactional
  public void upsertFolder(String libType, JsonNode body) {
    String t = normalizeType(libType);
    if (body == null || body.isNull()) return;
    String id = String.valueOf(body.path("id").asText("")).trim();
    Long groupId = body.hasNonNull("groupId") ? body.path("groupId").asLong(GROUP_UNGROUPED) : GROUP_UNGROUPED;
    String parentId = body.path("parentId").isNull() ? null : String.valueOf(body.path("parentId").asText("")).trim();
    String name = String.valueOf(body.path("name").asText("")).trim();
    if (name.isEmpty()) return;
    if (GROUP_UNGROUPED == groupId || GROUP_ALL == groupId) return;
    if (id.isEmpty()) id = "fld-" + System.currentTimeMillis();

    List<LibraryFolderEntity> siblings = folderMapper.selectList(Wrappers.lambdaQuery(LibraryFolderEntity.class)
        .eq(LibraryFolderEntity::getLibType, t)
        .eq(LibraryFolderEntity::getGroupId, groupId)
        .eq(LibraryFolderEntity::getParentId, parentId)
        .ne(LibraryFolderEntity::getId, id));
    for (LibraryFolderEntity s : siblings) {
      if (s != null && name.equalsIgnoreCase(String.valueOf(s.getName()).trim())) return;
    }

    LibraryFolderEntity e = folderMapper.selectById(id);
    if (e == null) {
      e = new LibraryFolderEntity();
      e.setId(id);
      e.setCreatedAt(LocalDateTime.now());
    }
    e.setLibType(t);
    e.setGroupId(groupId);
    e.setParentId(parentId == null || parentId.isEmpty() ? null : parentId);
    e.setName(name);
    e.setUpdatedAt(LocalDateTime.now());
    if (folderMapper.selectById(id) == null) folderMapper.insert(e);
    else folderMapper.updateById(e);
  }

  @Override
  @Transactional
  public void deleteFolder(String libType, String folderId) {
    String t = normalizeType(libType);
    String fid = String.valueOf(folderId == null ? "" : folderId).trim();
    if (fid.isEmpty()) return;
    LibraryFolderEntity f = folderMapper.selectById(fid);
    if (f == null) return;
    if (!t.equalsIgnoreCase(String.valueOf(f.getLibType()))) return;

    Long groupId = f.getGroupId();
    List<LibraryFolderEntity> all = folderMapper.selectList(Wrappers.lambdaQuery(LibraryFolderEntity.class)
        .eq(LibraryFolderEntity::getLibType, t)
        .eq(LibraryFolderEntity::getGroupId, groupId));

    Set<String> subtree = collectFolderSubtreeIds(fid, all);
    if (subtree.isEmpty()) return;

    if ("question".equals(t)) {
      questionMapper.update(null, Wrappers.lambdaUpdate(QuestionEntity.class)
          .set(QuestionEntity::getGroupId, GROUP_UNGROUPED)
          .set(QuestionEntity::getFolderId, null)
          .eq(QuestionEntity::getGroupId, groupId)
          .in(QuestionEntity::getFolderId, subtree));
    } else if ("homework".equals(t)) {
      homeworkMapper.update(null, Wrappers.lambdaUpdate(HomeworkEntity.class)
          .set(HomeworkEntity::getGroupId, GROUP_UNGROUPED)
          .set(HomeworkEntity::getFolderId, null)
          .eq(HomeworkEntity::getGroupId, groupId)
          .in(HomeworkEntity::getFolderId, subtree));
    } else if ("paper".equals(t)) {
      paperMapper.update(null, Wrappers.lambdaUpdate(PaperEntity.class)
          .set(PaperEntity::getGroupId, GROUP_UNGROUPED)
          .set(PaperEntity::getFolderId, null)
          .eq(PaperEntity::getGroupId, groupId)
          .in(PaperEntity::getFolderId, subtree));
    }

    folderMapper.delete(Wrappers.lambdaQuery(LibraryFolderEntity.class)
        .eq(LibraryFolderEntity::getLibType, t)
        .eq(LibraryFolderEntity::getGroupId, groupId)
        .in(LibraryFolderEntity::getId, subtree));
  }

  private Set<Long> collectGroupSubtreeIds(String libType, Long rootId) {
    List<LibraryGroupEntity> all = groupMapper.selectList(Wrappers.lambdaQuery(LibraryGroupEntity.class)
        .eq(LibraryGroupEntity::getLibType, libType));
    Map<Long, List<Long>> child = new HashMap<>();
    for (LibraryGroupEntity e : all) {
      Long pid = e.getParentId();
      if (pid == null) pid = GROUP_ALL;
      child.computeIfAbsent(pid, k -> new ArrayList<>()).add(e.getId());
    }
    Set<Long> out = new HashSet<>();
    ArrayDeque<Long> q = new ArrayDeque<>();
    q.add(rootId);
    while (!q.isEmpty()) {
      Long x = q.poll();
      if (x == null) continue;
      if (x.equals(GROUP_ALL) || x.equals(GROUP_UNGROUPED)) continue;
      if (!out.add(x)) continue;
      List<Long> kids = child.get(x);
      if (kids != null) kids.forEach(q::add);
    }
    return out;
  }

  private Set<String> collectFolderSubtreeIds(String root, List<LibraryFolderEntity> all) {
    Map<String, List<String>> child = new HashMap<>();
    for (LibraryFolderEntity e : all) {
      String pid = e.getParentId() == null ? "" : e.getParentId();
      child.computeIfAbsent(pid, k -> new ArrayList<>()).add(e.getId());
    }
    Set<String> out = new HashSet<>();
    ArrayDeque<String> q = new ArrayDeque<>();
    q.add(root);
    while (!q.isEmpty()) {
      String x = q.poll();
      if (x == null || x.trim().isEmpty()) continue;
      if (!out.add(x)) continue;
      List<String> kids = child.get(x);
      if (kids != null) kids.forEach(q::add);
    }
    return out;
  }

  private static String normalizeType(String t) {
    String v = String.valueOf(t == null ? "" : t).trim().toLowerCase();
    if ("question".equals(v) || "homework".equals(v)) return v;
    return "question";
  }

  private static long nextId() {
    return System.currentTimeMillis();
  }
}
