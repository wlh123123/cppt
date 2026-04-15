package com.airp.service.biz.course;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpCourseCatalogHomeworkMapper;
import com.airp.mapper.AirpCourseStudentGroupMapper;
import com.airp.mapper.AirpCourseCatalogMapper;
import com.airp.mapper.AirpEvalSubmissionMapper;
import com.airp.model.dto.response.course.CourseCategoryHomeworkVO;
import com.airp.model.dto.response.evaluate.HomeworkOverviewResponseVO;
import com.airp.model.dto.response.evaluate.HomeworkOverviewItemVO;
import com.airp.model.entity.course.AirpCourseCatalog;
import com.airp.model.entity.course.AirpCourseCatalogHomework;
import com.fasterxml.jackson.databind.ObjectMapper;
// 去接口化
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AirpCourseCatalogHomeworkServiceImpl
 * 
 * <p>课程目录-作业关系服务实现，提供目录下作业的查询、添加、移除与更新能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class AirpCourseCatalogHomeworkServiceImpl {

    @Autowired
    private AirpCourseCatalogHomeworkMapper mapper;

    @Autowired
    private AirpCourseStudentGroupMapper groupMapper;

    @Autowired
    private com.airp.mapper.AirpCourseStudentGroupRelationMapper relationMapper;

    @Autowired
    private AirpCourseCatalogMapper catalogMapper;

    @Autowired
    private AirpEvalSubmissionMapper evalSubmissionMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 查询指定目录下的作业列表（原始数据，供分页使用）。
     *
     * @param catalogId 目录ID
     * @param courseId  课程ID（用于判断学生是否在本课程中）
     * @param filterByCurrentStudent 是否根据当前登录学生过滤（true=仅当前课程学生可见；false=不做学生过滤）
     * @return 作业列表原始数据（Map格式）
     */
    public List<Map<String, Object>> listHomeworksRaw(Long catalogId, Long courseId, boolean filterByCurrentStudent) {
        List<Map<String, Object>> rows = mapper.selectHomeworksByCatalogId(catalogId);

        // 如果不需要按当前学生过滤，直接返回
        if (!filterByCurrentStudent) {
            return rows;
        }

        // 仅对"学生身份"做过滤：当前登录用户必须是该课程的学生，才能看到作业
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getUserId();
        } catch (Exception ignored) {
        }
        if (currentUserId == null || courseId == null) {
            // 无法获取当前用户或课程信息，视为无权限，返回空列表
            return java.util.Collections.emptyList();
        }

        // 检查当前用户是否在该课程的学生管理中（存在任何一条关联即可，无论是否分组）
        final String studentIdStr = String.valueOf(currentUserId);
        com.airp.model.entity.course.AirpCourseStudentGroupRelation relation =
                relationMapper.selectRelationByStudentId(courseId, studentIdStr);
        if (relation == null) {
            // 非本课程学生，看不到任何作业
            return java.util.Collections.emptyList();
        }

        // 获取当前学生在该课程下的所有分组ID列表
        List<com.airp.model.entity.course.AirpCourseStudentGroupRelation> studentRelations =
                relationMapper.selectRelationsByCourseId(courseId, null);
        Set<Long> studentGroupIds = studentRelations.stream()
                .filter(r -> r.getStudentId().equals(studentIdStr))
                .map(com.airp.model.entity.course.AirpCourseStudentGroupRelation::getGroupId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 按作业的分组设置过滤：只返回该学生有权限看到的作业
        List<Map<String, Object>> filteredRows = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            if (isStudentAllowedToAccessHomework(row, studentGroupIds)) {
                filteredRows.add(row);
            }
        }

        return filteredRows;
    }

    /**
     * 判断学生是否有权限访问该作业
     *
     * @param homeworkRow 作业行数据（包含 groupIds 字段）
     * @param studentGroupIds 学生在该课程下的所有分组ID集合
     * @return true=有权限，false=无权限
     */
    private boolean isStudentAllowedToAccessHomework(Map<String, Object> homeworkRow, Set<Long> studentGroupIds) {
        Object groupIdsObj = homeworkRow.get("groupIds");
        
        // 如果作业没有设置分组（groupIds 为空、null 或 "[]"），则所有课程学生都可以看到（兼容旧数据）
        if (groupIdsObj == null) {
            return true;
        }
        
        String groupIdsStr = String.valueOf(groupIdsObj).trim();
        if (groupIdsStr.isEmpty() || "null".equalsIgnoreCase(groupIdsStr) || "[]".equals(groupIdsStr)) {
            return true;
        }

        // 解析 groupIds JSON 数组
        List<Long> homeworkGroupIds;
        try {
            // 尝试解析为 Long 列表
            homeworkGroupIds = objectMapper.readValue(groupIdsStr,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Long.class));
        } catch (Exception e) {
            // 如果解析失败，尝试解析为 Integer 列表再转换
            try {
                List<Integer> intList = objectMapper.readValue(groupIdsStr,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Integer.class));
                homeworkGroupIds = intList.stream().map(Integer::longValue).collect(Collectors.toList());
            } catch (Exception ex) {
                // 解析失败，视为无分组限制，允许访问（兼容性处理）
                return true;
            }
        }

        if (homeworkGroupIds == null || homeworkGroupIds.isEmpty()) {
            return true;
        }

        // 检查是否包含 -1（全部学生）
        if (homeworkGroupIds.contains(-1L)) {
            return true;
        }

        // 检查学生的分组ID是否与作业的分组ID有交集
        return homeworkGroupIds.stream().anyMatch(studentGroupIds::contains);
    }

    /**
     * 将原始数据转换为VO对象
     *
     * @param row 原始数据行
     * @return VO对象
     */
    public CourseCategoryHomeworkVO convertToVO(Map<String, Object> row) {
        CourseCategoryHomeworkVO vo = new CourseCategoryHomeworkVO();
        
        vo.setRelationId(row.get("relationId") == null ? null : Long.valueOf(String.valueOf(row.get("relationId"))));
        vo.setCatalogId(row.get("catalogId") == null ? null : Long.valueOf(String.valueOf(row.get("catalogId"))));
        vo.setHomeworkId(row.get("homeworkId") == null ? null : Long.valueOf(String.valueOf(row.get("homeworkId"))));
        vo.setHomeworkTitle((String) row.get("homeworkTitle"));
        
        Object questionCount = row.get("questionCount");
        vo.setQuestionCount(questionCount == null ? 0 : Integer.parseInt(String.valueOf(questionCount)));
        
        Object totalScore = row.get("totalScore");
        vo.setTotalScore(totalScore == null ? BigDecimal.valueOf(0) : BigDecimal.valueOf(Double.parseDouble(totalScore.toString())));
        
        Object isRequired = row.get("isRequired");
        vo.setIsRequired(convertToInteger(isRequired));
        
        Object sortOrder = row.get("sortOrder");
        vo.setSortOrder(sortOrder == null ? null : Integer.valueOf(String.valueOf(sortOrder)));
        
        // 处理 knowledgePoint（JSON字符串转List<String>）
        Object kpObj = row.get("knowledgePoint");
        if (kpObj instanceof String && !((String) kpObj).isEmpty()) {
            try {
                List<String> kpList = objectMapper.readValue((String) kpObj, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                vo.setKnowledgePoint(kpList);
            } catch (Exception e) {
                vo.setKnowledgePoint(new ArrayList<String>());
            }
        } else {
            vo.setKnowledgePoint(new ArrayList<String>());
        }

        // 处理 groups（SQL 中已通过 JOIN 返回，直接解析 JSON 数组）
        Object groupsObj = row.get("groups");
        List<Map<String, Object>> groups = new ArrayList<>();
        if (groupsObj != null) {
            if (groupsObj instanceof String) {
                String groupsStr = ((String) groupsObj).trim();
                if (!groupsStr.isEmpty() && !"[]".equals(groupsStr)) {
                    try {
                        // SQL 返回的是 JSON 数组字符串，例如：[{"id":1,"name":"分组1"},{"id":2,"name":"分组2"}]
                        List<Map<String, Object>> parsedGroups = objectMapper.readValue(groupsStr,
                            objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
                        // 过滤掉null值
                        if (parsedGroups != null) {
                            for (Map<String, Object> group : parsedGroups) {
                                if (group != null && group.get("id") != null) {
                                    groups.add(group);
                                }
                            }
                        }
                    } catch (Exception e) {
                        // 忽略解析错误，设置为空列表
                        groups = new ArrayList<>();
                    }
                }
            } else if (groupsObj instanceof List) {
                // 如果已经是List类型，直接过滤null值
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> parsedGroups = (List<Map<String, Object>>) groupsObj;
                if (parsedGroups != null) {
                    for (Map<String, Object> group : parsedGroups) {
                        if (group != null && group.get("id") != null) {
                            groups.add(group);
                        }
                    }
                }
            }
        }
        vo.setGroups(groups);

        return vo;
    }

    /**
     * 为目录批量添加作业。
     *
     * @param catalogId 目录ID
     * @param homeworkIds 作业ID列表
     * @return 是否添加成功
     */
    public boolean addHomeworks(Long catalogId, List<Long> homeworkIds) {
        if (homeworkIds == null || homeworkIds.isEmpty()) {
            return true;
        }
        
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        Date now = new Date();
        
        List<AirpCourseCatalogHomework> list = new ArrayList<>();
        int order = 0;
        for (Long hid : homeworkIds) {
            AirpCourseCatalogHomework r = new AirpCourseCatalogHomework();
            r.setCatalogId(catalogId);
            r.setHomeworkId(hid);
            r.setIsRequired(0);
            r.setKnowledgePoint(null);
            r.setGroupIds(null);
            r.setSortOrder(order++);
            r.setCreateBy(userId);
            r.setCreateUser(username);
            r.setCreateTime(now);
            r.setUpdateBy(userId);
            r.setUpdateUser(username);
            r.setUpdateTime(now);
            list.add(r);
        }
        return mapper.insertBatch(list) > 0;
    }

    /**
     * 从目录移除作业。
     *
     * @param catalogId 目录ID
     * @param homeworkIds 作业ID列表
     * @return 是否移除成功
     */
    @Transactional
    public boolean removeHomeworks(Long catalogId, List<Long> homeworkIds) {
        if (homeworkIds == null || homeworkIds.isEmpty()) {
            return true;
        }
        
        // 先获取目录信息，以便获取 courseId
        AirpCourseCatalog catalog = catalogMapper.selectById(catalogId);
        if (catalog == null) {
            return false;
        }
        Long courseId = catalog.getCourseId();
        
        // 删除课程目录-作业关联
        int deleteCount = mapper.deleteByCatalogIdAndHomeworkIds(catalogId, homeworkIds);
        
        // 删除该作业在该课程目录下所有学生的提交记录
        if (deleteCount > 0 && courseId != null) {
            evalSubmissionMapper.deleteByCourseIdAndCatalogIdAndHomeworkIds(courseId, catalogId, homeworkIds);
        }
        
        return deleteCount > 0;
    }

    /**
     * 更新目录-作业设置（是否必学、关联知识点、学生分组）。
     *
     * @param catalogId 目录ID
     * @param homeworkId 作业ID
     * @param isRequired 是否必学（0否 1是）
     * @param knowledgePoint 关联知识点（字符串数组）
     * @param groupIds 学生分组ID列表
     * @return 是否更新成功
     */
    public boolean updateHomeworkSetting(Long catalogId, Long homeworkId, Integer isRequired, 
                                         List<String> knowledgePoint, List<Long> groupIds) {
        // 先查询关系ID
        Long relationId = mapper.selectRelationIdByCatalogIdAndHomeworkId(catalogId, homeworkId);
        if (relationId == null) {
            return false;
        }
        
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        
        // 处理知识点：如果传入空数组，表示清空知识点（转换为 "[]"）；如果传入 null，不更新该字段
        String kpJson = null;
        if (knowledgePoint != null) {
            try {
                kpJson = objectMapper.writeValueAsString(knowledgePoint);
            } catch (Exception e) {
                kpJson = null;
            }
        }
        
        // 处理分组ID列表：
        // - 如果传入 null 或空数组，默认设置为 [-1]（全部学生的虚拟分组ID）
        // - 如果传入非空数组，则使用传入的值
        String groupIdsJson = null;
        List<Long> finalGroupIds = groupIds;
        if (finalGroupIds == null || finalGroupIds.isEmpty()) {
            // 如果传入 null 或空数组，默认设置为 [-1]
            finalGroupIds = Collections.singletonList(-1L);
        }
        try {
            groupIdsJson = objectMapper.writeValueAsString(finalGroupIds);
        } catch (Exception e) {
            groupIdsJson = null;
        }
        
        return mapper.updateHomeworkSetting(relationId, isRequired, kpJson, groupIdsJson, userId, username) > 0;
    }

    /**
     * 更新目录作业的排序
     *
     * @param catalogId 目录ID
     * @param relationIds 关联ID列表（按新顺序排列）
     * @return 是否更新成功
     */
    public boolean updateSortOrder(Long catalogId, List<Long> relationIds) {
        if (relationIds == null || relationIds.isEmpty()) {
            return false;
        }

        // 验证：检查所有 relationId 是否都属于该 catalogId
        int validCount = mapper.countByCatalogIdAndRelationIds(catalogId, relationIds);
        if (validCount != relationIds.size()) {
            return false;
        }

        // 批量更新排序
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        int updatedCount = mapper.updateSortOrderBatch(catalogId, relationIds, userId, username);
        return updatedCount > 0;
    }

    /**
     * 查询指定班级的作业列表（按目录映射）。
     *
     * @param classId 班级ID
     * @return 作业列表
     */
    public List<Map<String, Object>> listHomeworksByClassId(Long classId) {
        return mapper.selectHomeworksByClassId(classId);
    }

    /**
     * 调试：查询班级作业数据。
     *
     * @param classId 班级ID
     * @return 调试数据
     */
    public List<Map<String, Object>> debugClassHomeworkData(Long classId) {
        return mapper.debugClassHomeworkData(classId);
    }

    /**
     * 安全地将对象转换为Integer（支持布尔值、字符串、整数等）
     *
     * @param value 待转换的值
     * @return Integer值，null表示输入为null或无法转换
     */
    private Integer convertToInteger(Object value) {
        if (value == null) {
            return null;
        }

        // 如果是Integer类型，直接返回
        if (value instanceof Integer) {
            return (Integer) value;
        }

        // 如果是布尔类型，true->1, false->0
        if (value instanceof Boolean) {
            return ((Boolean) value) ? 1 : 0;
        }

        // 如果是Long类型，转换为Integer
        if (value instanceof Long) {
            return ((Long) value).intValue();
        }

        // 如果是字符串，尝试解析
        if (value instanceof String) {
            String str = ((String) value).trim();
            if (str.isEmpty()) {
                return null;
            }
            // 处理布尔字符串
            if ("true".equalsIgnoreCase(str)) {
                return 1;
            }
            if ("false".equalsIgnoreCase(str)) {
                return 0;
            }
            // 处理数字字符串
            try {
                return Integer.valueOf(str);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        // 其他类型，尝试转换为字符串再解析
        try {
            String str = String.valueOf(value);
            if ("true".equalsIgnoreCase(str)) {
                return 1;
            }
            if ("false".equalsIgnoreCase(str)) {
                return 0;
            }
            return Integer.valueOf(str);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取课程作业概览
     *
     * @param courseId 课程ID
     * @param catalogId 目录ID（可选，筛选某一章节）
     * @param groupId 学生分组ID（可选，缺省表示全量）
     * @param keyword 作业标题模糊搜索
     * @param status 作业进度过滤（not_started、in_progress、ended）
     * @param reviewStatus 批阅状态过滤（0未批、1批阅中、2已批）
     * @return 作业概览响应
     */
    public HomeworkOverviewResponseVO getHomeworkOverview(
            Long courseId, Long catalogId, Long groupId,
            String keyword, String status, Integer reviewStatus) {

        // 查询作业列表
        List<Map<String, Object>> homeworkList = mapper.selectHomeworkOverview(
                courseId, catalogId, groupId, keyword, status, reviewStatus);

        // 获取课程目录列表（用于构建目录路径）
        List<AirpCourseCatalog> catalogs = catalogMapper.selectByCourseId(courseId);
        Map<Long, AirpCourseCatalog> catalogMap = catalogs.stream()
                .collect(Collectors.toMap(AirpCourseCatalog::getId, c -> c));

        // 转换数据并构建目录路径
        List<HomeworkOverviewItemVO> items = new ArrayList<>();
        int notStartedCount = 0;
        int inProgressCount = 0;
        int endedCount = 0;

        Date now = new Date();

        for (Map<String, Object> row : homeworkList) {
            HomeworkOverviewItemVO item = new HomeworkOverviewItemVO();
            item.setHomeworkId(getLongValue(row.get("homeworkId")));
            item.setHomeworkTitle(getStringValue(row.get("homeworkTitle")));
            item.setCatalogId(getLongValue(row.get("catalogId")));
            
            // 构建目录路径
            Long catalogIdValue = item.getCatalogId();
            if (catalogIdValue != null) {
                item.setCatalogPath(buildCatalogPath(catalogIdValue, catalogMap));
            }

            item.setStartTime(getDateValue(row.get("startTime")));
            item.setEndTime(getDateValue(row.get("endTime")));
            item.setReviewStatus(getIntegerValue(row.get("reviewStatus")));
            item.setReviewTime(getDateValue(row.get("reviewTime")));
            item.setSubmittedCount(getIntegerValue(row.get("submittedCount")));
            item.setTotalCount(getIntegerValue(row.get("totalCount")));
            item.setLastSubmitTime(getDateValue(row.get("lastSubmitTime")));

            // 判断作业状态并统计（根据学生提交和批阅状态）
            // 说明：三个统计项是“可叠加”的，同一份作业可以同时计入多个统计：
            // - notStarted: 有未提交的学生（totalCount > submittedCount）
            // - inProgress: 有已提交但未批阅的学生（submittedCount > 0 且 reviewStatus != 2）
            // - ended: 至少有一份提交已批阅完成（reviewStatus == 2）
            Integer submittedCount = item.getSubmittedCount() != null ? item.getSubmittedCount() : 0;
            Integer totalCount = item.getTotalCount() != null ? item.getTotalCount() : 0;
            Integer itemReviewStatus = item.getReviewStatus();
            
            // 判断是否有未提交的学生
            boolean hasUnsubmitted = totalCount > 0 && totalCount > submittedCount;
            // 判断是否有已提交但未批阅的学生
            boolean hasUnreviewed = submittedCount > 0 && (itemReviewStatus == null || itemReviewStatus != 2);
            // 判断是否存在已批阅完成的提交（reviewStatus == 2 表示至少有一份提交已完成批阅）
            boolean hasReviewed = itemReviewStatus != null && itemReviewStatus == 2;
            
            // 注意：这里不再互斥分桶，而是“能算就都算”，符合业务含义：
            // - 还有人没交 → 记在 notStarted
            // - 有人已交但整体未批完 → 记在 inProgress
            // - 至少有一份提交批阅结束 → 记在 ended
            if (hasUnsubmitted) {
                notStartedCount++;
            }
            if (hasUnreviewed) {
                inProgressCount++;
            }
            if (hasReviewed) {
                endedCount++;
            }

            items.add(item);
        }

        // 构建响应
        HomeworkOverviewResponseVO response = new HomeworkOverviewResponseVO();
        HomeworkOverviewResponseVO.SummaryVO summary = new HomeworkOverviewResponseVO.SummaryVO();
        summary.setNotStarted(notStartedCount);
        summary.setInProgress(inProgressCount);
        summary.setEnded(endedCount);
        response.setSummary(summary);
        response.setItems(items);

        return response;
    }

    /**
     * 构建目录路径（从根节点到当前节点）
     */
    private String buildCatalogPath(Long catalogId, Map<Long, AirpCourseCatalog> catalogMap) {
        List<String> pathNames = new ArrayList<>();
        AirpCourseCatalog catalog = catalogMap.get(catalogId);
        
        while (catalog != null) {
            pathNames.add(0, catalog.getName()); // 插入到列表开头
            Long parentId = catalog.getParentId();
            if (parentId == null || parentId == 0) {
                break;
            }
            catalog = catalogMap.get(parentId);
        }
        
        return String.join(" / ", pathNames);
    }

    /**
     * 判断作业进度状态
     */
    private String determineProgressStatus(Date startTime, Date endTime, Date now) {
        if (startTime == null || startTime.after(now)) {
            return "not_started";
        }
        if (endTime != null && endTime.before(now)) {
            return "ended";
        }
        return "in_progress";
    }

    /**
     * 安全获取Long值
     */
    private Long getLongValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.valueOf(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 安全获取String值
     */
    private String getStringValue(Object value) {
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    /**
     * 安全获取Integer值
     */
    private Integer getIntegerValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.valueOf(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 安全获取Date值（支持LocalDateTime、Date、Timestamp等类型转换）
     */
    private java.util.Date getDateValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof java.util.Date) {
            return (java.util.Date) value;
        }
        if (value instanceof java.time.LocalDateTime) {
            java.time.LocalDateTime ldt = (java.time.LocalDateTime) value;
            return java.util.Date.from(ldt.atZone(java.time.ZoneId.systemDefault()).toInstant());
        }
        if (value instanceof java.time.LocalDate) {
            java.time.LocalDate ld = (java.time.LocalDate) value;
            return java.util.Date.from(ld.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        }
        if (value instanceof java.sql.Timestamp) {
            return new java.util.Date(((java.sql.Timestamp) value).getTime());
        }
        if (value instanceof java.sql.Date) {
            return new java.util.Date(((java.sql.Date) value).getTime());
        }
        // 尝试通过字符串解析
        try {
            String dateStr = value.toString();
            if (dateStr != null && !dateStr.isEmpty()) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return sdf.parse(dateStr);
            }
        } catch (Exception e) {
            // 忽略解析异常
        }
        return null;
    }

}

