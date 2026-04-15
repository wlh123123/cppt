package com.airp.service.biz.course;

import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpCourseCatalogHomeworkMapper;
import com.airp.mapper.AirpCourseCatalogHomeworkSettingMapper;
import com.airp.mapper.AirpCourseCatalogMapper;
import com.airp.mapper.AirpCourseCatalogResourceMapper;
import com.airp.model.dto.response.course.CourseCatalogTreeResponseVO;
import com.airp.model.entity.course.AirpCourseCatalog;
// 去接口化
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AirpCourseCatalogServiceImpl
 * 
 * <p>课程目录服务实现，提供目录树查询、子节点查询、节点创建/重命名/删除等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
@Transactional
public class AirpCourseCatalogServiceImpl {

    @Autowired
    private AirpCourseCatalogMapper mapper;

    @Autowired
    private AirpCourseCatalogHomeworkMapper catalogHomeworkMapper;

    @Autowired
    private AirpCourseCatalogHomeworkSettingMapper catalogHomeworkSettingMapper;

    @Autowired
    private AirpCourseCatalogResourceMapper catalogResourceMapper;

    /**
     * 查询课程目录的平铺列表（不组装树形结构）。
     *
     * @param courseId 课程ID
     * @return 平铺目录列表
     */
    public List<AirpCourseCatalog> list(Long courseId) {
        return mapper.selectByCourseId(courseId);
    }

    /**
     * 查询课程目录的树形结构。
     *
     * @param courseId 课程ID
     * @return 树形目录列表（根节点集合）
     */
    public List<AirpCourseCatalog> listTree(Long courseId) {
        List<AirpCourseCatalog> all = mapper.selectByCourseId(courseId);
        
        // 数据修复：如果parentId等于自己的id，则设为null（作为根节点）
        for (AirpCourseCatalog node : all) {
            if (node.getParentId() != null && node.getParentId().equals(node.getId())) {
                node.setParentId(null);
            }
        }
        
        Map<Long, List<AirpCourseCatalog>> childrenMap = all.stream()
                .filter(x -> x.getParentId() != null)
                .collect(Collectors.groupingBy(AirpCourseCatalog::getParentId));

        Map<Long, AirpCourseCatalog> idMap = all.stream().collect(Collectors.toMap(AirpCourseCatalog::getId, x -> x));
        for (AirpCourseCatalog node : all) {
            List<AirpCourseCatalog> children = childrenMap.get(node.getId());
            if (children != null) {
                node.setChildren(children);
            }
        }
        // 根节点：parent_id 为 null
        return all.stream().filter(x -> x.getParentId() == null).collect(Collectors.toList());
    }

    /**
     * 查询课程目录的树形结构（响应VO）。
     *
     * @param courseId 课程ID
     * @return 树形目录响应
     */
    public List<CourseCatalogTreeResponseVO> getCatalogTree(Long courseId) {
        List<AirpCourseCatalog> catalogs = mapper.selectByCourseId(courseId);
        return buildCatalogTree(catalogs, null);
    }

    /**
     * 构建课程目录树形结构。
     *
     * @param catalogs 平铺目录列表
     * @param parentId 父节点ID，根为 null
     * @return 树形目录
     */
    private List<CourseCatalogTreeResponseVO> buildCatalogTree(List<AirpCourseCatalog> catalogs, Long parentId) {
        List<CourseCatalogTreeResponseVO> tree = new ArrayList<>();

        for (AirpCourseCatalog catalog : catalogs) {
            if (Objects.equals(parentId, catalog.getParentId())) {
                CourseCatalogTreeResponseVO treeNode = new CourseCatalogTreeResponseVO();
                // 复制基本属性
                treeNode.setId(catalog.getId());
                treeNode.setCourseId(catalog.getCourseId());
                treeNode.setParentId(catalog.getParentId());
                treeNode.setName(catalog.getName());
                treeNode.setSortOrder(catalog.getSortOrder());
                treeNode.setStatus(catalog.getStatus());
                
                // 使用工具类转换审计字段
                VOConverterUtils.convertAuditFields(
                    treeNode,
                    catalog.getCreateBy(),
                    catalog.getCreateUser(),
                    catalog.getCreateTime(),
                    catalog.getUpdateBy(),
                    catalog.getUpdateUser(),
                    catalog.getUpdateTime()
                );
                
                // 递归构建子节点
                List<CourseCatalogTreeResponseVO> children = buildCatalogTree(catalogs, catalog.getId());
                treeNode.setChildren(children);
                treeNode.setLeaf(children.isEmpty());
                treeNode.setExpanded(false);
                
                tree.add(treeNode);
            }
        }
        
        // 按排序字段排序
        tree.sort(Comparator.comparing(CourseCatalogTreeResponseVO::getSortOrder));
        
        return tree;
    }

    /**
     * 查询某父节点下的直接子目录列表。
     *
     * @param courseId 课程ID
     * @param parentId 父目录ID
     * @return 子目录列表
     */
    public List<AirpCourseCatalog> listChildren(Long courseId, Long parentId) {
        return mapper.selectByCourseIdAndParentId(courseId, parentId);
    }

