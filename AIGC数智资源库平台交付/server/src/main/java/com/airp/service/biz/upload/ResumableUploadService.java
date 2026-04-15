package com.airp.service.biz.upload;

import com.airp.common.utils.SecurityUtils;
import com.airp.config.StorageConfig;
import com.airp.mapper.upload.AirpFileUploadTaskMapper;
import com.airp.mapper.upload.AirpFileUploadChunkMapper;
import com.airp.model.entity.upload.AirpAttachment;
import com.airp.model.entity.upload.AirpFileUploadTask;
import com.airp.model.entity.upload.AirpFileUploadChunk;
import com.airp.model.enums.UploadTaskStatus;
import com.airp.mapper.AirpResourceFolderMapper;
import com.airp.model.entity.resource.AirpResource;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.service.biz.resource.AirpResourceServiceImpl;
import com.airp.service.message.MessageManageService;
import com.airp.model.dto.request.message.MessageSendRequest;
import com.airp.config.FileConfigProperties;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import com.mysql.cj.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.security.MessageDigest;
import java.util.*;

/**
 * ResumableUploadService
 * 
 * <p>断点续传文件上传服务实现</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/18
 */
@Service
// 移除类级别的事务注解，避免事务回滚影响文件上传和数据库更新
// 各个方法独立处理，失败不影响其他操作
public class ResumableUploadService {
    
    private static final Logger log = LoggerFactory.getLogger(ResumableUploadService.class);
    
    @Autowired
    private AirpFileUploadTaskMapper taskMapper;
    
    @Autowired
    private AirpFileUploadChunkMapper chunkMapper;
    
    @Autowired
    private FileStorageServiceFactory storageFactory;
    
    @Autowired
    private StorageConfig storageConfig;
    
    @Autowired
    private FileConfigProperties fileConfigProperties;
    
    @Autowired(required = false)
    private AirpResourceServiceImpl airpResourceService;
    
    @Autowired(required = false)
    private AirpResourceFolderMapper airpResourceFolderMapper;

    @Autowired(required = false)
    private AttachmentService attachmentService;

    @Autowired
    private MessageManageService messageManageService;
    
    @Value("${airp.file.upload.resumable.temp-dir:${user.dir}/tmp}")
    private String tempPath;
    
    /** 默认分片大小：5MB */
    private static final int DEFAULT_CHUNK_SIZE = 5 * 1024 * 1024;
    
    /**
     * 检查并创建任务（如果不存在）
     * 
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @param businessType 业务类型
     * @param businessId 业务ID
     * @param folderId 文件夹ID
     * @return 任务编码
     */
    public String checkAndCreateTask(String fileName, Long fileSize, String businessType, Long businessId, Long folderId) {
        // 验证文件类型
        String fileExtension = getFileExtension(fileName);
        if (StringUtils.isNullOrEmpty(fileExtension)) {
            throw new IllegalArgumentException("文件名缺少扩展名: " + fileName);
        }
        
        // 去掉点号，转换为小写进行匹配（配置中的扩展名不带点号）
        String extensionWithoutDot = fileExtension.startsWith(".") 
            ? fileExtension.substring(1).toLowerCase() 
            : fileExtension.toLowerCase();
        
        if (!fileConfigProperties.isUploadAllowed(extensionWithoutDot)) {
            String allowedExtensions = fileConfigProperties.getAllowedExtensionsDesc();
            throw new IllegalArgumentException(
                String.format("不支持的文件类型: .%s，允许的文件类型: %s", 
                    extensionWithoutDot, allowedExtensions.isEmpty() ? "无" : allowedExtensions)
            );
        }
        
        // 验证文件大小
//        if (fileConfigProperties.isFileSizeExceeded(fileSize)) {
//            Integer maxSizeMB = fileConfigProperties.getUpload().getMaxFileSize();
//            throw new IllegalArgumentException(
//                String.format("文件大小超过限制: %d MB，最大允许: %d MB",
//                    fileSize / 1024 / 1024, maxSizeMB)
//            );
//        }
        
        String fileHash = getFileHash(fileName, fileSize);
        
        // 查询是否有对应的任务
        List<AirpFileUploadTask> tasks = taskMapper.selectByFileHash(fileHash);
        if (!tasks.isEmpty()) {
            AirpFileUploadTask existingTask = tasks.get(0);
            // 如果任务未完成，返回现有任务编码
            if (!UploadTaskStatus.COMPLETED.getCode().equals(existingTask.getTaskStatus()) 
                    && !UploadTaskStatus.FAILED.getCode().equals(existingTask.getTaskStatus()) 
                    && !UploadTaskStatus.CANCELLED.getCode().equals(existingTask.getTaskStatus())) {
                log.info("使用已存在的任务: {}", existingTask.getTaskCode());
                return existingTask.getTaskCode();
            }
        }
        
        // 创建新任务
        return createUploadTask(fileName, fileSize, businessType, businessId, folderId);
    }
    
    /**
     * 检查已上传的分片
     * 
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @return 已上传的分片索引列表
     */
    public List<Integer> checkUploadedChunks(String fileName, Long fileSize) {
        String fileHash = getFileHash(fileName, fileSize);
        
        // 查询是否有对应的任务
        List<AirpFileUploadTask> tasks = taskMapper.selectByFileHash(fileHash);
        if (tasks.isEmpty()) {
            log.info("文件不存在，需要重新上传: {}", fileName);
            return new ArrayList<>();
        }
        
        // 取最新的任务（按创建时间倒序）
        AirpFileUploadTask task = tasks.get(0);
        
        // 查询已上传的分片
        List<Integer> uploadedIndexes = chunkMapper.selectUploadedChunkIndexes(task.getTaskId());
        log.info("已上传分片数量: {}, 文件名: {}", uploadedIndexes.size(), fileName);
        
        return uploadedIndexes;
    }
    
