package com.airp.service.biz.course;

import com.airp.mapper.AirpCourseBaseMapper;
import com.airp.mapper.AirpCourseGroupMapper;
import com.airp.mapper.AirpCourseStudentGroupRelationMapper;
import com.airp.mapper.AirpCourseOrgRelationMapper;
import com.airp.mapper.AirpOrgMapper;
import com.airp.model.dto.response.course.CourseVO;
import com.airp.model.entity.course.AirpCourseBase;
import com.airp.model.entity.course.AirpCourseGroup;
import com.airp.model.entity.course.AirpCourseStudentGroupRelation;
import com.airp.model.entity.org.AirpOrgStructure;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.airp.model.dto.response.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AirpCourseQueryServiceImpl
 *
 * <p>课程查询类: 用于复杂查询，比如根据分组ID查全部公开的课程列表、查学生自己的直接关联的课程列表、查指定了公开范围的课程列表</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/11/17
 */
@Service
public class AirpCourseQueryServiceImpl {

    @Autowired
    private AirpCourseBaseMapper courseBaseMapper;

    @Autowired
    private AirpCourseGroupMapper courseGroupMapper;

    @Autowired
    private AirpCourseStudentGroupRelationMapper courseStudentGroupRelationMapper;

    @Autowired
    private AirpCourseOrgRelationMapper courseOrgRelationMapper;

    @Autowired
    private AirpOrgMapper orgMapper;

    /**
     * 获取所有全网公开的课程列表（public_setting='2'）
     * 
     * <p>不限制分组，获取所有全网公开的课程，用于构建分组树</p>
     * 
     * @param courseType 课程类型（可选，不传则查询所有类型）
     * @return 所有全网公开的课程列表
     */
    public List<AirpCourseBase> getAllPublicCourses(String courseType) {
        // 构建查询条件：只查询全网公开的课程
        AirpCourseBase query = buildCourseQuery("2", "0", "0");
        if (courseType != null && !courseType.trim().isEmpty()) {
            query.setCourseType(courseType.trim());
        }

        // 查询所有课程（不分页）
        List<AirpCourseBase> courseList = courseBaseMapper.selectAirpCourseBaseListWithFilters(
            query, null, null, new Date());

        Date now = new Date();
        return courseList.stream()
            .filter(course -> course.getStartDate() != null && course.getEndDate() != null)
            .filter(course -> !now.before(course.getStartDate()) && !now.after(course.getEndDate()))
            .collect(Collectors.toList());
    }

    /**
     * 根据课程分组ID，获取全网公开的课程列表（public_setting='2'）
     * 
     * <p>支持分页和排序，支持分组下钻：会自动扩展分组ID（包含当前分组及其所有子分组），
     * 查询该分组及其所有子分组下的课程。</p>
     * 
     * @param groupId 课程分组ID
     * @param page 页码（可选，不传则不分页）
     * @param size 每页大小（可选，不传则不分页）
     * @param sortField 排序字段（可选，如：updateTime、studentCount）
     * @param sortOrder 排序方向（可选，0=升序，1=降序）
     * @return 课程列表（包含该分组及其所有子分组下的课程）
     */
    public List<CourseVO> getPublicCoursesByGroupId(Long groupId, Integer page, Integer size, String sortField, Integer sortOrder) {
        // 验证并扩展分组ID
        List<Long> expandedGroupIds = validateAndExpandGroupId(groupId);
        if (expandedGroupIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 构建查询条件：只查询全网公开的课程
        AirpCourseBase query = buildCourseQuery("2", "0", "0");

        // 应用分页和排序
        applyPaginationAndSorting(page, size, sortField, sortOrder);

        // 查询课程列表
        String[] categoryIdStrings = convertGroupIdsToStringArray(expandedGroupIds);
        List<AirpCourseBase> courseList = courseBaseMapper.selectAirpCourseBaseListWithFilters(
            query, categoryIdStrings, null, new Date());

        return convertToCourseVOList(courseList);
    }

    /**
     * 根据课程分组ID，获取全网公开的课程列表（带分页信息）
     * 
     * <p>支持分页和排序，支持分组下钻：会自动扩展分组ID（包含当前分组及其所有子分组），
     * 查询该分组及其所有子分组下的课程。返回分页信息。</p>
     * 
     * @param groupId 课程分组ID
     * @param page 页码（可选，不传则不分页）
     * @param size 每页大小（可选，不传则不分页）
     * @param sortField 排序字段（可选，如：updateTime、studentCount）
     * @param sortOrder 排序方向（可选，0=升序，1=降序）
     * @return 分页课程信息
     */
    public PageResult<CourseVO> getPublicCoursesByGroupIdWithPage(Long groupId, Integer page, Integer size, String sortField, Integer sortOrder) {
        // 验证并扩展分组ID
        List<Long> expandedGroupIds = validateAndExpandGroupId(groupId);
        if (expandedGroupIds.isEmpty()) {
            return PageResult.of(new ArrayList<>(), page != null ? page : 1, size != null ? size : 20, 0L);
        }

        // 构建查询条件：只查询全网公开的课程
        AirpCourseBase query = buildCourseQuery("2", "0", "0");

        // 应用分页和排序
        applyPaginationAndSorting(page, size, sortField, sortOrder);

        // 查询课程列表
        String[] categoryIdStrings = convertGroupIdsToStringArray(expandedGroupIds);
        List<AirpCourseBase> courseList = courseBaseMapper.selectAirpCourseBaseListWithFilters(
            query, categoryIdStrings, null, new Date());

        // 获取分页信息
        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);

        // 转换为VO列表
        List<CourseVO> voList = convertToCourseVOList(courseList);
        
        // 返回 PageResult
        return PageResult.of(voList, page != null ? page : 1, size != null ? size : 20, pageInfo.getTotal());
    }

