package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseBase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Date;

/**
 * 课程基础信息Mapper接口
 *
 * @author airp
 */
@Mapper
public interface AirpCourseBaseMapper {

    /**
     * 查询课程基础信息列表
     *
     * @param AirpCourseBase 课程基础信息
     * @return 课程基础信息集合
     */
    List<AirpCourseBase> selectAirpCourseBaseList(AirpCourseBase AirpCourseBase);

    /**
     * 查询课程基础信息列表（带过滤条件）
     *
     * @param query 课程基础信息
     * @param categoryIds 分类ID数组
     * @param statuses 状态数组
     * @return 课程基础信息集合
     */
    List<AirpCourseBase> selectAirpCourseBaseListWithFilters(
            @Param("query") AirpCourseBase query,
            @Param("categoryIds") String[] categoryIds,
            @Param("statuses") String[] statuses,
            @Param("currentTime") Date currentTime);

    /**
     * 游客查询课程列表（全网公开+未删除+时间窗口/结束后可看）
     *
     * @param query 查询条件
     * @param categoryIds 分类ID数组
     * @param statuses 状态数组
     * @param currentTime 当前时间
     * @return 课程列表
     */
    List<AirpCourseBase> selectVisitorCourseList(
            @Param("query") AirpCourseBase query,
            @Param("categoryIds") String[] categoryIds,
            @Param("statuses") String[] statuses,
            @Param("currentTime") Date currentTime);

    /**
     * 查询所有非不公开课程列表（包含指定范围与全网公开，需满足时间窗口或允许结束后查看）
     */
    List<AirpCourseBase> selectNonPrivateCourseList(
            @Param("query") AirpCourseBase query,
            @Param("categoryIds") String[] categoryIds,
            @Param("statuses") String[] statuses,
            @Param("currentTime") Date currentTime);

    /**
     * 学生可见课程列表（登录态，包含直接关联、组织关联、全网公开）
     *
     * @param query 查询条件
     * @param categoryIds 分类ID数组
     * @param statuses 状态数组
     * @param studentId 学生ID
     * @param deptIds 学生所属组织及祖先ID
     * @param currentTime 当前时间
     * @return 课程列表
     */
    List<AirpCourseBase> selectStudentVisibleCourseList(
            @Param("query") AirpCourseBase query,
            @Param("categoryIds") String[] categoryIds,
            @Param("statuses") String[] statuses,
            @Param("studentId") String studentId,
            @Param("deptIds") List<String> deptIds,
            @Param("currentTime") Date currentTime);

    /**
     * 根据课程分类查询课程列表
     *
     * @param courseCategory 课程分类
     * @return 课程基础信息集合
     */
    List<AirpCourseBase> selectCoursesByCategory(@Param("courseCategory") String courseCategory);

    /**
     * 根据关键词搜索课程
     *
     * @param keyword 搜索关键词
     * @return 课程基础信息集合
     */
    List<AirpCourseBase> searchCoursesByKeyword(@Param("keyword") String keyword);

    /**
     * 新增课程基础信息
     *
     * @param AirpCourseBase 课程基础信息
     * @return 结果
     */
    int insertAirpCourseBase(AirpCourseBase AirpCourseBase);

    /**
     * 修改课程基础信息
     *
     * @param AirpCourseBase 课程基础信息
     * @return 结果
     */
    int updateAirpCourseBase(AirpCourseBase AirpCourseBase);

    /**
     * 删除课程基础信息
     *
     * @param courseId 课程基础信息主键
     * @return 结果
     */
    int deleteAirpCourseBaseByCourseId(Long courseId);

    /**
     * 批量删除课程基础信息
     *
     * @param courseIds 需要删除的数据主键集合
     * @return 结果
     */
    int deleteAirpCourseBaseByCourseIds(Long[] courseIds);

    /**
     * 根据课程ID查询课程基础信息
     *
     * @param courseId 课程ID
     * @return 课程基础信息
     */
    AirpCourseBase selectAirpCourseBaseByCourseId(Long courseId);

    /**
     * 根据课程ID列表批量查询课程基础信息
     *
     * @param courseIds 课程ID列表
     * @return 课程基础信息列表
     */
    List<AirpCourseBase> selectAirpCourseBaseByCourseIds(@Param("courseIds") List<Long> courseIds);

    /**
     * 批量将课程移动到指定分类
     *
     * @param courseIds 课程ID数组
     * @param targetCategoryId 目标分类ID（字符串以匹配列类型）
     * @param targetCategoryName 目标分类名称
     * @param updateBy 更新人ID
     * @param updateUser 更新人名称
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int moveCoursesToCategory(
            @Param("courseIds") Long[] courseIds,
            @Param("targetCategoryId") String targetCategoryId,
            @Param("targetCategoryName") String targetCategoryName,
            @Param("updateBy") String updateBy,
            @Param("updateUser") String updateUser,
            @Param("updateTime") Date updateTime);

    /**
     * 查询指定分组集合下的课程ID
     *
     * @param categoryIds 分组ID集合（字符串形式）
     * @return 课程ID列表
     */
    List<Long> selectCourseIdsByCategoryIds(@Param("categoryIds") List<String> categoryIds);

    /**
     * 将未开始课程状态刷新为0
     */
    int updateCourseStatusToNotStarted(@Param("now") Date now);

    /**
     * 将进行中课程状态刷新为1
     */
    int updateCourseStatusToInProgress(@Param("now") Date now);

    /**
     * 将已结束课程状态刷新为2
     */
    int updateCourseStatusToFinished(@Param("now") Date now);

    /**
     * 批量更新发布状态
     *
     * @param courseIds     课程ID数组
     * @param publishStatus 目标发布状态（1=已上架，2=已下架）
     * @param userId        操作人ID
     * @param username      操作人用户名
     * @return 影响行数
     */
    int batchUpdatePublishStatus(@Param("courseIds") Long[] courseIds,
                                 @Param("publishStatus") String publishStatus,
                                 @Param("userId") String userId,
                                 @Param("username") String username);

    /**
     * 查询允许被引用且已发布的课程列表（课程资源库）
     *
     * @param query 查询条件
     * @param categoryIds 分类ID数组
     * @param statuses 课程状态数组
     * @param currentTime 当前时间
     * @return 课程列表
     */
    List<AirpCourseBase> selectReferenceablePublishedCourseList(
            @Param("query") AirpCourseBase query,
            @Param("categoryIds") String[] categoryIds,
            @Param("statuses") String[] statuses,
            @Param("currentTime") Date currentTime);

    /**
     * 查询我创建的课程列表
     *
     * @param query 查询条件
     * @param categoryIds 分类ID数组
     * @param statuses 课程状态数组
     * @param createBy 创建人ID
     * @param currentTime 当前时间
     * @return 课程列表
     */
    List<AirpCourseBase> selectMyCreatedCourseList(
            @Param("query") AirpCourseBase query,
            @Param("categoryIds") String[] categoryIds,
            @Param("statuses") String[] statuses,
            @Param("createBy") String createBy,
            @Param("currentTime") Date currentTime);

    /**
     * 查询课程列表（带作业提交人数统计）
     *
     * @param query 课程基础信息查询条件
     * @param categoryIds 分类ID数组
     * @param statuses 状态数组
     * @param currentTime 当前时间
     * @return 课程基础信息集合（包含作业提交人数）
     */
    List<AirpCourseBase> selectAirpCourseBaseListWithHomeworkSubmitCount(
            @Param("query") AirpCourseBase query,
            @Param("categoryIds") String[] categoryIds,
            @Param("statuses") String[] statuses,
            @Param("currentTime") Date currentTime);

}