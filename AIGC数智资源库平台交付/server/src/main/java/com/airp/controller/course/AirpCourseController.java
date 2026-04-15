package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.course.CourseCreateRequest;
import com.airp.model.dto.request.course.CourseDeleteRequest;
import com.airp.model.dto.request.course.CourseUpdateRequest;
import com.airp.model.dto.request.course.CourseMoveRequest;
import com.airp.model.dto.request.course.CourseVersionCreateRequest;
import com.airp.model.dto.response.course.CourseVO;
import com.airp.model.dto.response.course.CourseVersionResponseVO;
import com.airp.model.dto.response.course.CourseMoveResponseVO;
import com.airp.model.dto.response.PageResult;
import com.airp.service.biz.course.AirpCourseServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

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
@RequestMapping("/api/course")
public class AirpCourseController {
    
    @Resource
    private AirpCourseServiceImpl courseService;
    
    /**
     * 查询课程列表。
     * 
     * <p><b>排序功能：</b></p>
     * <ul>
     *   <li>按课程名称排序：sortField=courseName&sortOrder=0（升序）</li>
     *   <li>按学生数量排序：sortField=studentCount&sortOrder=1（降序）</li>
     *   <li>按创建时间排序：sortField=createTime&sortOrder=1（降序）</li>
     *   <li>按最近修改时间排序：sortField=updateTime&sortOrder=1（降序，默认）</li>
     *   <li>按课程状态排序：sortField=courseStatus&sortOrder=0（升序）</li>
     *   <li>其他排序字段：courseType课程类型、startDate开始日期、endDate结束日期、creditSetting学分设置等</li>
     * </ul>
     * 
     * <p><b>排序示例：</b></p>
     * <ul>
     *   <li>按最近修改时间降序：sortField=updateTime&sortOrder=1</li>
     *   <li>按学生数量降序：sortField=studentCount&sortOrder=1</li>
     *   <li>按课程名称升序：sortField=courseName&sortOrder=0</li>
     * </ul>
     * 
     * @param categoryId 分类ID数组
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段（courseName课程名称、studentCount学生数量、createTime创建时间、updateTime最近修改时间、courseStatus课程状态等）
     * @param sortOrder 排序方向：0=升序ASC，1=降序DESC
     * @return 分页课程列表
     */
    @ApiOperation(value = "查询课程列表", notes = "支持按课程名称、学生数量、创建时间、最近修改时间等字段排序")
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
            PageResult<CourseVO> result = courseService.selectAirpCourseBaseListWithPage(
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
     * 查询课程资源库（允许被引用且已发布的课程）。
     *
     * <p>查询条件：</p>
     * <ul>
     *   <li>allow_reference = '1'（允许被引用）</li>
     *   <li>publish_status = '1'（已上架）</li>
     *   <li>del_flag = '0'（未删除）</li>
     *   <li>status = '0'（正常状态）</li>
     * </ul>
     *
     * <p><b>排序功能：</b></p>
     * <ul>
     *   <li>按课程名称排序：sortField=courseName&sortOrder=0（升序）</li>
     *   <li>按学生数量排序：sortField=studentCount&sortOrder=1（降序）</li>
     *   <li>按创建时间排序：sortField=createTime&sortOrder=1（降序）</li>
     *   <li>按最近修改时间排序：sortField=updateTime&sortOrder=1（降序，默认）</li>
     *   <li>按课程状态排序：sortField=courseStatus&sortOrder=0（升序）</li>
     *   <li>其他排序字段：courseType课程类型、startDate开始日期、endDate结束日期、creditSetting学分设置等</li>
     * </ul>
     *
     * @param categoryId 分类ID数组
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段（courseName课程名称、studentCount学生数量、createTime创建时间、updateTime最近修改时间、courseStatus课程状态等）
     * @param sortOrder 排序方向：0=升序ASC，1=降序DESC
     * @return 分页课程列表
     */
    @ApiOperation(value = "查询课程资源库", notes = "查询允许被引用且已发布的课程，支持分页和字段排序")
    @GetMapping("/courses/database")
    public ApiResponse<PageResult<CourseVO>> listDatabase(
            @ApiParam("分类ID数组") @RequestParam(required = false) Long[] categoryId,
            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("课程状态数组") @RequestParam(required = false) String[] courseStatus,
            @ApiParam("课程类型：0=普通课程，1=微课") @RequestParam(required = false) String courseType,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
        try {
            PageResult<CourseVO> result = courseService.selectReferenceablePublishedCourseListWithPage(
                    page, size, keyword, categoryId, courseStatus, courseType, sortField, sortOrder);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 查询我创建的课程列表。
     *
     * <p>只查询当前登录用户创建的课程（create_by = 当前用户ID）。</p>
     *
     * <p><b>排序功能：</b></p>
     * <ul>
     *   <li>按课程名称排序：sortField=courseName&sortOrder=0（升序）</li>
     *   <li>按学生数量排序：sortField=studentCount&sortOrder=1（降序）</li>
     *   <li>按创建时间排序：sortField=createTime&sortOrder=1（降序）</li>
     *   <li>按最近修改时间排序：sortField=updateTime&sortOrder=1（降序，默认）</li>
     *   <li>按课程状态排序：sortField=courseStatus&sortOrder=0（升序）</li>
     *   <li>其他排序字段：courseType课程类型、startDate开始日期、endDate结束日期、creditSetting学分设置等</li>
     * </ul>
     *
     * @param categoryId 分类ID数组
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段（courseName课程名称、studentCount学生数量、createTime创建时间、updateTime最近修改时间、courseStatus课程状态等）
     * @param sortOrder 排序方向：0=升序ASC，1=降序DESC
     * @return 分页课程列表
     */
    @ApiOperation(value = "查询我创建的课程", notes = "只查询当前登录用户创建的课程，支持分页和字段排序")
    @GetMapping("/courses/my-created")
    public ApiResponse<PageResult<CourseVO>> listMyCreated(
            @ApiParam("分类ID数组") @RequestParam(required = false) Long[] categoryId,
            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("课程状态数组") @RequestParam(required = false) String[] courseStatus,
            @ApiParam("课程类型：0=普通课程，1=微课") @RequestParam(required = false) String courseType,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
        try {
            PageResult<CourseVO> result = courseService.selectMyCreatedCourseListWithPage(
                    page, size, keyword, categoryId, courseStatus, courseType, sortField, sortOrder);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 引用课程：在允许被引用的前提下，复制一份课程（含目录、资源、作业、教学团队、学生分组、公开范围），
     * 并将新课程的 sourceCourseId 设置为被引用课程ID。
     *
     * @param courseId 被引用的课程ID
     * @return 新课程ID
     */
    @ApiOperation("引用课程")
    @PostMapping("/courses/{courseId}/reference")
    public ApiResponse<Map<String, Object>> referenceCourse(
            @ApiParam("被引用课程ID") @PathVariable Long courseId) {
        try {
            Long newCourseId = courseService.referenceCourse(courseId);
            Map<String, Object> response = new HashMap<>();
            response.put("courseId", newCourseId);
            return ApiResponse.success(response, "引用课程成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "引用课程失败：" + e.getMessage());
        }
    }

    /**
     * 查询课程列表（带作业提交人数统计）。
     * 
     * <p>用于"全部课程"页面，显示课程列表、课程分组和作业提交人数。</p>
     * 
     * <p><b>排序功能：</b></p>
     * <ul>
     *   <li>按课程名称排序：sortField=courseName&sortOrder=0（升序）</li>
     *   <li>按学生数量排序：sortField=studentCount&sortOrder=1（降序）</li>
     *   <li>按作业提交人数排序：sortField=homeworkSubmitCount&sortOrder=1（降序）</li>
     *   <li>按创建时间排序：sortField=createTime&sortOrder=1（降序）</li>
     *   <li>按最近修改时间排序：sortField=updateTime&sortOrder=1（降序，默认）</li>
     *   <li>按课程状态排序：sortField=courseStatus&sortOrder=0（升序）</li>
     * </ul>
     * 
     * @param categoryId 分类ID数组
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param courseStatus 课程状态数组
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param sortField 排序字段（courseName课程名称、studentCount学生数量、homeworkSubmitCount作业提交人数、createTime创建时间、updateTime最近修改时间、courseStatus课程状态等）
     * @param sortOrder 排序方向：0=升序ASC，1=降序DESC
     * @return 分页课程列表（包含作业提交人数）
     */
    @ApiOperation(value = "查询课程列表（带作业提交人数统计）", notes = "用于全部课程页面，显示课程列表、课程分组和作业提交人数，支持分页和字段排序")
    @GetMapping("/courses/all")
    public ApiResponse<PageResult<CourseVO>> listAll(
            @ApiParam("分类ID数组") @RequestParam(required = false) Long[] categoryId,
            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("课程状态数组") @RequestParam(required = false) String[] courseStatus,
            @ApiParam("课程类型：0=普通课程，1=微课") @RequestParam(required = false) String courseType,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
        try {
            PageResult<CourseVO> result = courseService.selectAirpCourseBaseListWithHomeworkSubmitCount(
                    page, size, keyword, categoryId, courseStatus, courseType, sortField, sortOrder);
            
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
}