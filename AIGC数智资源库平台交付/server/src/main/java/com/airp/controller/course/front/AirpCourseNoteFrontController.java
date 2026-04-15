package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.course.CourseNoteCreateRequest;
import com.airp.model.dto.request.course.CourseNoteDeleteRequest;
import com.airp.model.dto.request.course.CourseNoteUpdateRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseNoteResponseVO;
import com.airp.model.dto.response.course.CourseNoteCreateResponseVO;
import com.airp.service.biz.course.AirpCourseNoteServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * AirpCourseNoteFrontController
 *
 * <p>课程笔记接口</p>
 */
@Api(tags = "课程笔记管理")
@RestController
@RequestMapping("/api/course/front/notes")
public class AirpCourseNoteFrontController {

    @Resource
    private AirpCourseNoteServiceImpl courseNoteService;

    @ApiOperation("分页查询课程笔记")
    @GetMapping
    public ApiResponse<PageResult<CourseNoteResponseVO>> listNotes(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("关键词") @RequestParam(required = false) String keyword,
            @ApiParam("课程ID") @RequestParam(required = false) Long courseId,
            @ApiParam("课程目录ID") @RequestParam(required = false) Long catalogId,
            @ApiParam("资源ID") @RequestParam(required = false) Long resourceId,
            @ApiParam("笔记类型") @RequestParam(required = false) Integer noteType,
            @ApiParam("是否公开过滤，1表示公开列表") @RequestParam(required = false) Integer openFlag,
            @ApiParam("排序字段：updateTime/createTime/noteTitle") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0升序，1降序") @RequestParam(required = false) Integer sortOrder) {
        // 登录场景：只允许查询当前用户笔记，同时保留 openFlag 过滤
        try {
            PageResult<CourseNoteResponseVO> result = courseNoteService.listNotes(
                    page, size, keyword, courseId, catalogId, resourceId, noteType, openFlag, false, true, sortField, sortOrder);
            return ApiResponse.success(result, "查询成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    @ApiOperation("回收站列表")
    @GetMapping("/recycle")
    public ApiResponse<PageResult<CourseNoteResponseVO>> listRecycle(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("关键词") @RequestParam(required = false) String keyword,
            @ApiParam("课程ID") @RequestParam(required = false) Long courseId,
            @ApiParam("课程目录ID") @RequestParam(required = false) Long catalogId,
            @ApiParam("资源ID") @RequestParam(required = false) Long resourceId,
            @ApiParam("笔记类型") @RequestParam(required = false) Integer noteType,
            @ApiParam("是否公开过滤，1表示公开列表") @RequestParam(required = false) Integer openFlag,
            @ApiParam("排序字段：updateTime/noteTitle") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0升序，1降序") @RequestParam(required = false) Integer sortOrder) {
        try {
            PageResult<CourseNoteResponseVO> result = courseNoteService.listNotes(
                    page, size, keyword, courseId, catalogId, resourceId, noteType, openFlag, true, true, sortField, sortOrder);
            return ApiResponse.success(result, "查询成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    @ApiOperation("创建笔记")
    @PostMapping
    public ApiResponse<CourseNoteCreateResponseVO> createNote(@Validated @RequestBody CourseNoteCreateRequest request) {
        try {
            Long noteId = courseNoteService.createNote(request);
            CourseNoteCreateResponseVO response = new CourseNoteCreateResponseVO(noteId);
            return ApiResponse.success(response, "创建笔记成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建笔记失败：" + e.getMessage());
        }
    }

    @ApiOperation("笔记详情")
    @GetMapping("/{noteId}")
    public ApiResponse<CourseNoteResponseVO> getNote(
            @ApiParam("笔记ID") @PathVariable Long noteId) {
        try {
            CourseNoteResponseVO response = courseNoteService.getNote(noteId);
            return ApiResponse.success(response);
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取笔记失败：" + e.getMessage());
        }
    }

    @ApiOperation("更新笔记")
    @PutMapping("/{noteId}")
    public ApiResponse<Void> updateNote(
            @ApiParam("笔记ID") @PathVariable Long noteId,
            @Validated @RequestBody CourseNoteUpdateRequest request) {
        try {
            courseNoteService.updateNote(noteId, request);
            return ApiResponse.success(null, "更新笔记成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新笔记失败：" + e.getMessage());
        }
    }

    @ApiOperation("删除笔记")
    @DeleteMapping
    public ApiResponse<Void> deleteNotes(
            @ApiParam("是否彻底删除：1是，其它为软删除") @RequestParam(required = false, defaultValue = "0") Integer hard,
            @Validated @RequestBody CourseNoteDeleteRequest request) {
        try {
            courseNoteService.deleteNotes(request, hard != null && hard == 1);
            return ApiResponse.success(null, "删除笔记成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除笔记失败：" + e.getMessage());
        }
    }

    @ApiOperation("还原笔记")
    @PutMapping("/restore")
    public ApiResponse<Void> restoreNotes(@Validated @RequestBody CourseNoteDeleteRequest request) {
        try {
            courseNoteService.restoreNotes(request);
            return ApiResponse.success(null, "还原笔记成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "还原笔记失败：" + e.getMessage());
        }
    }
}
