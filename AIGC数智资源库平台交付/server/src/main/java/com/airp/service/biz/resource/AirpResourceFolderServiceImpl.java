package com.airp.service.biz.resource;

import java.util.List;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
// 去接口化
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.model.entity.resource.AirpResource;
import com.airp.mapper.AirpResourceFolderMapper;
import com.airp.mapper.AirpResourceMapper;

/**
 * AirpResourceFolderServiceImpl
 *
 * <p>资源文件夹服务实现，提供文件夹的查询、创建（含存储目录建立）、更新、删除、重命名与树查询等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/16
 */
@Service
public class AirpResourceFolderServiceImpl {
    @Autowired
    private AirpResourceFolderMapper airpResourceFolderMapper;

    @Autowired
    private AirpResourceMapper airpResourceMapper;

    @Autowired
    private FileStorageServiceFactory fileStorageServiceFactory;

    /**
     * 根据文件夹ID查询资源文件夹。
     * @param folderId 资源文件夹主键ID
     * @return 资源文件夹对象，如果不存在返回null
     */
    public AirpResourceFolder selectAirpResourceFolderByFolderId(Long folderId) {
        return airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folderId);
    }

    /**
     * 查询资源文件夹列表。
     * @param airpResourceFolder 查询条件对象
     * @return 资源文件夹列表
     */
    public List<AirpResourceFolder> selectAirpResourceFolderList(AirpResourceFolder airpResourceFolder) {
        return airpResourceFolderMapper.selectAirpResourceFolderList(airpResourceFolder);
    }

    /**
     * 新增资源文件夹（含存储目录创建）。
     * @param airpResourceFolder 资源文件夹对象
     * @return 插入结果（影响行数）
     * @throws RuntimeException 当文件存储文件夹创建失败时抛出异常
     */
    public int insertAirpResourceFolder(AirpResourceFolder airpResourceFolder) {
        // 获取存储服务
        IFileStorageService storageService = fileStorageServiceFactory.getStorageService();

        // 生成存储ID
        String storageId = storageService.generateStorageId(airpResourceFolder.getFolderName());
        String storageType = storageService.getStorageType();

        boolean isLibraryRootFolder = false;

        // 如果parentFolderId为空，说明这是资源库的根文件夹
        if (airpResourceFolder.getParentFolderId() == null &&
                airpResourceFolder.getResourceLibraryId() != null) {
            isLibraryRootFolder = true;
        }

        // 如果parentFolderId为空，则自动获取所在库的根目录文件夹ID（处理非资源库根目录的情况）
        if (airpResourceFolder.getParentFolderId() == null &&
                airpResourceFolder.getResourceLibraryId() != null &&
                !isLibraryRootFolder) {

            // 查询所在库的根目录文件夹
            List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(
                    airpResourceFolder.getResourceLibraryId());

            if (rootFolders != null && !rootFolders.isEmpty()) {
                // 设置为根目录文件夹的ID
                airpResourceFolder.setParentFolderId(rootFolders.get(0).getFolderId());
            }
        }

        // 获取父文件夹的信息（如果存在）
        String parentStorageId = null;
        String parentStoragePath = null;
        String parentFolderPath = null;

        if (airpResourceFolder.getParentFolderId() != null) {
            AirpResourceFolder parentFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(
                    airpResourceFolder.getParentFolderId());
            if (parentFolder != null) {
                parentStorageId = parentFolder.getStorageId();
                parentStoragePath = parentFolder.getStoragePath();
                parentFolderPath = parentFolder.getFolderPath();
            }
        }

        // 生成folder_path
        String folderPath;
        if (isLibraryRootFolder) {
            // 资源库根文件夹：/{folder_name}
            folderPath = "/" + airpResourceFolder.getFolderName();
        } else if (parentFolderPath != null) {
            // 子文件夹：{parent_folder_path}/{folder_name}
            folderPath = parentFolderPath + "/" + airpResourceFolder.getFolderName();
        } else {
            // 默认情况（向后兼容）
            folderPath = "/" + airpResourceFolder.getFolderName();
        }

        // 生成存储路径
        String storagePath;
        if (isLibraryRootFolder) {
            // 资源库根文件夹的存储路径为 /{storage_id}
            storagePath = "/" + storageId;
        } else if (parentStoragePath != null) {
            // 所有子文件夹的路径都基于父文件夹的storage_path：{父storage_path}/{storage_id}
            storagePath = parentStoragePath + "/" + storageId;
        } else {
            // 如果没有父文件夹路径，使用默认方式（这种情况应该很少发生）
            storagePath = "/" + storageId;
        }

        // 设置新的存储相关字段和路径字段
        airpResourceFolder.setStorageId(storageId);
        airpResourceFolder.setStorageType(storageType);
        airpResourceFolder.setStoragePath(storagePath);
        airpResourceFolder.setParentStorageId(parentStorageId);
        airpResourceFolder.setFolderPath(folderPath);

        // 检查同名文件夹
        if (airpResourceFolder.getParentFolderId() != null) {
            // 查询同级目录下是否已存在同名文件夹
            AirpResourceFolder existingFolder = new AirpResourceFolder();
            existingFolder.setResourceLibraryId(airpResourceFolder.getResourceLibraryId());
            existingFolder.setParentFolderId(airpResourceFolder.getParentFolderId());
            existingFolder.setFolderName(airpResourceFolder.getFolderName());
            
            List<AirpResourceFolder> existingList = airpResourceFolderMapper.selectAirpResourceFolderList(existingFolder);
            if (existingList != null && !existingList.isEmpty()) {
                throw new RuntimeException("当前目录下已存在同名文件夹：" + airpResourceFolder.getFolderName());
            }
        }

        // 在文件存储中创建对应的文件夹
        // 使用统一的storagePath创建目录（去掉开头的/，因为MinIO不需要）
        String minioPath = storagePath.startsWith("/") ? storagePath.substring(1) : storagePath;
        if (!storageService.createDirectory(minioPath)) {
            throw new RuntimeException("文件存储文件夹创建失败：" + minioPath);
        }

        airpResourceFolder.setCreateTimeLocal(LocalDateTime.now());
        airpResourceFolder.setUpdateTimeLocal(LocalDateTime.now());

        // 文件存储创建成功后，再写入数据库
        return airpResourceFolderMapper.insertAirpResourceFolder(airpResourceFolder);
    }

    /**
     * 修改资源文件夹。
     * @param airpResourceFolder 资源文件夹对象
     * @return 更新结果（影响行数）
     */
    public int updateAirpResourceFolder(AirpResourceFolder airpResourceFolder) {
        airpResourceFolder.setUpdateTimeLocal(LocalDateTime.now());
        return airpResourceFolderMapper.updateAirpResourceFolder(airpResourceFolder);
    }

    /**
     * 批量删除资源文件夹。
     * @param folderIds 需要删除的资源文件夹主键数组
     * @return 删除结果（影响行数）
     */
    public int deleteAirpResourceFolderByFolderIds(Long[] folderIds) {
        return airpResourceFolderMapper.deleteAirpResourceFolderByFolderIds(folderIds);
    }

    /**
     * 删除资源文件夹信息。
     * @param folderId 资源文件夹主键ID
     * @return 删除结果（影响行数）
     */
    public int deleteAirpResourceFolderByFolderId(Long folderId) {
        return airpResourceFolderMapper.deleteAirpResourceFolderByFolderId(folderId);
    }

    /**
     * 根据资源库类型查询文件夹树。
     * @param resourceLibraryId 资源库类型
     * @return 文件夹树列表
     */
    public List<AirpResourceFolder> selectAirpResourceFolderTreeByLibraryId(Long resourceLibraryId) {
        return airpResourceFolderMapper.selectAirpResourceFolderTreeByLibraryId(resourceLibraryId);
    }

    /**
     * 在文件存储中创建目录。
     * @param path 目录路径
     * @return 是否创建成功
     */
    private boolean createStorageDirectory(String path) {
        try {
            System.out.println("=== 开始创建存储目录 ===");
            System.out.println("接收到的路径参数: '" + path + "'");
            System.out.println("路径长度: " + path.length());
            System.out.println("路径是否以/开头: " + path.startsWith("/"));
            System.out.println("路径是否以/结尾: " + path.endsWith("/"));

            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            System.out.println("获取到的存储服务类型: " + storageService.getClass().getSimpleName());

            boolean dirCreated = storageService.createDirectory(path);

            if (dirCreated) {
                System.out.println("文件存储文件夹创建成功: " + path);
            } else {
                System.err.println("文件存储文件夹创建失败: " + path);
            }

            System.out.println("=== 存储目录创建完成 ===");
            return dirCreated;
        } catch (Exception e) {
            System.err.println("文件存储文件夹创建异常: " + path + ", 错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 重命名文件夹
     * @param folderId 文件夹ID
     * @param oldName 原文件夹名称
     * @param newName 新文件夹名称
     * @param resourceLibraryId 资源库ID
     * @return 重命名结果（1-成功）
     * @throws RuntimeException 当文件夹不存在、名称已存在或数据库更新失败时抛出异常
     */
    public int renameFolder(Long folderId, String oldName, String newName, Long resourceLibraryId) {
        try {
            // 1. 查询文件夹信息
            AirpResourceFolder folder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folderId);
            if (folder == null) {
                throw new RuntimeException("文件夹不存在：" + folderId);
            }

            // 2. 验证新名称是否已存在
            AirpResourceFolder existingFolder = new AirpResourceFolder();
            existingFolder.setParentFolderId(folder.getParentFolderId());
            existingFolder.setResourceLibraryId(folder.getResourceLibraryId());
            existingFolder.setFolderName(newName);

            List<AirpResourceFolder> existingList = airpResourceFolderMapper.selectAirpResourceFolderList(existingFolder);
            if (!existingList.isEmpty()) {
                throw new RuntimeException("文件夹名已存在：" + newName);
            }

            // 3. 获取父文件夹信息以更新folder_path
            AirpResourceFolder parentFolder = null;
            if (folder.getParentFolderId() != null) {
                parentFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folder.getParentFolderId());
            }

            // 4. 更新数据库中的文件夹名称和路径（只修改逻辑名称，不修改存储相关字段）
            folder.setFolderName(newName);

            // 更新folder_path
            String newFolderPath;
            if (parentFolder != null && parentFolder.getFolderPath() != null) {
                newFolderPath = parentFolder.getFolderPath() + "/" + newName;
            } else {
                // 根目录文件夹
                newFolderPath = "/" + newName;
            }
            folder.setFolderPath(newFolderPath);

            int updateResult = airpResourceFolderMapper.updateAirpResourceFolder(folder);

            if (updateResult <= 0) {
                throw new RuntimeException("数据库更新失败");
            }

            // 5. 递归更新所有子文件夹和子文件的路径
            updateSubFoldersAndFilesPathsAfterRename(folder);

            System.out.println("文件夹重命名成功：" + oldName + " → " + newName);
            return 1;

        } catch (Exception e) {
            System.err.println("文件夹重命名失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 递归更新子文件夹和子文件的路径（用于重命名后）
     * 当文件夹重命名后，需要更新所有子文件夹的folder_path和子文件的file_path
     * @param parentFolder 父文件夹对象
     * @throws RuntimeException 当更新失败时抛出异常
     */
    private void updateSubFoldersAndFilesPathsAfterRename(AirpResourceFolder parentFolder) {
        try {
            // 1. 更新直接子文件夹的folder_path
            AirpResourceFolder queryFolder = new AirpResourceFolder();
            queryFolder.setParentFolderId(parentFolder.getFolderId());
            List<AirpResourceFolder> subFolders = airpResourceFolderMapper.selectAirpResourceFolderList(queryFolder);

            for (AirpResourceFolder subFolder : subFolders) {
                // 更新folder_path（不修改存储相关字段）
                String newFolderPath = parentFolder.getFolderPath() + "/" + subFolder.getFolderName();
                subFolder.setFolderPath(newFolderPath);
                airpResourceFolderMapper.updateAirpResourceFolder(subFolder);

                // 递归更新子文件夹的子文件夹
                updateSubFoldersAndFilesPathsAfterRename(subFolder);
            }

            // 2. 更新直接子文件的file_path
            List<AirpResource> subFiles = airpResourceMapper.selectAirpResourceByFolderId(parentFolder.getFolderId());
            for (AirpResource subFile : subFiles) {
                // 更新file_path（不修改存储相关字段）
                String newFilePath = parentFolder.getFolderPath() + "/" + subFile.getOriginalFileName();
                subFile.setFilePath(newFilePath);
                airpResourceMapper.updateAirpResource(subFile);
            }

        } catch (Exception e) {
            System.err.println("更新子文件夹和文件路径失败：" + e.getMessage());
            throw new RuntimeException("更新子文件夹和文件路径失败", e);
        }
    }

    /**
     * 构建文件夹路径
     * @param folder 文件夹对象
     * @param folderName 文件夹名称
     * @return 构建好的文件夹路径字符串
     */
    private String buildFolderPath(AirpResourceFolder folder, String folderName) {
        StringBuilder pathBuilder = new StringBuilder();
        pathBuilder.append("/").append(folder.getResourceLibraryId()).append("/");

        if (folder.getParentFolderId() != null) {
            // 递归构建父文件夹路径
            AirpResourceFolder parentFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folder.getParentFolderId());
            if (parentFolder != null) {
                String parentPath = buildFolderPath(parentFolder, parentFolder.getFolderName());
                pathBuilder.append(parentPath.substring(parentPath.indexOf("/", 1) + 1)).append("/");
            }
        }

        pathBuilder.append(folderName);
        //去掉路径中的全部文件
        return pathBuilder.toString().replace("全部文件/", "");
    }
}