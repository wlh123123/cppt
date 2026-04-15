package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.domain.entity.OrgClassEntity;
import cn.zhijiaoqiao.cppt.domain.entity.OrgCollegeEntity;
import cn.zhijiaoqiao.cppt.domain.entity.OrgMajorEntity;
import cn.zhijiaoqiao.cppt.domain.entity.UserAccountEntity;
import cn.zhijiaoqiao.cppt.domain.entity.UserOrgProfileEntity;
import cn.zhijiaoqiao.cppt.dto.org.OrgUserProfileUpsertReq;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.OrgClassMapper;
import cn.zhijiaoqiao.cppt.mapper.OrgCollegeMapper;
import cn.zhijiaoqiao.cppt.mapper.OrgMajorMapper;
import cn.zhijiaoqiao.cppt.mapper.UserAccountMapper;
import cn.zhijiaoqiao.cppt.mapper.UserOrgProfileMapper;
import cn.zhijiaoqiao.cppt.support.Authz;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/org")
public class OrgController {
  private final ObjectMapper objectMapper;
  private final OrgCollegeMapper collegeMapper;
  private final OrgMajorMapper majorMapper;
  private final OrgClassMapper classMapper;
  private final UserOrgProfileMapper profileMapper;
  private final UserAccountMapper userAccountMapper;

  public OrgController(ObjectMapper objectMapper, OrgCollegeMapper collegeMapper, OrgMajorMapper majorMapper, OrgClassMapper classMapper, UserOrgProfileMapper profileMapper, UserAccountMapper userAccountMapper) {
    this.objectMapper = objectMapper;
    this.collegeMapper = collegeMapper;
    this.majorMapper = majorMapper;
    this.classMapper = classMapper;
    this.profileMapper = profileMapper;
    this.userAccountMapper = userAccountMapper;
  }

