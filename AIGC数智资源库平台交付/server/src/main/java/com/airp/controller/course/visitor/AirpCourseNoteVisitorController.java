package com.airp.controller.course.visitor;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseNoteResponseVO;
import com.airp.service.biz.course.AirpCourseNoteServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * AirpCourseNoteFrontController
 *
 * <p>课程笔记接口</p>
 */
@Api(tags = "课程笔记管理")
@RestController
@RequestMapping("/api/course/visitor/notes")
public class AirpCourseNoteVisitorController {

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
        // 访客模式下必须传openFlag
        if (openFlag == null || openFlag != 1) {
            return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未登录认证");
        }

        try {
            PageResult<CourseNoteResponseVO> result = courseNoteService.listNotes(
                    page, size, keyword, courseId, catalogId, resourceId, noteType, openFlag, false, false, sortField, sortOrder);
            return ApiResponse.success(result, "查询成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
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
}
