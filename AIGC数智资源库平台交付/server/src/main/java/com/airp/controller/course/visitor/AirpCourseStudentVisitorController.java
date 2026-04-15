package com.airp.controller.course.visitor;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.model.dto.request.course.*;
import com.airp.model.dto.response.PageResult;
import com.airp.model.entity.course.AirpCourseStudentGroup;
import com.airp.service.biz.course.AirpCourseStudentGroupServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AirpCourseStudentController
 * 
 * <p>学生分组管理接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "学生分组管理")
@RestController
@RequestMapping("/api/course/visitor/courses/{courseId}")
public class AirpCourseStudentVisitorController {

    @Autowired
    private AirpCourseStudentGroupServiceImpl groupService;
    
    /**
     * 获取学生分组列表
     * 
     * @param courseId 课程ID
     * @return 分组列表
     */
    @ApiOperation("获取学生分组")
    @GetMapping("/groups")
    public ApiResponse<List<Map<String, Object>>> getGroups(@ApiParam("课程ID") @PathVariable Long courseId) {
        try {
            List<AirpCourseStudentGroup> groups = groupService.getGroupsByCourseId(courseId);
            List<Map<String, Object>> result = new ArrayList<>();
            for (AirpCourseStudentGroup group : groups) {
                Map<String, Object> map = new HashMap<>();
                map.put("groupId", group.getId());
                map.put("courseId", group.getCourseId());
                map.put("groupName", group.getGroupName());
                // 添加创建人、更新人信息
                Map<String, String> createBy = new HashMap<>();
                createBy.put("userId", group.getCreateBy());
                createBy.put("userName", group.getCreateUser());
                map.put("createBy", createBy);
                Map<String, String> updateBy = new HashMap<>();
                updateBy.put("userId", group.getUpdateBy());
                updateBy.put("userName", group.getUpdateUser());
                map.put("updateBy", updateBy);
                result.add(map);
            }
            return ApiResponse.success(result, "获取成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取学生列表（分页接口）
     * 
     * @param courseId 课程ID
     * @param groupIds 分组ID数组（可选），如果不传或传0则返回所有学生并包含分组统计
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @return 学生列表（分页）
     */
    @ApiOperation("获取学生列表")
    @GetMapping("/students")
    public ApiResponse<PageResult<Map<String, Object>>> getStudents(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("分组ID数组") @RequestParam(required = false) Long[] groupIds,
            @ApiParam("页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(required = false, defaultValue = "20") Integer size) {
        try {
            List<Map<String, Object>> students = groupService.getStudentsWithGroupInfoPaged(courseId, groupIds, page, size);
            long total = groupService.getTotalStudentCount(courseId, groupIds);
            PageResult<Map<String, Object>> result = PageResult.of(students, page, size, total);
            return ApiResponse.success(result, "获取成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取失败：" + e.getMessage());
        }
    }
}

