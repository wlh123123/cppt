package com.airp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.resource.AirpResourceCatalog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资源编目关联Mapper接口
 * 
 * @author airp
 */
@Mapper
public interface AirpResourceCatalogMapper extends BaseMapper<AirpResourceCatalog> {

    /**
     * 统计编目关联的资源数量
     * 
     * @param catalogId 编目ID
     * @return 资源数量
     */
    Long countResourcesByCatalogId(@Param("catalogId") Long catalogId);

    /**
     * 检查资源和编目是否已存在关联
     * 
     * @param resourceId 资源ID
     * @param catalogId 编目ID
     * @return 是否存在关联
     */
    Boolean existsRelation(@Param("resourceId") Long resourceId, @Param("catalogId") Long catalogId);

    /**
     * 根据资源ID删除关联
     * 
     * @param resourceId 资源ID
     */
    void deleteByResourceId(@Param("resourceId") Long resourceId);

    /**
     * 根据资源ID和编目ID删除关联
     * 
     * @param resourceId 资源ID
     * @param catalogId 编目ID
     */
    void deleteByResourceIdAndCatalogId(@Param("resourceId") Long resourceId, @Param("catalogId") Long catalogId);

    /**
     * 批量插入关联
     * 
     * @param relations 关联列表
     */
    void batchInsert(@Param("relations") List<AirpResourceCatalog> relations);

    /**
     * 获取资源关联的编目ID列表
     * 
     * @param resourceId 资源ID
     * @return 编目ID列表
     */
    List<Long> selectCatalogIdsByResourceId(@Param("resourceId") Long resourceId);

    /**
     * 获取资源关联的所有编目信息
     * 
     * @param resourceId 资源ID
     * @return 编目关联信息列表
     */
    List<AirpResourceCatalog> selectByResourceId(@Param("resourceId") Long resourceId);

    /**
     * 更新关联状态
     * 
     * @param relationId 关联ID
     * @param status 状态
     * @param updateBy 更新者
     */
    void updateStatus(@Param("relationId") Long relationId, @Param("status") String status, @Param("updateBy") String updateBy);

    /**
     * 软删除关联（将状态设为1）
     * 
     * @param relationId 关联ID
     * @param updateBy 更新者
     */
    void softDelete(@Param("relationId") Long relationId, @Param("updateBy") String updateBy);
}