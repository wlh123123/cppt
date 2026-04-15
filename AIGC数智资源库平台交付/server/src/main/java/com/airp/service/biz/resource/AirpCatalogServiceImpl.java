package com.airp.service.biz.resource;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.airp.common.core.domain.PageResponse;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpCatalogMapper;
import com.airp.mapper.AirpCatalogAttributeMapper;
import com.airp.mapper.AirpResourceCatalogMapper;
import com.airp.mapper.AirpResourceCatalogValueMapper;
import com.airp.model.dto.request.resource.CreateCatalogRequest;
import com.airp.model.dto.request.resource.UpdateCatalogRequest;
import com.airp.model.dto.response.resource.CatalogVO;
import com.airp.model.entity.resource.AirpCatalog;
import com.airp.model.entity.resource.AirpCatalogAttribute;
// import com.airp.service.biz.IAirpCatalogService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AirpCatalogServiceImpl
 * 
 * <p>编目服务实现，提供编目的分页查询、详情、创建、更新与删除等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
@Transactional
public class AirpCatalogServiceImpl {

    @Autowired
    private AirpCatalogMapper catalogMapper;

    @Autowired
    private AirpCatalogAttributeMapper catalogAttributeMapper;

    @Autowired
    private AirpResourceCatalogMapper resourceCatalogMapper;

    @Autowired
    private AirpResourceCatalogValueMapper resourceCatalogValueMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 分页查询编目列表。
     *
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页数量
     * @param keyword 关键字（可为空）
     * @param sortField 排序字段（可选）：resourceCount资源数量、catalogName编目名称、sortOrder排序、createTime创建时间
     * @param sortOrder 排序方向（可选，默认0）：0=升序ASC，1=降序DESC
     * @return 分页结果，包含编目数据与总数
     */
    public PageResponse<CatalogVO> getCatalogList(Integer pageNum, Integer pageSize, String keyword, String sortField, Integer sortOrder) {
        // 设置分页
        PageHelper.startPage(pageNum, pageSize);
        
        // 处理排序
        if (sortField != null && !sortField.isEmpty()) {
            String orderBy = buildOrderByClause(sortField, sortOrder);
            PageHelper.orderBy(orderBy);
        } else {
            // 默认按排序字段和创建时间排序
            PageHelper.orderBy("c.sort_order ASC, c.create_time DESC");
        }
        
        // 查询编目列表（Entity，SQL已关联资源数量）
        List<AirpCatalog> catalogEntityList = catalogMapper.selectCatalogList(keyword);
        
        // 转换为 VO 并设置资源数量（SQL已包含resource_count）
        List<CatalogVO> catalogList = catalogEntityList.stream().map(catalog -> {
            CatalogVO vo = convertToVO(catalog);
            // 从实体中获取资源数量（SQL查询时已关联）
            vo.setResourceCount(catalog.getResourceCount() != null ? catalog.getResourceCount() : 0L);
            vo.setDeletable(vo.getResourceCount() == 0);
            loadCatalogAttributes(vo);
            return vo;
        }).collect(Collectors.toList());
        
        // 构建分页信息
        PageInfo<AirpCatalog> pageInfo = new PageInfo<>(catalogEntityList);
        
        return PageResponse.of(catalogList, pageInfo.getTotal(), pageNum, pageSize, "查询成功");
    }
    
    /**
     * 构建排序子句
     * @param sortField 排序字段（驼峰格式，如：resourceCount, catalogName, sortOrder, createTime）
     * @param sortOrder 排序方向（0=升序ASC，1=降序DESC，null=默认升序）
     * @return SQL排序子句
     */
    private String buildOrderByClause(String sortField, Integer sortOrder) {
        if (sortField == null || sortField.isEmpty()) {
            return "";
        }
        
        String direction = (sortOrder != null && sortOrder == 1) ? "DESC" : "ASC";
        
        // 字段映射
        String dbField;
        switch (sortField.toLowerCase()) {
            case "resourcecount":
            case "resource_count":
                dbField = "resource_count";
                break;
            case "catalogname":
            case "catalog_name":
                dbField = "c.catalog_name";
                break;
            case "sortorder":
            case "sort_order":
                dbField = "c.sort_order";
                break;
            case "createtime":
            case "create_time":
                dbField = "c.create_time";
                break;
            case "updatetime":
            case "update_time":
                dbField = "c.update_time";
                break;
            default:
                dbField = "c.sort_order";
        }
        
        return dbField + " " + direction;
    }

