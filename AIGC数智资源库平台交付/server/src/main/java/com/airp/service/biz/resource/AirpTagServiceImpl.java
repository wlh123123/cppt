package com.airp.service.biz.resource;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

import java.util.Date;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.mapper.AirpTagMapper;
import com.airp.model.entity.resource.AirpTag;
import com.airp.model.dto.response.resource.TagVO;
import com.airp.model.dto.response.resource.PopularTagVO;
// 去接口化

/**
 * AirpTagServiceImpl
 * 
 * <p>标签服务实现，提供标签的查询、树构建、创建/更新/删除与名称唯一性校验等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2024/01/01
 */
@Service
public class AirpTagServiceImpl 
{
    @Autowired
    private AirpTagMapper airpTagMapper;

    /**
     * 查询标签
     * 
     * @param tagId 标签主键
     * @return 标签
     */
    public AirpTag selectAirpTagByTagId(Long tagId)
    {
        return airpTagMapper.selectAirpTagByTagId(tagId);
    }

    /**
     * 查询标签列表
     * 
     * @param airpTag 标签查询条件
     * @param sortField 排序字段（可选）：resourceCount资源数量、tagName标签名称、sortOrder排序、createTime创建时间
     * @param sortOrder 排序方向（可选，默认0）：0=升序ASC，1=降序DESC
     * @return 标签列表
     */
    public List<AirpTag> selectAirpTagList(AirpTag airpTag, String sortField, Integer sortOrder)
    {
        // 处理排序
        if (sortField != null && !sortField.isEmpty()) {
            String orderBy = buildOrderByClause(sortField, sortOrder);
            com.github.pagehelper.PageHelper.orderBy(orderBy);
        } else {
            // 默认按排序字段和创建时间排序
            com.github.pagehelper.PageHelper.orderBy("t.sort_order ASC, t.create_time DESC");
        }
        
        List<AirpTag> tags = airpTagMapper.selectAirpTagList(airpTag);
        // SQL已关联资源数量，但为了确保数据准确性，仍可调用更新方法（可选）
        // updateResourceCounts(tags);
        return tags;
    }
    
    /**
     * 构建排序子句
     * @param sortField 排序字段（驼峰格式，如：resourceCount, tagName, sortOrder, createTime）
     * @param sortOrder 排序方向（0=升序ASC，1=降序DESC，null=默认升序）
     * @return SQL排序子句
     */
    private String buildOrderByClause(String sortField, Integer sortOrder) {
        if (sortField == null || sortField.isEmpty()) {
            return "";
        }
        
        String direction = (sortOrder != null && sortOrder == 1) ? "DESC" : "ASC";
        
        // 字段映射
        String dbField;
        switch (sortField.toLowerCase()) {
            case "resourcecount":
            case "resource_count":
                dbField = "resource_count";
                break;
            case "tagname":
            case "tag_name":
                dbField = "t.tag_name";
                break;
            case "sortorder":
            case "sort_order":
                dbField = "t.sort_order";
                break;
            case "createtime":
            case "create_time":
                dbField = "t.create_time";
                break;
            case "updatetime":
            case "update_time":
                dbField = "t.update_time";
                break;
            default:
                dbField = "t.sort_order";
        }
        
        return dbField + " " + direction;
    }

