package com.airp.controller.resource;

import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.entity.resource.AirpTag;
import com.airp.common.utils.VOConverterUtils;
import com.airp.model.dto.response.resource.TagListItemVO;
import com.airp.model.dto.response.resource.TagVO;
import com.airp.model.dto.response.resource.PopularTagVO;
import com.airp.service.biz.resource.AirpTagServiceImpl;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

import javax.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

/**
 * AirpTagController
 * 
 * <p>标签管理：标签的增删改查、树形与导出、名称唯一性校验。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "标签管理")
@RestController
@RequestMapping("/api/resource/tag")
@Validated
public class AirpTagController
{
    @Autowired
    private AirpTagServiceImpl airpTagService;

    /**
     * 查询标签列表。
     * 
     * <p><b>排序字段说明：</b></p>
     * <ul>
     *   <li>resourceCount - 关联资源数量</li>
     *   <li>tagName - 标签名称</li>
     *   <li>sortOrder - 排序字段</li>
     *   <li>createTime - 创建时间</li>
     *   <li>updateTime - 更新时间</li>
     * </ul>
     * 
     * <p><b>排序示例：</b></p>
     * <ul>
     *   <li>按资源数量降序：sortField=resourceCount&sortOrder=1</li>
     *   <li>按标签名称升序：sortField=tagName&sortOrder=0</li>
     * </ul>
     * 
     * @param airpTag 查询条件
     * @param sortField 排序字段
     * @param sortOrder 排序方向（0=升序，1=降序）
     * @return 标签列表
     */
    @ApiOperation(value = "查询标签列表", notes = "支持排序。排序字段：resourceCount资源数量、tagName标签名称、sortOrder排序、createTime创建时间")
    @GetMapping("/list")
    public ApiResponse<List<TagListItemVO>> list(
            AirpTag airpTag,
            @ApiParam("排序字段") @RequestParam(required = false) @javax.validation.constraints.Size(max = 50, message = "排序字段长度不能超过50个字符") String sortField,
            @ApiParam("排序方向") @RequestParam(required = false) Integer sortOrder)
    {
        try {
            List<AirpTag> list = airpTagService.selectAirpTagList(airpTag, sortField, sortOrder);
            List<TagListItemVO> voList = list.stream().map(tag -> {
                TagListItemVO vo = new TagListItemVO();
                // 简单字段复制
                vo.setTagId(tag.getTagId());
                vo.setTagName(tag.getTagName());
                vo.setParentId(tag.getParentId());
                vo.setDescription(tag.getDescription());
                vo.setResourceCount(tag.getResourceCount());
                vo.setTagColor(tag.getTagColor());
                vo.setSortOrder(tag.getSortOrder());
                vo.setStatus(tag.getStatus());
                vo.setDelFlag(tag.getDelFlag());
                vo.setParentName(tag.getParentName());

                // 审计字段转换：createBy/updateBy、时间
                VOConverterUtils.convertAuditFields(
                    vo,
                    tag.getCreateBy(),
                    tag.getCreateUser(),
                    tag.getCreateTime(),
                    tag.getUpdateBy(),
                    tag.getUpdateUser(),
                    tag.getUpdateTime()
                );
                return vo;
            }).collect(Collectors.toList());
            return ApiResponse.success(voList, "查询标签列表成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询标签列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门标签。
     *
     * @param limit 返回数量（可选，默认15，最大50）
     * @return 热门标签列表
     */
    @ApiOperation("获取热门标签")
    @GetMapping("/popular")
    public ApiResponse<List<PopularTagVO>> popularTags(@ApiParam("返回数量") Integer limit) {
        try {
            List<PopularTagVO> list = airpTagService.selectPopularTags(limit == null ? 15 : limit);
            return ApiResponse.success(list, "获取热门标签成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取热门标签失败：" + e.getMessage());
        }
    }

    /**
     * 查询标签树形结构。
     * @param airpTag 查询条件
     * @return 树形标签列表
     */
    @ApiOperation("查询标签树形结构")
    @GetMapping("/tree")
    public ApiResponse<List<TagVO>> tree(AirpTag airpTag)
    {
        try {
            List<TagVO> list = airpTagService.selectAirpTagTree(airpTag);
            return ApiResponse.success(list, "查询标签树形结构成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询标签树形结构失败：" + e.getMessage());
        }
    }

    /**
     * 获取标签详细信息。
     * @param tagId 标签ID
     * @return 标签详情
     */
    @ApiOperation("获取标签详细信息")
    @GetMapping(value = "/{tagId}")
    public ApiResponse<AirpTag> getInfo(@ApiParam("标签ID") @PathVariable("tagId") @NotNull(message = "标签ID不能为空") Long tagId)
    {
        try {
            AirpTag airpTag = airpTagService.selectAirpTagByTagId(tagId);
            if (airpTag == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "标签不存在");
            }
            return ApiResponse.success(airpTag, "获取标签详细信息成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取标签详细信息失败：" + e.getMessage());
        }
    }

    /**
     * 新增标签。
     * @param airpTag 标签实体
     * @return 操作结果
     */
    @ApiOperation("新增标签")
    @PostMapping
    public ApiResponse<Void> add(@RequestBody AirpTag airpTag)
    {
        try {
            if (!airpTagService.checkTagNameUnique(airpTag)) {
                return ApiResponse.error(ResponseCode.VALIDATION_ERROR, "新增标签'" + airpTag.getTagName() + "'失败，标签名称已存在");
            }
            // Service层会自动从SecurityUtils获取当前用户信息并设置
            int result = airpTagService.insertAirpTag(airpTag);
            return result > 0 ? ApiResponse.success("新增标签成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增标签失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增标签失败：" + e.getMessage());
        }
    }

    /**
     * 修改标签。
     * @param airpTag 标签实体
     * @return 操作结果
     */
    @ApiOperation("修改标签")
    @PutMapping
    public ApiResponse<Void> edit(@RequestBody AirpTag airpTag)
    {
        try {
            if (!airpTagService.checkTagNameUnique(airpTag)) {
                return ApiResponse.error(ResponseCode.VALIDATION_ERROR, "修改标签'" + airpTag.getTagName() + "'失败，标签名称已存在");
            }
            // Service层会自动从SecurityUtils获取当前用户信息并设置
            int result = airpTagService.updateAirpTag(airpTag);
            return result > 0 ? ApiResponse.success("修改标签成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改标签失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改标签失败：" + e.getMessage());
        }
    }

    /**
     * 删除标签。
     * @param tagIds 标签ID数组
     * @return 操作结果
     */
    @ApiOperation("删除标签")
    @DeleteMapping("/{tagIds}")
    public ApiResponse<Void> remove(@ApiParam("标签ID数组") @PathVariable @NotNull(message = "标签ID不能为空") Long[] tagIds)
    {
        try {
            int result = airpTagService.deleteAirpTagByTagIds(tagIds);
            return result > 0 ? ApiResponse.success("删除标签成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除标签失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除标签失败：" + e.getMessage());
        }
    }

    /**
     * 检查标签名称是否唯一。
     * @param airpTag 标签实体
     * @return 名称是否唯一
     */
    @ApiOperation("检查标签名称是否唯一")
    @PostMapping("/checkTagNameUnique")
    public ApiResponse<Boolean> checkTagNameUnique(@RequestBody AirpTag airpTag)
    {
        try {
            boolean isUnique = airpTagService.checkTagNameUnique(airpTag);
            return ApiResponse.success(isUnique, "检查标签名称唯一性成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "检查标签名称唯一性失败：" + e.getMessage());
        }
    }
}