    /**
     * 根据ID获取编目详情。
     *
     * @param id 编目ID
     * @return 编目详情
     * @throws BusinessException 当ID为空或编目不存在
     */
    public CatalogVO getCatalogById(Long id) {
        if (id == null) {
            throw new BusinessException("编目ID不能为空");
        }
        
        AirpCatalog catalogEntity = catalogMapper.selectCatalogById(id);
        if (catalogEntity == null) {
            throw new BusinessException("编目不存在或已被删除");
        }
        
        // 查询资源数量
        Map<Long, Long> resourceCountMap = catalogMapper.selectResourceCountByCatalogIds(java.util.Collections.singletonList(id))
                .stream()
                .collect(Collectors.toMap(
                        m -> (Long) m.get("catalogId"),
                        m -> ((Number) m.get("resourceCount")).longValue()
                ));
        
        CatalogVO catalog = convertToVO(catalogEntity);
        catalog.setResourceCount(resourceCountMap.getOrDefault(id, 0L));
        catalog.setDeletable(catalog.getResourceCount() == 0);
        loadCatalogAttributes(catalog);
        return catalog;
    }

    /**
     * 创建编目并保存其属性。
     *
     * @param request 创建请求参数
     * @return 是否创建成功
     * @throws BusinessException 当名称重复或插入失败
     */
    public boolean createCatalog(CreateCatalogRequest request) {
        // 验证编目名称是否重复
        int existCount = catalogMapper.checkCatalogNameExists(request.getCatalogName(), null);
        if (existCount > 0) {
            throw new BusinessException("编目名称已存在");
        }
        
        // 创建编目对象
        AirpCatalog catalog = new AirpCatalog();
        BeanUtils.copyProperties(request, catalog);
        
        // 设置创建者信息（ID 与 用户名）
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserName = null;
        try {
            currentUserName = SecurityUtils.getUsername();
        } catch (Exception ignored) {}
        if (currentUserId != null) {
            catalog.setCreateBy(String.valueOf(currentUserId));
        }
        if (org.springframework.util.StringUtils.hasText(currentUserName)) {
            catalog.setCreateUser(currentUserName);
        }
        
        // 插入编目数据库
        int result = catalogMapper.insert(catalog);
        if (result <= 0) {
            throw new BusinessException("创建编目失败");
        }
        
        // 处理属性数据
        if (!CollectionUtils.isEmpty(request.getAttributes())) {
            List<AirpCatalogAttribute> attributes = new ArrayList<>();
            int sortOrder = 0;
            
            for (CreateCatalogRequest.AttributeData attrData : request.getAttributes()) {
                if (StringUtils.hasText(attrData.getAttributeName()) && 
                    StringUtils.hasText(attrData.getAttributeType())) {
                    
                    AirpCatalogAttribute attribute = new AirpCatalogAttribute();
                    attribute.setCatalogId(catalog.getCatalogId());
                    attribute.setAttributeName(attrData.getAttributeName());
                    attribute.setAttributeType(attrData.getAttributeType());
                    attribute.setSortOrder(sortOrder++);
                    // 属性创建人同样遵循：create_by=用户ID，create_user=用户名
                    if (currentUserId != null) {
                        attribute.setCreateBy(String.valueOf(currentUserId));
                    }
                    if (org.springframework.util.StringUtils.hasText(currentUserName)) {
                        attribute.setCreateUser(currentUserName);
                    }
                    
                    // 处理属性值数据
                    try {
                        if ("input".equals(attrData.getAttributeType())) {
                            // 文本类型：将默认值也放在options数组中，统一处理
                            List<String> options = new ArrayList<>();
                            String defaultValue = attrData.getDefaultValue();
                            if (StringUtils.hasText(defaultValue)) {
                                options.add(defaultValue);
                            }
                            String optionsJson = objectMapper.writeValueAsString(options);
                            attribute.setAttributeValue(optionsJson);
                        } else {
                            // 单选/多选类型：保存选项数据
                            if (!CollectionUtils.isEmpty(attrData.getOptions())) {
                                String optionsJson = objectMapper.writeValueAsString(attrData.getOptions());
                                attribute.setAttributeValue(optionsJson);
                            } else {
                                attribute.setAttributeValue("[]");
                            }
                        }
                    } catch (JsonProcessingException e) {
                        throw new BusinessException("处理属性数据失败: " + e.getMessage());
                    }
                    
                    attributes.add(attribute);
                }
            }
            
            // 批量插入属性
            if (!attributes.isEmpty()) {
                catalogAttributeMapper.batchInsertAttributes(attributes);
            }
        }
        
        return true;
    }

