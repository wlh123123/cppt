package com.airp.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.airp.model.entity.resource.AirpResourceFavorite;

/**
 * 资源收藏Mapper接口
 * 
 * @author airp
 * @date 2024-01-16
 */
public interface AirpResourceFavoriteMapper 
{
    /**
     * 查询资源收藏
     * 
     * @param favoriteId 资源收藏主键
     * @return 资源收藏
     */
    public AirpResourceFavorite selectResourceFavoriteByFavoriteId(Long favoriteId);

    /**
     * 查询资源收藏列表
     * 
     * @param resourceFavorite 资源收藏
     * @return 资源收藏集合
     */
    public List<AirpResourceFavorite> selectResourceFavoriteList(AirpResourceFavorite resourceFavorite);

    /**
     * 新增资源收藏
     * 
     * @param resourceFavorite 资源收藏
     * @return 结果
     */
    public int insertResourceFavorite(AirpResourceFavorite resourceFavorite);

    /**
     * 修改资源收藏
     * 
     * @param resourceFavorite 资源收藏
     * @return 结果
     */
    public int updateResourceFavorite(AirpResourceFavorite resourceFavorite);

    /**
     * 删除资源收藏
     * 
     * @param favoriteId 资源收藏主键
     * @return 结果
     */
    public int deleteResourceFavoriteByFavoriteId(Long favoriteId);

    /**
     * 批量删除资源收藏
     * 
     * @param favoriteIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteResourceFavoriteByFavoriteIds(@Param("favoriteIds") Long[] favoriteIds);

    /**
     * 检查用户是否已收藏该资源
     * 
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 收藏记录
     */
    public AirpResourceFavorite checkUserFavorite(@Param("userId") String userId, @Param("resourceId") Long resourceId, @Param("resourceType") String resourceType);

    /**
     * 检查是否存在收藏记录（包括所有状态）
     * 
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 收藏记录
     */
    public AirpResourceFavorite checkExistingFavorite(@Param("userId") String userId, @Param("resourceId") Long resourceId, @Param("resourceType") String resourceType);

    /**
     * 根据用户ID查询收藏列表
     * 
     * @param userId 用户ID
     * @return 收藏列表
     */
    public List<AirpResourceFavorite> selectFavoritesByUserId(@Param("userId") String userId);

    /**
     * 取消收藏
     * 
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 结果
     */
    public int cancelFavorite(@Param("userId") String userId, @Param("resourceId") Long resourceId, @Param("resourceType") String resourceType);

    /**
     * 批量取消收藏
     * 
     * @param userId 用户ID
     * @param favoriteIds 收藏ID列表
     * @return 结果
     */
    public int batchCancelFavorite(@Param("userId") String userId, @Param("favoriteIds") Long[] favoriteIds);

    /**
     * 分页查询用户收藏列表
     * 
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @param resourceLibraryId 资源库ID
     * @param fileType 文件类型
     * @param keyword 关键词
     * @param resourceType 资源类型
     * @return 收藏列表
     */
    public List<AirpResourceFavorite> selectFavoritesByUserIdWithPagination(
        @Param("userId") String userId,
        @Param("offset") Integer offset,
        @Param("limit") Integer limit,
        @Param("sortField") String sortField,
        @Param("sortOrder") Integer sortOrder,
        @Param("resourceLibraryId") Long resourceLibraryId,
        @Param("fileType") java.util.List<String> fileType,
        @Param("keyword") String keyword,
        @Param("resourceType") String resourceType
    );

    /**
     * 统计用户收藏总数（用于分页）
     * 
     * @param userId 用户ID
     * @param resourceLibraryId 资源库ID
     * @param fileType 文件类型
     * @param keyword 关键词
     * @param resourceType 资源类型
     * @return 总数
     */
    public Long countFavoritesByUserId(
        @Param("userId") String userId,
        @Param("resourceLibraryId") Long resourceLibraryId,
        @Param("fileType") java.util.List<String> fileType,
        @Param("keyword") String keyword,
        @Param("resourceType") String resourceType
    );
} 