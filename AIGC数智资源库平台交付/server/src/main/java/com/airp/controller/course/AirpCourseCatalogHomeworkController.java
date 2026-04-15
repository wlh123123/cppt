package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.service.biz.course.AirpCourseCatalogHomeworkServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.airp.model.dto.response.course.CourseCategoryHomeworkVO;
import com.airp.model.dto.response.PageResult;
import com.airp.common.utils.PageUtils;
import com.airp.model.dto.request.course.CourseCategoryHomeworkAddRequest;
import com.airp.model.dto.request.course.CourseCategoryHomeworkDeleteRequest;
import com.airp.model.dto.request.course.CourseCategoryHomeworkUpdateRequest;
import com.airp.model.dto.request.course.CourseCategoryHomeworkSortRequest;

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
@RequestMapping("/api/course/courses/{courseId}/categories/{categoryId}/homeworks")
public class AirpCourseCatalogHomeworkController {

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
                            false  // 课程端接口：不按当前学生过滤，返回该目录下全部作业
                    ),
                    (row) -> homeworkService.convertToVO(row)
            );
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 批量添加作业到目录
     */
    @ApiOperation("批量添加作业到目录")
    @PostMapping
    public ApiResponse<Void> add(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryHomeworkAddRequest request) {
        try {
            List<Long> homeworkIds = request.getHomeworkIds();
            if (homeworkIds == null || homeworkIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "作业ID列表不能为空");
            }

            boolean success = homeworkService.addHomeworks(categoryId, homeworkIds);
            if (success) {
                return ApiResponse.success(null, "添加作业成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "添加作业失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "添加失败：" + e.getMessage());
        }
    }

    /**
     * 修改目录作业设置
     * 
     * <p>支持修改：</p>
     * <ul>
     *   <li>是否必学（isRequired）：0-否，1-是</li>
     *   <li>关联知识点（knowledgePoint）：字符串数组，空数组表示清空知识点</li>
     *   <li>学生分组（groupIds）：分组ID数组，空数组表示清空分组</li>
     * </ul>
     * <p>至少需要提供一个要修改的字段</p>
     */
    @ApiOperation("修改目录作业设置")
    @PutMapping("/{homeworkId}")
    public ApiResponse<Void> update(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @ApiParam("作业ID") @PathVariable Long homeworkId,
            @RequestBody CourseCategoryHomeworkUpdateRequest request) {
        try {
            Integer isRequired = request.getIsRequired();
            List<String> knowledgePoint = request.getKnowledgePoint();
            List<Long> groupIds = request.getGroupIds();

            // 验证：至少需要提供一个要修改的字段
            if (isRequired == null && knowledgePoint == null && groupIds == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "至少需要提供一个要修改的字段（isRequired、knowledgePoint 或 groupIds）");
            }

            boolean success = homeworkService.updateHomeworkSetting(categoryId, homeworkId, isRequired, knowledgePoint, groupIds);
            if (success) {
                return ApiResponse.success(null, "修改作业设置成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改作业设置失败，作业不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改失败：" + e.getMessage());
        }
    }

    /**
     * 删除目录下的作业
     */
    @ApiOperation("删除目录下的作业")
    @DeleteMapping
    public ApiResponse<Void> remove(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryHomeworkDeleteRequest request) {
        try {
            List<Long> homeworkIds = request.getHomeworkIds();
            if (homeworkIds == null || homeworkIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "作业ID列表不能为空");
            }

            boolean success = homeworkService.removeHomeworks(categoryId, homeworkIds);
            if (success) {
                return ApiResponse.success(null, "删除作业成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除作业失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败：" + e.getMessage());
        }
    }

    /**
     * 更新目录作业排序
     * 
     * <p>根据传入的关联ID列表顺序，更新作业的排序值。</p>
     * <p>关联ID列表的顺序即为新的排序顺序（索引0对应sort_order=0，索引1对应sort_order=1，以此类推）。</p>
     */
    @ApiOperation("更新目录作业排序")
    @PutMapping("/sort")
    public ApiResponse<Void> sort(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryHomeworkSortRequest request) {
        try {
            List<Long> relationIds = request.getRelationIds();
            if (relationIds == null || relationIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "关联ID列表不能为空");
            }

            boolean success = homeworkService.updateSortOrder(categoryId, relationIds);
            if (success) {
                return ApiResponse.success(null, "排序更新成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "排序更新失败，请检查关联ID是否都属于该目录");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "排序更新失败：" + e.getMessage());
        }
    }
}
