package com.airp.service.org;

import com.airp.common.core.domain.ResponseCode;
import com.airp.config.OrgApiConfig;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpOrgMapper;
import com.airp.model.dto.response.PageResult;
import com.airp.model.entity.org.*;
import com.airp.model.external.org.Result;
import com.airp.model.external.org.OrgUserVO;
import com.airp.model.external.org.service.DeptNode;
import com.airp.model.external.org.service.OrgUser;
import com.airp.service.org.cache.OrgUserCache;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * OrgManageService
 *
 * <p>组织管理服务：提供组织架构树、用户列表（教师/学生）等第三方接口对接。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/26
 */
@Service
@RequiredArgsConstructor
public class OrgManageService {

    private static final Logger log = LoggerFactory.getLogger(OrgManageService.class);

    /** 获取用户列表（支持 usertype=teacher/student） */
    // private static final String API_USER_GET_LIST = "/user/getList"; 该接口无法获取正确的deleted状态，要调用
    private static final String API_USER_GET_LIST = "/user/getUserDelList";
    /** 组织架构树接口 */
    private static final String API_DEPT_TYPE_TREE = "/dept/getTypeTree";
    /** 教师类型 */
    private static final String API_USERTYPE_TEACHER = "teacher";
    /** 学生类型 */
    private static final String API_USERTYPE_STUDENT = "student";
    /** 学院类型　*/
    private static final String API_STRUCTURE_COLLEGE = "college";

    /** 一次性拉取的最大页大小（对外方法不分页，内部以大页拉取） */
    private static final int MAX_PAGE_SIZE = 9999;

    private final OrgApiConfig orgApiConfig;
    private final RestTemplate restTemplate;
    private final AirpOrgMapper airpOrgMapper;
    private final OrgUserCache orgUserCache;
    private ObjectMapper objectMapper = new ObjectMapper();

    // -------------------- 新增：本地数据库查询并组装树/分页（deleted=1为有效） --------------------
    /** 本地：教师分类树（从组织架构表获取，deptType=teacher, latitude=college，返回平铺列表） */
    public Result<List<DeptNode>> getTeacherTree(String tenantCode) {
        Result<List<DeptNode>> result = new Result<>();
        try {
            List<AirpOrgStructure> structures = airpOrgMapper.selectActiveOrgStructures(
                tenantCode, API_USERTYPE_TEACHER, API_STRUCTURE_COLLEGE);
            List<DeptNode> flatList = buildDeptNodeFlatList(structures);
            result.setCode(200);
            result.setData(flatList);
            result.setMessage("success");
        } catch (Exception e) {
            log.error("本地获取教师分类树失败: {}", e.getMessage(), e);
            result.setCode(500);
            result.setData(new ArrayList<>());
            result.setMessage(ResponseCode.INTERNAL_ERROR.getMessage());
        }
        return result;
    }

    /** 本地：学生分类树（从组织架构表获取，deptType=student, latitude=college，返回平铺列表） */
    public Result<List<DeptNode>> getStudentTree(String tenantCode) {
        Result<List<DeptNode>> result = new Result<>();
        try {
            List<AirpOrgStructure> structures = airpOrgMapper.selectActiveOrgStructures(
                tenantCode, API_USERTYPE_STUDENT, API_STRUCTURE_COLLEGE);
            List<DeptNode> flatList = buildDeptNodeFlatList(structures);
            result.setCode(200);
            result.setData(flatList);
            result.setMessage("success");
        } catch (Exception e) {
            log.error("本地获取学生分类树失败: {}", e.getMessage(), e);
            result.setCode(500);
            result.setData(new ArrayList<>());
            result.setMessage(ResponseCode.INTERNAL_ERROR.getMessage());
        }
        return result;
    }