    /**
     * 创建目录节点。
     *
     * @param courseId 课程ID
     * @param parentId 父目录ID，根为 null
     * @param name 目录名称
     * @return 新节点ID
     * @throws BusinessException 参数不合法或插入失败
     */
    public Long createNode(Long courseId, Long parentId, String name) {
        System.out.println("创建目录参数: courseId=" + courseId + ", parentId=" + parentId + ", name=" + name);
        
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("目录名称不能为空");
        }
        
        // 验证parentId是否有效（如果不为null）
        if (parentId != null) {
            AirpCourseCatalog parentNode = mapper.selectById(parentId);
            if (parentNode == null) {
                throw new BusinessException("父目录不存在，ID: " + parentId);
            }
            if (!parentNode.getCourseId().equals(courseId)) {
                throw new BusinessException("父目录不属于当前课程");
            }
            System.out.println("验证父目录: " + parentNode.getName() + " (ID: " + parentNode.getId() + ")");
        }
        
        AirpCourseCatalog node = new AirpCourseCatalog();
        node.setCourseId(courseId);
        node.setParentId(parentId);
        node.setName(name.trim());
        node.setSortOrder(0);
        node.setStatus("0");
        
        // 设置操作人信息
        node.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        node.setCreateUser(SecurityUtils.getUsername());
        
        int result = mapper.insert(node);
        if (result <= 0) {
            throw new BusinessException("创建目录失败");
        }
        
        System.out.println("创建目录成功: id=" + node.getId() + ", parentId=" + node.getParentId() + ", name=" + node.getName());
        return node.getId();
    }

    /**
     * 重命名目录节点。
     *
     * @param id 节点ID
     * @param name 新名称
     * @return 是否成功
     */
    public boolean renameNode(Long id, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("目录名称不能为空");
        }
        AirpCourseCatalog n = new AirpCourseCatalog();
        n.setId(id);
        n.setName(name.trim());
        
        // 设置操作人信息
        n.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        n.setUpdateUser(SecurityUtils.getUsername());
        
        return mapper.updateById(n) > 0;
    }

    /**
     * 删除目录节点（物理删除）。
     *
     * @param id 节点ID
     * @return 是否成功
     */
    public boolean deleteNode(Long id) {
        if (id == null) {
            return false;
        }
        java.util.List<Long> ids = new java.util.ArrayList<>();
        ids.add(id);
        return mapper.deleteByIds(ids) > 0;
    }

    /**
     * 删除目录节点及其所有子节点（物理删除）。
     *
     * <p>基于课程ID先查询出该课程的全部目录结构，然后从指定节点开始向下递归，
     * 收集所有子节点ID，一并执行软删除。</p>
     *
     * @param courseId 课程ID
     * @param rootId   要删除的根目录ID
     * @return 所有相关节点是否都删除成功（任一删除失败则返回 false）
     */
    public boolean deleteNodeWithChildren(Long courseId, Long rootId) {
        if (courseId == null || rootId == null) {
            return false;
        }

        // 查询该课程下的全部目录节点
        List<AirpCourseCatalog> all = mapper.selectByCourseId(courseId);
        if (all == null || all.isEmpty()) {
            return false;
        }

        // 构建 parentId -> children 映射
        Map<Long, List<AirpCourseCatalog>> childrenMap = all.stream()
                .filter(node -> node.getParentId() != null)
                .collect(Collectors.groupingBy(AirpCourseCatalog::getParentId));

        // 递归收集 rootId 及其所有子节点ID
        Set<Long> toDeleteIds = new HashSet<>();
        collectCatalogIdsRecursively(rootId, childrenMap, toDeleteIds);

        if (toDeleteIds.isEmpty()) {
            return false;
        }

        // 批量物理删除目录本身
        java.util.List<Long> idList = new java.util.ArrayList<>(toDeleteIds);
        int affectedCatalog = mapper.deleteByIds(idList);

        // 同步清理关联数据：目录-作业、作业基础设置、目录-资源
        if (!idList.isEmpty()) {
            catalogHomeworkMapper.deleteByCatalogIds(idList);
            catalogHomeworkSettingMapper.deleteByCatalogIds(idList);
            catalogResourceMapper.deleteByCatalogIds(idList);
        }

        return affectedCatalog == idList.size();
    }

    /**
     * 递归收集指定目录节点及其所有子节点的ID。
     */
    private void collectCatalogIdsRecursively(Long currentId,
                                              Map<Long, List<AirpCourseCatalog>> childrenMap,
                                              Set<Long> acc) {
        if (currentId == null || acc.contains(currentId)) {
            return;
        }
        acc.add(currentId);
        List<AirpCourseCatalog> children = childrenMap.get(currentId);
        if (children != null && !children.isEmpty()) {
            for (AirpCourseCatalog child : children) {
                collectCatalogIdsRecursively(child.getId(), childrenMap, acc);
            }
        }
    }
}