    /**
     * 更新编目与属性。
     *
     * @param id 编目ID
     * @param request 更新请求参数
     * @return 是否更新成功
     * @throws BusinessException 当编目不存在、名称冲突或更新失败
     */
    public boolean updateCatalog(Long id, UpdateCatalogRequest request) {
        if (id == null) {
            throw new BusinessException("编目ID不能为空");
        }
        
        // 检查编目是否存在
        AirpCatalog existCatalog = catalogMapper.selectById(id);
        if (existCatalog == null) {
            throw new BusinessException("编目不存在");
        }
        
        // 验证编目名称是否重复（排除自己）
        int existCount = catalogMapper.checkCatalogNameExists(request.getCatalogName(), id);
        if (existCount > 0) {
            throw new BusinessException("编目名称已存在");
        }
        
        // 更新编目信息
        AirpCatalog catalog = new AirpCatalog();
        catalog.setCatalogId(id);
        BeanUtils.copyProperties(request, catalog);
        
        // 设置更新者信息（ID 与 用户名）
        Long updateUserId = SecurityUtils.getUserId();
        String updateUserName = null;
        try {
            updateUserName = SecurityUtils.getUsername();
        } catch (Exception ignored) {}
        if (updateUserId != null) {
            catalog.setUpdateBy(String.valueOf(updateUserId));
        }
        if (org.springframework.util.StringUtils.hasText(updateUserName)) {
            catalog.setUpdateUser(updateUserName);
        }
        
        // 更新编目基本信息
        int result = catalogMapper.updateById(catalog);
        if (result <= 0) {
            throw new BusinessException("更新编目失败");
        }
        
        // 处理属性数据更新
        // 先删除原有属性
        int deletedCount = catalogAttributeMapper.deleteAttributesByCatalogId(id);
        System.out.println("删除了 " + deletedCount + " 个属性记录，编目ID: " + id); // 调试信息
        
        // 重新插入新属性
        if (!CollectionUtils.isEmpty(request.getAttributes())) {
            List<AirpCatalogAttribute> attributes = new ArrayList<>();
            int sortOrder = 0;
            
            for (CreateCatalogRequest.AttributeData attrData : request.getAttributes()) {
                if (StringUtils.hasText(attrData.getAttributeName()) && 
                    StringUtils.hasText(attrData.getAttributeType())) {
                    
                    AirpCatalogAttribute attribute = new AirpCatalogAttribute();
                    attribute.setCatalogId(id);
                    attribute.setAttributeName(attrData.getAttributeName());
                    attribute.setAttributeType(attrData.getAttributeType());
                    attribute.setSortOrder(sortOrder++);
                    if (updateUserId != null) {
                        attribute.setCreateBy(String.valueOf(updateUserId));
                    }
                    if (org.springframework.util.StringUtils.hasText(updateUserName)) {
                        attribute.setCreateUser(updateUserName);
                    }
                    
                    // 处理属性值数据
                    try {
                        if ("input".equals(attrData.getAttributeType())) {
                            // 文本类型：将默认值也放在options数组中，统一处理
                            List<String> options = new ArrayList<>();
                            String defaultValue = attrData.getDefaultValue();
                            if (StringUtils.hasText(defaultValue)) {
                                options.add(defaultValue);
                            }
                            String optionsJson = objectMapper.writeValueAsString(options);
                            attribute.setAttributeValue(optionsJson);
                        } else {
                            // 单选/多选类型：保存选项数据
                            if (!CollectionUtils.isEmpty(attrData.getOptions())) {
                                String optionsJson = objectMapper.writeValueAsString(attrData.getOptions());
                                attribute.setAttributeValue(optionsJson);
                            } else {
                                attribute.setAttributeValue("[]");
                            }
                        }
                    } catch (JsonProcessingException e) {
                        throw new BusinessException("处理属性数据失败: " + e.getMessage());
                    }
                    
                    attributes.add(attribute);
                }
            }
            
            // 批量插入属性
            if (!attributes.isEmpty()) {
                System.out.println("准备插入 " + attributes.size() + " 个新属性记录"); // 调试信息
                catalogAttributeMapper.batchInsertAttributes(attributes);
                System.out.println("成功插入属性记录"); // 调试信息
            } else {
                System.out.println("没有属性需要插入"); // 调试信息
            }
        } else {
            System.out.println("请求中没有属性数据"); // 调试信息
        }
        
        return true;
    }

