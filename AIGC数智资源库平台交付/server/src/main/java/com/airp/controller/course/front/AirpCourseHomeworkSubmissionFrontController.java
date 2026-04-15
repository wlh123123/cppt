package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.evaluate.HomeworkSubmissionRequest;
import com.airp.model.dto.response.evaluate.HomeworkSubmissionResponse;
import com.airp.service.biz.evaluate.AirpHomeworkSubmissionServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 学习端提交答题接口
 */
@Api(tags = "学习端-作业提交")
@RestController
@RequestMapping("/api/course/front/homeworks/{homeworkId}/submissions")
public class AirpCourseHomeworkSubmissionFrontController {

    @Autowired
    private AirpHomeworkSubmissionServiceImpl submissionService;

    @ApiOperation("学习端提交答题")
    @PostMapping
    public ApiResponse<HomeworkSubmissionResponse> submit(
            @ApiParam("作业ID") @PathVariable Long homeworkId,
            @RequestBody @Valid HomeworkSubmissionRequest request) {
        try {
            HomeworkSubmissionResponse response = submissionService.submit(homeworkId, request);
            return ApiResponse.success(response);
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "提交作答失败：" + e.getMessage());
        }
    }
}

