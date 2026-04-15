package com.airp.service.biz.course;

import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpCourseBaseMapper;
import com.airp.mapper.AirpCourseGroupMapper;
import com.airp.model.dto.request.course.CourseGroupCreateRequest;
import com.airp.model.dto.request.course.CourseGroupDeleteRequest;
import com.airp.model.dto.request.course.CourseGroupUpdateRequest;
import com.airp.model.dto.response.course.CourseGroupVO;
import com.airp.model.entity.course.AirpCourseBase;
import com.airp.model.entity.course.AirpCourseGroup;
import com.airp.model.enums.CourseType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AirpCourseGroupServiceImpl
 *
 * <p>课程分组管理服务实现</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/15
 */
@Service
@Transactional
public class AirpCourseGroupServiceImpl {

    @Autowired
    private AirpCourseGroupMapper groupMapper;
    
    @Autowired
    private AirpCourseBaseMapper courseBaseMapper;

    /**
     * 获取分组数据（列表结构）
     *
     * @param courseType 课程类型（不传则默认查询 0=普通课程）
     * @return 分组列表
     */
    public List<CourseGroupVO> getList(String courseType) {
        // 如果 courseType 为空，默认使用 '0'
        String queryType = StringUtils.isNotBlank(courseType) ? courseType : CourseType.COURSE.getCode();
        List<AirpCourseGroup> allGroups = groupMapper.selectAllGroups(queryType);
        return convertToVOList(allGroups);
    }

    /**
     * 创建分组
     *
     * @param request 创建请求
     * @return 分组ID
     */
    public Long createGroup(CourseGroupCreateRequest request) {
        if (request.getGroupName() == null || request.getGroupName().trim().isEmpty()) {
            throw new BusinessException("分组名称不能为空");
        }

        // 验证父分组是否存在
        if (request.getParentId() != null && request.getParentId() > 0) {
            AirpCourseGroup parentGroup = groupMapper.selectById(request.getParentId());
            if (parentGroup == null) {
                throw new BusinessException("父分组不存在，ID: " + request.getParentId());
            }
            // 验证父分组的课程类型是否一致
            String parentCourseType = parentGroup.getCourseType();
            String requestCourseType = StringUtils.defaultIfBlank(request.getCourseType(), CourseType.COURSE.getCode());
            if (!StringUtils.equals(parentCourseType, requestCourseType)) {
                throw new BusinessException("子分组的课程类型必须与父分组一致");
            }
        }

        AirpCourseGroup group = new AirpCourseGroup();
        group.setGroupName(request.getGroupName().trim());
        group.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        group.setCourseType(StringUtils.defaultIfBlank(request.getCourseType(), CourseType.COURSE.getCode()));
        group.setDelFlag("0");

        // 设置操作人信息
        group.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        group.setCreateUser(SecurityUtils.getUsername());
        group.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        group.setUpdateUser(SecurityUtils.getUsername());

        int result = groupMapper.insert(group);
        if (result <= 0) {
            throw new BusinessException("创建分组失败");
        }
        return group.getGroupId();
    }

    /**
     * 修改分组
     *
     * @param groupId 分组ID
     * @param request 更新请求
     */
    public void updateGroup(Long groupId, CourseGroupUpdateRequest request) {
        AirpCourseGroup group = groupMapper.selectById(groupId);
        if (group == null || "2".equals(group.getDelFlag())) {
            throw new BusinessException("分组不存在，ID: " + groupId);
        }

        if (request.getGroupName() != null && !request.getGroupName().trim().isEmpty()) {
            group.setGroupName(request.getGroupName().trim());
        }

        if (request.getParentId() != null) {
            // 验证父分组是否存在
            if (request.getParentId() > 0) {
                AirpCourseGroup parentGroup = groupMapper.selectById(request.getParentId());
                if (parentGroup == null) {
                    throw new BusinessException("父分组不存在，ID: " + request.getParentId());
                }
                // 验证父分组的课程类型是否一致
                String parentCourseType = parentGroup.getCourseType();
                String requestCourseType = StringUtils.defaultIfBlank(request.getCourseType(), group.getCourseType());
                if (!StringUtils.equals(parentCourseType, requestCourseType)) {
                    throw new BusinessException("子分组的课程类型必须与父分组一致");
                }
            }
            group.setParentId(request.getParentId());
        }

        if (StringUtils.isNotBlank(request.getCourseType())) {
            // 如果修改了课程类型，需要验证子分组是否一致
            if (!StringUtils.equals(group.getCourseType(), request.getCourseType())) {
                // 检查是否有子分组
                List<AirpCourseGroup> children = groupMapper.selectAllGroups(group.getCourseType());
                boolean hasChildren = children.stream()
                        .anyMatch(g -> g.getParentId() != null && g.getParentId().equals(groupId));
                if (hasChildren) {
                    throw new BusinessException("存在子分组时，不能修改课程类型");
                }
            }
            group.setCourseType(request.getCourseType());
        }

        // 设置操作人信息
        group.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        group.setUpdateUser(SecurityUtils.getUsername());

        int result = groupMapper.updateById(group);
        if (result <= 0) {
            throw new BusinessException("修改分组失败");
        }
    }

