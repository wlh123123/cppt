package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.course.CourseBatchOperationRequest;
import com.airp.service.biz.course.AirpCourseFavoriteServiceImpl;
import com.airp.service.biz.course.AirpCourseServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 课程批量操作控制器
 *
 * <p>统一入口：发布 / 取消发布 / 收藏 / 取消收藏</p>
 * @author Adam_
 */
@Api(tags = "课程批量操作")
@RestController
@RequestMapping("/api/course/batch")
@Validated
public class AirpCourseBatchController {

    @Resource
    private AirpCourseServiceImpl courseService;

    @Resource
    private AirpCourseFavoriteServiceImpl courseFavoriteService;

    private static final List<String> SUPPORTED_ACTIONS = Arrays.asList(
            "publish", "unpublish", "favorite", "unfavorite"
    );

    @ApiOperation("批量课程操作（发布 / 取消发布 / 收藏 / 取消收藏）")
    @PostMapping("/operations")
    public ApiResponse<Object> batchOperate(@Validated @RequestBody CourseBatchOperationRequest request) {
        String action = normalizeAction(request.getAction());
        if (!SUPPORTED_ACTIONS.contains(action)) {
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "不支持的操作类型: " + request.getAction());
        }
        Long[] courseIds = request.getCourseIds().toArray(new Long[0]);
        int successCount = 0;
        switch (action) {
            case "publish":
                successCount = courseService.batchPublishCourses(courseIds);
                break;
            case "unpublish":
                successCount = courseService.batchUnpublishCourses(courseIds);
                break;
            case "favorite":
                successCount = courseFavoriteService.batchAddFavorite(courseIds);
                break;
            case "unfavorite":
                successCount = courseFavoriteService.batchCancelFavorite(courseIds);
                break;
            default:
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "不支持的操作类型: " + action);
        }
        return ApiResponse.success(
                buildResult(action, successCount),
                "操作成功"
        );
    }

    private String normalizeAction(String action) {
        return action == null ? "" : action.trim().toLowerCase(Locale.ROOT);
    }

    private Object buildResult(String action, int successCount) {
        return new java.util.HashMap<String, Object>() {{
            put("action", action);
            put("successCount", successCount);
        }};
    }
}


































