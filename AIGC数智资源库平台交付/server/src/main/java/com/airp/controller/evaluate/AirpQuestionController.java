package com.airp.controller.evaluate;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.evaluate.QuestionCreateRequest;
import com.airp.model.dto.request.evaluate.QuestionUpdateRequest;
import com.airp.model.dto.request.evaluate.QuestionDeleteRequest;
import com.airp.model.dto.request.evaluate.QuestionRandomRequest;
import com.airp.model.dto.request.evaluate.QuestionStatisticsRequest;
import com.airp.model.dto.request.evaluate.QuestionCopyRequest;
import com.airp.model.dto.response.IdResponse;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.evaluate.QuestionDetailVO;
import com.airp.model.dto.response.evaluate.QuestionRandomVO;
import com.airp.model.dto.response.evaluate.QuestionReferenceVO;
import com.airp.model.dto.response.evaluate.QuestionStatisticsVO;
import com.airp.model.dto.response.evaluate.OperationResultVO;
import com.airp.service.biz.evaluate.AirpQuestionServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * AirpQuestionController
 *
 * <p>题目管理：获取题目列表、创建题目、更新题目、获取题目详情、获取题目引用详情、批量删除题目、获取各题型数量、根据条件抽题等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Api(tags = "题目管理")
@RestController
@RequestMapping("/api/evaluate/questions")
public class AirpQuestionController {

    @Autowired
    private AirpQuestionServiceImpl questionService;

    /**
     * 获取题目列表（分页）
     * 
     * <p><b>筛选功能：</b></p>
     * <ul>
     *   <li>按题型筛选：questionType=judge,single_choice（支持多个题型，逗号分隔）</li>
     *   <li>按难度筛选：difficulty=1,2,3（支持多个难度，逗号分隔）</li>
     * </ul>
     * 
     * <p><b>排序功能：</b></p>
     * <ul>
     *   <li>按引用数量排序：sortField=referenceCount&sortOrder=1（降序）</li>
     *   <li>按最近修改时间排序：sortField=updateTime&sortOrder=1（降序）</li>
     *   <li>其他排序字段：createTime创建时间、questionTitle题目名称、totalScore总分、difficulty难度</li>
     * </ul>
     * 
     * <p><b>排序示例：</b></p>
     * <ul>
     *   <li>按引用数量降序：sortField=referenceCount&sortOrder=1</li>
     *   <li>按最近修改时间降序：sortField=updateTime&sortOrder=1</li>
     *   <li>按创建时间升序：sortField=createTime&sortOrder=0</li>
     * </ul>
     *
     * @param categoryId 分组ID
     * @param child 是否包含子分组，默认true。true=递归查询当前分组及其所有子分组的题目，false=只查询当前分组的题目
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param keyword 关键词
     * @param questionType 题型数组（支持多个：judge判断题、single_choice单选题、multiple_choice多选题、fill填空题、essay问答题、material材料题）
     * @param difficulty 难度数组（支持多个：1简单、2中等、3困难）
     * @param sortField 排序字段（referenceCount引用数量、updateTime最近修改时间、createTime创建时间、questionTitle题目名称、totalScore总分、difficulty难度）
     * @param sortOrder 排序方向：0=升序ASC，1=降序DESC
     * @return 分页题目列表
     */
    @ApiOperation(value = "获取题目列表（分页）", notes = "支持按题型和难度筛选，支持按引用数量、最近修改时间等字段排序")
    @GetMapping
    public ApiResponse<PageResult<QuestionDetailVO>> list(
            @ApiParam("分组ID") @RequestParam(required = false) Long categoryId,
            @ApiParam("是否包含子分组，默认true") @RequestParam(defaultValue = "true") Boolean child,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("关键词") @RequestParam(required = false) String keyword,
            @ApiParam("题型数组") @RequestParam(required = false) String[] questionType,
            @ApiParam("难度数组") @RequestParam(required = false) Integer[] difficulty,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
        try {
            PageResult<QuestionDetailVO> result = questionService.list(categoryId, child, page, size, keyword, questionType, difficulty, sortField, sortOrder);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取题目列表失败：" + e.getMessage());
        }
    }

