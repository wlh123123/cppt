package com.airp.service.biz.resource;

import java.util.List;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.BeanUtils;
// 去接口化
import com.airp.model.entity.resource.AirpResourceLibrary;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.model.entity.resource.AirpResource;
import com.airp.model.dto.response.resource.ResourceLibraryVO;
import com.airp.mapper.AirpResourceLibraryMapper;
import com.airp.mapper.AirpResourceMapper;
import com.airp.mapper.AirpResourceFolderMapper;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.common.core.domain.ResponseCode;

/**
 * AirpResourceLibraryServiceImpl
 * 
 * <p>资源库服务实现，提供资源库的查询、创建（含根目录创建）、更新与删除等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/08/14
 */
@Service
public class AirpResourceLibraryServiceImpl 
{
    @Autowired
    private AirpResourceLibraryMapper airpResourceLibraryMapper;
    
    @Autowired
    private AirpResourceFolderServiceImpl airpResourceFolderService;
    
    @Autowired
    private AirpResourceMapper airpResourceMapper;
    
    @Autowired
    private AirpResourceFolderMapper airpResourceFolderMapper;

    /**
     * 查询资源库类型。
     *
     * @param libraryId 资源库类型主键
     * @return 资源库类型
     */
    public AirpResourceLibrary selectAirpResourceLibraryByLibraryId(Long libraryId)
    {
        return airpResourceLibraryMapper.selectAirpResourceLibraryByLibraryId(libraryId);
    }

    /**
     * 查询资源库类型列表。
     *
     * @param airpResourceLibrary 资源库类型
     * @return 资源库类型列表
     */
    public List<ResourceLibraryVO> selectAirpResourceLibraryList(AirpResourceLibrary airpResourceLibrary)
    {
        List<AirpResourceLibrary> list = airpResourceLibraryMapper.selectAirpResourceLibraryList(airpResourceLibrary);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 将 Entity 转换为 VO
     *
     * @param library 资源库类型实体
     * @return 资源库类型VO
     */
    private ResourceLibraryVO convertToVO(AirpResourceLibrary library) {
        if (library == null) {
            return null;
        }

        ResourceLibraryVO vo = new ResourceLibraryVO();
        BeanUtils.copyProperties(library, vo);

        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            library.getCreateBy(),
            library.getCreateUser(),
            library.getCreateTime(),
            library.getUpdateBy(),
            library.getUpdateUser(),
            library.getUpdateTime()
        );

        return vo;
    }

    /**
     * 新增资源库类型（同时创建根目录）。
     * 
     * <p><b>业务规则：</b></p>
     * <ul>
     *   <li>资源库名称不能重复</li>
     * </ul>
     *
     * @param airpResourceLibrary 资源库类型
     * @return 影响行数
     * @throws BusinessException 如果资源库名称已存在
     */
    @Transactional
    public int insertAirpResourceLibrary(AirpResourceLibrary airpResourceLibrary)
    {
        // 检查资源库名称是否重复
        int count = airpResourceLibraryMapper.checkLibraryNameUnique(
            airpResourceLibrary.getLibraryName(), null);
        if (count > 0) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, 
                "资源库名称【" + airpResourceLibrary.getLibraryName() + "】已存在，请使用其他名称");
        }
        
        // 填充创建者(ID 与 用户名)
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = null;
        try { currentUserName = SecurityUtils.getUsername(); } catch (Exception ignored) {}
        if (currentUserId != null) {
            airpResourceLibrary.setCreateBy(String.valueOf(currentUserId));
            airpResourceLibrary.setUpdateBy(String.valueOf(currentUserId));
        }
        if (currentUserName != null && !currentUserName.isEmpty()) {
            airpResourceLibrary.setCreateUser(currentUserName);
            airpResourceLibrary.setUpdateUser(currentUserName);
        }

        // 设置默认值
        airpResourceLibrary.setCreateTimeLocal(LocalDateTime.now());
        airpResourceLibrary.setUpdateTimeLocal(LocalDateTime.now());
        airpResourceLibrary.setDelFlag("0"); // 设置删除标识为0（存在）
        
        // 设置排序号：查询当前最大的orderNum，然后设置为最大值+1
