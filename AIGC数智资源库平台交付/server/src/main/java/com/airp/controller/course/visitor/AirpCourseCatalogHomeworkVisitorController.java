package com.airp.controller.course.visitor;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.PageUtils;
import com.airp.model.dto.request.course.CourseCategoryHomeworkAddRequest;
import com.airp.model.dto.request.course.CourseCategoryHomeworkDeleteRequest;
import com.airp.model.dto.request.course.CourseCategoryHomeworkUpdateRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseCategoryHomeworkVO;
import com.airp.service.biz.course.AirpCourseCatalogHomeworkServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AirpCourseCatalogHomeworkController
 *
 * <p>课程目录作业管理接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/29
 */
@Api(tags = "课程目录作业管理")
@RestController
@RequestMapping("/api/course/visitor/courses/{courseId}/categories/{categoryId}/homeworks")
public class AirpCourseCatalogHomeworkVisitorController {

    @Autowired
    private AirpCourseCatalogHomeworkServiceImpl homeworkService;

    /**
     * 查询目录下的作业列表
     */
    @ApiOperation("查询目录下的作业列表")
    @GetMapping
    public ApiResponse<PageResult<CourseCategoryHomeworkVO>> list(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @ApiParam("页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(required = false, defaultValue = "20") Integer size) {
        try {
            // 使用统一的分页工具类
            PageResult<CourseCategoryHomeworkVO> result = PageUtils.pageQuery(
                    page,
                    size,
                    (v) -> homeworkService.listHomeworksRaw(
                            categoryId,
                            courseId,
                            false),
                    (row) -> homeworkService.convertToVO(row)
            );
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
}
