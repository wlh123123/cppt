package com.airp.service.biz.course;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpCourseStudentGroupMapper;
import com.airp.mapper.AirpCourseStudentGroupRelationMapper;
import com.airp.mapper.AirpEvalSubmissionMapper;
import com.airp.model.entity.course.AirpCourseStudentGroup;
import com.airp.model.entity.course.AirpCourseStudentGroupRelation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * AirpCourseStudentGroupServiceImpl
 * 
 * <p>学生分组管理服务实现</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Service
public class AirpCourseStudentGroupServiceImpl {

    @Autowired
    private AirpCourseStudentGroupMapper groupMapper;

    @Autowired
    private AirpCourseStudentGroupRelationMapper relationMapper;

    @Autowired
    private AirpEvalSubmissionMapper evalSubmissionMapper;

    /**
     * 获取课程下的分组列表
     * 
     * @param courseId 课程ID
     * @return 分组列表
     */
    public List<AirpCourseStudentGroup> getGroupsByCourseId(Long courseId) {
        return groupMapper.selectGroupsByCourseId(courseId);
    }

    /**
     * 根据ID获取分组
     * 
     * @param id 分组ID
     * @return 分组信息
     */
    public AirpCourseStudentGroup getGroupById(Long id) {
        return groupMapper.selectGroupById(id);
    }

    /**
     * 创建分组
     * 
     * @param group 分组信息
     * @param operator 操作人
     * @return 分组ID
     */
    @Transactional
    public Long createGroup(AirpCourseStudentGroup group, String operator) {
        Date now = new Date();
        group.setDelFlag("0");
        group.setCreateBy(operator);
        group.setCreateTime(now);
        group.setUpdateBy(operator);
        group.setUpdateTime(now);
        groupMapper.insertGroup(group);
        return group.getId();
    }

    /**
     * 更新分组
     * 
     * @param group 分组信息
     * @param operator 操作人
     * @return 结果
     */
    @Transactional
    public int updateGroup(AirpCourseStudentGroup group, String operator) {
        Date now = new Date();
        group.setUpdateBy(operator);
        group.setUpdateTime(now);
        return groupMapper.updateGroup(group);
    }

    /**
     * 删除分组（逻辑删除）
     * 
     * @param ids 分组ID数组
     * @param operator 操作人
     * @return 结果
     */
    @Transactional
    public int deleteGroups(Long[] ids, String operator) {
        // 将分组下的学生设为未分组状态（将group_id设为null）
        for (Long id : ids) {
            relationMapper.updateStudentsGroup(null, null, id);
        }
        // 逻辑删除分组
        return groupMapper.deleteGroupsByIds(ids);
    }

    /**
     * 批量添加学生到分组（追加模式，不删除旧关联）
     * 
     * @param courseId 课程ID
     * @param studentIds 学生ID数组
     * @param groupId 分组ID（为0表示不指定分组）
     * @return 结果
     */
    @Transactional
    public int addStudentsToGroup(Long courseId, String[] studentIds, Long groupId) {
        Date now = new Date();
        int count = 0;
        
        for (String studentId : studentIds) {
            // 判断是否已存在该关联
            Long actualGroupId = (groupId == null || groupId == 0) ? 0L : groupId;
            AirpCourseStudentGroupRelation existRelation = relationMapper.selectRelationByStudentAndGroup(
                courseId, studentId, actualGroupId);
            
            // 如果已存在，跳过不插入
            if (existRelation != null) {
                continue;
            }
            
            // 插入新关联
            AirpCourseStudentGroupRelation relation = new AirpCourseStudentGroupRelation();
            relation.setCourseId(courseId);
            relation.setStudentId(studentId);
            relation.setGroupId(actualGroupId);
            relation.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
            relation.setCreateUser(SecurityUtils.getUsername());
            relation.setCreateTime(now);
            relation.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
            relation.setUpdateUser(SecurityUtils.getUsername());
            relation.setUpdateTime(now);
            
            count += relationMapper.insertRelation(relation);
        }
        
        return count;
    }

