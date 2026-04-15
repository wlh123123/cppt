package com.airp.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.resource.AirpResourceFolder;
import org.apache.ibatis.annotations.Param;

/**
 * 资源文件夹Mapper接口
 * 
 * @author airp
 * @date 2024-01-01
 */
public interface AirpResourceFolderMapper extends BaseMapper<AirpResourceFolder>
{
    /**
     * 查询资源文件夹
     * 
     * @param folderId 资源文件夹主键
     * @return 资源文件夹
     */
    public AirpResourceFolder selectAirpResourceFolderByFolderId(Long folderId);

    /**
     * 查询资源文件夹列表
     * 
     * @param airpResourceFolder 资源文件夹
     * @return 资源文件夹集合
     */
    public List<AirpResourceFolder> selectAirpResourceFolderList(AirpResourceFolder airpResourceFolder);

    /**
     * 精确查询文件夹（用于同名检查）
     * 使用精确匹配而非模糊匹配
     * 
     * @param resourceLibraryId 资源库ID
     * @param parentFolderId 父文件夹ID
     * @param folderName 文件夹名称（精确匹配）
     * @return 文件夹集合
     */
    public List<AirpResourceFolder> selectAirpResourceFolderByExactName(
        @Param("resourceLibraryId") Long resourceLibraryId,
        @Param("parentFolderId") Long parentFolderId,
        @Param("folderName") String folderName
    );

    /**
     * 新增资源文件夹
     * 
     * @param airpResourceFolder 资源文件夹
     * @return 结果
     */
    public int insertAirpResourceFolder(AirpResourceFolder airpResourceFolder);

    /**
     * 修改资源文件夹
     * 
     * @param airpResourceFolder 资源文件夹
     * @return 结果
     */
    public int updateAirpResourceFolder(AirpResourceFolder airpResourceFolder);

    /**
     * 删除资源文件夹
     * 
     * @param folderId 资源文件夹主键
     * @return 结果
     */
    public int deleteAirpResourceFolderByFolderId(Long folderId);

    /**
     * 批量删除资源文件夹
     * 
     * @param folderIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAirpResourceFolderByFolderIds(Long[] folderIds);

    /**
     * 根据资源库ID查询文件夹树
     * 
     * @param resourceLibraryId 资源库ID
     * @return 文件夹集合
     */
    public List<AirpResourceFolder> selectAirpResourceFolderTreeByLibraryId(Long resourceLibraryId);

    /**
     * 根据父文件夹ID查询子文件夹
     * 
     * @param parentFolderId 父文件夹ID
     * @return 子文件夹集合
     */
    public List<AirpResourceFolder> selectAirpResourceFolderByParentId(Long parentFolderId);

    /**
     * 检查文件夹名称是否重复
     * 
     * @param airpResourceFolder 资源文件夹
     * @return 结果
     */
    public int checkFolderNameUnique(AirpResourceFolder airpResourceFolder);

    /**
     * 根据资源库ID查询根目录
     * 
     * @param resourceLibraryId 资源库ID
     * @return 根目录文件夹集合
     */
    public List<AirpResourceFolder> selectRootFolderByLibraryId(Long resourceLibraryId);

    /**
     * 批量更新子文件夹的资源库类型
     * 
     * @param parentFolderId 父文件夹ID
     * @param newResourceLibraryType 新的资源库类型
     * @return 更新的记录数
     */
    public int updateSubFoldersResourceLibraryType(@Param("parentFolderId") Long parentFolderId, @Param("newResourceLibraryId") Long newResourceLibraryId);
} 