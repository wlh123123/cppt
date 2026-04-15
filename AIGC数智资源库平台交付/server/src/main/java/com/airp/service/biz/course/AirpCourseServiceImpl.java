package com.airp.service.biz.course;

import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpCourseBaseMapper;
import com.airp.mapper.AirpCourseGroupMapper;
import com.airp.mapper.AirpCourseFootMapper;
import com.airp.mapper.AirpCourseVersionMapper;
import com.airp.mapper.AirpCourseCatalogMapper;
import com.airp.mapper.AirpCourseCatalogResourceMapper;
import com.airp.mapper.AirpCourseCatalogHomeworkMapper;
import com.airp.mapper.AirpCourseTeacherMapper;
import com.airp.mapper.AirpCourseStudentGroupMapper;
import com.airp.mapper.AirpCourseOrgRelationMapper;
import com.airp.mapper.AirpCourseFavoriteMapper;
import com.airp.mapper.AirpOrgMapper;
import com.airp.mapper.AirpOrgStudentMapper;
import com.airp.model.dto.request.course.CourseCreateRequest;
import com.airp.model.dto.request.course.CourseUpdateRequest;
import com.airp.model.dto.request.course.CourseVersionCreateRequest;
import com.airp.model.dto.response.course.CourseVO;
import com.airp.model.dto.response.course.CourseVersionResponseVO;
import com.airp.model.dto.response.course.CourseFavoriteVO;
import com.airp.model.entity.course.*;
import com.airp.model.entity.org.AirpOrgStructure;
// 去接口化
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.airp.model.dto.response.PageResult;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * AirpCourseServiceImpl
 *
 * <p>课程服务实现，提供课程的查询、创建、更新、删除与分类树查询等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class AirpCourseServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(AirpCourseServiceImpl.class);

    @Autowired
    private AirpCourseBaseMapper AirpCourseBaseMapper;

    @Autowired
    private AirpCourseVersionMapper courseVersionMapper;

    @Autowired
    private AirpCourseCatalogMapper courseCatalogMapper;

    @Autowired
    private AirpCourseCatalogResourceMapper courseCatalogResourceMapper;

    @Autowired
    private AirpCourseCatalogHomeworkMapper courseCatalogHomeworkMapper;

    @Autowired
    private AirpCourseTeacherMapper courseTeacherMapper;

    @Autowired
    private AirpCourseStudentGroupMapper courseStudentGroupMapper;

    @Autowired
    private AirpCourseGroupMapper courseGroupMapper;

    @Autowired
    private AirpCourseOrgRelationMapper courseOrgRelationMapper;

    @Autowired
    private AirpOrgMapper orgMapper;

    @Autowired
    private AirpOrgStudentMapper orgStudentMapper;

    @Autowired
    private FileStorageServiceFactory storageFactory;

    @Autowired
    private AirpCourseFootMapper courseFootMapper;

    @Autowired
    private AirpCourseFavoriteMapper courseFavoriteMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 批量发布课程（publish_status -> 1 已上架）
     *
     * @param courseIds 课程ID数组
     * @return 成功发布的课程数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchPublishCourses(Long[] courseIds) {
        if (courseIds == null || courseIds.length == 0) {
            throw new BusinessException(ResponseCode.PARAM_ERROR, "课程ID数组不能为空");
        }
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        if (userId == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED, "未登录，无法发布课程");
        }
        // 使用批量SQL更新发布状态为1（已上架），并写入修改人/修改时间
        int rows = AirpCourseBaseMapper.batchUpdatePublishStatus(
                courseIds,
                "1",
                String.valueOf(userId),
                username != null ? username : String.valueOf(userId)
        );
        log.info("批量发布课程完成，courseIds={}, success={}", Arrays.toString(courseIds), rows);
        return rows;
    }

    /**
     * 批量取消发布课程（publish_status -> 2 已下架）
     *
     * @param courseIds 课程ID数组
     * @return 成功取消发布的课程数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchUnpublishCourses(Long[] courseIds) {
        if (courseIds == null || courseIds.length == 0) {
            throw new BusinessException(ResponseCode.PARAM_ERROR, "课程ID数组不能为空");
        }
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        if (userId == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED, "未登录，无法取消发布课程");
        }
        // 使用批量SQL更新发布状态为2（已下架），并写入修改人/修改时间
        int rows = AirpCourseBaseMapper.batchUpdatePublishStatus(
                courseIds,
                "2",
                String.valueOf(userId),
                username != null ? username : String.valueOf(userId)
        );
        log.info("批量取消发布课程完成，courseIds={}, success={}", Arrays.toString(courseIds), rows);
        return rows;
    }

    /**
     * 查询课程列表。
     *
     * @param airpCourseBase 课程查询条件
     * @return 课程VO列表
     */
    public List<CourseVO> selectAirpCourseBaseList(AirpCourseBase airpCourseBase) {
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectAirpCourseBaseList(airpCourseBase);
        return convertToCourseVOList(courseList);
    }

    /**
     * 分页查询课程列表。
     *
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param categoryIds 分类ID数组
     * @param courseStatus 状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段
     * @param sortOrder 排序方向：0=升序，1=降序
     * @return 分页结果
     */
    public PageResult<CourseVO> selectAirpCourseBaseListWithPage(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, String sortField, Integer sortOrder) {
        // 构建查询条件
        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        // 设置课程类型，如果不传则默认为 '0'（普通课程）
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        // 扩展分类：将传入的分类ID扩展为包含其所有子分组的ID集合
        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        // 启动分页（放在分类扩展之后，避免对分组查询施加排序/分页）
        PageHelper.startPage(page, size);
        // 处理排序（仅作用于课程主查询）
        String mappedSortField = mapSortField(sortField);
        if (mappedSortField != null && !mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        } else {
            // 默认按更新时间降序排列
            PageHelper.orderBy("cb.update_time DESC");
        }

        // 规范化开课状态参数：去空格、去空值、去重
        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                // 当仅单一状态时，同时设置等值条件，增强兼容性
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        log.info("开课状态参数 - normalizedStatuses: {}, 长度: {}",
                Arrays.toString(normalizedStatuses),
                normalizedStatuses != null ? normalizedStatuses.length : 0);

        // 查询数据（PageHelper会自动分页）
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectAirpCourseBaseListWithFilters(
                query, categoryIdStrings, normalizedStatuses, new Date());

        // 获取分页信息
        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);

        // 转换数据
        List<CourseVO> voList = convertToCourseVOList(courseList);

        // 返回 PageResult
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 分页查询课程列表（带作业提交人数统计）。
     *
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param categoryIds 分类ID数组
     * @param courseStatus 状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段
     * @param sortOrder 排序方向：0=升序，1=降序
     * @return 分页结果（包含作业提交人数）
     */
    public PageResult<CourseVO> selectAirpCourseBaseListWithHomeworkSubmitCount(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, String sortField, Integer sortOrder) {
        // 构建查询条件
        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        // 设置课程类型，如果不传则默认为 '0'（普通课程）
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        // 扩展分类：将传入的分类ID扩展为包含其所有子分组的ID集合
        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        // 启动分页（放在分类扩展之后，避免对分组查询施加排序/分页）
        PageHelper.startPage(page, size);
        // 处理排序（仅作用于课程主查询）
        String mappedSortField = mapSortField(sortField);
        if (mappedSortField != null && !mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        } else {
            // 默认按更新时间降序排列
            PageHelper.orderBy("cb.update_time DESC");
        }

        // 规范化开课状态参数：去空格、去空值、去重
        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                // 当仅单一状态时，同时设置等值条件，增强兼容性
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        log.info("查询课程列表（带作业提交人数统计） - normalizedStatuses: {}, 长度: {}",
                Arrays.toString(normalizedStatuses),
                normalizedStatuses != null ? normalizedStatuses.length : 0);

        // 查询数据（PageHelper会自动分页，使用带作业提交人数统计的查询方法）
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectAirpCourseBaseListWithHomeworkSubmitCount(
                query, categoryIdStrings, normalizedStatuses, new Date());

        // 获取分页信息
        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);

        // 转换数据
        List<CourseVO> voList = convertToCourseVOList(courseList);

        // 返回 PageResult
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 游客模式分页查询课程列表（全网公开 + 时间窗口 / 结束后允许查看）
     */
    public PageResult<CourseVO> selectVisitorCourseListWithPage(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, String sortField, Integer sortOrder) {

        // 1) 构建基础查询条件：关键词、课程类型，限定为普通课程时默认值为0
        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        // 2) 分类下钻：将传入的分类ID扩展为包含所有子分组的ID集合
        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        // 3) 启动分页与排序：PageHelper 只作用于课程主查询
        PageHelper.startPage(page, size);
        String mappedSortField = mapSortField(sortField);
        if (mappedSortField != null && !mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        } else {
            // 默认按更新时间降序排列
            PageHelper.orderBy("cb.update_time DESC");
        }

        // 4) 规范化课程状态数组：去空、去重，单值时同步写入 query 以增强兼容性
        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        // 5) 生成查询结果：Mapper 限定 public_setting='2' 且满足时间窗口/允许结束后查看
        Date now = new Date();
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectVisitorCourseList(
                query, categoryIdStrings, normalizedStatuses, now);

        // 6) 转换并返回分页数据
        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);
        List<CourseVO> voList = convertToCourseVOList(courseList);
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 非不公开课程分页（包含指定范围与全网公开，需满足时间窗口/允许结束后查看）
     */
    public PageResult<CourseVO> selectNonPrivateCourseListWithPage(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, String sortField, Integer sortOrder) {

        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        PageHelper.startPage(page, size);
        String mappedSortField = mapSortField(sortField);
        if (mappedSortField != null && !mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        } else {
            PageHelper.orderBy("cb.update_time DESC");
        }

        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        Date now = new Date();
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectNonPrivateCourseList(
                query, categoryIdStrings, normalizedStatuses, now);

        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);
        List<CourseVO> voList = convertToCourseVOList(courseList);
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 非不公开课程分页（带学习人数统计，支持按学习人数排序）
     * 
     * <p>实现方式：先查询所有符合条件的课程，实时统计学习人数，在内存中排序，然后分页</p>
     *
     * @param page 页码
     * @param size 每页大小
     * @param keyword 关键词
     * @param categoryIds 分类ID数组
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型
     * @param sortOrder 排序方向：0=升序，1=降序（默认降序）
     * @return 分页课程列表
     */
    public PageResult<CourseVO> selectNonPrivateCourseListWithLearnedCountWithPage(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, Integer sortOrder) {

        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        // 1. 先查询所有符合条件的课程（不分页）
        Date now = new Date();
        List<AirpCourseBase> allCourseList = AirpCourseBaseMapper.selectNonPrivateCourseList(
                query, categoryIdStrings, normalizedStatuses, now);

        // 2. 实时统计学习人数并填充到 studentCount
        fillCourseVisitorCounts(allCourseList);

        // 3. 在内存中按 studentCount 排序
        boolean isDesc = (sortOrder == null || sortOrder == 1); // 默认降序
        allCourseList.sort((c1, c2) -> {
            Integer count1 = c1.getStudentCount() != null ? c1.getStudentCount() : 0;
            Integer count2 = c2.getStudentCount() != null ? c2.getStudentCount() : 0;
            int compare = Integer.compare(count1, count2);
            return isDesc ? -compare : compare; // 降序取反，升序正常
        });

        // 4. 手动分页
        long total = allCourseList.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, (int) total);
        List<AirpCourseBase> pagedCourseList = (start < total) 
                ? allCourseList.subList(start, end) 
                : new ArrayList<>();

        // 5. 转换为 VO
        List<CourseVO> voList = convertToCourseVOList(pagedCourseList);
        return PageResult.of(voList, page, size, total);
    }

    /**
     * 游客模式查询课程列表（不分页，用于构建分组树等场景）
     * 
     * <p>查询条件：全网公开 + 未删除 + 状态正常 +（当前时间在起止期内 或 允许结束后查看）</p>
     * 
     * @param courseType 课程类型：0=普通课程，1=微课（可为空，为空时查询所有类型）
     * @return 符合条件的课程列表
     */
    public List<AirpCourseBase> selectVisitorCourseList(String courseType) {
        // 构建查询条件
        AirpCourseBase query = new AirpCourseBase();
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        }

        // 调用 Mapper 查询（不分页，返回所有符合条件的课程）
        Date now = new Date();
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectVisitorCourseList(
                query, null, null, now);

        return courseList;
    }

    /**
     * 查询非不公开课程列表（指定范围 + 全网公开），需满足时间窗口/允许结束后查看
     *
     * @param courseType 课程类型：0=普通课程，1=微课（可为空，为空时查询所有类型）
     * @return 符合条件的课程列表
     */
    public List<AirpCourseBase> selectNonPrivateCourseList(String courseType) {
        AirpCourseBase query = new AirpCourseBase();
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        }
        Date now = new Date();
        return AirpCourseBaseMapper.selectNonPrivateCourseList(query, null, null, now);
    }

    /**
     * 学生（登录态）可见课程列表，组合三类可见范围：
     * 1. airp_course_student_group_relation 中直接关联的课程；
     * 2. 学生所在组织及其所有上级组织被课程公开（airp_course_org_relation）；
     * 3. 全网公开的课程。
     * 同时要求课程未删除、状态正常，并满足“当前时间在起止期内”或“允许结束后可看”条件。
     */
    public PageResult<CourseVO> selectStudentVisibleCourseListWithPage(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, String sortField, Integer sortOrder) {

        // 1) 构建基础查询条件：关键词、课程类型
        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        // 2) 分类下钻：将传入的分类 ID 扩展为包含所有子分组
        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        // 3) 规范化课程状态数组：去空、去重，单值时同步写入 query
        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        // 4) 获取学生ID，以及其所属组织ID集合（含所有祖先节点）
        // 注意：必须在设置PageHelper之前获取，避免PageHelper的线程本地状态影响查询
        String studentId = getCurrentStudentId();
        List<String> deptIdList = getStudentDeptIds();
        Set<String> deptWithAncestors = deptIdList.isEmpty() ? new LinkedHashSet<>()
                : getAllAncestorDeptIds(deptIdList);

        List<String> deptParam = deptWithAncestors.isEmpty()
                ? (deptIdList.isEmpty() ? null : deptIdList)
                : new ArrayList<>(deptWithAncestors);

        // 5) 分页与排序（驼峰字段映射为数据库列）
        // 注意：必须在获取学生部门ID之后设置，避免影响其他查询
        PageHelper.startPage(page, size);
        String mappedSortField = mapSortField(sortField);
        if (mappedSortField != null && !mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        } else {
            // 默认按更新时间降序排列
            PageHelper.orderBy("cb.update_time DESC");
        }

        // 6) 调用 Mapper：利用 exists 子查询合并"学生直接关联""组织授权""全网公开"，并套用时间窗口
        Date now = new Date();
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectStudentVisibleCourseList(
                query,
                categoryIdStrings,
                normalizedStatuses,
                studentId,
                deptParam,
                now
        );
        // 7) 返回分页结果
        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);
        List<CourseVO> voList = convertToCourseVOList(courseList);
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 获取学生可见的课程列表（不分页，用于构建分组等场景）
     *
     * @param courseType 课程类型：0=普通课程，1=微课
     * @return 学生可见的课程列表
     */
    public List<AirpCourseBase> getStudentVisibleCourseList(String courseType) {
        // 1) 构建基础查询条件：课程类型
        AirpCourseBase query = new AirpCourseBase();
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        // 2) 获取学生ID，以及其所属组织ID集合（含所有祖先节点）
        String studentId = getCurrentStudentId();
        List<String> deptIdList = getStudentDeptIds();
        Set<String> deptWithAncestors = deptIdList.isEmpty() ? new LinkedHashSet<>()
                : getAllAncestorDeptIds(deptIdList);

        List<String> deptParam = deptWithAncestors.isEmpty()
                ? (deptIdList.isEmpty() ? null : deptIdList)
                : new ArrayList<>(deptWithAncestors);

        // 3) 调用 Mapper：利用 exists 子查询合并"学生直接关联""组织授权""全网公开"，并套用时间窗口
        // 注意：不分页，所以不使用PageHelper
        Date now = new Date();
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectStudentVisibleCourseList(
                query,
                null, // categoryIds - 不限制分类
                null, // statuses - 不限制状态
                studentId,
                deptParam,
                now
        );

        return courseList;
    }

    /**
     * 将前端排序字段（驼峰）映射为数据库列（带表别名）
     * 支持的排序字段：courseName课程名称、studentCount学生数量、createTime创建时间、updateTime更新时间、courseStatus课程状态等
     * 默认使用 cb.update_time DESC
     */
    private String mapSortField(String sortField) {
        if (sortField == null || sortField.isEmpty()) {
            return "cb.update_time";
        }
        
        // 字段名映射：Java字段名（驼峰） -> 数据库字段名（下划线，带表别名）
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("courseName", "cb.course_name");
        fieldMap.put("studentCount", "cb.student_count");
        fieldMap.put("createTime", "cb.create_time");
        fieldMap.put("updateTime", "cb.update_time");
        fieldMap.put("courseStatus", "cb.course_status");
        fieldMap.put("courseType", "cb.course_type");
        fieldMap.put("startDate", "cb.start_date");
        fieldMap.put("endDate", "cb.end_date");
        fieldMap.put("creditSetting", "cb.credit_setting");
        fieldMap.put("creditHoursSetting", "cb.credit_hours_setting");
        
        return fieldMap.getOrDefault(sortField, "cb.update_time");
    }

    /**
     * 扩展课程分组ID：包含当前分组及其所有子分组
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
            if (rootId == null) {
                continue;
            }
            result.add(rootId);
            collectChildCourseGroupIds(rootId, childrenMap, result);
        }
        return new ArrayList<>(result);
    }

    /**
     * 递归收集子课程分组ID
     */
    private void collectChildCourseGroupIds(Long parentId,
                                            Map<Long, List<AirpCourseGroup>> childrenMap,
                                            Set<Long> result) {
        List<AirpCourseGroup> children = childrenMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return;
        }
        for (AirpCourseGroup child : children) {
            if (child == null) {
                continue;
            }
            Long id = child.getGroupId();
            if (id == null) {
                continue;
            }
            if (result.add(id)) {
                collectChildCourseGroupIds(id, childrenMap, result);
            }
        }
    }

    /**
     * 获取当前登录学生ID（从 SecurityUtils 中解析）。
     *
     * @return 学生ID字符串，无法获取时返回 null
     */
    private String getCurrentStudentId() {
        try {
            Long userId = SecurityUtils.getUserId();
            return String.valueOf(userId);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前学生直接所属的组织 ID 列表。
     * 从 airp_org_student 表中获取 dept_list 字段（JSON格式），解析出所有的 id，
     * 然后到 airp_org_structure 获取所有的 parent_id，包括 dept_list 的 id。
     *
     * @return 组织 ID 列表（包含所有父级部门ID）；如无法解析则返回空列表
     */
    private List<String> getStudentDeptIds() {
        List<String> deptIds = new ArrayList<>();
        try {
            // 1. 获取当前用户ID
            String userId = getCurrentStudentId();
            if (userId == null || userId.isEmpty()) {
                return deptIds;
            }

            // 2. 从 airp_org_student 表中查询 dept_list 字段（JSON格式）
            String deptListJson = orgStudentMapper.selectDeptListByUserId(userId);
            if (deptListJson == null || deptListJson.isEmpty()) {
                return deptIds;
            }

            // 3. 解析 JSON，提取所有的 id
            try {
                List<Map<String, Object>> deptList = objectMapper.readValue(deptListJson,
                        new TypeReference<List<Map<String, Object>>>() {});
                if (deptList != null && !deptList.isEmpty()) {
                    for (Map<String, Object> dept : deptList) {
                        if (dept == null) {
                            continue;
                        }
                        Object idObj = dept.get("id");
                        if (idObj == null) {
                            idObj = dept.get("sourceDeptId");
                        }
                        if (idObj != null) {
                            String deptId = String.valueOf(idObj);
                            if (!deptId.isEmpty() && !"null".equalsIgnoreCase(deptId)) {
                                deptIds.add(deptId);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // JSON解析失败，返回空列表
                return deptIds;
            }

            // 4. 如果获取到了部门ID，则获取所有父级部门ID（包括这些部门ID本身）
            if (!deptIds.isEmpty()) {
                Set<String> allDeptIds = getAllAncestorDeptIds(deptIds);
                return new ArrayList<>(allDeptIds);
            }
        } catch (Exception ignored) {
        }
        return deptIds;
    }

    /**
     * 通过反射读取对象的 getter 方法。
     *
     * @param obj 对象实例
     * @param methodName getter 方法名
     * @return 方法返回值，失败返回 null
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
     * 根据组织 ID 列表，递归向上查找所有祖先组织 ID。
     *
     * @param deptIds 学生直接组织 ID
     * @return 包含所有祖先节点的有序集合
     */
    private Set<String> getAllAncestorDeptIds(List<String> deptIds) {
        Set<String> allDeptIds = new LinkedHashSet<>();
        if (deptIds == null || deptIds.isEmpty()) {
            return allDeptIds;
        }
        Queue<String> queue = new LinkedList<>(deptIds);
        Set<String> processed = new HashSet<>();

        while (!queue.isEmpty()) {
            List<String> batch = new ArrayList<>();
            while (!queue.isEmpty() && batch.size() < 100) {
                String id = queue.poll();
                if (id != null && processed.add(id)) {
                    allDeptIds.add(id);
                    batch.add(id);
                }
            }

            if (batch.isEmpty()) {
                continue;
            }

            List<AirpOrgStructure> orgs = orgMapper.selectOrgStructuresByDeptIds(batch);
            if (orgs == null) {
                continue;
            }
            for (AirpOrgStructure org : orgs) {
                if (org == null) {
                    continue;
                }
                String parentId = org.getParentId();
                if (parentId != null && !parentId.isEmpty() && !"0".equals(parentId) && !processed.contains(parentId)) {
                    queue.offer(parentId);
                }
            }
        }
        return allDeptIds;
    }

    /**
     * 根据分类查询课程列表。
     *
     * @param courseCategory 课程分类
     * @return 课程VO列表
     */
    public List<CourseVO> selectCoursesByCategory(String courseCategory) {
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectCoursesByCategory(courseCategory);
        return convertToCourseVOList(courseList);
    }

    /**
     * 关键字搜索课程。
     *
     * @param keyword 关键字
     * @return 课程VO列表
     */
    public List<CourseVO> searchCoursesByKeyword(String keyword) {
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.searchCoursesByKeyword(keyword);
        return convertToCourseVOList(courseList);
    }

    /**
     * 根据ID查询课程详情。
     *
     * @param courseId 课程ID
     * @return 课程VO
     */
    public CourseVO selectAirpCourseBaseByCourseId(Long courseId) {
        AirpCourseBase course = AirpCourseBaseMapper.selectAirpCourseBaseByCourseId(courseId);
        //响应层推导课程状态
        applyCourseStatus(course, new Date());
        applyCourseVisitorCount(course);
        CourseVO vo = convertToCourseVO(course);
        // 组装公开范围组织（含名称）
        try {
            List<Map<String, Object>> items = courseOrgRelationMapper.selectDeptIdAndNameByCourseId(courseId);
            if (items != null && !items.isEmpty()) {
                List<CourseVO.PublicSettingItem> list = new ArrayList<>();
                for (Map<String, Object> m : items) {
                    CourseVO.PublicSettingItem item = new CourseVO.PublicSettingItem();
                    Object id = m.get("id");
                    Object name = m.get("name");
                    item.setId(id != null ? String.valueOf(id) : null);
                    item.setName(name != null ? String.valueOf(name) : null);
                    list.add(item);
                }
                vo.setPublicSettingIds(list);
            } else {
                vo.setPublicSettingIds(new ArrayList<>());
            }
        } catch (Exception ignore) {
        }
        return vo;
    }

    /**
     * 刷新课程状态，按当前时间批量更新
     */
    public int refreshCourseStatuses() {
        Date now = new Date();
        int finished = AirpCourseBaseMapper.updateCourseStatusToFinished(now);
        //不用更新成未开始状态
        int notStarted = 0; //AirpCourseBaseMapper.updateCourseStatusToNotStarted(now);
        int inProgress = AirpCourseBaseMapper.updateCourseStatusToInProgress(now);
        int total = finished + notStarted + inProgress;
        log.info("课程状态刷新完成：finished={}, notStarted={}, inProgress={}, total={}",
                finished, notStarted, inProgress, total);
        return total;
    }

    /**
     * 新增课程。
     *
     * @param courseCreateRequest 创建请求
     * @return 插入的课程ID
     */
    public Long insertAirpCourseBase(CourseCreateRequest courseCreateRequest) {
        AirpCourseBase course = new AirpCourseBase();
        BeanUtils.copyProperties(courseCreateRequest, course);

        // 处理课程关键词：将 List<String> 转为 JSON 字符串
        if (courseCreateRequest.getCourseKeywords() != null) {
            try {
                String keywordsJson = objectMapper.writeValueAsString(courseCreateRequest.getCourseKeywords());
                course.setCourseKeywords(keywordsJson);
            } catch (Exception e) {
                throw new BusinessException(ResponseCode.INTERNAL_ERROR, "课程关键词转换失败：" + e.getMessage());
            }
        }

        // 设置默认值
        if (course.getCourseType() == null || course.getCourseType().isEmpty()) {
            course.setCourseType("0"); // 默认普通课程
        }
        if (course.getAllowReference() == null || course.getAllowReference().isEmpty()) {
            course.setAllowReference("1"); // 默认允许被引用
        }
        if (course.getPublishStatus() == null || course.getPublishStatus().isEmpty()) {
            course.setPublishStatus("0"); // 默认待发布
        }
        course.setStudentCount(0);
        course.setCourseStatus("0");
        course.setStatus("0");
        course.setDelFlag("0");
        course.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        course.setCreateUser(SecurityUtils.getUsername());
        course.setCreateTime(new Date());
        course.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        course.setUpdateUser(SecurityUtils.getUsername());
        course.setUpdateTime(new Date());

        int result = AirpCourseBaseMapper.insertAirpCourseBase(course);

        // 写入公开范围组织关联
        try {
            List<String> deptIds = courseCreateRequest.getPublicSettingIds();
            if (deptIds != null && !deptIds.isEmpty()) {
                upsertCourseOrgRelations(course.getCourseId(), deptIds);
            }
        } catch (Exception ignore) {
        }

        // 返回插入后的课程ID
        return course.getCourseId();
    }

    /**
     * 更新课程信息。
     *
     * @param courseId 课程ID
     * @param courseUpdateRequest 更新请求
     * @return 更新条数
     */
    public int updateAirpCourseBase(Long courseId, CourseUpdateRequest courseUpdateRequest) {
        AirpCourseBase course = new AirpCourseBase();
        BeanUtils.copyProperties(courseUpdateRequest, course);

        // 处理课程关键词：将 List<String> 转为 JSON 字符串
        if (courseUpdateRequest.getCourseKeywords() != null) {
            try {
                String keywordsJson = objectMapper.writeValueAsString(courseUpdateRequest.getCourseKeywords());
                course.setCourseKeywords(keywordsJson);
            } catch (Exception e) {
                throw new BusinessException(ResponseCode.INTERNAL_ERROR, "课程关键词转换失败：" + e.getMessage());
            }
        }

        course.setCourseId(courseId);
        course.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        course.setUpdateUser(SecurityUtils.getUsername());
        course.setUpdateTime(new Date());
        int updated = AirpCourseBaseMapper.updateAirpCourseBase(course);

        // 更新公开范围组织关联（先删后插）
        try {
            List<String> deptIds = courseUpdateRequest.getPublicSettingIds();
            if (deptIds != null) {
                upsertCourseOrgRelations(courseId, deptIds);
            }
        } catch (Exception ignore) {
        }

        return updated;
    }

    /**
     * 更新课程信息（旧方法，保留兼容性）。
     *
     * @param AirpCourseBase 课程实体
     * @return 更新条数
     */
    public int updateAirpCourseBase(AirpCourseBase AirpCourseBase) {
        AirpCourseBase.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        AirpCourseBase.setUpdateUser(SecurityUtils.getUsername());
        AirpCourseBase.setUpdateTime(new Date());
        return AirpCourseBaseMapper.updateAirpCourseBase(AirpCourseBase);
    }

    /**
     * 批量删除课程。
     *
     * @param courseIds 课程ID数组
     * @return 删除条数
     */
    public int deleteAirpCourseBaseByCourseIds(Long[] courseIds) {
        return AirpCourseBaseMapper.deleteAirpCourseBaseByCourseIds(courseIds);
    }

    /**
     * 删除单个课程。
     *
     * @param courseId 课程ID
     * @return 删除条数
     */
    public int deleteAirpCourseBaseByCourseId(Long courseId) {
        return AirpCourseBaseMapper.deleteAirpCourseBaseByCourseId(courseId);
    }


    /**
     * 批量将课程移动到指定课程分类。
     *
     * <p>为兼容现有Mapper，此处采用逐条更新方式：为每个课程设置 courseCategoryId 并调用 update 方法。</p>
     *
     * @param courseIds 课程ID数组
     * @param targetCategoryId 目标课程分类ID
     * @param targetCategoryName 目标课程分类名称
     * @return 成功更新的记录条数
     */
    public int moveCoursesToCategory(Long[] courseIds, Long targetCategoryId, String targetCategoryName) {
        if (courseIds == null || courseIds.length == 0) {
            return 0;
        }

        return AirpCourseBaseMapper.moveCoursesToCategory(
                courseIds,
                String.valueOf(targetCategoryId),
                targetCategoryName,
                String.valueOf(SecurityUtils.getUserId()),
                SecurityUtils.getUsername(),
                new Date()
        );
    }

    /**
     * 转换为CourseVO列表
     */
    private List<CourseVO> convertToCourseVOList(List<AirpCourseBase> courseList) {
        List<CourseVO> voList = new ArrayList<>();
        if (courseList == null || courseList.isEmpty()) {
            return voList;
        }
        //响应层推导课程状态
        applyCourseStatuses(courseList, new Date());
        fillCourseVisitorCounts(courseList);
        for (AirpCourseBase course : courseList) {
            voList.add(convertToCourseVO(course));
        }
        return voList;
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

        // 组装审计信息（createBy/updateBy、createTime/updateTime）
        VOConverterUtils.convertAuditFieldsFromEntity(vo, course);

        // 处理课程关键词：将 JSON 字符串转为 List<String>
        if (course.getCourseKeywords() != null && !course.getCourseKeywords().isEmpty()) {
            try {
                List<String> keywords = objectMapper.readValue(course.getCourseKeywords(),
                        new TypeReference<List<String>>() {});
                vo.setCourseKeywords(keywords);
            } catch (Exception e) {
                // 如果解析失败，设置为空列表
                vo.setCourseKeywords(new ArrayList<>());
            }
        }

        // 生成课程封面预览URL（如果courseCover是storagePath，则生成URL；如果是完整URL，则直接使用）
        String courseCover = course.getCourseCover();
        if (courseCover != null && !courseCover.isEmpty()) {
            if (courseCover.startsWith("http://") || courseCover.startsWith("https://")) {
                // 如果是完整URL，直接使用
                vo.setCourseCoverUrl(courseCover);
            } else {
                // 如果是storagePath，通过存储服务生成URL
                try {
                    IFileStorageService storage = storageFactory.getCommonStorageService();
                    String url = storage.getFileUrl(courseCover);
                    vo.setCourseCoverUrl(url);
                } catch (Exception e) {
                    // 如果生成URL失败，设置为null
                    vo.setCourseCoverUrl(null);
                }
            }
        }

        // 生成宣传视频预览URL（如果promoVideo是storagePath，则生成URL；如果是完整URL，则直接使用）
        String promoVideo = course.getPromoVideo();
        if (promoVideo != null && !promoVideo.isEmpty()) {
            if (promoVideo.startsWith("http://") || promoVideo.startsWith("https://")) {
                // 如果是完整URL，直接使用
                vo.setPromoVideoUrl(promoVideo);
            } else {
                // 如果是storagePath，通过存储服务生成URL
                try {
                    IFileStorageService storage = storageFactory.getCommonStorageService();
                    String url = storage.getFileUrl(promoVideo);
                    vo.setPromoVideoUrl(url);
                } catch (Exception e) {
                    // 如果生成URL失败，设置为null
                    vo.setPromoVideoUrl(null);
                }
            }
        }

        return vo;
    }

    /**
     * 为课程列表补充访问学生数量
     */
    private void fillCourseVisitorCounts(List<AirpCourseBase> courseList) {
        if (courseList == null || courseList.isEmpty()) {
            return;
        }
        List<Long> courseIds = courseList.stream()
                .map(AirpCourseBase::getCourseId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (courseIds.isEmpty()) {
            return;
        }
        List<Map<String, Object>> rows = courseFootMapper.countDistinctStudentsByCourseIds(courseIds);
        Map<Long, Integer> countMap = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object idObj = row.get("courseId");
                Object cntObj = row.get("visitCount");
                if (idObj == null) {
                    continue;
                }
                Long courseId = idObj instanceof Number ? ((Number) idObj).longValue()
                        : Long.valueOf(String.valueOf(idObj));
                int count = cntObj == null ? 0
                        : (cntObj instanceof Number ? ((Number) cntObj).intValue()
                        : Integer.parseInt(String.valueOf(cntObj)));
                countMap.put(courseId, count);
            }
        }
        for (AirpCourseBase course : courseList) {
            if (course == null || course.getCourseId() == null) {
                continue;
            }
            course.setStudentCount(countMap.getOrDefault(course.getCourseId(), 0));
        }
    }

    /**
     * 为单个课程补充访问学生数量
     */
    private void applyCourseVisitorCount(AirpCourseBase course) {
        if (course == null || course.getCourseId() == null) {
            return;
        }
        int count = courseFootMapper.countDistinctStudentsByCourseId(course.getCourseId());
        course.setStudentCount(count);
    }

    private void applyCourseStatuses(List<AirpCourseBase> courseList, Date now) {
        if (courseList == null || courseList.isEmpty()) {
            return;
        }
        Date reference = now != null ? now : new Date();
        for (AirpCourseBase course : courseList) {
            applyCourseStatus(course, reference);
        }
    }

    private void applyCourseStatus(AirpCourseBase course, Date now) {
        if (course == null) {
            return;
        }
        Date refDate = now != null ? now : new Date();
        Date start = course.getStartDate();
        Date end = course.getEndDate();
        if (start == null && end == null) {
            return;
        }

        LocalDate today = refDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate startDay = start != null ? start.toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null;
        LocalDate endDay = end != null ? end.toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null;

        // 未开始：今天在开始日之前
        if (startDay != null && today.isBefore(startDay)) {
            course.setCourseStatus("0");
            return;
        }
        // 已结束：今天在结束日之后
        if (endDay != null && today.isAfter(endDay)) {
            course.setCourseStatus("2");
            return;
        }
        // 其他情况（处于 [startDay, endDay] 区间内，或只有一端有值）视为进行中
        course.setCourseStatus("1");
    }

    /**
     * 创建课程子版本
     * 
     * <p>完整复制课程的所有内容，包括：课程基本信息、课程目录、目录资源、目录作业、教学团队、学生分组等</p>
     *
     * @param originalCourseId 原始课程ID
     * @param request 创建版本请求
     * @return 版本响应信息
     */
    @Transactional(rollbackFor = Exception.class)
    public CourseVersionResponseVO createVersion(Long originalCourseId, CourseVersionCreateRequest request) {
        // 1. 验证原始课程是否存在
        AirpCourseBase originalCourse = AirpCourseBaseMapper.selectAirpCourseBaseByCourseId(originalCourseId);
        if (originalCourse == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "原始课程不存在");
        }

        // 2. 检查版本号是否已存在
        AirpCourseVersion existingVersion = courseVersionMapper.selectByOriginalCourseIdAndVersionCode(
                originalCourseId, request.getVersionCode());
        if (existingVersion != null) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR, "该版本号已存在，请使用其他版本号");
        }

        // 3. 复制课程基本信息
        CourseCreateRequest courseCreateRequest = new CourseCreateRequest();
        BeanUtils.copyProperties(originalCourse, courseCreateRequest);
        
        // 处理课程关键词：将 JSON 字符串转为 List<String>
        if (originalCourse.getCourseKeywords() != null && !originalCourse.getCourseKeywords().isEmpty()) {
            try {
                List<String> keywords = objectMapper.readValue(originalCourse.getCourseKeywords(),
                        new TypeReference<List<String>>() {});
                courseCreateRequest.setCourseKeywords(keywords);
            } catch (Exception e) {
                courseCreateRequest.setCourseKeywords(new ArrayList<>());
            }
        }
        
        // 修改课程名称，使用"原课程名-版本号"格式
        String newCourseName = originalCourse.getCourseName() + "-" + request.getVersionCode();
        courseCreateRequest.setCourseName(newCourseName);
        
        // 创建新课程
        Long newCourseId = insertAirpCourseBase(courseCreateRequest);

        // 4. 复制课程目录（递归复制）
        Map<Long, Long> catalogIdMapping = copyCourseCatalogs(originalCourseId, newCourseId);

        // 5. 复制目录资源
        copyCourseCatalogResources(originalCourseId, catalogIdMapping);

        // 6. 复制目录作业（需要先复制作业本身，再复制关联关系）
        copyCourseCatalogHomeworks(originalCourseId, newCourseId, catalogIdMapping);

        // 7. 复制教学团队
        copyCourseTeachers(originalCourseId, newCourseId);

        // 8. 复制学生分组（仅分组结构，不包含学生）
        copyCourseStudentGroups(originalCourseId, newCourseId);

        // 9. 创建版本记录
        AirpCourseVersion version = new AirpCourseVersion();
        version.setOriginalCourseId(originalCourseId);
        version.setVersionCourseId(newCourseId);
        version.setVersionCode(request.getVersionCode());
        version.setVersionName(request.getVersionName());
        version.setVersionDescription(request.getVersionDescription());
        version.setParentVersionId(request.getParentVersionId());
        version.setIsCurrent(0); // 新版本默认不是当前版本
        version.setStatus(0); // 草稿状态
        version.setDelFlag(0);
        version.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        version.setCreateUser(SecurityUtils.getUsername());
        version.setCreateTime(new Date());
        version.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        version.setUpdateUser(SecurityUtils.getUsername());
        version.setUpdateTime(new Date());

        int result = courseVersionMapper.insert(version);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "创建版本记录失败");
        }

        // 10. 构建返回结果
        CourseVersionResponseVO response = new CourseVersionResponseVO();
        response.setVersionId(version.getVersionId());
        response.setOriginalCourseId(version.getOriginalCourseId());
        response.setVersionCourseId(version.getVersionCourseId());
        response.setVersionCode(version.getVersionCode());
        response.setVersionName(version.getVersionName());
        response.setVersionDescription(version.getVersionDescription());
        response.setIsCurrent(version.getIsCurrent());

        return response;
    }

    /**
     * 分页查询课程资源库（允许被引用且已发布的课程）。
     *
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param categoryIds 分类ID数组
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段
     * @param sortOrder 排序方向：0=升序，1=降序
     * @return 分页结果
     */
    public PageResult<CourseVO> selectReferenceablePublishedCourseListWithPage(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, String sortField, Integer sortOrder) {
        // 构建查询条件
        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        // 扩展分类：将传入的分类ID扩展为包含其所有子分组的ID集合
        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        // 启动分页
        PageHelper.startPage(page, size);
        // 处理排序
        String mappedSortField = mapSortField(sortField);
        if (mappedSortField != null && !mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        } else {
            // 默认按更新时间降序排列
            PageHelper.orderBy("cb.update_time DESC");
        }

        // 规范化开课状态参数：去空格、去空值、去重
        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        // 查询数据（PageHelper会自动分页）
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectReferenceablePublishedCourseList(
                query, categoryIdStrings, normalizedStatuses, new Date());

        // 获取分页信息
        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);

        // 转换数据
        List<CourseVO> voList = convertToCourseVOList(courseList);

        // 返回 PageResult
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 分页查询我创建的课程列表。
     *
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param categoryIds 分类ID数组
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段
     * @param sortOrder 排序方向：0=升序，1=降序
     * @return 分页结果
     */
    public PageResult<CourseVO> selectMyCreatedCourseListWithPage(
            Integer page, Integer size, String keyword, Long[] categoryIds,
            String[] courseStatus, String courseType, String sortField, Integer sortOrder) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED, "未登录，无法查询我创建的课程");
        }

        // 构建查询条件
        AirpCourseBase query = new AirpCourseBase();
        if (keyword != null && !keyword.isEmpty()) {
            query.setCourseName(keyword);
        }
        if (courseType != null && !courseType.isEmpty()) {
            query.setCourseType(courseType);
        } else {
            query.setCourseType("0");
        }

        // 扩展分类：将传入的分类ID扩展为包含其所有子分组的ID集合
        String[] categoryIdStrings = null;
        if (categoryIds != null && categoryIds.length > 0) {
            List<Long> expandedIds = expandCourseGroupIds(categoryIds);
            categoryIdStrings = new String[expandedIds.size()];
            for (int i = 0; i < expandedIds.size(); i++) {
                categoryIdStrings[i] = String.valueOf(expandedIds.get(i));
            }
        }

        // 启动分页
        PageHelper.startPage(page, size);
        // 处理排序
        String mappedSortField = mapSortField(sortField);
        if (mappedSortField != null && !mappedSortField.isEmpty()) {
            String orderBy = mappedSortField + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            PageHelper.orderBy(orderBy);
        } else {
            // 默认按更新时间降序排列
            PageHelper.orderBy("cb.update_time DESC");
        }

        // 规范化开课状态参数：去空格、去空值、去重
        String[] normalizedStatuses = null;
        if (courseStatus != null && courseStatus.length > 0) {
            List<String> statusList = new ArrayList<>();
            for (String s : courseStatus) {
                if (s == null) {
                    continue;
                }
                String v = s.trim();
                if (!v.isEmpty() && !statusList.contains(v)) {
                    statusList.add(v);
                }
            }
            if (!statusList.isEmpty()) {
                normalizedStatuses = statusList.toArray(new String[0]);
                if (normalizedStatuses.length == 1) {
                    query.setCourseStatus(normalizedStatuses[0]);
                }
            }
        }

        // 查询数据（PageHelper会自动分页）
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectMyCreatedCourseList(
                query, categoryIdStrings, normalizedStatuses, String.valueOf(userId), new Date());

        // 获取分页信息
        PageInfo<AirpCourseBase> pageInfo = new PageInfo<>(courseList);

        // 转换数据
        List<CourseVO> voList = convertToCourseVOList(courseList);

        // 返回 PageResult
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 分页查询我的收藏课程列表。
     *
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param courseType 课程类型
     * @param courseCategory 课程分类
     * @param sortField 排序字段：courseName / favoriteTime
     * @param sortOrder 排序方向：0=升序，1=降序
     * @return 分页结果
     */
    public PageResult<CourseFavoriteVO> selectMyFavoriteCourseListWithPage(
            Integer page, Integer size, String keyword, String courseType,
            String courseCategory, String sortField, Integer sortOrder) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED, "未登录，无法查询收藏课程");
        }

        // 启动分页
        PageHelper.startPage(page, size);

        // 处理排序（收藏列表的排序字段映射）
        // 注意：Mapper XML 中的排序会被 PageHelper.orderBy 覆盖
        String orderByClause = null;
        if (sortField != null && !sortField.isEmpty()) {
            if ("courseName".equals(sortField)) {
                orderByClause = "c.course_name" + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            } else if ("favoriteTime".equals(sortField)) {
                orderByClause = "f.favorite_time" + ((sortOrder != null && sortOrder == 1) ? " DESC" : " ASC");
            }
        }
        if (orderByClause == null) {
            // 默认按收藏时间降序
            orderByClause = "f.favorite_time DESC";
        }
        PageHelper.orderBy(orderByClause);

        // 1. 先查询收藏记录（带分页和排序，仅获取 favoriteId, courseId, favoriteTime）
        List<AirpCourseFavorite> favoriteRecords = courseFavoriteMapper.selectUserFavoriteRecords(
                String.valueOf(userId), keyword, courseType, courseCategory, sortField, sortOrder);

        // 获取分页信息（需要在查询完整课程信息之前获取，因为后续查询会改变 PageInfo）
        PageInfo<AirpCourseFavorite> pageInfo = new PageInfo<>(favoriteRecords);
        long total = pageInfo.getTotal();

        // 2. 从收藏记录中提取 courseId 列表（保持顺序）
        List<Long> courseIds = favoriteRecords.stream()
                .map(AirpCourseFavorite::getCourseId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (courseIds.isEmpty()) {
            // 如果没有收藏记录，直接返回空列表
            return PageResult.of(new ArrayList<>(), page, size, total);
        }

        // 3. 批量查询完整的课程信息
        List<AirpCourseBase> courseList = AirpCourseBaseMapper.selectAirpCourseBaseByCourseIds(courseIds);

        // 4. 转换为 CourseVO（包含完整的课程信息处理，如封面URL、视频URL等）
        List<CourseVO> courseVOList = convertToCourseVOList(courseList);

        // 5. 创建 courseId -> CourseVO 的映射，便于快速查找
        Map<Long, CourseVO> courseVOMap = courseVOList.stream()
                .collect(Collectors.toMap(CourseVO::getCourseId, vo -> vo, (v1, v2) -> v1));

        // 6. 创建 favoriteId -> favoriteRecord 的映射，便于快速查找
        Map<Long, AirpCourseFavorite> favoriteMap = favoriteRecords.stream()
                .collect(Collectors.toMap(AirpCourseFavorite::getFavoriteId, record -> record, (v1, v2) -> v1));

        // 7. 按照收藏记录的顺序组装 CourseFavoriteVO（保持分页和排序的顺序）
        List<CourseFavoriteVO> favoriteVOList = new ArrayList<>();
        for (AirpCourseFavorite favoriteRecord : favoriteRecords) {
            Long courseId = favoriteRecord.getCourseId();
            CourseVO courseVO = courseVOMap.get(courseId);
            if (courseVO != null) {
                // 将 CourseVO 转换为 CourseFavoriteVO
                CourseFavoriteVO favoriteVO = new CourseFavoriteVO();
                BeanUtils.copyProperties(courseVO, favoriteVO);
                // 设置收藏相关信息
                favoriteVO.setFavoriteId(favoriteRecord.getFavoriteId());
                favoriteVO.setFavoriteTime(favoriteRecord.getFavoriteTime());
                favoriteVOList.add(favoriteVO);
            }
        }

        // 返回 PageResult
        return PageResult.of(favoriteVOList, page, size, total);
    }

    /**
     * 引用课程：在允许被引用的前提下，复制一份课程（含目录、资源、作业、教学团队、学生分组、公开范围），
     * 并将新课程的 sourceCourseId 设置为被引用的课程ID。
     *
     * @param sourceCourseId 被引用的课程ID
     * @return 新课程ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long referenceCourse(Long sourceCourseId) {
        // 1. 校验原课程是否存在
        AirpCourseBase originalCourse = AirpCourseBaseMapper.selectAirpCourseBaseByCourseId(sourceCourseId);
        if (originalCourse == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "被引用的课程不存在");
        }
        // 已删除课程不允许被引用
        if ("2".equals(originalCourse.getDelFlag())) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR, "课程已删除，不能被引用");
        }
        // 未开启“允许被引用”则禁止引用
        if (!"1".equals(originalCourse.getAllowReference())) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR, "该课程未开启允许被引用功能，无法引用");
        }

        // 2. 构建创建请求，复用 insertAirpCourseBase 逻辑
        CourseCreateRequest createRequest = new CourseCreateRequest();
        BeanUtils.copyProperties(originalCourse, createRequest);

        // 处理课程关键词：将 JSON 字符串转为 List<String>
        if (originalCourse.getCourseKeywords() != null && !originalCourse.getCourseKeywords().isEmpty()) {
            try {
                List<String> keywords = objectMapper.readValue(originalCourse.getCourseKeywords(),
                        new TypeReference<List<String>>() {
                        });
                createRequest.setCourseKeywords(keywords);
            } catch (Exception e) {
                createRequest.setCourseKeywords(new ArrayList<>());
            }
        }

        // 引用课程：显式设置来源课程ID
        createRequest.setSourceCourseId(sourceCourseId);
        // 引用后的新课程默认待发布
        createRequest.setPublishStatus("0");
        // 课程类型、分类等信息沿用原课程

        // 3. 创建新课程（仅基础信息及公开范围）
        Long newCourseId = insertAirpCourseBase(createRequest);

        // 4. 复制课程目录及其关联的数据
        Map<Long, Long> catalogIdMapping = copyCourseCatalogs(sourceCourseId, newCourseId);
        copyCourseCatalogResources(sourceCourseId, catalogIdMapping);
        copyCourseCatalogHomeworks(sourceCourseId, newCourseId, catalogIdMapping);

        // 5. 复制教学团队
        copyCourseTeachers(sourceCourseId, newCourseId);

        // 6. 复制学生分组（仅分组结构，不包含学生）
        copyCourseStudentGroups(sourceCourseId, newCourseId);

        // 7. 复制公开范围组织关联
        try {
            List<Map<String, Object>> orgItems = courseOrgRelationMapper.selectDeptIdAndNameByCourseId(sourceCourseId);
            if (orgItems != null && !orgItems.isEmpty()) {
                List<String> deptIds = new ArrayList<>();
                for (Map<String, Object> item : orgItems) {
                    if (item == null) {
                        continue;
                    }
                    Object idObj = item.get("id");
                    if (idObj != null) {
                        String deptId = String.valueOf(idObj);
                        if (deptId != null && !deptId.trim().isEmpty() && !"null".equalsIgnoreCase(deptId)) {
                            deptIds.add(deptId);
                        }
                    }
                }
                if (!deptIds.isEmpty()) {
                    upsertCourseOrgRelations(newCourseId, deptIds);
                }
            }
        } catch (Exception e) {
            // 公开范围复制失败不影响课程本身创建，记录日志即可
            log.warn("引用课程时复制公开范围组织失败，sourceCourseId={}, newCourseId={}, error={}",
                    sourceCourseId, newCourseId, e.getMessage());
        }

        return newCourseId;
    }

    /**
     * 复制课程目录（递归复制）
     * 
     * @param sourceCourseId 源课程ID
     * @param targetCourseId 目标课程ID
     * @return 目录ID映射关系（源目录ID -> 目标目录ID）
     */
    private Map<Long, Long> copyCourseCatalogs(Long sourceCourseId, Long targetCourseId) {
        Map<Long, Long> catalogIdMapping = new HashMap<>();
        
        // 查询源课程的所有目录
        List<AirpCourseCatalog> sourceCatalogs = courseCatalogMapper.selectByCourseId(sourceCourseId);
        
        // 按父目录ID分组，便于递归处理
        Map<Long, List<AirpCourseCatalog>> catalogsByParent = sourceCatalogs.stream()
                .collect(Collectors.groupingBy(
                    catalog -> catalog.getParentId() != null ? catalog.getParentId() : 0L
                ));
        
        // 先复制根目录（parentId为null的目录）
        List<AirpCourseCatalog> rootCatalogs = catalogsByParent.getOrDefault(0L, new ArrayList<>());
        for (AirpCourseCatalog sourceCatalog : rootCatalogs) {
            Long newCatalogId = copyCatalogRecursive(sourceCatalog, null, targetCourseId, catalogIdMapping, catalogsByParent);
            catalogIdMapping.put(sourceCatalog.getId(), newCatalogId);
        }
        
        return catalogIdMapping;
    }

    /**
     * 递归复制目录
     */
    private Long copyCatalogRecursive(AirpCourseCatalog sourceCatalog, Long newParentId, Long targetCourseId,
                                     Map<Long, Long> catalogIdMapping, Map<Long, List<AirpCourseCatalog>> catalogsByParent) {
        // 创建新目录
        AirpCourseCatalog newCatalog = getAirpCourseCatalog(sourceCatalog, newParentId, targetCourseId);

        int result = courseCatalogMapper.insert(newCatalog);
        if (result <= 0) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "复制目录失败：" + sourceCatalog.getName());
        }

        Long newCatalogId = newCatalog.getId();
        catalogIdMapping.put(sourceCatalog.getId(), newCatalogId);

        // 递归复制子目录
        List<AirpCourseCatalog> children = catalogsByParent.get(sourceCatalog.getId());
        if (children != null && !children.isEmpty()) {
            for (AirpCourseCatalog child : children) {
                copyCatalogRecursive(child, newCatalogId, targetCourseId, catalogIdMapping, catalogsByParent);
            }
        }

        return newCatalogId;
    }

    /**
     * 创建新目录
     */
    private static AirpCourseCatalog getAirpCourseCatalog(AirpCourseCatalog sourceCatalog, Long newParentId, Long targetCourseId) {
        AirpCourseCatalog newCatalog = new AirpCourseCatalog();
        newCatalog.setCourseId(targetCourseId);
        newCatalog.setParentId(newParentId);
        newCatalog.setName(sourceCatalog.getName());
        newCatalog.setSortOrder(sourceCatalog.getSortOrder());
        newCatalog.setStatus(sourceCatalog.getStatus());
        newCatalog.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        newCatalog.setCreateUser(SecurityUtils.getUsername());
        newCatalog.setCreateTime(new Date());
        newCatalog.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        newCatalog.setUpdateUser(SecurityUtils.getUsername());
        newCatalog.setUpdateTime(new Date());
        return newCatalog;
    }

    /**
     * 复制目录资源
     */
    private void copyCourseCatalogResources(Long sourceCourseId, Map<Long, Long> catalogIdMapping) {
        // 查询源课程的所有目录资源关联
        List<AirpCourseCatalogResource> sourceResources = courseCatalogResourceMapper.selectByCourseId(sourceCourseId);
        
        for (AirpCourseCatalogResource sourceResource : sourceResources) {
            Long newCatalogId = catalogIdMapping.get(sourceResource.getCatalogId());
            if (newCatalogId == null) {
                continue; // 如果目录映射不存在，跳过
            }

            // 创建新的资源关联（资源文件本身不复制，只复制关联关系）
            AirpCourseCatalogResource newResource = new AirpCourseCatalogResource();
            newResource.setCatalogId(newCatalogId);
            newResource.setResourceId(sourceResource.getResourceId()); // 使用相同的资源ID
            newResource.setIsRequired(sourceResource.getIsRequired());
            newResource.setSortOrder(sourceResource.getSortOrder());
            newResource.setKnowledgePoint(sourceResource.getKnowledgePoint());
            newResource.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
            newResource.setCreateUser(SecurityUtils.getUsername());
            newResource.setCreateTime(new Date());
            newResource.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
            newResource.setUpdateUser(SecurityUtils.getUsername());
            newResource.setUpdateTime(new Date());

            courseCatalogResourceMapper.insert(newResource);
        }
    }

    /**
     * 复制目录作业（只复制关联关系，不复制作业本身）
     */
    private void copyCourseCatalogHomeworks(Long sourceCourseId, Long targetCourseId, Map<Long, Long> catalogIdMapping) {
        // 查询源课程的所有目录作业关联
        List<AirpCourseCatalogHomework> sourceHomeworks = courseCatalogHomeworkMapper.selectByCourseId(sourceCourseId);
        
        for (AirpCourseCatalogHomework sourceHomework : sourceHomeworks) {
            Long newCatalogId = catalogIdMapping.get(sourceHomework.getCatalogId());
            if (newCatalogId == null) {
                continue; // 如果目录映射不存在，跳过
            }

            // 创建新的作业关联（作业本身不复制，只复制关联关系）
            AirpCourseCatalogHomework newHomework = new AirpCourseCatalogHomework();
            newHomework.setCatalogId(newCatalogId);
            newHomework.setHomeworkId(sourceHomework.getHomeworkId()); // 使用相同的作业ID
            newHomework.setIsRequired(sourceHomework.getIsRequired());
            newHomework.setKnowledgePoint(sourceHomework.getKnowledgePoint());
            newHomework.setGroupIds(sourceHomework.getGroupIds());
            newHomework.setSortOrder(sourceHomework.getSortOrder());
            newHomework.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
            newHomework.setCreateUser(SecurityUtils.getUsername());
            newHomework.setCreateTime(new Date());
            newHomework.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
            newHomework.setUpdateUser(SecurityUtils.getUsername());
            newHomework.setUpdateTime(new Date());

            courseCatalogHomeworkMapper.insert(newHomework);
        }
    }

    /**
     * 复制教学团队
     */
    private void copyCourseTeachers(Long sourceCourseId, Long targetCourseId) {
        // 查询源课程的教学团队
        List<AirpCourseTeacherRelation> sourceTeachers = courseTeacherMapper.selectTeacherRelationsByCourseId(sourceCourseId);
        
        for (AirpCourseTeacherRelation sourceTeacher : sourceTeachers) {
            AirpCourseTeacherRelation newTeacher = new AirpCourseTeacherRelation();
            newTeacher.setCourseId(targetCourseId);
            newTeacher.setTeacherId(sourceTeacher.getTeacherId());
            newTeacher.setIsIncharge(sourceTeacher.getIsIncharge());
            newTeacher.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
            newTeacher.setCreateUser(SecurityUtils.getUsername());
            newTeacher.setCreateTime(new Date());
            newTeacher.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
            newTeacher.setUpdateUser(SecurityUtils.getUsername());
            newTeacher.setUpdateTime(new Date());

            courseTeacherMapper.insertTeacherRelation(newTeacher);
        }
    }

    /**
     * 复制学生分组（仅分组结构，不包含学生）
     */
    private void copyCourseStudentGroups(Long sourceCourseId, Long targetCourseId) {
        // 查询源课程的学生分组
        List<AirpCourseStudentGroup> sourceGroups = courseStudentGroupMapper.selectGroupsByCourseId(sourceCourseId);
        
        for (AirpCourseStudentGroup sourceGroup : sourceGroups) {
            AirpCourseStudentGroup newGroup = new AirpCourseStudentGroup();
            newGroup.setCourseId(targetCourseId);
            newGroup.setGroupName(sourceGroup.getGroupName());
            newGroup.setDelFlag("0");
            newGroup.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
            newGroup.setCreateUser(SecurityUtils.getUsername());
            newGroup.setCreateTime(new Date());
            newGroup.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
            newGroup.setUpdateUser(SecurityUtils.getUsername());
            newGroup.setUpdateTime(new Date());

            courseStudentGroupMapper.insertGroup(newGroup);
        }
    }

    /**
     * 刷新课程-组织关联：先删除后批量插入
     */
    private void upsertCourseOrgRelations(Long courseId, List<String> deptIds) {
        courseOrgRelationMapper.deleteByCourseId(courseId);
        List<String> filtered = deptIds.stream()
                .filter(s -> s != null && !s.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
        if (filtered.isEmpty()) {
            return;
        }
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        Date now = new Date();
        List<AirpCourseOrgRelation> list = new ArrayList<>();
        for (String deptId : filtered) {
            AirpCourseOrgRelation rel = new AirpCourseOrgRelation();
            rel.setCourseId(courseId);
            rel.setDeptId(deptId);
            rel.setCreateBy(userId);
            rel.setCreateUser(username);
            rel.setCreateTime(now);
            rel.setUpdateBy(userId);
            rel.setUpdateUser(username);
            rel.setUpdateTime(now);
            list.add(rel);
        }
        courseOrgRelationMapper.insertBatch(list);
    }
}