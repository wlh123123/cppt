package com.airp.service.biz.resource;

import com.airp.mapper.AirpResourceTagMapper;
import com.airp.mapper.AirpTagMapper;
import com.airp.common.utils.VOConverterUtils;
import com.airp.model.dto.request.resource.ResourceTagRequest;
import com.airp.model.dto.request.resource.BatchResourceTagRequest;
import com.airp.model.dto.response.resource.ResourceTagVO;
import com.airp.model.entity.resource.AirpResourceTag;
// 去接口化
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import com.airp.common.utils.SecurityUtils;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AirpResourceTagServiceImpl
 * 
 * <p>资源-标签关联服务实现，提供标签关联的查询、批量增删、恢复、存在性判断与按资源删除等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class AirpResourceTagServiceImpl {
    
    private static final Logger logger = LoggerFactory.getLogger(AirpResourceTagServiceImpl.class);
    
    @Autowired
    private AirpResourceTagMapper resourceTagMapper;
    
    @Autowired
    private AirpTagMapper airpTagMapper;

    /**
     * 查询资源关联的标签列表
     * 
     * @param resourceId 资源ID
     * @return 标签列表
     */
    public List<ResourceTagVO> getResourceTags(Long resourceId) {
        logger.info("查询资源标签关联, resourceId: {}", resourceId);
        
		// 查询关联和标签信息（实体映射）
		List<AirpResourceTag> relations = resourceTagMapper.selectResourceTagsWithTagInfoEntity(resourceId);
		
		if (CollectionUtils.isEmpty(relations)) {
            return new ArrayList<>();
        }
        
		// 转换为 VO
		return relations.stream().map(entity -> {
            ResourceTagVO vo = new ResourceTagVO();
            
			// 设置关联信息
			vo.setRelationId(entity.getRelationId());
			vo.setTagId(entity.getTagId());
			
			// 设置标签信息（来自关联的 AirpTag）
			if (entity.getTag() != null) {
				vo.setTagName(entity.getTag().getTagName());
				vo.setTagColor(entity.getTag().getTagColor());
				vo.setDescription(entity.getTag().getDescription());
			}
			
			// 设置关联时间（使用关联表的 createTime）
			vo.setRelationTime(entity.getCreateTime());
			
			// 转换审计字段（使用实体中的 Date 字段）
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
        }).collect(Collectors.toList());
    }

    /**
     * 批量操作资源标签关联
     * 支持添加和删除标签关联
     * 
     * @param request 操作请求
     * @return 操作结果
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean batchOperateResourceTags(ResourceTagRequest request) {
        logger.info("批量操作资源标签关联, request: {}", request);
        
        try {
            // 添加标签关联
            if (!CollectionUtils.isEmpty(request.getAddTagIds())) {
                addResourceTags(request.getResourceId(), request.getAddTagIds());
            }
            
            // 删除标签关联
            if (!CollectionUtils.isEmpty(request.getDeleteRelationIds())) {
                deleteResourceTags(request.getDeleteRelationIds(), request.getRemark());
            }
            
            return true;
        } catch (Exception e) {
            logger.error("批量操作资源标签关联失败", e);
            throw new RuntimeException("批量操作资源标签关联失败: " + e.getMessage());
        }
    }

    /**
     * 添加资源标签关联
     * 
     * @param resourceId 资源ID
     * @param tagIds 标签ID列表
     * @return 操作结果
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean addResourceTags(Long resourceId, List<Long> tagIds) {
        logger.info("添加资源标签关联, resourceId: {}, tagIds: {}", resourceId, tagIds);
        
        if (CollectionUtils.isEmpty(tagIds)) {
            logger.warn("标签ID列表为空，不执行添加操作");
            return true;
        }
        
        try {
            List<AirpResourceTag> resourceTags = new ArrayList<>();
            Date now = new Date();
            
            // 获取当前用户信息（在循环外获取一次）
            Long currentUserId = SecurityUtils.getUserId();
            String currentUsername = SecurityUtils.getUsername();
            
            for (Long tagId : tagIds) {
                // 检查关联是否已存在（正常状态）
                if (existsResourceTagRelation(resourceId, tagId)) {
                    logger.warn("资源标签关联已存在, resourceId: {}, tagId: {}", resourceId, tagId);
                    continue;
                }

                // 创建新的关联记录
                AirpResourceTag resourceTag = new AirpResourceTag(resourceId, tagId);
                // 设置创建者和更新者（只从SecurityUtils获取，必须同时设置）
                resourceTag.setCreateBy(String.valueOf(currentUserId));
                resourceTag.setCreateUser(currentUsername);
                resourceTag.setUpdateBy(String.valueOf(currentUserId));
                resourceTag.setUpdateUser(currentUsername);
                resourceTag.setCreateTime(now);
                resourceTag.setUpdateTime(now);
                resourceTag.setRemark("从资源详情添加标签关联");
                
                resourceTags.add(resourceTag);
                logger.info("准备添加标签关联：resourceId={}, tagId={}", resourceId, tagId);
            }
            
            logger.info("共准备添加{}个标签关联", resourceTags.size());
            
            if (!resourceTags.isEmpty()) {
                int result = resourceTagMapper.batchInsertResourceTags(resourceTags);
                logger.info("添加资源标签关联成功, 影响行数: {}", result);
                
                // 更新相关标签的资源数量
                for (Long tagId : tagIds) {
                    airpTagMapper.updateResourceCount(tagId);
                }
            } else {
                logger.warn("没有需要插入的标签记录，可能都被跳过了");
            }
            
            return true;
        } catch (Exception e) {
            logger.error("添加资源标签关联失败", e);
            throw new RuntimeException("添加资源标签关联失败: " + e.getMessage());
        }
    }
    
    /**
     * 强制添加资源标签关联（不检查重复，用于覆盖模式）
     * 
     * @param resourceId 资源ID
     * @param tagIds 标签ID列表
     * @return 操作结果
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean forceAddResourceTags(Long resourceId, List<Long> tagIds) {
        logger.info("强制添加资源标签关联（不检查重复）, resourceId: {}, tagIds: {}", resourceId, tagIds);
        
        if (CollectionUtils.isEmpty(tagIds)) {
            logger.warn("标签ID列表为空，不执行添加操作");
            return true;
        }
        
        try {
            List<AirpResourceTag> resourceTags = new ArrayList<>();
            Date now = new Date();
            
            // 获取当前用户信息（在循环外获取一次）
            Long currentUserId = SecurityUtils.getUserId();
            String currentUsername = SecurityUtils.getUsername();
            
            for (Long tagId : tagIds) {
                // 不检查重复，直接创建
                AirpResourceTag resourceTag = new AirpResourceTag(resourceId, tagId);
                // 设置创建者和更新者（只从SecurityUtils获取，必须同时设置）
                if (currentUserId != null && currentUsername != null) {
                    resourceTag.setCreateBy(String.valueOf(currentUserId));
                    resourceTag.setCreateUser(currentUsername);
                    resourceTag.setUpdateBy(String.valueOf(currentUserId));
                    resourceTag.setUpdateUser(currentUsername);
                }
                resourceTag.setCreateTime(now);
                resourceTag.setUpdateTime(now);
                resourceTag.setRemark("从批量操作强制添加");
                
                resourceTags.add(resourceTag);
            }
            
            logger.info("准备强制添加{}个标签关联", resourceTags.size());
            
            int result = resourceTagMapper.batchInsertResourceTags(resourceTags);
            logger.info("强制添加资源标签关联成功, 影响行数: {}", result);
            
            // 更新相关标签的资源数量
            for (Long tagId : tagIds) {
                airpTagMapper.updateResourceCount(tagId);
            }
            
            return true;
        } catch (Exception e) {
            logger.error("强制添加资源标签关联失败", e);
            throw new RuntimeException("强制添加资源标签关联失败: " + e.getMessage());
        }
    }

    /**
     * 删除资源标签关联
     * 
     * @param relationIds 关联ID列表
     * @param updateBy 更新者
     * @return 操作结果
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteResourceTags(List<Long> relationIds, String updateBy) {
        logger.info("删除资源标签关联, relationIds: {}", relationIds);
        
        if (CollectionUtils.isEmpty(relationIds)) {
            return true;
        }
        
        try {
            // 先获取要删除的关联记录中的标签ID，用于后续更新标签资源数量
            List<Long> affectedTagIds = new ArrayList<>();
            for (Long relationId : relationIds) {
                Long tagId = resourceTagMapper.getTagIdByRelationId(relationId);
                if (tagId != null) {
                    affectedTagIds.add(tagId);
                }
            }
            
            int result = resourceTagMapper.batchSoftDeleteResourceTagsByRelationIds(relationIds, updateBy);
            logger.info("删除资源标签关联成功, 影响行数: {}", result);
            
            // 更新相关标签的资源数量
            for (Long tagId : affectedTagIds) {
                airpTagMapper.updateResourceCount(tagId);
            }
            
            return true;
        } catch (Exception e) {
            logger.error("删除资源标签关联失败", e);
            throw new RuntimeException("删除资源标签关联失败: " + e.getMessage());
        }
    }

    /**
     * 检查资源标签关联是否存在
     * 
     * @param resourceId 资源ID
     * @param tagId 标签ID
     * @return 是否存在
     */
    public boolean existsResourceTagRelation(Long resourceId, Long tagId) {
        return resourceTagMapper.existsResourceTagRelation(resourceId, tagId) > 0;
    }

    /**
     * 检查资源标签关联是否存在（包括软删除的）
     * 
     * @param resourceId 资源ID
     * @param tagId 标签ID
     * @return 是否存在
     */
    public boolean existsResourceTagRelationAll(Long resourceId, Long tagId) {
        return resourceTagMapper.existsResourceTagRelationAll(resourceId, tagId) > 0;
    }

    /**
     * 根据资源ID删除所有标签关联
     * 
     * @param resourceId 资源ID
     * @param updateBy 更新者
     * @return 操作结果
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteResourceTagsByResourceId(Long resourceId, String updateBy) {
        logger.info("根据资源ID删除所有标签关联, resourceId: {}", resourceId);
        
        try {
            int result = resourceTagMapper.deleteResourceTagsByResourceId(resourceId, updateBy);
            logger.info("根据资源ID删除所有标签关联成功, 影响行数: {}", result);
            return true;
        } catch (Exception e) {
            logger.error("根据资源ID删除所有标签关联失败", e);
            throw new RuntimeException("根据资源ID删除所有标签关联失败: " + e.getMessage());
        }
    }

    /**
     * 批量资源关联标签（新版，支持多资源）
     * 
     * @param request 批量资源关联标签请求
     * @return 成功处理的资源数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchResourceTagOperation(BatchResourceTagRequest request) {
        logger.info("开始执行批量资源关联标签, resourceIds: {}, tagIds: {}, action: {}", 
            request.getResourceIds(), request.getTagIds(), request.getAction());
        
        int successCount = 0;
        
        try {
            // 遍历每个资源
            for (Long resourceId : request.getResourceIds()) {
                try {
                    logger.info("处理资源ID: {}", resourceId);
                    
                    // 如果是覆盖模式，物理删除该资源的所有标签关联
                    if ("overwrite".equals(request.getAction())) {
                        logger.info("覆盖模式：物理删除资源的所有标签关联, resourceId: {}", resourceId);
                        
                        // 物理删除所有记录（包括正常和软删除的），不使用软删除
                        int deleteCount = resourceTagMapper.physicalDeleteAllByResourceId(resourceId);
                        logger.info("物理删除所有标签关联记录, resourceId: {}, 影响行数: {}", resourceId, deleteCount);
                    }
                    
                    // 添加标签关联
                    if (!request.getTagIds().isEmpty()) {
                        if ("overwrite".equals(request.getAction())) {
                            // 覆盖模式：使用强制添加，不检查重复（因为已物理删除所有记录）
                            forceAddResourceTags(resourceId, request.getTagIds());
                            logger.info("覆盖模式：强制添加{}个标签。resourceId: {}", request.getTagIds().size(), resourceId);
                        } else {
                            // 追加模式：使用普通添加，检查重复并跳过
                            addResourceTags(resourceId, request.getTagIds());
                            logger.info("追加模式：添加标签完成。resourceId: {}", resourceId);
                        }
                    } else {
                        logger.info("标签ID列表为空，跳过添加。resourceId: {}", resourceId);
                    }
                    
                    successCount++;
                    logger.info("资源标签关联完成。resourceId: {}", resourceId);
                    
                } catch (Exception e) {
                    logger.error("处理资源标签关联失败。resourceId: {}, error: {}", resourceId, e.getMessage());
                    // 继续处理其他资源
                }
            }
            
            logger.info("批量资源关联标签执行完成，成功处理: {} 个资源", successCount);
            return successCount;
            
        } catch (Exception e) {
            logger.error("批量资源关联标签执行失败", e);
            throw e;
        }
    }
}