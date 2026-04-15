package com.airp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.resource.AirpCatalogAttribute;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 编目属性Mapper接口
 * 
 * @author airp
 */
@Mapper
public interface AirpCatalogAttributeMapper extends BaseMapper<AirpCatalogAttribute> {

    /**
     * 根据编目ID查询属性列表
     * 
     * @param catalogId 编目ID
     * @return 属性列表
     */
    List<AirpCatalogAttribute> selectAttributesByCatalogId(@Param("catalogId") Long catalogId);

    /**
     * 根据编目ID删除属性
     * 
     * @param catalogId 编目ID
     * @return 删除数量
     */
    int deleteAttributesByCatalogId(@Param("catalogId") Long catalogId);

    /**
     * 批量插入属性
     * 
     * @param attributes 属性列表
     * @return 插入数量
     */
    int batchInsertAttributes(@Param("attributes") List<AirpCatalogAttribute> attributes);
}