//        Integer maxOrderNum = airpResourceLibraryMapper.selectMaxOrderNum();
//        if (maxOrderNum == null) {
//            maxOrderNum = 0;
//        }
//        airpResourceLibrary.setOrderNum(maxOrderNum + 1);
        
        // 插入资源库
        int result = airpResourceLibraryMapper.insertAirpResourceLibrary(airpResourceLibrary);
        
        if (result > 0) {
            // 创建默认的根文件夹（使用资源库名称作为文件夹名）
            // 注意：MinIO目录的创建将在 insertAirpResourceFolder 中使用存储ID方式完成
            AirpResourceFolder defaultFolder = new AirpResourceFolder();
            defaultFolder.setFolderName(airpResourceLibrary.getLibraryName()); // 使用资源库名称
            defaultFolder.setParentFolderId(null); // 根目录
            defaultFolder.setFolderPath("/" + airpResourceLibrary.getLibraryName()); // 资源库根文件夹路径为/{folder_name}
            defaultFolder.setFolderLevel(1);
            defaultFolder.setResourceLibraryId(airpResourceLibrary.getLibraryId());
            defaultFolder.setSortOrder(1);
            defaultFolder.setStatus("0"); // 正常状态
            defaultFolder.setDelFlag("0"); // 设置删除标识为0（存在）
            // 根文件夹创建者与更新者与资源库一致
            defaultFolder.setCreateBy(airpResourceLibrary.getCreateBy());
            defaultFolder.setCreateUser(airpResourceLibrary.getCreateUser());
            defaultFolder.setCreateTimeLocal(LocalDateTime.now());
            defaultFolder.setUpdateBy(airpResourceLibrary.getCreateBy());
            defaultFolder.setUpdateUser(airpResourceLibrary.getCreateUser());
            defaultFolder.setUpdateTimeLocal(LocalDateTime.now());
            defaultFolder.setRemark("系统自动创建的根目录文件夹");
            
            airpResourceFolderService.insertAirpResourceFolder(defaultFolder);
        }
        
        return result;
    }

    /**
     * 修改资源库类型。
     * 
     * <p><b>业务规则：</b></p>
     * <ul>
     *   <li>资源库名称不能与其他资源库重复</li>
     * </ul>
     *
     * @param airpResourceLibrary 资源库类型
     * @return 影响行数
     * @throws BusinessException 如果资源库名称已存在
     */
    public int updateAirpResourceLibrary(AirpResourceLibrary airpResourceLibrary)
    {
        // 检查资源库名称是否重复（排除自己）
        int count = airpResourceLibraryMapper.checkLibraryNameUnique(
            airpResourceLibrary.getLibraryName(), 
            airpResourceLibrary.getLibraryId());
        if (count > 0) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, 
                "资源库名称【" + airpResourceLibrary.getLibraryName() + "】已存在，请使用其他名称");
        }
        
        airpResourceLibrary.setUpdateTimeLocal(LocalDateTime.now());
        return airpResourceLibraryMapper.updateAirpResourceLibrary(airpResourceLibrary);
    }

    /**
     * 检查资源库名称是否唯一。
     *
     * @param libraryName 资源库名称
     * @param libraryId 资源库ID（修改时传入，新增时传null）
     * @return 存在相同名称的资源库数量
     */
    public int checkLibraryNameUnique(String libraryName, Long libraryId)
    {
        return airpResourceLibraryMapper.checkLibraryNameUnique(libraryName, libraryId);
    }

    /**
     * 批量删除资源库类型。
     * 
     * <p><b>业务规则：</b></p>
     * <ul>
     *   <li>删除前检查每个资源库下是否有资源文件</li>
     *   <li>删除前检查每个资源库下是否有文件夹（除根目录外）</li>
     *   <li>如果任何资源库存在文件或文件夹，则不允许删除</li>
     *   <li>删除资源库时，同步逻辑删除对应的根目录</li>
     * </ul>
     *
     * @param libraryIds 需要删除的资源库类型主键集合
     * @return 影响行数
     * @throws BusinessException 如果任何资源库下存在文件或文件夹
     */
    @Transactional
    public int deleteAirpResourceLibraryByLibraryIds(Long[] libraryIds)
    {
        // 遍历检查每个资源库
        for (Long libraryId : libraryIds) {
            // 1. 检查资源库下是否有资源文件
            AirpResource queryResource = new AirpResource();
            queryResource.setResourceLibraryId(libraryId);
            List<AirpResource> resources = airpResourceMapper.selectAirpResourceList(queryResource);
            
            if (resources != null && !resources.isEmpty()) {
                // 获取资源库名称用于提示
                AirpResourceLibrary library = airpResourceLibraryMapper.selectAirpResourceLibraryByLibraryId(libraryId);
                String libraryName = library != null ? library.getLibraryName() : "ID:" + libraryId;
                throw new BusinessException(ResponseCode.BUSINESS_ERROR, 
                    "资源库【" + libraryName + "】下存在 " + resources.size() + " 个资源文件，无法删除。请先删除或移动所有资源文件。");
            }
            
            // 2. 检查资源库下是否有文件夹（除根目录外）
            AirpResourceFolder queryFolder = new AirpResourceFolder();
            queryFolder.setResourceLibraryId(libraryId);
            List<AirpResourceFolder> folders = airpResourceFolderMapper.selectAirpResourceFolderList(queryFolder);
            
            // 过滤出非根目录的文件夹（根目录的parentFolderId为null）
            long nonRootFolderCount = folders.stream()
                .filter(folder -> folder.getParentFolderId() != null)
                .count();
            
            if (nonRootFolderCount > 0) {
                // 获取资源库名称用于提示
                AirpResourceLibrary library = airpResourceLibraryMapper.selectAirpResourceLibraryByLibraryId(libraryId);
                String libraryName = library != null ? library.getLibraryName() : "ID:" + libraryId;
                throw new BusinessException(ResponseCode.BUSINESS_ERROR, 
                    "资源库【" + libraryName + "】下存在 " + nonRootFolderCount + " 个子文件夹，无法删除。请先删除所有子文件夹。");
            }
            
            // 3. 同步逻辑删除根目录（parentFolderId为null的文件夹）
            List<AirpResourceFolder> rootFolders = folders.stream()
                .filter(folder -> folder.getParentFolderId() == null)
                .collect(java.util.stream.Collectors.toList());
            
            for (AirpResourceFolder rootFolder : rootFolders) {
                // 逻辑删除根目录
                airpResourceFolderService.deleteAirpResourceFolderByFolderId(rootFolder.getFolderId());
            }
        }
        
        // 4. 如果所有检查都通过，执行批量删除资源库
        return airpResourceLibraryMapper.deleteAirpResourceLibraryByLibraryIds(libraryIds);
    }

    /**
     * 删除资源库类型信息。
     * 
     * <p><b>业务规则：</b></p>
     * <ul>
     *   <li>删除前检查资源库下是否有资源文件</li>
     *   <li>删除前检查资源库下是否有文件夹（除根目录外）</li>
     *   <li>如果存在文件或文件夹，则不允许删除</li>
     *   <li>删除资源库时，同步逻辑删除对应的根目录</li>
     * </ul>
     *
     * @param libraryId 资源库类型主键
     * @return 影响行数
     * @throws BusinessException 如果资源库下存在文件或文件夹
     */
    @Transactional
    public int deleteAirpResourceLibraryByLibraryId(Long libraryId)
    {
        // 1. 检查资源库下是否有资源文件
        AirpResource queryResource = new AirpResource();
        queryResource.setResourceLibraryId(libraryId);
        List<AirpResource> resources = airpResourceMapper.selectAirpResourceList(queryResource);
        
        if (resources != null && !resources.isEmpty()) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR, 
                "该资源库下存在 " + resources.size() + " 个资源文件，无法删除。请先删除或移动所有资源文件。");
        }
        
        // 2. 检查资源库下是否有文件夹（除根目录外）
        AirpResourceFolder queryFolder = new AirpResourceFolder();
        queryFolder.setResourceLibraryId(libraryId);
        List<AirpResourceFolder> folders = airpResourceFolderMapper.selectAirpResourceFolderList(queryFolder);
        
        // 过滤出非根目录的文件夹（根目录的parentFolderId为null）
        long nonRootFolderCount = folders.stream()
            .filter(folder -> folder.getParentFolderId() != null)
            .count();
        
        if (nonRootFolderCount > 0) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR, 
                "该资源库下存在 " + nonRootFolderCount + " 个子文件夹，无法删除。请先删除所有子文件夹。");
        }
        
        // 3. 同步逻辑删除根目录（parentFolderId为null的文件夹）
        List<AirpResourceFolder> rootFolders = folders.stream()
            .filter(folder -> folder.getParentFolderId() == null)
            .collect(java.util.stream.Collectors.toList());
        
        for (AirpResourceFolder rootFolder : rootFolders) {
            // 逻辑删除根目录
            airpResourceFolderService.deleteAirpResourceFolderByFolderId(rootFolder.getFolderId());
        }
        
        // 4. 逻辑删除资源库
        return airpResourceLibraryMapper.deleteAirpResourceLibraryByLibraryId(libraryId);
    }
    
} 