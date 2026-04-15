package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.course.*;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseMoveResponseVO;
import com.airp.model.dto.response.course.CourseVO;
import com.airp.model.dto.response.course.CourseVersionResponseVO;
import com.airp.service.biz.course.AirpCourseServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * AirpCourseController
 * 
 * <p>课程管理：课程基本信息、概述、分类树、教学团队、学员等相关接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "课程管理")
@RestController
@RequestMapping("/api/course/front")
public class AirpCourseFrontController {
    
    @Resource
    private AirpCourseServiceImpl courseService;
    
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
//            PageResult<CourseVO> result = courseService.selectStudentVisibleCourseListWithPage(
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
     * 新增课程。
     * 
     * @param course 课程创建请求
     * @return 操作结果
     */
    @ApiOperation("新增课程")
    @PostMapping("/courses")
    public ApiResponse<Map<String, Object>> add(@RequestBody CourseCreateRequest course) {
        try {
            // 如果 courseType 为空，默认设置为 '0'（普通课程）
            if (course.getCourseType() == null || course.getCourseType().isEmpty()) {
                course.setCourseType("0");
            }
            
            Long courseId = courseService.insertAirpCourseBase(course);
            if (courseId != null && courseId > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("courseId", courseId);
                return ApiResponse.success(response, "课程创建成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "课程创建失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "课程创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 修改课程。
     * 
     * @param courseId 课程ID
     * @param course 课程更新请求
     * @return 操作结果
     */
    @ApiOperation("修改课程")
    @PutMapping("/courses/{courseId}")
    public ApiResponse<Void> edit(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @RequestBody CourseUpdateRequest course) {
        try {
            int result = courseService.updateAirpCourseBase(courseId, course);
            if (result > 0) {
                return ApiResponse.success(null, "课程修改成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "课程修改失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "课程修改失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除课程。
     * 
     * @param request 删除请求体，包含课程ID数组
     * @return 操作结果
     */
    @ApiOperation("删除课程")
    @DeleteMapping("/courses")
    public ApiResponse<Void> remove(@RequestBody CourseDeleteRequest request) {
        try {
            if (request.getCourseIds() == null || request.getCourseIds().isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "课程ID数组不能为空");
            }
            
            Long[] courseIds = request.getCourseIds().toArray(new Long[0]);
            
            int result = courseService.deleteAirpCourseBaseByCourseIds(courseIds);
            if (result > 0) {
                return ApiResponse.success(null, "课程删除成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "课程删除失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "课程删除失败：" + e.getMessage());
        }
    }

    /**
     * 批量移动课程到指定课程分类。
     *
     * @param request 批量移动请求（包含 courseIds, targetCategoryId, targetCategoryName）
     * @return 操作结果
     */
    @ApiOperation("批量移动课程到分类")
    @PostMapping("/courses/move")
    public ApiResponse<CourseMoveResponseVO> moveCourses(@RequestBody CourseMoveRequest request) {
        try {
            if (request.getCourseIds() == null || request.getCourseIds().isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "课程ID数组不能为空");
            }
            if (request.getTargetCategoryId() == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "目标课程分类ID不能为空");
            }

            Long[] courseIds = request.getCourseIds().toArray(new Long[0]);
            int updated = courseService.moveCoursesToCategory(courseIds, request.getTargetCategoryId(), request.getTargetCategoryName());
            if (updated > 0) {
                CourseMoveResponseVO response = new CourseMoveResponseVO(updated);
                return ApiResponse.success(response, "课程移动成功");
            }
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "未能移动任何课程");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "课程移动失败：" + e.getMessage());
        }
    }

    /**
     * 创建课程子版本
     * 
     * <p>完整复制课程的所有内容，包括：课程基本信息、课程目录、目录资源、目录作业、教学团队、学生分组等</p>
     *
     * @param courseId 原始课程ID（路径参数）
     * @param request 创建版本请求
     * @return 版本响应信息
     */
    @ApiOperation("创建课程子版本")
    @PostMapping("/courses/{courseId}/versions")
    public ApiResponse<CourseVersionResponseVO> createVersion(
            @ApiParam("原始课程ID") @PathVariable Long courseId,
            @RequestBody @Validated CourseVersionCreateRequest request) {
        try {
            CourseVersionResponseVO response = courseService.createVersion(courseId, request);
            return ApiResponse.success(response, "课程子版本创建成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建课程子版本失败：" + e.getMessage());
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