    /**
     * 物理删除指定编目。
     *
     * @param id 编目ID
     * @return 是否删除成功
     */
    public boolean deleteCatalog(Long id) {
        if (id == null) {
            throw new BusinessException("编目ID不能为空");
        }
        
        // 检查是否有资源关联
        Long resourceCount = resourceCatalogMapper.countResourcesByCatalogId(id);
        if (resourceCount > 0) {
            throw new BusinessException("该编目已被 " + resourceCount + " 个资源引用，无法删除");
        }
        
        // 先物理删除关联的属性
        catalogAttributeMapper.deleteAttributesByCatalogId(id);
        
        // 物理删除编目
        return catalogMapper.deleteById(id) > 0;
    }

    /**
     * 批量物理删除编目。
     *
     * @param ids 编目ID列表
     * @return 是否删除成功
     * @throws BusinessException 当列表为空或存在被引用的编目
     */
    public boolean batchDeleteCatalog(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException("编目ID列表不能为空");
        }
        
        // 检查每个编目是否可删除
        for (Long id : ids) {
            Long resourceCount = resourceCatalogMapper.countResourcesByCatalogId(id);
            if (resourceCount > 0) {
                // 获取编目名称用于错误提示
                AirpCatalog catalog = catalogMapper.selectById(id);
                String catalogName = catalog != null ? catalog.getCatalogName() : "ID:" + id;
                throw new BusinessException("编目「" + catalogName + "」已被 " + resourceCount + " 个资源引用，无法删除");
            }
        }
        
        // 批量物理删除
        for (Long id : ids) {
            // 先物理删除关联的属性
            catalogAttributeMapper.deleteAttributesByCatalogId(id);
            // 物理删除编目
            catalogMapper.deleteById(id);
        }
        