    /**
     * 创建题目
     *
     * @param request 题目创建请求
     * @return 题目ID
     */
    @ApiOperation("创建题目")
    @PostMapping
    public ApiResponse<IdResponse> create(@RequestBody @Valid QuestionCreateRequest request) {
        try {
            Long questionId = questionService.add(request);
            return ApiResponse.success(new IdResponse(questionId));
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建题目失败：" + e.getMessage());
        }
    }

    /**
     * 更新题目(不支持改题型)
     *
     * @param questionId 题目ID
     * @param request 题目更新请求
     * @return 操作结果
     */
    @ApiOperation("更新题目(不支持改题型)")
    @PutMapping("/{questionId}")
    public ApiResponse<Void> update(
            @ApiParam("题目ID") @PathVariable Long questionId,
            @RequestBody @Valid QuestionUpdateRequest request) {
        try {
            questionService.edit(questionId, request);
            return ApiResponse.success(null, "更新题目成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新题目失败：" + e.getMessage());
        }
    }

    /**
     * 获取题目详情
     *
     * @param questionId 题目ID
     * @return 题目详情
     */
    @ApiOperation("获取题目详情")
    @GetMapping("/{questionId}")
    public ApiResponse<QuestionDetailVO> getInfo(@ApiParam("题目ID") @PathVariable Long questionId) {
        try {
            QuestionDetailVO result = questionService.getInfo(questionId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取题目详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取题目引用详情
     *
     * @param questionId 题目ID
     * @return 引用该题目的作业列表
     */
    @ApiOperation("获取题目引用详情")
    @GetMapping("/{questionId}/references")
    public ApiResponse<List<QuestionReferenceVO>> getReferences(@ApiParam("题目ID") @PathVariable Long questionId) {
        try {
            List<QuestionReferenceVO> result = questionService.getReferences(questionId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取引用详情失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除题目
     *
     * @param request 删除请求体，包含题目ID数组
     * @return 操作结果
     */
    @ApiOperation("批量删除题目")
    @DeleteMapping
    public ApiResponse<Void> batchDelete(@RequestBody @Valid QuestionDeleteRequest request) {
        try {
            questionService.removeBatch(request.getQuestionIds());
            return ApiResponse.success(null, "批量删除题目成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量删除题目失败：" + e.getMessage());
        }
    }

    /**
     * 批量移动/复制题目到分组
     *
     * @param request 移动/复制请求体，包含题目ID数组、目标分组ID和操作类型
     * @return 操作结果
     */
    @ApiOperation("批量移动/复制题目到分组")
    @PostMapping("/copy")
    public ApiResponse<OperationResultVO> copy(@RequestBody @Valid QuestionCopyRequest request) {
        try {
            // 默认操作类型为 copy
            String action = request.getAction();
            if (action == null || action.isEmpty()) {
                action = "copy";
            }

            int successCount = questionService.copyOrMove(request.getQuestionIds(), request.getTargetCategoryId(), action);
            OperationResultVO result = new OperationResultVO(successCount);
            
            String message = "move".equals(action) ? "题目移动成功" : "题目复制成功";
            return ApiResponse.success(result, message);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "操作失败：" + e.getMessage());
        }
    }

    /**
     * 根据分组获取各题型数量
     *
     * @param request 分组ID数组
     * @return 各题型数量统计
     */
    @ApiOperation("根据分组获取各题型数量")
    @PostMapping("/statistics")
    public ApiResponse<QuestionStatisticsVO> getStatistics(@RequestBody @Valid QuestionStatisticsRequest request) {
        try {
            QuestionStatisticsVO result = questionService.getStatistics(request.getCategoryIds());
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取题型数量失败：" + e.getMessage());
        }
    }

    /**
     * 根据条件抽题
     *
     * @param request 抽题请求
     * @return 题目详情列表
     */
    @ApiOperation("根据条件抽题")
    @PostMapping("/random")
    public ApiResponse<List<QuestionRandomVO>> random(@RequestBody @Valid QuestionRandomRequest request) {
        try {
            List<QuestionRandomVO> result = questionService.random(request);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "抽题失败：" + e.getMessage());
        }
    }
}

