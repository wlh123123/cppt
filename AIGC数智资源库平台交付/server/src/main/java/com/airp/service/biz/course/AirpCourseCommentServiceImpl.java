package com.airp.service.biz.course;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.exception.BusinessException;
import com.airp.common.utils.VOConverterUtils;
import com.airp.mapper.*;
import com.airp.model.dto.request.course.CourseCommentCreateRequest;
import com.airp.model.dto.request.course.CourseCommentDeleteRequest;
import com.airp.model.dto.request.course.CourseCommentReplyRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseCommentResponseVO;
import com.airp.model.dto.response.common.UserInfoVO;
import com.airp.model.entity.course.*;
import com.airp.model.entity.evaluate.AirpHomework;
import com.airp.model.entity.org.AirpOrgStudent;
import com.airp.model.entity.resource.AirpResource;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.util.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 课程评论服务
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AirpCourseCommentServiceImpl {

    @Resource
    private AirpCourseCommentMapper commentMapper;
    @Resource
    private AirpCourseCommentStatMapper statMapper;
    @Resource
    private AirpCourseCommentLikeMapper likeMapper;
    @Resource
    private AirpCourseBaseMapper courseBaseMapper;
    @Resource
    private AirpCourseCatalogMapper courseCatalogMapper;
    @Resource
    private AirpResourceMapper resourceMapper;
    @Resource
    private AirpHomeworkMapper homeworkMapper;
    @Resource
    private AirpOrgStudentMapper orgStudentMapper;

    /**
     * 分页查询评论
     *
     * @param page 页码，为空或小于等于0时使用默认值1
     * @param size 每页大小，为空或小于等于0时使用默认值20
     * @param courseId 课程ID，用于筛选指定课程的评论
     * @param catalogId 目录ID，用于筛选指定目录的评论
     * @param resourceId 资源ID，用于筛选指定资源的评论
     * @param openFlag 公开标志，1表示公开，0表示私有，为null时查询所有
     * @return 分页结果，包含评论列表和分页信息，按创建时间倒序排列
     */
    public PageResult<CourseCommentResponseVO> listComments(Integer page,
                                                          Integer size,
                                                          Long courseId,
                                                          Long catalogId,
                                                          Long resourceId,
                                                          Integer openFlag) {
        int pageNum = page == null || page <= 0 ? 1 : page;
        int pageSize = size == null || size <= 0 ? 20 : size;

        PageHelper.startPage(pageNum, pageSize);
        PageHelper.orderBy("create_time DESC");

        // openFlag: 转换为String类型，null或小于等于0时查询所有
        String openFlagStr = null;
        if (openFlag != null && openFlag > 0) {
            openFlagStr = String.valueOf(openFlag);
        }

        List<AirpCourseComment> commentList = commentMapper.selectCommentList(
                courseId, catalogId, resourceId, openFlagStr, "0", "0");
        PageInfo<AirpCourseComment> pageInfo = new PageInfo<>(commentList);

        List<CourseCommentResponseVO> responses = convertToResponses(commentList);
        return PageResult.of(responses, pageNum, pageSize, pageInfo.getTotal());
    }

    /**
     * 创建评论
     *
     * @param request 创建评论请求对象，包含评论内容、关联的课程/目录/资源/作业等信息
     * @return 新创建的评论ID
     * @throws BusinessException 创建失败时抛出异常
     */
    public Long createComment(CourseCommentCreateRequest request) {
        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        AirpCourseComment comment = new AirpCourseComment();
        comment.setStudentId(studentId);
        comment.setCourseId(normalizeId(request.getCourseId()));
        comment.setCatalogId(normalizeId(request.getCatalogId()));
        comment.setResourceId(normalizeId(request.getResourceId()));
        comment.setHomeworkId(normalizeId(request.getHomeworkId()));
        comment.setContent(request.getContent());
        // openFlag: Integer转String，null或小于等于0时默认为"0"
        String openFlagStr = "0";
        if (request.getOpenFlag() != null && request.getOpenFlag() > 0) {
            openFlagStr = String.valueOf(request.getOpenFlag());
        }
        comment.setOpenFlag(openFlagStr);
        comment.setStatus("0");
        comment.setDelFlag("0");
        comment.setRootId(0L);
        comment.setParentId(0L);
        comment.setReplyToId(0L);
        comment.setCreateBy(studentId);
        comment.setCreateUser(username);
        comment.setUpdateBy(studentId);
        comment.setUpdateUser(username);

        int inserted = commentMapper.insert(comment);
        if (inserted <= 0) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "创建评论失败");
        }

        initStat(comment.getCommentId());
        return comment.getCommentId();
    }

    /**
     * 回复评论
     *
     * @param parentCommentId 父评论ID
     * @param request 回复评论请求对象，包含回复内容和公开标志等信息
     * @return 新创建的回复评论ID
     * @throws BusinessException 父评论不存在或回复失败时抛出异常
     */
    public Long replyComment(Long parentCommentId, CourseCommentReplyRequest request) {
        AirpCourseComment parent = commentMapper.selectById(parentCommentId);
        if (parent == null || !"0".equals(parent.getDelFlag())) {
            throw BusinessException.notFound("父评论不存在");
        }

        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        AirpCourseComment reply = new AirpCourseComment();
        reply.setStudentId(studentId);
        reply.setCourseId(parent.getCourseId());
        reply.setCatalogId(parent.getCatalogId());
        reply.setResourceId(parent.getResourceId());
        reply.setHomeworkId(parent.getHomeworkId());
        reply.setContent(request.getContent());
        // openFlag: Integer转String，null或小于等于0时沿用父评论的openFlag
        String openFlagStr = parent.getOpenFlag();
        if (request.getOpenFlag() != null && request.getOpenFlag() > 0) {
            openFlagStr = String.valueOf(request.getOpenFlag());
        }
        reply.setOpenFlag(openFlagStr);
        reply.setStatus("0");
        reply.setDelFlag("0");
        reply.setParentId(parent.getCommentId());
        reply.setReplyToId(request.getReplyToId() != null ? request.getReplyToId() : parent.getCommentId());
        reply.setRootId(parent.getRootId() != null && parent.getRootId() > 0 ? parent.getRootId() : parent.getCommentId());
        reply.setCreateBy(studentId);
        reply.setCreateUser(username);
        reply.setUpdateBy(studentId);
        reply.setUpdateUser(username);

        int inserted = commentMapper.insert(reply);
        if (inserted <= 0) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "回复评论失败");
        }

        incrementReplyCount(parent.getCommentId(), reply.getRootId());
        initStat(reply.getCommentId());
        return reply.getCommentId();
    }

    /**
     * 删除评论（逻辑删除）
     *
     * @param request 删除评论请求对象，包含要删除的评论ID列表
     * @throws BusinessException 评论不存在或只能删除自己的评论时抛出异常
     */
    public void deleteComments(CourseCommentDeleteRequest request) {
        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        List<AirpCourseComment> comments = commentMapper.selectBatchIds(request.getCommentIds());
        if (CollectionUtils.isEmpty(comments)) {
            throw BusinessException.notFound("评论不存在");
        }
        boolean owned = comments.stream().allMatch(c -> studentId.equals(c.getStudentId()));
        if (!owned) {
            throw BusinessException.forbidden("只能删除自己的评论");
        }

        LambdaUpdateWrapper<AirpCourseComment> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(AirpCourseComment::getCommentId, request.getCommentIds())
                .set(AirpCourseComment::getDelFlag, "2")
                .set(AirpCourseComment::getUpdateBy, studentId)
                .set(AirpCourseComment::getUpdateUser, username);
        commentMapper.update(null, wrapper);
    }

    /**
     * 点赞评论
     * 如果已经点赞过，则不做任何操作
     *
     * @param commentId 评论ID
     * @throws BusinessException 评论不存在时抛出异常
     */
    public void likeComment(Long commentId) {
        AirpCourseComment comment = getActiveComment(commentId);
        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        LambdaQueryWrapper<AirpCourseCommentLike> query = new LambdaQueryWrapper<>();
        query.eq(AirpCourseCommentLike::getCommentId, commentId)
                .eq(AirpCourseCommentLike::getStudentId, studentId);
        AirpCourseCommentLike existed = likeMapper.selectOne(query);
        if (existed != null) {
            return;
        }

        AirpCourseCommentLike like = new AirpCourseCommentLike();
        like.setCommentId(commentId);
        like.setStudentId(studentId);
        like.setCreateBy(studentId);
        like.setCreateUser(username);
        likeMapper.insert(like);

        AirpCourseCommentStat stat = initStat(comment.getCommentId());
        stat.setLikeCount(stat.getLikeCount() + 1);
        statMapper.updateById(stat);
    }

    /**
     * 取消点赞评论
     * 如果未点赞过，则不做任何操作
     *
     * @param commentId 评论ID
     * @throws BusinessException 评论不存在时抛出异常
     */
    public void unlikeComment(Long commentId) {
        getActiveComment(commentId);
        String studentId = String.valueOf(SecurityUtils.getUserId());

        LambdaQueryWrapper<AirpCourseCommentLike> query = new LambdaQueryWrapper<>();
        query.eq(AirpCourseCommentLike::getCommentId, commentId)
                .eq(AirpCourseCommentLike::getStudentId, studentId);
        AirpCourseCommentLike existed = likeMapper.selectOne(query);
        if (existed == null) {
            return;
        }
        likeMapper.deleteById(existed.getLikeId());

        AirpCourseCommentStat stat = initStat(commentId);
        long likeCount = Math.max(0L, stat.getLikeCount() - 1);
        stat.setLikeCount(likeCount);
        statMapper.updateById(stat);
    }

    /**
     * 将评论实体列表转换为响应VO列表
     * 包含关联的课程、目录、资源、作业等详细信息以及统计信息（点赞数、回复数）
     *
     * @param comments 评论实体列表
     * @return 评论响应VO列表
     */
    private List<CourseCommentResponseVO> convertToResponses(List<AirpCourseComment> comments) {
        if (CollectionUtils.isEmpty(comments)) {
            return Collections.emptyList();
        }
        Set<Long> commentIds = comments.stream().map(AirpCourseComment::getCommentId).collect(Collectors.toSet());
        Map<Long, AirpCourseCommentStat> statMap = Optional.ofNullable(statMapper.selectBatchIds(commentIds))
                .orElse(Collections.emptyList())
                .stream()
                .collect(Collectors.toMap(AirpCourseCommentStat::getCommentId, s -> s));

        Map<Long, AirpCourseBase> courseMap = buildCourseMap(comments);
        Map<Long, AirpCourseCatalog> catalogMap = buildCatalogMap(comments);
        Map<Long, AirpResource> resourceMap = buildResourceMap(comments);
        Map<Long, AirpHomework> homeworkMap = buildHomeworkMap(comments);

        // 收集所有需要查询头像的 userId（createBy 和 updateBy）
        Set<String> userIds = new HashSet<>();
        comments.forEach(item -> {
            if (StringUtils.isNotBlank(item.getCreateBy())) {
                userIds.add(item.getCreateBy());
            }
            if (StringUtils.isNotBlank(item.getUpdateBy())) {
                userIds.add(item.getUpdateBy());
            }
        });

        // 批量查询用户头像信息
        Map<String, String> userAvatarMap = Collections.emptyMap();
        if (!userIds.isEmpty()) {
            List<AirpOrgStudent> students = orgStudentMapper.selectByUserIds(new ArrayList<>(userIds));
            userAvatarMap = students.stream()
                    .filter(s -> StringUtils.isNotBlank(s.getHeadUrl()))
                    .collect(Collectors.toMap(AirpOrgStudent::getUserId, AirpOrgStudent::getHeadUrl, (v1, v2) -> v1));
        }

        final Map<String, String> finalUserAvatarMap = userAvatarMap;

        return comments.stream().map(item -> {
            CourseCommentResponseVO resp = new CourseCommentResponseVO();
            resp.setCommentId(item.getCommentId());
            resp.setRootId(item.getRootId());
            resp.setParentId(item.getParentId());
            resp.setReplyToId(item.getReplyToId());
            resp.setStudentId(item.getStudentId());
            resp.setContent(item.getContent());

            AirpHomework homework = homeworkMap.get(item.getHomeworkId());
            if (homework != null) {
                CourseCommentResponseVO.HomeworkInfo homeworkInfo = new CourseCommentResponseVO.HomeworkInfo();
                homeworkInfo.setHomeworkId(homework.getHomeworkId());
                homeworkInfo.setHomeworkTitle(homework.getHomeworkTitle());
                resp.setHomework(homeworkInfo);
            }
            // 字符串转Integer
            if (StringUtils.isNotBlank(item.getOpenFlag())) {
                try {
                    resp.setOpenFlag(Integer.valueOf(item.getOpenFlag()));
                } catch (NumberFormatException e) {
                    resp.setOpenFlag(null);
                }
            }
            resp.setStatus(item.getStatus());
            resp.setDelFlag(item.getDelFlag());

            AirpCourseBase course = courseMap.get(item.getCourseId());
            if (course != null) {
                CourseCommentResponseVO.CourseInfo courseInfo = new CourseCommentResponseVO.CourseInfo();
                courseInfo.setCourseId(course.getCourseId());
                courseInfo.setCourseName(course.getCourseName());
                resp.setCourse(courseInfo);
            }

            AirpCourseCatalog catalog = catalogMap.get(item.getCatalogId());
            if (catalog != null) {
                CourseCommentResponseVO.CatalogInfo catalogInfo = new CourseCommentResponseVO.CatalogInfo();
                catalogInfo.setCatalogId(catalog.getId());
                catalogInfo.setCatalogName(catalog.getName());
                resp.setCatalog(catalogInfo);
            }

            AirpResource resource = resourceMap.get(item.getResourceId());
            if (resource != null) {
                CourseCommentResponseVO.ResourceInfo resourceInfo = new CourseCommentResponseVO.ResourceInfo();
                resourceInfo.setResourceId(resource.getResourceId());
                resourceInfo.setResourceName(resource.getResourceName());
                resp.setResource(resourceInfo);
            }

            AirpCourseCommentStat stat = statMap.get(item.getCommentId());
            resp.setLikeCount(stat != null ? stat.getLikeCount() : 0L);
            resp.setReplyCount(stat != null ? stat.getReplyCount() : 0L);

            VOConverterUtils.convertAuditFields(
                    resp,
                    item.getCreateBy(), item.getCreateUser(), item.getCreateTime(),
                    item.getUpdateBy(), item.getUpdateUser(), item.getUpdateTime()
            );

            // 填充用户头像信息
            if (resp.getCreateBy() != null && StringUtils.isNotBlank(resp.getCreateBy().getUserId())) {
                String avatar = finalUserAvatarMap.get(resp.getCreateBy().getUserId());
                if (StringUtils.isNotBlank(avatar)) {
                    resp.getCreateBy().setAvatar(avatar);
                }
            }
            if (resp.getUpdateBy() != null && StringUtils.isNotBlank(resp.getUpdateBy().getUserId())) {
                String avatar = finalUserAvatarMap.get(resp.getUpdateBy().getUserId());
                if (StringUtils.isNotBlank(avatar)) {
                    resp.getUpdateBy().setAvatar(avatar);
                }
            }

            return resp;
        }).collect(Collectors.toList());
    }

    /**
     * 构建课程ID到课程实体的映射
     *
     * @param comments 评论列表
     * @return 课程ID到课程实体的映射
     */
    private Map<Long, AirpCourseBase> buildCourseMap(List<AirpCourseComment> comments) {
        Set<Long> ids = comments.stream()
                .map(AirpCourseComment::getCourseId)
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
     * @param comments 评论列表
     * @return 目录ID到目录实体的映射
     */
    private Map<Long, AirpCourseCatalog> buildCatalogMap(List<AirpCourseComment> comments) {
        Set<Long> ids = comments.stream()
                .map(AirpCourseComment::getCatalogId)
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
     * @param comments 评论列表
     * @return 资源ID到资源实体的映射
     */
    private Map<Long, AirpResource> buildResourceMap(List<AirpCourseComment> comments) {
        Set<Long> ids = comments.stream()
                .map(AirpCourseComment::getResourceId)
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
     * @param comments 评论列表
     * @return 作业ID到作业实体的映射
     */
    private Map<Long, AirpHomework> buildHomeworkMap(List<AirpCourseComment> comments) {
        Set<Long> ids = comments.stream()
                .map(AirpCourseComment::getHomeworkId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<AirpHomework> homeworks = homeworkMapper.selectBatchIds(ids);
        return homeworks.stream().collect(Collectors.toMap(AirpHomework::getHomeworkId, homework -> homework));
    }

    /**
     * 增加回复计数
     * 同时更新父评论和根评论的回复数
     *
     * @param parentId 父评论ID
     * @param rootId 根评论ID
     */
    private void incrementReplyCount(Long parentId, Long rootId) {
        if (parentId == null || parentId <= 0) {
            return;
        }
        updateReplyCount(parentId);
        if (rootId != null && rootId > 0 && !rootId.equals(parentId)) {
            updateReplyCount(rootId);
        }
    }

    /**
     * 更新指定评论的回复计数，增加1
     *
     * @param commentId 评论ID
     */
    private void updateReplyCount(Long commentId) {
        AirpCourseCommentStat stat = initStat(commentId);
        stat.setReplyCount(stat.getReplyCount() + 1);
        statMapper.updateById(stat);
    }

    /**
     * 获取有效的评论（未删除的评论）
     *
     * @param commentId 评论ID
     * @return 评论实体
     * @throws BusinessException 评论不存在或已删除时抛出异常
     */
    private AirpCourseComment getActiveComment(Long commentId) {
        AirpCourseComment comment = commentMapper.selectById(commentId);
        if (comment == null || !"0".equals(comment.getDelFlag())) {
            throw BusinessException.notFound("评论不存在");
        }
        return comment;
    }

    /**
     * 初始化评论统计信息
     * 如果统计信息不存在，则创建新的统计记录；如果已存在，则直接返回
     *
     * @param commentId 评论ID
     * @return 评论统计实体
     */
    private AirpCourseCommentStat initStat(Long commentId) {
        AirpCourseCommentStat stat = statMapper.selectById(commentId);
        if (stat == null) {
            stat = new AirpCourseCommentStat();
            stat.setCommentId(commentId);
            stat.setReplyCount(0L);
            stat.setLikeCount(0L);
            stat.setViewCount(0L);
            stat.setShareCount(0L);
            statMapper.insert(stat);
        }
        return stat;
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
}

