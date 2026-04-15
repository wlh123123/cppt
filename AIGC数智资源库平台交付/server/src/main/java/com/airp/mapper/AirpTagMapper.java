package com.airp.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.airp.model.entity.resource.AirpTag;

/**
 * 标签Mapper接口
 * 
 * @author airp
 * @date 2024-01-01
 */
public interface AirpTagMapper 
{
    /**
     * 查询标签
     * 
     * @param tagId 标签主键
     * @return 标签
     */
    public AirpTag selectAirpTagByTagId(Long tagId);

    /**
     * 查询标签列表
     * 
     * @param airpTag 标签
     * @return 标签集合
     */
    public List<AirpTag> selectAirpTagList(AirpTag airpTag);

    /**
     * 查询标签树形结构
     * 
     * @param airpTag 标签
     * @return 标签集合
     */
    public List<AirpTag> selectAirpTagTree(AirpTag airpTag);

    /**
     * 新增标签
     * 
     * @param airpTag 标签
     * @return 结果
     */
    public int insertAirpTag(AirpTag airpTag);

    /**
     * 修改标签
     * 
     * @param airpTag 标签
     * @return 结果
     */
    public int updateAirpTag(AirpTag airpTag);

    /**
     * 删除标签
     * 
     * @param tagId 标签主键
     * @return 结果
     */
    public int deleteAirpTagByTagId(Long tagId);

    /**
     * 批量删除标签
     * 
     * @param tagIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAirpTagByTagIds(Long[] tagIds);

    /**
     * 检查标签名称是否唯一
     * 
     * @param tagName 标签名称
     * @param parentId 父级ID
     * @param tagId 标签ID
     * @return 结果
     */
    public int checkTagNameUnique(@Param("tagName") String tagName, @Param("parentId") Long parentId, @Param("tagId") Long tagId);

    /**
     * 查询子标签数量
     * 
     * @param parentId 父级ID
     * @return 子标签数量
     */
    public int selectChildrenCount(Long parentId);

    /**
     * 更新标签关联资源数量
     * 
     * @param tagId 标签ID
     * @return 结果
     */
    public int updateResourceCount(Long tagId);

    /**
     * 查询热门标签（按引用数量倒序）
     *
     * @param limit 限制条数
     * @return 热门标签列表
     */
    List<AirpTag> selectPopularTags(@Param("limit") int limit);
}