    /**
     * 查询热门标签列表。
     *
     * @param limit 返回数量上限
     * @return 热门标签 VO 列表
     */
    public List<PopularTagVO> selectPopularTags(int limit) {
        int queryLimit = limit <= 0 ? 15 : Math.min(limit, 50);
        List<AirpTag> tags = airpTagMapper.selectPopularTags(queryLimit);
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyList();
        }
        List<PopularTagVO> voList = new ArrayList<>(tags.size());
        for (AirpTag tag : tags) {
            PopularTagVO vo = new PopularTagVO();
            BeanUtils.copyProperties(tag, vo);
            VOConverterUtils.convertAuditFields(
                vo,
                tag.getCreateBy(),
                tag.getCreateUser(),
                tag.getCreateTime(),
                tag.getUpdateBy(),
                tag.getUpdateUser(),
                tag.getUpdateTime()
            );
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 查询标签树形结构
     * 
     * @param airpTag 标签
     * @return 标签VO树形结构
     */
    public List<TagVO> selectAirpTagTree(AirpTag airpTag)
    {
        List<AirpTag> tags = airpTagMapper.selectAirpTagTree(airpTag);
        // 更新资源数量
        updateResourceCounts(tags);
        List<AirpTag> tree = buildTagTree(tags);
        // 转换为 VO
        return convertToTagVOList(tree);
    }
    
    /**
     * 将 AirpTag 列表转换为 TagVO 列表（递归处理树形结构）
     *
     * @param tags 标签实体列表
     * @return 标签VO列表
     */
    private List<TagVO> convertToTagVOList(List<AirpTag> tags) {
        if (tags == null || tags.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<TagVO> voList = new ArrayList<>();
        for (AirpTag tag : tags) {
            TagVO vo = convertToTagVO(tag);
            // 递归处理子节点
            if (tag.getChild() != null && !tag.getChild().isEmpty()) {
                vo.setChild(convertToTagVOList(tag.getChild()));
            }
            voList.add(vo);
        }
        return voList;
    }
    
    /**
     * 将 AirpTag 实体转换为 TagVO
     *
     * @param tag 标签实体
     * @return 标签VO
     */
    private TagVO convertToTagVO(AirpTag tag) {
        if (tag == null) {
            return null;
        }
        
        TagVO vo = new TagVO();
        BeanUtils.copyProperties(tag, vo);
        
        // 使用工具类转换审计字段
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
    }

    /**
     * 新增标签
     * 
     * @param airpTag 标签
     * @return 结果
     */
    public int insertAirpTag(AirpTag airpTag)
    {
        // 填充创建者：ID与用户名
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = null;
        try {
            currentUserName = SecurityUtils.getUsername();
        } catch (Exception ignored) {}
        Date currentTime = new Date();
        
        if (currentUserId != null) {
            airpTag.setCreateBy(String.valueOf(currentUserId));
            // 修改人默认与创建人一致
            airpTag.setUpdateBy(String.valueOf(currentUserId));
        }
        if (currentUserName != null && !currentUserName.isEmpty()) {
            airpTag.setCreateUser(currentUserName);
            // 修改用户名默认与创建用户名一致
            airpTag.setUpdateUser(currentUserName);
        }
        airpTag.setCreateTime(currentTime);
        // 修改时间默认与创建时间一致
        airpTag.setUpdateTime(currentTime);
        return airpTagMapper.insertAirpTag(airpTag);
    }

    /**
     * 修改标签
     * 
     * @param airpTag 标签
     * @return 结果
     */
    public int updateAirpTag(AirpTag airpTag)
    {
        // 填充更新者：ID与用户名
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = null;
        try {
            currentUserName = SecurityUtils.getUsername();
        } catch (Exception ignored) {}
        if (currentUserId != null) {
            airpTag.setUpdateBy(String.valueOf(currentUserId));
        }
        if (currentUserName != null && !currentUserName.isEmpty()) {
            airpTag.setUpdateUser(currentUserName);
        }
        airpTag.setUpdateTime(new Date());
        return airpTagMapper.updateAirpTag(airpTag);
    }

    /**
     * 批量删除标签
     *
     * <p>如果某个标签还有子标签，会一并级联删除其所有子标签（多级）。</p>
     *
     * @param tagIds 需要删除的标签主键
     * @return 结果
     */
    public int deleteAirpTagByTagIds(Long[] tagIds)
    {
        if (tagIds == null || tagIds.length == 0) {
            return 0;
        }

        // 1. 查询所有标签（包括已删除与未删除），用于在内存中构建父子关系
        List<AirpTag> allTags = airpTagMapper.selectAirpTagList(new AirpTag());
        if (allTags == null || allTags.isEmpty()) {
            // 没有数据，直接返回
            return 0;
        }

        // 2. 递归收集：待删除的标签 + 其所有子标签 ID
        List<Long> needDeleteIdList = new ArrayList<>();
        for (Long tagId : tagIds) {
            collectTagAndChildrenIds(allTags, tagId, needDeleteIdList);
        }

        if (needDeleteIdList.isEmpty()) {
            return 0;
        }

        // 3. 去重后统一更新 del_flag（软删除）
        Long[] cascadeIds = needDeleteIdList.stream()
                .distinct()
                .toArray(Long[]::new);

        return airpTagMapper.deleteAirpTagByTagIds(cascadeIds);
    }

    /**
     * 删除单个标签
     *
     * <p>如果该标签存在子标签，同样会级联删除所有子标签。</p>
     *
     * @param tagId 标签主键
     * @return 结果
     */
    public int deleteAirpTagByTagId(Long tagId)
    {
        if (tagId == null) {
            return 0;
        }
        return deleteAirpTagByTagIds(new Long[]{tagId});
    }

    /**
     * 检查标签名称是否唯一
     * 
     * @param airpTag 标签
     * @return 结果
     */
    public boolean checkTagNameUnique(AirpTag airpTag)
    {
        Long tagId = airpTag.getTagId() == null ? -1L : airpTag.getTagId();
        Long parentId = airpTag.getParentId() == null ? 0L : airpTag.getParentId();
        AirpTag info = airpTagMapper.selectAirpTagByTagId(tagId);
        if (info != null && info.getTagId().longValue() != tagId.longValue())
        {
            return false;
        }
        return airpTagMapper.checkTagNameUnique(airpTag.getTagName(), parentId, tagId) == 0;
    }

    /**
     * 构建标签树形结构
     * 
     * @param tags 标签列表
     * @return 树形结构
     */
    public List<AirpTag> buildTagTree(List<AirpTag> tags)
    {
        List<AirpTag> returnList = new ArrayList<AirpTag>();
        List<Long> tempList = tags.stream().map(AirpTag::getTagId).collect(Collectors.toList());
        
        for (AirpTag tag : tags)
        {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(tag.getParentId()))
            {
                recursionFn(tags, tag);
                returnList.add(tag);
            }
        }
        
        if (returnList.isEmpty())
        {
            returnList = tags;
        }
        return returnList;
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<AirpTag> list, AirpTag t)
    {
        // 得到子节点列表
        List<AirpTag> childList = getChildList(list, t);
        t.setChild(childList);
        for (AirpTag tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<AirpTag> getChildList(List<AirpTag> list, AirpTag t)
    {
        List<AirpTag> tlist = new ArrayList<AirpTag>();
        for (AirpTag n : list)
        {
            if (n.getParentId() != null && n.getParentId().longValue() == t.getTagId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<AirpTag> list, AirpTag t)
    {
        return getChildList(list, t).size() > 0;
    }

    /**
     * 在内存中递归收集某个标签及其所有子标签的ID
     *
     * @param allTags   所有标签列表
     * @param tagId     起始标签ID
     * @param collector 收集结果的列表
     */
    private void collectTagAndChildrenIds(List<AirpTag> allTags, Long tagId, List<Long> collector) {
        if (tagId == null) {
            return;
        }
        // 避免重复处理
        if (collector.contains(tagId)) {
            return;
        }
        collector.add(tagId);

        for (AirpTag tag : allTags) {
            if (tag.getParentId() != null && tagId.longValue() == tag.getParentId().longValue()) {
                collectTagAndChildrenIds(allTags, tag.getTagId(), collector);
            }
        }
    }

    /**
     * 更新资源数量（模拟数据，实际应该查询关联表）
     */
    private void updateResourceCounts(List<AirpTag> tags)
    {
        for (AirpTag tag : tags)
        {
            // 更新标签的实际资源关联数量
            airpTagMapper.updateResourceCount(tag.getTagId());
        }
    }
}