        return true;
    }

    /**
     * 判断编目是否可删除（无资源引用）。
     *
     * @param id 编目ID
     * @return true=可删除，false=不可删除
     */
    public boolean checkCatalogDeletable(Long id) {
        if (id == null) {
            return false;
        }
        
        Long resourceCount = resourceCatalogMapper.countResourcesByCatalogId(id);
        return resourceCount == 0;
    }

    /**
     * 获取所有编目列表，并把设置时的属性值转成属性名
     * @return
     */
    public List<CatalogVO> getAllEnabledCatalogs() {
        List<AirpCatalog> catalogEntityList = catalogMapper.selectCatalogList(null);
        // 转换为 VO 并加载属性数据
        return catalogEntityList.stream().map(catalog -> {
            CatalogVO vo = convertToVO(catalog);
            loadCatalogAttributes(vo);
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 获取所有编目列表，并把设置时的属性值转成属性名，而值则是用户可选的范围
     * 文本属性要特殊处理，要获取户关联过的值
     * @return
     */
    public List<CatalogVO> getAllUserEnabledCatalogs() {
        System.out.println("开始获取所有用户启用的编目列表");
        List<AirpCatalog> catalogEntityList = catalogMapper.selectCatalogList(null);
        System.out.println("查询到编目数量: " + (catalogEntityList != null ? catalogEntityList.size() : 0));
        // 转换为 VO 并加载属性数据（包含用户历史值）
        List<CatalogVO> catalogList = catalogEntityList.stream().map(catalog -> {
            CatalogVO vo = convertToVO(catalog);
            loadCatalogAttributesWithUserValues(vo);
            return vo;
        }).collect(Collectors.toList());
        System.out.println("完成编目属性加载");
        return catalogList;
    }

    /**
     * 将 Entity 转换为 VO
     * 
     * @param catalog Entity 对象
     * @return VO 对象
     */
    private CatalogVO convertToVO(AirpCatalog catalog) {
        if (catalog == null) {
            return null;
        }
        
        CatalogVO vo = new CatalogVO();
        BeanUtils.copyProperties(catalog, vo);
        
        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            catalog.getCreateBy(),
            catalog.getCreateUser(),
            catalog.getCreateTime(),
            catalog.getUpdateBy(),
            catalog.getUpdateUser(),
            catalog.getUpdateTime()
        );
        
        return vo;
    }

    /**
     * 为编目加载属性数据
     * 
     * @param catalog 编目对象
     */
    private void loadCatalogAttributes(CatalogVO catalog) {
        if (catalog == null || catalog.getCatalogId() == null) {
            return;
        }
        
        try {
            // 查询编目属性
            List<AirpCatalogAttribute> attributes = catalogAttributeMapper.selectAttributesByCatalogId(catalog.getCatalogId());
            if (!CollectionUtils.isEmpty(attributes)) {
                List<CatalogVO.CatalogAttributeVO> attributeVOs = new ArrayList<>();
                
                for (AirpCatalogAttribute attr : attributes) {
                    CatalogVO.CatalogAttributeVO attrVO = new CatalogVO.CatalogAttributeVO();
                    attrVO.setAttributeId(attr.getAttributeId());
                    attrVO.setAttributeName(attr.getAttributeName());
                    attrVO.setAttributeType(attr.getAttributeType());
                    
                    // 根据属性类型解析数据
                    if ("input".equals(attr.getAttributeType())) {
                        // 文本类型：attribute_value 现在也存储JSON数组格式
                        attrVO.setDefaultValue("");
                        attrVO.setOptions(new ArrayList<>());
                        
                        if (StringUtils.hasText(attr.getAttributeValue())) {
                            try {
                                // 尝试解析JSON数组数据
                                List<String> rawOptions = objectMapper.readValue(
                                    attr.getAttributeValue(),
                                    new TypeReference<List<String>>() {}
                                );
                                
                                if (!rawOptions.isEmpty()) {
                                    // 将第一个值作为默认值
                                    attrVO.setDefaultValue(rawOptions.get(0));
                                    
                                    // 将所有值转换为选项格式
                                    List<CatalogVO.OptionVO> options = new ArrayList<>();
                                    for (String value : rawOptions) {
                                        CatalogVO.OptionVO optionVO = new CatalogVO.OptionVO();
                                        optionVO.setValue(value);
                                        options.add(optionVO);
                                    }
                                    attrVO.setOptions(options);
                                }
                            } catch (JsonProcessingException e) {
                                // 如果解析失败，可能是旧格式的字符串，直接作为默认值
                                attrVO.setDefaultValue(attr.getAttributeValue());
                                attrVO.setOptions(new ArrayList<>());
                            }
                        }
                    } else {
                        // 单选/多选类型：attribute_value 存储的是选项数据
                        attrVO.setDefaultValue("");
                        
                        if (StringUtils.hasText(attr.getAttributeValue())) {
                            try {
                                // 尝试解析JSON选项数据
                                List<Map<String, Object>> rawOptions = objectMapper.readValue(
                                    attr.getAttributeValue(), 
                                    new TypeReference<List<Map<String, Object>>>() {}
                                );
                                
                                List<CatalogVO.OptionVO> options = new ArrayList<>();
                                for (Map<String, Object> rawOption : rawOptions) {
                                    CatalogVO.OptionVO optionVO = new CatalogVO.OptionVO();
                                    optionVO.setValue(String.valueOf(rawOption.get("value")));
                                    options.add(optionVO);
                                }
                                attrVO.setOptions(options);
                            } catch (JsonProcessingException e) {
                                // 如果解析失败，设置空选项
                                System.err.println("解析属性选项失败: " + e.getMessage());
                                attrVO.setOptions(new ArrayList<>());
                            }
                        } else {
                            attrVO.setOptions(new ArrayList<>());
                        }
                    }
                    
                    attributeVOs.add(attrVO);
                }
                
                catalog.setAttributes(attributeVOs);
            } else {
                catalog.setAttributes(new ArrayList<>());
            }
        } catch (Exception e) {
            // 如果加载属性失败，设置为空列表，不影响主要功能
            System.err.println("加载编目属性失败: " + e.getMessage());
            catalog.setAttributes(new ArrayList<>());
        }
    }

    /**
     * 为编目加载属性数据（包含用户历史值）
     * 对于文本属性，options 中会包含用户历史输入过的值
     * 
     * @param catalog 编目对象
     */
    private void loadCatalogAttributesWithUserValues(CatalogVO catalog) {
        if (catalog == null || catalog.getCatalogId() == null) {
            return;
        }
        
        try {
            // 查询编目属性
            List<AirpCatalogAttribute> attributes = catalogAttributeMapper.selectAttributesByCatalogId(catalog.getCatalogId());
            if (!CollectionUtils.isEmpty(attributes)) {
                List<CatalogVO.CatalogAttributeVO> attributeVOs = new ArrayList<>();
                
                for (AirpCatalogAttribute attr : attributes) {
                    CatalogVO.CatalogAttributeVO attrVO = new CatalogVO.CatalogAttributeVO();
                    attrVO.setAttributeId(attr.getAttributeId());
                    attrVO.setAttributeName(attr.getAttributeName());
                    attrVO.setAttributeType(attr.getAttributeType());
                    
                    // 根据属性类型解析数据
                    if ("input".equals(attr.getAttributeType())) {
                        // 文本类型：defaultValue 使用定义时的默认值，options 使用用户历史值
                        attrVO.setDefaultValue("");
                        attrVO.setOptions(new ArrayList<>());
                        
                        if (StringUtils.hasText(attr.getAttributeValue())) {
                            try {
                                // 尝试解析JSON数组数据获取默认值
                                List<String> rawOptions = objectMapper.readValue(
                                    attr.getAttributeValue(),
                                    new TypeReference<List<String>>() {}
                                );
                                
                                if (!rawOptions.isEmpty()) {
                                    // 将第一个值作为默认值
                                    attrVO.setDefaultValue(rawOptions.get(0));
                                }
                            } catch (JsonProcessingException e) {
                                // 如果解析失败，可能是旧格式的字符串，直接作为默认值
                                attrVO.setDefaultValue(attr.getAttributeValue());
                            }
                        }
                        
                        // 查询用户历史输入的值作为选项
                        try {
                            System.out.println("正在查询用户历史值 - 编目ID: " + catalog.getCatalogId() + ", 属性ID: " + attr.getAttributeId());
                            // 使用现有的方法查询所有用户历史值，然后在应用层过滤
                            List<String> allUserValues = resourceCatalogValueMapper.selectDistinctValuesByAttributeId(attr.getAttributeId());
                            System.out.println("查询到的所有用户历史值数量: " + (allUserValues != null ? allUserValues.size() : 0));
                            
                            // 过滤出属于当前编目的值（这里需要额外的查询逻辑）
                            List<String> userValues = new ArrayList<>();
                            if (!CollectionUtils.isEmpty(allUserValues)) {
                                // 由于没有直接的方法，我们需要通过其他方式过滤
                                // 这里暂时使用所有值，实际应用中可能需要额外的查询
                                userValues = allUserValues;
                            }
                            
                            System.out.println("过滤后的用户历史值数量: " + userValues.size());
                            if (!CollectionUtils.isEmpty(userValues)) {
                                System.out.println("用户历史值: " + userValues);
                                List<CatalogVO.OptionVO> options = new ArrayList<>();
                                for (String value : userValues) {
                                    CatalogVO.OptionVO optionVO = new CatalogVO.OptionVO();
                                    // 处理JSON数组格式的值，提取中括号里面的内容
                                    String processedValue = processJsonArrayValue(value);
                                    optionVO.setValue(processedValue);
                                    options.add(optionVO);
                                }
                                attrVO.setOptions(options);
                            } else {
                                System.out.println("没有找到用户历史值，保持空选项");
                            }
                        } catch (Exception e) {
                            System.err.println("查询用户历史值失败: " + e.getMessage());
                            e.printStackTrace();
                            // 如果查询失败，保持空选项
                        }
                    } else {
                        // 单选/多选类型：使用定义时的选项数据
                        attrVO.setDefaultValue("");
                        
                        if (StringUtils.hasText(attr.getAttributeValue())) {
                            try {
                                // 尝试解析JSON选项数据
                                List<Map<String, Object>> rawOptions = objectMapper.readValue(
                                    attr.getAttributeValue(), 
                                    new TypeReference<List<Map<String, Object>>>() {}
                                );
                                
                                List<CatalogVO.OptionVO> options = new ArrayList<>();
                                for (Map<String, Object> rawOption : rawOptions) {
                                    CatalogVO.OptionVO optionVO = new CatalogVO.OptionVO();
                                    optionVO.setValue(String.valueOf(rawOption.get("value")));
                                    options.add(optionVO);
                                }
                                attrVO.setOptions(options);
                            } catch (JsonProcessingException e) {
                                // 如果解析失败，设置空选项
                                System.err.println("解析属性选项失败: " + e.getMessage());
                                attrVO.setOptions(new ArrayList<>());
                            }
                        } else {
                            attrVO.setOptions(new ArrayList<>());
                        }
                    }
                    
                    attributeVOs.add(attrVO);
                }
                
                catalog.setAttributes(attributeVOs);
            } else {
                catalog.setAttributes(new ArrayList<>());
            }
        } catch (Exception e) {
            // 如果加载属性失败，设置为空列表，不影响主要功能
            System.err.println("加载编目属性失败: " + e.getMessage());
            catalog.setAttributes(new ArrayList<>());
        }
    }

    /**
     * 处理JSON数组格式的值，提取中括号里面的内容
     * 例如：将 "[\"我是AAA\"]" 转换为 "我是AAA"
     * 
     * @param value 原始值
     * @return 处理后的值
     */
    private String processJsonArrayValue(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        
        try {
            // 尝试解析JSON数组
            List<String> jsonArray = objectMapper.readValue(value, new TypeReference<List<String>>() {});
            if (!CollectionUtils.isEmpty(jsonArray)) {
                // 返回第一个值（通常文本属性只有一个值）
                return jsonArray.get(0);
            }
        } catch (JsonProcessingException e) {
            // 如果解析失败，可能是普通字符串，直接返回
            System.out.println("JSON解析失败，使用原始值: " + value);
        }
        
        return value;
    }
}