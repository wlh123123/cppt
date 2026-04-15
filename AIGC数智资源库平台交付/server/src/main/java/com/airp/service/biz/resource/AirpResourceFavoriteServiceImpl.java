package com.airp.service.biz.resource;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.mapper.AirpResourceFavoriteMapper;
import com.airp.mapper.AirpResourceMapper;
import com.airp.model.entity.resource.AirpResource;
import com.airp.model.entity.resource.AirpResourceFavorite;
import com.airp.model.dto.response.resource.ResourceFavoriteVO;
import com.airp.config.FileTypeProperties;
// 去接口化

/**
 * AirpResourceFavoriteServiceImpl
 * 
 * <p>资源收藏服务实现，提供收藏的查询、创建、取消、批量取消与用户收藏列表等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2024/01/16
 */
@Service
public class AirpResourceFavoriteServiceImpl 
{
    @Autowired
    private AirpResourceFavoriteMapper resourceFavoriteMapper;

    @Autowired
    private AirpResourceMapper airpResourceMapper;

    @Autowired
    private FileTypeProperties fileTypeProperties;

    /**
     * 查询资源收藏。
     *
     * @param favoriteId 资源收藏主键
     * @return 资源收藏
     */
    public AirpResourceFavorite selectResourceFavoriteByFavoriteId(Long favoriteId)
    {
        return resourceFavoriteMapper.selectResourceFavoriteByFavoriteId(favoriteId);
    }

    /**
     * 查询资源收藏列表。
     *
     * @param resourceFavorite 资源收藏
     * @return 资源收藏列表
     */
    public List<AirpResourceFavorite> selectResourceFavoriteList(AirpResourceFavorite resourceFavorite)
    {
        return resourceFavoriteMapper.selectResourceFavoriteList(resourceFavorite);
    }

    /**
     * 新增资源收藏。
     *
     * @param resourceFavorite 资源收藏
     * @return 影响行数
     */
    public int insertResourceFavorite(AirpResourceFavorite resourceFavorite)
    {
        resourceFavorite.setCreateTime(new Date());
        return resourceFavoriteMapper.insertResourceFavorite(resourceFavorite);
    }

    /**
     * 修改资源收藏。
     *
     * @param resourceFavorite 资源收藏
     * @return 影响行数
     */
    public int updateResourceFavorite(AirpResourceFavorite resourceFavorite)
    {
        return resourceFavoriteMapper.updateResourceFavorite(resourceFavorite);
    }

    /**
     * 批量删除资源收藏。
     *
     * @param favoriteIds 需要删除的资源收藏主键
     * @return 结果
     */
    public int deleteResourceFavoriteByFavoriteIds(Long[] favoriteIds)
    {
        return resourceFavoriteMapper.deleteResourceFavoriteByFavoriteIds(favoriteIds);
    }

    /**
     * 删除资源收藏信息。
     *
     * @param favoriteId 资源收藏主键
     * @return 结果
     */
    public int deleteResourceFavoriteByFavoriteId(Long favoriteId)
    {
        return resourceFavoriteMapper.deleteResourceFavoriteByFavoriteId(favoriteId);
    }

    /**
     * 检查用户是否已收藏资源。
     *
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 是否已收藏
     */
    public boolean isUserFavorite(Long userId, Long resourceId, String resourceType)
    {
        AirpResourceFavorite favorite = resourceFavoriteMapper.checkUserFavorite(
            String.valueOf(userId), resourceId, resourceType);
        return favorite != null;
    }

    /**
     * 添加收藏。
     *
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @param resourceName 资源名称
     * @param resourcePath 资源路径
     * @param resourceLibraryId 资源库ID
     * @param resourceLibraryName 资源库名称
     * @return 影响行数（0 表示已收藏或状态已是活跃）
     */
    public int addFavorite(Long userId, Long resourceId, String resourceType, String resourceName,
                         String resourcePath, Long resourceLibraryId, String resourceLibraryName,
                         String fileType, Long fileSize)
    {
        // 统一文件类型为不带点号
        fileType = normalizeFileType(fileType);
        // 检查是否已收藏
        if (isUserFavorite(userId, resourceId, resourceType)) {
            return 0; // 已收藏，无需重复添加
        }

        // 不存在记录，创建新的收藏记录
        AirpResourceFavorite favorite = new AirpResourceFavorite();
        favorite.setResourceId(resourceId);
        favorite.setResourceType(resourceType);
        favorite.setResourceName(resourceName);
        favorite.setFileType(fileType);
        favorite.setFileSize(fileSize);
        favorite.setResourcePath(resourcePath);
        // 兜底：若未传文件信息，从资源表回填
        if ((favorite.getFileType() == null || favorite.getFileType().isEmpty()) || favorite.getFileSize() == null) {
            AirpResource res = airpResourceMapper.selectAirpResourceByResourceId(resourceId);
            if (res != null) {
                if (favorite.getFileType() == null || favorite.getFileType().isEmpty()) {
                    favorite.setFileType(normalizeFileType(res.getFileType()));
                } else {
                    favorite.setFileType(normalizeFileType(favorite.getFileType()));
                }
                if (favorite.getFileSize() == null) {
                    favorite.setFileSize(res.getFileSize());
                }
            }
        }
        favorite.setResourceLibraryId(resourceLibraryId);
        favorite.setResourceLibraryName(resourceLibraryName);
        Date currentTime = new Date();
        favorite.setFavoriteTime(currentTime);
        favorite.setStatus("0");
        Long creatorUserId = SecurityUtils.getUserId();
        String creatorUserName = SecurityUtils.getUsername();
        if (creatorUserName == null || creatorUserName.isEmpty()) {
            creatorUserName = String.valueOf(creatorUserId);
        }
        // 设置创建信息
        favorite.setCreateBy(String.valueOf(creatorUserId));
        favorite.setCreateUser(creatorUserName);
        favorite.setCreateTime(currentTime);
        // 设置更新信息（与创建信息保持一致）
        favorite.setUpdateBy(String.valueOf(creatorUserId));
        favorite.setUpdateUser(creatorUserName);
        favorite.setUpdateTime(currentTime);

        return resourceFavoriteMapper.insertResourceFavorite(favorite);
    }

