package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.evaluate.SubmissionReviewRequest;
import com.airp.model.dto.response.evaluate.HomeworkSubmissionDetailVO;
import com.airp.model.dto.response.evaluate.SubmissionReviewResponseVO;
import com.airp.service.biz.evaluate.AirpHomeworkSubmissionServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 课程提交查询接口
 */
@Api(tags = "课程测评-提交查询")
@RestController
@RequestMapping("/api/course/submissions")
public class AirpCourseSubmissionsController {

    @Autowired
    private AirpHomeworkSubmissionServiceImpl submissionService;

    /**
     * 获取学生提交详情
     */
    @ApiOperation("获取学生提交详情")
    @GetMapping("/{submissionId}")
    public ApiResponse<HomeworkSubmissionDetailVO> getSubmissionDetail(
            @ApiParam("提交ID") @PathVariable Long submissionId) {
        try {
            HomeworkSubmissionDetailVO detailVO = submissionService.getSubmissionDetail(submissionId);
            return ApiResponse.success(detailVO);
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取提交详情失败：" + e.getMessage());
        }
    }

    /**
     * 按学生批阅（整份作业）
     */
    @ApiOperation("按学生批阅（整份作业）")
    @PostMapping("/{submissionId}/review")
    public ApiResponse<SubmissionReviewResponseVO> reviewSubmission(
            @ApiParam("提交ID") @PathVariable Long submissionId,
            @ApiParam("批阅请求") @RequestBody @Valid SubmissionReviewRequest request) {
        try {
            SubmissionReviewResponseVO response = submissionService.reviewSubmission(submissionId, request);
            return ApiResponse.success(response);
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批阅失败：" + e.getMessage());
        }
    }
}