    /** 本地：根据组织架构ID获取教师分页（教师dept_list的sourceDeptId 对应组织架构ID） */
    public PageResult<OrgUserVO> getTeachers(String deptId, Integer page, Integer size) {
        try {
            int pageNum = page == null || page < 1 ? 1 : page;
            int pageSize = size == null || size < 1 ? 10 : size;
            // 收集过滤目标的组织架构ID集合（包括当前节点及其所有子节点）
            List<String> targetDeptIds = collectDeptIdsWithChildren(deptId, API_USERTYPE_TEACHER);
            
            // ========== 优化方案：使用数据库层面JSON函数过滤 ==========
            if (targetDeptIds != null && !targetDeptIds.isEmpty()) {
                int offset = (pageNum - 1) * pageSize;
                // 查询总数
                long total = airpOrgMapper.countActiveTeachersByDeptIds(targetDeptIds);
                // 查询分页数据
                List<Map<String, Object>> rows = airpOrgMapper.selectActiveTeachersByDeptIds(targetDeptIds, offset, pageSize);
                // 转换为 OrgUser
                List<OrgUser> userList = rows.stream()
                        .map(this::buildOrgUser)
                        .collect(java.util.stream.Collectors.toList());
                // 转换为 VO
                List<OrgUserVO> voList = userList.stream()
                        .map(OrgUserVO::new)
                        .collect(java.util.stream.Collectors.toList());
                return PageResult.of(voList, pageNum, pageSize, total);
            } else {
                // 如果没有部门ID，返回空结果
                return PageResult.of(new ArrayList<OrgUserVO>(), pageNum, pageSize, 0L);
            }
            
            // ========== 原方案：全量查询后在内存中过滤（已屏蔽） ==========
            /*
            List<Map<String, Object>> rows = airpOrgMapper.selectActiveTeachers();
            List<OrgUser> filtered = filterUsersByDept(rows, targetDeptIds, true);
            long total = filtered.size();
            int from = Math.min((pageNum - 1) * pageSize, filtered.size());
            int to = Math.min(from + pageSize, filtered.size());
            List<OrgUser> pageList = filtered.subList(from, to);
            // 转换为 VO
            List<OrgUserVO> voList = pageList.stream()
                    .map(OrgUserVO::new)
                    .collect(java.util.stream.Collectors.toList());
            return PageResult.of(voList, pageNum, pageSize, total);
            */
        } catch (Exception e) {
            log.error("本地获取教师分页失败: {}", e.getMessage(), e);
            throw new BusinessException("获取教师列表失败: " + e.getMessage());
        }
    }

    /** 本地：获取教师分页（忽略部门过滤） */
    public PageResult<OrgUserVO> getTeachers(Integer page, Integer size) {
        try {
            int pageNum = page == null || page < 1 ? 1 : page;
            int pageSize = size == null || size < 1 ? 10 : size;
            List<Map<String, Object>> rows = airpOrgMapper.selectActiveTeachers();
            List<OrgUser> all = filterUsersByDept(rows, null, true, false);
            long total = all.size();
            int from = Math.min((pageNum - 1) * pageSize, all.size());
            int to = Math.min(from + pageSize, all.size());
            List<OrgUser> pageList = all.subList(from, to);
            // 转换为 VO
            List<OrgUserVO> voList = pageList.stream()
                    .map(OrgUserVO::new)
                    .collect(java.util.stream.Collectors.toList());
            return PageResult.of(voList, pageNum, pageSize, total);
        } catch (Exception e) {
            log.error("本地获取教师分页（忽略部门）失败: {}", e.getMessage(), e);
            throw new BusinessException("获取教师列表失败: " + e.getMessage());
        }
    }