  @GetMapping("/tree")
  public ApiResponse<JsonNode> tree(
      @RequestParam(required = false) String role,
      @RequestParam(required = false) String q
  ) {
    Authz.requireTeacher();
    ArrayNode root = objectMapper.createArrayNode();
    List<OrgCollegeEntity> colleges = collegeMapper.selectList(Wrappers.lambdaQuery(OrgCollegeEntity.class).orderByAsc(OrgCollegeEntity::getId));
    List<OrgMajorEntity> majors = majorMapper.selectList(Wrappers.lambdaQuery(OrgMajorEntity.class).orderByAsc(OrgMajorEntity::getId));
    List<OrgClassEntity> classes = classMapper.selectList(Wrappers.lambdaQuery(OrgClassEntity.class).orderByAsc(OrgClassEntity::getId));
    List<UserOrgProfileEntity> profiles = profileMapper.selectList(Wrappers.lambdaQuery(UserOrgProfileEntity.class).orderByAsc(UserOrgProfileEntity::getId));
    List<UserAccountEntity> accounts = userAccountMapper.selectList(
        Wrappers.lambdaQuery(UserAccountEntity.class).eq(UserAccountEntity::getEnabled, 1));
    Map<String, String> roleByUsername = accounts == null
        ? new HashMap<>()
        : accounts.stream()
        .filter(Objects::nonNull)
        .filter(a -> a.getUsername() != null && !a.getUsername().trim().isEmpty())
        .collect(Collectors.toMap(a -> a.getUsername().trim(), a -> a.getRole() == null ? "" : a.getRole().trim(), (a, b) -> a));

    // 说明（需求文档 5.1.1.13/5.1.1.25）：
    // - role：用于“阅卷人/参与人员”等不同场景筛选（teacher/student/admin），避免前端拿到整库人员后再做权限过滤。
    // - q：关键词搜索（姓名/学号/账号），在后端侧做过滤以减少传输数据。
    String roleFilter = role == null ? "" : role.trim().toLowerCase();
    String query = q == null ? "" : q.trim().toLowerCase();

    Map<Long, ArrayNode> collegeChildren = new HashMap<>();
    Map<Long, ArrayNode> majorChildren = new HashMap<>();
    Map<Long, ArrayNode> classChildren = new HashMap<>();
    Map<Long, String> classNameMap = new HashMap<>();
    Map<Long, Long> classMajorMap = new HashMap<>();
    Map<Long, String> majorNameMap = new HashMap<>();

    for (OrgCollegeEntity c : colleges) {
      ObjectNode n = dept("college-" + c.getId(), c.getName());
      ArrayNode children = objectMapper.createArrayNode();
      n.set("children", children);
      collegeChildren.put(c.getId(), children);
      root.add(n);
    }
    for (OrgMajorEntity m : majors) {
      majorNameMap.put(m.getId(), m.getName());
      ObjectNode n = dept("major-" + m.getId(), m.getName());
      ArrayNode children = objectMapper.createArrayNode();
      n.set("children", children);
      majorChildren.put(m.getId(), children);
      ArrayNode parent = collegeChildren.get(m.getCollegeId());
      if (parent != null) parent.add(n);
    }
    for (OrgClassEntity c : classes) {
      classNameMap.put(c.getId(), c.getName());
      classMajorMap.put(c.getId(), c.getMajorId());
      ObjectNode n = classNode("class-" + c.getId(), c.getName());
      ArrayNode children = objectMapper.createArrayNode();
      n.set("children", children);
      classChildren.put(c.getId(), children);
      ArrayNode parent = majorChildren.get(c.getMajorId());
      if (parent != null) parent.add(n);
    }
    ArrayNode ungrouped = objectMapper.createArrayNode();
    for (UserOrgProfileEntity p : profiles) {
      if (p.getUsername() == null || p.getUsername().trim().isEmpty()) continue;
      String uid = p.getUsername().trim();
      if (!roleFilter.isEmpty()) {
        String r = roleByUsername.getOrDefault(uid, "");
        if (!roleFilter.equalsIgnoreCase(r)) continue;
      }
      if (!query.isEmpty()) {
        String key = (uid + " " + (p.getName() == null ? "" : p.getName()) + " " + (p.getCode() == null ? "" : p.getCode())).toLowerCase();
        if (!key.contains(query)) continue;
      }
      ArrayNode parent = p.getClassId() == null ? null : classChildren.get(p.getClassId());
      String cn = p.getClassId() == null ? "" : classNameMap.get(p.getClassId());
      Long mid = p.getClassId() == null ? null : classMajorMap.get(p.getClassId());
      String mn = mid == null ? "" : majorNameMap.get(mid);
      // 需求文档 5.1.1.13：阅卷人（teacher）可能没有 classId 绑定，不能直接丢弃；落到“未分组”以便选人。
      if (parent == null) ungrouped.add(person(uid, p.getName(), p.getCode(), cn, mn));
      else parent.add(person(uid, p.getName(), p.getCode(), cn, mn));
    }
    if (ungrouped.size() > 0) {
      ObjectNode n = dept("ungrouped", "未分组");
      n.set("children", ungrouped);
      root.add(n);
    }
    if (!query.isEmpty()) {
      ArrayNode nextRoot = objectMapper.createArrayNode();
      for (JsonNode n : root) {
        if (n == null || !n.isObject()) continue;
        ObjectNode copy = (ObjectNode) n.deepCopy();
        if (pruneEmptyDepts(copy)) nextRoot.add(copy);
      }
      root = nextRoot;
    }
    return ApiResponse.ok(root);
  }

  private boolean pruneEmptyDepts(ObjectNode node) {
    if (node == null) return false;
    String type = node.path("type").asText("");
    if ("person".equalsIgnoreCase(type)) return true;
    JsonNode children0 = node.get("children");
    if (children0 == null || !children0.isArray()) return false;
    ArrayNode children = (ArrayNode) children0;
    ArrayNode kept = objectMapper.createArrayNode();
    for (JsonNode ch : children) {
      if (ch == null || !ch.isObject()) continue;
      ObjectNode c = (ObjectNode) ch;
      if (pruneEmptyDepts(c)) kept.add(c);
    }
    node.set("children", kept);
    return kept.size() > 0;
  }

