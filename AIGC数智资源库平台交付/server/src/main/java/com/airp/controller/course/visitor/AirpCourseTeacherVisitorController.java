package com.airp.controller.course.visitor;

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
@RequestMapping("/api/course/visitor")
public class AirpCourseTeacherVisitorController {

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

}
