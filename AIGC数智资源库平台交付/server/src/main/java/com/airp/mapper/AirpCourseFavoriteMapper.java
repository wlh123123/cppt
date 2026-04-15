package com.airp.mapper;

import com.airp.model.dto.response.course.CourseFavoriteVO;
import com.airp.model.entity.course.AirpCourseFavorite;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程收藏Mapper接口
 *
 * <p>说明：</p>
 * <ul>
 *   <li>是否收藏由是否存在记录决定，取消收藏即物理删除记录。</li>
 *   <li>支持单条与批量收藏/取消收藏。</li>
 *   <li>查询收藏列表时关联课程表，返回 CourseFavoriteVO。</li>
 * </ul>
 */
public interface AirpCourseFavoriteMapper {

    /**
     * 根据收藏ID查询课程收藏记录。
     *
     * @param favoriteId 收藏ID
     * @return 收藏记录
     */
    AirpCourseFavorite selectCourseFavoriteByFavoriteId(Long favoriteId);

    /**
     * 新增课程收藏记录。
     *
     * @param favorite 收藏实体
     * @return 影响行数
     */
    int insertCourseFavorite(AirpCourseFavorite favorite);

    /**
     * 根据收藏ID删除课程收藏记录（物理删除）。
     *
     * @param favoriteId 收藏ID
     * @return 影响行数
     */
    int deleteCourseFavoriteByFavoriteId(Long favoriteId);

    /**
     * 批量删除课程收藏记录（物理删除）。
     *
     * @param favoriteIds 收藏ID数组
     * @return 影响行数
     */
    int deleteCourseFavoriteByFavoriteIds(@Param("favoriteIds") Long[] favoriteIds);

    /**
     * 检查当前用户是否已收藏指定课程。
     *
     * @param userId   用户ID
     * @param courseId 课程ID
     * @return 收藏记录（不存在则为null）
     */
    AirpCourseFavorite checkUserFavorite(@Param("userId") String userId,
                                         @Param("courseId") Long courseId);

    /**
     * 查询用户的课程收藏列表（关联课程表，返回VO）。
     *
     * @param userId         用户ID
     * @param keyword        课程名称关键字
     * @param courseType     课程类型
     * @param courseCategory 课程分类
     * @param sortField      排序字段
     * @param sortOrder      排序方向：0=升序，1=降序
     * @return 收藏列表
     */
    List<CourseFavoriteVO> selectUserFavorites(@Param("userId") String userId,
                                               @Param("keyword") String keyword,
                                               @Param("courseType") String courseType,
                                               @Param("courseCategory") String courseCategory,
                                               @Param("sortField") String sortField,
                                               @Param("sortOrder") Integer sortOrder);

    /**
     * 统计用户课程收藏总数（用于分页）。
     *
     * @param userId         用户ID
     * @param keyword        课程名称关键字
     * @param courseType     课程类型
     * @param courseCategory 课程分类
     * @return 总数
     */
    Long countUserFavorites(@Param("userId") String userId,
                            @Param("keyword") String keyword,
                            @Param("courseType") String courseType,
                            @Param("courseCategory") String courseCategory);

    /**
     * 查询用户的课程收藏记录基本信息（仅返回 favoriteId, courseId, favoriteTime）。
     * 用于分页查询，然后根据 courseId 批量查询完整课程信息。
     *
     * @param userId         用户ID
     * @param keyword        课程名称关键字
     * @param courseType     课程类型
     * @param courseCategory 课程分类
     * @param sortField      排序字段
     * @param sortOrder      排序方向：0=升序，1=降序
     * @return 收藏记录列表（仅包含 favoriteId, courseId, favoriteTime）
     */
    List<AirpCourseFavorite> selectUserFavoriteRecords(@Param("userId") String userId,
                                                        @Param("keyword") String keyword,
                                                        @Param("courseType") String courseType,
                                                        @Param("courseCategory") String courseCategory,
                                                        @Param("sortField") String sortField,
                                                        @Param("sortOrder") Integer sortOrder);
}