    /** 本地：根据组织架构ID获取学生分页（学生dept_list的sourceDeptId 对应组织架构ID） */
    public PageResult<OrgUserVO> getStudents(String deptId, Integer page, Integer size) {
        try {
            int pageNum = page == null || page < 1 ? 1 : page;
            int pageSize = size == null || size < 1 ? 10 : size;
            // 收集过滤目标的组织架构ID集合（包括当前节点及其所有子节点）
            List<String> targetDeptIds = collectDeptIdsWithChildren(deptId, API_USERTYPE_STUDENT);
            
            // ========== 优化方案：使用数据库层面JSON函数过滤 ==========
            if (targetDeptIds != null && !targetDeptIds.isEmpty()) {
                int offset = (pageNum - 1) * pageSize;
                // 查询总数
                long total = airpOrgMapper.countActiveStudentsByDeptIds(targetDeptIds);
                // 查询分页数据
                List<Map<String, Object>> rows = airpOrgMapper.selectActiveStudentsByDeptIds(targetDeptIds, offset, pageSize);
                // 转换为 OrgUser
                List<OrgUser> userList = rows.stream()
                        .map(this::buildOrgUser)
                        .collect(java.util.stream.Collectors.toList());
                // 转换为 VO
                List<OrgUserVO> voList = userList.stream()
                        .map(OrgUserVO::new)
                        .collect(java.util.stream.Collectors.toList());
                return PageResult.of(voList, pageNum, pageSize, total);
            } else {
                // 如果没有部门ID，返回空结果
                return PageResult.of(new ArrayList<OrgUserVO>(), pageNum, pageSize, 0L);
            }
            
            // ========== 原方案：全量查询后在内存中过滤（已屏蔽） ==========
            /*
            List<Map<String, Object>> rows = airpOrgMapper.selectActiveStudents();
            List<OrgUser> filtered = filterUsersByDept(rows, targetDeptIds, false);
            long total = filtered.size();
            int from = Math.min((pageNum - 1) * pageSize, filtered.size());
            int to = Math.min(from + pageSize, filtered.size());
            List<OrgUser> pageList = filtered.subList(from, to);
            // 转换为 VO
            List<OrgUserVO> voList = pageList.stream()
                    .map(OrgUserVO::new)
                    .collect(java.util.stream.Collectors.toList());
            return PageResult.of(voList, pageNum, pageSize, total);
            */
        } catch (Exception e) {
            log.error("本地获取学生分页失败: {}", e.getMessage(), e);
            throw new BusinessException("获取学生列表失败: " + e.getMessage());
        }
    }

    /** 本地：获取学生分页（忽略部门过滤） */
    public PageResult<OrgUserVO> getStudents(Integer page, Integer size) {
        try {
            int pageNum = page == null || page < 1 ? 1 : page;
            int pageSize = size == null || size < 1 ? 10 : size;
            List<Map<String, Object>> rows = airpOrgMapper.selectActiveStudents();
            List<OrgUser> all = filterUsersByDept(rows, null, false, false);
            long total = all.size();
            int from = Math.min((pageNum - 1) * pageSize, all.size());
            int to = Math.min(from + pageSize, all.size());
            List<OrgUser> pageList = all.subList(from, to);
            // 转换为 VO
            List<OrgUserVO> voList = pageList.stream()
                    .map(OrgUserVO::new)
                    .collect(java.util.stream.Collectors.toList());
            return PageResult.of(voList, pageNum, pageSize, total);
        } catch (Exception e) {
            log.error("本地获取学生分页（忽略部门）失败: {}", e.getMessage(), e);
            throw new BusinessException("获取学生列表失败: " + e.getMessage());
        }
    }

    /**
     * 将组织架构列表转换为平铺列表（不构建树形结构）
     */
    private List<DeptNode> buildDeptNodeFlatList(List<AirpOrgStructure> structures) {
        if (structures == null || structures.isEmpty()) {
            return new ArrayList<>();
        }
        List<DeptNode> flatList = new ArrayList<>();
        for (AirpOrgStructure s : structures) {
            DeptNode node = new DeptNode();
            node.setId(s.getDeptId());
            node.setName(s.getName());
            node.setTenantCode(s.getTenantCode());
            node.setParentId(s.getParentId());
            node.setType(s.getType());
            node.setTypeName(s.getTypeName());
            node.setUserDeptId(s.getUserDeptId());
            node.setNumber(s.getNumber());
            node.setDeleted(s.getDeleted());
            node.setGmtCreate(s.getGmtCreate() != null ? String.valueOf(s.getGmtCreate().getTime()) : null);
            node.setGmtUpdate(s.getGmtUpdate() != null ? String.valueOf(s.getGmtUpdate().getTime()) : null);
            node.setSecretKey(s.getSecretKey());
            node.setSourceDeptId(s.getSourceDeptId());
            node.setLatitude(s.getLatitude());
            node.setDeptType(s.getDeptType());
            // 不设置 children，返回平铺列表
            flatList.add(node);
        }
        return flatList;
    }