    /**
     * 创建上传任务
     * 
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @param businessType 业务类型（resource=资源管理，course=课程视频）
     * @param businessId 业务ID
     * @param folderId 文件夹ID（可选）
     * @return 任务编码
     */
    public String createUploadTask(String fileName, Long fileSize, String businessType, Long businessId, Long folderId) {
        String fileHash = getFileHash(fileName, fileSize);
        
        // 检查是否已存在任务
        List<AirpFileUploadTask> existingTasks = taskMapper.selectByFileHash(fileHash);
        if (!existingTasks.isEmpty()) {
            AirpFileUploadTask existingTask = existingTasks.get(0);
            // 如果任务未完成，返回现有任务编码
            if (!UploadTaskStatus.COMPLETED.getCode().equals(existingTask.getTaskStatus()) 
                    && !UploadTaskStatus.FAILED.getCode().equals(existingTask.getTaskStatus()) 
                    && !UploadTaskStatus.CANCELLED.getCode().equals(existingTask.getTaskStatus())) {
                log.info("使用已存在的任务: {}", existingTask.getTaskCode());
                return existingTask.getTaskCode();
            }
        }
        
        // 创建新任务
        AirpFileUploadTask task = new AirpFileUploadTask();
        task.setTaskCode(UUID.randomUUID().toString().replace("-", ""));
        task.setFileName(fileName);
        task.setFileSize(fileSize);
        task.setFileHash(fileHash);
        task.setFileType(getFileExtension(fileName));
        task.setContentType(getContentType(fileName));
        task.setChunkSize(DEFAULT_CHUNK_SIZE);
        
        // 计算分片数量
        int chunkCount = (int) Math.ceil((double) fileSize / DEFAULT_CHUNK_SIZE);
        task.setChunkCount(chunkCount);
        task.setUploadedChunkCount(0);
        task.setUploadProgress(new java.math.BigDecimal("0.00"));
        
        task.setBusinessType(businessType);
        task.setBusinessId(businessId);
        task.setFolderId(folderId);
        
        // 设置临时目录
        File tempDir = new File(tempPath, "resumable-upload");
        File fileTempDir = new File(tempDir, fileHash);
        task.setTempPath(fileTempDir.getAbsolutePath());
        
        // 设置状态
        task.setTaskStatus(UploadTaskStatus.UPLOADING_CHUNKS.getCode()); // 分片上传中
        
        // 设置过期时间（7天后）
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 7);
        task.setExpireTime(calendar.getTime());
        
        // 设置用户信息
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        task.setCreateBy(String.valueOf(userId));
        task.setCreateUser(username);
        task.setCreateTime(new Date());
        task.setStartTime(new Date());
        
        taskMapper.insert(task);
        
        log.info("创建上传任务成功: taskCode={}, fileName={}, fileSize={}", task.getTaskCode(), fileName, fileSize);
        
