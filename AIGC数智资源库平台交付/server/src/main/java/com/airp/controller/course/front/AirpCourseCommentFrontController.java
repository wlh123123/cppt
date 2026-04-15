package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.course.CourseCommentCreateRequest;
import com.airp.model.dto.request.course.CourseCommentDeleteRequest;
import com.airp.model.dto.request.course.CourseCommentReplyRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseCommentResponseVO;
import com.airp.model.dto.response.course.CourseCommentCreateResponseVO;
import com.airp.service.biz.course.AirpCourseCommentServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Api(tags = "课程评论管理")
@RestController
@RequestMapping("/api/course/front/comments")
public class AirpCourseCommentFrontController {

    @Resource
    private AirpCourseCommentServiceImpl commentService;

    @ApiOperation("分页获取评论列表")
    @GetMapping
    public ApiResponse<PageResult<CourseCommentResponseVO>> list(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("课程ID") @RequestParam(required = false) Long courseId,
            @ApiParam("目录ID") @RequestParam(required = false) Long catalogId,
            @ApiParam("资源ID") @RequestParam(required = false) Long resourceId,
            @ApiParam("是否公开过滤，1表示公开列表") @RequestParam(required = false) Integer openFlag) {
        try {
            PageResult<CourseCommentResponseVO> result = commentService.listComments(page, size, courseId, catalogId, resourceId, openFlag);
            return ApiResponse.success(result, "查询成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询评论失败：" + e.getMessage());
        }
    }

    @ApiOperation("创建评论")
    @PostMapping
    public ApiResponse<CourseCommentCreateResponseVO> create(@Validated @RequestBody CourseCommentCreateRequest request) {
        try {
            Long commentId = commentService.createComment(request);
            CourseCommentCreateResponseVO response = new CourseCommentCreateResponseVO(commentId);
            return ApiResponse.success(response, "创建评论成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建评论失败：" + e.getMessage());
        }
    }

    @ApiOperation("回复评论")
    @PostMapping("/{commentId}/reply")
    public ApiResponse<CourseCommentCreateResponseVO> reply(@ApiParam("父评论ID") @PathVariable Long commentId,
                                                            @Validated @RequestBody CourseCommentReplyRequest request) {
        try {
            Long replyId = commentService.replyComment(commentId, request);
            CourseCommentCreateResponseVO response = new CourseCommentCreateResponseVO(replyId);
            return ApiResponse.success(response, "回复成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "回复评论失败：" + e.getMessage());
        }
    }

    @ApiOperation("删除评论")
    @DeleteMapping
    public ApiResponse<Void> delete(@Validated @RequestBody CourseCommentDeleteRequest request) {
        try {
            commentService.deleteComments(request);
            return ApiResponse.success(null, "删除评论成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除评论失败：" + e.getMessage());
        }
    }

    @ApiOperation("点赞评论")
    @PostMapping("/{commentId}/like")
    public ApiResponse<Void> like(@ApiParam("评论ID") @PathVariable Long commentId) {
        try {
            commentService.likeComment(commentId);
            return ApiResponse.success(null, "点赞成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "点赞失败：" + e.getMessage());
        }
    }

    @ApiOperation("取消点赞")
    @DeleteMapping("/{commentId}/like")
    public ApiResponse<Void> unlike(@ApiParam("评论ID") @PathVariable Long commentId) {
        try {
            commentService.unlikeComment(commentId);
            return ApiResponse.success(null, "取消点赞成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "取消点赞失败：" + e.getMessage());
        }
    }
}
