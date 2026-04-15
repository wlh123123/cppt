package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.course.CourseGroupCreateRequest;
import com.airp.model.dto.request.course.CourseGroupDeleteRequest;
import com.airp.model.dto.request.course.CourseGroupUpdateRequest;
import com.airp.model.dto.response.course.CourseGroupIdResponseVO;
import com.airp.model.dto.response.course.CourseGroupVO;
import com.airp.model.enums.CourseType;
import com.airp.service.biz.course.AirpCourseGroupServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * AirpCourseGroupController
 *
 * <p>课程分组管理：获取分组数据、创建分组、修改分组、删除分组等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/15
 */
@Api(tags = "课程分组管理")
@RestController
@RequestMapping("/api/course/groups")
public class AirpCourseGroupController {

    @Autowired
    private AirpCourseGroupServiceImpl groupService;

    /**
     * 获取分组数据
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
            List<CourseGroupVO> result = groupService.getList(queryType);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取分组数据失败：" + e.getMessage());
        }
    }

    /**
     * 创建分组
     *
     * @param request 创建请求
     * @return 分组ID
     */
    @ApiOperation("创建分组")
    @PostMapping
    public ApiResponse<CourseGroupIdResponseVO> create(@RequestBody @Valid CourseGroupCreateRequest request) {
        try {
            Long groupId = groupService.createGroup(request);
            return ApiResponse.success(new CourseGroupIdResponseVO(groupId));
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建分组失败：" + e.getMessage());
        }
    }

    /**
     * 修改分组
     *
     * @param groupId 分组ID
     * @param request 修改请求
     * @return 操作结果
     */
    @ApiOperation("修改分组")
    @PutMapping("/{groupId}")
    public ApiResponse<Void> update(
            @ApiParam("分组ID") @PathVariable Long groupId,
            @RequestBody @Valid CourseGroupUpdateRequest request) {
        try {
            groupService.updateGroup(groupId, request);
            return ApiResponse.success(null, "修改分组成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改分组失败：" + e.getMessage());
        }
    }

    /**
     * 删除分组（批量）
     *
     * @param request 删除请求体，包含分组ID数组
     * @return 操作结果
     */
    @ApiOperation("删除分组（批量）")
    @DeleteMapping
    public ApiResponse<Void> delete(@RequestBody CourseGroupDeleteRequest request) {
        try {
            groupService.deleteGroups(request);
            return ApiResponse.success(null, "删除分组成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除分组失败：" + e.getMessage());
        }
    }
}
