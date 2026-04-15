package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.course.CourseFootRecordRequest;
import com.airp.service.biz.course.AirpCourseFootServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * AirpCourseFootFrontController
 *
 * <p>课程足迹接口</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/11/17
 */
@Api(tags = "课程足迹管理")
@RestController
@RequestMapping("/api/course/front/foot")
public class AirpCourseFootFrontController {

    @Resource
    private AirpCourseFootServiceImpl courseFootService;

    /**
     * 写入课程足迹
     *
     * @param request 请求体
     * @return 操作结果
     */
    @ApiOperation("写入课程足迹")
    @PutMapping("/records")
    public ApiResponse<Void> recordFoot(@Validated @RequestBody CourseFootRecordRequest request) {
        try {
            courseFootService.recordCourseFoot(request);
            return ApiResponse.success(null, "写入课程足迹成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "写入课程足迹失败：" + e.getMessage());
        }
    }

    /**
     * 查询当前用户是否学习过指定课程
     *
     * @param courseId 课程ID
     * @return 是否学习过（true表示学习过，false表示未学习过）
     */
    @ApiOperation("查询是否学习过课程")
    @GetMapping("/learned/{courseId}")
    public ApiResponse<Boolean> isLearned(@ApiParam("课程ID") @PathVariable Long courseId) {
        try {
            boolean learned = courseFootService.checkCourseLearned(courseId);
            return ApiResponse.success(learned, learned ? "已学习过该课程" : "未学习过该课程");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
}
