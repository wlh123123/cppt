package com.airp.controller.course.visitor;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.course.CourseCategoryCreateRequest;
import com.airp.model.dto.request.course.CourseCategoryDeleteRequest;
import com.airp.model.dto.request.course.CourseCategoryHomeworkSettingUpdateRequest;
import com.airp.model.dto.request.course.CourseCategoryRenameRequest;
import com.airp.model.dto.response.IdResponse;
import com.airp.model.entity.course.AirpCourseCatalog;
import com.airp.model.entity.course.AirpCourseCatalogHomeworkSetting;
import com.airp.service.biz.course.AirpCourseCatalogHomeworkSettingServiceImpl;
import com.airp.service.biz.course.AirpCourseCatalogServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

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
@RequestMapping("/api/course/visitor/courses/{courseId}/categories")
public class AirpCourseCatalogVisitorController {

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
