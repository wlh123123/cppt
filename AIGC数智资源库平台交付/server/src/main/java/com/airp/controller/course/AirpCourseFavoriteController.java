package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseFavoriteVO;
import com.airp.service.biz.course.AirpCourseServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import org.springframework.validation.annotation.Validated;

/**
 * AirpCourseFavoriteController
 *
 * <p>课程收藏：查询我的收藏课程列表等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/XX
 */
@Api(tags = "课程收藏管理")
@RestController
@RequestMapping("/api/course/favorite")
@Validated
public class AirpCourseFavoriteController {

    @Resource
    private AirpCourseServiceImpl courseService;

    /**
     * 查询我的收藏课程列表。
     *
     * <p>只查询当前登录用户收藏的课程，返回课程详细信息及收藏时间。</p>
     *
     * <p><b>排序功能：</b></p>
     * <ul>
     *   <li>按课程名称排序：sortField=courseName&sortOrder=0（升序）</li>
     *   <li>按收藏时间排序：sortField=favoriteTime&sortOrder=1（降序，默认）</li>
     * </ul>
     *
     * @param keyword 搜索关键词（课程名称）
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param courseType 课程类型：0=普通课程，1=微课
     * @param courseCategory 课程分类
     * @param sortField 排序字段（courseName课程名称、favoriteTime收藏时间）
     * @param sortOrder 排序方向：0=升序ASC，1=降序DESC
     * @return 分页收藏课程列表
     */
    @ApiOperation(value = "查询我的收藏课程", notes = "只查询当前登录用户收藏的课程，支持分页和字段排序")
    @GetMapping("/my")
    public ApiResponse<PageResult<CourseFavoriteVO>> getMyFavorites(
            @ApiParam("搜索关键词") @RequestParam(required = false) String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") @Min(value = 1, message = "每页大小必须大于0") @Max(value = 100, message = "每页大小不能超过100") Integer size,
            @ApiParam("课程类型：0=普通课程，1=微课") @RequestParam(required = false) String courseType,
            @ApiParam("课程分类") @RequestParam(required = false) String courseCategory,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
        try {
            PageResult<CourseFavoriteVO> result = courseService.selectMyFavoriteCourseListWithPage(
                    page, size, keyword, courseType, courseCategory, sortField, sortOrder);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
}






























