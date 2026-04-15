package com.airp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.resource.AirpCatalog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 编目Mapper接口
 * 
 * @author airp
 */
@Mapper
public interface AirpCatalogMapper extends BaseMapper<AirpCatalog> {

    /**
     * 查询编目列表（返回 Entity）
     * 
     * @param keyword 搜索关键词
     * @return 编目列表
     */
    List<AirpCatalog> selectCatalogList(@Param("keyword") String keyword);

    /**
     * 根据ID查询编目详情（返回 Entity）
     * 
     * @param id 编目ID
     * @return 编目详情
     */
    AirpCatalog selectCatalogById(@Param("id") Long id);

    /**
     * 查询编目及其关联的资源数量
     * 
     * @param catalogIds 编目ID列表
     * @return List<Map> 每个 Map 包含 catalogId 和 resourceCount
     */
    List<Map<String, Object>> selectResourceCountByCatalogIds(@Param("catalogIds") List<Long> catalogIds);

    /**
     * 检查编目名称是否存在
     * 
     * @param catalogName 编目名称
     * @param excludeId 排除的编目ID（用于更新时排除自己）
     * @return 存在的编目数量
     */
    int checkCatalogNameExists(@Param("catalogName") String catalogName, @Param("excludeId") Long excludeId);
}