  @PostMapping("/colleges")
  public ApiResponse<Long> createCollege(@RequestParam String name) {
    Authz.requireAdmin();
    String n = name == null ? "" : name.trim();
    if (n.isEmpty()) throw new BusinessException(40030, "name 不能为空");
    OrgCollegeEntity e = new OrgCollegeEntity();
    e.setName(n);
    collegeMapper.insert(e);
    return ApiResponse.ok(e.getId());
  }

  @PostMapping("/majors")
  public ApiResponse<Long> createMajor(@RequestParam Long collegeId, @RequestParam String name) {
    Authz.requireAdmin();
    if (collegeId == null) throw new BusinessException(40031, "collegeId 不能为空");
    String n = name == null ? "" : name.trim();
    if (n.isEmpty()) throw new BusinessException(40030, "name 不能为空");
    OrgMajorEntity e = new OrgMajorEntity();
    e.setCollegeId(collegeId);
    e.setName(n);
    majorMapper.insert(e);
    return ApiResponse.ok(e.getId());
  }

  @PostMapping("/classes")
  public ApiResponse<Long> createClass(@RequestParam Long majorId, @RequestParam String name) {
    Authz.requireAdmin();
    if (majorId == null) throw new BusinessException(40032, "majorId 不能为空");
    String n = name == null ? "" : name.trim();
    if (n.isEmpty()) throw new BusinessException(40030, "name 不能为空");
    OrgClassEntity e = new OrgClassEntity();
    e.setMajorId(majorId);
    e.setName(n);
    classMapper.insert(e);
    return ApiResponse.ok(e.getId());
  }

  @PostMapping("/users/{username}/profile")
  public ApiResponse<Void> upsertUserProfile(@PathVariable String username, @Valid @RequestBody OrgUserProfileUpsertReq req) {
    Authz.requireAdmin();
    String u = username == null ? "" : username.trim();
    if (u.isEmpty()) throw new BusinessException(40033, "username 不能为空");
    UserOrgProfileEntity existed = profileMapper.selectOne(Wrappers.lambdaQuery(UserOrgProfileEntity.class).eq(UserOrgProfileEntity::getUsername, u));
    if (existed == null) existed = new UserOrgProfileEntity();
    existed.setUsername(u);
    existed.setName(req.getName());
    existed.setCode(req.getCode());
    existed.setClassId(req.getClassId());
    if (existed.getId() == null) profileMapper.insert(existed);
    else profileMapper.updateById(existed);
    return ApiResponse.ok(null);
  }

  private ObjectNode dept(String id, String name) {
    ObjectNode n = objectMapper.createObjectNode();
    n.put("id", id);
    n.put("type", "dept");
    n.put("name", name);
    n.set("children", objectMapper.createArrayNode());
    return n;
  }

  private ObjectNode classNode(String id, String name) {
    ObjectNode n = objectMapper.createObjectNode();
    n.put("id", id);
    n.put("type", "dept");
    n.put("name", name);
    n.set("children", objectMapper.createArrayNode());
    return n;
  }

  private ObjectNode person(String id, String name, String studentId, String className, String major) {
    ObjectNode n = objectMapper.createObjectNode();
    n.put("id", id);
    n.put("type", "person");
    n.put("name", name);
    n.put("studentId", studentId);
    if (className != null) n.put("className", className);
    if (major != null) {
      n.put("major", major);
      n.put("majorName", major);
    }
    return n;
  }

  private ArrayNode people(ObjectNode... nodes) {
    ArrayNode a = objectMapper.createArrayNode();
    for (ObjectNode n : nodes) a.add(n);
    return a;
  }
}
