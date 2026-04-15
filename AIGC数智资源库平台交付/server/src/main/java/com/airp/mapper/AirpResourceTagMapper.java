package com.airp.mapper;

import com.airp.model.entity.resource.AirpResourceTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 资源标签关联Mapper接口
 * 
 * @author airp
 */
@Mapper
public interface AirpResourceTagMapper {
    
    /**
     * 查询资源标签关联列表（返回 Entity）
     * 
     * @param resourceId 资源ID
     * @return 资源标签关联列表
     */
    List<AirpResourceTag> selectResourceTagsByResourceId(@Param("resourceId") Long resourceId);
    
    /**
     * 查询资源标签关联及其标签信息
     * 返回 Map 包含关联信息和标签信息（tagName, tagColor, description）
     * 
     * @param resourceId 资源ID
     * @return 包含关联和标签信息的 Map 列表
     */
    List<Map<String, Object>> selectResourceTagsWithTagInfo(@Param("resourceId") Long resourceId);
		
		/**
		 * 查询资源标签关联及其标签信息（实体映射）
		 * 
		 * @param resourceId 资源ID
		 * @return 资源标签关联（包含标签实体）的列表
		 */
		List<AirpResourceTag> selectResourceTagsWithTagInfoEntity(@Param("resourceId") Long resourceId);
    
    /**
     * 新增资源标签关联
     * 
     * @param resourceTag 资源标签关联
     * @return 结果
     */
    int insertResourceTag(AirpResourceTag resourceTag);
    
    /**
     * 批量新增资源标签关联
     * 
     * @param resourceTags 资源标签关联列表
     * @return 结果
     */
    int batchInsertResourceTags(@Param("resourceTags") List<AirpResourceTag> resourceTags);
    
    /**
     * 删除资源标签关联
     * 
     * @param relationId 关联ID
     * @return 结果
     */
    int deleteResourceTagByRelationId(@Param("relationId") Long relationId);
    
    /**
     * 批量删除资源标签关联
     * 
     * @param relationIds 关联ID列表
     * @return 结果
     */
    int batchDeleteResourceTagsByRelationIds(@Param("relationIds") List<Long> relationIds);
    
    /**
     * 软删除资源标签关联
     * 
     * @param relationId 关联ID
     * @param updateBy 更新者
     * @return 结果
     */
    int softDeleteResourceTagByRelationId(@Param("relationId") Long relationId, @Param("updateBy") String updateBy);
    
    /**
     * 批量软删除资源标签关联
     * 
     * @param relationIds 关联ID列表
     * @param updateBy 更新者
     * @return 结果
     */
    int batchSoftDeleteResourceTagsByRelationIds(@Param("relationIds") List<Long> relationIds, @Param("updateBy") String updateBy);
    
    /**
     * 检查资源标签关联是否存在
     * 
     * @param resourceId 资源ID
     * @param tagId 标签ID
     * @return 结果
     */
    int existsResourceTagRelation(@Param("resourceId") Long resourceId, @Param("tagId") Long tagId);
    
    /**
     * 检查资源标签关联是否存在（包括软删除的）
     * 
     * @param resourceId 资源ID
     * @param tagId 标签ID
     * @return 结果
     */
    int existsResourceTagRelationAll(@Param("resourceId") Long resourceId, @Param("tagId") Long tagId);
    
    /**
     * 恢复软删除的资源标签关联
     * 
     * @param resourceId 资源ID
     * @param tagId 标签ID
     * @param updateBy 更新者
     * @return 结果
     */
    int restoreResourceTagRelation(@Param("resourceId") Long resourceId, @Param("tagId") Long tagId, @Param("updateBy") String updateBy);
    
    /**
     * 根据资源ID删除所有标签关联（软删除）
     * 
     * @param resourceId 资源ID
     * @param updateBy 更新者
     * @return 结果
     */
    int deleteResourceTagsByResourceId(@Param("resourceId") Long resourceId, @Param("updateBy") String updateBy);
    
    /**
     * 根据资源ID物理删除所有标签关联（包括正常和软删除的）
     * 用于覆盖模式，彻底删除所有记录，然后重新创建
     * 
     * @param resourceId 资源ID
     * @return 影响行数
     */
    int physicalDeleteAllByResourceId(@Param("resourceId") Long resourceId);
    
    /**
     * 根据关联ID获取标签ID
     * 
     * @param relationId 关联ID
     * @return 标签ID
     */
    Long getTagIdByRelationId(@Param("relationId") Long relationId);
}