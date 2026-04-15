package com.airp.controller.course.visitor;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseVO;
import com.airp.service.biz.course.AirpCourseServiceImpl;
import com.airp.service.biz.course.AirpCourseQueryServiceImpl;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * AirpCourseController
 * 
 * <p>访客模式下的课程管理：课程基本信息、概述、分类树、教学团队、学员等相关接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "课程管理")
@RestController
@RequestMapping("/api/course/visitor")
public class AirpCourseVisitorController {
    
    @Resource
    private AirpCourseServiceImpl courseService;

    @Resource
    private AirpCourseQueryServiceImpl courseQueryService;
    
//    /**
//     * 查询课程列表（游客查询，未登录用户）
//     *
//     * <p>如果传入了 groupId 参数，则根据分组ID获取全网公开的课程列表（支持分组下钻）。
//     * 如果未传入 groupId，则按原有逻辑查询课程列表。</p>
//     *
//     * @param groupId 课程分组ID（可选，传入则按分组查询全网公开课程）
//     * @param categoryId 分类ID数组
//     * @param keyword 搜索关键词
//     * @param page 页码，默认1
//     * @param size 每页大小，默认20
//     * @param courseStatus 课程状态数组
//     * @param courseType 课程类型：0=普通课程，1=微课
//     * @param sortField 排序字段
//     * @param sortOrder 排序方向：0=升序，1=降序
//     * @return 分页课程列表
//     */
//    @ApiOperation("查询课程列表（游客查询）")
//    @GetMapping("/courses")
//    public ApiResponse<PageResult<CourseVO>> list(
//            @ApiParam("课程分组ID（可选，传入则按分组查询全网公开课程）") @RequestParam(required = false) Long groupId,
//            @ApiParam("分类ID数组") @RequestParam(required = false) Long[] categoryId,
//            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
//            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
//            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
//            @ApiParam("课程状态数组") @RequestParam(required = false) String[] courseStatus,
//            @ApiParam("课程类型：0=普通课程，1=微课") @RequestParam(required = false) String courseType,
//            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
//            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
//        try {
//            PageInfo<CourseVO> pageInfo;
//
//            // 如果传入了 groupId，则按分组查询全网公开的课程
//            if (groupId != null) {
//                pageInfo = courseQueryService.getPublicCoursesByGroupIdWithPage(
//                        groupId, page, size, sortField, sortOrder);
//            } else {
//                // 否则按原有逻辑查询
//                pageInfo = courseService.selectAirpCourseBaseListWithPage(
//                        page, size, keyword, categoryId, courseStatus, courseType, sortField, sortOrder);
//            }
//
//            PageResult<CourseVO> result = PageResult.of(pageInfo.getList(), page, size, pageInfo.getTotal());
//
//            return ApiResponse.success(result, "查询成功");
//        } catch (Exception e) {
//            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
//        }
//    }

    /**
     * 查询课程列表。
     *
     * @param categoryId 分类ID数组
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段
     * @param sortOrder 排序方向：0=升序，1=降序
     * @return 分页课程列表
     */
    @ApiOperation("查询课程列表")
    @GetMapping("/courses")
    public ApiResponse<PageResult<CourseVO>> list(
            @ApiParam("分类ID数组") @RequestParam(required = false) Long[] categoryId,
            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("课程状态数组") @RequestParam(required = false) String[] courseStatus,
            @ApiParam("课程类型：0=普通课程，1=微课") @RequestParam(required = false) String courseType,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
        try {
//            PageResult<CourseVO> result = courseService.selectVisitorCourseListWithPage(
//                    page, size, keyword, categoryId, courseStatus, courseType, sortField, sortOrder);
            PageResult<CourseVO> result = courseService.selectNonPrivateCourseListWithPage(
                    page, size, keyword, categoryId, courseStatus, courseType, sortField, sortOrder);

            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取课程详细信息。
     * 
     * @param courseId 课程ID
     * @return 课程详细信息
     */
    @ApiOperation("获取课程详细信息")
    @GetMapping("/courses/{courseId}")
    public ApiResponse<CourseVO> getInfo(@ApiParam("课程ID") @PathVariable Long courseId) {
        try {
            CourseVO course = courseService.selectAirpCourseBaseByCourseId(courseId);
            return ApiResponse.success(course);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取课程信息失败：" + e.getMessage());
        }
    }

    /**
     * 推荐课程列表（按学习人数排序）
     *
     * <p>查询非不公开课程，支持按学习人数排序。学习人数是从课程足迹表中统计的实际学习过的学生数量（去重）。</p>
     *
     * @param categoryId 分类ID数组
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortOrder 排序方向：0=升序，1=降序（默认1降序）
     * @return 分页课程列表（按学习人数排序）
     */
    @ApiOperation("推荐课程列表（按学习人数排序）")
    @GetMapping("/courses/by-recommend")
    public ApiResponse<PageResult<CourseVO>> listByRecommend(
            @ApiParam("分类ID数组") @RequestParam(required = false) Long[] categoryId,
            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("课程状态数组") @RequestParam(required = false) String[] courseStatus,
            @ApiParam("课程类型：0=普通课程，1=微课") @RequestParam(required = false) String courseType,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(defaultValue = "1") Integer sortOrder) {
        try {
            PageResult<CourseVO> result = courseService.selectNonPrivateCourseListWithLearnedCountWithPage(
                    page, size, keyword, categoryId, courseStatus, courseType, sortOrder);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
}