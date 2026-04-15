package com.airp.mapper;

import java.util.List;
import java.util.Map;

import com.airp.model.entity.resource.AirpViewResourceItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.resource.AirpResource;
import org.apache.ibatis.annotations.Param;

/**
 * 资源文件Mapper接口
 * 
 * @author airp
 * @date 2025-01-16
 */
public interface AirpResourceMapper extends BaseMapper<AirpResource>
{
    /**
     * 查询资源文件
     * 
     * @param resourceId 资源文件主键
     * @return 资源文件
     */
    public AirpResource selectAirpResourceByResourceId(Long resourceId);

    /**
     * 查询资源文件列表
     * 
     * @param airpResource 资源文件
     * @return 资源文件集合
     */
    public List<AirpResource> selectAirpResourceList(AirpResource airpResource);
    
    /**
     * 精确查询资源（用于同名检查）
     * 使用精确匹配而非模糊匹配
     * 
     * @param resourceLibraryId 资源库ID
     * @param folderId 文件夹ID
     * @param resourceName 资源名称（精确匹配）
     * @return 资源文件集合
     */
    public List<AirpResource> selectAirpResourceByExactName(
        @Param("resourceLibraryId") Long resourceLibraryId,
        @Param("folderId") Long folderId,
        @Param("resourceName") String resourceName
    );
    
    /**
     * 查询资源文件列表（Map参数，支持多值查询）
     * 
     * @param params 查询参数（支持 auditStatusList 等 List 类型参数）
     * @return 资源文件集合
     */
    public List<AirpResource> selectAirpResourceListByMap(Map<String, Object> params);

    /**
     * 新增资源文件
     * 
     * @param airpResource 资源文件
     * @return 结果
     */
    public int insertAirpResource(AirpResource airpResource);

    /**
     * 修改资源文件
     * 
     * @param airpResource 资源文件
     * @return 结果
     */
    public int updateAirpResource(AirpResource airpResource);

    /**
     * 删除资源文件
     * 
     * @param resourceId 资源文件主键
     * @return 结果
     */
    public int deleteAirpResourceByResourceId(Long resourceId);

    /**
     * 批量删除资源文件
     * 
     * @param resourceIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAirpResourceByResourceIds(Long[] resourceIds);

    /**
     * 根据资源库类型查询资源列表
     * 
     * @param resourceLibraryType 资源库类型
     * @return 资源文件集合
     */
    public List<AirpResource> selectAirpResourceByLibraryType(String resourceLibraryType);

    /**
     * 根据文件夹ID查询资源列表
     * 
     * @param folderId 文件夹ID
     * @return 资源文件集合
     */
    public List<AirpResource> selectAirpResourceByFolderId(Long folderId);

    /**
     * 更新收藏状态
     * 
     * @param resourceId 资源ID
     * @param isFavorite 是否收藏
     * @return 结果
     */
    public int updateFavoriteStatus(@Param("resourceId") Long resourceId, @Param("isFavorite") String isFavorite);

    /**
     * 更新下载次数
     * 
     * @param resourceId 资源ID
     * @return 结果
     */
    public int updateDownloadCount(Long resourceId);

    /**
     * 更新查看次数
     * 
     * @param resourceId 资源ID
     * @return 结果
     */
    public int updateViewCount(Long resourceId);

    /**
     * 查询待审核资源列表
     * 
     * @param airpResource 查询条件
     * @return 待审核资源列表
     */
    public List<AirpResource> selectPendingAuditResourceList(AirpResource airpResource);

    /**
     * 分页查询资源项目
     *
     * @param params 查询参数
     * @return 资源项目列表（混合：文件夹+文件）
     */
    List<AirpViewResourceItem> selectResourceItems(Map<String, Object> params);

    /**
     * 综合搜索资源（包含编目和标签信息）
     *
     * @param params 查询参数
     * @return 资源列表
     */
    List<Map<String, Object>> selectResourceComprehensiveSearch(Map<String, Object> params);

    /**
     * 综合搜索资源列表（返回 AirpResource 对象列表，格式与"我的上传"一致）
     *
     * @param params 查询参数（包含 searchKeyword、catalogIds、tagIds、range）
     * @return 资源对象列表
     */
    List<AirpResource> selectAirpResourceListForComprehensiveSearch(Map<String, Object> params);

    /**
     * 批量更新子文件的资源库类型
     * 
     * @param folderId 文件夹ID
     * @param newResourceLibraryId 新的资源库id
     * @return 更新的记录数
     */
    public int updateSubResourcesResourceLibraryType(@Param("folderId") Long folderId, @Param("newResourceLibraryId") Long newResourceLibraryId);

    /**
     * 资源库概览：每个资源库的资源总数与最近资源时间
     * @return 概览列表（library_id, library_name, library_code, resource_count, last_resource_time）
     */
    List<Map<String, Object>> selectLibraryOverview();

    /**
     * 根据标签ID查询被引用的资源列表（分页）
     * 
     * @param params 查询参数（tagId、page、pageSize等）
     * @return 资源列表
     */
    List<AirpResource> selectResourcesByTagId(Map<String, Object> params);

    /**
     * 根据编目ID查询被引用的资源列表（分页）
     * 
     * @param params 查询参数（catalogId、page、pageSize等）
     * @return 资源列表
     */
    List<AirpResource> selectResourcesByCatalogId(Map<String, Object> params);

    /**
     * 综合资源搜索（支持编目属性、标签、关键词）
     * 
     * @param params 查询参数（searchKeyword、catalogFilters、tagIds等）
     * @return 资源列表
     */
    List<AirpResource> selectResourcesForCompSearch(Map<String, Object> params);
} 