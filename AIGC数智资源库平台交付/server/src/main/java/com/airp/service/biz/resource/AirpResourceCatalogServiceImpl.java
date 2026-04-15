package com.airp.service.biz.resource;

import com.airp.mapper.AirpCatalogAttributeMapper;
import com.airp.mapper.AirpCatalogMapper;
import com.airp.mapper.AirpResourceCatalogMapper;
import com.airp.mapper.AirpResourceCatalogValueMapper;
import com.airp.model.dto.request.resource.BatchCatalogOperationRequest;
import com.airp.model.dto.request.resource.ResourceCatalogRequest;
import com.airp.model.dto.request.resource.BatchResourceCatalogRequest;
import com.airp.model.dto.response.resource.ResourceCatalogVO;
import com.airp.model.entity.resource.AirpCatalog;
import com.airp.model.entity.resource.AirpCatalogAttribute;
import com.airp.model.entity.resource.AirpResourceCatalog;
import com.airp.model.entity.resource.AirpResourceCatalogValue;
// 去接口化
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AirpResourceCatalogServiceImpl
 * 
 * <p>资源-编目关联服务实现，提供关联查询、新增、编辑、删除、批量操作与属性值管理等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class AirpResourceCatalogServiceImpl extends ServiceImpl<AirpResourceCatalogMapper, AirpResourceCatalog> {

    private static final Logger logger = LoggerFactory.getLogger(AirpResourceCatalogServiceImpl.class);

    @Autowired
    private AirpResourceCatalogMapper resourceCatalogMapper;

    @Autowired
    private AirpResourceCatalogValueMapper resourceCatalogValueMapper;

    @Autowired
    private AirpCatalogMapper catalogMapper;

    @Autowired
    private AirpCatalogAttributeMapper catalogAttributeMapper;

    /**
     * 获取资源的全部编目关联信息。
     *
     * @param resourceId 资源ID
     * @return 资源编目VO列表
     */
    public List<ResourceCatalogVO> getResourceCatalogs(Long resourceId) {
        logger.info("获取资源编目信息, resourceId: {}", resourceId);
        
        // 1. 获取资源的所有编目关联
        List<AirpResourceCatalog> relations = resourceCatalogMapper.selectByResourceId(resourceId);
        if (CollectionUtils.isEmpty(relations)) {
            return new ArrayList<>();
        }

        // 2. 构建编目信息映射
        List<Long> catalogIds = relations.stream()
                .map(AirpResourceCatalog::getCatalogId)
                .collect(Collectors.toList());
        
        Map<Long, AirpCatalog> catalogMap = getCatalogMap(catalogIds);

        // 3. 获取所有属性值
        List<Long> relationIds = relations.stream()
                .map(AirpResourceCatalog::getRelationId)
                .collect(Collectors.toList());
        
        List<AirpResourceCatalogValue> allValues = getAttributeValues(relationIds);
        Map<Long, List<AirpResourceCatalogValue>> valuesByRelation = allValues.stream()
                .collect(Collectors.groupingBy(AirpResourceCatalogValue::getRelationId));

        // 4. 构建返回数据
        List<ResourceCatalogVO> result = new ArrayList<>();
        for (AirpResourceCatalog relation : relations) {
            ResourceCatalogVO vo = buildResourceCatalogVO(relation, catalogMap, valuesByRelation);
            result.add(vo);
        }

        return result;
    }

    /**
     * 新增资源编目关联及其属性值。
     *
     * @param request 编目请求
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean addResourceCatalog(ResourceCatalogRequest request) {
        logger.info("添加资源编目, request: {}", request);
        
        try {
            // 1. 检查是否已存在关联
            if (isResourceCatalogExists(request.getResourceId(), request.getCatalogId())) {
                logger.warn("资源编目关联已存在, resourceId: {}, catalogId: {}", 
                    request.getResourceId(), request.getCatalogId());
                return false;
            }

            // 2. 创建编目关联
            AirpResourceCatalog relation = new AirpResourceCatalog();
            relation.setResourceId(request.getResourceId());
            relation.setCatalogId(request.getCatalogId());
            relation.setRemark(request.getRemark());
            // 设置创建者和更新者（只从SecurityUtils获取，必须同时设置）
            Long currentUserId = SecurityUtils.getUserId();
            String currentUsername = SecurityUtils.getUsername();
            if (currentUserId != null && currentUsername != null) {
                relation.setCreateBy(String.valueOf(currentUserId));
                relation.setCreateUser(currentUsername);
                relation.setUpdateBy(String.valueOf(currentUserId));
                relation.setUpdateUser(currentUsername);
            }
            
            int result = resourceCatalogMapper.insert(relation);
            if (result <= 0) {
                logger.error("插入编目关联失败");
                return false;
            }
            
            logger.info("编目关联插入成功, relationId: {}", relation.getRelationId());

            // 3. 保存属性值
            if (!CollectionUtils.isEmpty(request.getCatalogAttributeValues())) {
                if (relation.getRelationId() == null) {
                    logger.error("relationId为空，无法保存属性值");
                    return false;
                }
                saveAttributeValues(relation.getRelationId(), request);
            }

            return true;
        } catch (Exception e) {
            logger.error("添加资源编目失败", e);
            throw new RuntimeException("添加资源编目失败: " + e.getMessage());
        }
    }

    /**
     * 编辑资源编目关联及其属性值。
     *
     * @param request 编目请求
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean editResourceCatalog(ResourceCatalogRequest request) {
        logger.info("编辑资源编目, request: {}", request);
        
        try {
            // 1. 更新关联信息
            if (StringUtils.hasText(request.getRemark())) {
                AirpResourceCatalog relation = resourceCatalogMapper.selectById(request.getRelationId());
                if (relation != null) {
                    relation.setRemark(request.getRemark());
                    resourceCatalogMapper.updateById(relation);
                }
            }

            // 2. 更新属性值
            if (!CollectionUtils.isEmpty(request.getCatalogAttributeValues())) {
                updateAttributeValues(request);
            }

            return true;
        } catch (Exception e) {
            logger.error("编辑资源编目失败", e);
            throw new RuntimeException("编辑资源编目失败: " + e.getMessage());
        }
    }

    /**
     * 删除单个资源编目关联及其属性值。
     *
     * @param relationId 关联ID
     * @return 是否删除成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteResourceCatalog(Long relationId) {
        logger.info("删除资源编目关联, relationId: {}", relationId);
        
        try {
            // 1. 软删除关联记录
            int result = resourceCatalogMapper.deleteById(relationId);
            
            // 2. 软删除相关属性值
            resourceCatalogValueMapper.softDeleteByRelationId(relationId, "system");
            
            return result > 0;
        } catch (Exception e) {
            logger.error("删除资源编目关联失败", e);
            throw new RuntimeException("删除资源编目关联失败: " + e.getMessage());
        }
    }

    /**
     * 获取单个资源编目详情。
     *
     * @param relationId 关联ID
     * @return 详情VO，可能为null
     */
    public ResourceCatalogVO getResourceCatalogDetail(Long relationId) {
        logger.info("获取资源编目详情, relationId: {}", relationId);
        
        // 1. 获取关联信息
        AirpResourceCatalog relation = resourceCatalogMapper.selectById(relationId);
        if (relation == null) {
            return null;
        }

        // 2. 获取编目信息
        Map<Long, AirpCatalog> catalogMap = getCatalogMap(Arrays.asList(relation.getCatalogId()));
        
        // 3. 获取属性值
        List<AirpResourceCatalogValue> values = resourceCatalogValueMapper.selectByRelationId(relationId);
        Map<Long, List<AirpResourceCatalogValue>> valuesByRelation = values.stream()
                .collect(Collectors.groupingBy(AirpResourceCatalogValue::getRelationId));

        // 4. 构建返回数据
        return buildResourceCatalogVO(relation, catalogMap, valuesByRelation);
    }

    /**
     * 批量删除某资源的全部编目关联及其属性值。
     *
     * @param resourceId 资源ID
     * @return 是否删除成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteResourceCatalogsByResourceId(Long resourceId) {
        logger.info("批量删除资源编目关联, resourceId: {}", resourceId);
        
        try {
            // 1. 删除关联记录
            resourceCatalogMapper.deleteByResourceId(resourceId);
            
            // 2. 删除属性值
            resourceCatalogValueMapper.deleteByResourceId(resourceId);
            
            return true;
        } catch (Exception e) {
            logger.error("批量删除资源编目关联失败", e);
            throw new RuntimeException("批量删除资源编目关联失败: " + e.getMessage());
        }
    }

    /**
     * 判断资源-编目关联是否存在。
     *
     * @param resourceId 资源ID
     * @param catalogId 编目ID
     * @return true=存在，false=不存在
     */
    public boolean isResourceCatalogExists(Long resourceId, Long catalogId) {
        return resourceCatalogMapper.existsRelation(resourceId, catalogId);
    }

    /**
     * 获取编目属性列表。
     *
     * @param catalogId 编目ID
     * @return 属性列表
     */
    public List<Object> getCatalogAttributes(Long catalogId) {
        List<AirpCatalogAttribute> attributes = catalogAttributeMapper.selectAttributesByCatalogId(catalogId);
        return new ArrayList<>(attributes);
    }

    // ========== 私有方法 ==========

    /**
     * 获取编目信息映射
     */
    private Map<Long, AirpCatalog> getCatalogMap(List<Long> catalogIds) {
        if (CollectionUtils.isEmpty(catalogIds)) {
            return new HashMap<>();
        }
        
        LambdaQueryWrapper<AirpCatalog> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AirpCatalog::getCatalogId, catalogIds);
        List<AirpCatalog> catalogs = catalogMapper.selectList(wrapper);
        
        return catalogs.stream()
                .collect(Collectors.toMap(AirpCatalog::getCatalogId, catalog -> catalog));
    }

    /**
     * 获取属性值列表
     */
    private List<AirpResourceCatalogValue> getAttributeValues(List<Long> relationIds) {
        if (CollectionUtils.isEmpty(relationIds)) {
            return new ArrayList<>();
        }
        
        // 使用带详细信息的查询，包含属性名称等
        List<AirpResourceCatalogValue> allValues = new ArrayList<>();
        for (Long relationId : relationIds) {
            List<AirpResourceCatalogValue> values = resourceCatalogValueMapper.selectByRelationId(relationId);
            allValues.addAll(values);
        }
        
        return allValues;
    }

    /**
     * 构建资源编目VO
     */
    private ResourceCatalogVO buildResourceCatalogVO(AirpResourceCatalog relation, 
            Map<Long, AirpCatalog> catalogMap, 
            Map<Long, List<AirpResourceCatalogValue>> valuesByRelation) {
        
        ResourceCatalogVO vo = new ResourceCatalogVO();
        vo.setRelationId(relation.getRelationId());
        vo.setResourceId(relation.getResourceId());
        vo.setCatalogId(relation.getCatalogId());
        vo.setRelationTime(relation.getRelationTime());
        vo.setStatus(relation.getStatus());
        vo.setRemark(relation.getRemark());

        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            relation.getCreateBy(),
            relation.getCreateUser(),
            relation.getCreateTime(),
            relation.getUpdateBy(),
            relation.getUpdateUser(),
            relation.getUpdateTime()
        );

        // 设置编目信息
        AirpCatalog catalog = catalogMap.get(relation.getCatalogId());
        if (catalog != null) {
            vo.setCatalogName(catalog.getCatalogName());
            // TODO: 设置编目路径
        }

        // 设置属性值
        List<AirpResourceCatalogValue> values = valuesByRelation.get(relation.getRelationId());
        if (!CollectionUtils.isEmpty(values)) {
            List<ResourceCatalogVO.CatalogAttributeValueVO> attributeVOs = values.stream()
                    .map(this::convertToAttributeValueVO)
                    .collect(Collectors.toList());
            vo.setAttributeValues(attributeVOs);
        } else {
            vo.setAttributeValues(new ArrayList<>());
        }

        return vo;
    }

    /**
     * 转换属性值VO
     */
    private ResourceCatalogVO.CatalogAttributeValueVO convertToAttributeValueVO(AirpResourceCatalogValue value) {
        ResourceCatalogVO.CatalogAttributeValueVO vo = new ResourceCatalogVO.CatalogAttributeValueVO();
        vo.setValueId(value.getValueId());
        vo.setAttributeId(value.getAttributeId());
        vo.setAttributeName(value.getAttributeName());
        vo.setAttributeType(value.getAttributeType());
        vo.setAttributeValue(value.getAttributeValue());
        return vo;
    }

    /**
     * 保存属性值
     */
    private void saveAttributeValues(Long relationId, ResourceCatalogRequest request) {
        logger.info("开始保存属性值, relationId: {}, attributeValues: {}", relationId, request.getCatalogAttributeValues());
        
        List<AirpResourceCatalogValue> values = new ArrayList<>();
        
        // 获取当前用户信息（在循环外获取一次）
        Long currentUserId = SecurityUtils.getUserId();
        String currentUsername = SecurityUtils.getUsername();
        java.util.Date now = new java.util.Date();
        
        for (ResourceCatalogRequest.CatalogAttributeValueRequest attrValue : request.getCatalogAttributeValues()) {
            if (StringUtils.hasText(attrValue.getAttributeValue())) { // 只保存非空值
                AirpResourceCatalogValue value = new AirpResourceCatalogValue();
                value.setRelationId(relationId);
                value.setResourceId(request.getResourceId());
                value.setCatalogId(request.getCatalogId());
                value.setAttributeId(attrValue.getAttributeId());
                value.setAttributeValue(attrValue.getAttributeValue());
                // 设置创建者和更新者（只从SecurityUtils获取，必须同时设置）
                if (currentUserId != null && currentUsername != null) {
                    value.setCreateBy(String.valueOf(currentUserId));
                    value.setCreateUser(currentUsername);
                    value.setUpdateBy(String.valueOf(currentUserId));
                    value.setUpdateUser(currentUsername);
                }
                // 设置时间字段
                value.setCreateTime(now);
                value.setUpdateTime(now);
                values.add(value);
            }
        }
        
        if (!values.isEmpty()) {
            logger.info("批量插入 {} 个属性值", values.size());
            resourceCatalogValueMapper.batchInsert(values);
        } else {
            logger.warn("没有有效的属性值需要保存");
        }
    }

    /**
     * 更新属性值
     */
    private void updateAttributeValues(ResourceCatalogRequest request) {
        // 获取当前用户信息（在循环外获取一次）
        Long currentUserId = SecurityUtils.getUserId();
        String currentUsername = SecurityUtils.getUsername();
        java.util.Date now = new java.util.Date();
        
        for (ResourceCatalogRequest.CatalogAttributeValueRequest attrValue : request.getCatalogAttributeValues()) {
            if (attrValue.getValueId() != null) {
                // 更新现有属性值（只使用SecurityUtils获取的值，必须同时设置）
                if (currentUserId != null && currentUsername != null) {
                    resourceCatalogValueMapper.updateAttributeValue(
                        attrValue.getValueId(), 
                        attrValue.getAttributeValue(), 
                        String.valueOf(currentUserId),
                        currentUsername
                    );
                }
            } else {
                // 新增属性值
                AirpResourceCatalogValue value = new AirpResourceCatalogValue();
                value.setRelationId(request.getRelationId());
                value.setResourceId(request.getResourceId());
                value.setCatalogId(request.getCatalogId());
                value.setAttributeId(attrValue.getAttributeId());
                value.setAttributeValue(attrValue.getAttributeValue());
                // 设置创建者和更新者（只从SecurityUtils获取，必须同时设置）
                if (currentUserId != null && currentUsername != null) {
                    value.setCreateBy(String.valueOf(currentUserId));
                    value.setCreateUser(currentUsername);
                    value.setUpdateBy(String.valueOf(currentUserId));
                    value.setUpdateUser(currentUsername);
                }
                // 设置时间字段
                value.setCreateTime(now);
                value.setUpdateTime(now);
                resourceCatalogValueMapper.insert(value);
            }
        }
    }

    /**
     * 批量编目操作：新增、编辑与删除组合执行（事务）。
     *
     * @param request 批量编目请求
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCatalogOperation(BatchCatalogOperationRequest request) {
        logger.info("开始执行批量编目操作, resourceId: {}", request.getResourceId());
        
        try {
            // 1. 处理新增的编目
            if (!CollectionUtils.isEmpty(request.getAddedCatalogs())) {
                logger.info("处理新增编目, 数量: {}", request.getAddedCatalogs().size());
                for (ResourceCatalogRequest addRequest : request.getAddedCatalogs()) {
                    addRequest.setResourceId(request.getResourceId());
                    addRequest.setRemark(request.getRemark());
                    if (!addResourceCatalog(addRequest)) {
                        throw new RuntimeException("添加编目失败: " + addRequest.getCatalogId());
                    }
                }
            }
            
            // 2. 处理编辑的编目
            if (!CollectionUtils.isEmpty(request.getEditedCatalogs())) {
                logger.info("处理编辑编目, 数量: {}", request.getEditedCatalogs().size());
                for (ResourceCatalogRequest editRequest : request.getEditedCatalogs()) {
                    editRequest.setResourceId(request.getResourceId());
                    editRequest.setRemark(request.getRemark());
                    if (!editResourceCatalog(editRequest)) {
                        throw new RuntimeException("编辑编目失败: " + editRequest.getRelationId());
                    }
                }
            }
            
            // 3. 处理删除的编目
            if (!CollectionUtils.isEmpty(request.getDeletedRelationIds())) {
                logger.info("处理删除编目, 数量: {}", request.getDeletedRelationIds().size());
                for (Long relationId : request.getDeletedRelationIds()) {
                    if (!deleteResourceCatalog(relationId)) {
                        throw new RuntimeException("删除编目失败: " + relationId);
                    }
                }
            }
            
            logger.info("批量编目操作执行成功");
            return true;
            
        } catch (Exception e) {
            logger.error("批量编目操作执行失败", e);
            throw e;
        }
    }

    /**
     * 批量资源关联编目（新版，支持多资源）
     * 
     * @param request 批量资源关联编目请求
     * @return 成功处理的资源数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchResourceCatalogOperation(BatchResourceCatalogRequest request) {
        logger.info("开始执行批量资源关联编目, resourceIds: {}, action: {}", 
            request.getResourceIds(), request.getAction());
        
        int successCount = 0;
        
        try {
            // 遍历每个资源
            for (Long resourceId : request.getResourceIds()) {
                try {
                    logger.info("处理资源ID: {}", resourceId);
                    
                    // 如果是覆盖模式，先删除该资源的所有编目关联
                    if ("overwrite".equals(request.getAction())) {
                        logger.info("覆盖模式：删除资源的所有编目关联, resourceId: {}", resourceId);
                        deleteResourceCatalogsByResourceId(resourceId);
                    }
                    
                    // 遍历每个编目进行关联
                    for (BatchResourceCatalogRequest.CatalogInfo catalog : request.getCatalogs()) {
                        try {
                            // 追加模式下，检查是否已存在该编目关联
                            if ("append".equals(request.getAction())) {
                                boolean exists = isResourceCatalogExists(resourceId, catalog.getCatalogId());
                                if (exists) {
                                    logger.info("编目已关联。resourceId: {}, catalogId: {}",
                                        resourceId, catalog.getCatalogId());
                                    continue; // 跳过已存在的编目
                                }
                            }
                            
                            // 覆盖模式：直接创建编目关联（不检查重复）
                            // 创建编目关联
                            AirpResourceCatalog relation = new AirpResourceCatalog();
                            relation.setResourceId(resourceId);
                            relation.setCatalogId(catalog.getCatalogId());
                            relation.setRemark(catalog.getRemark() != null ? catalog.getRemark() : request.getRemark());
                            // 设置创建者和更新者（只从SecurityUtils获取，必须同时设置）
                            Long currentUserId = SecurityUtils.getUserId();
                            String currentUsername = SecurityUtils.getUsername();
                            if (currentUserId != null && currentUsername != null) {
                                relation.setCreateBy(String.valueOf(currentUserId));
                                relation.setCreateUser(currentUsername);
                                relation.setUpdateBy(String.valueOf(currentUserId));
                                relation.setUpdateUser(currentUsername);
                            }
                            
                            int result = resourceCatalogMapper.insert(relation);
                            if (result <= 0) {
                                logger.error("插入编目关联失败");
                                continue;
                            }
                            
                            logger.info("编目关联插入成功, relationId: {}", relation.getRelationId());
                            
                            // 保存属性值
                            if (catalog.getAttributeValues() != null && !catalog.getAttributeValues().isEmpty()) {
                                if (relation.getRelationId() == null) {
                                    logger.error("relationId为空，无法保存属性值");
                                    continue;
                                }
                                
                                // 构建属性值请求
                                ResourceCatalogRequest catalogRequest = new ResourceCatalogRequest();
                                catalogRequest.setResourceId(resourceId);
                                catalogRequest.setCatalogId(catalog.getCatalogId());
                                
                                List<ResourceCatalogRequest.CatalogAttributeValueRequest> attrValues = new ArrayList<>();
                                for (BatchResourceCatalogRequest.CatalogAttributeValue attrValue : catalog.getAttributeValues()) {
                                    ResourceCatalogRequest.CatalogAttributeValueRequest valueRequest = 
                                        new ResourceCatalogRequest.CatalogAttributeValueRequest(
                                            catalog.getCatalogId(),
                                            attrValue.getAttributeId(),
                                            attrValue.getAttributeValueAsString()  // 转换为逗号分隔字符串
                                        );
                                    attrValues.add(valueRequest);
                                }
                                catalogRequest.setCatalogAttributeValues(attrValues);
                                
                                // 保存属性值
                                saveAttributeValues(relation.getRelationId(), catalogRequest);
                            }
                            
                            logger.info("成功关联编目。resourceId: {}, catalogId: {}", resourceId, catalog.getCatalogId());
                            
                        } catch (Exception e) {
                            logger.error("关联编目失败。resourceId: {}, catalogId: {}, error: {}", 
                                resourceId, catalog.getCatalogId(), e.getMessage());
                            // 继续处理其他编目
                        }
                    }
                    
                    successCount++;
                    logger.info("资源编目关联完成。resourceId: {}", resourceId);
                    
                } catch (Exception e) {
                    logger.error("处理资源编目关联失败。resourceId: {}, error: {}", resourceId, e.getMessage());
                    // 继续处理其他资源
                }
            }
            
            logger.info("批量资源关联编目执行完成，成功处理: {} 个资源", successCount);
            return successCount;
            
        } catch (Exception e) {
            logger.error("批量资源关联编目执行失败", e);
            throw e;
        }
    }
}