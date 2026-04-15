package com.airp.service.biz.course;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpCourseBaseMapper;
import com.airp.mapper.AirpCourseFavoriteMapper;
import com.airp.model.dto.response.course.CourseFavoriteVO;
import com.airp.model.entity.course.AirpCourseBase;
import com.airp.model.entity.course.AirpCourseFavorite;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 课程收藏服务实现
 *
 * <p>提供单个/批量收藏与取消收藏能力，以及收藏列表查询的基础逻辑。</p>
 */
@Service
public class AirpCourseFavoriteServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(AirpCourseFavoriteServiceImpl.class);

    @Autowired
    private AirpCourseFavoriteMapper courseFavoriteMapper;

    @Autowired
    private AirpCourseBaseMapper courseBaseMapper;

    /**
     * 添加课程收藏（单个）。
     *
     * <p>幂等：如果已收藏，则不重复插入，返回 0。</p>
     *
     * @param courseId 课程ID
     * @return 影响行数（0 表示已收藏或无变更）
     */
    @Transactional
    public int addFavorite(Long courseId) {
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        if (userId == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED, "未登录，无法收藏课程");
        }

        // 检查是否已收藏
        AirpCourseFavorite existing = courseFavoriteMapper.checkUserFavorite(String.valueOf(userId), courseId);
        if (existing != null) {
            log.debug("用户已收藏该课程，userId={}, courseId={}", userId, courseId);
            return 0;
        }

        // 校验课程存在
        AirpCourseBase course = courseBaseMapper.selectAirpCourseBaseByCourseId(courseId);
        if (course == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "课程不存在");
        }

        // 只允许收藏正常状态的课程（del_flag = '0'）
        if (!"0".equals(course.getDelFlag())) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR, "该课程已被删除");
        }

        Date now = new Date();
        if (username == null || username.isEmpty()) {
            username = String.valueOf(userId);
        }

        AirpCourseFavorite favorite = new AirpCourseFavorite();
        favorite.setCourseId(courseId);
        favorite.setCourseCategory(course.getCourseCategory());
        favorite.setCourseType(course.getCourseType());
        favorite.setFavoriteTime(now);
        favorite.setCreateBy(String.valueOf(userId));
        favorite.setCreateUser(username);
        favorite.setCreateTime(now);
        favorite.setUpdateBy(String.valueOf(userId));
        favorite.setUpdateUser(username);
        favorite.setUpdateTime(now);

        int rows = courseFavoriteMapper.insertCourseFavorite(favorite);
        log.debug("新增课程收藏记录，userId={}, courseId={}, rows={}", userId, courseId, rows);
        return rows;
    }

    /**
     * 批量收藏课程。
     *
     * <p>逐个调用单个收藏逻辑，对已收藏课程会自动跳过。</p>
     *
     * @param courseIds 课程ID数组
     * @return 成功收藏的数量
     */
    @Transactional
    public int batchAddFavorite(Long[] courseIds) {
        if (courseIds == null || courseIds.length == 0) {
            return 0;
        }
        int successCount = 0;
        List<Long> failed = new ArrayList<>();
        for (Long courseId : courseIds) {
            try {
                int rows = addFavorite(courseId);
                successCount += rows;
            } catch (Exception e) {
                log.warn("批量收藏课程失败，courseId={}，error={}", courseId, e.getMessage());
                failed.add(courseId);
            }
        }
        log.debug("批量收藏课程结束，成功数量={}，失败数量={}", successCount, failed.size());
        return successCount;
    }

    /**
     * 取消收藏（单个）。
     *
     * <p>逻辑：删除当前用户对该课程的收藏记录。</p>
     *
     * @param courseId 课程ID
     * @return 影响行数（0 表示原本就未收藏）
     */
    @Transactional
    public int cancelFavorite(Long courseId) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED, "未登录，无法取消收藏");
        }

        AirpCourseFavorite existing = courseFavoriteMapper.checkUserFavorite(String.valueOf(userId), courseId);
        if (existing == null) {
            log.debug("取消收藏时未找到记录，userId={}, courseId={}", userId, courseId);
            return 0;
        }

        int rows = courseFavoriteMapper.deleteCourseFavoriteByFavoriteId(existing.getFavoriteId());
        log.debug("取消课程收藏，userId={}, courseId={}, rows={}", userId, courseId, rows);
        return rows;
    }

    /**
     * 批量取消收藏。
     *
     * <p>逐个调用单个取消逻辑，未收藏的课程会自动跳过。</p>
     *
     * @param courseIds 课程ID数组
     * @return 成功取消收藏的数量
     */
    @Transactional
    public int batchCancelFavorite(Long[] courseIds) {
        if (courseIds == null || courseIds.length == 0) {
            return 0;
        }
        int successCount = 0;
        for (Long courseId : courseIds) {
            try {
                int rows = cancelFavorite(courseId);
                successCount += rows;
            } catch (Exception e) {
                log.warn("批量取消收藏课程失败，courseId={}，error={}", courseId, e.getMessage());
            }
        }
        log.debug("批量取消课程收藏结束，成功数量={}", successCount);
        return successCount;
    }

    /**
     * 检查当前登录用户是否已收藏指定课程。
     *
     * @param courseId 课程ID
     * @return true 表示已收藏
     */
    public boolean isUserFavorite(Long courseId) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return false;
        }
        AirpCourseFavorite favorite = courseFavoriteMapper.checkUserFavorite(String.valueOf(userId), courseId);
        return favorite != null;
    }

    /**
     * 查询当前用户的课程收藏列表（不分页）。
     *
     * <p>返回内容基本与课程信息一致，并包含收藏时间。</p>
     *
     * @param keyword        课程名称关键字
     * @param courseType     课程类型
     * @param courseCategory 课程分类
     * @param sortField      排序字段：courseName / favoriteTime
     * @param sortOrder      排序方向：0=升序，1=降序
     * @return 收藏课程列表
     */
    public List<CourseFavoriteVO> getUserFavorites(String keyword,
                                                   String courseType,
                                                   String courseCategory,
                                                   String sortField,
                                                   Integer sortOrder) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED, "未登录，无法查询收藏课程");
        }
        return courseFavoriteMapper.selectUserFavorites(
                String.valueOf(userId),
                keyword,
                courseType,
                courseCategory,
                sortField,
                sortOrder
        );
    }
}