    /**
     * 根据课程分组ID，获取用户关联的课程列表
     * 
     * <p>根据 airp_course_student_group_relation 表查询用户关联的课程，
     * 支持分页和排序，支持分组下钻：会自动扩展分组ID（包含当前分组及其所有子分组），
     * 查询该分组及其所有子分组下用户关联的课程。</p>
     * 
     * @param groupId 课程分组ID
     * @param page 页码（可选，不传则不分页）
     * @param size 每页大小（可选，不传则不分页）
     * @param sortField 排序字段（可选，如：updateTime、studentCount）
     * @param sortOrder 排序方向（可选，0=升序，1=降序）
     * @return 课程列表（包含该分组及其所有子分组下用户关联的课程）
     */
    public List<CourseVO> getUserCoursesByGroupId(Long groupId, Integer page, Integer size, String sortField, Integer sortOrder) {
        // 验证并扩展分组ID
        List<Long> expandedGroupIds = validateAndExpandGroupId(groupId);
        if (expandedGroupIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取当前用户ID并查询关联的课程ID
        String studentId = String.valueOf(SecurityUtils.getUserId());
        List<Long> courseIds = getCourseIdsByStudentAndGroups(studentId, expandedGroupIds);
        if (courseIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 应用分页和排序
        applyPaginationAndSorting(page, size, sortField, sortOrder);

        // 批量查询课程详情
        List<AirpCourseBase> courseList = courseBaseMapper.selectAirpCourseBaseByCourseIds(courseIds);
        return convertToCourseVOList(courseList);
    }

    /**
     * 根据课程分组ID，获取用户属于公开范围的课程列表
     * 
     * <p>查询 public_setting='1'（范围公开）的课程，然后查找 airp_course_org_relation 表，
     * 判断用户所属的组织是否在课程的公开范围内。需要考虑组织层级关系：
     * 如果课程指定了公开到组织树A节点，而用户所在的C节点属于A节点，那么也算。
     * 支持分组下钻：会自动扩展分组ID（包含当前分组及其所有子分组），
     * 查询该分组及其所有子分组下的课程。</p>
     * 
     * @param groupId 课程分组ID
     * @param page 页码（可选，不传则不分页）
     * @param size 每页大小（可选，不传则不分页）
     * @param sortField 排序字段（可选，如：updateTime、studentCount）
     * @param sortOrder 排序方向（可选，0=升序，1=降序）
     * @return 课程列表（包含该分组及其所有子分组下用户有权限访问的课程）
     */
    public List<CourseVO> getUserScopeCoursesByGroupId(Long groupId, Integer page, Integer size, String sortField, Integer sortOrder) {
        // 验证并扩展分组ID
        List<Long> expandedGroupIds = validateAndExpandGroupId(groupId);
        if (expandedGroupIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取用户所属的组织ID列表（包含所有父组织）
        List<String> userDeptIds = getUserDeptIds();
        if (userDeptIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> allUserDeptIds = getAllAncestorDeptIds(userDeptIds);

        // 构建查询条件：只查询范围公开的课程
        AirpCourseBase query = buildCourseQuery("1", "0", "0");

        // 应用分页和排序
        applyPaginationAndSorting(page, size, sortField, sortOrder);

        // 查询所有范围公开的课程（按分组过滤）
        String[] categoryIdStrings = convertGroupIdsToStringArray(expandedGroupIds);
        List<AirpCourseBase> allPublicCourses = courseBaseMapper.selectAirpCourseBaseListWithFilters(
            query, categoryIdStrings, null, new Date());

        if (allPublicCourses.isEmpty()) {
            return new ArrayList<>();
        }

        // 批量查询课程的部门关系并过滤出用户有权限访问的课程
        Map<Long, List<String>> courseDeptMap = buildCourseDeptMap(allPublicCourses);
        List<AirpCourseBase> accessibleCourses = filterAccessibleCourses(allPublicCourses, courseDeptMap, allUserDeptIds);

        return convertToCourseVOList(accessibleCourses);
    }

    /**
     * 获取用户所属的组织ID列表
     * 
     * <p>从 Session 的 orgUserInfo 中通过反射获取 deptList，然后提取每个部门的ID</p>
     * 
     * @return 用户所属的组织ID列表，如果获取失败则返回空列表
     */
    private List<String> getUserDeptIds() {
        List<String> deptIds = new ArrayList<>();
        try {
            Object userObj = SecurityUtils.getCurrentUser(Object.class);
            if (userObj != null) {
                // 尝试通过反射获取 deptList
                Object deptListObj = getFieldByReflection(userObj, "getDeptList");
                if (deptListObj instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Object> deptList = (List<Object>) deptListObj;
                    for (Object dept : deptList) {
                        if (dept != null) {
                            Object idObj = getFieldByReflection(dept, "getId");
                            if (idObj != null) {
                                String deptId = String.valueOf(idObj);
                                if (!deptId.isEmpty() && !"null".equalsIgnoreCase(deptId)) {
                                    deptIds.add(deptId);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // 如果获取失败，返回空列表
        }
        return deptIds;
    }

    /**
     * 通过反射调用对象的getter方法获取字段值
     * 
     * @param obj 目标对象
     * @param methodName getter方法名（如："getDeptList"）
     * @return 方法返回值，如果调用失败则返回null
     */
    private Object getFieldByReflection(Object obj, String methodName) {
        try {
            java.lang.reflect.Method method = obj.getClass().getMethod(methodName);
            return method.invoke(obj);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取组织及其所有父组织的ID集合
     * 
     * <p>使用广度优先搜索（BFS）算法，向上查找所有父组织。
     * 采用批量查询优化，每次最多查询100个组织，避免单次查询过多数据。</p>
     * 
     * @param deptIds 初始组织ID列表
     * @return 所有组织ID集合（包括初始组织和所有父组织）
     */
    private Set<String> getAllAncestorDeptIds(List<String> deptIds) {
        Set<String> allDeptIds = new LinkedHashSet<>(deptIds);
        Set<String> processedIds = new HashSet<>();
        Queue<String> queue = new LinkedList<>(deptIds);

        // 广度优先搜索，向上查找所有父组织
        // 批量处理：每次收集一批待查询的组织ID，然后批量查询
        while (!queue.isEmpty()) {
            // 收集当前批次需要查询的组织ID（最多100个，避免单次查询过多）
            List<String> batchDeptIds = new ArrayList<>();
            int batchSize = 0;
            while (!queue.isEmpty() && batchSize < 100) {
                String deptId = queue.poll();
                if (!processedIds.contains(deptId)) {
                    processedIds.add(deptId);
                    allDeptIds.add(deptId);
                    batchDeptIds.add(deptId);
                    batchSize++;
                }
            }

            if (batchDeptIds.isEmpty()) {
                continue;
            }

            // 批量查询当前批次的组织信息
            List<AirpOrgStructure> orgs = orgMapper.selectOrgStructuresByDeptIds(batchDeptIds);
            
            if (orgs != null && !orgs.isEmpty()) {
                for (AirpOrgStructure org : orgs) {
                    if (org != null && org.getDeleted() != null && org.getDeleted() == 1) {
                        // 如果有父组织，继续向上查找
                        String parentId = org.getParentId();
                        if (parentId != null && !parentId.isEmpty() && !"0".equals(parentId) 
                            && !processedIds.contains(parentId)) {
                            allDeptIds.add(parentId);
                            queue.offer(parentId);
                        }
                    }
                }
            }
        }

        return allDeptIds;
    }

    /**
     * 扩展课程分组ID：包含当前分组及其所有子分组
     * 
     * <p>支持分组下钻功能：给定一个分组ID，会递归查找其所有子分组（包括子分组的子分组），
     * 返回包含所有相关分组ID的列表。</p>
     * 
     * @param inputIds 输入的分组ID数组
     * @return 扩展后的分组ID列表（包含输入分组及其所有子分组）
     */
    private List<Long> expandCourseGroupIds(Long[] inputIds) {
        // 查询所有课程分组
        List<AirpCourseGroup> allGroups = courseGroupMapper.selectAllGroups(null);
        
        // 构建 parentId -> children 映射
        Map<Long, List<AirpCourseGroup>> childrenMap = new HashMap<>();
        for (AirpCourseGroup group : allGroups) {
            Long parentId = group.getParentId();
            if (parentId != null && parentId != 0) {
                childrenMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(group);
            }
        }

        // 收集所有后代ID
        Set<Long> result = new LinkedHashSet<>();
        for (Long rootId : inputIds) {
            if (rootId == null) continue;
            result.add(rootId);
            collectChildCourseGroupIds(rootId, childrenMap, result);
        }
        return new ArrayList<>(result);
    }

    /**
     * 递归收集子课程分组ID
     * 
     * @param parentId 父分组ID
     * @param childrenMap 父分组ID到子分组列表的映射
     * @param result 结果集合（用于收集所有子分组ID）
     */
    private void collectChildCourseGroupIds(Long parentId,
                                            Map<Long, List<AirpCourseGroup>> childrenMap,
                                            Set<Long> result) {
        List<AirpCourseGroup> children = childrenMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return;
        }
        for (AirpCourseGroup child : children) {
            if (child == null) continue;
            Long id = child.getGroupId();
            if (id == null) continue;
            if (result.add(id)) {
                collectChildCourseGroupIds(id, childrenMap, result);
            }
        }
    }

    /**
     * 将前端排序字段（驼峰）映射为数据库列（带表别名）
     * 仅允许白名单字段，默认使用 cb.update_time
     */
    private String mapSortField(String sortField) {
        if (sortField == null || sortField.isEmpty()) {
            return "cb.update_time";
        }
        switch (sortField) {
            case "studentCount":
                return "cb.student_count";
            case "updateTime":
                return "cb.update_time";
            case "createTime":
                return "cb.create_time";
            case "courseName":
                return "cb.course_name";
            default:
                // 非白名单字段，回退为按更新时间
                return "cb.update_time";
        }
    }

    /**
     * 验证分组ID并扩展为包含所有子分组的ID列表
     * 
     * @param groupId 课程分组ID
     * @return 扩展后的分组ID列表（包含所有子分组），如果groupId为null或扩展后为空则返回空列表
     */
    private List<Long> validateAndExpandGroupId(Long groupId) {
        if (groupId == null) {
            return new ArrayList<>();
        }
        return expandCourseGroupIds(new Long[]{groupId});
    }

    /**
     * 构建课程查询条件对象
     * 
     * @param publicSetting 公开设置（'0'=私有，'1'=范围公开，'2'=全网公开）
     * @param status 状态（'0'=正常）
     * @param delFlag 删除标志（'0'=未删除）
     * @return 查询条件对象
     */
    private AirpCourseBase buildCourseQuery(String publicSetting, String status, String delFlag) {
        AirpCourseBase query = new AirpCourseBase();
        query.setPublicSetting(publicSetting);
        query.setStatus(status);
        query.setDelFlag(delFlag);
        return query;
    }

    /**
     * 应用分页和排序设置
     * 
     * @param page 页码（可选）
     * @param size 每页大小（可选）
     * @param sortField 排序字段（可选）
     * @param sortOrder 排序方向（可选，0=升序，1=降序）
     */
    private void applyPaginationAndSorting(Integer page, Integer size, String sortField, Integer sortOrder) {
        // 处理分页
        if (page != null && size != null) {
            PageHelper.startPage(page, size);
        }

        // 处理排序
        String mappedSortField = mapSortField(sortField);
        if (!mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        }
    }

    /**
     * 将分组ID列表转换为字符串数组（用于查询条件）
     * 
     * @param groupIds 分组ID列表
     * @return 字符串数组
     */
    private String[] convertGroupIdsToStringArray(List<Long> groupIds) {
        return groupIds.stream()
            .map(String::valueOf)
            .toArray(String[]::new);
    }

    /**
     * 根据学生ID和分组ID列表查询关联的课程ID列表
     * 
     * @param studentId 学生ID
     * @param groupIds 分组ID列表
     * @return 课程ID列表（去重）
     */
    private List<Long> getCourseIdsByStudentAndGroups(String studentId, List<Long> groupIds) {
        List<AirpCourseStudentGroupRelation> relations = courseStudentGroupRelationMapper
                .selectRelationsByGroupIdsAndStudentId(groupIds, studentId);
        return relations.stream()
            .filter(relation -> relation != null && relation.getCourseId() != null)
            .map(AirpCourseStudentGroupRelation::getCourseId)
            .collect(Collectors.toCollection(LinkedHashSet::new))
            .stream()
            .collect(Collectors.toList());
    }

    /**
     * 构建课程ID到部门ID列表的映射
     * 
     * @param courses 课程列表
     * @return 课程ID到部门ID列表的映射
     */
    private Map<Long, List<String>> buildCourseDeptMap(List<AirpCourseBase> courses) {
        // 提取课程ID列表
        List<Long> courseIds = courses.stream()
            .map(AirpCourseBase::getCourseId)
            .filter(courseId -> courseId != null)
            .collect(Collectors.toList());

        if (courseIds.isEmpty()) {
            return new HashMap<>();
        }

        // 批量查询课程的部门关系
        List<Map<String, Object>> courseDeptRelations = courseOrgRelationMapper.selectDeptIdsByCourseIds(courseIds);

        // 构建映射
        Map<Long, List<String>> courseDeptMap = new HashMap<>();
        for (Map<String, Object> relation : courseDeptRelations) {
            if (relation != null) {
                Object courseIdObj = relation.get("courseId");
                Object deptIdObj = relation.get("deptId");
                if (courseIdObj != null && deptIdObj != null) {
                    Long courseId = Long.valueOf(courseIdObj.toString());
                    String deptId = deptIdObj.toString();
                    courseDeptMap.computeIfAbsent(courseId, k -> new ArrayList<>()).add(deptId);
                }
            }
        }
        return courseDeptMap;
    }

    /**
     * 过滤出用户有权限访问的课程
     * 
     * @param courses 待过滤的课程列表
     * @param courseDeptMap 课程ID到部门ID列表的映射
     * @param userDeptIds 用户所属的组织ID集合（包含所有父组织）
     * @return 用户有权限访问的课程列表
     */
    private List<AirpCourseBase> filterAccessibleCourses(List<AirpCourseBase> courses,
                                                          Map<Long, List<String>> courseDeptMap,
                                                          Set<String> userDeptIds) {
        return courses.stream()
            .filter(course -> {
                List<String> courseDeptIds = courseDeptMap.get(course.getCourseId());
                if (courseDeptIds == null || courseDeptIds.isEmpty()) {
                    return false;
                }
                // 检查课程的公开组织ID是否在用户组织及其父组织列表中
                return courseDeptIds.stream().anyMatch(userDeptIds::contains);
            })
            .collect(Collectors.toList());
    }

    /**
     * 转换为CourseVO列表
     * 
     * @param courseList 课程实体列表
     * @return CourseVO列表
     */
    private List<CourseVO> convertToCourseVOList(List<AirpCourseBase> courseList) {
        if (courseList == null || courseList.isEmpty()) {
            return new ArrayList<>();
        }
        return courseList.stream()
            .map(this::convertToCourseVO)
            .filter(vo -> vo != null)
            .collect(Collectors.toList());
    }

    /**
     * 转换为CourseVO
     */
    private CourseVO convertToCourseVO(AirpCourseBase course) {
        if (course == null) {
            return null;
        }

        CourseVO vo = new CourseVO();
        BeanUtils.copyProperties(course, vo);

        // 组装审计信息
        VOConverterUtils.convertAuditFieldsFromEntity(vo, course);

        return vo;
    }
}
