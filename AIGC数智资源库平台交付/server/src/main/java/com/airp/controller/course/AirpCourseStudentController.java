package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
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
import com.airp.model.dto.request.course.CourseStudentGroupCreateRequest;
import com.airp.model.dto.request.course.CourseStudentGroupUpdateRequest;
import com.airp.model.dto.request.course.CourseStudentGroupDeleteRequest;
import com.airp.model.dto.request.course.CourseStudentGroupStudentsAddRequest;
import com.airp.model.dto.request.course.CourseStudentGroupStudentsDeleteRequest;
import com.airp.model.dto.request.course.CourseStudentMoveRequest;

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
@RequestMapping("/api/course/courses/{courseId}")
public class AirpCourseStudentController {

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
     * 新增学生分组
     * 
     * @param courseId 课程ID
     * @param request 分组信息（包含 groupName）
     * @return 创建结果
     */
    @ApiOperation("新增学生分组")
    @PostMapping("/groups")
    public ApiResponse<Map<String, Object>> addGroup(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @RequestBody CourseStudentGroupCreateRequest request) {
        try {
            String groupName = request.getGroupName();
            AirpCourseStudentGroup group = new AirpCourseStudentGroup();
            group.setCourseId(courseId);
            group.setGroupName(groupName);
            String operator = SecurityUtils.getUsername();
            Long groupId = groupService.createGroup(group, operator);
            Map<String, Object> result = new HashMap<>();
            result.put("groupId", groupId);
            return ApiResponse.success(result, "分组创建成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 修改学生分组
     * 
     * @param courseId 课程ID
     * @param groupId 分组ID
     * @param request 分组信息（包含 groupName）
     * @return 修改结果
     */
    @ApiOperation("修改学生分组")
    @PutMapping("/groups/{groupId}")
    public ApiResponse<Void> editGroup(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("分组ID") @PathVariable Long groupId,
            @RequestBody CourseStudentGroupUpdateRequest request) {
        try {
            String groupName = request.getGroupName();
            AirpCourseStudentGroup group = new AirpCourseStudentGroup();
            group.setId(groupId);
            group.setCourseId(courseId);
            group.setGroupName(groupName);
            String operator = SecurityUtils.getUsername();
            groupService.updateGroup(group, operator);
            return ApiResponse.success("分组修改成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除学生分组
     * 
     * @param courseId 课程ID
     * @param request 删除请求（包含 groupIds）
     * @return 删除结果
     */
    @ApiOperation("删除学生分组")
    @DeleteMapping("/groups")
    public ApiResponse<Void> removeGroups(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @RequestBody CourseStudentGroupDeleteRequest request) {
        try {
            List<Long> ids = request.getGroupIds();
            Long[] groupIds = ids.toArray(new Long[0]);
            String operator = SecurityUtils.getUsername();
            groupService.deleteGroups(groupIds, operator);
            return ApiResponse.success("分组删除成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量添加学生到分组
     * 
     * @param courseId 课程ID
     * @param groupId 分组ID（传0表示不指定分组）
     * @param request 学生信息（包含 studentIds）
     * @return 操作结果
     */
    @ApiOperation("批量添加学生到分组")
    @PutMapping("/groups/{groupId}/students")
    public ApiResponse<Void> addStudentsToGroup(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("分组ID") @PathVariable Long groupId,
            @RequestBody CourseStudentGroupStudentsAddRequest request) {
        try {
            List<String> studentIds = request.getStudentIds();
            String[] studentIdArray = studentIds.toArray(new String[0]);
            groupService.addStudentsToGroup(courseId, studentIdArray, groupId);
            return ApiResponse.success("学生分组设置成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "设置失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量删除分组下的学生
     * 
     * @param courseId 课程ID
     * @param groupId 分组ID（传0表示不指定分组，从任意分组移除）
     * @param request 删除请求（包含 studentIds）
     * @return 删除结果
     */
    @ApiOperation("批量删除分组下的学生")
    @DeleteMapping("/groups/{groupId}/students")
    public ApiResponse<Void> removeStudentsFromGroup(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("分组ID") @PathVariable Long groupId,
            @RequestBody CourseStudentGroupStudentsDeleteRequest request) {
        try {
            List<String> studentIds = request.getStudentIds();
            String[] studentIdArray = studentIds.toArray(new String[0]);
            groupService.removeStudentsFromGroup(courseId, studentIdArray, groupId);
            return ApiResponse.success("学生分组删除成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量移动学生到指定分组
     * 
     * @param courseId 课程ID
     * @param request 移动请求（包含 sourceGroupId, targetGroupId, studentIds）
     * @return 操作结果
     */
    @ApiOperation("批量移动学生到指定分组")
    @PostMapping("/students/move")
    public ApiResponse<Void> moveStudentsToGroup(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @RequestBody CourseStudentMoveRequest request) {
        try {
            List<String> studentIds = request.getStudentIds();
            String[] studentIdArray = studentIds.toArray(new String[0]);
            Long targetGroupId = request.getTargetGroupId();
            Long sourceGroupId = request.getSourceGroupId();
            String operator = SecurityUtils.getUsername();
            groupService.moveStudentsToGroup(courseId, studentIdArray, sourceGroupId, targetGroupId, operator);
            return ApiResponse.success("学生移动成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "移动失败：" + e.getMessage());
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

