package com.airp.service.biz.evaluate;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpHomeworkGroupMapper;
import com.airp.mapper.AirpHomeworkMapper;
import com.airp.model.dto.request.evaluate.CategoryCreateRequest;
import com.airp.model.dto.request.evaluate.CategoryDeleteRequest;
import com.airp.model.dto.request.evaluate.CategoryUpdateRequest;
import com.airp.model.dto.response.evaluate.CategoryVO;
import com.airp.model.entity.evaluate.AirpHomeworkGroup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AirpHomeworkCategoryServiceImpl
 *
 * <p>作业分组管理服务实现</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Service
@Transactional
public class AirpHomeworkCategoryServiceImpl {

    @Autowired
    private AirpHomeworkGroupMapper groupMapper;
    
    @Autowired
    private AirpHomeworkMapper homeworkMapper;
    
    @Autowired
    private AirpHomeworkServiceImpl homeworkService;

    /**
     * 获取分组数据（列表结构）
     *
     * @return 分组列表
     */
    public List<CategoryVO> getList() {
        List<AirpHomeworkGroup> allGroups = groupMapper.selectAllGroups();
        return convertToVOList(allGroups);
    }

    /**
     * 创建分组
     *
     * @param request 创建请求
     * @return 分组ID
     */
    public Long createCategory(CategoryCreateRequest request) {
        if (request.getCategoryName() == null || request.getCategoryName().trim().isEmpty()) {
            throw new BusinessException("分组名称不能为空");
        }

        // 验证父分组是否存在
        if (request.getParentId() != null && request.getParentId() > 0) {
            AirpHomeworkGroup parentGroup = groupMapper.selectById(request.getParentId());
            if (parentGroup == null) {
                throw new BusinessException("父分组不存在，ID: " + request.getParentId());
            }
        }

        AirpHomeworkGroup group = new AirpHomeworkGroup();
        group.setGroupName(request.getCategoryName().trim());
        group.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        group.setDelFlag(0);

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
     * @param categoryId 分组ID
     * @param request 更新请求
     */
    public void updateCategory(Long categoryId, CategoryUpdateRequest request) {
        AirpHomeworkGroup group = groupMapper.selectById(categoryId);
        if (group == null || group.getDelFlag() == 2) {
            throw new BusinessException("分组不存在，ID: " + categoryId);
        }

        if (request.getCategoryName() != null && !request.getCategoryName().trim().isEmpty()) {
            group.setGroupName(request.getCategoryName().trim());
        }

        if (request.getParentId() != null) {
            // 验证父分组是否存在
            if (request.getParentId() > 0) {
                AirpHomeworkGroup parentGroup = groupMapper.selectById(request.getParentId());
                if (parentGroup == null) {
                    throw new BusinessException("父分组不存在，ID: " + request.getParentId());
                }
            }
            group.setParentId(request.getParentId());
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
    public void deleteCategories(CategoryDeleteRequest request) {
        if (request.getCategoryIds() == null || request.getCategoryIds().isEmpty()) {
            throw new BusinessException("分组ID列表不能为空");
        }

        List<AirpHomeworkGroup> allGroups = groupMapper.selectAllGroups();
        Set<Long> targetGroupIds = collectTargetGroupIds(request.getCategoryIds(), allGroups);
        if (targetGroupIds.isEmpty()) {
            return;
        }
        
        List<Long> homeworkIds = homeworkMapper.selectHomeworkIdsByGroupIds(new ArrayList<>(targetGroupIds));
        if (homeworkIds != null && !homeworkIds.isEmpty()) {
            for (Long homeworkId : homeworkIds) {
                if (homeworkService.isHomeworkReferenced(homeworkId)) {
                    throw new BusinessException(ResponseCode.DATA_REFERENCED, "删除失败：分组下存在被课程引用的作业，无法删除");
                }
            }
            homeworkMapper.deleteHomeworkByIds(homeworkIds);
        }
        
        String currentUserId = String.valueOf(SecurityUtils.getUserId());
        String currentUsername = SecurityUtils.getUsername();
        for (AirpHomeworkGroup group : allGroups) {
            if (group == null || group.getGroupId() == null) {
                continue;
            }
            if (!targetGroupIds.contains(group.getGroupId())) {
                continue;
            }
            if (Objects.equals(group.getDelFlag(), 2)) {
                continue;
            }
            group.setDelFlag(2);
            group.setUpdateBy(currentUserId);
            group.setUpdateUser(currentUsername);
            groupMapper.updateById(group);
        }
    }

    /**
     * 转换为VO列表（平铺结构）
     *
     * @param allGroups 所有分组
     * @return VO列表
     */
    private List<CategoryVO> convertToVOList(List<AirpHomeworkGroup> allGroups) {
        if (allGroups == null || allGroups.isEmpty()) {
            return new ArrayList<>();
        }

        // 转换为VO
        return allGroups.stream().map(group -> {
            CategoryVO vo = new CategoryVO();
            vo.setCategoryId(group.getGroupId());
            vo.setCategoryName(group.getGroupName());
            vo.setParentId(group.getParentId());
            vo.setSortOrder(0); // 默认排序
            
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
        }).collect(Collectors.toList());
    }
    
    private Set<Long> collectTargetGroupIds(List<Long> rootIds, List<AirpHomeworkGroup> allGroups) {
        if (rootIds == null || rootIds.isEmpty() || allGroups == null || allGroups.isEmpty()) {
            return Collections.emptySet();
        }
        Map<Long, AirpHomeworkGroup> groupMap = allGroups.stream()
                .filter(g -> g.getGroupId() != null)
                .collect(Collectors.toMap(AirpHomeworkGroup::getGroupId, g -> g, (a, b) -> a));
        Map<Long, List<AirpHomeworkGroup>> childrenMap = allGroups.stream()
                .filter(g -> g.getParentId() != null)
                .collect(Collectors.groupingBy(AirpHomeworkGroup::getParentId));
        Set<Long> result = new LinkedHashSet<>();
        for (Long rootId : rootIds) {
            if (rootId == null) {
                continue;
            }
            if (!groupMap.containsKey(rootId)) {
                continue;
            }
            collectGroupIdsRecursively(rootId, childrenMap, result);
        }
        return result;
    }
    
    private void collectGroupIdsRecursively(Long groupId,
                                            Map<Long, List<AirpHomeworkGroup>> childrenMap,
                                            Set<Long> holder) {
        if (groupId == null || holder.contains(groupId)) {
            return;
        }
        holder.add(groupId);
        List<AirpHomeworkGroup> children = childrenMap.get(groupId);
        if (children == null || children.isEmpty()) {
            return;
        }
        for (AirpHomeworkGroup child : children) {
            if (child == null || child.getGroupId() == null) {
                continue;
            }
            collectGroupIdsRecursively(child.getGroupId(), childrenMap, holder);
        }
    }
}
