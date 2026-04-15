package com.airp.service.biz.course;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpCourseCatalogResourceMapper;
import com.airp.model.entity.course.AirpCourseCatalogResource;
// 去接口化
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.airp.model.dto.response.course.CourseCategoryResourceVO;

/**
 * AirpCourseCatalogResourceServiceImpl
 * 
 * <p>课程目录-资源关系服务实现，提供目录下资源的查询、添加、移除与必学更新等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class AirpCourseCatalogResourceServiceImpl {

    @Autowired
    private AirpCourseCatalogResourceMapper mapper;

    /**
     * 查询指定目录下的资源列表（原始数据，供分页使用）。
     *
     * @param catalogId 目录ID
     * @return 资源列表原始数据（Map格式）
     */
    public List<Map<String, Object>> listResourcesRaw(Long catalogId) {
        return mapper.selectResourcesByCatalogId(catalogId);
    }

    /**
     * 将原始数据转换为VO对象
     *
     * @param row 原始数据行
     * @return VO对象
     */
    public CourseCategoryResourceVO convertToVO(Map<String, Object> row) {
        CourseCategoryResourceVO vo = new CourseCategoryResourceVO();
        ObjectMapper om = new ObjectMapper();
        
        Object relationId = row.get("relationId");
        Object resourceId = row.get("resourceId");
        vo.setRelationId(relationId == null ? null : Long.valueOf(String.valueOf(relationId)));
        vo.setResourceId(resourceId == null ? null : Long.valueOf(String.valueOf(resourceId)));
        vo.setResourceName((String) row.get("resourceName"));
        vo.setFileType((String) row.get("fileType"));
        Object fileSize = row.get("fileSize");
        vo.setFileSize(fileSize == null ? null : Long.valueOf(String.valueOf(fileSize)));
        vo.setFilePath((String) row.get("filePath"));
        Object isRequired = row.get("isRequired");
        vo.setIsRequired(convertToInteger(isRequired));
        Object kp = row.get("knowledgePoint");
        if (kp instanceof String && !((String) kp).isEmpty()) {
            try {
                List<String> arr = om.readValue((String) kp, om.getTypeFactory().constructCollectionType(List.class, String.class));
                vo.setKnowledgePoint(arr);
            } catch (Exception ignore) {
                vo.setKnowledgePoint(null);
            }
        } else {
            vo.setKnowledgePoint(null);
        }
        Object sortOrder = row.get("sortOrder");
        vo.setSortOrder(sortOrder == null ? null : Integer.valueOf(String.valueOf(sortOrder)));
        return vo;
    }

    /**
     * 为目录批量添加资源。
     *
     * @param catalogId 目录ID
     * @param resourceIds 资源ID列表
     * @return 是否添加成功
     */
    public boolean addResources(Long catalogId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return true;
        }
        
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        Date now = new Date();
        
        List<AirpCourseCatalogResource> list = new ArrayList<>();
        int order = 0;
        for (Long rid : resourceIds) {
            // 检查资源是否已存在，如果存在则跳过
            Long existingRelationId = mapper.selectRelationIdByCatalogIdAndResourceId(catalogId, rid);
            if (existingRelationId != null) {
                // 已存在的资源，跳过（continue）
                continue;
            }
            
            AirpCourseCatalogResource r = new AirpCourseCatalogResource();
            r.setCatalogId(catalogId);
            r.setResourceId(rid);
            r.setIsRequired(0);
            r.setSortOrder(order++);
            r.setKnowledgePoint(null);
            r.setCreateBy(userId);
            r.setCreateUser(username);
            r.setCreateTime(now);
            r.setUpdateBy(userId);
            r.setUpdateUser(username);
            r.setUpdateTime(now);
            list.add(r);
        }
        
        // 如果没有需要插入的记录，直接返回成功
        if (list.isEmpty()) {
            return true;
        }
        
        return mapper.insertBatch(list) > 0;
    }

    /**
     * 从目录移除资源。
     *
     * @param catalogId 目录ID
     * @param resourceIds 资源ID列表
     * @return 是否移除成功
     */
    public boolean removeResources(Long catalogId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return true;
        }
        return mapper.deleteByCatalogIdAndResourceIds(catalogId, resourceIds) > 0;
    }

    /**
     * 更新目录-资源设置（是否必学）。
     *
     * @param catalogId 目录ID
     * @param resourceId 资源ID
     * @param isRequired 是否必学（0否 1是）
     * @return 是否更新成功
     */
    public boolean updateRequired(Long catalogId, Long resourceId, Integer isRequired, List<String> knowledgePoint) {
        // 先查询关系ID
        Long relationId = mapper.selectRelationIdByCatalogIdAndResourceId(catalogId, resourceId);
        if (relationId == null) {
            return false;
        }
        
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        
        // 处理知识点：如果传入空数组，表示清空知识点（转换为 "[]"）；如果传入 null，不更新该字段
        String kpJson = null;
        if (knowledgePoint != null) {
            try {
                // 空数组也转换为JSON字符串 "[]" 表示清空
                kpJson = new ObjectMapper().writeValueAsString(knowledgePoint);
            } catch (Exception ignore) {
                kpJson = null;
            }
        }
        
        return mapper.updateResourceSetting(relationId, isRequired, kpJson, userId, username) > 0;
    }

    /**
     * 更新目录资源的排序
     *
     * @param catalogId 目录ID
     * @param relationIds 关联ID列表（按新顺序排列）
     * @return 是否更新成功
     */
    public boolean updateSortOrder(Long catalogId, List<Long> relationIds) {
        if (relationIds == null || relationIds.isEmpty()) {
            return false;
        }

        // 验证：检查所有 relationId 是否都属于该 catalogId
        int validCount = mapper.countByCatalogIdAndRelationIds(catalogId, relationIds);
        if (validCount != relationIds.size()) {
            return false;
        }

        // 批量更新排序
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        int updatedCount = mapper.updateSortOrderBatch(catalogId, relationIds, userId, username);
        return updatedCount > 0;
    }

    /**
     * 安全地将对象转换为Integer（支持布尔值、字符串、整数等）
     *
     * @param value 待转换的值
     * @return Integer值，null表示输入为null或无法转换
     */
    private Integer convertToInteger(Object value) {
        if (value == null) {
            return null;
        }
        
        // 如果是Integer类型，直接返回
        if (value instanceof Integer) {
            return (Integer) value;
        }
        
        // 如果是布尔类型，true->1, false->0
        if (value instanceof Boolean) {
            return ((Boolean) value) ? 1 : 0;
        }
        
        // 如果是Long类型，转换为Integer
        if (value instanceof Long) {
            return ((Long) value).intValue();
        }
        
        // 如果是字符串，尝试解析
        if (value instanceof String) {
            String str = ((String) value).trim();
            if (str.isEmpty()) {
                return null;
            }
            // 处理布尔字符串
            if ("true".equalsIgnoreCase(str)) {
                return 1;
            }
            if ("false".equalsIgnoreCase(str)) {
                return 0;
            }
            // 处理数字字符串
            try {
                return Integer.valueOf(str);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        
        // 其他类型，尝试转换为字符串再解析
        try {
            String str = String.valueOf(value);
            if ("true".equalsIgnoreCase(str)) {
                return 1;
            }
            if ("false".equalsIgnoreCase(str)) {
                return 0;
            }
            return Integer.valueOf(str);
        } catch (Exception e) {
            return null;
        }
    }
}

