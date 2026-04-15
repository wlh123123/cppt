package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.course.CourseGroupCreateRequest;
import com.airp.model.dto.request.course.CourseGroupDeleteRequest;
import com.airp.model.dto.request.course.CourseGroupUpdateRequest;
import com.airp.model.dto.response.course.CourseGroupIdResponseVO;
import com.airp.model.dto.response.course.CourseGroupVO;
import com.airp.model.entity.course.AirpCourseBase;
import com.airp.model.enums.CourseType;
import com.airp.service.biz.course.AirpCourseGroupServiceImpl;
import com.airp.service.biz.course.AirpCourseServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * AirpCourseGroupController
 *
 * <p>课程分组管理：获取分组数据、创建分组、修改分组、删除分组等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/15
 */
@Api(tags = "课程分组管理")
@RestController
@RequestMapping("/api/course/front/groups")
public class AirpCourseGroupFrontController {

    @Autowired
    private AirpCourseGroupServiceImpl groupService;

    @Autowired
    private AirpCourseServiceImpl courseService;

    /**
     * 获取分组数据（基于学生可见的课程列表构建分组）
     *
     * 先查询学生可见的课程列表，然后从课程列表中提取分组信息构建分组树。</p>
     *
     * @param courseType 课程类型（可选，不传则默认查询 0=普通课程，1=微课）
     * @return 分组列表
     */
    @ApiOperation("获取分组数据（基于学生可见课程）")
    @GetMapping
    public ApiResponse<List<CourseGroupVO>> list(
            @ApiParam("课程类型（可选，不传则默认查询 0=普通课程，1=微课）")
            @RequestParam(required = false) String courseType) {
        try {
            // 确定查询的课程类型
            String queryType = StringUtils.isNotBlank(courseType) ? courseType.trim() : CourseType.COURSE.getCode();

            // 获取所有符合条件的课程：（课程直接关联学生+未删除+当前时间在起止期内）+ （课程直接关联学生+未删除+设置为课程结束后允许查看）+（课程未关联学生+学生所在的组织节点树中某节点被课程分配+未删除+当前时间在起止期内）+（课程未关联学生+学生所在的组织节点树中某节点被课程分配+未删除+设置为课程结束后允许查看）+ （全网公开+未删除+当前时间在起止期内）+（全网公开+未删除+设置为课程结束后允许查看）
            // 复用学生课程列表查询逻辑，但不分页
            // List<AirpCourseBase> studentVisibleCourses = courseService.getStudentVisibleCourseList(queryType);
            List<AirpCourseBase> studentVisibleCourses = courseService.selectNonPrivateCourseList(queryType);
            
            // 从课程列表中构建分组树
            List<CourseGroupVO> result = groupService.buildGroupTreeFromCourses(studentVisibleCourses);
            
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取分组数据失败：" + e.getMessage());
        }
    }

    /**
     * 创建分组
     *
     * @param request 创建请求
     * @return 分组ID
     */
    @ApiOperation("创建分组")
    @PostMapping
    public ApiResponse<CourseGroupIdResponseVO> create(@RequestBody @Valid CourseGroupCreateRequest request) {
        try {
            Long groupId = groupService.createGroup(request);
            return ApiResponse.success(new CourseGroupIdResponseVO(groupId));
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建分组失败：" + e.getMessage());
        }
    }

    /**
     * 修改分组
     *
     * @param groupId 分组ID
     * @param request 修改请求
     * @return 操作结果
     */
    @ApiOperation("修改分组")
    @PutMapping("/{groupId}")
    public ApiResponse<Void> update(
            @ApiParam("分组ID") @PathVariable Long groupId,
            @RequestBody @Valid CourseGroupUpdateRequest request) {
        try {
            groupService.updateGroup(groupId, request);
            return ApiResponse.success(null, "修改分组成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改分组失败：" + e.getMessage());
        }
    }

    /**
     * 删除分组（批量）
     *
     * @param request 删除请求体，包含分组ID数组
     * @return 操作结果
     */
    @ApiOperation("删除分组（批量）")
    @DeleteMapping
    public ApiResponse<Void> delete(@RequestBody CourseGroupDeleteRequest request) {
        try {
            groupService.deleteGroups(request);
            return ApiResponse.success(null, "删除分组成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除分组失败：" + e.getMessage());
        }
    }
}