    /**
     * 收集组织架构ID及其所有子节点ID
     */
    private List<String> collectDeptIdsWithChildren(String deptId, String deptType) {
        List<String> result = new ArrayList<>();
        if (deptId == null || deptId.isEmpty()) {
            return result;
        }
        String tenantCode = orgApiConfig.getXTenantKey();
        List<AirpOrgStructure> structures = airpOrgMapper.selectActiveOrgStructures(
            tenantCode, deptType, API_STRUCTURE_COLLEGE);
        // 构建ID到节点的映射
        Map<String, AirpOrgStructure> idToStructure = new HashMap<>();
        for (AirpOrgStructure s : structures) {
            idToStructure.put(s.getDeptId(), s);
        }
        // 递归收集子节点
        collectChildrenIds(deptId, idToStructure, result);
        return result;
    }

    /**
     * 递归收集子节点ID
     */
    private void collectChildrenIds(String deptId, Map<String, AirpOrgStructure> idToStructure, List<String> result) {
        if (deptId == null || deptId.isEmpty()) {
            return;
        }
        result.add(deptId);
        for (AirpOrgStructure s : idToStructure.values()) {
            if (deptId.equals(s.getParentId())) {
                collectChildrenIds(s.getDeptId(), idToStructure, result);
            }
        }
    }

    /** 解析行数据为 OrgUser 并按 deptList 中的 sourceDeptId/id 过滤（教师: 匹配组织架构ID；学生: 匹配组织架构ID） */
    private List<OrgUser> filterUsersByDept(List<Map<String, Object>> rows, List<String> targetIds, boolean isTeacher) {
        return filterUsersByDept(rows, targetIds, isTeacher, true);
    }