    /**
     * 从分组中移除学生
     * 
     * @param courseId 课程ID
     * @param studentIds 学生ID数组
     * @param groupId 分组ID（为0表示不指定分组）
     * @return 结果
     */
    @Transactional
    public int removeStudentsFromGroup(Long courseId, String[] studentIds, Long groupId) {
        int result;
        if (groupId == 0 || groupId == null) {
            // 不指定分组，直接删除这些学生的关联
            result = relationMapper.deleteRelationsByStudentIds(courseId, studentIds);
        } else {
            // 指定分组，删除指定分组下的这些学生
            result = relationMapper.deleteRelationsByGroupAndStudents(courseId, groupId, studentIds);
        }
        
        // 删除这些学生在该课程下所有作业的提交记录
        if (result > 0 && courseId != null && studentIds != null && studentIds.length > 0) {
            evalSubmissionMapper.deleteByCourseIdAndStudentIds(courseId, studentIds);
        }
        
        return result;
    }

    /**
     * 移动学生到目标分组
     * 
     * @param courseId 课程ID
     * @param studentIds 学生ID数组
     * @param targetGroupId 目标分组ID
     * @param operator 操作人
     * @return 结果
     */
    @Transactional
    public int moveStudentsToGroup(Long courseId, String[] studentIds, Long sourceGroupId, Long targetGroupId, String operator) {
        Date now = new Date();
        int count = 0;

        // sourceGroupId 为 null 或 0 时，表示不指定来源分组，要从全部移动到指定分组
        Long src = (sourceGroupId == null || sourceGroupId == 0) ? null : sourceGroupId;
        Long tgt = (targetGroupId == null) ? null : (targetGroupId == 0 ? 0L : targetGroupId);

        for (String studentId : studentIds) {
            // 若指定了来源分组（非null且非0），仅当存在来源分组关联时才移动
            if (src != null) {
                AirpCourseStudentGroupRelation exists = relationMapper.selectRelationByStudentAndGroup(courseId, studentId, src);
                if (exists == null) {
                    // 学生不在来源分组，跳过
                    continue;
                }
                // 只删除来源分组关联
                relationMapper.deleteRelationsByGroupAndStudents(courseId, src, new String[]{studentId});
            } else {
                // 未指定来源分组（sourceGroupId为null或0），删除该学生所有关联
                relationMapper.deleteRelationsByStudentIds(courseId, new String[]{studentId});
            }

            // 如果目标分组关联已存在，则跳过插入
            AirpCourseStudentGroupRelation dup = relationMapper.selectRelationByStudentAndGroup(courseId, studentId, tgt);
            if (dup != null) {
                continue;
            }

            // 插入目标分组关联
            AirpCourseStudentGroupRelation relation = new AirpCourseStudentGroupRelation();
            relation.setCourseId(courseId);
            relation.setStudentId(studentId);
            relation.setGroupId(tgt);
            relation.setCreateBy(operator);
            relation.setCreateTime(now);
            relation.setUpdateBy(operator);
            relation.setUpdateTime(now);
            count += relationMapper.insertRelation(relation);
        }

        return count;
    }

    /**
     * 获取学生列表（带分组信息）
     * 
     * @param courseId 课程ID
     * @param groupIds 分组ID数组（可选）
     * @return 学生列表
     */
    public List<AirpCourseStudentGroupRelation> getStudentRelations(Long courseId, Long[] groupIds) {
        return relationMapper.selectRelationsByCourseId(courseId, groupIds);
    }

