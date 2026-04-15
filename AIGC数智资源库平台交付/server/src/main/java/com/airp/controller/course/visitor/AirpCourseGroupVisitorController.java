package com.airp.controller.course.visitor;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.response.course.CourseGroupVO;
import com.airp.model.entity.course.AirpCourseBase;
import com.airp.model.enums.CourseType;
import com.airp.service.biz.course.AirpCourseGroupServiceImpl;
import com.airp.service.biz.course.AirpCourseServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AirpCourseGroupController
 *
 * <p>访客模式下的课课程分组管理：获取分组数据等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/15
 */
@Api(tags = "课程分组管理")
@RestController
@RequestMapping("/api/course/visitor/groups")
public class AirpCourseGroupVisitorController {

    @Autowired
    private AirpCourseGroupServiceImpl groupService;

    @Autowired
    private AirpCourseServiceImpl courseService;

    /**
     * 获取分组数据
     *
     * <p>根据所有全网公开的课程来构建分组树，只返回有全网公开课程的分组</p>
     *
     * @param courseType 课程类型（可选，不传则默认查询 0=普通课程，1=微课）
     * @return 分组列表
     */
    @ApiOperation("获取分组数据")
    @GetMapping
    public ApiResponse<List<CourseGroupVO>> list(
            @ApiParam("课程类型（可选，不传则默认查询 0=普通课程，1=微课）")
            @RequestParam(required = false) String courseType) {
        try {
            String queryType = StringUtils.isNotBlank(courseType) ? courseType.trim() : CourseType.COURSE.getCode();

            // 获取所有符合条件的课程：全网公开+未删除+（当前时间在起止期内 或 允许结束后查看）
            // 复用游客课程列表查询逻辑，但不分页
            // List<AirpCourseBase> publicCourses = courseService.selectVisitorCourseList(queryType);
            List<AirpCourseBase> publicCourses = courseService.selectNonPrivateCourseList(queryType);

            // 根据课程列表构建分组树
            List<CourseGroupVO> result = groupService.buildGroupTreeFromCourses(publicCourses);

            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取分组数据失败：" + e.getMessage());
        }
    }

//    /**
//     * 获取分组数据
//     *
//     * @param courseType 课程类型（可选，不传则默认查询 0=普通课程，1=微课）
//     * @return 分组列表
//     */
//    @ApiOperation("获取分组数据")
//    @GetMapping
//    public ApiResponse<List<CourseGroupVO>> list(
//            @ApiParam("课程类型（可选，不传则默认查询 0=普通课程，1=微课）")
//            @RequestParam(required = false) String courseType) {
//        try {
//            String queryType = StringUtils.isNotBlank(courseType) ? courseType.trim() : CourseType.COURSE.getCode();
//            List<CourseGroupVO> result = groupService.getList(queryType);
//            return ApiResponse.success(result);
//        } catch (Exception e) {
//            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取分组数据失败：" + e.getMessage());
//        }
//    }
}
