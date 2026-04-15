package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.response.evaluate.StudentReviewListResponseVO;
import com.airp.model.dto.response.evaluate.HomeworkOverviewResponseVO;
import com.airp.service.biz.evaluate.AirpHomeworkSubmissionServiceImpl;
import com.airp.service.biz.course.AirpCourseCatalogHomeworkServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

/**
 * AirpCourseHomeWorkController
 *
 * <p>课程作业相关接口</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/11/29
 */
@Api(tags = "课程作业管理")
@RestController
@RequestMapping("/api/course")
public class AirpCourseHomeworkController {

    @Autowired
    private AirpHomeworkSubmissionServiceImpl submissionService;

    @Autowired
    private AirpCourseCatalogHomeworkServiceImpl catalogHomeworkService;

    /**
     * 获取按人批阅列表（原接口，单个作业ID）
     *
     * <p>按分组返回学生批阅列表，列头包含"姓名 / 成绩 / 状态 / 最近提交时间"，并附带统计摘要（全部人数、已提交人数、未提交人数）。</p>
     *
     * @param homeworkId 作业ID
     * @param groupId 分组ID；0或缺省表示课程下全部学生
     * @param submissionStatus 过滤提交状态（1进行中/2已提交/4已超时等）
     * @param reviewStatus 过滤批阅状态（0未批/1批阅中/2已批）
     * @param keyword 姓名/学号模糊匹配
     * @param page 页码，默认1
     * @param size 每页条数，默认20
     * @return 按人批阅列表响应
     */
    @ApiOperation(value = "获取按人批阅列表（单个作业）", notes = "按分组返回学生批阅列表，支持分页、状态过滤和关键词搜索")
    @GetMapping("/courses/{courseId}/homeworks/{homeworkId}/groups/{groupId}/review/by-student")
    public ApiResponse<StudentReviewListResponseVO> getStudentReviewList(
            @ApiParam(value = "课程ID", required = true) @PathVariable Long courseId,
            @ApiParam(value = "作业ID", required = true) @PathVariable Long homeworkId,
            @ApiParam(value = "分组ID，0表示课程下全部学生") @PathVariable Long groupId,
            @ApiParam(value = "目录ID（可选，如果传入则按目录过滤）") @RequestParam(required = false) Long catalogId,
            @ApiParam(value = "提交状态过滤（1进行中/2已提交/4已超时等）") @RequestParam(required = false) Integer submissionStatus,
            @ApiParam(value = "批阅状态过滤（0未批/1批阅中/2已批），可传多个值，如 ?reviewStatus=0&reviewStatus=2") @RequestParam(required = false) List<Integer> reviewStatus,
            @ApiParam(value = "姓名/学号模糊匹配") @RequestParam(required = false) String keyword,
            @ApiParam(value = "页码，默认1") @RequestParam(required = false, defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
            @ApiParam(value = "每页条数，默认20") @RequestParam(required = false, defaultValue = "20") @Min(value = 1, message = "每页大小必须大于0") @Max(value = 100, message = "每页大小不能超过100") Integer size,
            @ApiParam(value = "排序字段：submitTime（默认，按最近提交）、reviewTime（按批阅时间）")
            @RequestParam(required = false, defaultValue = "submitTime") String sortField,
            @ApiParam(value = "排序方向：0=升序，1=降序（默认1）")
            @RequestParam(required = false, defaultValue = "1") Integer sortOrder) {
        try {
            // 将单个 homeworkId 转换为列表
            List<Long> homeworkIds = homeworkId != null ? java.util.Arrays.asList(homeworkId) : null;
            StudentReviewListResponseVO response = submissionService.getStudentReviewList(
                    courseId, homeworkIds, catalogId, groupId, submissionStatus, reviewStatus, keyword, page, size, sortField, sortOrder);
            return ApiResponse.success(response, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取按人批阅列表（新接口，支持多个作业ID）
     *
     * <p>按分组返回学生批阅列表，列头包含"姓名 / 成绩 / 状态 / 最近提交时间"，并附带统计摘要（全部人数、已提交人数、未提交人数）。</p>
     * <p>支持传入多个作业ID进行筛选，空代表全部作业。</p>
     *
     * @param courseId 课程ID
     * @param groupId 分组ID；0或缺省表示课程下全部学生
     * @param homeworkId 作业ID（可选，可传多个值，如 ?homeworkId=1&homeworkId=2，空代表全部作业）
     * @param catalogId 目录ID（可选，如果传入则按目录过滤）
     * @param submissionStatus 过滤提交状态（1进行中/2已提交/4已超时等）
     * @param reviewStatus 过滤批阅状态（0未批/1批阅中/2已批）
     * @param keyword 姓名/学号模糊匹配
     * @param page 页码，默认1
     * @param size 每页条数，默认20
     * @param sortField 排序字段：submitTime（默认，按最近提交）、reviewTime（按批阅时间）
     * @param sortOrder 排序方向：0=升序，1=降序（默认1）
     * @return 按人批阅列表响应
     */
    @ApiOperation(value = "获取按人批阅列表（支持多个作业）", notes = "按分组返回学生批阅列表，支持分页、状态过滤和关键词搜索，支持多个作业ID筛选")
    @GetMapping("/courses/{courseId}/groups/{groupId}/review/by-student")
    public ApiResponse<StudentReviewListResponseVO> getStudentReviewListByMultipleHomework(
            @ApiParam(value = "课程ID", required = true) @PathVariable Long courseId,
            @ApiParam(value = "分组ID，0表示课程下全部学生") @PathVariable Long groupId,
            @ApiParam(value = "作业ID（可选，可传多个值，如 ?homeworkId=1&homeworkId=2，空代表全部作业）") @RequestParam(required = false) List<Long> homeworkId,
            @ApiParam(value = "目录ID（可选，如果传入则按目录过滤）") @RequestParam(required = false) Long catalogId,
            @ApiParam(value = "提交状态过滤（1进行中/2已提交/4已超时等）") @RequestParam(required = false) Integer submissionStatus,
            @ApiParam(value = "批阅状态过滤（0未批/1批阅中/2已批），可传多个值，如 ?reviewStatus=0&reviewStatus=2") @RequestParam(required = false) List<Integer> reviewStatus,
            @ApiParam(value = "姓名/学号模糊匹配") @RequestParam(required = false) String keyword,
            @ApiParam(value = "页码，默认1") @RequestParam(required = false, defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
            @ApiParam(value = "每页条数，默认20") @RequestParam(required = false, defaultValue = "20") @Min(value = 1, message = "每页大小必须大于0") @Max(value = 100, message = "每页大小不能超过100") Integer size,
            @ApiParam(value = "排序字段：submitTime（默认，按最近提交）、reviewTime（按批阅时间）")
            @RequestParam(required = false, defaultValue = "submitTime") String sortField,
            @ApiParam(value = "排序方向：0=升序，1=降序（默认1）")
            @RequestParam(required = false, defaultValue = "1") Integer sortOrder) {
        try {
            StudentReviewListResponseVO response = submissionService.getStudentReviewList(
                    courseId, homeworkId, catalogId, groupId, submissionStatus, reviewStatus, keyword, page, size, sortField, sortOrder);
            return ApiResponse.success(response, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 课程作业概览
     *
     * <p>用于课程作业列表页，一次性返回该课程（及可选分组）下所有作业的当前状态、关联目录、提交概况（含 `submittedCount/totalCount`），并附带"未开始 / 进行中 / 已结束"总览统计。默认不分页，可通过筛选参数控制范围。</p>
     *
     * @param courseId 课程ID
     * @param catalogId 目录ID，筛选某一章节
     * @param groupId 学生分组ID，缺省表示全量
     * @param keyword 作业标题模糊搜索
     * @param status 作业进度过滤：`not_started`、`in_progress`、`ended`
     * @param reviewStatus 批阅状态过滤：0未批、1批阅中、2已批
     * @return 课程作业概览响应
     */
    @ApiOperation(value = "课程作业概览", notes = "用于课程作业列表页，返回该课程下所有作业的当前状态、关联目录、提交概况，并附带统计摘要")
    @GetMapping("/courses/{courseId}/homeworks/overview")
    public ApiResponse<HomeworkOverviewResponseVO> getHomeworkOverview(
            @ApiParam(value = "课程ID", required = true) @PathVariable Long courseId,
            @ApiParam(value = "目录ID，筛选某一章节") @RequestParam(required = false) Long catalogId,
            @ApiParam(value = "学生分组ID，缺省表示全量") @RequestParam(required = false) Long groupId,
            @ApiParam(value = "作业标题模糊搜索") @RequestParam(required = false) String keyword,
            @ApiParam(value = "作业进度过滤：not_started、in_progress、ended") @RequestParam(required = false) String status,
            @ApiParam(value = "批阅状态过滤：0未批、1批阅中、2已批") @RequestParam(required = false) Integer reviewStatus) {
        try {
            HomeworkOverviewResponseVO response = catalogHomeworkService.getHomeworkOverview(
                    courseId, catalogId, groupId, keyword, status, reviewStatus);
            return ApiResponse.success(response, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
}