    /**
     * 获取学生列表（带完整信息和分组统计）
     *
     * @param courseId 课程ID
     * @param groupIds 分组ID数组（可选），如果为 null、空数组或包含 0，则返回所有学生并统计所有分组
     * @return 学生列表
     */
    public List<Map<String, Object>> getStudentsWithGroupInfo(Long courseId, Long[] groupIds) {
        // 1. 判断是否统计所有分组
        boolean statAllGroups = isStatAllGroups(groupIds);

        // 2. 获取数据库中的学生分组数据
        List<Map<String, Object>> studentGroupData = getStudentGroupData(courseId, statAllGroups ? null : groupIds);

        // 3. 将数据库行数据按学生ID聚合
        Map<String, Map<String, Object>> studentsMap = aggregateStudentsByGroup(studentGroupData);

        // 4. 如果统计所有分组，需要补充没有任何分组的学生
        if (statAllGroups) {
            addUngroupedStudents(courseId, studentsMap);
        }

        return new ArrayList<>(studentsMap.values());
    }

    /**
     * 获取学生列表（分页版本）
     *
     * @param courseId 课程ID
     * @param groupIds 分组ID数组（可选），如果为 null、空数组或包含 0，则返回所有学生并统计所有分组
     * @param page 页码，从1开始
     * @param pageSize 每页大小
     * @return 学生列表（已分页）
     */
    public List<Map<String, Object>> getStudentsWithGroupInfoPaged(Long courseId, Long[] groupIds, Integer page, Integer pageSize) {
        // 1. 判断是否统计所有分组
        boolean statAllGroups = isStatAllGroups(groupIds);

        // 2. 获取数据库中的学生分组数据
        List<Map<String, Object>> studentGroupData = getStudentGroupData(courseId, statAllGroups ? null : groupIds);

        // 3. 将数据库行数据按学生ID聚合
        Map<String, Map<String, Object>> studentsMap = aggregateStudentsByGroup(studentGroupData);

        // 4. 如果统计所有分组，需要补充没有任何分组的学生
        if (statAllGroups) {
            addUngroupedStudents(courseId, studentsMap);
        }

        // 5. 转换为列表
        List<Map<String, Object>> allStudents = new ArrayList<>(studentsMap.values());
        
        // 6. 计算分页
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, allStudents.size());
        
        // 7. 分页截取
        List<Map<String, Object>> pagedStudents = start < allStudents.size() ? allStudents.subList(start, end) : new ArrayList<>();
        