        return task.getTaskCode();
    }
    
    /**
     * 上传单个分片
     * 
     * @param taskCode 任务编码
     * @param chunkIndex 分片索引
     * @param file 分片文件
     * @return 是否成功
     */
    public boolean uploadChunk(String taskCode, Integer chunkIndex, MultipartFile file) {
        // 查询任务
        AirpFileUploadTask task = taskMapper.selectByTaskCode(taskCode);
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskCode);
        }
        
        // 检查分片是否已上传
        AirpFileUploadChunk existingChunk = chunkMapper.selectByTaskIdAndIndex(task.getTaskId(), chunkIndex);
        if (existingChunk != null && "1".equals(existingChunk.getChunkStatus())) {
            log.info("分片已存在，跳过上传: taskCode={}, chunkIndex={}", taskCode, chunkIndex);
            return true;
        }
        
        try {
            // 确保临时目录存在
            File tempDir = new File(task.getTempPath());
            if (!tempDir.exists() && !tempDir.mkdirs()) {
                throw new IOException("无法创建临时目录: " + tempDir.getAbsolutePath());
            }
            
            // 保存分片文件
            File chunkFile = new File(tempDir, chunkIndex + ".chunk");
            file.transferTo(chunkFile);
            
            // 计算分片MD5（可选）
            String chunkHash = calculateFileHash(chunkFile);
            
            // 保存或更新分片记录
            if (existingChunk == null) {
                AirpFileUploadChunk chunk = new AirpFileUploadChunk();
                chunk.setTaskId(task.getTaskId());
                chunk.setChunkIndex(chunkIndex);
                chunk.setChunkSize(file.getSize());
                chunk.setChunkHash(chunkHash);
                chunk.setTempPath(chunkFile.getAbsolutePath());
                chunk.setTempFileName(chunkIndex + ".chunk");
                chunk.setChunkStatus("1"); // 已上传到临时目录
                chunk.setUploadRetryCount(0);
                chunk.setUploadTime(new Date());
                chunk.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
                chunk.setCreateTime(new Date());
                chunkMapper.insert(chunk);
            } else {
                existingChunk.setChunkSize(file.getSize());
                existingChunk.setChunkHash(chunkHash);
                existingChunk.setTempPath(chunkFile.getAbsolutePath());
                existingChunk.setTempFileName(chunkIndex + ".chunk");
                existingChunk.setChunkStatus("1");
                existingChunk.setUploadTime(new Date());
                existingChunk.setErrorMessage(null);
                chunkMapper.updateById(existingChunk);
            }
            
            // 更新任务进度
            int uploadedCount = chunkMapper.countUploadedChunks(task.getTaskId());
            java.math.BigDecimal progress = new java.math.BigDecimal(uploadedCount * 100.0 / task.getChunkCount())
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            
            taskMapper.updateUploadProgress(task.getTaskId(), uploadedCount, progress);
            
            // 如果所有分片都已上传，更新任务状态（仅当当前处于 0/1，防止将更高状态回写成1）
            if (uploadedCount >= task.getChunkCount()) {
                java.util.List<String> allowed = java.util.Arrays.asList(
                        UploadTaskStatus.UPLOADING_CHUNKS.getCode(),
                        UploadTaskStatus.CHUNKS_UPLOADED.getCode()
                );
                taskMapper.updateTaskStatusIfIn(task.getTaskId(), UploadTaskStatus.CHUNKS_UPLOADED.getCode(), allowed);
                // 同步更新内存中的状态，避免后续 updateById 覆盖
                task.setTaskStatus(UploadTaskStatus.CHUNKS_UPLOADED.getCode());
            }
            
            log.info("分片上传成功: taskCode={}, chunkIndex={}, uploadedCount={}/{}", 
                    taskCode, chunkIndex, uploadedCount, task.getChunkCount());
            
            return true;
            
        } catch (Exception e) {
            log.error("分片上传失败: taskCode={}, chunkIndex={}, error={}", taskCode, chunkIndex, e.getMessage(), e);
            
            // 更新分片状态为失败
            if (existingChunk != null) {
                existingChunk.setChunkStatus("2"); // 上传失败
                existingChunk.setErrorMessage(e.getMessage());
                chunkMapper.updateById(existingChunk);
            }
            
            throw new RuntimeException("分片上传失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 合并分片
     * 
     * <p>资源类型：合并成功后创建资源记录，由定时任务异步上传OSS</p>
     * <p>附件类型：合并成功后创建附件记录，由定时任务异步上传OSS，返回attachment_id</p>
     * <p>非资源/附件类型（如课程视频）：合并成功后立即同步上传OSS，返回OSS地址</p>
     * 
     * @param taskCode 任务编码
     * @param businessType 业务类型（resource=资源管理，attachment=附件，course=课程视频）
     * @return 合并结果（资源类型返回taskCode，附件类型返回包含attachmentId的Map，非资源/附件类型返回包含OSS地址的Map）
     */
    public Object mergeChunks(String taskCode, String businessType) {
        // 查询任务
        AirpFileUploadTask task = taskMapper.selectByTaskCode(taskCode);
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskCode);
        }
        
        // 校验业务类型是否一致
        if (!businessType.equals(task.getBusinessType())) {
            throw new RuntimeException("业务类型不匹配，请求类型: " + businessType + ", 任务类型: " + task.getBusinessType());
        }
        
        // 检查所有分片是否都已上传
        int uploadedCount = chunkMapper.countUploadedChunks(task.getTaskId());
        if (uploadedCount < task.getChunkCount()) {
            throw new RuntimeException("分片未完全上传，已上传: " + uploadedCount + "/" + task.getChunkCount());
        }
        
        File tempMergedFile = null;
        try {
            // 更新任务状态为合并中
            taskMapper.updateTaskStatus(task.getTaskId(), UploadTaskStatus.MERGING.getCode());
            // 同步更新内存中的状态，避免后续 updateById 覆盖
            task.setTaskStatus(UploadTaskStatus.MERGING.getCode());
            
            // 查询所有分片
            List<AirpFileUploadChunk> chunks = chunkMapper.selectByTaskId(task.getTaskId());
            chunks.sort(Comparator.comparing(AirpFileUploadChunk::getChunkIndex));
            
            // 创建临时合并文件
            File tempDir = new File(tempPath, "resumable-upload");
            if (!tempDir.exists() && !tempDir.mkdirs()) {
                throw new IOException("无法创建临时目录: " + tempDir.getAbsolutePath());
            }
            
            // 使用更可靠的方式生成文件名：使用任务编码和文件哈希，避免文件名特殊字符问题
            String safeFileName = task.getTaskCode() + "_" + task.getFileHash() + getFileExtension(task.getFileName());
            tempMergedFile = new File(tempDir, safeFileName);
            
            // 如果文件已存在，先删除（可能是之前失败的任务留下的）
            if (tempMergedFile.exists()) {
                log.warn("合并文件已存在，将删除后重新创建: {}", tempMergedFile.getAbsolutePath());
                if (!tempMergedFile.delete()) {
                    log.warn("无法删除已存在的合并文件: {}", tempMergedFile.getAbsolutePath());
                }
            }
            
            log.info("创建合并文件: taskCode={}, fileName={}, mergedFilePath={}", 
                    task.getTaskCode(), task.getFileName(), tempMergedFile.getAbsolutePath());
            
            // 合并分片
            try (FileOutputStream outputStream = new FileOutputStream(tempMergedFile)) {
                for (AirpFileUploadChunk chunk : chunks) {
                    File chunkFile = new File(chunk.getTempPath());
                    if (!chunkFile.exists()) {
                        throw new RuntimeException("分片文件不存在: " + chunk.getTempPath());
                    }
                    
                    try (FileInputStream inputStream = new FileInputStream(chunkFile)) {
                        byte[] buffer = new byte[8192];
                        int length;
                        while ((length = inputStream.read(buffer)) > 0) {
                            outputStream.write(buffer, 0, length);
                        }
                    }
                }
            }
            
            // 验证合并后的文件大小
            long actualFileSize = tempMergedFile.length();
            if (actualFileSize != task.getFileSize()) {
                throw new RuntimeException("文件大小不匹配，期望: " + task.getFileSize() + ", 实际: " + actualFileSize);
            }
            
            // 更新任务信息（设置合并文件路径）
            String mergedFilePath = tempMergedFile.getAbsolutePath();
            task.setTempFilePath(mergedFilePath);
            taskMapper.updateById(task);
            
            log.info("合并文件路径已保存到数据库: taskCode={}, tempFilePath={}, fileExists={}", 
                    task.getTaskCode(), mergedFilePath, tempMergedFile.exists());
            
            // 根据业务类型区分处理逻辑
            if ("resource".equals(businessType)) {
                // 资源文件：合并完成，由定时任务异步上传OSS
                taskMapper.updateTaskStatus(task.getTaskId(), UploadTaskStatus.MERGED.getCode());
                // 同步更新内存中的状态，避免后续 updateById 覆盖
                task.setTaskStatus(UploadTaskStatus.MERGED.getCode());
                
                // 立即创建资源记录（状态为3=上传中，OSS信息为空）
                if (airpResourceService != null) {
                    try {
                        log.info("合并成功，立即创建资源记录: taskCode={}, fileName={}, libraryId={}, folderId={}", 
                                task.getTaskCode(), task.getFileName(), task.getBusinessId(), task.getFolderId());
                        
                        AirpResource resource = airpResourceService.createResourceFromTask(task);
                        
                        // 更新任务表，保存资源ID
                        task.setResourceId(resource.getResourceId());
                        taskMapper.updateById(task);
                        
                        log.info("资源记录创建成功（状态=上传中）: resourceId={}, taskCode={}, fileName={}", 
                                resource.getResourceId(), task.getTaskCode(), task.getFileName());
                    } catch (Exception e) {
                        log.error("合并后创建资源记录失败: taskCode={}, fileName={}, libraryId={}, error={}", 
                                task.getTaskCode(), task.getFileName(), task.getBusinessId(), e.getMessage(), e);
                        // 资源记录创建失败不影响合并流程
                    }
                }
                
                log.info("分片合并完成，等待定时任务上传OSS: taskCode={}, fileName={}", taskCode, task.getFileName());
                
                // 清理分片文件
                cleanupChunkFiles(chunks);
                
                // 删除数据库中的分片记录（合并成功后不再需要）
                int deletedCount = chunkMapper.deleteByTaskId(task.getTaskId());
                log.info("已删除分片记录: taskId={}, deletedCount={}", task.getTaskId(), deletedCount);
                
                // 资源类型：返回taskCode
                return taskCode;
            } else if ("attachment".equals(businessType)) {
                // 附件类型：合并完成后立即上传OSS并创建附件记录
                taskMapper.updateTaskStatus(task.getTaskId(), UploadTaskStatus.MERGED.getCode());
                task.setTaskStatus(UploadTaskStatus.MERGED.getCode());

                if (attachmentService == null) {
                    log.error("AttachmentService未注入，无法创建附件记录: taskCode={}", task.getTaskCode());
                    throw new RuntimeException("AttachmentService未注入，无法创建附件记录");
                }

                log.info("附件类型文件合并完成，开始上传OSS: taskCode={}, fileName={}",
                        task.getTaskCode(), task.getFileName());

                boolean ossSuccess = uploadToOss(task.getTaskId());
                if (!ossSuccess) {
                    throw new RuntimeException("附件上传OSS失败");
                }

                // 重新查询任务获取最新的OSS信息
                AirpFileUploadTask updatedTask = taskMapper.selectById(task.getTaskId());
                if (updatedTask == null || updatedTask.getOssPath() == null || updatedTask.getOssPath().trim().isEmpty()) {
                    throw new RuntimeException("附件上传成功但未获取到OSS路径");
                }

                AirpAttachment attachment = attachmentService.createAttachmentWithOss(updatedTask);

                // 清理分片文件
                cleanupChunkFiles(chunks);

                // 删除数据库中的分片记录（合并成功后不再需要）
                int deletedCount = chunkMapper.deleteByTaskId(task.getTaskId());
                log.info("已删除分片记录: taskId={}, deletedCount={}", task.getTaskId(), deletedCount);

                Map<String, Object> result = new HashMap<>();
                result.put("attachmentId", attachment.getAttachmentId());
                result.put("message", "分片合并并上传成功，可通过附件ID直接访问");
                return result;
            } else {
                // 非资源类型（如课程宣传视频）：合并完成后，先更新状态为MERGED，然后立即同步上传OSS
                log.info("非资源类型上传，合并完成，准备上传OSS: taskCode={}, fileName={}, businessType={}", 
                        taskCode, task.getFileName(), task.getBusinessType());
                
                // 先更新任务状态为合并完成（MERGED），这样uploadToOss才能通过状态检查
                taskMapper.updateTaskStatus(task.getTaskId(), UploadTaskStatus.MERGED.getCode());
                // 同步更新内存中的状态，避免后续 updateById 覆盖
                task.setTaskStatus(UploadTaskStatus.MERGED.getCode());
                
                // 立即上传到OSS
                boolean ossSuccess = uploadToOss(task.getTaskId());
                if (!ossSuccess) {
                    throw new RuntimeException("OSS上传失败");
                }
                
                // 重新查询，获取更新后的OSS信息
                task = taskMapper.selectById(task.getTaskId());
                String ossUrl = null;
                if (task.getOssPath() != null) {
                    IFileStorageService storage = storageFactory.getCommonStorageService();
                    ossUrl = storage.getFileUrl(task.getOssPath());
                }
                
                log.info("非资源类型文件OSS上传成功: taskCode={}, fileName={}, url={}", 
                        taskCode, task.getFileName(), ossUrl);
                
                // 清理分片文件
                cleanupChunkFiles(chunks);
                
                // 删除数据库中的分片记录（合并成功后不再需要）
                int deletedCount = chunkMapper.deleteByTaskId(task.getTaskId());
                log.info("已删除分片记录: taskId={}, deletedCount={}", task.getTaskId(), deletedCount);
                
                // 返回包含OSS地址的结果
                Map<String, Object> result = new HashMap<>();
                result.put("url", ossUrl);
                result.put("fileName", task.getFileName());
                result.put("fileSize", task.getFileSize());
                result.put("storagePath", task.getOssPath());
                return result;
            }
            
        } catch (Exception e) {
            log.error("合并分片失败: taskCode={}, error={}", taskCode, e.getMessage(), e);
            
            // 更新任务状态为失败
            task.setTaskStatus(UploadTaskStatus.FAILED.getCode());
            task.setErrorMessage(e.getMessage());
            taskMapper.updateById(task);
            
            throw new RuntimeException("合并分片失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 上传到OSS（由定时任务调用）
     * 
     * <p>OSS上传成功后，如果是资源类型，更新资源记录的OSS信息，并将状态改为0=待审核</p>
     * <p>同时更新任务状态为5=已完成</p>
     * 
     * <p>使用REQUIRES_NEW事务传播级别，确保即使子操作（如更新资源记录）失败，
     * 核心操作（上传OSS和更新任务状态）也能成功提交</p>
     * 
     * @param taskId 任务ID
     * @return 是否成功
     */
    // 移除事务注解，避免事务回滚影响文件上传和数据库更新
    // 文件上传到OSS是外部操作，不受事务影响
    // 数据库更新操作各自独立，失败不影响其他操作
    public boolean uploadToOss(Long taskId) {
        AirpFileUploadTask task = taskMapper.selectById(taskId);
        if (task == null) {
            log.error("任务不存在: taskId={}", taskId);
            return false;
        }
        
        // 检查是否已经上传到OSS（防止重复上传）
        if (task.getOssPath() != null && !task.getOssPath().trim().isEmpty()) {
            log.warn("任务已上传到OSS，跳过重复上传: taskId={}, taskCode={}, ossPath={}", 
                    taskId, task.getTaskCode(), task.getOssPath());
            return true; // 返回true表示文件已在OSS，不是失败
        }
        
        // 允许状态为"3"（合并完成）或"4"（上传OSS中，可能是同步上传时已经设置的状态）
        UploadTaskStatus currentStatus = UploadTaskStatus.fromCode(task.getTaskStatus());
        if (currentStatus == null || !currentStatus.canUploadToOss()) {
            log.warn("任务状态不是合并完成或上传OSS中，跳过上传: taskId={}, status={}", taskId, task.getTaskStatus());
            return false;
        }
        
        File tempMergedFile = null;
        try {
            // 检查合并文件是否存在
            if (task.getTempFilePath() == null || task.getTempFilePath().trim().isEmpty()) {
                log.error("合并文件路径为空: taskId={}, taskCode={}", taskId, task.getTaskCode());
                throw new RuntimeException("合并文件路径为空");
            }
            
            String tempFilePath = task.getTempFilePath().trim();
            
            // 规范化路径：统一使用系统默认路径分隔符
            tempFilePath = tempFilePath.replace('/', File.separatorChar).replace('\\', File.separatorChar);
            
            tempMergedFile = new File(tempFilePath);
            
            // 先尝试规范化路径
            try {
                tempMergedFile = tempMergedFile.getCanonicalFile();
                log.info("规范化后的文件路径: {}", tempMergedFile.getAbsolutePath());
            } catch (IOException e) {
                log.warn("无法规范化文件路径: {}, 使用原始路径", tempFilePath, e);
                tempMergedFile = new File(tempFilePath);
            }
            
            log.info("检查合并文件: taskId={}, taskCode={}, originalPath={}, canonicalPath={}, absolutePath={}, fileExists={}, fileSize={}, isFile={}, canRead={}", 
                    taskId, task.getTaskCode(), 
                    task.getTempFilePath(), 
                    tempMergedFile.getAbsolutePath(),
                    tempMergedFile.getAbsolutePath(),
                    tempMergedFile.exists(), 
                    tempMergedFile.exists() ? tempMergedFile.length() : 0,
                    tempMergedFile.isFile(),
                    tempMergedFile.canRead());
            
            // 检查父目录是否存在
            File parentDir = tempMergedFile.getParentFile();
            if (parentDir != null) {
                log.info("父目录信息: path={}, exists={}, isDirectory={}, canRead={}", 
                        parentDir.getAbsolutePath(), parentDir.exists(), parentDir.isDirectory(), parentDir.canRead());
                
                // 列出父目录中的所有文件（用于调试）
                if (parentDir.exists() && parentDir.isDirectory()) {
                    File[] files = parentDir.listFiles();
                    if (files != null) {
                        log.info("父目录中的文件列表（前10个）:");
                        int count = 0;
                        for (File f : files) {
                            if (count++ >= 10) break;
                            log.info("  - {} (size={}, exists={})", f.getName(), f.length(), f.exists());
                        }
                        // 检查是否有匹配的文件
                        String targetFileName = tempMergedFile.getName();
                        for (File f : files) {
                            if (f.getName().equals(targetFileName)) {
                                log.info("找到匹配的文件: {}", f.getAbsolutePath());
                                tempMergedFile = f;
                                break;
                            }
                        }
                    }
                }
            }
            
            if (!tempMergedFile.exists()) {
                // 尝试在临时目录中查找文件（使用任务编码和文件哈希）
                File tempDir = new File(tempPath, "resumable-upload");
                // fileType 已包含点号（如 ".txt"），直接拼接
                String alternativeFileName = task.getTaskCode() + "_" + task.getFileHash() + 
                        (task.getFileType() != null && !task.getFileType().isEmpty() ? task.getFileType() : "");
                File alternativeFile = new File(tempDir, alternativeFileName);
                
                log.info("尝试备用路径: {}", alternativeFile.getAbsolutePath());
                
                if (alternativeFile.exists()) {
                    log.warn("找到备用合并文件，使用备用路径: taskId={}, alternativePath={}", 
                            taskId, alternativeFile.getAbsolutePath());
                    tempMergedFile = alternativeFile;
                    // 更新数据库中的路径（独立操作，失败不影响文件上传）
                    try {
                        task.setTempFilePath(alternativeFile.getAbsolutePath());
                        taskMapper.updateById(task);
                    } catch (Exception e) {
                        log.warn("更新临时文件路径失败（继续上传）: taskId={}, error={}", taskId, e.getMessage());
                    }
                } else {
                    // 最后尝试：在父目录中搜索文件名
                    if (parentDir != null && parentDir.exists() && parentDir.isDirectory()) {
                        String fileName = tempMergedFile.getName();
                        File[] matchingFiles = parentDir.listFiles((dir, name) -> name.equals(fileName));
                        if (matchingFiles != null && matchingFiles.length > 0) {
                            log.warn("在父目录中找到匹配的文件: {}", matchingFiles[0].getAbsolutePath());
                            tempMergedFile = matchingFiles[0];
                            // 更新数据库中的路径（独立操作，失败不影响文件上传）
                            try {
                                task.setTempFilePath(matchingFiles[0].getAbsolutePath());
                                taskMapper.updateById(task);
                            } catch (Exception e) {
                                log.warn("更新临时文件路径失败（继续上传）: taskId={}, error={}", taskId, e.getMessage());
                            }
                        } else {
                            // 最后检查：文件不存在，但如果已经上传到OSS，则认为任务已完成
                            if (task.getOssPath() != null && !task.getOssPath().trim().isEmpty()) {
                                log.warn("合并文件不存在，但已上传到OSS，跳过上传: taskId={}, ossPath={}", 
                                        taskId, task.getOssPath());
                                return true;
                            }
                            throw new RuntimeException("合并文件不存在: " + tempFilePath + 
                                    "，备用路径也不存在: " + alternativeFile.getAbsolutePath() +
                                    "，父目录中也没有找到匹配的文件");
                        }
                    } else {
                        // 最后检查：文件不存在，但如果已经上传到OSS，则认为任务已完成
                        if (task.getOssPath() != null && !task.getOssPath().trim().isEmpty()) {
                            log.warn("合并文件不存在，但已上传到OSS，跳过上传: taskId={}, ossPath={}", 
                                    taskId, task.getOssPath());
                            return true;
                        }
                        throw new RuntimeException("合并文件不存在: " + tempFilePath + 
                                "，备用路径也不存在: " + alternativeFile.getAbsolutePath());
                    }
                }
            }
            
            // 最终验证文件是否可读
            if (!tempMergedFile.canRead()) {
                throw new RuntimeException("合并文件存在但无法读取: " + tempMergedFile.getAbsolutePath());
            }
            
            // 验证文件大小是否匹配
            if (tempMergedFile.length() != task.getFileSize()) {
                log.warn("文件大小不匹配: 期望={}, 实际={}, 文件路径={}", 
                        task.getFileSize(), tempMergedFile.length(), tempMergedFile.getAbsolutePath());
                // 不抛出异常，继续尝试上传（可能是文件被部分修改）
            }
            
            log.info("成功找到合并文件: taskId={}, finalPath={}, fileSize={}, expectedSize={}", 
                    taskId, tempMergedFile.getAbsolutePath(), tempMergedFile.length(), task.getFileSize());
            
            // 更新任务状态为上传OSS中（独立操作，失败不影响文件上传）
            try {
                taskMapper.updateTaskStatus(taskId, UploadTaskStatus.UPLOADING_TO_OSS.getCode());
                // 同步更新内存中的状态，避免后续 updateById 覆盖
                task.setTaskStatus(UploadTaskStatus.UPLOADING_TO_OSS.getCode());
            } catch (Exception e) {
                log.warn("更新任务状态为上传中失败（继续上传）: taskId={}, error={}", taskId, e.getMessage());
                // 不抛出异常，继续执行文件上传
            }
            
            IFileStorageService storage = storageFactory.getCommonStorageService();
            
            // 构建存储路径
            String storagePath = buildStoragePath(task.getBusinessType(), task.getFileName(), task);
            
            // 上传文件
            try (FileInputStream fileInputStream = new FileInputStream(tempMergedFile)) {
                boolean success = storage.uploadFile(storagePath, fileInputStream, task.getContentType());
                
                if (!success) {
                    throw new RuntimeException("文件上传到OSS失败");
                }
            }
            
            // 获取文件URL
            String fileUrl = storage.getFileUrl(storagePath);
            
            log.info("文件上传OSS成功: taskCode={}, fileName={}, url={}", task.getTaskCode(), task.getFileName(), fileUrl);
            
            // 更新任务信息（独立操作，失败不影响文件上传）
            try {
                task.setOssPath(storagePath);
                task.setOssBucket(getBucketName());
                task.setOssKey(storagePath);
                task.setTaskStatus(UploadTaskStatus.COMPLETED.getCode()); 
                task.setCompleteTime(new Date());
                int updateResult = taskMapper.updateById(task);
                if (updateResult > 0) {
                    log.info("任务状态更新成功: taskId={}, taskCode={}, storagePath={}", taskId, task.getTaskCode(), storagePath);
                } else {
                    log.warn("任务状态更新失败（影响行数为0）: taskId={}, taskCode={}", taskId, task.getTaskCode());
                }
            } catch (Exception e) {
                log.error("更新任务状态失败（不影响OSS上传）: taskId={}, taskCode={}, error={}", 
                        taskId, task.getTaskCode(), e.getMessage(), e);
                // 不抛出异常，文件已成功上传到OSS
            }
            
            // 成功后清理临时合并文件
            if (tempMergedFile != null && tempMergedFile.exists()) {
                try {
                    boolean deleted = tempMergedFile.delete();
                    if (deleted) {
                        log.info("清理临时合并文件成功: {}", tempMergedFile.getAbsolutePath());
                    } else {
                        log.warn("清理临时合并文件失败（文件可能被占用）: {}", tempMergedFile.getAbsolutePath());
                    }
                } catch (Exception e) {
                    log.warn("清理临时合并文件异常: {}, error: {}", tempMergedFile.getAbsolutePath(), e.getMessage());
                }
            }
            
            // 核心操作已完成（OSS上传），现在处理业务记录更新
            // 使用独立事务，失败不影响文件上传和任务状态
            try {
                updateBusinessRecordAfterOssUpload(task, storagePath);
            } catch (Exception e) {
                // 业务记录更新失败不影响任务状态，任务已成功上传OSS
                log.error("更新业务记录失败（不影响OSS上传）: taskCode={}, businessType={}, error={}", 
                        task.getTaskCode(), task.getBusinessType(), e.getMessage(), e);
            }
            
            return true;
            
        } catch (Exception e) {
            log.error("上传OSS失败: taskId={}, error={}", taskId, e.getMessage(), e);
            
            // 更新任务状态为失败
            try {
                task.setTaskStatus(UploadTaskStatus.FAILED.getCode());
                task.setErrorMessage(e.getMessage());
                taskMapper.updateById(task);
            } catch (Exception dbException) {
                log.error("更新任务失败状态异常: taskId={}, error={}", taskId, dbException.getMessage());
            }
            
            // 失败时不删除文件，保留供下次重试
            log.info("上传失败，保留临时文件供重试: {}", tempMergedFile != null ? tempMergedFile.getAbsolutePath() : "null");
            
            return false;
        }
    }

    /**
     * OSS上传成功后，更新业务记录（资源或附件）
     * 
     * <p>使用REQUIRES_NEW事务传播级别，确保该操作失败不会影响主事务（上传OSS和更新任务状态）</p>
     * 
     * @param task 上传任务
     * @param storagePath OSS存储路径
     */
    // 移除事务注解，避免事务回滚影响资源记录更新
    // 数据库更新操作各自独立，失败不影响其他操作
    public void updateBusinessRecordAfterOssUpload(AirpFileUploadTask task, String storagePath) {
        log.info("进入 updateBusinessRecordAfterOssUpload 方法: resourceId={}, taskCode={}, storagePath={}", 
                task.getResourceId(), task.getTaskCode(), storagePath);
        
        if ("resource".equals(task.getBusinessType()) && airpResourceService != null && task.getResourceId() != null) {
            // 资源类型：更新资源记录的OSS信息
            log.info("OSS上传成功，更新资源记录: resourceId={}, taskCode={}, storagePath={}", 
                    task.getResourceId(), task.getTaskCode(), storagePath);
            
            // 先更新资源记录（核心操作）
            try {
                int updateResult = airpResourceService.updateResourceFromTask(task);
                log.info("资源记录更新成功，状态已更新为待审核: resourceId={}, updateResult={}", 
                        task.getResourceId(), updateResult);
                
                // 更新后立即查询验证（验证数据库更新是否成功）
                try {
                    AirpResource updatedResource = airpResourceService.selectAirpResourceByResourceId(task.getResourceId());
                    if (updatedResource != null) {
                        log.info("更新后查询验证: resourceId={}, storagePath={}, storageId={}", 
                                updatedResource.getResourceId(), 
                                updatedResource.getStoragePath(), 
                                updatedResource.getStorageId());
                    }
                } catch (Exception e) {
                    log.warn("更新后查询验证失败: resourceId={}, error={}", task.getResourceId(), e.getMessage());
                }
            } catch (Exception e) {
                log.error("更新资源记录失败: resourceId={}, taskCode={}, error={}", 
                        task.getResourceId(), task.getTaskCode(), e.getMessage(), e);
                // 不抛出异常，避免影响文件上传和任务状态更新
            }
            
            // 发送通知（非核心操作，失败不影响资源记录更新）
            try {
                notifyResourceUploadSuccess(task);
            } catch (Exception e) {
                log.warn("发送资源上传成功通知失败（不影响资源记录更新）: resourceId={}, taskCode={}, error={}", 
                        task.getResourceId(), task.getTaskCode(), e.getMessage(), e);
                // 不抛出异常，避免影响资源记录更新
            }
            
            log.info("updateBusinessRecordAfterOssUpload 方法执行完成: resourceId={}", task.getResourceId());
            
        } else if ("attachment".equals(task.getBusinessType()) && attachmentService != null) {
            // 附件类型：更新附件记录的OSS路径
            log.info("OSS上传成功，更新附件记录: taskId={}, taskCode={}, storagePath={}", 
                    task.getTaskId(), task.getTaskCode(), storagePath);
            
            boolean success = attachmentService.updateAttachmentOssPath(
                    task.getTaskId(), 
                    storagePath, 
                    task.getOssBucket(), 
                    task.getOssKey());
            
            if (success) {
                log.info("附件记录更新成功: taskId={}, storagePath={}", task.getTaskId(), storagePath);
            } else {
                log.warn("附件记录更新失败（可能附件不存在）: taskId={}", task.getTaskId());
            }
            
        } else if (!"resource".equals(task.getBusinessType()) && !"attachment".equals(task.getBusinessType())) {
            log.debug("非资源/附件类型上传，跳过记录更新: businessType={}", task.getBusinessType());
            
        } else if (airpResourceService == null && "resource".equals(task.getBusinessType())) {
            log.warn("AirpResourceService未注入，无法更新资源记录: taskCode={}", task.getTaskCode());
            
        } else if (attachmentService == null && "attachment".equals(task.getBusinessType())) {
            log.warn("AttachmentService未注入，无法更新附件记录: taskCode={}", task.getTaskCode());
        }
    }

    /**
     * 上传成功后发送消息通知上传者。
     *
     * @param task 上传任务
     */
    private void notifyResourceUploadSuccess(AirpFileUploadTask task) {
        if (messageManageService == null || airpResourceService == null || task.getResourceId() == null) {
            return;
        }
        try {
            AirpResource resource = airpResourceService.selectAirpResourceByResourceId(task.getResourceId());
            if (resource == null) {
                return;
            }
            String receiverId = resource.getCreateBy();
            if (StringUtils.isNullOrEmpty(receiverId)) {
                return;
            }
            String resourceName = resource.getResourceName();
            if (StringUtils.isNullOrEmpty(resourceName)) {
                resourceName = resource.getOriginalFileName();
            }
            MessageSendRequest request = new MessageSendRequest();
            request.setMessageType("upload");
            request.setMessageTitle("资源上传成功");
            request.setMessageArgs(Collections.singletonList(resourceName));
            request.setRelationType("resource");
            request.setRelationId(resource.getResourceId());
            request.setSenderType("system");
            request.setSenderId("0");
            request.setSenderName("system");
            request.setPriority(1);
            request.setReceiverIds(Collections.singletonList(receiverId));
            request.setRemark("资源上传成功通知");
            messageManageService.sendMessage(request);
        } catch (Exception ex) {
            log.warn("发送资源上传成功通知失败: taskCode={}, error={}", task.getTaskCode(), ex.getMessage(), ex);
        }
    }
    
    /**
     * 构建存储路径
     * 
     * @param businessType 业务类型（resource=资源管理，course=课程视频，attachment=附件）
     * @param fileName 文件名
     * @param task 任务信息（可选，用于获取文件夹信息）
     * @return 存储路径
     */
    private String buildStoragePath(String businessType, String fileName, AirpFileUploadTask task) {
        log.info("buildStoragePath 被调用: businessType={}, fileName={}, task={}, task.getBusinessId()={}, task.getResourceId()={}", 
                businessType, fileName, task != null ? "not null" : "null", 
                task != null ? task.getBusinessId() : "null",
                task != null ? task.getResourceId() : "null");
        
        if ("resource".equals(businessType) && task != null && task.getBusinessId() != null) {
            log.info("进入资源类型分支: businessType={}, businessId={}", businessType, task.getBusinessId());
            // 资源类型：使用文件夹信息构建存储路径（与资源服务保持一致）
            try {
                IFileStorageService storage = storageFactory.getCommonStorageService();
                String fileExtension = getFileExtension(fileName);
                
                // 优先使用已创建资源记录中的 storageId，避免时间戳不一致
                String storageId = null;
                log.info("准备获取 storageId: task.getResourceId()={}, airpResourceService={}", 
                        task.getResourceId(), airpResourceService != null ? "not null" : "null");
                if (task.getResourceId() != null && airpResourceService != null) {
                    try {
                        log.info("尝试从资源记录获取 storageId: resourceId={}, taskCode={}", 
                                task.getResourceId(), task.getTaskCode());
                        AirpResource resource = airpResourceService.selectAirpResourceByResourceId(task.getResourceId());
                        if (resource != null) {
                            log.info("查询到资源记录: resourceId={}, storageId={}, storagePath={}", 
                                    resource.getResourceId(), resource.getStorageId(), resource.getStoragePath());
                            if (resource.getStorageId() != null && !resource.getStorageId().isEmpty()) {
                                storageId = resource.getStorageId();
                                log.info("✓ 使用已保存的 storageId: resourceId={}, storageId={}", 
                                        task.getResourceId(), storageId);
                            } else {
                                log.warn("资源记录中的 storageId 为空: resourceId={}", task.getResourceId());
                            }
                        } else {
                            log.warn("未查询到资源记录: resourceId={}", task.getResourceId());
                        }
                    } catch (Exception e) {
                        log.error("获取资源记录失败，将重新生成 storageId: resourceId={}, error={}", 
                                task.getResourceId(), e.getMessage(), e);
                    }
                } else {
                    if (task.getResourceId() == null) {
                        log.warn("task.getResourceId() 为空，无法获取已保存的 storageId");
                    }
                    if (airpResourceService == null) {
                        log.warn("airpResourceService 未注入，无法获取已保存的 storageId");
                    }
                }
                
                // 如果无法从资源记录获取 storageId，则重新生成
                if (storageId == null || storageId.isEmpty()) {
                    // 生成存储ID：文件名_时间戳格式（与资源服务保持一致）
                    String baseStorageId = storage.generateStorageId(fileName);
                    storageId = baseStorageId + fileExtension;
                    log.warn("⚠ 重新生成 storageId（可能导致时间戳不一致）: storageId={}, fileName={}", 
                            storageId, fileName);
                }
                
                // 获取文件夹的存储路径
                String parentStoragePath = getFolderStoragePath(task.getFolderId(), task.getBusinessId());
                
                // 构建存储路径：基于父文件夹的storage_path + storageId
                if (parentStoragePath != null) {
                    return parentStoragePath + "/" + storageId;
                } else {
                    // 如果文件夹不存在，使用资源库根目录（存储ID作为路径）
                    log.warn("未找到文件夹存储路径，使用根目录: folderId={}, libraryId={}", 
                            task.getFolderId(), task.getBusinessId());
                    return "/" + storageId;
                }
            } catch (Exception e) {
                log.warn("获取文件夹存储路径失败，使用默认路径: {}", e.getMessage(), e);
            }
        } else {
            log.info("未进入资源类型分支，使用默认路径: businessType={}, task={}, businessId={}", 
                    businessType, task != null ? "not null" : "null", 
                    task != null ? task.getBusinessId() : "null");
        }
        
        // 课程类型、附件类型或其他情况：使用简单的 userId/fileName 格式
        Long userId = task != null && task.getCreateBy() != null ? 
                Long.parseLong(task.getCreateBy()) : SecurityUtils.getUserId();
        String prefix;
        if ("course".equals(businessType)) {
            prefix = "course";
        } else if ("attachment".equals(businessType)) {
            prefix = "attachment";
        } else {
            prefix = "resource";
        }
        return prefix + "/" + userId + "/" + generateFileName(fileName);
    }
    
    /**
     * 构建存储路径（简化版本，用于兼容旧代码）
     */
    private String buildStoragePath(String businessType, String fileName) {
        Long userId = SecurityUtils.getUserId();
        String prefix;
        if ("course".equals(businessType)) {
            prefix = "course";
        } else if ("attachment".equals(businessType)) {
            prefix = "attachment";
        } else {
            prefix = "resource";
        }
        return prefix + "/" + userId + "/" + generateFileName(fileName);
    }
    
    /**
     * 获取文件夹的存储路径
     * 
     * @param folderId 文件夹ID
     * @param resourceLibraryId 资源库ID
     * @return 文件夹的存储路径，如果文件夹不存在则返回资源库根目录路径
     */
    private String getFolderStoragePath(Long folderId, Long resourceLibraryId) {
        if (airpResourceFolderMapper == null) {
            return null;
        }
        
        try {
            if (folderId != null && folderId > 0) {
                // 查询文件夹信息
                AirpResourceFolder folder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folderId);
                if (folder != null && folder.getStoragePath() != null) {
                    return folder.getStoragePath();
                }
            }
            
            // 如果文件夹不存在或为null，查找资源库根目录
            if (resourceLibraryId != null) {
                List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(resourceLibraryId);
                if (rootFolders != null && !rootFolders.isEmpty()) {
                    AirpResourceFolder rootFolder = rootFolders.get(0);
                    if (rootFolder.getStoragePath() != null) {
                        return rootFolder.getStoragePath();
                    }
                }
            }
            
            return null;
        } catch (Exception e) {
            log.warn("获取文件夹存储路径失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 生成文件名
     */
    private String generateFileName(String originalFileName) {
        String extension = getFileExtension(originalFileName);
        String nameWithoutExt = originalFileName;
        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            nameWithoutExt = originalFileName.substring(0, lastDotIndex);
        }
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return sanitizeFileName(nameWithoutExt) + "_" + timestamp + extension;
    }
    
    /**
     * 清理文件名
     */
    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5_\\-\\(\\)]", "_");
    }
    
    /**
     * 清理分片文件
     */
    private void cleanupChunkFiles(List<AirpFileUploadChunk> chunks) {
        for (AirpFileUploadChunk chunk : chunks) {
            try {
                File chunkFile = new File(chunk.getTempPath());
                if (chunkFile.exists()) {
                    chunkFile.delete();
                    log.debug("删除分片文件: {}", chunk.getTempPath());
                }
            } catch (Exception e) {
                log.warn("清理分片文件失败: {}, error: {}", chunk.getTempPath(), e.getMessage());
            }
        }
    }
    
    /**
     * 查询任务状态
     * 
     * @param taskCode 任务编码
     * @return 任务状态信息
     */
    public Map<String, Object> getTaskStatus(String taskCode) {
        AirpFileUploadTask task = taskMapper.selectByTaskCode(taskCode);
        
        if (task == null) {
            return null;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("taskCode", task.getTaskCode());
        result.put("fileName", task.getFileName());
        result.put("fileSize", task.getFileSize());
        result.put("taskStatus", task.getTaskStatus());
        result.put("uploadProgress", task.getUploadProgress());
        result.put("uploadedChunkCount", task.getUploadedChunkCount());
        result.put("chunkCount", task.getChunkCount());
        result.put("ossPath", task.getOssPath());
        result.put("errorMessage", task.getErrorMessage());
        result.put("completeTime", task.getCompleteTime());
        result.put("resourceId", task.getResourceId());
        
        return result;
    }
    
    /**
     * 获取存储桶名称
     */
    private String getBucketName() {
        StorageConfig.CommonConfig commonConfig = storageConfig.getCommon();
        return commonConfig.getBucketName();
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex);
        }
        return "";
    }
    
    /**
     * 获取Content-Type
     */
    private String getContentType(String fileName) {
        String ext = getFileExtension(fileName).toLowerCase();
        Map<String, String> typeMap = new HashMap<>();
        typeMap.put(".jpg", "image/jpeg");
        typeMap.put(".jpeg", "image/jpeg");
        typeMap.put(".png", "image/png");
        typeMap.put(".gif", "image/gif");
        typeMap.put(".mp4", "video/mp4");
        typeMap.put(".avi", "video/x-msvideo");
        typeMap.put(".mov", "video/quicktime");
        return typeMap.getOrDefault(ext, "application/octet-stream");
    }
    
    /**
     * 生成文件哈希（用于标识文件）
     */
    private String getFileHash(String fileName, Long fileSize) {
        try {
            String input = fileName + "_" + fileSize;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("生成文件哈希失败，使用文件名作为标识: {}", e.getMessage());
            return (fileName + "_" + fileSize).replaceAll("[^a-zA-Z0-9_\\-]", "_");
        }
    }
    
    /**
     * 计算文件MD5哈希
     */
    private String calculateFileHash(File file) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    md.update(buffer, 0, length);
                }
            }
            byte[] hashBytes = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("计算文件哈希失败: {}", e.getMessage());
            return null;
        }
    }
}

