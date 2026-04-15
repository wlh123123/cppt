package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.course.CourseTeacherSetRequest;
import com.airp.model.dto.response.course.CourseTeacherVO;
import com.airp.service.biz.course.AirpCourseTeacherServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AirpCourseTeacherController
 *
 * <p>教学团队管理接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/28
 */
@Api(tags = "教学团队管理")
@RestController
@RequestMapping("/api/course/front")
public class AirpCourseTeacherFrontController {

    @Autowired
    private AirpCourseTeacherServiceImpl courseTeacherService;

    /**
     * 获取课程已关联的教师团队
     * 
     * @param courseId 课程ID
     * @return 教师团队列表
     */
    @ApiOperation("获取课程已关联的教师团队")
    @GetMapping("/courses/{courseId}/teachers")
    public ApiResponse<List<CourseTeacherVO>> getCourseTeachers(
            @ApiParam("课程ID") @PathVariable Long courseId) {
        try {
            List<CourseTeacherVO> teachers = courseTeacherService.listByCourseIdWithTeacherInfo(courseId);
            return ApiResponse.success(teachers, "获取成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 批量设置课程教师团队
     * 
     * 支持三种操作：add（新增）、del（删除）、over（覆盖）
     * 
     * @param courseId 课程ID
     * @param request 请求参数（包含action、teacherIds、incharge）
     * @return 操作结果
     */
    @ApiOperation("批量设置课程教师团队")
    @PutMapping("/courses/{courseId}/teachers")
    public ApiResponse<Void> setCourseTeachers(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @RequestBody CourseTeacherSetRequest request) {
        try {
            String action = request.getAction();
            List<String> teacherIds = request.getTeacherIds();
            List<String> incharge = request.getIncharge();
            
            if (action == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "操作类型不能为空");
            }

            // 调用 Service 层处理逻辑
            courseTeacherService.setCourseTeachers(courseId, action, teacherIds, incharge);
            
            return ApiResponse.success(null, "操作成功");
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "操作失败：" + e.getMessage());
        }
    }
}