    /**
     * 批量删除分组
     *
     * @param request 删除请求
     */
    public void deleteGroups(CourseGroupDeleteRequest request) {
        if (request.getGroupIds() == null || request.getGroupIds().isEmpty()) {
            throw new BusinessException("分组ID列表不能为空");
        }

        List<AirpCourseGroup> allGroups = groupMapper.selectAllGroups(null);
        Set<Long> targetGroupIds = collectTargetGroupIds(request.getGroupIds(), allGroups);
        if (targetGroupIds.isEmpty()) {
            return;
        }

        List<String> categoryIds = targetGroupIds.stream()
                .filter(Objects::nonNull)
                .map(String::valueOf)
                .collect(Collectors.toList());
        if (!categoryIds.isEmpty()) {
            List<Long> courseIds = courseBaseMapper.selectCourseIdsByCategoryIds(categoryIds);
            if (courseIds != null && !courseIds.isEmpty()) {
                Long[] toDelete = courseIds.toArray(new Long[0]);
                courseBaseMapper.deleteAirpCourseBaseByCourseIds(toDelete);
            }
        }

        String currentUserId = String.valueOf(SecurityUtils.getUserId());
        String currentUsername = SecurityUtils.getUsername();
        for (AirpCourseGroup group : allGroups) {
            if (group == null || group.getGroupId() == null) {
                continue;
            }
            if (!targetGroupIds.contains(group.getGroupId())) {
                continue;
            }
            if ("2".equals(group.getDelFlag())) {
                continue;
            }
            group.setDelFlag("2");
            group.setUpdateBy(currentUserId);
            group.setUpdateUser(currentUsername);
            groupMapper.updateById(group);
        }
    }

