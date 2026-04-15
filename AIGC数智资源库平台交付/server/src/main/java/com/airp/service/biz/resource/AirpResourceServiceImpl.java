package com.airp.service.biz.resource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import com.airp.model.dto.request.resource.*;
import com.airp.model.dto.response.resource.ResourceOperationResultVO;
import com.airp.model.dto.response.resource.ResourceListItemVO;
import com.airp.model.dto.response.resource.ResourceItemVO;
import com.airp.model.dto.response.common.UserInfoVO;
import com.airp.model.entity.resource.AirpResourceLibrary;
import com.airp.model.dto.response.PageResult;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;
import org.springframework.web.multipart.MultipartFile;
import com.airp.mapper.AirpResourceMapper;
import com.airp.mapper.AirpResourceFolderMapper;
import com.airp.model.entity.resource.AirpResource;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.model.entity.resource.AirpViewResourceItem;
import com.airp.service.biz.audit.ResourceAuditContext;
import com.airp.service.biz.audit.ResourceAuditFlow;
import com.airp.service.biz.audit.nodes.ApplyAuditNode;
import com.airp.service.biz.audit.nodes.LoadResourceNode;
import com.airp.service.biz.audit.nodes.ValidateAuditNode;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import com.airp.service.message.MessageManageService;
import com.airp.model.dto.request.message.MessageSendRequest;
import com.airp.common.aop.ActivityLog;
import com.airp.config.FileTypeProperties;
import com.airp.config.FileConfigProperties;
import com.airp.model.entity.resource.AirpTag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.lang3.StringUtils;

/**
 * AirpResourceServiceImpl
 * 
 * <p>资源文件服务实现，提供资源的查询、上传/下载、审核、收藏、移动/复制、批量下载等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/16
 */
@Service
public class AirpResourceServiceImpl
{
    private static final Logger log = LoggerFactory.getLogger(AirpResourceServiceImpl.class);

    // 审核状态常量
    // 待审核
    private static final String AUDIT_STATUS_PENDING = "0";
    // 审核通过
    private static final String AUDIT_STATUS_APPROVED = "1";
    // 审核拒绝
    private static final String AUDIT_STATUS_REJECTED = "2";
    // 上传中（OSS上传中，资源记录已创建但OSS还未上传完成）
    private static final String AUDIT_STATUS_UPLOADING = "3";
    
    // 收藏状态常量
    // 已收藏
    private static final String FAVORITE_YES = "1";
    // 未收藏
    private static final String FAVORITE_NO = "0";
    
    // 文件夹状态常量
    // 正常状态
    private static final String FOLDER_STATUS_NORMAL = "0";
    
    // 资源类型常量
    private static final String RESOURCE_TYPE_FILE = "file";
    private static final String RESOURCE_TYPE_FOLDER = "folder";

    // 路径分隔符常量
    private static final String PATH_SEPARATOR = "/";
    

    // Content-Type 常量
    private static final String CONTENT_TYPE_PDF = "application/pdf";
    private static final String CONTENT_TYPE_DOC = "application/msword";
    private static final String CONTENT_TYPE_EXCEL = "application/vnd.ms-excel";
    private static final String CONTENT_TYPE_PPT = "application/vnd.ms-powerpoint";
    private static final String CONTENT_TYPE_TEXT = "text/plain";
    private static final String CONTENT_TYPE_JPEG = "image/jpeg";
    private static final String CONTENT_TYPE_PNG = "image/png";
    private static final String CONTENT_TYPE_GIF = "image/gif";
    private static final String CONTENT_TYPE_MP4 = "video/mp4";
    private static final String CONTENT_TYPE_MP3 = "audio/mpeg";
    private static final String CONTENT_TYPE_BINARY = "application/octet-stream";
    private static final String CONTENT_TYPE_ZIP = "application/zip";
    
    // 文件大小单位常量
    private static final String SIZE_UNIT_KB = "KB";
    private static final String SIZE_UNIT_MB = "MB";
    private static final String SIZE_UNIT_GB = "GB";
    private static final int BYTE_UNIT = 1024;
    
    // 下载文件名前缀
    private static final String BATCH_DOWNLOAD_PREFIX = "批量下载_";
    private static final String ZIP_EXTENSION = ".zip";
    
    // 缓冲区大小
    private static final int BUFFER_SIZE = 1024;

    @Autowired
    private AirpResourceMapper airpResourceMapper;

    @Autowired
    private AirpResourceFolderMapper airpResourceFolderMapper;

    @Autowired
    private FileStorageServiceFactory fileStorageServiceFactory;

    @Autowired
    private AirpResourceLibraryServiceImpl airpResourceLibraryService;

    @Autowired
    private AirpResourceFavoriteServiceImpl airpResourceFavoriteService;

    @Autowired
    private AirpResourceFolderServiceImpl airpResourceFolderService;

    @Autowired
    private MessageManageService messageManageService;

    @Autowired
    private FileTypeProperties fileTypeProperties;

    @Autowired
    private FileConfigProperties fileConfigProperties;

    @Autowired
    private AirpTagServiceImpl airpTagService;

    @Value("${airp.upload.path:/upload/resources}")
    private String uploadPath;

    @Value("${airp.upload.maxSize:100MB}")
    private String maxFileSize;

    /**
     * 根据主键查询单个资源文件
     *
     * @param resourceId 资源文件主键ID
     * @return 资源文件对象，如果不存在则返回null
     */
    public AirpResource selectAirpResourceByResourceId(Long resourceId)
    {
        return airpResourceMapper.selectAirpResourceByResourceId(resourceId);
    }

