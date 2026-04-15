package com.airp.service.biz.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.airp.config.StorageConfig;

/**
 * LocalStorageService
 * 
 * <p>本地文件存储服务实现，提供基于本地文件系统的文件存储能力</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/17
 */
@Service("localStorageService")
public class LocalStorageService implements IFileStorageService {
    
    private static final Logger logger = Logger.getLogger(LocalStorageService.class.getName());
    
    @Autowired
    private StorageConfig storageConfig;
    
    /**
     * 获取本地存储根路径
     */
    private String getBasePath() {
        return storageConfig.getCommon().getBasePath();
    }
    
    /**
     * 获取URL前缀
     */
    private String getUrlPrefix() {
        String urlPrefix = storageConfig.getCommon().getUrlPrefix();
        // 确保URL前缀不以/结尾
        if (urlPrefix.endsWith("/")) {
            urlPrefix = urlPrefix.substring(0, urlPrefix.length() - 1);
        }
        return urlPrefix;
    }
    
    /**
     * 将相对路径转换为绝对路径
     */
    private String toAbsolutePath(String relativePath) {
        // 移除开头的/
        if (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }
        return getBasePath() + File.separator + relativePath.replace("/", File.separator);
    }
    
    @Override
    public boolean createDirectory(String path) {
        try {
            String absolutePath = toAbsolutePath(path);
            File dir = new File(absolutePath);
            
            if (dir.exists()) {
                logger.info("本地目录已存在: " + absolutePath);
                return true;
            }
            
            boolean result = dir.mkdirs();
            if (result) {
                logger.info("本地目录创建成功: " + absolutePath);
            } else {
                logger.warning("本地目录创建失败: " + absolutePath);
            }
            return result;
        } catch (Exception e) {
            logger.severe("本地目录创建异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean deleteDirectory(String path) {
        try {
            String absolutePath = toAbsolutePath(path);
            File dir = new File(absolutePath);
            
            if (!dir.exists()) {
                logger.warning("本地目录不存在: " + absolutePath);
                return false;
            }
            
            boolean result = deleteDirectoryRecursive(dir);
            if (result) {
                logger.info("本地目录删除成功: " + absolutePath);
            } else {
                logger.warning("本地目录删除失败: " + absolutePath);
            }
            return result;
        } catch (Exception e) {
            logger.severe("本地目录删除异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 递归删除目录
     */
    private boolean deleteDirectoryRecursive(File dir) {
        if (dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (!deleteDirectoryRecursive(child)) {
                        return false;
                    }
                }
            }
        }
        return dir.delete();
    }
    
    @Override
    public boolean uploadFile(String path, InputStream inputStream, String contentType) {
        try {
            String absolutePath = toAbsolutePath(path);
            File file = new File(absolutePath);
            
            // 确保父目录存在
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            // 写入文件
            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            
            logger.info("本地文件上传成功: " + absolutePath);
            return true;
        } catch (Exception e) {
            logger.severe("本地文件上传失败: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean deleteFile(String path) {
        try {
            String absolutePath = toAbsolutePath(path);
            File file = new File(absolutePath);
            
            if (!file.exists()) {
                logger.warning("本地文件不存在: " + absolutePath);
                return false;
            }
            
            boolean result = file.delete();
            if (result) {
                logger.info("本地文件删除成功: " + absolutePath);
            } else {
                logger.warning("本地文件删除失败: " + absolutePath);
            }
            return result;
        } catch (Exception e) {
            logger.severe("本地文件删除异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean fileExists(String path) {
        try {
            String absolutePath = toAbsolutePath(path);
            File file = new File(absolutePath);
            return file.exists() && file.isFile();
        } catch (Exception e) {
            logger.warning("检查本地文件存在性失败: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean directoryExists(String path) {
        try {
            String absolutePath = toAbsolutePath(path);
            File dir = new File(absolutePath);
            return dir.exists() && dir.isDirectory();
        } catch (Exception e) {
            logger.warning("检查本地目录存在性失败: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public String getFileUrl(String path) {
        try {
            // 移除开头的/
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            // 将反斜杠转换为正斜杠（URL使用正斜杠）
            String urlPath = path.replace("\\", "/");
            return getUrlPrefix() + "/" + urlPath;
        } catch (Exception e) {
            logger.warning("生成本地文件URL失败: " + path + ", 错误: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean moveFile(String sourcePath, String targetPath) {
        try {
            String sourceAbsolutePath = toAbsolutePath(sourcePath);
            String targetAbsolutePath = toAbsolutePath(targetPath);
            
            File sourceFile = new File(sourceAbsolutePath);
            File targetFile = new File(targetAbsolutePath);
            
            if (!sourceFile.exists()) {
                logger.warning("本地源文件不存在: " + sourceAbsolutePath);
                return false;
            }
            
            if (targetFile.exists()) {
                logger.warning("本地目标文件已存在: " + targetAbsolutePath);
                return false;
            }
            
            // 确保目标目录存在
            File targetParent = targetFile.getParentFile();
            if (targetParent != null && !targetParent.exists()) {
                targetParent.mkdirs();
            }
            
            // 移动文件
            Path source = Paths.get(sourceAbsolutePath);
            Path target = Paths.get(targetAbsolutePath);
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            
            logger.info("本地文件移动成功: " + sourceAbsolutePath + " → " + targetAbsolutePath);
            return true;
        } catch (Exception e) {
            logger.severe("本地文件移动失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean moveDirectory(String sourcePath, String targetPath) {
        try {
            String sourceAbsolutePath = toAbsolutePath(sourcePath);
            String targetAbsolutePath = toAbsolutePath(targetPath);
            
            File sourceDir = new File(sourceAbsolutePath);
            File targetDir = new File(targetAbsolutePath);
            
            if (!sourceDir.exists()) {
                logger.warning("本地源目录不存在: " + sourceAbsolutePath);
                return false;
            }
            
            if (targetDir.exists()) {
                logger.warning("本地目标目录已存在: " + targetAbsolutePath);
                return false;
            }
            
            // 移动目录
            boolean result = sourceDir.renameTo(targetDir);
            if (result) {
                logger.info("本地目录移动成功: " + sourceAbsolutePath + " → " + targetAbsolutePath);
            } else {
                logger.warning("本地目录移动失败: " + sourceAbsolutePath + " → " + targetAbsolutePath);
            }
            return result;
        } catch (Exception e) {
            logger.severe("本地目录移动异常: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean copyFile(String sourcePath, String targetPath) {
        try {
            String sourceAbsolutePath = toAbsolutePath(sourcePath);
            String targetAbsolutePath = toAbsolutePath(targetPath);
            
            File sourceFile = new File(sourceAbsolutePath);
            File targetFile = new File(targetAbsolutePath);
            
            if (!sourceFile.exists()) {
                logger.warning("本地源文件不存在: " + sourceAbsolutePath);
                return false;
            }
            
            if (targetFile.exists()) {
                logger.warning("本地目标文件已存在: " + targetAbsolutePath);
                return false;
            }
            
            // 确保目标目录存在
            File targetParent = targetFile.getParentFile();
            if (targetParent != null && !targetParent.exists()) {
                targetParent.mkdirs();
            }
            
            // 复制文件
            Path source = Paths.get(sourceAbsolutePath);
            Path target = Paths.get(targetAbsolutePath);
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            
            logger.info("本地文件复制成功: " + sourceAbsolutePath + " → " + targetAbsolutePath);
            return true;
        } catch (Exception e) {
            logger.severe("本地文件复制失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean copyDirectory(String sourcePath, String targetPath) {
        try {
            String sourceAbsolutePath = toAbsolutePath(sourcePath);
            String targetAbsolutePath = toAbsolutePath(targetPath);
            
            File sourceDir = new File(sourceAbsolutePath);
            File targetDir = new File(targetAbsolutePath);
            
            if (!sourceDir.exists()) {
                logger.warning("本地源目录不存在: " + sourceAbsolutePath);
                return false;
            }
            
            if (targetDir.exists()) {
                logger.warning("本地目标目录已存在: " + targetAbsolutePath);
                return false;
            }
            
            // 递归复制目录
            boolean result = copyDirectoryRecursive(sourceDir, targetDir);
            if (result) {
                logger.info("本地目录复制成功: " + sourceAbsolutePath + " → " + targetAbsolutePath);
            } else {
                logger.warning("本地目录复制失败: " + sourceAbsolutePath + " → " + targetAbsolutePath);
            }
            return result;
        } catch (Exception e) {
            logger.severe("本地目录复制异常: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 递归复制目录
     */
    private boolean copyDirectoryRecursive(File sourceDir, File targetDir) {
        try {
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }
            
            File[] children = sourceDir.listFiles();
            if (children != null) {
                for (File child : children) {
                    File targetChild = new File(targetDir, child.getName());
                    if (child.isDirectory()) {
                        if (!copyDirectoryRecursive(child, targetChild)) {
                            return false;
                        }
                    } else {
                        Files.copy(child.toPath(), targetChild.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            return true;
        } catch (Exception e) {
            logger.severe("递归复制目录失败: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public InputStream downloadFile(String path) {
        try {
            String absolutePath = toAbsolutePath(path);
            File file = new File(absolutePath);
            
            if (!file.exists()) {
                logger.warning("本地文件不存在: " + absolutePath);
                return null;
            }
            
            logger.info("本地文件下载: " + absolutePath);
            return new FileInputStream(file);
        } catch (Exception e) {
            logger.severe("本地文件下载失败: " + path + ", 错误: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Map<String, Object> getFileMetadata(String path) {
        try {
            String absolutePath = toAbsolutePath(path);
            File file = new File(absolutePath);
            
            if (!file.exists()) {
                logger.warning("本地文件不存在: " + absolutePath);
                return null;
            }
            
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("size", file.length());
            metadata.put("lastModified", file.lastModified());
            metadata.put("name", file.getName());
            metadata.put("path", file.getAbsolutePath());
            
            // 尝试获取文件类型
            try {
                String contentType = Files.probeContentType(file.toPath());
                metadata.put("contentType", contentType != null ? contentType : "application/octet-stream");
            } catch (Exception e) {
                metadata.put("contentType", "application/octet-stream");
            }
            
            logger.info("本地文件元数据获取成功: " + absolutePath);
            return metadata;
        } catch (Exception e) {
            logger.severe("获取本地文件元数据失败: " + path + ", 错误: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public String generateStorageId() {
        return UUID.randomUUID().toString();
    }
    
    @Override
    public String generateStorageId(String fileName) {
        // 去掉文件扩展名，只保留文件名部分
        String nameWithoutExt = fileName;
        if (fileName != null && fileName.lastIndexOf(".") > 0) {
            nameWithoutExt = fileName.substring(0, fileName.lastIndexOf("."));
        }
        
        // 处理文件名，移除特殊字符，只保留字母、数字、中文、下划线、连字符、括号
        String cleanFileName = nameWithoutExt.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5_\\-\\(\\)]", "_");
        // 生成时间戳格式：yyyyMMddHHmmss
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return cleanFileName + "_" + timestamp;
    }
    
    @Override
    public String generateNewStorageId(String existingStorageId) {
        if (existingStorageId == null || existingStorageId.isEmpty()) {
            return UUID.randomUUID().toString();
        }
        
        // 检查是否已经有-(数字)后缀
        if (existingStorageId.matches(".*-\\(\\d+\\)$")) {
            // 提取数字并递增
            int lastParenIndex = existingStorageId.lastIndexOf("(");
            int closeParenIndex = existingStorageId.lastIndexOf(")");
            if (lastParenIndex > 0 && closeParenIndex > lastParenIndex) {
                try {
                    String numberStr = existingStorageId.substring(lastParenIndex + 1, closeParenIndex);
                    int number = Integer.parseInt(numberStr);
                    String baseId = existingStorageId.substring(0, lastParenIndex);
                    return baseId + "-(" + (number + 1) + ")";
                } catch (NumberFormatException e) {
                    // 如果解析失败，添加-(2)
                    return existingStorageId + "-(2)";
                }
            }
        }
        
        // 如果没有-(数字)后缀，添加-(2)
        return existingStorageId + "-(2)";
    }
    
    @Override
    public String generateStoragePath(String storageId, String fileName, String resourceLibraryType) {
        // 生成基于存储ID的层次化路径：resourceLibraryType/storageId前两位/storageId/fileName
        String prefix = storageId.length() >= 2 ? storageId.substring(0, 2) : "00";
        return resourceLibraryType + "/" + prefix + "/" + storageId + "/" + fileName;
    }
    
    @Override
    public String generateFolderStoragePath(String storageId, String folderName, String resourceLibraryType) {
        // 生成基于存储ID的文件夹路径：resourceLibraryType/storageId前两位/storageId/
        String prefix = storageId.length() >= 2 ? storageId.substring(0, 2) : "00";
        return resourceLibraryType + "/" + prefix + "/" + storageId + "/";
    }
    
    @Override
    public String getStorageType() {
        return "local";
    }
    
    @Override
    public boolean uploadFileByStorageId(String storageId, String fileName, String resourceLibraryType, InputStream inputStream, String contentType) {
        String path = generateStoragePath(storageId, fileName, resourceLibraryType);
        return uploadFile(path, inputStream, contentType);
    }
    
    @Override
    public String getFileUrlByStorageId(String storageId, String fileName, String resourceLibraryType) {
        String path = generateStoragePath(storageId, fileName, resourceLibraryType);
        return getFileUrl(path);
    }
    
    @Override
    public boolean deleteFileByStorageId(String storageId, String fileName, String resourceLibraryType) {
        String path = generateStoragePath(storageId, fileName, resourceLibraryType);
        return deleteFile(path);
    }
    
    @Override
    public boolean moveFileByStorageId(String sourceStorageId, String targetStorageId, String fileName, 
                                      String sourceResourceLibraryType, String targetResourceLibraryType) {
        String sourcePath = generateStoragePath(sourceStorageId, fileName, sourceResourceLibraryType);
        String targetPath = generateStoragePath(targetStorageId, fileName, targetResourceLibraryType);
        return moveFile(sourcePath, targetPath);
    }
    
    @Override
    public boolean copyFileByStorageId(String sourceStorageId, String targetStorageId, String fileName, 
                                      String sourceResourceLibraryType, String targetResourceLibraryType) {
        String sourcePath = generateStoragePath(sourceStorageId, fileName, sourceResourceLibraryType);
        String targetPath = generateStoragePath(targetStorageId, fileName, targetResourceLibraryType);
        return copyFile(sourcePath, targetPath);
    }
}
















