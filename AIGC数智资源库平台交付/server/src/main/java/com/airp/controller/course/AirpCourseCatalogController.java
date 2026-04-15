package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.entity.course.AirpCourseCatalog;
import com.airp.model.entity.course.AirpCourseCatalogHomeworkSetting;
import com.airp.service.biz.course.AirpCourseCatalogServiceImpl;
import com.airp.service.biz.course.AirpCourseCatalogHomeworkSettingServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.airp.model.dto.request.course.CourseCategoryCreateRequest;
import com.airp.model.dto.request.course.CourseCategoryRenameRequest;
import com.airp.model.dto.request.course.CourseCategoryDeleteRequest;
import com.airp.model.dto.request.course.CourseCategoryHomeworkSettingUpdateRequest;
import com.airp.model.dto.response.IdResponse;

/**
 * AirpCourseCatalogController
 *
 * <p>课程目录管理接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/29
 */
@Api(tags = "课程目录管理")
@RestController
@RequestMapping("/api/course/courses/{courseId}/categories")
public class AirpCourseCatalogController {

    @Autowired
    private AirpCourseCatalogServiceImpl catalogService;

    @Autowired
    private AirpCourseCatalogHomeworkSettingServiceImpl homeworkSettingService;

    /**
     * 获取课程目录列表
     */
    @ApiOperation("获取课程目录列表")
    @GetMapping
    public ApiResponse<List<AirpCourseCatalog>> tree(
            @ApiParam("课程ID") @PathVariable Long courseId) {
        try {
            List<AirpCourseCatalog> catalogs = catalogService.list(courseId);
            return ApiResponse.success(catalogs, "获取成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 创建目录
     */
    @ApiOperation("创建目录")
    @PostMapping
    public ApiResponse<IdResponse> create(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @RequestBody CourseCategoryCreateRequest request) {
        try {
            String categoryName = request.getCategoryName();
            Long parentId = request.getParentId();

            if (categoryName == null || categoryName.trim().isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "目录名称不能为空");
            }

            Long categoryId = catalogService.createNode(courseId, parentId, categoryName);
            return ApiResponse.success(new IdResponse(categoryId), "创建成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建失败：" + e.getMessage());
        }
    }

    /**
     * 修改目录
     */
    @ApiOperation("修改目录")
    @PutMapping("/{categoryId}")
    public ApiResponse<Void> update(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryRenameRequest request) {
        try {
            String categoryName = request.getCategoryName();
            if (categoryName == null || categoryName.trim().isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "目录名称不能为空");
            }

            boolean success = catalogService.renameNode(categoryId, categoryName);
            return success ? ApiResponse.success(null, "修改成功") 
                          : ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改失败：" + e.getMessage());
        }
    }

    /**
     * 删除目录（批量）
     */
    @ApiOperation("删除目录")
    @DeleteMapping
    public ApiResponse<Void> remove(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @RequestBody CourseCategoryDeleteRequest request) {
        try {
            List<Long> categoryIds = request.getCategoryIds();
            if (categoryIds == null || categoryIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "目录ID列表不能为空");
            }

            // 使用 Stream + allMatch 汇总每个删除操作是否成功；任一失败则整体标记为失败
            // 此处会删除指定目录及其所有子目录（物理删除）
            boolean allSuccess = categoryIds.stream()
                    .map(id -> catalogService.deleteNodeWithChildren(courseId, id))
                    .allMatch(Boolean::booleanValue);

            return allSuccess ? ApiResponse.success(null, "删除成功")
                              : ApiResponse.error(ResponseCode.INTERNAL_ERROR, "部分删除失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败：" + e.getMessage());
        }
    }

    /**
     * 获取目录作业基础设置
     */
    @ApiOperation("获取目录作业基础设置")
    @GetMapping("/{categoryId}/settings")
    public ApiResponse<AirpCourseCatalogHomeworkSetting> getHomeworkSettings(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId) {
        try {
            AirpCourseCatalogHomeworkSetting setting = homeworkSettingService.getByCatalogId(categoryId);
            if (setting == null) {
                setting = new AirpCourseCatalogHomeworkSetting();
                setting.setCatalogId(categoryId);
                return ApiResponse.success(setting, "获取成功（默认设置）");
            }
            return ApiResponse.success(setting, "获取成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取失败：" + e.getMessage());
        }
    }

    /**
     * 修改目录作业基础设置
     */
    @ApiOperation("修改目录作业基础设置")
    @PutMapping("/{categoryId}/settings")
    public ApiResponse<Void> updateHomeworkSettings(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryHomeworkSettingUpdateRequest request) {
        try {
            AirpCourseCatalogHomeworkSetting setting = new AirpCourseCatalogHomeworkSetting();
            setting.setCatalogId(categoryId);

            populateHomeworkSetting(setting, request);

            boolean success = homeworkSettingService.saveOrUpdate(setting);
            return success ? ApiResponse.success(null, "修改成功")
                          : ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改失败：" + e.getMessage());
        }
    }

    /**
     * 填充作业设置对象的属性
     * 使用 Consumer 函数式接口，代码更简洁
     */
    private void populateHomeworkSetting(AirpCourseCatalogHomeworkSetting setting, CourseCategoryHomeworkSettingUpdateRequest request) {
        copyIfNotNull(request::getHomeworkDeadline, setting::setDeadline);
        copyIfNotNull(request::getHomeworkTaskUnit, setting::setTaskUnit);
        copyIfNotNull(request::getHomeworkAllowResubmission, setting::setAllowResubmission);
        copyIfNotNull(request::getHomeworkRemindBeforeEndEnabled, setting::setRemindBeforeEndEnabled);
        copyIfNotNull(request::getHomeworkRemindBeforeEndHours, setting::setRemindBeforeEndHours);
        copyIfNotNull(request::getHomeworkRemindIntervalEnabled, setting::setRemindIntervalEnabled);
        copyIfNotNull(request::getHomeworkRemindIntervalHours, setting::setRemindIntervalHours);
        copyIfNotNull(request::getHomeworkPassingScore, setting::setPassingScore);
        copyIfNotNull(request::getHomeworkAllowRedoBeforeDeadline, setting::setAllowRedoBeforeDeadline);
        copyIfNotNull(request::getHomeworkRedoTimes, setting::setRedoTimes);
        copyIfNotNull(request::getHomeworkBestScoreHighest, setting::setBestScoreHighest);
        copyIfNotNull(request::getHomeworkAllowViewAnswersBeforeGrade, setting::setAllowViewAnswersBeforeGrade);
        copyIfNotNull(request::getHomeworkAllowViewScore, setting::setAllowViewScore);
        copyIfNotNull(request::getHomeworkShowCorrectnessOnRedo, setting::setShowCorrectnessOnRedo);
        copyIfNotNull(request::getHomeworkShuffleQuestions, setting::setShuffleQuestions);
    }

    private <T> void copyIfNotNull(Supplier<T> getter, Consumer<T> setter) {
        T value = getter.get();
        if (value != null) {
            setter.accept(value);
        }
    }
}