    /**
     * 根据部门ID列表下钻数据
     * @param rows
     * @param targetIds
     * @param isTeacher
     * @param requireMatch
     * @return
     */
    private List<OrgUser> filterUsersByDept(List<Map<String, Object>> rows, List<String> targetIds, boolean isTeacher, boolean requireMatch) {
        List<OrgUser> result = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            try {
                boolean matched = !requireMatch;
                if (requireMatch) {
                    String deptListJson = (String) r.get("deptList");
                    if (targetIds == null || targetIds.isEmpty()) {
                        matched = false;
                    } else if (deptListJson != null && !deptListJson.isEmpty()) {
                        try {
                            JsonNode arr = objectMapper.readTree(deptListJson);
                            if (arr.isArray()) {
                                for (JsonNode node : arr) {
                                    JsonNode idNode = node.get("id");
                                    String id = (idNode != null && !idNode.isNull()) ? idNode.asText() : null;
                                    if (id != null && !id.isEmpty() && targetIds.contains(id)) {
                                        matched = true;
                                        break;
                                    }
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                }
                if (!matched) {
                    continue;
                }
                OrgUser u = buildOrgUser(r);
                result.add(u);
            } catch (Exception e) {
                log.warn("转换本地用户行失败: {}", e.getMessage());
            }
        }
        return result;
    }

    private <X> List<X> parseList(String json, Class<X> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            com.fasterxml.jackson.core.type.TypeReference<List<X>> tr = new com.fasterxml.jackson.core.type.TypeReference<List<X>>() {};
            return objectMapper.readValue(json, tr);
        } catch (Exception e) {
            return null;
        }
    }

    private String asText(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private OrgUser buildOrgUser(Map<String, Object> r) {
        OrgUser u = new OrgUser();
        u.setId(asText(r.get("userId")));
        u.setName(asText(r.get("name")));
        u.setUsername(asText(r.get("username")));
        u.setPhone(asText(r.get("phone")));
        u.setEmail(asText(r.get("email")));
        u.setDeptName(asText(r.get("deptName")));
        u.setFacultyNo(asText(r.get("facultyNo")));
        u.setRoleName(asText(r.get("roleName")));
        u.setPostName(asText(r.get("postName")));
        u.setType(asText(r.get("type")));
        u.setHeadUrl(asText(r.get("headUrl")));
        u.setDeptList(parseList((String) r.get("deptList"), DeptNode.class));
        u.setRoleList(parseList((String) r.get("roleList"), com.airp.model.external.org.service.RoleInfo.class));
        u.setPostList(parseList((String) r.get("postList"), com.airp.model.external.org.service.PostInfo.class));
        u.setUserType(asText(r.get("userType")));
        u.setUserInfo(asText(r.get("userInfo")));
        u.setJobTitle(asText(r.get("jobTitle")));
        u.setPosition(asText(r.get("position")));
        return u;
    }

    private List<DeptNode> getOrgStructureTree(String tenantCode, String deptType, String latitude) {
        if (StringUtils.isBlank(tenantCode) || StringUtils.isBlank(deptType) || StringUtils.isBlank(latitude)) {
            log.warn("请求组织架构树缺少必要参数：tenantCode={}, deptType={}, latitude={}", tenantCode, deptType, latitude);
            return Collections.emptyList();
        }
        String url = orgApiConfig.getBaseUrl() + API_DEPT_TYPE_TREE
                + "?tenantCode=" + encode(tenantCode)
                + "&deptType=" + encode(deptType)
                + "&latitude=" + encode(latitude);
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        log.debug("调用组织架构树接口: {}", url);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        if (response.getBody() == null) {
            return Collections.emptyList();
        }
        try {
            JsonNode root = objectMapper.readTree(response.getBody());
            int code = root.path("code").asInt(-1);
            if (code != 200) {
                log.warn("组织架构树接口返回非成功code: {}, url: {}", code, url);
                return Collections.emptyList();
            }
            JsonNode dataNode = root.path("data");
            List<DeptNode> nodes = new ArrayList<>();
            if (dataNode.isArray()) {
                for (JsonNode node : dataNode) {
                    DeptNode deptNode = objectMapper.treeToValue(node, DeptNode.class);
                    nodes.add(deptNode);
                }
            }
            return nodes;
        } catch (Exception e) {
            log.error("解析组织架构树接口响应失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private void flattenOrgStructure(List<DeptNode> nodes, List<AirpOrgStructure> target, String deptType, String latitude) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        for (DeptNode node : nodes) {
            if (node == null) {
                continue;
            }
            AirpOrgStructure record = new AirpOrgStructure();
            record.setDeptId(node.getId());
            record.setTenantCode(node.getTenantCode());
            record.setParentId(node.getParentId());
            record.setName(node.getName());
            record.setDeptType(StringUtils.defaultIfBlank(deptType, node.getDeptType()));
            record.setLatitude(StringUtils.defaultIfBlank(latitude, node.getLatitude()));
            record.setType(node.getType());
            record.setTypeName(node.getTypeName());
            record.setSourceDeptId(node.getSourceDeptId());
            record.setUserDeptId(node.getUserDeptId());
            record.setNumber(node.getNumber());
            record.setSecretKey(node.getSecretKey());
            record.setDeleted(node.getDeleted() == null ? 1 : node.getDeleted());
            record.setGmtCreate(toTimestamp(node.getGmtCreate()));
            record.setGmtUpdate(toTimestamp(node.getGmtUpdate()));
            target.add(record);
            flattenOrgStructure(node.getChildren(), target, deptType, latitude);
        }
    }

    /**
     * 通用：HttpＲequest调用，用于获取教师、学生列表数据
     * @param userType (userType=teacher:　获取教师数据; userType=student: 获取学生数据)
     * @param page  分页
     * @param size　分页尺寸
     */
    private List<OrgUser> httpRequestOrgUsers(String userType, Integer page, Integer size) {
        String url = orgApiConfig.getBaseUrl() + API_USER_GET_LIST
                + "?userType=" + userType + "&search=&page=" + encode(page != null ? String.valueOf(page) : "1")
                + "&size=" + encode(size != null ? String.valueOf(size) : "1000");
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        log.debug("调用获取用户列表接口: {}", url);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        if (response.getBody() == null) {
            return new ArrayList<>();
        }
        try {
            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(response.getBody());
            int code = root.path("code").asInt(-1);
            if (code != 200) {
                log.warn("获取用户列表接口返回非成功code: {}, url: {}", code, url);
                return new ArrayList<>();
            }
            com.fasterxml.jackson.databind.JsonNode records = root.path("data").path("records");
            List<OrgUser> list = new ArrayList<>();
            if (records.isArray()) {
                for (com.fasterxml.jackson.databind.JsonNode node : records) {
                    OrgUser obj = objectMapper.treeToValue(node, OrgUser.class);
                    list.add(obj);
                }
            }
            return list;
        } catch (Exception e) {
            log.error("解析获取用户列表接口响应失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /** 获取教师列表（一次全量拉取，不分页） */
    public List<OrgUser> getTeachersFromApi() {
        return httpRequestOrgUsers(API_USERTYPE_TEACHER,1, MAX_PAGE_SIZE);
    }

    /** 获取学生列表（一次全量拉取，不分页） */
    public List<OrgUser> getStudentsFromApi() {
        return httpRequestOrgUsers(API_USERTYPE_STUDENT,1, MAX_PAGE_SIZE);
    }

    /** 获取组织架构树（一次全量拉取，不分页） */
    public List<DeptNode> getOrgStructureFromApi(String deptType, String latitude) {
        return getOrgStructureTree(orgApiConfig.getXTenantKey(), deptType, latitude);
    }

    public boolean updateStudentOrgStructureFromApi(){
        return updateOrgStructureFromApi(API_USERTYPE_STUDENT, API_STRUCTURE_COLLEGE);
    }

    public boolean updateTeacherOrgStructureFromApi(){
        return updateOrgStructureFromApi(API_USERTYPE_TEACHER, API_STRUCTURE_COLLEGE);
    }

    /** 覆盖同步组织架构树表（先删后插） */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrgStructureFromApi(String deptType, String latitude) {
        List<DeptNode> tree = getOrgStructureFromApi(deptType, latitude);
        if (tree == null || tree.isEmpty()) {
            log.warn("同步组织架构树取消，外部接口返回空数据：deptType={}, latitude={}", deptType, latitude);
            return false;
        }
        List<AirpOrgStructure> records = new ArrayList<>();
        flattenOrgStructure(tree, records, deptType, latitude);
        if (records.isEmpty()) {
            log.warn("同步组织架构树取消，扁平化结果为空：deptType={}, latitude={}", deptType, latitude);
            return false;
        }
        String tenantCode = orgApiConfig.getXTenantKey();
        Timestamp nowTs = new Timestamp(System.currentTimeMillis());
        for (AirpOrgStructure record : records) {
            record.setTenantCode(StringUtils.defaultIfBlank(record.getTenantCode(), tenantCode));
            record.setCreateTime(nowTs);
            record.setUpdateTime(nowTs);
        }
        airpOrgMapper.deleteOrgStructureByType(tenantCode, deptType, latitude);
        int affected = 0;
        for (AirpOrgStructure record : records) {
            affected += airpOrgMapper.insertOrgStructure(record);
        }
        boolean success = affected == records.size();
        log.info("同步组织架构树完成，deptType={}, latitude={}, 数量={}, success={}", deptType, latitude, records.size(), success);
        return success;
    }

    // -------------------- 公共：同步落库（不带分页入参，内部拉大页） --------------------
    /** 覆盖同步教师表（先删后插） */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTeachersFromApi() {
        List<OrgUser> users = getTeachersFromApi();
        if (users == null || users.isEmpty()) {
            log.warn("同步教师取消，外部接口返回空数据或异常");
            return false;
        }
        Date currentTime = new Date();
        Timestamp nowTs = new Timestamp(currentTime.getTime());
        airpOrgMapper.deleteAllTeachers();
        int affected = 0;
        for (OrgUser u : users) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", u.getId());
            params.put("name", u.getName());
            params.put("username", u.getUsername());
            params.put("phone", u.getPhone());
            params.put("email", u.getEmail());
            params.put("deptName", u.getDeptName());
            params.put("facultyNo", u.getFacultyNo());
            params.put("roleName", u.getRoleName());
            params.put("postName", u.getPostName());
            params.put("type", u.getType());
            params.put("headUrl", u.getHeadUrl());
            params.put("deptList", toJson(u.getDeptList()));
            params.put("roleList", toJson(u.getRoleList()));
            params.put("postList", toJson(u.getPostList()));
            params.put("userInfo", u.getUserInfo());
            params.put("jobTitle", u.getJobTitle());
            params.put("position", u.getPosition());
            params.put("userType", StringUtils.defaultIfBlank(u.getUserType(), API_USERTYPE_TEACHER));
            params.put("tenantCode", null);
            Integer deleted = u.getDeleted();
            params.put("deleted", deleted == null ? 1 : deleted);
            params.put("gmtCreate", null);
            params.put("gmtUpdate", null);
            params.put("createTime", nowTs);
            params.put("updateTime", nowTs);
            affected += airpOrgMapper.insertTeacher(params);
        }
        boolean success = (affected == users.size());
        log.info("同步教师完成，数量={}, 写入成功={}", users.size(), success);
        if (success) {
            orgUserCache.refreshUsers(API_USERTYPE_TEACHER, users);
        }
        return success;
    }

    /** 覆盖同步学生表（先删后插） */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStudentsFromApi() {
        List<OrgUser> users = getStudentsFromApi();
        if (users == null || users.isEmpty()) {
            log.warn("同步学生取消，外部接口返回空数据或异常");
            return false;
        }
        Date currentTime = new Date();
        Timestamp nowTs = new Timestamp(currentTime.getTime());
        airpOrgMapper.deleteAllStudents();
        int affected = 0;
        for (OrgUser u : users) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", u.getId());
            params.put("name", u.getName());
            params.put("username", u.getUsername());
            params.put("phone", u.getPhone());
            params.put("email", u.getEmail());
            params.put("deptName", u.getDeptName());
            params.put("facultyNo", u.getFacultyNo());
            params.put("roleName", u.getRoleName());
            params.put("postName", u.getPostName());
            params.put("type", u.getType());
            params.put("headUrl", u.getHeadUrl());
            params.put("deptList", toJson(u.getDeptList()));
            params.put("roleList", toJson(u.getRoleList()));
            params.put("postList", toJson(u.getPostList()));
            params.put("userInfo", u.getUserInfo());
            params.put("jobTitle", u.getJobTitle());
            params.put("position", u.getPosition());
            params.put("userType", StringUtils.defaultIfBlank(u.getUserType(), API_USERTYPE_STUDENT));
            params.put("tenantCode", null);
            Integer deleted = u.getDeleted();
            params.put("deleted", deleted == null ? 1 : deleted);
            params.put("gmtCreate", null);
            params.put("gmtUpdate", null);
            params.put("createTime", nowTs);
            params.put("updateTime", nowTs);
            affected += airpOrgMapper.insertStudent(params);
        }
        boolean success = (affected == users.size());
        log.info("同步学生完成，数量={}, 写入成功={}", users.size(), success);
        if (success) {
            orgUserCache.refreshUsers(API_USERTYPE_STUDENT, users);
        }
        return success;
    }

    /**
     * 创建HTTP请求头。
     *
     * @return HTTP请求头
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String token = orgApiConfig.getSaToken();
        if (token != null && !token.isEmpty()) {
            headers.add("satoken", token);
        }

        String tenant = orgApiConfig.getXTenantKey();
        if (tenant != null && !tenant.isEmpty()) {
            headers.add("X-Tenant-Key", tenant);
        }

        return headers;
    }

    /**
     * URL编码。
     *
     * @param s 待编码字符串
     * @return 编码后的字符串
     */
    private static String encode(String s) {
        if (s == null) {
            return "";
        }
        try {
            return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return s;
        }
    }

    private static String toStr(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static Timestamp toTimestamp(Object v) {
        if (v == null) {
            return null;
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty()) {
            return null;
        }
        String[] patterns = new String[]{"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm"};
        for (String p : patterns) {
            try {
                return new Timestamp(new SimpleDateFormat(p, Locale.CHINA).parse(s).getTime());
            } catch (ParseException ignored) {
            }
        }
        return null;
    }

    private String toJson(Object obj) {
        try {
            return obj == null ? null : objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("序列化为JSON失败: {}", e.getMessage());
            return null;
        }
    }
}