    /**
     * 取消收藏。
     *
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 影响行数
     */
    public int cancelFavorite(Long userId, Long resourceId, String resourceType)
    {
        return resourceFavoriteMapper.cancelFavorite(String.valueOf(userId), resourceId, resourceType);
    }

    /**
     * 批量取消收藏。
     *
     * @param userId 用户ID
     * @param favoriteIds 收藏ID列表
     * @return 影响行数
     */
    public int batchCancelFavorite(Long userId, Long[] favoriteIds)
    {
        return resourceFavoriteMapper.batchCancelFavorite(String.valueOf(userId), favoriteIds);
    }

    /**
     * 获取用户的收藏列表。
     *
     * @param userId 用户ID
     * @return 收藏列表
     */
    public List<AirpResourceFavorite> getUserFavorites(Long userId)
    {
        return resourceFavoriteMapper.selectFavoritesByUserId(String.valueOf(userId));
    }

    /**
     * 分页查询用户的收藏列表。
     *
     * @param userId 用户ID
     * @param page 页码
     * @param pageSize 每页大小
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @param resourceLibraryId 资源库ID
     * @param fileType 文件类型
     * @param keyword 关键词
     * @param resourceType 资源类型
     * @return 收藏VO列表
     */
    public List<ResourceFavoriteVO> getUserFavoritesWithPagination(
        Long userId, Integer page, Integer pageSize, String sortField, Integer sortOrder,
        Long resourceLibraryId, String fileTypeCodes, String keyword, String resourceType)
    {
        Integer offset = (page - 1) * pageSize;

        // 将文件类型代码（如 "text,image"）转换为扩展名列表（如 ["txt","md","log","jpg",...）
        List<String> fileTypes = resolveExtensionsFromCodes(fileTypeCodes);

        List<AirpResourceFavorite> list = resourceFavoriteMapper.selectFavoritesByUserIdWithPagination(
            String.valueOf(userId), offset, pageSize, sortField, sortOrder,
            resourceLibraryId, fileTypes, keyword, resourceType
        );
        
        // 转换为 VO
        return list.stream()
                .map(this::convertToResourceFavoriteVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 将 AirpResourceFavorite 实体转换为 ResourceFavoriteVO
     *
     * @param favorite 收藏实体
     * @return 收藏VO
     */
    private ResourceFavoriteVO convertToResourceFavoriteVO(AirpResourceFavorite favorite) {
        if (favorite == null) {
            return null;
        }
        
        ResourceFavoriteVO vo = new ResourceFavoriteVO();
        BeanUtils.copyProperties(favorite, vo);
        // 统一返回的文件类型为不带点号
        vo.setFileType(normalizeFileType(vo.getFileType()));
        
        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            favorite.getCreateBy(),
            favorite.getCreateUser(),
            favorite.getCreateTime(),
            favorite.getUpdateBy(),
            favorite.getUpdateUser(),
            favorite.getUpdateTime()
        );
        
        return vo;
    }

    /**
     * 规范化文件类型：去掉前导点号，统一为不带"."
     */
    private String normalizeFileType(String fileType) {
        if (fileType == null || fileType.isEmpty()) {
            return fileType;
        }
        String t = fileType.trim();
        return t.startsWith(".") ? t.substring(1) : t;
    }

    /**
     * 统计用户收藏总数。
     *
     * @param userId 用户ID
     * @param resourceLibraryId 资源库ID
     * @param fileType 文件类型
     * @param keyword 关键词
     * @param resourceType 资源类型
     * @return 总数
     */
    public Long countUserFavorites(Long userId, Long resourceLibraryId, String fileTypeCodes, String keyword, String resourceType)
    {
        List<String> fileTypes = resolveExtensionsFromCodes(fileTypeCodes);
        return resourceFavoriteMapper.countFavoritesByUserId(
            String.valueOf(userId), resourceLibraryId, fileTypes, keyword, resourceType
        );
    }

    /**
     * 将文件类型代码字符串（如 "text,image"）转换为对应的扩展名列表（如 ["txt","md","log","jpg",...）
     */
    private List<String> resolveExtensionsFromCodes(String fileTypeCodes) {
        List<String> allExtensions = new ArrayList<>();

        if (fileTypeCodes == null || fileTypeCodes.trim().isEmpty()) {
            return allExtensions;
        }

        List<FileTypeProperties.FileType> configFileTypes = fileTypeProperties.getFileTypes();
        if (configFileTypes == null || configFileTypes.isEmpty()) {
            return allExtensions;
        }

        String[] codes = fileTypeCodes.split(",");
        for (String rawCode : codes) {
            if (rawCode == null) {
                continue;
            }
            String code = rawCode.trim();
            if (code.isEmpty()) {
                continue;
            }

            for (FileTypeProperties.FileType ft : configFileTypes) {
                if (code.equalsIgnoreCase(ft.getCode())) {
                    List<String> exts = ft.getExtensions();
                    if (exts != null && !exts.isEmpty()) {
                        for (String ext : exts) {
                            if (ext != null && !ext.isEmpty() && !allExtensions.contains(ext)) {
                                allExtensions.add(ext);
                            }
                        }
                    }
                    break;
                }
            }
        }

        return allExtensions;
    }
}