    /**
     * 根据课程列表构建课程分组树（返回平铺列表）
     * 
     * <p>从课程列表中提取所有相关的分组ID（包括父分组），构建完整的分组树结构，
     * 然后按层级顺序平铺成列表返回。</p>
     * 
     * @param courses 课程列表
     * @return 分组列表（平铺结构，按层级顺序）
     */
    public List<CourseGroupVO> buildGroupTreeFromCourses(List<AirpCourseBase> courses) {
        if (courses == null || courses.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 1. 从课程列表中提取所有分组ID（去重）
        Set<Long> groupIds = courses.stream()
            .map(com.airp.model.entity.course.AirpCourseBase::getCourseCategoryId)
            .filter(Objects::nonNull)
            .map(categoryId -> {
                try {
                    return Long.parseLong(categoryId);
                } catch (NumberFormatException e) {
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        
        if (groupIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 2. 查询所有相关分组（包括父分组）
        Set<Long> allGroupIds = getAllRelatedGroupIds(groupIds);
        
        if (allGroupIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 3. 查询所有分组数据
        List<AirpCourseGroup> allGroups = groupMapper.selectByIds(new ArrayList<>(allGroupIds));
        
        if (allGroups.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 4. 构建分组映射
        Map<Long, AirpCourseGroup> groupMap = allGroups.stream()
            .collect(Collectors.toMap(AirpCourseGroup::getGroupId, g -> g));
        
        // 5. 构建树形结构（内部使用），然后平铺成列表
        return flattenGroupTree(allGroups, groupMap);
    }
    
    /**
     * 获取所有相关分组ID（包括父分组）
     * 
     * @param groupIds 初始分组ID集合
     * @return 所有相关分组ID集合（包括父分组）
     */
    private Set<Long> getAllRelatedGroupIds(Set<Long> groupIds) {
        Set<Long> allGroupIds = new HashSet<>(groupIds);
        Set<Long> processedIds = new HashSet<>();
        Queue<Long> queue = new LinkedList<>(groupIds);
        
        // 广度优先搜索，向上查找所有父分组
        while (!queue.isEmpty()) {
            Long currentGroupId = queue.poll();
            if (processedIds.contains(currentGroupId)) {
                continue;
            }
            processedIds.add(currentGroupId);
            
            // 查询当前分组
            AirpCourseGroup group = groupMapper.selectById(currentGroupId);
            if (group != null && !"2".equals(group.getDelFlag())) {
                allGroupIds.add(currentGroupId);
                
                // 如果有父分组，继续向上查找
                Long parentId = group.getParentId();
                if (parentId != null && parentId != 0 && !processedIds.contains(parentId)) {
                    allGroupIds.add(parentId);
                    queue.offer(parentId);
                }
            }
        }
        
        return allGroupIds;
    }
    
    /**
     * 将分组树平铺成列表（按层级顺序：先父后子）
     * 
     * @param allGroups 所有分组
     * @param groupMap 分组ID到分组对象的映射
     * @return 平铺的分组列表
     */
    private List<CourseGroupVO> flattenGroupTree(List<AirpCourseGroup> allGroups, Map<Long, AirpCourseGroup> groupMap) {
        // 构建父子关系映射
        Map<Long, List<AirpCourseGroup>> childrenMap = allGroups.stream()
            .filter(g -> g.getParentId() != null && g.getParentId() != 0)
            .collect(Collectors.groupingBy(AirpCourseGroup::getParentId));
        
        // 找出根节点
        List<AirpCourseGroup> rootGroups = allGroups.stream()
            .filter(g -> g.getParentId() == null || g.getParentId() == 0)
            .collect(Collectors.toList());
        
        // 按层级顺序遍历树，平铺成列表
        List<CourseGroupVO> result = new ArrayList<>();
        Queue<AirpCourseGroup> queue = new LinkedList<>(rootGroups);
        
        while (!queue.isEmpty()) {
            AirpCourseGroup group = queue.poll();
            
            // 转换为VO并添加到结果列表
            CourseGroupVO vo = convertToVO(group);
            result.add(vo);
            
            // 将子节点加入队列（按创建时间排序）
            List<AirpCourseGroup> children = childrenMap.getOrDefault(group.getGroupId(), new ArrayList<>());
            children.sort((a, b) -> {
                if (a.getCreateTime() != null && b.getCreateTime() != null) {
                    return a.getCreateTime().compareTo(b.getCreateTime());
                }
                return 0;
            });
            queue.addAll(children);
        }
        
        return result;
    }
    
    /**
     * 转换为VO列表（平铺结构）
     *
     * @param allGroups 所有分组
     * @return VO列表
     */
    private List<CourseGroupVO> convertToVOList(List<AirpCourseGroup> allGroups) {
        if (allGroups == null || allGroups.isEmpty()) {
            return new ArrayList<>();
        }

        // 转换为VO
        return allGroups.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    /**
     * 将分组实体转换为VO
     * 
     * @param group 分组实体
     * @return 分组VO
     */
    private CourseGroupVO convertToVO(AirpCourseGroup group) {
        CourseGroupVO vo = new CourseGroupVO();
        vo.setGroupId(group.getGroupId());
        vo.setGroupName(group.getGroupName());
        vo.setParentId(group.getParentId());
        vo.setCourseType(group.getCourseType());
        vo.setSortOrder(0);
        
        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            group.getCreateBy(),
            group.getCreateUser(),
            group.getCreateTime(),
            group.getUpdateBy(),
            group.getUpdateUser(),
            group.getUpdateTime()
        );
        
        return vo;
    }

    private Set<Long> collectTargetGroupIds(List<Long> rootIds, List<AirpCourseGroup> allGroups) {
        if (rootIds == null || rootIds.isEmpty() || allGroups == null || allGroups.isEmpty()) {
            return Collections.emptySet();
        }
        Map<Long, AirpCourseGroup> groupMap = allGroups.stream()
                .filter(g -> g.getGroupId() != null)
                .collect(Collectors.toMap(AirpCourseGroup::getGroupId, g -> g, (a, b) -> a));
        Map<Long, List<AirpCourseGroup>> childrenMap = allGroups.stream()
                .filter(g -> g.getParentId() != null && g.getParentId() != 0)
                .collect(Collectors.groupingBy(AirpCourseGroup::getParentId));
        Set<Long> result = new LinkedHashSet<>();
        for (Long rootId : rootIds) {
            if (rootId == null || !groupMap.containsKey(rootId)) {
                continue;
            }
            collectGroupIdsRecursively(rootId, childrenMap, result);
        }
        return result;
    }

    private void collectGroupIdsRecursively(Long groupId,
                                            Map<Long, List<AirpCourseGroup>> childrenMap,
                                            Set<Long> holder) {
        if (groupId == null || holder.contains(groupId)) {
            return;
        }
        holder.add(groupId);
        List<AirpCourseGroup> children = childrenMap.get(groupId);
        if (children == null || children.isEmpty()) {
            return;
        }
        for (AirpCourseGroup child : children) {
            if (child == null || child.getGroupId() == null) {
                continue;
            }
            collectGroupIdsRecursively(child.getGroupId(), childrenMap, holder);
        }
    }
}

