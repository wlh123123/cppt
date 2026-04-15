package com.airp.controller.evaluate;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.evaluate.HomeworkCreateRequest;
import com.airp.model.dto.request.evaluate.HomeworkDeleteRequest;
import com.airp.model.dto.request.evaluate.HomeworkUpdateRequest;
import com.airp.model.dto.request.evaluate.HomeworkCopyRequest;
import com.airp.model.dto.response.IdResponse;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.evaluate.HomeworkDetailVO;
import com.airp.model.dto.response.evaluate.HomeworkListItemVO;
import com.airp.model.dto.response.evaluate.OperationResultVO;
import com.airp.service.biz.evaluate.AirpHomeworkServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * AirpHomeworkController
 *
 * <p>作业管理：查询作业列表、获取作业详情、新增作业、修改作业、批量删除作业等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Api(tags = "作业管理")
@RestController
@RequestMapping("/api/evaluate/homeworks")
public class AirpHomeworkController {

    @Autowired
    private AirpHomeworkServiceImpl homeworkService;

    /**
     * 查询作业列表（分页）
     * 
     * <p><b>排序功能：</b></p>
     * <ul>
     *   <li>按题目数量排序：sortField=questionCount&sortOrder=1（降序）</li>
     *   <li>按总分排序：sortField=totalScore&sortOrder=1（降序）</li>
     *   <li>按引用数量排序：sortField=referenceCount&sortOrder=1（降序）</li>
     *   <li>按最近修改时间排序：sortField=updateTime&sortOrder=1（降序）</li>
     *   <li>其他排序字段：createTime创建时间、homeworkTitle作业名称、status状态</li>
     * </ul>
     * 
     * <p><b>排序示例：</b></p>
     * <ul>
     *   <li>按题目数量降序：sortField=questionCount&sortOrder=1</li>
     *   <li>按总分降序：sortField=totalScore&sortOrder=1</li>
     *   <li>按引用数量降序：sortField=referenceCount&sortOrder=1</li>
     *   <li>按最近修改时间降序：sortField=updateTime&sortOrder=1</li>
     * </ul>
     *
     * @param categoryId 分组ID
     * @param child 是否包含子分组，默认true。true=递归查询当前分组及其所有子分组的作业，false=只查询当前分组的作业
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param keyword 关键词
     * @param sortField 排序字段（questionCount题目数量、totalScore总分、referenceCount引用数量、updateTime最近修改时间、createTime创建时间、homeworkTitle作业名称、status状态）
     * @param sortOrder 排序方向：0=升序ASC，1=降序DESC
     * @return 分页作业列表
     */
    @ApiOperation(value = "查询作业列表（分页）", notes = "支持按题目数量、总分、引用数量、最近修改时间等字段排序")
    @GetMapping
    public ApiResponse<PageResult<HomeworkListItemVO>> list(
            @ApiParam("分组ID") @RequestParam(required = false) Long categoryId,
            @ApiParam("是否包含子分组，默认true") @RequestParam(defaultValue = "true") Boolean child,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "20") Integer size,
            @ApiParam("关键词") @RequestParam(required = false) String keyword,
            @ApiParam("排序字段") @RequestParam(required = false) String sortField,
            @ApiParam("排序方向：0=升序，1=降序") @RequestParam(required = false) Integer sortOrder) {
        try {
            PageResult<HomeworkListItemVO> result = homeworkService.list(categoryId, child, page, size, keyword, sortField, sortOrder);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取作业详情
     *
     * @param homeworkId 作业ID
     * @return 作业详情
     */
    @ApiOperation("获取作业详情")
    @GetMapping("/{homeworkId}")
    public ApiResponse<HomeworkDetailVO> getInfo(@ApiParam("作业ID") @PathVariable Long homeworkId) {
        try {
            HomeworkDetailVO result = homeworkService.getInfo(homeworkId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取作业详情失败：" + e.getMessage());
        }
    }

    /**
     * 获取作业引用详情
     *
     * @param homeworkId 作业ID
     * @return 引用作业的课程列表
     */
    @ApiOperation("获取作业引用详情")
    @GetMapping("/{homeworkId}/references")
    public ApiResponse<?> getReferences(@ApiParam("作业ID") @PathVariable Long homeworkId) {
        try {
            Object result = homeworkService.getReferences(homeworkId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取引用详情失败：" + e.getMessage());
        }
    }

    /**
     * 新增作业
     *
     * @param request 作业创建请求
     * @return 作业ID
     */
    @ApiOperation("新增作业")
    @PostMapping
    public ApiResponse<IdResponse> add(@RequestBody @Valid HomeworkCreateRequest request) {
        try {
            Long homeworkId = homeworkService.add(request);
            return ApiResponse.success(new IdResponse(homeworkId));
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增作业失败：" + e.getMessage());
        }
    }

    /**
     * 修改作业
     *
     * @param homeworkId 作业ID
     * @param request 作业更新请求
     * @return 操作结果
     */
    @ApiOperation("修改作业")
    @PutMapping("/{homeworkId}")
    public ApiResponse<Void> edit(
            @ApiParam("作业ID") @PathVariable Long homeworkId,
            @RequestBody @Valid HomeworkUpdateRequest request) {
        try {
            homeworkService.edit(homeworkId, request);
            return ApiResponse.success(null, "修改作业成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改作业失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除作业
     *
     * @param request 删除请求体，包含作业ID数组
     * @return 操作结果
     */
    @ApiOperation("批量删除作业")
    @DeleteMapping
    public ApiResponse<Void> remove(@RequestBody @Valid HomeworkDeleteRequest request) {
        try {
            homeworkService.removeBatch(request.getHomeworkIds());
            return ApiResponse.success(null, "批量删除作业成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量删除作业失败：" + e.getMessage());
        }
    }

    /**
     * 批量移动/复制作业到分组
     *
     * @param request 移动/复制请求体，包含作业ID数组、目标分组ID和操作类型
     * @return 操作结果
     */
    @ApiOperation("批量移动/复制作业到分组")
    @PostMapping("/copy")
    public ApiResponse<OperationResultVO> copy(@RequestBody @Valid HomeworkCopyRequest request) {
        try {
            // 默认操作类型为 copy
            String action = request.getAction();
            if (action == null || action.isEmpty()) {
                action = "copy";
            }

            int successCount = homeworkService.copyOrMove(request.getHomeworkIds(), request.getTargetCategoryId(), action);
            OperationResultVO result = new OperationResultVO(successCount);
            
            String message = "move".equals(action) ? "作业移动成功" : "作业复制成功";
            return ApiResponse.success(result, message);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "操作失败：" + e.getMessage());
        }
    }
}

