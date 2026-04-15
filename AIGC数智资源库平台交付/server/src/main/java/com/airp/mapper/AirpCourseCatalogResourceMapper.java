package com.airp.mapper;

import com.airp.model.entity.course.AirpCourseCatalogResource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface AirpCourseCatalogResourceMapper extends BaseMapper<AirpCourseCatalogResource> {

    List<Map<String, Object>> selectResourcesByCatalogId(@Param("catalogId") Long catalogId);

    int insertBatch(@Param("list") List<AirpCourseCatalogResource> list);

    int deleteByCatalogIdAndResourceIds(@Param("catalogId") Long catalogId, @Param("resourceIds") List<Long> resourceIds);

    int updateResourceSetting(@Param("id") Long id, @Param("isRequired") Integer isRequired, @Param("knowledgePoint") String knowledgePoint, @Param("updateBy") String updateBy, @Param("updateUser") String updateUser);
    
    Long selectRelationIdByCatalogIdAndResourceId(@Param("catalogId") Long catalogId, @Param("resourceId") Long resourceId);
    
    /**
     * 根据课程ID查询所有目录资源关联
     * 
     * @param courseId 课程ID
     * @return 资源关联列表
     */
    List<AirpCourseCatalogResource> selectByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 批量更新资源排序
     * 
     * @param catalogId 目录ID
     * @param relationIds 关联ID列表（按新顺序排列）
     * @param updateBy 更新人ID
     * @param updateUser 更新人用户名
     * @return 更新的记录数
     */
    int updateSortOrderBatch(@Param("catalogId") Long catalogId, 
                             @Param("relationIds") List<Long> relationIds,
                             @Param("updateBy") String updateBy,
                             @Param("updateUser") String updateUser);
    
    /**
     * 验证关联ID是否属于指定目录
     *
     * @param catalogId 目录ID
     * @param relationIds 关联ID列表
     * @return 实际属于该目录的关联ID数量
     */
    int countByCatalogIdAndRelationIds(@Param("catalogId") Long catalogId,
                                       @Param("relationIds") List<Long> relationIds);

    /**
     * 根据目录ID批量删除目录-资源关联
     *
     * @param catalogIds 目录ID列表
     * @return 删除记录数
     */
    int deleteByCatalogIds(@Param("catalogIds") java.util.List<Long> catalogIds);
}