    /**
     * 判断当前用户是否收藏了指定资源
     *
     * @param resourceId 资源ID
     * @return true 已收藏；false 未收藏或未登录
     */
    public boolean isResourceFavoritedByCurrentUser(Long resourceId) {
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getUserId();
        } catch (Exception ignore) {
            // 未登录场景
        }
        if (currentUserId == null) {
            return false;
        }
        return airpResourceFavoriteService.isUserFavorite(currentUserId, resourceId, RESOURCE_TYPE_FILE);
    }

    /**
     * 根据条件查询资源文件列表
     *
     * @param airpResource 资源文件查询条件对象
     * @return 满足条件的资源文件列表
     */
    public List<AirpResource> selectAirpResourceList(AirpResource airpResource)
    {
        return airpResourceMapper.selectAirpResourceList(airpResource);
    }
    
    /**
     * 统一查询资源列表（支持分页、排序、多种过滤条件）
     *
     * @param query 查询请求对象
     * @return 分页结果
     */
    public PageResult<ResourceListItemVO> queryResources(ResourceQueryRequest query)
    {
        try {
            // 启动分页
            PageHelper.startPage(query.getPage(), query.getPageSize());
            
            // 处理排序
            if (query.getSortField() != null && !query.getSortField().isEmpty()) {
                String orderBy = buildOrderByClause(query.getSortField(), query.getSortOrder());
                PageHelper.orderBy(orderBy);
            } else {
                // 默认按创建时间降序排列
                PageHelper.orderBy("r.create_time DESC");
            }
            
            // 构建查询条件（使用 Map 以支持多值参数）
            Map<String, Object> params = new HashMap<>();
            params.put("resourceLibraryId", query.getResourceLibraryId());
            params.put("folderId", query.getFolderId());
            
            // 处理文件类型（支持逗号分隔的 code）
            if (query.getFileType() != null && !query.getFileType().isEmpty()) {
                params.put("fileType", getExtensionsByFileTypes(query.getFileType()));
            }
            
            // 处理审核状态（支持逗号分隔的多值，如 "1,2"）
            if (query.getAuditStatus() != null && !query.getAuditStatus().isEmpty()) {
                params.put("auditStatus", query.getAuditStatus());
            }
            
            // 归档状态
            if (query.getArchived() != null) {
                params.put("archiveStatus", query.getArchived() ? "1" : "0");
            }
            
            // 创建人过滤
            if (Boolean.TRUE.equals(query.getCreatedByMe())) {
                Long currentUserId = SecurityUtils.getUserId();
                params.put("createBy", String.valueOf(currentUserId));
            }
            
            // 关键词搜索
            if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
                params.put("resourceName", query.getKeyword());
            }
            
            // 执行查询
            List<AirpResource> list = airpResourceMapper.selectAirpResourceListByMap(params);
            
            // 获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            
            // 转换为 VO
            List<ResourceListItemVO> voList = list.stream()
                    .map(this::convertToVO)
                    .collect(java.util.stream.Collectors.toList());
            
            // 构建返回结果
            return PageResult.of(
                voList,
                query.getPage(),
                query.getPageSize(),
                pageInfo.getTotal()
            );
        } catch (Exception e) {
            throw new RuntimeException("查询资源列表失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将 Entity 转换为 VO
     *
     * @param resource 资源实体
     * @return 资源列表项VO
     */
    private ResourceListItemVO convertToVO(AirpResource resource) {
        if (resource == null) {
            return null;
        }

        ResourceListItemVO vo = new ResourceListItemVO();
        BeanUtils.copyProperties(resource, vo);

        // 处理审核时间（Date -> String）
        if (resource.getAuditTime() != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            vo.setAuditTime(sdf.format(resource.getAuditTime()));
        }

        // 转换审核人信息
        if (resource.getAuditBy() != null || resource.getAuditUser() != null) {
            UserInfoVO auditByVO = new UserInfoVO();
            auditByVO.setUserId(resource.getAuditBy());
            // 优先使用 auditByName（关联查询字段），如果没有则使用 auditUser
            auditByVO.setUserName(resource.getAuditByName() != null ? resource.getAuditByName() : resource.getAuditUser());
            vo.setAuditBy(auditByVO);
        }

        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            resource.getCreateBy(),
            resource.getCreateUser(),
            resource.getCreateTime(),
            resource.getUpdateBy(),
            resource.getUpdateUser(),
            resource.getUpdateTime()
        );

        return vo;
    }
    
    /**
     * 根据标签ID查询被引用的资源列表（支持分页）
     *
     * @param tagId 标签ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    public PageResult<AirpResource> queryResourcesByTagId(Long tagId, Integer page, Integer pageSize) {
        try {
            // 启动分页
            PageHelper.startPage(page, pageSize);
            
            // 构建查询条件
            Map<String, Object> params = new HashMap<>();
            params.put("tagId", tagId);
            
            // 执行查询
            List<AirpResource> list = airpResourceMapper.selectResourcesByTagId(params);
            
            // 获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            
            // 构建返回结果
            return PageResult.of(
                list,
                page,
                pageSize,
                pageInfo.getTotal()
            );
        } catch (Exception e) {
            throw new RuntimeException("根据标签查询资源列表失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 根据标签ID查询资源列表（返回列表项VO，结构与我的上传一致）
     *
     * @param tagId 标签ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页结果（ResourceListItemVO）
     */
    public PageResult<ResourceListItemVO> queryResourcesByTagIdVO(Long tagId, Integer page, Integer pageSize) {
        try {
            // 启动分页
            PageHelper.startPage(page, pageSize);
            
            // 构建查询条件
            Map<String, Object> params = new HashMap<>();
            params.put("tagId", tagId);
            
            // 执行查询
            List<AirpResource> list = airpResourceMapper.selectResourcesByTagId(params);
            
            // 转换为 VO
            List<ResourceListItemVO> voList = list.stream()
                    .map(this::convertToVO)
                    .collect(java.util.stream.Collectors.toList());
            
            // 获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            
            // 构建返回结果
            return PageResult.of(
                voList,
                page,
                pageSize,
                pageInfo.getTotal()
            );
        } catch (Exception e) {
            throw new RuntimeException("根据标签查询资源列表失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 根据编目ID查询被引用的资源列表（支持分页）
     *
     * @param catalogId 编目ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    public PageResult<ResourceListItemVO> queryResourcesByCatalogId(Long catalogId, Integer page, Integer pageSize) {
        try {
            // 启动分页
            PageHelper.startPage(page, pageSize);
            
            // 构建查询条件
            Map<String, Object> params = new HashMap<>();
            params.put("catalogId", catalogId);
            
            // 执行查询
            List<AirpResource> list = airpResourceMapper.selectResourcesByCatalogId(params);
            
            // 转换为 VO
            List<ResourceListItemVO> voList = list.stream()
                    .map(this::convertToVO)
                    .collect(java.util.stream.Collectors.toList());
            
            // 获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            
            // 构建返回结果
            return PageResult.of(
                voList,
                page,
                pageSize,
                pageInfo.getTotal()
            );
        } catch (Exception e) {
            throw new RuntimeException("根据编目查询资源列表失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 构建排序子句
     * @param sortField 排序字段（驼峰格式，如：resourceName, fileSize, updateTime）
     * @param sortOrder 排序方向（0=升序ASC，1=降序DESC，null=默认升序）
     * @return SQL排序子句（如：r.resource_name ASC）
     */
    private String buildOrderByClause(String sortField, Integer sortOrder) {
        if (sortField == null || sortField.isEmpty()) {
            return "";
        }
        
        // 字段名转换为数据库字段（驼峰转下划线）
        String dbField = camelToUnderscore(sortField);
        
        // 确定排序方向：0或null为升序，1为降序
        String direction = (sortOrder != null && sortOrder == 1) ? "DESC" : "ASC";
        
        // 添加表别名前缀（资源查询使用 r 作为表别名）
        return "r." + dbField + " " + direction;
    }
    
    /**
     * 驼峰转下划线
     * @param camelCase 驼峰格式字符串（如：resourceName）
     * @return 下划线格式字符串（如：resource_name）
     */
    private String camelToUnderscore(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }
        
        StringBuilder result = new StringBuilder();
        result.append(Character.toLowerCase(camelCase.charAt(0)));
        
        for (int i = 1; i < camelCase.length(); i++) {
            char ch = camelCase.charAt(i);
            if (Character.isUpperCase(ch)) {
                result.append('_');
                result.append(Character.toLowerCase(ch));
            } else {
                result.append(ch);
            }
        }
        
        return result.toString();
    }

    /**
     * 新增资源文件记录
     *
     * @param airpResource 待插入的资源文件对象
     * @return 影响的记录数（1表示成功，0表示失败）
     */
    public int insertAirpResource(AirpResource airpResource)
    {
        return airpResourceMapper.insertAirpResource(airpResource);
    }

    /**
     * 修改资源文件
     *
     * @param airpResource 资源文件
     * @return 结果
     */
    public int updateAirpResource(AirpResource airpResource)
    {
        return airpResourceMapper.updateAirpResource(airpResource);
    }

    /**
     * 批量删除资源文件
     *
     * @param resourceIds 需要删除的资源文件主键
     * @return 结果
     */
    @ActivityLog(action = "RESOURCE_BATCH_DELETE", targetType = "RESOURCE", titleSpEL = "'批量删除'", detailSpEL = "'ids=' + T(java.util.Arrays).toString(#p0)")
    public int deleteAirpResourceByResourceIds(Long[] resourceIds)
    {
        return airpResourceMapper.deleteAirpResourceByResourceIds(resourceIds);
    }

    /**
     * 删除资源文件信息
     *
     * @param resourceId 资源文件主键
     * @return 结果
     */
    @ActivityLog(action = "RESOURCE_DELETE", targetType = "RESOURCE", targetIdSpEL = "#p0", titleSpEL = "'删除资源'", detailSpEL = "'id=' + #p0")
    public int deleteAirpResourceByResourceId(Long resourceId)
    {
        return airpResourceMapper.deleteAirpResourceByResourceId(resourceId);
    }

    /**
     * 更新资源状态
     *
     * @param airpResource 资源文件
     * @return 结果
     */
    public int updateAirpResourceStatus(AirpResource airpResource)
    {
        return airpResourceMapper.updateAirpResource(airpResource);
    }

    /**
     * 根据资源库类型查询资源列表
     *
     * @param resourceLibraryType 资源库类型
     * @return 资源文件集合
     */
    public List<AirpResource> selectAirpResourceByLibraryType(String resourceLibraryType)
    {
        return airpResourceMapper.selectAirpResourceByLibraryType(resourceLibraryType);
    }

    /**
     * 根据文件夹ID查询资源列表
     *
     * @param folderId 文件夹ID
     * @return 资源文件集合
     */
    public List<AirpResource> selectAirpResourceByFolderId(Long folderId)
    {
        return airpResourceMapper.selectAirpResourceByFolderId(folderId);
    }

    /**
     * 更新收藏状态
     *
     * @param resourceId 资源ID
     * @param isFavorite 是否收藏
     * @return 结果
     */
    public int updateFavoriteStatus(Long resourceId, String isFavorite)
    {
        return airpResourceMapper.updateFavoriteStatus(resourceId, isFavorite);
    }

    /**
     * 更新下载次数
     *
     * @param resourceId 资源ID
     * @return 结果
     */
    public int updateDownloadCount(Long resourceId)
    {
        return airpResourceMapper.updateDownloadCount(resourceId);
    }

    /**
     * 更新查看次数
     *
     * @param resourceId 资源ID
     * @return 结果
     */
    public int updateViewCount(Long resourceId)
    {
        return airpResourceMapper.updateViewCount(resourceId);
    }

    /**
     * 查询待审核资源列表
     */
    public List<AirpResource> selectPendingAuditResourceList(AirpResource airpResource) {
        return airpResourceMapper.selectPendingAuditResourceList(airpResource);
    }

    /**
     * 审核通过资源
     * 
     * @param resourceId  资源ID
     * @param auditBy     审核人
     * @param auditRemark 审核备注
     * @return 影响的记录数
     */
    @ActivityLog(action = "RESOURCE_APPROVE", targetType = "RESOURCE", targetIdSpEL = "#p0", titleSpEL = "'审核通过'", detailSpEL = "#p2")
    public int approveResource(Long resourceId, String auditBy, String auditRemark) {
        return updateResourceAuditStatus(resourceId, AUDIT_STATUS_APPROVED, auditBy, auditRemark);
    }

    /**
     * 审核拒绝资源
     * 
     * @param resourceId  资源ID
     * @param auditBy     审核人
     * @param auditRemark 审核备注
     * @return 影响的记录数
     */
    @ActivityLog(action = "RESOURCE_REJECT", targetType = "RESOURCE", targetIdSpEL = "#p0", titleSpEL = "'审核拒绝'", detailSpEL = "#p2")
    public int rejectResource(Long resourceId, String auditBy, String auditRemark) {
        return updateResourceAuditStatus(resourceId, AUDIT_STATUS_REJECTED, auditBy, auditRemark);
    }

    /**
     * 批量审核资源
     * 
     * @param resourceIds 资源ID数组
     * @param auditStatus 审核状态
     * @param auditBy     审核人
     * @param auditRemark 审核备注
     * @return 影响的记录总数
     */
    public int batchAuditResource(Long[] resourceIds, String auditStatus, String auditBy, String auditRemark) {
        int result = 0;
        for (Long resourceId : resourceIds) {
            result += updateResourceAuditStatus(resourceId, auditStatus, auditBy, auditRemark);
        }
        return result;
    }

    /**
     * 更新资源审核状态的通用方法
     * 
     * @param resourceId  资源ID
     * @param auditStatus 审核状态
     * @param auditBy     审核人
     * @param auditRemark 审核备注
     * @return 影响的记录数
     */
    public int updateResourceAuditStatus(Long resourceId, String auditStatus, String auditBy, String auditRemark) {
        ResourceAuditContext ctx = new ResourceAuditContext();
        ctx.setResourceId(resourceId);
        ctx.setTargetStatus(auditStatus);
        ctx.setAuditBy(auditBy);
        ctx.setAuditUser(SecurityUtils.getUsername());
        ctx.setAuditRemark(auditRemark);

        java.util.List<com.airp.common.flow.FlowNode<ResourceAuditContext>> nodes = java.util.Arrays.asList(
            new LoadResourceNode(airpResourceMapper),
            //new PermissionCheckNode(),
            new ValidateAuditNode(),
            new ApplyAuditNode(airpResourceMapper)
        );
        ResourceAuditFlow flow = new ResourceAuditFlow(nodes);
        flow.process(ctx);
        notifyResourceAuditResult(ctx);
        return 1;
    }

    /**
     * 审核结果通知资源创建者。
     *
     * @param ctx 审核上下文
     */
    private void notifyResourceAuditResult(ResourceAuditContext ctx) {
        if (messageManageService == null) {
            return;
        }
        try {
            String targetStatus = ctx.getTargetStatus();
            if (!AUDIT_STATUS_APPROVED.equals(targetStatus) && !AUDIT_STATUS_REJECTED.equals(targetStatus)) {
                return;
            }
            AirpResource resource = ctx.getResource();
            if (resource == null) {
                resource = selectAirpResourceByResourceId(ctx.getResourceId());
            }
            if (resource == null) {
                return;
            }
            String receiverId = resource.getCreateBy();
            if (StringUtils.isBlank(receiverId)) {
                return;
            }
            String resourceName = resource.getResourceName();
            String statusText = AUDIT_STATUS_APPROVED.equals(targetStatus) ? "审核通过" : "被拒绝";
            MessageSendRequest request = new MessageSendRequest();
            request.setMessageType("audit");
            request.setMessageTitle("资源审核结果");
            request.setMessageArgs(Arrays.asList(resourceName, statusText));
            request.setRelationType("resource");
            request.setRelationId(resource.getResourceId());
            request.setSenderType("system");
            request.setSenderId("0");
            request.setSenderName("system");
            request.setPriority(1);
            request.setReceiverIds(Collections.singletonList(receiverId));
            request.setRemark(ctx.getAuditRemark());
            messageManageService.sendMessage(request);
        } catch (Exception ex) {
            log.warn("发送资源审核通知失败: resourceId={}, error={}", ctx.getResourceId(), ex.getMessage(), ex);
        }
    }

    /**
     * 从断点续传任务更新资源记录（OSS上传成功后调用）
     * 
     * <p>更新资源记录的OSS信息，并将状态更新为0=待审核</p>
     * 
     * @param task 上传任务对象（包含OSS上传后的信息）
     * @return 影响的记录数
     */
    public int updateResourceFromTask(com.airp.model.entity.upload.AirpFileUploadTask task) {
        try {
            log.info("开始从任务更新资源记录: taskCode={}, resourceId={}", 
                    task.getTaskCode(), task.getResourceId());
            
            if (task.getResourceId() == null) {
                log.warn("任务中没有资源ID，无法更新资源记录: taskCode={}", task.getTaskCode());
                return 0;
            }
            
            String storagePath = task.getOssPath();
            if (storagePath == null || storagePath.isEmpty()) {
                log.warn("任务中没有OSS路径，无法更新资源记录: taskCode={}, resourceId={}", 
                        task.getTaskCode(), task.getResourceId());
                return 0;
            }
            
            // 先查询资源是否存在
            AirpResource existingResource = null;
            try {
                existingResource = airpResourceMapper.selectById(task.getResourceId());
                if (existingResource == null) {
                    log.error("资源记录不存在，无法更新: resourceId={}, taskCode={}", 
                            task.getResourceId(), task.getTaskCode());
                    throw new RuntimeException("资源记录不存在: resourceId=" + task.getResourceId());
                }
                log.info("找到资源记录: resourceId={}, resourceName={}, auditStatus={}", 
                        existingResource.getResourceId(), 
                        existingResource.getResourceName(), 
                        existingResource.getAuditStatus());
            } catch (Exception e) {
                log.error("查询资源记录失败: resourceId={}, taskCode={}, error={}", 
                        task.getResourceId(), task.getTaskCode(), e.getMessage(), e);
                throw new RuntimeException("查询资源记录失败: " + e.getMessage(), e);
            }
            
            // 从存储路径中提取 storageId（最后一个路径段）
            String storageId = storagePath;
            if (storagePath.contains("/")) {
                storageId = storagePath.substring(storagePath.lastIndexOf("/") + 1);
            }
            
            // 获取存储服务类型
            String storageType = null;
            try {
                IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
                storageType = storageService.getStorageType();
                log.info("获取存储服务类型成功: storageType={}", storageType);
            } catch (Exception e) {
                log.error("获取存储服务类型失败: taskCode={}, error={}", task.getTaskCode(), e.getMessage(), e);
                throw new RuntimeException("获取存储服务类型失败: " + e.getMessage(), e);
            }
            
            // 获取当前时间
            Date currentTime = new Date();
            
            // 构建更新对象
            AirpResource resource = new AirpResource();
            resource.setResourceId(task.getResourceId());
            resource.setStoragePath(storagePath);
            resource.setStorageId(storageId);
            resource.setStorageType(storageType);
            resource.setAuditStatus("0"); // 待审核
            resource.setUpdateBy(task.getUpdateBy() != null ? task.getUpdateBy() : task.getCreateBy());
            resource.setUpdateUser(task.getUpdateUser() != null ? task.getUpdateUser() : task.getCreateUser());
            resource.setUpdateTime(currentTime);
            
            log.info("准备更新资源记录: resourceId={}, storagePath={}, storageId={}, storageType={}, auditStatus=0", 
                    resource.getResourceId(), storagePath, storageId, storageType);
            
            // 验证 resource 对象中的 storagePath 值
            log.info("更新前验证: resource.getStoragePath()={}, storagePath.length()={}, storagePath.isEmpty()={}", 
                    resource.getStoragePath(), 
                    resource.getStoragePath() != null ? resource.getStoragePath().length() : "null",
                    resource.getStoragePath() != null ? resource.getStoragePath().isEmpty() : "null");
            
            // 执行更新（使用自定义的 updateAirpResource 方法，确保 storage_path 字段能正确更新）
            int result = 0;
            try {
                result = airpResourceMapper.updateAirpResource(resource);
                log.info("资源记录更新执行完成: resourceId={}, 影响行数={}", task.getResourceId(), result);
                
                // 更新后立即查询验证
                if (result > 0) {
                    AirpResource updatedResource = airpResourceMapper.selectAirpResourceByResourceId(task.getResourceId());
                    if (updatedResource != null) {
                        log.info("更新后查询验证: resourceId={}, storagePath={}, storageId={}", 
                                updatedResource.getResourceId(), 
                                updatedResource.getStoragePath(), 
                                updatedResource.getStorageId());
                    } else {
                        log.warn("更新后查询不到资源记录: resourceId={}", task.getResourceId());
                    }
                }
                
                if (result == 0) {
                    log.warn("资源记录更新影响行数为0（可能记录已被删除或无变化）: resourceId={}, taskCode={}", 
                            task.getResourceId(), task.getTaskCode());
                }
            } catch (org.springframework.dao.DataAccessException dae) {
                log.error("数据库访问异常: resourceId={}, taskCode={}, errorType={}, error={}", 
                        task.getResourceId(), task.getTaskCode(), 
                        dae.getClass().getSimpleName(), dae.getMessage(), dae);
                throw new RuntimeException("数据库访问异常: " + dae.getMessage(), dae);
            } catch (Exception e) {
                log.error("更新资源记录时发生未知异常: resourceId={}, taskCode={}, errorType={}, error={}", 
                        task.getResourceId(), task.getTaskCode(), 
                        e.getClass().getSimpleName(), e.getMessage(), e);
                throw new RuntimeException("更新资源记录失败: " + e.getMessage(), e);
            }
            
            log.info("从任务更新资源记录成功: resourceId={}, taskCode={}, storagePath={}, auditStatus=待审核, result={}", 
                    task.getResourceId(), task.getTaskCode(), storagePath, result);
            
            return result;
            
        } catch (Exception e) {
            log.error("updateResourceFromTask方法执行失败: taskCode={}, resourceId={}, errorType={}, error={}", 
                    task.getTaskCode(), task.getResourceId(), 
                    e.getClass().getSimpleName(), e.getMessage(), e);
            throw e; // 重新抛出，让调用者的独立事务处理
        }
    }

    /**
     * 直接更新资源审核状态（不经过审核流程，用于系统内部状态更新）
     * 
     * @param resourceId  资源ID
     * @param auditStatus 审核状态
     * @return 影响的记录数
     */
    public int updateResourceStatusDirectly(Long resourceId, String auditStatus) {
        AirpResource resource = new AirpResource();
        resource.setResourceId(resourceId);
        resource.setAuditStatus(auditStatus);
        resource.setUpdateTime(new Date());
        return airpResourceMapper.updateById(resource);
    }

    /**
     * 更新资源记录的OSS信息（OSS上传成功后调用）
     * 
     * @param resourceId  资源ID
     * @param storagePath OSS存储路径
     * @param bucketName  OSS桶名称
     * @return 影响的记录数
     */
    public int updateResourceOssInfo(Long resourceId, String storagePath, String bucketName) {
        // 从存储路径中提取 storageId（最后一个路径段）
        String storageId = storagePath;
        if (storagePath != null && storagePath.contains("/")) {
            storageId = storagePath.substring(storagePath.lastIndexOf("/") + 1);
        }
        
        AirpResource resource = new AirpResource();
        resource.setResourceId(resourceId);
        resource.setStoragePath(storagePath);
        resource.setStorageId(storageId);
        resource.setUpdateTime(new Date());
        
        return airpResourceMapper.updateById(resource);
    }

    /**
     * 查询资源项目列表（文件夹+文件混合列表，支持分页排序）
     *
     * @param libraryId 资源库ID
     * @param query 查询条件
     * @return 分页结果（文件夹在前，文件在后）
     */
    public PageResult<ResourceItemVO> queryResourceItems(Long libraryId, ResourceItemsQueryRequest query)
    {
        try {
            // 启动分页（执行 count 查询以获取总数）
            PageHelper.startPage(query.getPage(), query.getPageSize(), true);
            
            // 构建查询参数
            Map<String, Object> params = new HashMap<>();
            params.put("resourceLibraryId", libraryId);
            params.put("parentId", query.getFolderId());
            params.put("searchKeyword", query.getKeyword());
            Long currentUserId = SecurityUtils.getUserId();
            params.put("userId", currentUserId != null ? String.valueOf(currentUserId) : null);
            
            // 添加项目类型过滤
            if (query.getItemType() != null && !query.getItemType().isEmpty()) {
                params.put("itemType", query.getItemType());
            }
            
            // 添加文件类型过滤（支持逗号分隔的 code）
            if (query.getFileType() != null && !query.getFileType().isEmpty()) {
                params.put("fileType", getExtensionsByFileTypes(query.getFileType()));
            }
            
            // 添加排序参数（传递给 Mapper XML 处理）
            if (query.getSortField() != null && !query.getSortField().isEmpty()) {
                params.put("sortField", mapSortField(query.getSortField()));
                params.put("sortOrder", query.getSortOrder() != null && query.getSortOrder() == 1 ? "DESC" : "ASC");
            }
            
            // 执行查询（返回实体列表）
            List<AirpViewResourceItem> list = airpResourceMapper.selectResourceItems(params);
            
            // 转换为 VO
            List<ResourceItemVO> voList = list.stream()
                    .map(this::convertEntityToResourceItemVO)
                    .collect(java.util.stream.Collectors.toList());
            
            // 包装为PageResult
            PageInfo<AirpViewResourceItem> pageInfo = new PageInfo<>(list);
            return PageResult.of(voList, pageInfo.getPageNum(), pageInfo.getPageSize(), pageInfo.getTotal());
        } catch (Exception e) {
            throw new RuntimeException("查询资源项目列表失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将 ResourceItemEntity 实体转换为 ResourceItemVO
     *
     * @param entity 资源项目实体（可能是文件或文件夹）
     * @return 资源项目VO
     */
    private ResourceItemVO convertEntityToResourceItemVO(AirpViewResourceItem entity) {
        if (entity == null) {
            return null;
        }

        ResourceItemVO vo = new ResourceItemVO();

        // 判断是文件夹还是文件：通过 itemType 字段判断
        boolean isFolder = "folder".equals(entity.getItemType());
        
        // 基础字段
        vo.setItemType(entity.getItemType() != null ? entity.getItemType() : (isFolder ? "folder" : "file"));
        vo.setItemId(entity.getItemId());
        vo.setItemName(entity.getItemName());
        vo.setParentId(entity.getParentId());
        vo.setItemPath(entity.getItemPath());
        vo.setResourceLibraryId(entity.getResourceLibraryId());
        vo.setStatus(entity.getStatus() != null ? entity.getStatus() : 
                    (entity.getDelFlag() != null && entity.getDelFlag().equals("0") ? "0" : "1"));
        
        if (!isFolder) {
            // 文件相关字段
            vo.setFileType(normalizeFileType(entity.getFileType()));
            vo.setFileSize(entity.getFileSize());
            vo.setOriginalFileName(entity.getOriginalFileName());
            
            // 审核相关字段
            vo.setAuditStatus(entity.getAuditStatus());
            
            // 转换审核人信息
            if (entity.getAuditBy() != null || entity.getAuditUser() != null) {
                UserInfoVO auditByVO = new UserInfoVO();
                auditByVO.setUserId(entity.getAuditBy());
                auditByVO.setUserName(entity.getAuditUser());
                vo.setAuditBy(auditByVO);
            }
            
            // 审核时间（Date -> String）
            if (entity.getAuditTime() != null) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                vo.setAuditTime(sdf.format(entity.getAuditTime()));
            }
            
            vo.setAuditRemark(entity.getAuditRemark());
            
            // 统计相关字段
            vo.setIsFavorite(entity.getIsFavorite());
            vo.setDownloadCount(entity.getDownloadCount());
            vo.setViewCount(entity.getViewCount());
            vo.setTagNames(entity.getTagNames());
        }
        
        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            entity.getCreateBy(),
            entity.getCreateUser(),
            entity.getCreateTime(),
            entity.getUpdateBy(),
            entity.getUpdateUser(),
            entity.getUpdateTime()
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
     * 从 Map 中获取 String 值
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 从 Map 中获取 Long 值
     */
    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 从 Map 中获取 Integer 值
     */
    private Integer getIntegerValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 从 Map 中获取 Date 值
     */
    private java.util.Date getDateValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof java.util.Date) {
            return (java.util.Date) value;
        }
        if (value instanceof java.sql.Timestamp) {
            return new java.util.Date(((java.sql.Timestamp) value).getTime());
        }
        if (value instanceof java.sql.Date) {
            return new java.util.Date(((java.sql.Date) value).getTime());
        }
        return null;
    }
    
    /**
     * 映射排序字段名（前端字段 -> 数据库字段）
     * @param sortField 前端字段名（驼峰格式）
     * @return 数据库字段名（下划线格式）
     */
    private String mapSortField(String sortField) {
        switch (sortField) {
            case "resourceName":
                return "item_name";
            case "fileType":
                return "file_type";
            case "fileSize":
                return "file_size";
            case "createTime":
                return "create_time";
            case "updateTime":
                return "update_time";
            default:
                return camelToUnderscore(sortField);
        }
    }
    
    /**
     * 分页查询资源项目（旧方法，保留兼容）
     *
     * @param params 查询参数
     * @return 资源项目列表
     */
    public List<AirpViewResourceItem> selectResourceItems(Map<String, Object> params)
    {
        return airpResourceMapper.selectResourceItems(params);
    }

    public List<Map<String, Object>> selectResourceComprehensiveSearch(Map<String, Object> params)
    {
        return airpResourceMapper.selectResourceComprehensiveSearch(params);
    }

    /**
     * 综合搜索资源（新版，支持分页和标签树，返回格式与"我的上传"一致）
     * 
     * @param request 综合搜索请求（包含range参数）
     * @return 分页结果（包含标签树，返回 AirpResource 列表）
     */
    public PageResult<AirpResource> comprehensiveSearchResources(ComprehensiveSearchRequest request) {
        try {
            // 启动分页
            PageHelper.startPage(request.getPage(), request.getPageSize());
            
            // 处理排序
            if (request.getSortField() != null && !request.getSortField().isEmpty()) {
                String orderBy = buildOrderByClause(request.getSortField(), request.getSortOrder());
                PageHelper.orderBy(orderBy);
            }
            
            // 构建查询参数
            Map<String, Object> params = new HashMap<>();
            // 兼容：前端已改为 keyword，这里同时传递 keyword 和 searchKeyword 以兼容不同的 Mapper 方法
            params.put("keyword", request.getKeyword());
            params.put("searchKeyword", request.getKeyword());
            params.put("catalogIds", request.getCatalogIds());
            params.put("tagIds", request.getTagIds());
            // range 参数暂时不使用，预留给后续扩展
            params.put("range", request.getRange());
            // 资源库ID列表（可为空）
            params.put("libraryIds", request.getLibraryIds());
            
            // 执行查询（使用新的方法，返回 AirpResource 列表）
            List<AirpResource> list = airpResourceMapper.selectAirpResourceListForComprehensiveSearch(params);
            
            // 获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            
            // 为了组装标签树和编目列表，仍需查询一次带标签/编目信息的数据
            List<Map<String, Object>> enrichedList = airpResourceMapper.selectResourceComprehensiveSearch(params);
            
            // 组装标签树和编目列表（从查询结果中提取）
            List<AirpTag> tags = buildTagTreeFromSearchResults(enrichedList);
            List<Map<String, Object>> catalogs = buildCatalogListFromSearchResults(enrichedList);
            
            // 构建返回结果
            PageResult<AirpResource> result = PageResult.of(
                list,
                request.getPage(),
                request.getPageSize(),
                pageInfo.getTotal()
            );
            
            // 添加标签树和编目列表到扩展数据中
            if (result.getExtData() == null) {
                result.setExtData(new HashMap<>());
            }
            result.getExtData().put("tags", tags);
            result.getExtData().put("catalogs", catalogs);
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("综合搜索资源失败: " + e.getMessage(), e);
        }
    }

    /**
     * 综合资源搜索（支持编目属性、标签、关键词）
     * 
     * @param request 搜索请求
     * @return 分页结果（仅包含资源列表，与"我的上传"格式一致）
     */
    public PageResult<AirpResource> compSearchResources(CompSearchRequest request) {
        try {
            // 启动分页
            PageHelper.startPage(request.getPage(), request.getPageSize());
            
            // 处理排序
            if (request.getSortField() != null && !request.getSortField().isEmpty()) {
                String orderBy = buildOrderByClause(request.getSortField(), request.getSortOrder());
                PageHelper.orderBy(orderBy);
            } else {
                // 默认按创建时间降序排列
                PageHelper.orderBy("r.create_time DESC");
            }
            
            // 构建查询参数
            Map<String, Object> params = new HashMap<>();

            params.put("keyword", request.getKeyword());
            params.put("catalogs", request.getCatalogs());
            params.put("tagIds", request.getTagIds());
            params.put("range", request.getRange());
            // 资源库ID列表（可为空）
            params.put("libraryIds", request.getLibraryIds());
            
            // 执行查询
            List<AirpResource> list = airpResourceMapper.selectResourcesForCompSearch(params);
            
            // 获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            
            // 构建返回结果（仅包含资源列表，不包含标签树和编目列表）
            PageResult<AirpResource> result = PageResult.of(
                list,
                request.getPage(),
                request.getPageSize(),
                pageInfo.getTotal()
            );
            
            return result;
        } catch (Exception e) {
            log.error("综合资源搜索失败: {}", e.getMessage(), e);
            throw new RuntimeException("综合资源搜索失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 从搜索结果中提取标签并构建树
     * 
     * @param searchResults 搜索结果列表
     * @return 标签树
     */
    private List<AirpTag> buildTagTreeFromSearchResults(List<Map<String, Object>> searchResults) {
        List<AirpTag> allTags = new ArrayList<>();
        Set<Long> tagIdSet = new HashSet<>();
        
        // 从搜索结果中提取所有标签ID和名称
        for (Map<String, Object> result : searchResults) {
            String tagIdsStr = (String) result.get("tag_ids");
            String tagNamesStr = (String) result.get("tag_names");
            
            if (tagIdsStr != null && !tagIdsStr.isEmpty() && 
                tagNamesStr != null && !tagNamesStr.isEmpty()) {
                
                String[] tagIds = tagIdsStr.split(",");
                String[] tagNames = tagNamesStr.split(",");
                
                for (int i = 0; i < tagIds.length && i < tagNames.length; i++) {
                    try {
                        Long tagId = Long.parseLong(tagIds[i].trim());
                        String tagName = tagNames[i].trim();
                        
                        if (!tagIdSet.contains(tagId)) {
                            AirpTag tag = new AirpTag();
                            tag.setTagId(tagId);
                            tag.setTagName(tagName);
                            tag.setParentId(0L);  // 默认为根节点
                            allTags.add(tag);
                            tagIdSet.add(tagId);
                        }
                    } catch (NumberFormatException e) {
                        // 忽略无效的ID
                    }
                }
            }
        }
        
        // 从数据库查询这些标签的完整信息（包含父子关系）
        if (!tagIdSet.isEmpty()) {
            List<AirpTag> fullTagInfo = new ArrayList<>();
            for (Long tagId : tagIdSet) {
                AirpTag tag = airpTagService.selectAirpTagByTagId(tagId);
                if (tag != null) {
                    fullTagInfo.add(tag);
                }
            }
            
            // 构建树形结构
            return airpTagService.buildTagTree(fullTagInfo);
        }
        
        return allTags;
    }
    
    /**
     * 从搜索结果中提取编目列表
     * 
     * @param searchResults 搜索结果列表
     * @return 编目列表
     */
    private List<Map<String, Object>> buildCatalogListFromSearchResults(List<Map<String, Object>> searchResults) {
        Map<Long, Map<String, Object>> catalogMap = new HashMap<>();
        
        // 从搜索结果中提取所有编目ID和名称
        for (Map<String, Object> result : searchResults) {
            String catalogIdsStr = (String) result.get("catalog_ids");
            String catalogNamesStr = (String) result.get("catalog_names");
            
            if (catalogIdsStr != null && !catalogIdsStr.isEmpty() && 
                catalogNamesStr != null && !catalogNamesStr.isEmpty()) {
                
                String[] catalogIds = catalogIdsStr.split(",");
                String[] catalogNames = catalogNamesStr.split(",");
                
                for (int i = 0; i < catalogIds.length && i < catalogNames.length; i++) {
                    try {
                        Long catalogId = Long.parseLong(catalogIds[i].trim());
                        String catalogName = catalogNames[i].trim();
                        
                        if (!catalogMap.containsKey(catalogId)) {
                            Map<String, Object> catalog = new HashMap<>();
                            catalog.put("catalogId", catalogId);
                            catalog.put("catalogName", catalogName);
                            catalog.put("count", 1);
                            catalogMap.put(catalogId, catalog);
                        } else {
                            // 累加计数
                            Map<String, Object> catalog = catalogMap.get(catalogId);
                            Integer count = (Integer) catalog.get("count");
                            catalog.put("count", count + 1);
                        }
                    } catch (NumberFormatException e) {
                        // 忽略无效的ID
                    }
                }
            }
        }
        
        return new ArrayList<>(catalogMap.values());
    }

    /**
     * 获取资源项目列表（分页）
     *
     * @param params 查询参数
     * @return 分页结果
     */
    public Object getResourceItems(Map<String, Object> params)
    {
        // TODO: 实现分页查询逻辑
        return null;
    }

    /**
     * 上传文件到指定的资源库和文件夹
     * 该方法会检查文件大小限制，生成唯一的存储ID，
     * 将文件上传到对象存储服务，并在数据库中创建相应记录
     *
     * @param file                上传的文件对象
     * @param resourceLibraryId   目标资源库ID
     * @param folderId            目标文件夹ID（null或0表示根目录）
     * @return 创建的资源文件对象
     * @throws RuntimeException 如果文件大小超过限制、上传失败或找不到目标文件夹
     */
    @ActivityLog(action = "RESOURCE_UPLOAD", targetType = "RESOURCE", targetIdSpEL = "#ret.resourceId", titleSpEL = "#ret.resourceName ?: #p0.originalFilename", detailSpEL = "'library=' + #p1 + ',folder=' + (#p2?:'')")
    public AirpResource uploadFile(MultipartFile file, Long resourceLibraryId, Long folderId)
    {
        String originalFilename = file.getOriginalFilename();
        String fileType = getFileType(originalFilename);
        
        // 1. 验证文件类型是否允许上传
        if (!isUploadAllowed(fileType)) {
            throw new RuntimeException("不支持的文件类型：" + fileType + "。允许的类型：" + 
                fileConfigProperties.getAllowedExtensionsDesc());
        }
        
        // 2. 验证文件大小是否超过限制
        if (isFileSizeExceeded(file.getSize())) {
            Integer maxSize = fileConfigProperties.getUpload().getMaxFileSize();
            throw new RuntimeException("文件大小超过限制：最大允许 " + maxSize + "MB");
        }
        
        // 3. 兼容旧的配置检查
        if (file.getSize() > getMaxFileSizeInBytes()) {
            throw new RuntimeException("文件大小超过限制：" + maxFileSize);
        }

        // 处理文件夹ID：如果为null或0，则查找根目录的folder_id
        Long actualFolderId = resolveTargetFolderId(folderId, resourceLibraryId);

        // 获取存储服务
        IFileStorageService storageService = fileStorageServiceFactory.getStorageService();

        String fileExtension = getFileExtension(originalFilename);

        // 生成存储ID：文件名_时间戳格式
        String baseStorageId = storageService.generateStorageId(originalFilename);
        String storageId = baseStorageId + fileExtension;  // 这就是上传到对象存储的实际文件名
        String storageType = storageService.getStorageType();

        // 获取父文件夹信息
        FolderInfo parentFolderInfo = getParentFolderInfo(actualFolderId);

        // 生成存储路径：基于父文件夹的storage_path + storageId
        String storagePath = buildStoragePath(parentFolderInfo.getStoragePath(), storageId);

        // 检查目标位置是否已存在同名文件，如果存在则自动重命名
        String resourceName = originalFilename;
        if (isExistsResource(resourceLibraryId, actualFolderId, originalFilename)) {
            resourceName = generateUniqueDisplayName(originalFilename, resourceLibraryId, actualFolderId, false);
            System.out.println("检测到同名文件，自动重命名：" + originalFilename + " → " + resourceName);
        }

        // 使用统一的存储路径上传文件
        try {
            // 去掉开头的/，因为对象存储服务不需要
            String objectStoragePath = convertToObjectStoragePath(storagePath);
            boolean uploadSuccess = storageService.uploadFile(objectStoragePath, file.getInputStream(), file.getContentType());

            if (!uploadSuccess) {
                throw new RuntimeException("文件上传到存储服务失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败：" + e.getMessage(), e);
        }

        // 构建文件路径，基于父文件夹的folder_path
        String filePath = buildFilePath(parentFolderInfo.getFolderPath(), originalFilename);

        // 创建资源记录
        AirpResource resource = new AirpResource();
        // 使用可能已重命名的名称
        resource.setResourceName(resourceName);
        resource.setOriginalFileName(originalFilename);
        resource.setFilePath(filePath);
        // 使用不含点号的文件类型
        resource.setFileType(fileType);
        resource.setFileSize(file.getSize());
        resource.setResourceLibraryId(resourceLibraryId);
        // 使用处理后的folder_id
        resource.setFolderId(actualFolderId);

        // 设置新的存储相关字段
        resource.setStorageId(storageId);
        resource.setStorageType(storageType);
        resource.setStoragePath(storagePath);
        resource.setParentStorageId(parentFolderInfo.getStorageId());

        // 待审核状态
        resource.setAuditStatus(AUDIT_STATUS_PENDING);
        // 默认不收藏
        resource.setIsFavorite(FAVORITE_NO);
        resource.setDownloadCount(0L);
        
        // 获取当前用户信息
        Date currentTime = new Date();
        
        // 设置创建者信息
        resource.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        resource.setCreateUser(SecurityUtils.getUsername());
        resource.setCreateTime(currentTime);
        
        // 设置更新者信息（新创建时，更新信息和创建信息相同）
        resource.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        resource.setUpdateUser(SecurityUtils.getUsername());
        resource.setUpdateTime(currentTime);

        insertAirpResource(resource);
        return resource;
    }
    
    /**
     * 从断点续传任务创建资源记录
     * 
     * <p>合并成功时调用：创建资源记录，状态为3=上传中，OSS信息为空</p>
     * <p>OSS上传成功后调用：更新资源记录的OSS信息，状态更新为0=待审核</p>
     * 
     * @param task 上传任务对象
     * @return 创建的资源记录
     */
    public AirpResource createResourceFromTask(com.airp.model.entity.upload.AirpFileUploadTask task) {
        
        // 从任务对象获取字段
        String fileName = task.getFileName();
        Long fileSize = task.getFileSize();
        String fileType = task.getFileType();
        Long resourceLibraryId = task.getBusinessId();
        Long folderId = task.getFolderId();
        
        // 处理文件夹ID：如果为null或0，则查找根目录的folder_id
        Long actualFolderId = resolveTargetFolderId(folderId, resourceLibraryId);
        
        // 获取存储服务
        IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
        String storageType = storageService.getStorageType();
        
        // 获取父文件夹信息
        FolderInfo parentFolderInfo = getParentFolderInfo(actualFolderId);
        
        // 生成临时 storageId（合并时还未上传OSS，实际 storageId 会在 OSS 上传成功后更新）
        String fileExtension = getFileExtension(fileName);
        String baseStorageId = storageService.generateStorageId(fileName);
        String storageId = baseStorageId + fileExtension;
        String parentStorageId = parentFolderInfo.getStorageId();
        
        // 检查目标位置是否已存在同名文件，如果存在则自动重命名
        String resourceName = fileName;
        if (isExistsResource(resourceLibraryId, actualFolderId, fileName)) {
            resourceName = generateUniqueDisplayName(fileName, resourceLibraryId, actualFolderId, false);
            log.info("检测到同名文件，自动重命名：{} → {}", fileName, resourceName);
        }
        
        // 构建文件路径，基于父文件夹的folder_path
        String filePath = buildFilePath(parentFolderInfo.getFolderPath(), fileName);
        
        // 创建资源记录
        AirpResource resource = new AirpResource();
        resource.setResourceName(resourceName);
        resource.setOriginalFileName(fileName);
        resource.setFilePath(filePath);
        // 使用传入的fileType，如果没有则从文件名提取
        String actualFileType = fileType;
        if (actualFileType == null || actualFileType.isEmpty()) {
            actualFileType = getFileType(fileName);
        }
        resource.setFileType(actualFileType);
        resource.setFileSize(fileSize);
        resource.setResourceLibraryId(resourceLibraryId);
        resource.setFolderId(actualFolderId);
        
        // 设置存储相关字段（合并时还未上传OSS，所以都为null或临时值）
        resource.setStorageId(storageId);
        resource.setStorageType(storageType);
        resource.setStoragePath(null); // 合并时还未上传OSS，肯定为null
        resource.setParentStorageId(parentStorageId);
        
        log.info("创建资源记录，设置 storageId: fileName={}, storageId={}, storageType={}", 
                fileName, storageId, storageType);
        
        // 上传中状态（OSS上传成功后，定时任务会更新为待审核状态）
        resource.setAuditStatus(AUDIT_STATUS_UPLOADING);
        // 默认不收藏
        resource.setIsFavorite(FAVORITE_NO);
        resource.setDownloadCount(0L);
        
        // 获取当前时间（作为默认值）
        Date currentTime = new Date();
        
        // 设置创建者信息（从任务对象获取）
        resource.setCreateBy(task.getCreateBy());
        resource.setCreateUser(task.getCreateUser());
        resource.setCreateTime(task.getCreateTime() != null ? task.getCreateTime() : currentTime);
        
        // 设置更新者信息（从任务对象获取，如果为空则使用创建者信息）
        resource.setUpdateBy(task.getUpdateBy() != null ? task.getUpdateBy() : task.getCreateBy());
        resource.setUpdateUser(task.getUpdateUser() != null ? task.getUpdateUser() : task.getCreateUser());
        resource.setUpdateTime(task.getUpdateTime() != null ? task.getUpdateTime() : (task.getCreateTime() != null ? task.getCreateTime() : currentTime));
        
        insertAirpResource(resource);
        log.info("从任务创建资源记录成功: resourceId={}, fileName={}, storageId={}, auditStatus={}", 
                resource.getResourceId(), fileName, resource.getStorageId(), resource.getAuditStatus());
        
        return resource;
    }

    /**
     * 下载文件（更新下载次数）
     * 该方法会查询资源信息并自动更新该资源的下载次数
     *
     * @param resourceId 资源ID
     * @return 资源文件对象，如果不存在则返回null
     */
    @ActivityLog(action = "RESOURCE_DOWNLOAD", targetType = "RESOURCE", targetIdSpEL = "#p0", titleSpEL = "'下载资源'")
    public AirpResource downloadFile(Long resourceId)
    {
        AirpResource resource = selectAirpResourceByResourceId(resourceId);
        if (resource != null) {
            // 更新下载次数
            airpResourceMapper.updateDownloadCount(resourceId);
        }
        return resource;
    }

    /**
     * 获取文件大小限制（字节）
     * 
     * @return 文件大小限制（字节）
     */
    private long getMaxFileSizeInBytes() {
        String size = maxFileSize.toUpperCase();
        if (size.endsWith(SIZE_UNIT_KB)) {
            return Long.parseLong(size.substring(0, size.length() - 2)) * BYTE_UNIT;
        } else if (size.endsWith(SIZE_UNIT_MB)) {
            return Long.parseLong(size.substring(0, size.length() - 2)) * BYTE_UNIT * BYTE_UNIT;
        } else if (size.endsWith(SIZE_UNIT_GB)) {
            return Long.parseLong(size.substring(0, size.length() - 2)) * BYTE_UNIT * BYTE_UNIT * BYTE_UNIT;
        } else {
            return Long.parseLong(size);
        }
    }

    /**
     * 获取文件扩展名（包含点号，用于存储ID生成）
     * 
     * @param filename 文件名
     * @return 文件扩展名（包含点号），如果没有扩展名则返回空字符串
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));  // 包含点号的扩展名
    }

    /**
     * 获取文件类型（不包含点号，用于文件类型判断）
     * 
     * @param filename 文件名
     * @return 文件类型（不包含点号），如果没有扩展名则返回空字符串
     */
    private String getFileType(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);  // 去掉点号的扩展名
    }

    /**
     * 递归更新子文件夹和子文件的路径
     * 当文件夹移动后，需要更新所有子文件夹的folder_path和子文件的file_path
     */
    private void updateSubFoldersAndFilesPaths(AirpResourceFolder parentFolder) {
        try {
            // 1. 更新直接子文件夹的folder_path和存储相关字段
            AirpResourceFolder queryFolder = new AirpResourceFolder();
            queryFolder.setParentFolderId(parentFolder.getFolderId());
            List<AirpResourceFolder> subFolders = airpResourceFolderMapper.selectAirpResourceFolderList(queryFolder);

            for (AirpResourceFolder subFolder : subFolders) {
                // 更新folder_path
                String newFolderPath = parentFolder.getFolderPath() + "/" + subFolder.getFolderName();
                subFolder.setFolderPath(newFolderPath);

                // 更新存储相关字段（保持原有的storage_id，只更新storage_path和parent_storage_id）
                String newStoragePath = parentFolder.getStoragePath() + "/" + subFolder.getStorageId();
                String newParentStorageId = parentFolder.getStorageId();

                subFolder.setStoragePath(newStoragePath);
                subFolder.setParentStorageId(newParentStorageId);

                airpResourceFolderMapper.updateAirpResourceFolder(subFolder);

                // 递归更新子文件夹的子文件夹
                updateSubFoldersAndFilesPaths(subFolder);
            }

            // 2. 更新直接子文件的file_path和存储相关字段
            List<AirpResource> subFiles = airpResourceMapper.selectAirpResourceByFolderId(parentFolder.getFolderId());
            for (AirpResource subFile : subFiles) {
                // 更新file_path
                String newFilePath = parentFolder.getFolderPath() + "/" + subFile.getOriginalFileName();
                subFile.setFilePath(newFilePath);

                // 更新存储相关字段（保持原有的storage_id，只更新storage_path和parent_storage_id）
                String newStoragePath = parentFolder.getStoragePath() + "/" + subFile.getStorageId();
                String newParentStorageId = parentFolder.getStorageId();

                subFile.setStoragePath(newStoragePath);
                subFile.setParentStorageId(newParentStorageId);

                airpResourceMapper.updateAirpResource(subFile);
            }

        } catch (Exception e) {
            System.err.println("更新子文件夹和文件路径失败：" + e.getMessage());
            throw new RuntimeException("更新子文件夹和文件路径失败", e);
        }
    }

    /**
     * 查找根目录的文件夹ID
     */
    private Long findRootFolderId(Long resourceLibraryId) {
        // 从数据库查询指定资源库ID的根目录文件夹
        List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(resourceLibraryId);

        if (rootFolders != null && !rootFolders.isEmpty()) {
            // 返回第一个根目录文件夹的ID
            return rootFolders.get(0).getFolderId();
        }

        // 如果没有找到根目录，抛出异常
        throw new RuntimeException("未找到资源库根目录：" + resourceLibraryId);
    }

    /**
     * 构建文件夹路径
     *
     * @param folder 文件夹对象
     * @return 文件夹路径
     */
    private String buildFolderPath(AirpResourceFolder folder) {
        StringBuilder pathBuilder = new StringBuilder();

        if (folder.getParentFolderId() != null) {
            // 递归构建父文件夹路径
            AirpResourceFolder parentFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folder.getParentFolderId());
            if (parentFolder != null) {
                String parentPath = buildFolderPath(parentFolder);
                pathBuilder.append(parentPath).append("/");
            }
        }

        pathBuilder.append(folder.getFolderName());
        return pathBuilder.toString();
    }

    /**
     * 在文件存储中创建目录
     *
     * @param path 目录路径
     * @return 是否创建成功
     */
    private boolean createStorageDirectory(String path) {
        try {
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            boolean dirCreated = storageService.createDirectory(path);

            if (dirCreated) {
                System.out.println("文件存储目录创建成功: " + path);
            } else {
                System.err.println("文件存储目录创建失败: " + path);
            }

            return dirCreated;
        } catch (Exception e) {
            System.err.println("文件存储目录创建异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }

    /**
     * 上传文件到存储服务
     *
     * @param storagePath 存储路径
     * @param file 文件对象
     * @return 是否上传成功
     */
    private boolean uploadFileToStorage(String storagePath, MultipartFile file) {
        try {
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();

            try (InputStream inputStream = file.getInputStream()) {
                boolean uploadSuccess = storageService.uploadFile(storagePath, inputStream, file.getContentType());

                if (uploadSuccess) {
                    System.out.println("文件上传到存储服务成功: " + storagePath);
                } else {
                    System.err.println("文件上传到存储服务失败: " + storagePath);
                }

                return uploadSuccess;
            }
        } catch (Exception e) {
            System.err.println("文件上传到存储服务异常: " + storagePath + ", 错误: " + e.getMessage());
            return false;
        }
    }

    @ActivityLog(action = "RESOURCE_RENAME", targetType = "RESOURCE", targetIdSpEL = "#p0", titleSpEL = "'重命名'", detailSpEL = "#p1 + '->' + #p2")
    public int renameFile(Long fileId, String oldName, String newName, Long resourceLibraryId) {
        try {
            // 1. 查询文件信息
            AirpResource resource = airpResourceMapper.selectAirpResourceByResourceId(fileId);
            if (resource == null) {
                throw new RuntimeException("文件不存在：" + fileId);
            }

            // 2. 验证新名称是否已存在（使用精确匹配）
            if (isExistsResource(resource.getResourceLibraryId(), resource.getFolderId(), newName)) {
                throw new RuntimeException("文件名已存在：" + newName);
            }

            // 3. 获取父文件夹信息以更新file_path
            AirpResourceFolder parentFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(resource.getFolderId());
            if (parentFolder == null) {
                throw new RuntimeException("父文件夹不存在：" + resource.getFolderId());
            }

            // 4. 更新数据库中的文件名称和路径（只修改逻辑名称，不修改存储相关字段）
            resource.setResourceName(newName);
            // original_file_name保持不变，仍为原始文件名

            // 更新file_path（基于父文件夹的folder_path）
            String newFilePath = buildFilePath(parentFolder.getFolderPath(), newName);
            resource.setFilePath(newFilePath);

            // 设置更新时间和更新人，确保数据库记录能正确反映变更
            resource.setUpdateTime(new Date());

            resource.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
            resource.setUpdateUser(SecurityUtils.getUsername());

            int updateResult = airpResourceMapper.updateAirpResource(resource);

            if (updateResult <= 0) {
                throw new RuntimeException("数据库更新失败");
            }

            System.out.println("文件重命名成功：" + oldName + " → " + newName);
            return 1;

        } catch (Exception e) {
            System.err.println("文件重命名失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 移动资源（文件或文件夹）
     * 
     * @param resourceId      资源ID
     * @param resourceType    资源类型（file/folder）
     * @param targetFolderId  目标文件夹ID
     * @param targetLibraryId 目标资源库ID
     * @param sourceLibraryId 源资源库ID
     * @return 操作结果（1表示成功）
     */
    @ActivityLog(action = "RESOURCE_MOVE", targetType = "RESOURCE", targetIdSpEL = "#p0", titleSpEL = "'移动资源'", detailSpEL = "'toFolder=' + #p2 + ',toLibrary=' + #p3")
    public int moveResource(Long resourceId, String resourceType, Long targetFolderId, Long targetLibraryId, Long sourceLibraryId) {
        try {
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();

            if (RESOURCE_TYPE_FILE.equals(resourceType)) {
                // 移动文件
                return moveFile(resourceId, targetFolderId, targetLibraryId, sourceLibraryId, storageService);
            } else if (RESOURCE_TYPE_FOLDER.equals(resourceType)) {
                // 移动文件夹
                return moveFolder(resourceId, targetFolderId, targetLibraryId, sourceLibraryId, storageService);
            } else {
                throw new RuntimeException("不支持的资源类型：" + resourceType);
            }
        } catch (Exception e) {
            System.err.println("移动资源失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 复制资源（文件或文件夹）
     * 
     * @param resourceId      资源ID
     * @param resourceType    资源类型（file/folder）
     * @param targetFolderId  目标文件夹ID
     * @param targetLibraryId 目标资源库ID
     * @param sourceLibraryId 源资源库ID
     * @return 操作结果（1表示成功）
     */
    @ActivityLog(action = "RESOURCE_COPY", targetType = "RESOURCE", targetIdSpEL = "#p0", titleSpEL = "'复制资源'", detailSpEL = "'toFolder=' + #p2 + ',toLibrary=' + #p3")
    public int copyResource(Long resourceId, String resourceType, Long targetFolderId, Long targetLibraryId, Long sourceLibraryId) {
        try {
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();

            if (RESOURCE_TYPE_FILE.equals(resourceType)) {
                // 复制文件
                return copyFile(resourceId, targetFolderId, targetLibraryId, sourceLibraryId, storageService);
            } else if (RESOURCE_TYPE_FOLDER.equals(resourceType)) {
                // 复制文件夹
                return copyFolder(resourceId, targetFolderId, targetLibraryId, sourceLibraryId, storageService);
            } else {
                throw new RuntimeException("不支持的资源类型：" + resourceType);
            }
        } catch (Exception e) {
            System.err.println("复制资源失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 移动文件
     * 
     * @param resourceId      资源ID  
     * @param targetFolderId  目标文件夹ID
     * @param targetLibraryId 目标资源库ID
     * @param sourceLibraryId 源资源库ID
     * @param storageService  存储服务
     * @return 操作结果（1表示成功）
     */
    private int moveFile(Long resourceId, Long targetFolderId, Long targetLibraryId, Long sourceLibraryId, IFileStorageService storageService) {
        try {
            // 1. 查询源文件信息
            AirpResource sourceResource = airpResourceMapper.selectAirpResourceByResourceId(resourceId);
            if (sourceResource == null) {
                throw new RuntimeException("源文件不存在：" + resourceId);
            }

            // 2. 获取目标文件夹信息
            AirpResourceFolder targetFolder = getTargetFolder(targetFolderId, targetLibraryId);

            // 3. 检查目标位置是否已存在同名文件，如果存在则自动重命名
            String newResourceName = sourceResource.getResourceName();
            if (isExistsResource(targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), sourceResource.getResourceName())) {
                newResourceName = generateUniqueDisplayName(sourceResource.getResourceName(), targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), false);
            }

            // 4. 生成新的存储ID和路径（文件移动总是生成新的时间戳storage_id）
            String fileExtension = getFileExtension(sourceResource.getOriginalFileName());
            String baseNewStorageId = storageService.generateStorageId(sourceResource.getOriginalFileName());
            String newStorageId = baseNewStorageId + fileExtension;  // 新文件名_时间戳 + 扩展名
            String newStorageType = storageService.getStorageType();

            // 基于目标文件夹的storage_path + 新的storageId生成新的文件存储路径
            String newStoragePath = buildStoragePath(targetFolder.getStoragePath(), newStorageId);

            // 5. 在存储服务中移动文件
            boolean moveSuccess;

            // 获取源文件的当前存储路径
            String sourceStoragePath = null;
            if (sourceResource.getStoragePath() != null && !sourceResource.getStoragePath().isEmpty()) {
                // 如果源文件有storage_path，使用它
                sourceStoragePath = sourceResource.getStoragePath();
            }

            String sourceOSPath = convertToObjectStoragePath(sourceStoragePath);
            String targetOSPath = convertToObjectStoragePath(newStoragePath);

            moveSuccess = storageService.moveFile(sourceOSPath, targetOSPath);

            if (!moveSuccess) {
                throw new RuntimeException("存储文件移动失败");
            }

            // 6. 更新数据库中的文件信息
            sourceResource.setFolderId(targetFolder.getFolderId());
            sourceResource.setResourceLibraryId(targetFolder.getResourceLibraryId());
            sourceResource.setResourceName(newResourceName);  // 使用新的资源名称（可能已自动重命名）
            sourceResource.setStorageId(newStorageId);
            sourceResource.setStorageType(newStorageType);
            sourceResource.setStoragePath(newStoragePath);
            sourceResource.setParentStorageId(targetFolder.getStorageId());

            // 更新file_path，基于目标文件夹的folder_path
            String newFilePath = buildFilePath(targetFolder.getFolderPath(), sourceResource.getOriginalFileName());
            sourceResource.setFilePath(newFilePath);

            sourceResource.setUpdateTime(new Date());
            sourceResource.setRemark("被移动的资源");

            int updateResult = airpResourceMapper.updateAirpResource(sourceResource);
            if (updateResult <= 0) {
                // 如果数据库更新失败，回滚存储操作（移回原位置）
                storageService.moveFile(targetOSPath, sourceOSPath);
                throw new RuntimeException("数据库更新失败");
            }

            System.out.println("文件移动成功：" + sourceResource.getResourceName());
            return 1;

        } catch (Exception e) {
            System.err.println("移动文件失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 移动文件夹
     */
    private int moveFolder(Long folderId, Long targetFolderId, Long targetLibraryId, Long sourceLibraryId, IFileStorageService storageService) {
        try {
            // 1. 查询源文件夹信息
            AirpResourceFolder sourceFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folderId);
            if (sourceFolder == null) {
                throw new RuntimeException("源文件夹不存在：" + folderId);
            }

            // 2. 获取目标文件夹信息
            AirpResourceFolder targetFolder = null;
            if (targetFolderId == null || targetFolderId == 0) {
                // 如果是根目录，需要根据目标资源库类型获取根目录
                if (targetLibraryId == null) {
                    throw new RuntimeException("目标资源库ID不能为空");
                }
                // 根据targetLibraryId获取资源库信息
                AirpResourceLibrary targetLibrary = airpResourceLibraryService.selectAirpResourceLibraryByLibraryId(targetLibraryId);
                if (targetLibrary == null) {
                    throw new RuntimeException("目标资源库不存在：" + targetLibraryId);
                }

                // 查找目标资源库的根目录（parent_folder_id为NULL的记录）
                List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(targetLibrary.getLibraryId());
                if (rootFolders == null || rootFolders.isEmpty()) {
                    throw new RuntimeException("目标资源库根目录不存在：" + targetLibrary.getLibraryId());
                }
                targetFolder = rootFolders.get(0); // 取第一个根目录
            } else {
                targetFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(targetFolderId);
                if (targetFolder == null) {
                    throw new RuntimeException("目标文件夹不存在：" + targetFolderId);
                }
            }

            // 3. 检查目标位置是否已存在同名文件夹，如果存在则自动重命名
            String newFolderName = sourceFolder.getFolderName();
            if(isExistsResourceFolder(targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), sourceFolder.getFolderName())){
                newFolderName = generateUniqueFolderDisplayName(sourceFolder.getFolderName(), targetFolder.getResourceLibraryId(), targetFolder.getFolderId());
            }

            // 4. 生成新的存储ID和路径（文件夹移动总是生成新的时间戳storage_id）
            String newStorageId = storageService.generateStorageId(sourceFolder.getFolderName());
            String newStorageType = storageService.getStorageType();

            // 基于目标文件夹的storage_path生成新的文件夹存储路径
            String newStoragePath;
            if (targetFolder.getStoragePath() != null) {
                newStoragePath = targetFolder.getStoragePath() + "/" + newStorageId;
            } else {
                // 如果目标文件夹没有storage_path，使用默认方式
                newStoragePath = "/" + newStorageId;
            }

            // 5. 获取源文件夹的当前存储路径并在对象存储中移动文件夹
            String sourceStoragePath = null;
            if (sourceFolder.getStoragePath() != null && !sourceFolder.getStoragePath().isEmpty()) {
                // 如果源文件夹有storage_path，使用它
                sourceStoragePath = sourceFolder.getStoragePath();
            }

            // 转换为对象存储路径（去掉开头的/，并确保文件夹路径以/结尾）
            String sourceOSPath = convertToObjectStoragePath(sourceStoragePath);
            String targetOSPath = convertToObjectStoragePath(newStoragePath);
            if (!sourceOSPath.endsWith("/")) {
                sourceOSPath += "/";
            }
            if (!targetOSPath.endsWith("/")) {
                targetOSPath += "/";
            }

            boolean moveSuccess = storageService.moveDirectory(sourceOSPath, targetOSPath);
            if (!moveSuccess) {
                throw new RuntimeException("存储文件夹移动失败");
            }

            //　记录修改之前的SourceLibraryId
            Long oldSourceLibraryId = sourceFolder.getResourceLibraryId();

            // 6. 更新数据库中的文件夹信息
            sourceFolder.setParentFolderId(targetFolder.getFolderId());
            sourceFolder.setResourceLibraryId(targetFolder.getResourceLibraryId());
            sourceFolder.setFolderName(newFolderName);  // 使用新的文件夹名称（可能已自动重命名）
            sourceFolder.setStorageId(newStorageId);
            sourceFolder.setStorageType(newStorageType);
            sourceFolder.setStoragePath(newStoragePath);
            sourceFolder.setParentStorageId(targetFolder.getStorageId());

            // 更新folder_path，基于目标文件夹的folder_path
            String newFolderPath;
            if (targetFolder.getFolderPath() != null) {
                newFolderPath = targetFolder.getFolderPath() + "/" + newFolderName;
            } else {
                newFolderPath = "/" + newFolderName;
            }
            sourceFolder.setFolderPath(newFolderPath);

            sourceFolder.setUpdateTimeLocal(LocalDateTime.now());

            int updateResult = airpResourceFolderMapper.updateAirpResourceFolder(sourceFolder);
            if (updateResult <= 0) {
                // 如果数据库更新失败，回滚对象存储操作（移回原位置）
                storageService.moveDirectory(targetOSPath, sourceOSPath);
                throw new RuntimeException("数据库更新失败");
            }

            // 7. 递归更新所有子文件夹和子文件的路径（这个必须始终执行，因为folder_path改变了）
            updateSubFoldersAndFilesPaths(sourceFolder);

            // 8. 检查是否跨资源库移动，如果是则更新子文件夹和子文件的ResourceLibraryType
            if (!oldSourceLibraryId.equals(targetFolder.getResourceLibraryId())) {
                System.out.println("检测到跨资源库移动，开始更新子文件夹和子文件的ResourceLibraryType");

                // 更新子文件夹的ResourceLibraryType
                int subFoldersUpdateCount = airpResourceFolderMapper.updateSubFoldersResourceLibraryType(folderId, targetFolder.getResourceLibraryId());
                System.out.println("更新了 " + subFoldersUpdateCount + " 个子文件夹的ResourceLibraryType");

                // 更新子文件的ResourceLibraryType
                int subResourcesUpdateCount = airpResourceMapper.updateSubResourcesResourceLibraryType(folderId, targetFolder.getResourceLibraryId());
                System.out.println("更新了 " + subResourcesUpdateCount + " 个子文件的ResourceLibraryType");
            }

            System.out.println("文件夹移动成功：" + sourceFolder.getFolderName());
            return 1;

        } catch (Exception e) {
            System.err.println("移动文件夹失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 复制文件
     */
    private int copyFile(Long resourceId, Long targetFolderId, Long targetLibraryId, Long sourceLibraryId, IFileStorageService storageService) {
        try {
            // 1. 查询源文件信息
            AirpResource sourceResource = airpResourceMapper.selectAirpResourceByResourceId(resourceId);
            if (sourceResource == null) {
                throw new RuntimeException("源文件不存在：" + resourceId);
            }

            // 2. 获取目标文件夹信息
            AirpResourceFolder targetFolder = null;
            if (targetFolderId == null || targetFolderId == 0) {
                // 如果是根目录，需要根据目标资源库类型获取根目录
                if (targetLibraryId == null) {
                    throw new RuntimeException("目标资源库ID不能为空");
                }
                // 根据targetLibraryId获取资源库信息
                AirpResourceLibrary targetLibrary = airpResourceLibraryService.selectAirpResourceLibraryByLibraryId(targetLibraryId);
                if (targetLibrary == null) {
                    throw new RuntimeException("目标资源库不存在：" + targetLibraryId);
                }

                // 查找目标资源库的根目录（parent_folder_id为NULL的记录）
                List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(targetLibrary.getLibraryId());
                if (rootFolders == null || rootFolders.isEmpty()) {
                    throw new RuntimeException("目标资源库根目录不存在：" + targetLibrary.getLibraryId());
                }
                // 取第一个根目录
                targetFolder = rootFolders.get(0);
            } else {
                targetFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(targetFolderId);
                if (targetFolder == null) {
                    throw new RuntimeException("目标文件夹不存在：" + targetFolderId);
                }
            }

            // 3. 检查目标位置是否已存在同名文件，如果存在则自动重命名
            String newResourceName = sourceResource.getResourceName();
            boolean hasConflict = isExistsResource(targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), sourceResource.getResourceName());
            if (hasConflict) {
                newResourceName = generateUniqueDisplayName(sourceResource.getResourceName(), targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), false);
            }

            // 4. 生成新的存储ID和路径（文件复制总是生成新的时间戳storage_id）
            String fileExtension = getFileExtension(sourceResource.getOriginalFileName());
            String baseNewStorageId = storageService.generateStorageId(sourceResource.getOriginalFileName());
            // 新文件名_时间戳 + 扩展名
            String newStorageId = baseNewStorageId + fileExtension;
            String newStorageType = storageService.getStorageType();
            String newFileName = sourceResource.getOriginalFileName();

            // 4. 基于目标文件夹的storage_path + 新的storageId生成新的文件存储路径
            String newStoragePath;
            if (targetFolder.getStoragePath() != null) {
                newStoragePath = targetFolder.getStoragePath() + "/" + newStorageId;
            } else {
                // 如果目标文件夹没有storage_path，使用默认方式
                newStoragePath = "/" + newStorageId;
            }

            // 5. 获取源文件的当前存储路径并在对象存储中复制文件
            // 注意：前面已经做过同名检查和自动重命名（第1354-1359行），这里不需要再次检查
            String sourceStoragePath = sourceResource.getStoragePath();

            // 转换为对象存储路径（去掉开头的/）
            String sourceOSPath = sourceStoragePath.startsWith("/") ? sourceStoragePath.substring(1) : sourceStoragePath;
            String targetOSPath = newStoragePath.startsWith("/") ? newStoragePath.substring(1) : newStoragePath;

            boolean copySuccess = storageService.copyFile(sourceOSPath, targetOSPath);
            if (!copySuccess) {
                throw new RuntimeException("存储文件复制失败");
            }

            // ７. 在数据库中创建新的文件记录
            AirpResource newResource = new AirpResource();
            newResource.setResourceName(newResourceName);  // 使用新的资源名称（可能已自动重命名）
            newResource.setOriginalFileName(sourceResource.getOriginalFileName());

            // 基于目标文件夹的folder_path生成file_path
            String newFilePath;
            if (targetFolder.getFolderPath() != null) {
                newFilePath = targetFolder.getFolderPath() + "/" + newFileName;
            } else {
                newFilePath = "/" + newFileName;
            }
            newResource.setFilePath(newFilePath);
            newResource.setFileSize(sourceResource.getFileSize());
            newResource.setFileType(sourceResource.getFileType());
            newResource.setFolderId(targetFolder.getFolderId());
            newResource.setResourceLibraryId(targetFolder.getResourceLibraryId());

            // 设置新的存储相关字段
            newResource.setStorageId(newStorageId);
            newResource.setStorageType(newStorageType);
            newResource.setStoragePath(newStoragePath);
            newResource.setParentStorageId(targetFolder.getStorageId());

            //同步审核信息
            newResource.setAuditStatus(sourceResource.getAuditStatus());
            newResource.setAuditBy(sourceResource.getAuditBy());
            newResource.setAuditByName(sourceResource.getAuditByName());
            newResource.setAuditTime(sourceResource.getAuditTime());
            newResource.setAuditRemark(sourceResource.getAuditRemark());
            newResource.setCreateTime(new Date());
            newResource.setUpdateTime(new Date());
            newResource.setCreateBy(sourceResource.getCreateBy());
            newResource.setCreateUser(sourceResource.getCreateUser());
            newResource.setUpdateBy(sourceResource.getUpdateBy());
            newResource.setUpdateUser(sourceResource.getUpdateUser());
            newResource.setRemark("被复制的资源");

            int insertResult = airpResourceMapper.insertAirpResource(newResource);
            if (insertResult <= 0) {
                // 如果数据库插入失败，删除对象存储中的文件
                storageService.deleteFile(targetOSPath);
                throw new RuntimeException("数据库插入失败");
            }

            System.out.println("文件复制成功：" + sourceResource.getResourceName() + " → " + newFileName);
            return 1;

        } catch (Exception e) {
            System.err.println("复制文件失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 复制文件夹
     */
    private int copyFolder(Long folderId, Long targetFolderId, Long targetLibraryId, Long sourceLibraryId, IFileStorageService storageService) {
        try {
            // 1. 查询源文件夹信息
            AirpResourceFolder sourceFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folderId);
            if (sourceFolder == null) {
                throw new RuntimeException("源文件夹不存在：" + folderId);
            }

            // 2. 获取目标文件夹信息
            AirpResourceFolder targetFolder = null;
            if (targetFolderId == null || targetFolderId == 0) {
                // 如果是根目录，需要根据目标资源库类型获取根目录
                if (targetLibraryId == null) {
                    throw new RuntimeException("目标资源库ID不能为空");
                }
                // 根据targetLibraryId获取资源库信息
                AirpResourceLibrary targetLibrary = airpResourceLibraryService.selectAirpResourceLibraryByLibraryId(targetLibraryId);
                if (targetLibrary == null) {
                    throw new RuntimeException("目标资源库不存在：" + targetLibraryId);
                }

                // 查找目标资源库的根目录（parent_folder_id为NULL的记录）
                List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(targetLibrary.getLibraryId());
                if (rootFolders == null || rootFolders.isEmpty()) {
                    throw new RuntimeException("目标资源库根目录不存在：" + targetLibrary.getLibraryId());
                }
                targetFolder = rootFolders.get(0); // 取第一个根目录
            } else {
                targetFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(targetFolderId);
                if (targetFolder == null) {
                    throw new RuntimeException("目标文件夹不存在：" + targetFolderId);
                }
            }

            // 3. 检查目标位置是否已存在同名文件夹，如果存在则自动重命名
            String newFolderName = sourceFolder.getFolderName();
            boolean hasConflict = isExistsResourceFolder(targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), sourceFolder.getFolderName());
            if (hasConflict) {
                newFolderName = generateUniqueFolderDisplayName(sourceFolder.getFolderName(), targetFolder.getResourceLibraryId(), targetFolder.getFolderId());
            }

            // 4. 生成新的存储ID和路径（文件夹复制总是生成新的时间戳storage_id）
            String newStorageId = storageService.generateStorageId(sourceFolder.getFolderName());
            String newStorageType = storageService.getStorageType();

            // 4. 构建源路径和目标路径，使用新的storage_path方式
            String sourcePath = sourceFolder.getStoragePath();

            // 目标路径使用新的storage_id
            String targetPath = targetFolder.getStoragePath() + "/" + newStorageId;

            // 5. 不需要检查重名，因为已经有了自动重命名逻辑

            // 6. 在对象存储中创建目标文件夹（不复制内容，内容会通过逐个文件复制）
            String targetOSPath = convertToObjectStoragePath(targetPath);
            if (!targetOSPath.endsWith("/")) {
                targetOSPath += "/";
            }

            System.out.println("创建目标文件夹: " + targetOSPath);
            boolean createSuccess = storageService.createDirectory(targetOSPath);
            if (!createSuccess) {
                throw new RuntimeException("对象存储目标文件夹创建失败");
            }

            // 7. 在数据库中创建新的文件夹记录
            AirpResourceFolder newFolder = new AirpResourceFolder();
            newFolder.setFolderName(newFolderName);
            newFolder.setParentFolderId(targetFolder.getFolderId());
            newFolder.setResourceLibraryId(targetFolder.getResourceLibraryId());

            // 设置文件夹层级
            if (targetFolder.getFolderLevel() != null) {
                newFolder.setFolderLevel(targetFolder.getFolderLevel() + 1);
            } else {
                newFolder.setFolderLevel(1);
            }

            // 构建文件夹路径，基于目标文件夹的folder_path
            String newFolderPath;
            if (targetFolder.getFolderPath() != null) {
                newFolderPath = targetFolder.getFolderPath() + "/" + newFolderName;
            } else {
                newFolderPath = "/" + newFolderName;
            }
            newFolder.setFolderPath(newFolderPath);

            // 设置新的存储相关字段
            newFolder.setStorageId(newStorageId);
            newFolder.setStorageType(newStorageType);
            newFolder.setStoragePath(targetPath);
            newFolder.setParentStorageId(targetFolder.getStorageId());

            newFolder.setStatus("0"); // 正常状态
            newFolder.setCreateTimeLocal(LocalDateTime.now());
            newFolder.setUpdateTimeLocal(LocalDateTime.now());
            newFolder.setCreateBy(sourceFolder.getCreateBy());
            newFolder.setUpdateBy(sourceFolder.getUpdateBy());

            int insertResult = airpResourceFolderMapper.insertAirpResourceFolder(newFolder);
            if (insertResult <= 0) {
                // 如果数据库插入失败，删除对象存储中的文件夹
                storageService.deleteDirectory(targetPath);
                throw new RuntimeException("数据库插入失败");
            }

            // 8. 复制文件夹内的所有资源文件
            copyFolderResources(folderId, newFolder.getFolderId(), targetFolder.getResourceLibraryId(), storageService);

            // 9. 递归复制子文件夹
            copySubFolders(folderId, newFolder.getFolderId(), targetFolder.getResourceLibraryId(), storageService);

            System.out.println("文件夹复制成功：" + sourceFolder.getFolderName() + " → " + newFolderName);
            return 1;

        } catch (Exception e) {
            System.err.println("复制文件夹失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 复制文件夹内的所有资源文件
     */
    private void copyFolderResources(Long sourceFolderId, Long targetFolderId, Long targetResourceLibraryId, IFileStorageService storageService) {
        try {
            // 获取目标文件夹信息
            AirpResourceFolder targetFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(targetFolderId);
            if (targetFolder == null) {
                throw new RuntimeException("目标文件夹不存在：" + targetFolderId);
            }

            // 查询源文件夹内的所有资源文件
            AirpResource queryResource = new AirpResource();
            queryResource.setFolderId(sourceFolderId);
            List<AirpResource> sourceResources = airpResourceMapper.selectAirpResourceList(queryResource);

            if (sourceResources != null && !sourceResources.isEmpty()) {
                System.out.println("发现 " + sourceResources.size() + " 个资源文件需要复制");

                for (AirpResource sourceResource : sourceResources) {
                    try {
                        // 检查目标位置是否已存在同名文件，如果存在则自动重命名
                        String newResourceName = sourceResource.getResourceName();
                        boolean hasConflict = isExistsResource(targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), sourceResource.getResourceName());
                        if (hasConflict) {
                            newResourceName = generateUniqueDisplayName(sourceResource.getResourceName(), targetFolder.getResourceLibraryId(), targetFolder.getFolderId(), false);
                        }

                        // 生成新的存储ID和相关字段（总是生成新的时间戳storage_id）
                        String fileExtension = getFileExtension(sourceResource.getOriginalFileName());
                        String baseNewStorageId = storageService.generateStorageId(sourceResource.getOriginalFileName());
                        String newStorageId = baseNewStorageId + fileExtension;
                        String newStorageType = storageService.getStorageType();

                        // 构建新的存储路径：{目标文件夹storage_path}/{新storage_id}
                        String newStoragePath;
                        if (targetFolder.getStoragePath() != null) {
                            newStoragePath = targetFolder.getStoragePath() + "/" + newStorageId;
                        } else {
                            newStoragePath = "/" + newStorageId;
                        }

                        // 构建源路径（用于对象存储复制，虽然当前被注释掉了）
                        String sourcePath = sourceResource.getStoragePath();

                        // 在对象存储中复制文件，使用新的storage_id作为文件名
                        String sourceStoragePath = sourcePath.startsWith("/") ? sourcePath.substring(1) : sourcePath;
                        String targetStoragePath = newStoragePath.startsWith("/") ? newStoragePath.substring(1) : newStoragePath;

                        System.out.println("复制文件: " + sourceStoragePath + " -> " + targetStoragePath);
                        boolean copySuccess = storageService.copyFile(sourceStoragePath, targetStoragePath);
                        if (!copySuccess) {
                            System.err.println("对象存储文件复制失败：" + sourceResource.getResourceName());
                            continue;
                        }

                        // 在数据库中创建新的文件记录
                        AirpResource newResource = new AirpResource();
                        newResource.setResourceName(newResourceName);  // 使用新的资源名称（可能已自动重命名）
                        newResource.setOriginalFileName(sourceResource.getOriginalFileName());

                        // 基于目标文件夹的folder_path生成file_path
                        String newFilePath;
                        if (targetFolder.getFolderPath() != null) {
                            newFilePath = targetFolder.getFolderPath() + "/" + sourceResource.getOriginalFileName();
                        } else {
                            newFilePath = "/" + sourceResource.getOriginalFileName();
                        }
                        newResource.setFilePath(newFilePath);

                        newResource.setFileSize(sourceResource.getFileSize());
                        newResource.setFileType(sourceResource.getFileType());
                        newResource.setFolderId(targetFolderId);
                        newResource.setResourceLibraryId(targetResourceLibraryId);

                        // 设置新的存储相关字段
                        newResource.setStorageId(newStorageId);
                        newResource.setStorageType(newStorageType);
                        newResource.setStoragePath(newStoragePath);
                        newResource.setParentStorageId(targetFolder.getStorageId());
                        newResource.setAuditStatus(sourceResource.getAuditStatus());
                        newResource.setAuditBy(sourceResource.getAuditBy());
                        newResource.setAuditByName(sourceResource.getAuditByName());
                        newResource.setAuditTime(sourceResource.getAuditTime());
                        newResource.setAuditRemark(sourceResource.getAuditRemark());
                        newResource.setIsFavorite("0"); // 复制后的文件默认不收藏
                        newResource.setDownloadCount(0L); // 复制后的文件下载次数重置为0
                        newResource.setViewCount(0L); // 复制后的文件查看次数重置为0

                        Date currentDate = new Date();
                        newResource.setCreateTime(currentDate);
                        newResource.setUpdateTime(currentDate);

                        newResource.setCreateBy(sourceResource.getCreateBy());
                        newResource.setUpdateBy(sourceResource.getUpdateBy());

                        int insertResult = airpResourceMapper.insertAirpResource(newResource);
                        if (insertResult <= 0) {
                            // 如果数据库插入失败，删除对象存储中的文件
                            targetStoragePath = convertToObjectStoragePath(newStoragePath);
                            storageService.deleteFile(targetStoragePath);
                            System.err.println("数据库插入失败：" + sourceResource.getResourceName());
                            continue;
                        }

                        System.out.println("资源文件复制成功：" + sourceResource.getResourceName() + " → " + newResourceName);

                    } catch (Exception e) {
                        System.err.println("复制资源文件失败：" + sourceResource.getResourceName() + ", 错误：" + e.getMessage());
                        // 继续复制其他文件，不因为单个文件失败而中断整个过程
                    }
                }
            } else {
                System.out.println("源文件夹内没有资源文件需要复制");
            }

        } catch (Exception e) {
            System.err.println("复制文件夹资源失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 递归复制子文件夹
     */
    private void copySubFolders(Long sourceParentFolderId, Long targetParentFolderId, Long targetResourceLibraryId, IFileStorageService storageService) {
        try {
            // 获取目标父文件夹信息
            AirpResourceFolder targetParentFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(targetParentFolderId);
            if (targetParentFolder == null) {
                throw new RuntimeException("目标父文件夹不存在：" + targetParentFolderId);
            }

            // 查询源父文件夹下的所有子文件夹
            AirpResourceFolder queryFolder = new AirpResourceFolder();
            queryFolder.setParentFolderId(sourceParentFolderId);
            List<AirpResourceFolder> subFolders = airpResourceFolderMapper.selectAirpResourceFolderList(queryFolder);

            if (subFolders != null && !subFolders.isEmpty()) {
                System.out.println("发现 " + subFolders.size() + " 个子文件夹需要复制");

                for (AirpResourceFolder subFolder : subFolders) {
                    try {
                        // 检查目标位置是否已存在同名文件夹，如果存在则自动重命名
                        String newSubFolderName = subFolder.getFolderName();
                        boolean hasConflict = isExistsResourceFolder(targetParentFolder.getResourceLibraryId(), targetParentFolder.getFolderId(), subFolder.getFolderName());
                        if (hasConflict) {
                            newSubFolderName = generateUniqueFolderDisplayName(subFolder.getFolderName(), targetParentFolder.getResourceLibraryId(), targetParentFolder.getFolderId());
                        }

                        // 在对象存储中创建子文件夹（总是生成新的时间戳storage_id）
                        String subFolderStorageId = storageService.generateStorageId(subFolder.getFolderName());
                        String subFolderStorageType = storageService.getStorageType();
                        String subFolderStoragePath = targetParentFolder.getStoragePath() + "/" + subFolderStorageId;

                        String targetSubOSPath = convertToObjectStoragePath(subFolderStoragePath);
                        if (!targetSubOSPath.endsWith("/")) {
                            targetSubOSPath += "/";
                        }

                        // 保存路径用于错误处理
                        String targetSubPath = targetSubOSPath;

                        System.out.println("创建子文件夹: " + targetSubOSPath);
                        boolean createSuccess = storageService.createDirectory(targetSubOSPath);
                        if (!createSuccess) {
                            System.err.println("对象存储子文件夹创建失败：" + subFolder.getFolderName());
                            continue;
                        }

                        // 在数据库中创建新的子文件夹记录
                        AirpResourceFolder newSubFolder = new AirpResourceFolder();
                        newSubFolder.setFolderName(newSubFolderName);
                        newSubFolder.setParentFolderId(targetParentFolderId);
                        newSubFolder.setResourceLibraryId(targetResourceLibraryId);

                        // 设置文件夹层级
                        if (targetParentFolder.getFolderLevel() != null) {
                            newSubFolder.setFolderLevel(targetParentFolder.getFolderLevel() + 1);
                        } else {
                            newSubFolder.setFolderLevel(1);
                        }

                        // 构建文件夹路径，基于目标父文件夹的folder_path
                        String newSubFolderPath;
                        if (targetParentFolder.getFolderPath() != null) {
                            newSubFolderPath = targetParentFolder.getFolderPath() + "/" + newSubFolderName;
                        } else {
                            newSubFolderPath = "/" + newSubFolderName;
                        }
                        newSubFolder.setFolderPath(newSubFolderPath);

                        // 设置新的存储相关字段（使用前面生成的值）
                        newSubFolder.setStorageId(subFolderStorageId);
                        newSubFolder.setStorageType(subFolderStorageType);
                        newSubFolder.setStoragePath(subFolderStoragePath);
                        newSubFolder.setParentStorageId(targetParentFolder.getStorageId());

                        newSubFolder.setStatus("0"); // 正常状态
                        newSubFolder.setCreateTimeLocal(LocalDateTime.now());
                        newSubFolder.setUpdateTimeLocal(LocalDateTime.now());
                        newSubFolder.setCreateBy(subFolder.getCreateBy());
                        newSubFolder.setUpdateBy(subFolder.getUpdateBy());

                        int insertResult = airpResourceFolderMapper.insertAirpResourceFolder(newSubFolder);
                        if (insertResult <= 0) {
                            // 如果数据库插入失败，删除对象存储中的文件夹
                            storageService.deleteDirectory(targetSubPath);
                            System.err.println("数据库插入失败：" + subFolder.getFolderName());
                            continue;
                        }

                        // 复制子文件夹内的资源文件
                        copyFolderResources(subFolder.getFolderId(), newSubFolder.getFolderId(), targetResourceLibraryId, storageService);

                        // 递归复制子文件夹的子文件夹
                        copySubFolders(subFolder.getFolderId(), newSubFolder.getFolderId(), targetResourceLibraryId, storageService);

                        System.out.println("子文件夹复制成功：" + subFolder.getFolderName() + " → " + newSubFolderName);

                    } catch (Exception e) {
                        System.err.println("复制子文件夹失败：" + subFolder.getFolderName() + ", 错误：" + e.getMessage());
                        // 继续复制其他子文件夹，不因为单个子文件夹失败而中断整个过程
                    }
                }
            } else {
                System.out.println("源文件夹下没有子文件夹需要复制");
            }

        } catch (Exception e) {
            System.err.println("复制子文件夹失败：" + e.getMessage());
            throw e;
        }
    }

    /**
     * 判断是否存在相同文件资源（使用精确匹配）
     * @param resourceLibraryId 资源库ID
     * @param folderId 文件夹ID
     * @param resourceName 资源名称
     * @return true表示存在同名资源，false表示不存在
     */
    private boolean isExistsResource(Long resourceLibraryId, long folderId, String resourceName) {
        // 使用精确匹配查询，而不是模糊匹配
        List<AirpResource> existingResources = airpResourceMapper.selectAirpResourceByExactName(
            resourceLibraryId, folderId, resourceName);
        return existingResources != null && !existingResources.isEmpty();
    }

    /**
     * 判断是否存在相同文件夹资源（使用精确匹配）
     * @param resourceLibraryId 资源库ID
     * @param folderId 父文件夹ID
     * @param folderName 文件夹名称
     * @return true表示存在同名文件夹，false表示不存在
     */
    private boolean isExistsResourceFolder(Long resourceLibraryId, long folderId, String folderName) {
        // 使用精确匹配查询，而不是模糊匹配
        List<AirpResourceFolder> existingFolders = airpResourceFolderMapper.selectAirpResourceFolderByExactName(
            resourceLibraryId, folderId, folderName);
        return existingFolders != null && !existingFolders.isEmpty();
    }

    /**
     * 批量下载资源
     *
     * @param resourceIds 资源ID数组
     * @return 下载信息Map（包含下载流和文件名）
     */
    public Map<String, Object> batchDownloadResources(Long[] resourceIds) {
        log.info("开始批量下载，资源ID数组: {}", Arrays.toString(resourceIds));
        
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 获取并验证资源列表
            List<AirpResource> resources = fetchAndValidateResources(resourceIds);
            
            if (resources.isEmpty()) {
                return buildErrorResult("没有找到有效的资源文件");
            }

            log.info("找到的有效资源数量: {}", resources.size());

            // 2. 根据资源数量选择不同的下载策略
            if (resources.size() == 1) {
                return downloadSingleFile(resources.get(0));
            } else {
                return downloadMultipleFilesAsZip(resources);
            }

        } catch (Exception e) {
            log.error("批量下载服务异常: {}, 异常消息: {}", e.getClass().getName(), e.getMessage(), e);
            return buildErrorResult("批量下载失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    /**
     * 获取并验证资源列表
     *
     * @param resourceIds 资源ID数组
     * @return 有效的资源列表
     */
    private List<AirpResource> fetchAndValidateResources(Long[] resourceIds) {
        List<AirpResource> resources = new ArrayList<>();
        
        for (Long resourceId : resourceIds) {
            log.debug("查询资源ID: {}", resourceId);
            AirpResource resource = selectAirpResourceByResourceId(resourceId);
            
            if (resource != null) {
                log.debug("找到资源: {}, 路径: {}", resource.getResourceName(), resource.getFilePath());
                resources.add(resource);
                updateDownloadCountSafely(resourceId);
            } else {
                log.warn("未找到资源，ID: {}", resourceId);
            }
        }
        
        return resources;
    }

    /**
     * 安全地更新下载次数（失败不影响主流程）
     *
     * @param resourceId 资源ID
     */
    private void updateDownloadCountSafely(Long resourceId) {
        try {
            airpResourceMapper.updateDownloadCount(resourceId);
        } catch (Exception e) {
            log.warn("更新下载次数失败，资源ID: {}, 错误: {}", resourceId, e.getMessage());
        }
    }

    /**
     * 单个文件下载（不压缩，返回原文件）
     *
     * @param resource 资源对象
     * @return 下载信息Map
     */
    private Map<String, Object> downloadSingleFile(AirpResource resource) {
        log.info("单个文件下载模式，直接返回原文件");
        
        try {
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            log.debug("获取存储服务: {}", storageService.getClass().getSimpleName());

            String actualStoragePath = getActualStoragePath(resource);
            log.debug("实际存储路径: {}", actualStoragePath);

            InputStream fileStream = storageService.downloadFile(actualStoragePath);
            log.debug("下载文件流: {}", fileStream != null ? "成功" : "失败");

            if (fileStream == null) {
                log.error("文件流为空，下载失败");
                return buildErrorResult("文件下载失败: 无法获取文件流");
            }

            log.info("单个文件下载准备完成，文件名: {}, 大小: {} 字节", 
                    resource.getOriginalFileName(), resource.getFileSize());

            return buildSuccessResult(
                    fileStream,
                    resource.getOriginalFileName(),
                    getContentType(resource.getFileType()),
                    resource.getFileSize()
            );

        } catch (Exception e) {
            log.error("单个文件下载异常: {}", e.getMessage(), e);
            return buildErrorResult("文件下载失败: " + e.getMessage());
        }
    }

    /**
     * 多个文件下载（打包成ZIP）
     *
     * @param resources 资源列表
     * @return 下载信息Map
     */
    private Map<String, Object> downloadMultipleFilesAsZip(List<AirpResource> resources) {
        log.info("多个文件下载模式，打包成ZIP，文件数量: {}", resources.size());
        
        try (ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
             ZipOutputStream zipOut = new ZipOutputStream(zipOutputStream)) {

            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            int successCount = 0;

            // 将所有文件打包到ZIP中
            for (AirpResource resource : resources) {
                if (addFileToZip(zipOut, storageService, resource)) {
                    successCount++;
                }
            }

            zipOut.finish();

            // 生成ZIP文件名
            String zipFileName = BATCH_DOWNLOAD_PREFIX + System.currentTimeMillis() + ZIP_EXTENSION;
            byte[] zipBytes = zipOutputStream.toByteArray();

            log.info("批量下载ZIP打包完成，文件名: {}, 成功打包: {}/{} 个文件，总大小: {} 字节", 
                    zipFileName, successCount, resources.size(), zipBytes.length);

            return buildSuccessResult(
                    new ByteArrayInputStream(zipBytes),
                    zipFileName,
                    CONTENT_TYPE_ZIP,
                    (long) zipBytes.length
            );

        } catch (Exception e) {
            log.error("打包ZIP文件异常: {}", e.getMessage(), e);
            return buildErrorResult("打包ZIP文件失败: " + e.getMessage());
        }
    }

    /**
     * 将单个文件添加到ZIP压缩包
     *
     * @param zipOut ZIP输出流
     * @param storageService 存储服务
     * @param resource 资源对象
     * @return 是否成功添加
     */
    private boolean addFileToZip(ZipOutputStream zipOut, IFileStorageService storageService, AirpResource resource) {
        try {
            String actualStoragePath = getActualStoragePath(resource);
            InputStream fileStream = storageService.downloadFile(actualStoragePath);

            if (fileStream == null) {
                log.warn("无法获取文件流，跳过文件: {}", resource.getOriginalFileName());
                return false;
            }

            // 创建ZIP条目
            ZipEntry zipEntry = new ZipEntry(resource.getOriginalFileName());
            zipOut.putNextEntry(zipEntry);

            // 将文件内容写入ZIP
            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = fileStream.read(buffer)) >= 0) {
                zipOut.write(buffer, 0, length);
            }

            zipOut.closeEntry();
            fileStream.close();
            
            log.debug("成功添加文件到ZIP: {}", resource.getOriginalFileName());
            return true;

        } catch (Exception e) {
            log.error("处理文件失败: {}, 错误: {}", resource.getOriginalFileName(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * 构建成功响应结果
     *
     * @param stream 文件流
     * @param filename 文件名
     * @param contentType 内容类型
     * @param size 文件大小
     * @return 结果Map
     */
    private Map<String, Object> buildSuccessResult(InputStream stream, String filename, String contentType, Long size) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("stream", stream);
        result.put("filename", filename);
        result.put("contentType", contentType);
        result.put("size", size);
        return result;
    }

    /**
     * 构建错误响应结果
     *
     * @param message 错误消息
     * @return 结果Map
     */
    private Map<String, Object> buildErrorResult(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        return result;
    }

    /**
     * 获取资源的实际存储路径
     *
     * @param resource 资源对象
     * @return 实际存储路径
     */
    private String getActualStoragePath(AirpResource resource) {
        // 优先使用新的storage_path字段
        String storagePath = resource.getStoragePath();
        // 去掉开头的/，因为对象存储路径不需要开头的/
        String actualPath = convertToObjectStoragePath(storagePath);

        System.out.println("资源ID: " + resource.getResourceId() +
                ", 数据库storage_path: " + resource.getStoragePath() +
                ", 实际存储路径: " + actualPath);

        return actualPath;
    }

    /**
     * 获取资源文件的下载流
     *
     * @param resourceId 资源ID
     * @return 文件输入流
     */
    public InputStream getResourceDownloadStream(Long resourceId) {
        try {
            AirpResource resource = selectAirpResourceByResourceId(resourceId);
            if (resource == null) {
                return null;
            }

            // 构建正确的存储路径
            String actualStoragePath = getActualStoragePath(resource);

            // 从存储服务获取文件流
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            return storageService.downloadFile(actualStoragePath);

        } catch (Exception e) {
            System.err.println("获取资源下载流失败，资源ID: " + resourceId + ", 错误: " + e.getMessage());
            return null;
        }
    }

    /**
     * 资源库概览：每个资源库的资源总数与最近资源时间
     */
    public List<Map<String, Object>> getLibraryOverview() {
        return airpResourceMapper.selectLibraryOverview();
    }

    /**
     * 判断文件类型是否允许上传
     *
     * @param fileType 文件类型（扩展名）
     * @return true表示允许上传，false表示不允许
     */
    public boolean isUploadAllowed(String fileType) {
        return fileConfigProperties.isUploadAllowed(fileType);
    }

    /**
     * 判断文件大小是否超过限制
     *
     * @param fileSizeBytes 文件大小（字节）
     * @return true表示超过限制，false表示未超过
     */
    public boolean isFileSizeExceeded(long fileSizeBytes) {
        return fileConfigProperties.isFileSizeExceeded(fileSizeBytes);
    }

    /**
     * 判断文件是否可预览
     *
     * @param fileType 文件类型（扩展名）
     * @return true表示可预览，false表示不可预览
     */
    public boolean isPreviewableFile(String fileType) {
        return fileConfigProperties.isPreviewable(fileType);
    }

    /**
     * 根据文件类型获取Content-Type
     *
     * @param fileType 文件类型
     * @return Content-Type
     */
    private String getContentType(String fileType) {
        if (fileType == null || fileType.isEmpty()) {
            return CONTENT_TYPE_BINARY;
        }
        
        String lowerType = fileType.toLowerCase();
        
        // 使用配置文件中的预览文件类型判断
        if (fileConfigProperties.isPreviewable(lowerType)) {
            // 根据文件类型返回对应的Content-Type
            switch (lowerType) {
                case "pdf":
                    return CONTENT_TYPE_PDF;
                case "doc":
                case "docx":
                    return CONTENT_TYPE_DOC;
                case "xls":
                case "xlsx":
                    return CONTENT_TYPE_EXCEL;
                case "ppt":
                case "pptx":
                    return CONTENT_TYPE_PPT;
                case "txt":
                case "md":
                case "log":
                    return CONTENT_TYPE_TEXT;
                case "jpg":
                case "jpeg":
                    return CONTENT_TYPE_JPEG;
                case "png":
                    return CONTENT_TYPE_PNG;
                case "gif":
                case "bmp":
                case "webp":
                    return CONTENT_TYPE_GIF;
                case "mp4":
                case "avi":
                case "mov":
                case "wmv":
                case "flv":
                    return CONTENT_TYPE_MP4;
                case "mp3":
                case "wav":
                case "flac":
                case "aac":
                    return CONTENT_TYPE_MP3;
                default:
                    return CONTENT_TYPE_BINARY;
            }
        }
        
        // 不可预览的文件类型返回二进制类型
        return CONTENT_TYPE_BINARY;
    }

    // ========== 辅助方法和内部类 ==========

    /**
     * 文件夹信息内部类
     */
    @Getter
    private static class FolderInfo {
        private String storageId;
        private String storagePath;
        private String folderPath;
        private boolean isLibraryRootFolder;

        public FolderInfo(String storageId, String storagePath, String folderPath, boolean isLibraryRootFolder) {
            this.storageId = storageId;
            this.storagePath = storagePath;
            this.folderPath = folderPath;
            this.isLibraryRootFolder = isLibraryRootFolder;
        }
    }

    /**
     * 解析目标文件夹ID
     * 如果传入的文件夹ID为null或0，则查找资源库的根目录
     * 
     * @param folderId 文件夹ID
     * @param resourceLibraryId 资源库ID
     * @return 实际的文件夹ID
     */
    private Long resolveTargetFolderId(Long folderId, Long resourceLibraryId) {
        if (folderId == null || folderId == 0) {
            Long rootFolderId = findRootFolderId(resourceLibraryId);
            if (rootFolderId == null) {
                throw new RuntimeException("未找到资源库根目录：" + resourceLibraryId);
            }
            return rootFolderId;
        }
        return folderId;
    }

    /**
     * 获取父文件夹信息
     * 
     * @param folderId 文件夹ID
     * @return 文件夹信息对象
     */
    private FolderInfo getParentFolderInfo(Long folderId) {
        String parentStorageId = null;
        String parentStoragePath = null;
        String parentFolderPath = null;
        boolean isLibraryRootFolder = false;

        if (folderId != null) {
            AirpResourceFolder folder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folderId);
            if (folder != null) {
                parentStorageId = folder.getStorageId();
                parentStoragePath = folder.getStoragePath();
                parentFolderPath = folder.getFolderPath();
                // 检查是否是资源库根文件夹（storagePath格式为 /{storage_id}）
                if (parentStoragePath != null && parentStoragePath.matches("^/[^/]+$")) {
                    isLibraryRootFolder = true;
                }
            }
        }

        return new FolderInfo(parentStorageId, parentStoragePath, parentFolderPath, isLibraryRootFolder);
    }

    /**
     * 构建存储路径
     * 
     * @param parentStoragePath 父级存储路径
     * @param storageId 存储ID
     * @return 完整的存储路径
     */
    private String buildStoragePath(String parentStoragePath, String storageId) {
        if (parentStoragePath != null) {
            return parentStoragePath + PATH_SEPARATOR + storageId;
        } else {
            return PATH_SEPARATOR + storageId;
        }
    }

    /**
     * 构建文件路径
     * 
     * @param parentFolderPath 父级文件夹路径
     * @param filename 文件名
     * @return 完整的文件路径
     */
    private String buildFilePath(String parentFolderPath, String filename) {
        if (parentFolderPath != null) {
            return parentFolderPath + PATH_SEPARATOR + filename;
        } else {
            return PATH_SEPARATOR + filename;
        }
    }

    /**
     * 转换为对象存储路径（去掉开头的斜杠）
     * 
     * @param storagePath 存储路径
     * @return 对象存储路径
     */
    private String convertToObjectStoragePath(String storagePath) {
        return storagePath.startsWith(PATH_SEPARATOR) ? storagePath.substring(1) : storagePath;
    }

    /**
     * 获取目标文件夹信息
     * 处理根目录和普通目录的情况
     * 
     * @param targetFolderId 目标文件夹ID
     * @param targetLibraryId 目标资源库ID
     * @return 目标文件夹对象
     */
    private AirpResourceFolder getTargetFolder(Long targetFolderId, Long targetLibraryId) {
        if (targetFolderId == null || targetFolderId == 0) {
            // 如果是根目录，需要根据目标资源库类型获取根目录
            if (targetLibraryId == null) {
                throw new RuntimeException("目标资源库ID不能为空");
            }
            // 根据targetLibraryId获取资源库信息
            AirpResourceLibrary targetLibrary = airpResourceLibraryService.selectAirpResourceLibraryByLibraryId(targetLibraryId);
            if (targetLibrary == null) {
                throw new RuntimeException("目标资源库不存在：" + targetLibraryId);
            }

            // 查找目标资源库的根目录（parent_folder_id为NULL的记录）
            List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(targetLibrary.getLibraryId());
            if (rootFolders == null || rootFolders.isEmpty()) {
                throw new RuntimeException("目标资源库根目录不存在：" + targetLibrary.getLibraryId());
            }
            return rootFolders.get(0); // 取第一个根目录
        } else {
            AirpResourceFolder targetFolder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(targetFolderId);
            if (targetFolder == null) {
                throw new RuntimeException("目标文件夹不存在：" + targetFolderId);
            }
            return targetFolder;
        }
    }
    
    /**
     * 生成唯一的显示名称（自动重命名）
     * @param originalName 原始名称
     * @param resourceLibraryId 资源库ID
     * @param parentFolderId 父文件夹ID
     * @param isFolder 是否为文件夹
     * @return 唯一的显示名称
     */
    private String generateUniqueDisplayName(String originalName, Long resourceLibraryId, Long parentFolderId, boolean isFolder) {
        if (isFolder) {
            // 文件夹重命名逻辑保持不变
            String baseName = originalName;
            int counter = 2;
            String newName = baseName + "-(2)";
            
            while (isExistsResourceFolder(resourceLibraryId, parentFolderId, newName)) {
                counter++;
                newName = baseName + "-(" + counter + ")";
            }
            return newName;
        } else {
            // 文件重命名逻辑：在文件名和扩展名之间插入序号
            String fileName = originalName;
            String fileExtension = "";
            
            // 分离文件名和扩展名
            int lastDotIndex = fileName.lastIndexOf(".");
            if (lastDotIndex > 0) {
                fileName = originalName.substring(0, lastDotIndex);
                fileExtension = originalName.substring(lastDotIndex);
            }
            
            int counter = 2;
            String newName = fileName + "-(" + counter + ")" + fileExtension;
            
            while (isExistsResource(resourceLibraryId, parentFolderId, newName)) {
                counter++;
                newName = fileName + "-(" + counter + ")" + fileExtension;
            }
            return newName;
        }
    }
    
    /**
     * 生成唯一的文件夹显示名称（自动重命名）
     * @param originalName 原始名称
     * @param resourceLibraryId 资源库ID
     * @param parentFolderId 父文件夹ID
     * @return 唯一的文件夹显示名称
     */
    private String generateUniqueFolderDisplayName(String originalName, Long resourceLibraryId, Long parentFolderId) {
        String baseName = originalName;
        int counter = 2;
        String newName = baseName + "-(2)";
        
        while (isExistsResourceFolder(resourceLibraryId, parentFolderId, newName)) {
            counter++;
            newName = baseName + "-(" + counter + ")";
        }
        return newName;
    }
    
    /**
     * 根据文件类型代码列表获取所有对应的文件扩展名
     * 
     * @param fileTypeCodes 文件类型代码列表（如：["document", "image", "video"]）
     * @return 所有对应的文件扩展名列表（如：["pdf", "doc", "docx", "jpg", "png", "mp4"]）
     */
    private List<String> getExtensionsByFileTypes(List<String> fileTypeCodes) {
        List<String> allExtensions = new ArrayList<>();
        
        // 如果参数为空，返回空列表
        if (fileTypeCodes == null || fileTypeCodes.isEmpty()) {
            return allExtensions;
        }
        
        // 获取配置文件中的所有文件类型
        List<FileTypeProperties.FileType> configFileTypes = fileTypeProperties.getFileTypes();
        if (configFileTypes == null || configFileTypes.isEmpty()) {
            return allExtensions;
        }
        
        // 遍历传入的文件类型代码列表
        for (String code : fileTypeCodes) {
            if (code == null || code.trim().isEmpty()) {
                continue;
            }
            
            // 在配置中查找匹配的文件类型
            for (FileTypeProperties.FileType fileType : configFileTypes) {
                if (code.equalsIgnoreCase(fileType.getCode())) {
                    // 找到匹配的类型，获取其扩展名列表
                    List<String> extensions = fileType.getExtensions();
                    if (extensions != null && !extensions.isEmpty()) {
                        // 添加到结果列表中（去重）
                        for (String ext : extensions) {
                            if (!allExtensions.contains(ext)) {
                                allExtensions.add(ext);
                            }
                        }
                    }
                    break; // 找到匹配项后跳出内层循环
                }
            }
        }
        
        return allExtensions;
    }

    // ========== Controller 业务逻辑下沉方法 ==========

    /**
     * 批量收藏/取消收藏资源
     *
     * @param resourceIds 资源ID列表
     * @param favorite 是否收藏（true收藏，false取消收藏）
     * @param userId 用户ID
     * @return 操作结果 Map（包含 successCount、failCount、message）
     */
    public Map<String, Object> batchFavoriteResources(List<Long> resourceIds, Boolean favorite, Long userId) {
        log.info("批量{}资源，资源数量: {}, userId: {}", favorite ? "收藏" : "取消收藏", resourceIds.size(), userId);
        
        int successCount = 0;
        int failCount = 0;
        
        for (Long resourceId : resourceIds) {
            try {
                int result = 0;
                
                if (favorite) {
                    // 收藏：插入收藏记录
                    AirpResource resource = selectAirpResourceByResourceId(resourceId);
                    if (resource != null) {
                        result = airpResourceFavoriteService.addFavorite(
                            userId, 
                            resourceId,
                            "file",
                            resource.getResourceName(),
                            resource.getFilePath(),
                            resource.getResourceLibraryId(),
                            null,
                            resource.getFileType(),
                            resource.getFileSize()
                        );
                        if (result >= 0) {
                            // result = 0 表示已收藏，也算成功
                            successCount++;
                        } else {
                            failCount++;
                        }
                    } else {
                        failCount++;
                        log.warn("收藏失败：资源不存在，resourceId: {}", resourceId);
                    }
                } else {
                    // 取消收藏：删除收藏记录
                    result = airpResourceFavoriteService.cancelFavorite(userId, resourceId, "file");
                    // 可能记录不存在，也算成功
                    successCount++;
                }
            } catch (Exception e) {
                failCount++;
                log.error("操作资源收藏失败，resourceId: {}, error: {}", resourceId, e.getMessage(), e);
            }
        }
        
        log.info("批量{}资源完成，成功: {}, 失败: {}", favorite ? "收藏" : "取消收藏", successCount, failCount);
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        
        if (successCount > 0 || failCount == 0) {
            String action = favorite ? "收藏" : "取消收藏";
            String message = String.format("%s完成：成功%d个", action, successCount);
            if (failCount > 0) {
                message += String.format("，失败%d个", failCount);
            }
            result.put("success", true);
            result.put("message", message);
        } else {
            result.put("success", false);
            result.put("message", "操作失败");
        }
        
        return result;
    }

    /**
     * 批量归档/取消归档资源（包含审核状态检查）
     *
     * @param resourceIds 资源ID列表
     * @param archived 是否归档（true归档，false取消归档）
     * @param updateBy 更新人
     * @return 操作结果 Map（包含 successCount、failCount、notApprovedCount、message）
     */
    public Map<String, Object> batchArchiveResources(List<Long> resourceIds, Boolean archived, String updateBy) {
        log.info("批量{}资源，资源数量: {}, updateBy: {}", archived ? "归档" : "取消归档", resourceIds.size(), updateBy);
        
        String archiveStatus = archived ? "1" : "0";
        int successCount = 0;
        int failCount = 0;
        int notApprovedCount = 0;  // 统计未审核通过的资源数量
        
        for (Long resourceId : resourceIds) {
            try {
                AirpResource resource = selectAirpResourceByResourceId(resourceId);
                if (resource == null) {
                    failCount++;
                    log.warn("资源不存在，resourceId: {}", resourceId);
                    continue;
                }
                
                // 如果是归档操作，检查审核状态
                if (archived) {
                    // 只有审核通过（audit_status = "1"）的资源才能归档
                    if (!"1".equals(resource.getAuditStatus())) {
                        notApprovedCount++;
                        failCount++;
                        String auditStatusDesc = getAuditStatusDescription(resource.getAuditStatus());
                        log.warn("资源未审核通过，不能归档。resourceId: {}, resourceName: {}, auditStatus: {}", 
                                resourceId, resource.getResourceName(), auditStatusDesc);
                        continue;
                    }
                }
                
                // 更新归档状态
                resource.setArchiveStatus(archiveStatus);
                resource.setUpdateBy(updateBy);
                // 设置更新用户和更新时间
                String updateUser = SecurityUtils.getUsername();
                if (updateUser == null || updateUser.isEmpty()) {
                    updateUser = updateBy;
                }
                resource.setUpdateUser(updateUser);
                resource.setUpdateTime(new Date());
                
                int result = updateAirpResource(resource);
                if (result > 0) {
                    successCount++;
                } else {
                    failCount++;
                }
            } catch (Exception e) {
                failCount++;
                log.error("更新资源归档状态失败，resourceId: {}, error: {}", resourceId, e.getMessage(), e);
            }
        }
        
        log.info("批量{}资源完成，成功: {}, 失败: {}, 未审核通过: {}", 
                archived ? "归档" : "取消归档", successCount, failCount, notApprovedCount);
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("notApprovedCount", notApprovedCount);
        
        // 构建返回消息
        String action = archived ? "归档" : "取消归档";
        
        if (successCount > 0) {
            String message = String.format("%s完成：成功%d个", action, successCount);
            if (notApprovedCount > 0) {
                message += String.format("，跳过%d个未审核通过的资源", notApprovedCount);
            }
            if (failCount > notApprovedCount) {
                message += String.format("，其他失败%d个", failCount - notApprovedCount);
            }
            result.put("success", true);
            result.put("message", message);
        } else if (notApprovedCount > 0) {
            result.put("success", false);
            result.put("message", String.format("操作失败：选中的%d个资源未审核通过，不能归档", notApprovedCount));
        } else {
            result.put("success", false);
            result.put("message", "操作失败");
        }
        
        return result;
    }

    /**
     * 获取审核状态描述
     *
     * @param auditStatus 审核状态代码
     * @return 审核状态描述
     */
    private String getAuditStatusDescription(String auditStatus) {
        if (auditStatus == null) {
            return "未知";
        }
        switch (auditStatus) {
            case "0": return "待审核";
            case "1": return "审核通过";
            case "2": return "审核拒绝";
            default: return "未知(" + auditStatus + ")";
        }
    }

    /**
     * 统一资源操作（移动/复制/删除）
     *
     * @param request 操作请求
     * @return 操作结果
     */
    public ResourceOperationResultVO executeResourceOperation(
            ResourceOperationRequest request) {
        
        log.info("执行统一资源操作，action: {}, 资源数量: {}", request.getAction(), request.getResources().size());
        
        // 创建结果对象
        ResourceOperationResultVO result =
                ResourceOperationResultVO.create(
                        request.getAction(),
                        request.getResources().size()
                );

        // 遍历处理每个资源
        for (ResourceOperationRequest.ResourceItem item : request.getResources()) {
            try {
                int operationResult = 0;
                String resourceType = item.getResourceType();

                if (!"file".equals(resourceType) && !"folder".equals(resourceType)) {
                    result.addFailed(item.getResourceId(), "无效的资源类型：" + resourceType);
                    continue;
                }

                if ("move".equals(request.getAction())) {
                    operationResult = moveResource(
                            item.getResourceId(),
                            resourceType,
                            request.getTargetFolderId(),
                            request.getTargetLibraryId(),
                            request.getSourceLibraryId()
                    );
                } else if ("copy".equals(request.getAction())) {
                    operationResult = copyResource(
                            item.getResourceId(),
                            resourceType,
                            request.getTargetFolderId(),
                            request.getTargetLibraryId(),
                            request.getSourceLibraryId()
                    );
                } else if ("delete".equals(request.getAction())) {
                    if ("file".equals(resourceType)) {
                        // 删除文件
                        operationResult = deleteAirpResourceByResourceId(item.getResourceId());
                    } else {
                        // 删除文件夹
                        operationResult = airpResourceFolderService.deleteAirpResourceFolderByFolderId(item.getResourceId());
                    }
                } else {
                    result.addFailed(item.getResourceId(), "不支持的操作类型：" + request.getAction());
                    continue;
                }

                if (operationResult > 0) {
                    result.addSuccess(item.getResourceId());
                } else {
                    result.addFailed(item.getResourceId(), "操作失败");
                }
            } catch (Exception e) {
                result.addFailed(item.getResourceId(), e.getMessage());
                log.error("资源操作失败，resourceId: {}, resourceType: {}, error: {}", 
                        item.getResourceId(), item.getResourceType(), e.getMessage(), e);
            }
        }

        log.info("统一资源操作完成，action: {}, 成功: {}, 失败: {}", 
                request.getAction(), result.getSuccessCount(), result.getFailCount());

        return result;
    }

    /**
     * 验证并补全移动/复制操作的目标文件夹ID
     *
     * @param request 操作请求
     * @return 验证结果消息，成功返回null
     */
    public String validateAndCompleteTargetFolder(ResourceOperationRequest request) {
        String action = request.getAction();
        
        // 只有移动和复制操作需要验证目标位置
        if (!"move".equals(action) && !"copy".equals(action)) {
            return null;
        }

        if (request.getTargetLibraryId() == null || request.getSourceLibraryId() == null) {
            return "移动/复制操作需要提供targetLibraryId、sourceLibraryId参数";
        }

        // 如果targetFolderId为空但targetLibraryId不为空，自动获取根目录ID
        if (request.getTargetFolderId() == null) {
            List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(
                    request.getTargetLibraryId());

            if (rootFolders != null && !rootFolders.isEmpty()) {
                // 获取第一个根目录的ID并赋值给targetFolderId
                request.setTargetFolderId(rootFolders.get(0).getFolderId());
                log.info("自动获取根目录ID，libraryId: {}, folderId: {}", 
                        request.getTargetLibraryId(), request.getTargetFolderId());
            } else {
                return "目标资源库根目录不存在，libraryId=" + request.getTargetLibraryId();
            }
        }

        // 再次检查targetFolderId是否为空
        if (request.getTargetFolderId() == null) {
            return "移动/复制操作需要提供targetFolderId参数";
        }

        return null;
    }

    /**
     * 解析批量下载的资源ID参数
     *
     * @param resourceIdsObj 原始参数对象
     * @return 解析后的资源ID数组，失败返回null
     */
    public Long[] parseBatchDownloadResourceIds(Object resourceIdsObj) {
        if (resourceIdsObj == null) {
            log.warn("资源ID对象为null");
            return null;
        }

        try {
            @SuppressWarnings("unchecked")
            List<Object> resourceIdObjectList = (List<Object>) resourceIdsObj;

            if (resourceIdObjectList.isEmpty()) {
                log.warn("资源ID列表为空");
                return null;
            }

            // 转换为Long数组，处理Integer到Long的转换
            Long[] resourceIds = new Long[resourceIdObjectList.size()];
            for (int i = 0; i < resourceIdObjectList.size(); i++) {
                Object idObj = resourceIdObjectList.get(i);
                if (idObj instanceof Number) {
                    resourceIds[i] = ((Number) idObj).longValue();
                } else if (idObj instanceof String) {
                    resourceIds[i] = Long.parseLong((String) idObj);
                } else {
                    log.error("无法转换的资源ID类型: {}, 类型: {}", idObj, idObj != null ? idObj.getClass() : "null");
                    return null;
                }
            }

            log.debug("解析资源ID成功，数量: {}", resourceIds.length);
            return resourceIds;

        } catch (Exception e) {
            log.error("解析资源ID失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 获取资源文件的下载URL
     *
     * @param resourceId 资源ID
     * @return 下载URL信息Map（包含 downloadUrl、fileName、fileType、fileSize），失败返回null
     */
    public Map<String, String> getResourceDownloadUrl(Long resourceId) {
        log.info("获取资源下载URL，resourceId: {}", resourceId);
        
        try {
            // 获取资源信息
            AirpResource resource = selectAirpResourceByResourceId(resourceId);
            if (resource == null) {
                log.warn("资源不存在，resourceId: {}", resourceId);
                return null;
            }

            // 更新下载次数
            updateDownloadCountSafely(resourceId);

            // 获取文件存储服务
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            
            // 生成下载URL（预签名URL，有效期1年）
            String downloadUrl;
            String storagePath = resource.getStoragePath();
            String filePath = resource.getFilePath();
            
            log.debug("生成下载URL，resourceId: {}, storagePath: {}, filePath: {}", 
                    resourceId, storagePath, filePath);
            
            if (storagePath != null && !storagePath.isEmpty()) {
                // 如果有storage_path，去掉开头的/后使用
                String minioPath = storagePath.startsWith("/") ? storagePath.substring(1) : storagePath;
                log.debug("使用storagePath生成URL: {}", minioPath);
                downloadUrl = storageService.getFileUrl(minioPath);
            } else if (filePath != null && !filePath.isEmpty()) {
                // 兼容旧数据，使用传统方式构建路径
                log.debug("使用filePath生成URL: {}", filePath);
                downloadUrl = storageService.getFileUrl(filePath);
            } else {
                log.error("无法生成下载URL，resourceId: {}, storagePath和filePath都为空", resourceId);
                return null;
            }
            
            if (downloadUrl == null || downloadUrl.isEmpty()) {
                log.error("无法生成下载URL，resourceId: {}, storagePath: {}, filePath: {}, getFileUrl返回null", 
                        resourceId, storagePath, filePath);
                return null;
            }

            Map<String, String> result = new HashMap<>();
            result.put("downloadUrl", downloadUrl);
            result.put("fileName", resource.getOriginalFileName());
            result.put("fileType", resource.getFileType());
            result.put("fileSize", String.valueOf(resource.getFileSize() != null ? resource.getFileSize() : 0));
            
            log.info("生成下载URL成功，resourceId: {}, fileName: {}", resourceId, resource.getOriginalFileName());
            return result;
            
        } catch (Exception e) {
            log.error("获取资源下载URL失败，resourceId: {}", resourceId, e);
            return null;
        }
    }

    /**
     * 批量获取资源文件的下载URL列表
     *
     * @param resourceIds 资源ID数组
     * @return 下载URL信息Map（包含 urls 数组，每个元素包含 downloadUrl、fileName、fileType、fileSize），失败返回null
     */
    public Map<String, Object> getBatchDownloadUrls(Long[] resourceIds) {
        log.info("开始批量获取下载URL，资源ID数组: {}", Arrays.toString(resourceIds));
        
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 获取并验证资源列表
            List<AirpResource> resources = fetchAndValidateResources(resourceIds);
            
            if (resources.isEmpty()) {
                result.put("success", false);
                result.put("message", "没有找到有效的资源文件");
                return result;
            }

            log.info("找到的有效资源数量: {}", resources.size());

            // 2. 生成每个资源的下载URL
            List<Map<String, String>> urlList = new ArrayList<>();
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            
            for (AirpResource resource : resources) {
                try {
                    String downloadUrl;
                    String storagePath = resource.getStoragePath();
                    String filePath = resource.getFilePath();
                    
                    log.debug("处理资源，resourceId: {}, storagePath: {}, filePath: {}", 
                            resource.getResourceId(), storagePath, filePath);
                    
                    if (storagePath != null && !storagePath.isEmpty()) {
                        // 使用storagePath生成URL
                        String minioPath = storagePath.startsWith("/") ? storagePath.substring(1) : storagePath;
                        log.debug("使用storagePath生成URL: {}", minioPath);
                        downloadUrl = storageService.getFileUrl(minioPath);
                    } else if (filePath != null && !filePath.isEmpty()) {
                        // 兼容旧数据，使用filePath生成URL
                        log.debug("使用filePath生成URL: {}", filePath);
                        downloadUrl = storageService.getFileUrl(filePath);
                    } else {
                        // 两个路径都为空，无法生成URL
                        log.warn("无法生成下载URL，resourceId: {}, fileName: {}, storagePath和filePath都为空", 
                                resource.getResourceId(), resource.getOriginalFileName());
                        continue;
                    }
                    
                    if (downloadUrl != null && !downloadUrl.isEmpty()) {
                        Map<String, String> urlInfo = new HashMap<>();
                        urlInfo.put("downloadUrl", downloadUrl);
                        urlInfo.put("fileName", resource.getOriginalFileName());
                        urlInfo.put("fileType", resource.getFileType());
                        urlInfo.put("fileSize", String.valueOf(resource.getFileSize() != null ? resource.getFileSize() : 0));
                        urlInfo.put("resourceId", String.valueOf(resource.getResourceId()));
                        urlList.add(urlInfo);
                        log.debug("成功生成下载URL，resourceId: {}, downloadUrl: {}", resource.getResourceId(), downloadUrl);
                    } else {
                        log.warn("无法生成下载URL，resourceId: {}, fileName: {}, storagePath: {}, filePath: {}, getFileUrl返回null", 
                                resource.getResourceId(), resource.getOriginalFileName(), storagePath, filePath);
                    }
                } catch (Exception e) {
                    log.error("生成下载URL失败，resourceId: {}, fileName: {}, error: {}", 
                            resource.getResourceId(), resource.getOriginalFileName(), e.getMessage(), e);
                }
            }

            if (urlList.isEmpty()) {
                result.put("success", false);
                // 构建详细的错误信息
                StringBuilder errorMsg = new StringBuilder("无法生成任何下载URL");
                if (resources.size() > 0) {
                    errorMsg.append("（共").append(resources.size()).append("个资源");
                    AirpResource firstResource = resources.get(0);
                    errorMsg.append("，示例：resourceId=").append(firstResource.getResourceId());
                    errorMsg.append(", storagePath=").append(firstResource.getStoragePath() != null ? firstResource.getStoragePath() : "null");
                    errorMsg.append(", filePath=").append(firstResource.getFilePath() != null ? firstResource.getFilePath() : "null");
                    errorMsg.append("）");
                }
                result.put("message", errorMsg.toString());
                log.warn("批量获取下载URL失败: {}", errorMsg.toString());
                return result;
            }

            result.put("success", true);
            result.put("urls", urlList);
            result.put("count", urlList.size());
            
            log.info("批量获取下载URL完成，成功生成: {}/{} 个URL", urlList.size(), resources.size());
            return result;

        } catch (Exception e) {
            log.error("批量获取下载URL服务异常: {}, 异常消息: {}", e.getClass().getName(), e.getMessage(), e);
            result.put("success", false);
            result.put("message", "批量获取下载URL失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
            return result;
        }
    }

    /**
     * 获取文件预览URL
     *
     * @param resourceId 资源ID
     * @return 预览URL信息Map（包含 previewUrl、fileName、fileType、fileSize），失败返回null
     */
    public Map<String, String> getFilePreviewUrl(Long resourceId) {
        log.info("获取文件预览URL，resourceId: {}", resourceId);
        
        try {
            // 获取资源信息
            AirpResource resource = selectAirpResourceByResourceId(resourceId);
            if (resource == null) {
                log.warn("资源不存在，resourceId: {}", resourceId);
                return null;
            }

            // 获取文件存储服务
            IFileStorageService storageService = fileStorageServiceFactory.getStorageService();
            
            // 生成预览URL（预签名URL，有效期1小时）
            String previewUrl;
            String storagePath = resource.getStoragePath();
            if (storagePath != null && !storagePath.isEmpty()) {
                // 如果有storage_path，去掉开头的/后使用
                String minioPath = storagePath.startsWith("/") ? storagePath.substring(1) : storagePath;
                previewUrl = storageService.getFileUrl(minioPath);
            } else {
                // 兼容旧数据，使用传统方式构建路径
                previewUrl = storageService.getFileUrl(resource.getFilePath());
            }
            
            if (previewUrl == null) {
                log.error("无法生成预览URL，resourceId: {}", resourceId);
                return null;
            }

            Map<String, String> result = new HashMap<>();
            result.put("previewUrl", previewUrl);
            result.put("fileName", resource.getOriginalFileName());
            result.put("fileType", resource.getFileType());
            result.put("fileSize", String.valueOf(resource.getFileSize()));
            
            log.info("生成预览URL成功，resourceId: {}, fileName: {}", resourceId, resource.getOriginalFileName());
            return result;
            
        } catch (Exception e) {
            log.error("获取文件预览URL失败，resourceId: {}", resourceId, e);
            return null;
        }
    }

    /**
     * 获取文本文件内容
     *
     * @param resourceId 资源ID
     * @return 文本内容Map（包含 content、fileName、fileType），失败返回null
     */
    public Map<String, String> getTextFileContent(Long resourceId) {
        log.info("获取文本文件内容，resourceId: {}", resourceId);
        
        try {
            // 获取资源信息
            AirpResource resource = selectAirpResourceByResourceId(resourceId);
            if (resource == null) {
                log.warn("资源不存在，resourceId: {}", resourceId);
                return null;
            }

            // 检查是否为文本文件
            String fileType = resource.getFileType().toLowerCase();
            if (!fileConfigProperties.isTextFile(fileType)) {
                log.warn("不是文本文件，resourceId: {}, fileType: {}", resourceId, fileType);
                return null;
            }

            // 获取文件内容流
            InputStream fileStream = getResourceDownloadStream(resourceId);
            
            if (fileStream == null) {
                log.error("无法获取文件流，resourceId: {}", resourceId);
                return null;
            }

            // 读取文本内容
            StringBuilder content = new StringBuilder();
            byte[] buffer = new byte[8192];
            int length;
            while ((length = fileStream.read(buffer)) > 0) {
                content.append(new String(buffer, 0, length, "UTF-8"));
            }
            fileStream.close();

            // 更新查看次数
            updateViewCount(resourceId);

            Map<String, String> result = new HashMap<>();
            result.put("content", content.toString());
            result.put("fileName", resource.getOriginalFileName());
            result.put("fileType", resource.getFileType());
            
            log.info("获取文本文件内容成功，resourceId: {}, fileName: {}, contentLength: {}", 
                    resourceId, resource.getOriginalFileName(), content.length());
            return result;
            
        } catch (Exception e) {
            log.error("获取文本文件内容失败，resourceId: {}", resourceId, e);
            return null;
        }
    }

    /**
     * 获取文件预览流信息
     *
     * @param resourceId 资源ID
     * @return 预览流信息Map（包含 stream、fileName、contentType、fileSize、disposition），失败返回null
     */
    public Map<String, Object> getFilePreviewStreamInfo(Long resourceId) {
        log.info("获取文件预览流信息，resourceId: {}", resourceId);
        
        try {
            // 获取资源信息
            AirpResource resource = selectAirpResourceByResourceId(resourceId);
            if (resource == null) {
                log.warn("资源不存在，resourceId: {}", resourceId);
                return null;
            }

            // 获取文件预览流
            InputStream fileStream = getResourceDownloadStream(resourceId);
            
            if (fileStream == null) {
                log.error("无法获取文件流，resourceId: {}", resourceId);
                return null;
            }

            // 更新查看次数
            updateViewCount(resourceId);

            // 设置响应头 - 根据文件类型设置不同的处理方式
            String fileType = resource.getFileType().toLowerCase();
            String contentType = getContentType(resource.getFileType());
            
            // 对于可以直接在浏览器中显示的文件类型，设置为inline
            String disposition;
            if (fileConfigProperties.isPreviewable(fileType)) {
                disposition = "inline";
            } else {
                disposition = "attachment";
            }

            Map<String, Object> result = new HashMap<>();
            result.put("stream", fileStream);
            result.put("fileName", resource.getOriginalFileName());
            result.put("contentType", contentType);
            result.put("fileSize", resource.getFileSize());
            result.put("disposition", disposition);
            
            log.info("获取文件预览流成功，resourceId: {}, fileName: {}, disposition: {}", 
                    resourceId, resource.getOriginalFileName(), disposition);
            return result;
            
        } catch (Exception e) {
            log.error("获取文件预览流失败，resourceId: {}", resourceId, e);
            return null;
        }
    }
}