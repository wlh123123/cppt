package com.airp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.resource.AirpResourceCatalogValue;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资源编目属性值Mapper接口
 * 
 * @author airp
 */
@Mapper
public interface AirpResourceCatalogValueMapper extends BaseMapper<AirpResourceCatalogValue> {

    /**
     * 根据关联ID查询所有属性值
     * 
     * @param relationId 关联ID
     * @return 属性值列表
     */
    List<AirpResourceCatalogValue> selectByRelationId(@Param("relationId") Long relationId);

    /**
     * 根据资源ID查询所有编目属性值（带编目和属性信息）
     * 
     * @param resourceId 资源ID
     * @return 属性值列表（包含编目和属性详细信息）
     */
    List<AirpResourceCatalogValue> selectByResourceIdWithDetails(@Param("resourceId") Long resourceId);

    /**
     * 根据资源ID和编目ID查询属性值
     * 
     * @param resourceId 资源ID
     * @param catalogId 编目ID
     * @return 属性值列表
     */
    List<AirpResourceCatalogValue> selectByResourceIdAndCatalogId(@Param("resourceId") Long resourceId, @Param("catalogId") Long catalogId);

    /**
     * 批量插入属性值
     * 
     * @param values 属性值列表
     */
    void batchInsert(@Param("values") List<AirpResourceCatalogValue> values);

    /**
     * 根据关联ID删除所有属性值
     * 
     * @param relationId 关联ID
     */
    void deleteByRelationId(@Param("relationId") Long relationId);

    /**
     * 根据资源ID删除所有属性值
     * 
     * @param resourceId 资源ID
     */
    void deleteByResourceId(@Param("resourceId") Long resourceId);

    /**
     * 软删除关联的所有属性值
     * 
     * @param relationId 关联ID
     * @param updateBy 更新者
     */
    void softDeleteByRelationId(@Param("relationId") Long relationId, @Param("updateBy") String updateBy);

    /**
     * 更新属性值
     * 
     * @param valueId 属性值ID
     * @param attributeValue 新的属性值
     * @param updateBy 更新者
     */
    void updateAttributeValue(@Param("valueId") Long valueId, @Param("attributeValue") String attributeValue, @Param("updateBy") String updateBy, @Param("updateUser") String updateUser);

    /**
     * 检查属性值是否存在
     * 
     * @param relationId 关联ID
     * @param attributeId 属性ID
     * @return 是否存在
     */
    Boolean existsValue(@Param("relationId") Long relationId, @Param("attributeId") Long attributeId);

    /**
     * 根据编目ID统计使用该编目的资源数量
     * 
     * @param catalogId 编目ID
     * @return 资源数量
     */
    Long countResourcesByCatalogId(@Param("catalogId") Long catalogId);

    /**
     * 根据属性ID查询所有用户设置过的属性值（去重）
     * 
     * @param attributeId 属性ID
     * @return 用户设置过的属性值列表
     */
    List<String> selectDistinctValuesByAttributeId(@Param("attributeId") Long attributeId);

    /**
     * 根据编目ID和属性ID查询所有用户设置过的属性值（去重）
     * 
     * @param catalogId 编目ID
     * @param attributeId 属性ID
     * @return 用户设置过的属性值列表
     */
    List<String> selectDistinctValuesByCatalogIdAndAttributeId(@Param("catalogId") Long catalogId, @Param("attributeId") Long attributeId);
}