package com.airp.service.biz.course;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.*;
import com.airp.model.dto.request.course.CourseNoteCreateRequest;
import com.airp.model.dto.request.course.CourseNoteDeleteRequest;
import com.airp.model.dto.request.course.CourseNoteUpdateRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseNoteResponseVO;
import com.airp.common.utils.VOConverterUtils;
import com.airp.model.entity.course.AirpCourseBase;
import com.airp.model.entity.course.AirpCourseCatalog;
import com.airp.model.entity.course.AirpCourseNote;
import com.airp.model.entity.evaluate.AirpHomework;
import com.airp.model.entity.resource.AirpResource;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.util.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 课程笔记服务
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AirpCourseNoteServiceImpl {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 20;

    @Resource
    private AirpCourseNoteMapper courseNoteMapper;
    @Resource
    private AirpCourseBaseMapper courseBaseMapper;
    @Resource
    private AirpCourseCatalogMapper courseCatalogMapper;
    @Resource
    private AirpResourceMapper resourceMapper;
    @Resource
    private AirpHomeworkMapper homeworkMapper;

    /**
     * 分页查询笔记
     *
     * @param page 页码，为空或小于等于0时使用默认值1
     * @param size 每页大小，为空或小于等于0时使用默认值20
     * @param keyword 关键词，用于搜索笔记标题或内容
     * @param courseId 课程ID，用于筛选指定课程的笔记
     * @param catalogId 目录ID，用于筛选指定目录的笔记
     * @param resourceId 资源ID，用于筛选指定资源的笔记
     * @param noteType 笔记类型，1或2，为0或null时查询所有类型
     * @param openFlag 公开标志，1表示公开，0表示私有，为null时查询所有
     * @param recycle 是否查询回收站中的笔记，true表示查询已删除的笔记
     * @param forceOwn 是否强制查询自己的笔记，true表示只查询当前用户的笔记
     * @return 分页结果，包含笔记列表和分页信息
     */
    public PageResult<CourseNoteResponseVO> listNotes(Integer page,
                                                    Integer size,
                                                    String keyword,
                                                    Long courseId,
                                                    Long catalogId,
                                                    Long resourceId,
                                                    Integer noteType,
                                                    Integer openFlag,
                                                    boolean recycle,
                                                    boolean forceOwn,
                                                    String sortField,
                                                    Integer sortOrder) {
        int pageNum = page == null || page <= 0 ? DEFAULT_PAGE : page;
        int pageSize = size == null || size <= 0 ? DEFAULT_SIZE : size;

        boolean openQuery = !forceOwn && openFlag != null && openFlag == 1;
        String studentId = null;
        if (!openQuery) {
            studentId = String.valueOf(SecurityUtils.getUserId());
        }

        // 启动分页，第三个参数 true 表示执行 count 查询
        PageHelper.startPage(pageNum, pageSize, true);

        // noteType: 只有1和2两种类型。noteType=0 或 null 时查询所有类型（1和2），否则查询指定类型
        String noteTypeStr = (noteType != null && noteType > 0) ? String.valueOf(noteType) : null;
        // openFlag: 如果 openQuery 为 true，强制设置为 "1"（公开笔记）
        String openFlagStr = null;
        if (openQuery) {
            openFlagStr = "1";
        } else if (openFlag != null && openFlag > 0) {
            openFlagStr = String.valueOf(openFlag);
        }
        // keyword: 去掉前后空格，如果为空字符串则设为 null
        keyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        String orderColumn = resolveSortField(sortField);
        String orderDirection = resolveSortOrder(sortOrder);

        List<AirpCourseNote> noteList = courseNoteMapper.selectNoteList(
                keyword, courseId, catalogId, resourceId, noteTypeStr, openFlagStr,
                "0", recycle ? "2" : "0", studentId, orderColumn, orderDirection);
        PageInfo<AirpCourseNote> pageInfo = new PageInfo<>(noteList);

        List<CourseNoteResponseVO> responses = convertToResponses(noteList);
        return PageResult.of(responses, pageNum, pageSize, pageInfo.getTotal());
    }

    /**
     * 查询笔记详情
     *
     * @param noteId 笔记ID
     * @return 笔记详情信息
     * @throws BusinessException 笔记不存在或无权限查看时抛出异常
     */
    public CourseNoteResponseVO getNote(Long noteId) {
        AirpCourseNote note = courseNoteMapper.selectById(noteId);
        if (note == null || (!"0".equals(note.getDelFlag()))) {
            throw BusinessException.notFound("笔记不存在");
        }

        if ("1".equals(note.getOpenFlag())) {
            return enrichSingle(note);
        }

        String currentUser = String.valueOf(SecurityUtils.getUserId());
        if (!currentUser.equals(note.getStudentId())) {
            throw BusinessException.forbidden("无权限查看该笔记");
        }
        return enrichSingle(note);
    }

    /**
     * 创建笔记
     *
     * @param request 创建笔记请求对象，包含笔记标题、内容、关联的课程/目录/资源/作业等信息
     * @return 新创建的笔记ID
     * @throws BusinessException 创建失败时抛出异常
     */
    public Long createNote(CourseNoteCreateRequest request) {
        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        AirpCourseNote note = new AirpCourseNote();
        note.setStudentId(studentId);
        note.setCourseId(normalizeId(request.getCourseId()));
        note.setCatalogId(normalizeId(request.getCatalogId()));
        note.setResourceId(normalizeId(request.getResourceId()));
        note.setHomeworkId(normalizeId(request.getHomeworkId()));
        note.setNoteTitle(request.getNoteTitle());
        note.setContent(request.getContent());
        note.setNoteType(StringUtils.isBlank(request.getNoteType()) ? "1" : request.getNoteType());
        note.setOpenFlag(StringUtils.isBlank(request.getOpenFlag()) ? "0" : request.getOpenFlag());
        note.setStatus("0");
        note.setDelFlag("0");
        note.setCreateBy(studentId);
        note.setCreateUser(username);
        note.setUpdateBy(studentId);
        note.setUpdateUser(username);

        int inserted = courseNoteMapper.insert(note);
        if (inserted <= 0) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "创建笔记失败");
        }
        return note.getNoteId();
    }

    /**
     * 更新笔记
     * 注意：如果笔记已删除（delFlag="2"），更新时会自动还原（delFlag改回"0"）
     *
     * @param noteId 笔记ID
     * @param request 更新笔记请求对象，包含要更新的标题、内容、公开标志等信息
     * @throws BusinessException 笔记不存在或无权限更新时抛出异常
     */
    public void updateNote(Long noteId, CourseNoteUpdateRequest request) {
        AirpCourseNote existed = courseNoteMapper.selectById(noteId);
        if (existed == null) {
            throw BusinessException.notFound("笔记不存在");
        }

        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        if (!studentId.equals(existed.getStudentId())) {
            throw BusinessException.forbidden("无权限更新该笔记");
        }

        AirpCourseNote update = new AirpCourseNote();
        update.setNoteId(noteId);
        update.setNoteTitle(request.getNoteTitle());
        update.setContent(request.getContent());
        if (request.getOpenFlag() != null) {
            update.setOpenFlag(request.getOpenFlag());
        }
        // 如果笔记已删除，更新时自动还原
        if ("2".equals(existed.getDelFlag())) {
            update.setDelFlag("0");
        }
        update.setUpdateBy(studentId);
        update.setUpdateUser(username);

        courseNoteMapper.updateById(update);
    }

    /**
     * 删除笔记
     *
     * @param request 删除笔记请求对象，包含要删除的笔记ID列表
     * @param hardDelete 是否硬删除，true表示物理删除，false表示逻辑删除（设置delFlag="2"）
     * @throws BusinessException 笔记不存在或无权限删除时抛出异常
     */
    public void deleteNotes(CourseNoteDeleteRequest request, boolean hardDelete) {
        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        List<Long> noteIds = request.getNoteIds();
        List<AirpCourseNote> notes = courseNoteMapper.selectBatchIds(noteIds);
        if (CollectionUtils.isEmpty(notes)) {
            throw BusinessException.notFound("笔记不存在");
        }

        boolean allOwned = notes.stream().allMatch(n -> studentId.equals(n.getStudentId()));
        if (!allOwned) {
            throw BusinessException.forbidden("存在无权限的笔记");
        }

        if (hardDelete) {
            courseNoteMapper.deleteBatchIds(noteIds);
        } else {
            LambdaUpdateWrapper<AirpCourseNote> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.in(AirpCourseNote::getNoteId, noteIds)
                .set(AirpCourseNote::getDelFlag, "2")
                .set(AirpCourseNote::getUpdateBy, studentId)
                .set(AirpCourseNote::getUpdateUser, username);
            courseNoteMapper.update(null, updateWrapper);
        }
    }

    /**
     * 还原笔记（从回收站恢复）
     *
     * @param request 还原笔记请求对象，包含要还原的笔记ID列表
     * @throws BusinessException 笔记不存在、笔记未删除或无权限还原时抛出异常
     */
    public void restoreNotes(CourseNoteDeleteRequest request) {
        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        List<Long> noteIds = request.getNoteIds();
        List<AirpCourseNote> notes = courseNoteMapper.selectBatchIds(noteIds);
        if (CollectionUtils.isEmpty(notes)) {
            throw BusinessException.notFound("笔记不存在");
        }

        // 检查是否都是已删除状态
        boolean allDeleted = notes.stream().allMatch(n -> "2".equals(n.getDelFlag()));
        if (!allDeleted) {
            throw BusinessException.notFound("只能还原已删除的笔记");
        }

        // 检查权限
        boolean allOwned = notes.stream().allMatch(n -> studentId.equals(n.getStudentId()));
        if (!allOwned) {
            throw BusinessException.forbidden("存在无权限的笔记");
        }

        // 还原笔记（将 delFlag 从 "2" 改回 "0"）
        LambdaUpdateWrapper<AirpCourseNote> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(AirpCourseNote::getNoteId, noteIds)
            .set(AirpCourseNote::getDelFlag, "0")
            .set(AirpCourseNote::getUpdateBy, studentId)
            .set(AirpCourseNote::getUpdateUser, username);
        courseNoteMapper.update(null, updateWrapper);
    }


    /**
     * 将笔记实体列表转换为响应VO列表
     * 包含关联的课程、目录、资源、作业等详细信息
     *
     * @param notes 笔记实体列表
     * @return 笔记响应VO列表
     */
    private List<CourseNoteResponseVO> convertToResponses(List<AirpCourseNote> notes) {
        if (CollectionUtils.isEmpty(notes)) {
            return Collections.emptyList();
        }

        Map<Long, AirpCourseBase> courseMap = buildCourseMap(notes);
        Map<Long, AirpCourseCatalog> catalogMap = buildCatalogMap(notes);
        Map<Long, AirpResource> resourceMap = buildResourceMap(notes);
        Map<Long, AirpHomework> homeworkMap = buildHomeworkMap(notes);

        return notes.stream().map(note -> {
            CourseNoteResponseVO resp = new CourseNoteResponseVO();
            
            // 基本字段
            resp.setNoteId(note.getNoteId());
            resp.setStudentId(note.getStudentId());
            resp.setNoteTitle(note.getNoteTitle());
            resp.setContent(note.getContent());
            // 字符串转Integer
            if (StringUtils.isNotBlank(note.getNoteType())) {
                try {
                    resp.setNoteType(Integer.valueOf(note.getNoteType()));
                } catch (NumberFormatException e) {
                    resp.setNoteType(null);
                }
            }
            if (StringUtils.isNotBlank(note.getOpenFlag())) {
                try {
                    resp.setOpenFlag(Integer.valueOf(note.getOpenFlag()));
                } catch (NumberFormatException e) {
                    resp.setOpenFlag(null);
                }
            }
            resp.setStatus(note.getStatus());
            resp.setDelFlag(note.getDelFlag());
            
            // 使用工具类转换审计字段
            VOConverterUtils.convertAuditFields(
                resp,
                note.getCreateBy(),
                note.getCreateUser(),
                note.getCreateTime(),
                note.getUpdateBy(),
                note.getUpdateUser(),
                note.getUpdateTime()
            );
            
            // 课程信息
            if (note.getCourseId() != null && note.getCourseId() > 0) {
                AirpCourseBase course = courseMap.get(note.getCourseId());
                if (course != null) {
                    CourseNoteResponseVO.CourseInfo courseInfo = new CourseNoteResponseVO.CourseInfo();
                    courseInfo.setCourseId(course.getCourseId());
                    courseInfo.setCourseName(course.getCourseName());
                    resp.setCourse(courseInfo);
                }
            }
            
            // 目录信息
            if (note.getCatalogId() != null && note.getCatalogId() > 0) {
                AirpCourseCatalog catalog = catalogMap.get(note.getCatalogId());
                if (catalog != null) {
                    CourseNoteResponseVO.CatalogInfo catalogInfo = new CourseNoteResponseVO.CatalogInfo();
                    catalogInfo.setCatalogId(catalog.getId());
                    catalogInfo.setCatalogName(catalog.getName());
                    resp.setCatalog(catalogInfo);
                }
            }
            
            // 资源信息
            if (note.getResourceId() != null && note.getResourceId() > 0) {
                AirpResource resource = resourceMap.get(note.getResourceId());
                if (resource != null) {
                    CourseNoteResponseVO.ResourceInfo resourceInfo = new CourseNoteResponseVO.ResourceInfo();
                    resourceInfo.setResourceId(resource.getResourceId());
                    resourceInfo.setResourceName(resource.getResourceName());
                    resp.setResource(resourceInfo);
                }
            }
            
            // 作业信息
            if (note.getHomeworkId() != null && note.getHomeworkId() > 0) {
                AirpHomework homework = homeworkMap.get(note.getHomeworkId());
                if (homework != null) {
                    CourseNoteResponseVO.HomeworkInfo homeworkInfo = new CourseNoteResponseVO.HomeworkInfo();
                    homeworkInfo.setHomeworkId(homework.getHomeworkId());
                    homeworkInfo.setHomeworkTitle(homework.getHomeworkTitle());
                    resp.setHomework(homeworkInfo);
                }
            }
            
            return resp;
        }).collect(Collectors.toList());
    }

    /**
     * 丰富单个笔记的详细信息
     *
     * @param note 笔记实体
     * @return 包含详细信息的笔记响应VO
     */
    private CourseNoteResponseVO enrichSingle(AirpCourseNote note) {
        return convertToResponses(Collections.singletonList(note)).get(0);
    }

    /**
     * 构建课程ID到课程实体的映射
     *
     * @param notes 笔记列表
     * @return 课程ID到课程实体的映射
     */
    private Map<Long, AirpCourseBase> buildCourseMap(List<AirpCourseNote> notes) {
        Set<Long> ids = notes.stream()
            .map(AirpCourseNote::getCourseId)
            .filter(id -> id != null && id > 0)
            .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }

        List<AirpCourseBase> courses = courseBaseMapper.selectAirpCourseBaseByCourseIds(new ArrayList<>(ids));
        return courses.stream().collect(Collectors.toMap(AirpCourseBase::getCourseId, course -> course));
    }

    /**
     * 构建目录ID到目录实体的映射
     *
     * @param notes 笔记列表
     * @return 目录ID到目录实体的映射
     */
    private Map<Long, AirpCourseCatalog> buildCatalogMap(List<AirpCourseNote> notes) {
        Set<Long> ids = notes.stream()
            .map(AirpCourseNote::getCatalogId)
            .filter(id -> id != null && id > 0)
            .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<AirpCourseCatalog> catalogs = courseCatalogMapper.selectBatchIds(ids);
        return catalogs.stream().collect(Collectors.toMap(AirpCourseCatalog::getId, catalog -> catalog));
    }

    /**
     * 构建资源ID到资源实体的映射
     *
     * @param notes 笔记列表
     * @return 资源ID到资源实体的映射
     */
    private Map<Long, AirpResource> buildResourceMap(List<AirpCourseNote> notes) {
        Set<Long> ids = notes.stream()
            .map(AirpCourseNote::getResourceId)
            .filter(id -> id != null && id > 0)
            .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<AirpResource> resources = resourceMapper.selectBatchIds(ids);
        return resources.stream().collect(Collectors.toMap(AirpResource::getResourceId, resource -> resource));
    }

    /**
     * 构建作业ID到作业实体的映射
     *
     * @param notes 笔记列表
     * @return 作业ID到作业实体的映射
     */
    private Map<Long, AirpHomework> buildHomeworkMap(List<AirpCourseNote> notes) {
        Set<Long> ids = notes.stream()
            .map(AirpCourseNote::getHomeworkId)
            .filter(id -> id != null && id > 0)
            .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<AirpHomework> homeworks = homeworkMapper.selectBatchIds(ids);
        return homeworks.stream().collect(Collectors.toMap(AirpHomework::getHomeworkId, homework -> homework));
    }

    /**
     * 规范化ID值，将null转换为0L
     *
     * @param value 原始ID值
     * @return 规范化后的ID值，null返回0L，否则返回原值
     */
    private Long normalizeId(Long value) {
        return value == null ? 0L : value;
    }

    /**
     * 解析排序字段，限定白名单
     */
    private String resolveSortField(String sortField) {
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("updateTime", "update_time");
        fieldMap.put("createTime", "create_time");
        fieldMap.put("noteTitle", "note_title");
        fieldMap.put("courseId", "course_id");
        fieldMap.put("openFlag", "open_flag");

        if (StringUtils.isBlank(sortField)) {
            return "update_time";
        }
        return fieldMap.getOrDefault(sortField, "update_time");
    }

    /**
     * 解析排序方向，默认为 DESC
     */
    private String resolveSortOrder(Integer sortOrder) {
        if (sortOrder != null && sortOrder == 0) {
            return "ASC";
        }
        return "DESC";
    }
}

