package com.airp.service.biz.evaluate;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpHomeworkQuestionRelationMapper;
import com.airp.mapper.AirpQuestionBaseMapper;
import com.airp.mapper.AirpQuestionGroupMapper;
import com.airp.mapper.AirpQuestionGroupRelationMapper;
import com.airp.model.dto.request.evaluate.CategoryCreateRequest;
import com.airp.model.dto.request.evaluate.CategoryDeleteRequest;
import com.airp.model.dto.request.evaluate.CategoryUpdateRequest;
import com.airp.model.dto.response.evaluate.CategoryVO;
import com.airp.model.entity.evaluate.AirpQuestionBase;
import com.airp.model.entity.evaluate.AirpQuestionGroup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AirpQuestionCategoryServiceImpl
 *
 * <p>题目分组管理服务实现</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Service
@Transactional
public class AirpQuestionCategoryServiceImpl {

    @Autowired
    private AirpQuestionGroupMapper groupMapper;
    
    @Autowired
    private AirpQuestionGroupRelationMapper groupRelationMapper;
    
    @Autowired
    private AirpQuestionBaseMapper questionMapper;
    
    @Autowired
    private AirpHomeworkQuestionRelationMapper homeworkQuestionRelationMapper;

    /**
     * 获取分组数据（列表结构）
     *
     * @return 分组列表
     */
    public List<CategoryVO> getList() {
        List<AirpQuestionGroup> allGroups = groupMapper.selectAllGroups();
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
            AirpQuestionGroup parentGroup = groupMapper.selectById(request.getParentId());
            if (parentGroup == null) {
                throw new BusinessException("父分组不存在，ID: " + request.getParentId());
            }
        }

        AirpQuestionGroup group = new AirpQuestionGroup();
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
        AirpQuestionGroup group = groupMapper.selectById(categoryId);
        if (group == null || group.getDelFlag() == 2) {
            throw new BusinessException("分组不存在，ID: " + categoryId);
        }

        if (request.getCategoryName() != null && !request.getCategoryName().trim().isEmpty()) {
            group.setGroupName(request.getCategoryName().trim());
        }

        if (request.getParentId() != null) {
            // 验证父分组是否存在
            if (request.getParentId() > 0) {
                AirpQuestionGroup parentGroup = groupMapper.selectById(request.getParentId());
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

        List<AirpQuestionGroup> allGroups = groupMapper.selectAllGroups();
        Set<Long> targetGroupIds = collectTargetGroupIds(request.getCategoryIds(), allGroups);
        if (targetGroupIds.isEmpty()) {
            return;
        }
        
        List<Long> questionIds = groupRelationMapper.selectQuestionIdsByGroupIds(new ArrayList<>(targetGroupIds));
        if (questionIds != null && !questionIds.isEmpty()) {
            List<Long> deletableQuestionIds = new ArrayList<>();
            for (Long questionId : questionIds) {
                if (questionId == null) {
                    continue;
                }
                AirpQuestionBase question = questionMapper.selectQuestionById(questionId);
                if (question == null || Objects.equals(question.getDelFlag(), 2)) {
                    continue;
                }
                if (isQuestionReferenced(questionId)) {
                    String title = question.getQuestionTitle() != null ? question.getQuestionTitle() : String.valueOf(questionId);
                    throw new BusinessException(ResponseCode.DATA_REFERENCED, "习题【" + title + "】已被作业引用，无法删除");
                }
                deletableQuestionIds.add(questionId);
            }
            if (!deletableQuestionIds.isEmpty()) {
                questionMapper.deleteQuestionByIds(deletableQuestionIds);
                for (Long questionId : deletableQuestionIds) {
                    groupRelationMapper.deleteByQuestionId(questionId);
                }
            }
        }
        
        String currentUserId = String.valueOf(SecurityUtils.getUserId());
        String currentUsername = SecurityUtils.getUsername();
        for (AirpQuestionGroup group : allGroups) {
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
    private List<CategoryVO> convertToVOList(List<AirpQuestionGroup> allGroups) {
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
    
    private Set<Long> collectTargetGroupIds(List<Long> rootIds, List<AirpQuestionGroup> allGroups) {
        if (rootIds == null || rootIds.isEmpty() || allGroups == null || allGroups.isEmpty()) {
            return Collections.emptySet();
        }
        Map<Long, AirpQuestionGroup> groupMap = allGroups.stream()
                .filter(g -> g.getGroupId() != null)
                .collect(Collectors.toMap(AirpQuestionGroup::getGroupId, g -> g, (a, b) -> a));
        Map<Long, List<AirpQuestionGroup>> childrenMap = allGroups.stream()
                .filter(g -> g.getParentId() != null)
                .collect(Collectors.groupingBy(AirpQuestionGroup::getParentId));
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
                                            Map<Long, List<AirpQuestionGroup>> childrenMap,
                                            Set<Long> holder) {
        if (groupId == null || holder.contains(groupId)) {
            return;
        }
        holder.add(groupId);
        List<AirpQuestionGroup> children = childrenMap.get(groupId);
        if (children == null || children.isEmpty()) {
            return;
        }
        for (AirpQuestionGroup child : children) {
            if (child == null || child.getGroupId() == null) {
                continue;
            }
            collectGroupIdsRecursively(child.getGroupId(), childrenMap, holder);
        }
    }
    
    private boolean isQuestionReferenced(Long questionId) {
        if (questionId == null) {
            return false;
        }
        int count = homeworkQuestionRelationMapper.countReferencesByQuestionId(questionId);
        return count > 0;
    }
}