        return pagedStudents;
    }

    /**
     * 获取学生总数
     *
     * @param courseId 课程ID
     * @param groupIds 分组ID数组（可选）
     * @return 学生总数
     */
    public long getTotalStudentCount(Long courseId, Long[] groupIds) {
        // 1. 判断是否统计所有分组
        boolean statAllGroups = isStatAllGroups(groupIds);

        // 2. 获取数据库中的学生分组数据
        List<Map<String, Object>> studentGroupData = getStudentGroupData(courseId, statAllGroups ? null : groupIds);

        // 3. 将数据库行数据按学生ID聚合
        Map<String, Map<String, Object>> studentsMap = aggregateStudentsByGroup(studentGroupData);

        // 4. 如果统计所有分组，需要补充没有任何分组的学生
        if (statAllGroups) {
            addUngroupedStudents(courseId, studentsMap);
        }

        return studentsMap.size();
    }

    /**
     * 判断是否统计所有分组
     * 条件：groupIds为null、空数组、或包含null/0值
     */
    private boolean isStatAllGroups(Long[] groupIds) {
        if (groupIds == null || groupIds.length == 0) {
            return true;
        }
        for (Long groupId : groupIds) {
            if (groupId == null || groupId == 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取学生分组数据
     */
    private List<Map<String, Object>> getStudentGroupData(Long courseId, Long[] groupIds) {
        return relationMapper.selectStudentWithGroupRows(courseId, groupIds);
    }

    /**
     * 将数据库行数据按学生ID聚合为学生对象
     */
    private Map<String, Map<String, Object>> aggregateStudentsByGroup(List<Map<String, Object>> rows) {
        Map<String, Map<String, Object>> studentsMap = new LinkedHashMap<>();

        for (Map<String, Object> row : rows) {
            String studentId = String.valueOf(row.get("studentId"));

            // 获取或创建学生信息
            Map<String, Object> student = studentsMap.computeIfAbsent(studentId, k -> createStudentInfo(row));

            // 添加分组信息
            addGroupInfo(student, row);
        }

        return studentsMap;
    }

    /**
     * 创建学生基本信息
     */
    private Map<String, Object> createStudentInfo(Map<String, Object> row) {
        Map<String, Object> student = new LinkedHashMap<>();
        student.put("studentId", String.valueOf(row.get("studentId")));
        student.put("studentName", String.valueOf(row.get("studentName")));
        student.put("studentCode", String.valueOf(row.get("studentCode")));
        student.put("className", String.valueOf(row.get("deptName")));
        student.put("deptName", String.valueOf(row.get("deptName")));

        // 格式化加入时间
        Object joinTime = row.get("joinTime");
        if (joinTime instanceof Date) {
            student.put("joinTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Date) joinTime));
        } else {
            student.put("joinTime", joinTime);
        }

        // 初始化空的分组列表
        student.put("group", new ArrayList<Map<String, Object>>());

        return student;
    }

    /**
     * 为学生添加分组信息
     */
    @SuppressWarnings("unchecked")
    private void addGroupInfo(Map<String, Object> student, Map<String, Object> row) {
        List<Map<String, Object>> groups = (List<Map<String, Object>>) student.get("group");

        Long groupId = row.get("groupId") == null ? 0L : Long.valueOf(String.valueOf(row.get("groupId")));
        String groupName = row.get("groupName") == null ? "" : String.valueOf(row.get("groupName"));

        Map<String, Object> group = new LinkedHashMap<>();
        group.put("id", groupId == null ? 0 : groupId);
        group.put("name", (groupId == null || groupId == 0) ? "" : groupName);

        groups.add(group);
    }

    /**
     * 添加未分组的学生（group_id为0或null的学生）
     */
    private void addUngroupedStudents(Long courseId, Map<String, Map<String, Object>> studentsMap) {
        // 从关联表中查询未分组的学生（group_id为0或null）
        List<Map<String, Object>> ungroupedStudents = relationMapper.selectUngroupedStudentsByCourseId(courseId);

        for (Map<String, Object> studentRow : ungroupedStudents) {
            String studentId = String.valueOf(studentRow.get("studentId"));

            // 如果学生不在已有映射中，说明没有任何有效分组（只有group_id=0或null的关联）
            if (!studentsMap.containsKey(studentId)) {
                studentsMap.put(studentId, createUngroupedStudentInfo(studentRow));
            }
        }
    }

    /**
     * 创建未分组的学生信息
     */
    private Map<String, Object> createUngroupedStudentInfo(Map<String, Object> studentRow) {
        Map<String, Object> studentInfo = new LinkedHashMap<>();
        studentInfo.put("studentId", String.valueOf(studentRow.get("studentId")));
        studentInfo.put("studentName", String.valueOf(studentRow.get("studentName")));
        studentInfo.put("studentCode", String.valueOf(studentRow.get("studentCode")));
        studentInfo.put("className", String.valueOf(studentRow.get("deptName")));
        studentInfo.put("deptName", String.valueOf(studentRow.get("deptName")));
        
        // 格式化加入时间
        Object joinTime = studentRow.get("joinTime");
        if (joinTime instanceof Date) {
            studentInfo.put("joinTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Date) joinTime));
        } else {
            studentInfo.put("joinTime", joinTime);
        }

        // 为未分组学生添加空分组
        List<Map<String, Object>> groups = new ArrayList<>();
        Map<String, Object> emptyGroup = new LinkedHashMap<>();
        emptyGroup.put("id", 0);
        emptyGroup.put("name", "");
        groups.add(emptyGroup);
        studentInfo.put("group", groups);

        return studentInfo;
    }
}
