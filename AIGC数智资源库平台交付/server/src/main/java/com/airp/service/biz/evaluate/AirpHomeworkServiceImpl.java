package com.airp.service.biz.evaluate;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpHomeworkMapper;
import com.airp.mapper.AirpHomeworkQuestionRelationMapper;
import com.airp.mapper.AirpHomeworkGroupRelationMapper;
import com.airp.mapper.AirpQuestionBaseMapper;
import com.airp.model.dto.request.evaluate.HomeworkCreateRequest;
import com.airp.model.dto.request.evaluate.HomeworkUpdateRequest;
import com.airp.model.dto.request.evaluate.QuestionCreateRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.evaluate.HomeworkDetailVO;
import com.airp.model.dto.response.evaluate.HomeworkListItemVO;
import com.airp.model.dto.response.common.UserInfoVO;
import com.airp.model.entity.evaluate.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AirpEvaluateHomeworkServiceImpl
 *
 * <p>作业管理服务实现</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Service
@Transactional
public class AirpHomeworkServiceImpl {

    /**
     * 题型常量
     */
    private static final String QUESTION_TYPE_JUDGE = "judge";
    private static final String QUESTION_TYPE_SINGLE_CHOICE = "single_choice";
    private static final String QUESTION_TYPE_MULTIPLE_CHOICE = "multiple_choice";
    private static final String QUESTION_TYPE_FILL = "fill";
    private static final String QUESTION_TYPE_ESSAY = "essay";
    private static final String QUESTION_TYPE_MATERIAL = "material";

    @Autowired
    private AirpHomeworkMapper homeworkMapper;

    @Autowired
    private AirpHomeworkQuestionRelationMapper relationMapper;

    @Autowired
    private AirpHomeworkGroupRelationMapper homeworkGroupRelationMapper;

    @Autowired
    private AirpQuestionBaseMapper questionMapper;

    @Autowired
    private com.airp.mapper.AirpCourseCatalogHomeworkMapper courseCatalogHomeworkMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionTrueFalseMapper trueFalseMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionChoiceOptionMapper choiceOptionMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionChoiceScoringMapper choiceScoringMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionFillBlankMapper fillBlankMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionFillBlankAnswerMapper fillBlankAnswerMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionFillSettingMapper fillSettingMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionEssayAnswerMapper essayAnswerMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionEssayStandardMapper essayStandardMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionMaterialRelationMapper materialRelationMapper;

    @Autowired
    private com.airp.mapper.AirpHomeworkQuestionSubRelationMapper homeworkQuestionSubRelationMapper;

    @Autowired
    private com.airp.mapper.AirpHomeworkGroupMapper homeworkGroupMapper;

    /**
     * 查询作业列表（分页）
     *
     * @param categoryId 分组ID
     * @param child 是否包含子分组，默认true
     * @param page 页码
     * @param size 每页大小
     * @param keyword 关键词
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @return 分页结果
     */
    public PageResult<HomeworkListItemVO> list(Long categoryId, Boolean child, Integer page, Integer size, 
                                                String keyword, String sortField, Integer sortOrder) {
        PageHelper.startPage(page, size);
        
        // 转换排序字段：Java字段名 -> 数据库字段名
        String dbSortField = convertSortField(sortField);
        
        // 处理分组查询逻辑
        List<Long> categoryIds = null;
        
        if (categoryId != null) {
            if (Boolean.TRUE.equals(child)) {
                // 递归查询子分组ID列表（包含当前分组及所有子分组）
                categoryIds = getChildGroupIds(categoryId);
            } else {
                // 只查询当前分组
                categoryIds = new ArrayList<>();
                categoryIds.add(categoryId);
            }
        }
        
        List<AirpHomework> homeworkList = homeworkMapper.selectHomeworkList(categoryIds, keyword, dbSortField, sortOrder);
        PageInfo<AirpHomework> pageInfo = new PageInfo<>(homeworkList);
        
        List<HomeworkListItemVO> voList = convertToHomeworkListItemVOList(homeworkList);
        return PageResult.of(voList, page, size, pageInfo.getTotal());
    }

    /**
     * 递归获取指定分组及其所有子分组的ID列表
     *
     * @param parentGroupId 父分组ID
     * @return 分组ID列表（包含当前分组ID）
     */
    private List<Long> getChildGroupIds(Long parentGroupId) {
        List<Long> result = new ArrayList<>();
        result.add(parentGroupId);
        
        // 查询所有分组
        List<AirpHomeworkGroup> allGroups = homeworkGroupMapper.selectAllGroups();
        
        // 构建分组映射
        Map<Long, List<AirpHomeworkGroup>> childrenMap = new HashMap<>();
        for (AirpHomeworkGroup group : allGroups) {
            Long parentId = group.getParentId();
            if (parentId != null && parentId != 0) {
                childrenMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(group);
            }
        }
        
        // 递归查找子分组
        collectChildGroupIds(parentGroupId, childrenMap, result);
        
        return result;
    }

    /**
     * 递归收集子分组ID
     *
     * @param parentId 父分组ID
     * @param childrenMap 子分组映射
     * @param result 结果列表
     */
    private void collectChildGroupIds(Long parentId, 
                                       Map<Long, List<AirpHomeworkGroup>> childrenMap,
                                       List<Long> result) {
        List<AirpHomeworkGroup> children = childrenMap.get(parentId);
        if (children != null && !children.isEmpty()) {
            for (AirpHomeworkGroup child : children) {
                result.add(child.getGroupId());
                // 递归查找子分组的子分组
                collectChildGroupIds(child.getGroupId(), childrenMap, result);
            }
        }
    }

    /**
     * 转换排序字段：Java字段名 -> 数据库字段名
     *
     * @param sortField Java字段名
     * @return 数据库字段名
     */
    private String convertSortField(String sortField) {
        if (sortField == null || sortField.isEmpty()) {
            return "create_time";
        }

        // 字段名映射：Java -> 数据库
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("createTime", "create_time");
        fieldMap.put("updateTime", "update_time");
        fieldMap.put("homeworkTitle", "homework_title");
        fieldMap.put("totalScore", "total_score");
        fieldMap.put("referenceCount", "reference_count");
        fieldMap.put("questionCount", "question_count");
        fieldMap.put("status", "status");

        return fieldMap.getOrDefault(sortField, "create_time");
    }
    
    /**
     * 转换为作业列表项VO
     */
    private List<HomeworkListItemVO> convertToHomeworkListItemVOList(List<AirpHomework> homeworkList) {
        // 批量查询分组信息，避免 N+1 查询
        Set<Long> groupIds = homeworkList.stream()
                .map(AirpHomework::getGroupId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        
        Map<Long, String> groupNameMap = new HashMap<>();
        if (!groupIds.isEmpty()) {
            List<com.airp.model.entity.evaluate.AirpHomeworkGroup> groups = homeworkGroupMapper.selectAllGroups();
            groupNameMap = groups.stream()
                    .filter(g -> groupIds.contains(g.getGroupId()))
                    .collect(Collectors.toMap(
                            com.airp.model.entity.evaluate.AirpHomeworkGroup::getGroupId,
                            com.airp.model.entity.evaluate.AirpHomeworkGroup::getGroupName,
                            (existing, replacement) -> existing
                    ));
        }
        
        final Map<Long, String> finalGroupNameMap = groupNameMap;
        
        return homeworkList.stream().map(homework -> {
            HomeworkListItemVO vo = new HomeworkListItemVO();
            BeanUtils.copyProperties(homework, vo);
            
            // 使用工具类转换审计字段
            VOConverterUtils.convertAuditFields(
                vo,
                homework.getCreateBy(),
                homework.getCreateUser(),
                homework.getCreateTime(),
                homework.getUpdateBy(),
                homework.getUpdateUser(),
                homework.getUpdateTime()
            );
            
            // 设置分组信息
            if (homework.getGroupId() != null) {
                vo.setCategoryId(homework.getGroupId());
                vo.setCategoryName(finalGroupNameMap.getOrDefault(homework.getGroupId(), ""));
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 获取作业详情
     *
     * @param homeworkId 作业ID
     * @return 作业详情
     */
    public HomeworkDetailVO getInfo(Long homeworkId) {
        // 使用 selectHomeworkById 方法，会自动计算引用状态和引用数量
        AirpHomework homework = homeworkMapper.selectHomeworkById(homeworkId);
        if (homework == null || homework.getDelFlag() == 2) {
            throw new BusinessException("作业不存在，ID: " + homeworkId);
        }

        // 构造作业详情VO
        HomeworkDetailVO detailVO = new HomeworkDetailVO();
        detailVO.setHomeworkId(homework.getHomeworkId());
        detailVO.setHomeworkTitle(homework.getHomeworkTitle());
        detailVO.setHomeworkContent(homework.getHomeworkContent());
        detailVO.setTotalScore(homework.getTotalScore());

        // 查询作业关联的题目列表
        List<AirpHomeworkQuestionRelation> relations = relationMapper.selectByHomeworkId(homeworkId);
        List<HomeworkDetailVO.QuestionDetailVO> questionList = new ArrayList<>();

        for (AirpHomeworkQuestionRelation relation : relations) {
            HomeworkDetailVO.QuestionDetailVO questionVO = new HomeworkDetailVO.QuestionDetailVO();
            questionVO.setQuestionId(relation.getQuestionId());
            questionVO.setHomeworkOrder(relation.getHomeworkOrder());
            questionVO.setHomeworkScore(relation.getHomeworkScore());
            questionVO.setIsRequired(relation.getIsRequired());

            // 查询题目基础信息
            AirpQuestionBase question = questionMapper.selectQuestionById(relation.getQuestionId());
            if (question == null) {
                question = questionMapper.selectQuestionByIdAll(relation.getQuestionId());
            }
            if (question != null) {
                questionVO.setQuestionTitle(question.getQuestionTitle());
                questionVO.setQuestionContent(question.getQuestionContent());
                questionVO.setQuestionType(question.getQuestionType());
                questionVO.setDifficulty(question.getDifficulty());
                questionVO.setTotalScore(question.getTotalScore());
                questionVO.setAnalysisContent(question.getAnalysisContent());

                // 根据题型查询子表数据，填充题目的子结构
                fillSubTableDataForHomework(relation.getQuestionId(), question.getQuestionType(), questionVO);
                applyHomeworkSubRelations(homeworkId, relation.getQuestionId(), questionVO);
            }

            questionList.add(questionVO);
        }

        detailVO.setQuestions(questionList);
        return detailVO;
    }

    /**
     * 新增作业
     *
     * @param request 创建请求
     * @return 作业ID
     */
    public Long add(HomeworkCreateRequest request) {
        AirpHomework homework = new AirpHomework();
        homework.setHomeworkTitle(request.getHomeworkTitle());
        homework.setGroupId(request.getCategoryId());
        homework.setHomeworkContent(request.getHomeworkContent());
        homework.setTotalScore(request.getTotalScore());
        // 注意：referenceStatus 和 referenceCount
        // 查询时会自动从 airp_course_catalog_homework 表关联计算，这里设置初始值即可
        homework.setReferenceStatus(0);
        homework.setReferenceCount(0);
        homework.setQuestionCount(0);
        homework.setStatus(0);
        homework.setDelFlag(0);
        
        // 设置操作人信息
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        Date currentTime = new Date();
        homework.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        homework.setCreateUser(username);
        homework.setCreateTime(currentTime);
        homework.setUpdateBy(userId);
        homework.setUpdateUser(username);
        homework.setUpdateTime(currentTime);
        
        homeworkMapper.insert(homework);
        Long homeworkId = homework.getHomeworkId();

        // 如果指定了分组ID，则在airp_homework_group_relation表中插入记录
        if (request.getCategoryId() != null) {
            AirpHomeworkGroupRelation groupRelation = new AirpHomeworkGroupRelation();
            groupRelation.setHomeworkId(homeworkId);
            groupRelation.setGroupId(request.getCategoryId());
            groupRelation.setCreateBy(userId);
            groupRelation.setCreateTime(currentTime);
            homeworkGroupRelationMapper.insert(groupRelation);
        }

        return homeworkId;
    }

    /**
     * 修改作业
     *
     * @param homeworkId 作业ID
     * @param request 更新请求
     */
    public void edit(Long homeworkId, HomeworkUpdateRequest request) {
        // 使用 selectHomeworkById 方法，会自动计算引用状态和引用数量
        AirpHomework homework = homeworkMapper.selectHomeworkById(homeworkId);
        if (homework == null || homework.getDelFlag() == 2) {
            throw new BusinessException("作业不存在，ID: " + homeworkId);
        }

        // 更新基本信息
        if (request.getHomeworkTitle() != null) {
            homework.setHomeworkTitle(request.getHomeworkTitle());
        }
        if (request.getCategoryId() != null) {
            homework.setGroupId(request.getCategoryId());
            
            // 更新作业分组关联表（airp_homework_group_relation）
            // 先删除旧的分组关联
            homeworkGroupRelationMapper.deleteByHomeworkId(homeworkId);
            
            // 添加新的分组关联
            String userId = String.valueOf(SecurityUtils.getUserId());
            java.util.Date currentTime = new java.util.Date();
            AirpHomeworkGroupRelation groupRelation = new AirpHomeworkGroupRelation();
            groupRelation.setHomeworkId(homeworkId);
            groupRelation.setGroupId(request.getCategoryId());
            groupRelation.setCreateBy(userId);
            groupRelation.setCreateTime(currentTime);
            homeworkGroupRelationMapper.insert(groupRelation);
        }
        if (request.getHomeworkContent() != null) {
            homework.setHomeworkContent(request.getHomeworkContent());
        }
        if (request.getTotalScore() != null) {
            homework.setTotalScore(request.getTotalScore());
        }

        homework.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        homework.setUpdateUser(SecurityUtils.getUsername());
        homeworkMapper.updateById(homework);

        // 如果传了题目列表，则更新关联关系以及子项信息
        if (request.getQuestions() != null) {
            relationMapper.deleteByHomeworkId(homeworkId);
            homeworkQuestionSubRelationMapper.deleteByHomeworkId(homeworkId);

            List<AirpHomeworkQuestionRelation> relations = new ArrayList<>();
            List<AirpHomeworkQuestionSubRelation> subRelations = new ArrayList<>();

            List<HomeworkUpdateRequest.QuestionItem> questionItems = request.getQuestions();
            if (questionItems != null && !questionItems.isEmpty()) {
                String currentUserId = String.valueOf(SecurityUtils.getUserId());
                String currentUsername = SecurityUtils.getUsername();
                Map<Long, String> questionTypeCache = new HashMap<>();

                for (HomeworkUpdateRequest.QuestionItem item : questionItems) {
                    AirpHomeworkQuestionRelation relation = new AirpHomeworkQuestionRelation();
                    relation.setHomeworkId(homeworkId);
                    relation.setQuestionId(item.getQuestionId());
                    relation.setHomeworkOrder(item.getHomeworkOrder());
                    relation.setHomeworkScore(item.getHomeworkScore());
                    relation.setIsRequired(false);
                    relation.setCreateBy(currentUserId);
                    relation.setCreateUser(currentUsername);
                    relation.setUpdateBy(currentUserId);
                    relation.setUpdateUser(currentUsername);
                    relations.add(relation);

                    String parentType = resolveQuestionType(item.getQuestionId(), questionTypeCache);

                    if (item.getSubs() != null && !item.getSubs().isEmpty()) {
                        for (HomeworkUpdateRequest.SubItem subItem : item.getSubs()) {
                            Long effectiveSubId = subItem.getSubId() != null ? subItem.getSubId() : subItem.getQuestionId();
                            if (effectiveSubId == null) {
                                continue;
                            }
                            AirpHomeworkQuestionSubRelation subRelation = new AirpHomeworkQuestionSubRelation();
                            subRelation.setHomeworkId(homeworkId);
                            subRelation.setQuestionId(item.getQuestionId());
                            subRelation.setQuestionSubId(effectiveSubId);
                            subRelation.setParentQuestionSubId(null);
                            subRelation.setHomeworkOrder(subItem.getHomeworkOrder());
                            subRelation.setHomeworkScore(subItem.getHomeworkScore());
                            // 需求：question_type 取本表中的 question_id 对应的题型，即父题型
                            subRelation.setQuestionType(parentType);
                            subRelation.setCreateBy(currentUserId);
                            subRelation.setCreateUser(currentUsername);
                            subRelation.setUpdateBy(currentUserId);
                            subRelation.setUpdateUser(currentUsername);
                            subRelations.add(subRelation);

                            List<HomeworkUpdateRequest.BlankSubItem> blankList = subItem.getBlankSubs();
                            if (blankList != null && !blankList.isEmpty()) {
                                for (HomeworkUpdateRequest.BlankSubItem blankSubItem : blankList) {
                                    if (blankSubItem.getSubId() == null) {
                                        continue;
                                    }
                                    AirpHomeworkQuestionSubRelation blankRelation = new AirpHomeworkQuestionSubRelation();
                                    blankRelation.setHomeworkId(homeworkId);
                                    blankRelation.setQuestionId(item.getQuestionId());
                                    // 需求：question_type 取父题型
                                    blankRelation.setQuestionType(parentType);
                                    blankRelation.setQuestionSubId(blankSubItem.getSubId());
                                    blankRelation.setParentQuestionSubId(effectiveSubId);
                                    blankRelation.setHomeworkOrder(blankSubItem.getHomeworkOrder());
                                    blankRelation.setHomeworkScore(blankSubItem.getHomeworkScore());
                                    blankRelation.setCreateBy(currentUserId);
                                    blankRelation.setCreateUser(currentUsername);
                                    blankRelation.setUpdateBy(currentUserId);
                                    blankRelation.setUpdateUser(currentUsername);
                                    subRelations.add(blankRelation);
                                }
                            }
                        }
                    }
                }

                if (!relations.isEmpty()) {
                    relationMapper.batchInsert(relations);
                }
                if (!subRelations.isEmpty()) {
                    homeworkQuestionSubRelationMapper.batchInsert(subRelations);
                }

                homework.setQuestionCount(relations.size());
            } else {
                homework.setQuestionCount(0);
            }

            homeworkMapper.updateById(homework);
        }
    }

    /**
     * 批量删除作业
     *
     * @param homeworkIds 作业ID数组
     */
    public void removeBatch(List<Long> homeworkIds) {
        if (homeworkIds == null || homeworkIds.isEmpty()) {
            throw new BusinessException("作业ID列表不能为空");
        }
        List<Long> deletableIds = new ArrayList<>();
        for (Long homeworkId : homeworkIds) {
            if (homeworkId == null) {
                continue;
            }
            AirpHomework homework = homeworkMapper.selectHomeworkById(homeworkId);
            if (homework == null || Objects.equals(homework.getDelFlag(), 2)) {
                continue;
            }
            if (isHomeworkReferenced(homeworkId)) {
                String title = homework.getHomeworkTitle() != null ? homework.getHomeworkTitle() : String.valueOf(homeworkId);
                throw new BusinessException(ResponseCode.DATA_REFERENCED, "作业【" + title + "】已被课程引用，无法删除");
            }
            deletableIds.add(homeworkId);
        }
        if (deletableIds.isEmpty()) {
            return;
        }
        homeworkMapper.deleteHomeworkByIds(deletableIds);
    }

    /**
     * 批量移动/复制作业到分组
     *
     * @param homeworkIds 作业ID数组
     * @param targetCategoryId 目标分组ID
     * @param action 操作类型：move=移动，copy=复制
     * @return 成功操作的作业数量
     */
    public int copyOrMove(List<Long> homeworkIds, Long targetCategoryId, String action) {
        if (homeworkIds == null || homeworkIds.isEmpty()) {
            throw new BusinessException("作业ID列表不能为空");
        }
        if (targetCategoryId == null) {
            throw new BusinessException("目标分组ID不能为空");
        }

        // 验证目标分组是否存在
        AirpHomeworkGroup targetGroup = homeworkGroupMapper.selectById(targetCategoryId);
        if (targetGroup == null) {
            throw new BusinessException("目标分组不存在，ID: " + targetCategoryId);
        }

        int successCount = 0;
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        for (Long homeworkId : homeworkIds) {
            try {
                AirpHomework homework = homeworkMapper.selectHomeworkById(homeworkId);
                if (homework == null || homework.getDelFlag() == 2) {
                    continue; // 跳过已删除的作业
                }

                if ("move".equals(action)) {
                    // 移动操作：更新作业的分组ID
                    homework.setGroupId(targetCategoryId);
                    homework.setUpdateBy(userId);
                    homework.setUpdateUser(username);
                    homeworkMapper.updateById(homework);
                    
                    // 更新作业分组关联表（airp_homework_group_relation）
                    // 先删除旧的分组关联
                    homeworkGroupRelationMapper.deleteByHomeworkId(homeworkId);
                    
                    // 添加新的分组关联
                    java.util.Date moveCurrentTime = new java.util.Date();
                    AirpHomeworkGroupRelation groupRelation = new AirpHomeworkGroupRelation();
                    groupRelation.setHomeworkId(homeworkId);
                    groupRelation.setGroupId(targetCategoryId);
                    groupRelation.setCreateBy(userId);
                    groupRelation.setCreateTime(moveCurrentTime);
                    homeworkGroupRelationMapper.insert(groupRelation);
                    
                    successCount++;
                } else {
                    // 复制操作：创建新的作业记录，并复制作业和题目的关联关系
                    AirpHomework newHomework = new AirpHomework();
                    BeanUtils.copyProperties(homework, newHomework);
                    newHomework.setHomeworkId(null); // 清空ID，让数据库自动生成
                    newHomework.setGroupId(targetCategoryId);
                    // 使用最新的时间和用户信息（不复制原时间）
                    java.util.Date currentTime = new java.util.Date();
                    newHomework.setCreateBy(userId);
                    newHomework.setCreateUser(username);
                    newHomework.setCreateTime(currentTime);
                    newHomework.setUpdateBy(userId);
                    newHomework.setUpdateUser(username);
                    newHomework.setUpdateTime(currentTime);
                    homeworkMapper.insert(newHomework);

                    Long newHomeworkId = newHomework.getHomeworkId();

                    // 添加新作业的分组关联（airp_homework_group_relation）
                    AirpHomeworkGroupRelation newGroupRelation = new AirpHomeworkGroupRelation();
                    newGroupRelation.setHomeworkId(newHomeworkId);
                    newGroupRelation.setGroupId(targetCategoryId);
                    newGroupRelation.setCreateBy(userId);
                    newGroupRelation.setCreateTime(currentTime);
                    homeworkGroupRelationMapper.insert(newGroupRelation);

                    // 复制作业和题目的关联关系
                    List<AirpHomeworkQuestionRelation> relations = relationMapper.selectByHomeworkId(homeworkId);
                    if (relations != null && !relations.isEmpty()) {
                        for (AirpHomeworkQuestionRelation relation : relations) {
                            AirpHomeworkQuestionRelation newRelation = new AirpHomeworkQuestionRelation();
                            BeanUtils.copyProperties(relation, newRelation);
                            newRelation.setRelationId(null); // 清空ID
                            newRelation.setHomeworkId(newHomeworkId);
                            // 使用最新的时间和用户信息（不复制原时间）
                            java.util.Date relationCurrentTime = new java.util.Date();
                            newRelation.setCreateBy(userId);
                            newRelation.setCreateUser(username);
                            newRelation.setCreateTime(relationCurrentTime);
                            newRelation.setUpdateBy(userId);
                            newRelation.setUpdateUser(username);
                            newRelation.setUpdateTime(relationCurrentTime);
                            relationMapper.insert(newRelation);
                        }
                    }

                    List<AirpHomeworkQuestionSubRelation> subRelations = homeworkQuestionSubRelationMapper.selectByHomeworkId(homeworkId);
                    if (subRelations != null && !subRelations.isEmpty()) {
                        List<AirpHomeworkQuestionSubRelation> newSubRelations = new ArrayList<>();
                        for (AirpHomeworkQuestionSubRelation subRelation : subRelations) {
                            AirpHomeworkQuestionSubRelation newSubRelation = new AirpHomeworkQuestionSubRelation();
                            BeanUtils.copyProperties(subRelation, newSubRelation);
                            newSubRelation.setRelationId(null);
                            newSubRelation.setHomeworkId(newHomeworkId);
                            newSubRelation.setCreateBy(userId);
                            newSubRelation.setCreateUser(username);
                            newSubRelation.setUpdateBy(userId);
                            newSubRelation.setUpdateUser(username);
                            newSubRelations.add(newSubRelation);
                        }
                        if (!newSubRelations.isEmpty()) {
                            homeworkQuestionSubRelationMapper.batchInsert(newSubRelations);
                        }
                    }

                    successCount++;
                }
            } catch (Exception e) {
                // 记录错误但继续处理其他作业
                continue;
            }
        }

        return successCount;
    }

    /**
     * 填充子表数据到作业题目VO
     *
     * @param questionId   题目ID
     * @param questionType 题目类型
     * @param vo           作业题目详情VO
     */
    private void fillSubTableDataForHomework(Long questionId, String questionType, HomeworkDetailVO.QuestionDetailVO vo) {
        switch (questionType) {
            case QUESTION_TYPE_JUDGE:
                // 判断题
                AirpQuestionTrueFalse trueFalse = trueFalseMapper.selectByQuestionId(questionId);
                if (trueFalse != null) {
                    QuestionCreateRequest.TrueFalseData trueFalseData = new QuestionCreateRequest.TrueFalseData();
                    trueFalseData.setIsCorrect(trueFalse.getIsCorrect());
                    vo.setTrueFalseData(trueFalseData);
                }
                break;

            case QUESTION_TYPE_SINGLE_CHOICE:
            case QUESTION_TYPE_MULTIPLE_CHOICE:
                // 选择题
                List<AirpQuestionChoiceOption> options = choiceOptionMapper.selectByQuestionId(questionId);
                if (options != null && !options.isEmpty()) {
                    QuestionCreateRequest.ChoiceData choiceData = new QuestionCreateRequest.ChoiceData();
                    List<QuestionCreateRequest.ChoiceData.OptionItem> optionItems = options.stream()
                            .map(opt -> {
                                QuestionCreateRequest.ChoiceData.OptionItem item = new QuestionCreateRequest.ChoiceData.OptionItem();
                                item.setOptionKey(opt.getOptionKey());
                                item.setOptionContent(opt.getOptionContent());
                                item.setIsCorrect(opt.getIsCorrect());
                                item.setSortOrder(opt.getSortOrder());
                                return item;
                            })
                            .collect(Collectors.toList());
                    choiceData.setOptions(optionItems);

                    // 多选题查询评分设置
                    if (QUESTION_TYPE_MULTIPLE_CHOICE.equals(questionType)) {
                        AirpQuestionChoiceScoring scoring = choiceScoringMapper.selectByQuestionId(questionId);
                        if (scoring != null) {
                            QuestionCreateRequest.ChoiceData.ChoiceScoring choiceScoring = new QuestionCreateRequest.ChoiceData.ChoiceScoring();
                            choiceScoring.setScoringMode(scoring.getScoringMode());
                            choiceScoring.setPartialCreditPercentage(scoring.getPartialCreditPercentage());
                            choiceData.setChoiceScoring(choiceScoring);
                        }
                    }

                    vo.setChoiceData(choiceData);
                }
                break;

            case QUESTION_TYPE_FILL:
                // 填空题
                QuestionCreateRequest.FillData fillData = new QuestionCreateRequest.FillData();

                // 查询空位列表
                List<AirpQuestionFillBlank> blanks = fillBlankMapper.selectByQuestionId(questionId);
                if (blanks != null && !blanks.isEmpty()) {
                    List<QuestionCreateRequest.FillData.FillBlankItem> fillBlankItems = new ArrayList<>();
                    for (AirpQuestionFillBlank blank : blanks) {
                        QuestionCreateRequest.FillData.FillBlankItem blankItem = new QuestionCreateRequest.FillData.FillBlankItem();
                        blankItem.setBlankId(blank.getBlankId());
                        blankItem.setBlankName(blank.getBlankName());
                        blankItem.setBlankScore(blank.getBlankScore());
                        blankItem.setScoringMode(blank.getScoringMode());
                        blankItem.setSortOrder(blank.getSortOrder());

                        // 查询该空位的答案列表
                        List<AirpQuestionFillBlankAnswer> answers = fillBlankAnswerMapper.selectByBlankId(blank.getBlankId());
                        if (answers != null && !answers.isEmpty()) {
                            List<QuestionCreateRequest.FillData.FillBlankItem.AnswerItem> answerItems = answers.stream()
                                    .map(ans -> {
                                        QuestionCreateRequest.FillData.FillBlankItem.AnswerItem answerItem = new QuestionCreateRequest.FillData.FillBlankItem.AnswerItem();
                                        answerItem.setReferenceAnswer(ans.getReferenceAnswer());
                                        answerItem.setCreditPercentage(ans.getCreditPercentage());
                                        answerItem.setSortOrder(ans.getSortOrder());
                                        return answerItem;
                                    })
                                    .collect(Collectors.toList());
                            blankItem.setAnswers(answerItems);
                        }

                        fillBlankItems.add(blankItem);
                    }
                    fillData.setFillBlanks(fillBlankItems);
                }

                // 查询全局评分设置
                AirpQuestionFillSetting setting = fillSettingMapper.selectByQuestionId(questionId);
                if (setting != null) {
                    QuestionCreateRequest.FillData.FillSettings fillSettings = new QuestionCreateRequest.FillData.FillSettings();
                    fillSettings.setCaseInsensitive(setting.getCaseInsensitive());
                    fillSettings.setIgnoreSymbol(setting.getIgnoreSymbol());
                    fillSettings.setIgnoreAnswerOrder(setting.getIgnoreAnswerOrder());
                    fillData.setFillSettings(fillSettings);
                }

                vo.setFillData(fillData);
                break;

            case QUESTION_TYPE_ESSAY:
                // 问答题
                QuestionCreateRequest.EssayData essayData = new QuestionCreateRequest.EssayData();

                // 查询参考答案
                AirpQuestionEssayAnswer essayAnswer = essayAnswerMapper.selectByQuestionId(questionId);
                if (essayAnswer != null) {
                    essayData.setReferenceAnswer(essayAnswer.getReferenceAnswer());
                }

                // 查询评分标准
                List<AirpQuestionEssayStandard> standards = essayStandardMapper.selectByQuestionId(questionId);
                if (standards != null && !standards.isEmpty()) {
                    List<QuestionCreateRequest.EssayData.GradingStandardItem> gradingItems = standards.stream()
                            .map(std -> {
                                QuestionCreateRequest.EssayData.GradingStandardItem item = new QuestionCreateRequest.EssayData.GradingStandardItem();
                                item.setStandardContent(std.getStandardContent());
                                item.setStandardScore(std.getStandardScore());
                                item.setSortOrder(std.getSortOrder());
                                return item;
                            })
                            .collect(Collectors.toList());
                    essayData.setGradingStandards(gradingItems);
                }

                vo.setEssayData(essayData);
                break;

            case QUESTION_TYPE_MATERIAL:
                // 材料题的子题作业配置由作业子项关系表提供
                break;
        }
    }

    /**
     * 根据作业题目子项关系设置材料题子题及填空题空位的作业配置
     */
    private void applyHomeworkSubRelations(Long homeworkId, Long parentQuestionId, HomeworkDetailVO.QuestionDetailVO parentVO) {
        if (parentVO == null) {
            return;
        }

        List<AirpHomeworkQuestionSubRelation> relations = homeworkQuestionSubRelationMapper
                .selectByHomeworkIdAndQuestionId(homeworkId, parentQuestionId);
        if (relations == null || relations.isEmpty()) {
            if (QUESTION_TYPE_MATERIAL.equals(parentVO.getQuestionType())) {
                List<AirpQuestionMaterialRelation> baseRelations = materialRelationMapper.selectByQuestionId(parentQuestionId);
                if (baseRelations != null && !baseRelations.isEmpty()) {
                    List<HomeworkDetailVO.QuestionDetailVO> subQuestionVOs = new ArrayList<>();
                    for (AirpQuestionMaterialRelation relation : baseRelations) {
                        HomeworkDetailVO.QuestionDetailVO subVO = getSubQuestionDetailForHomework(relation.getSubQuestionId());
                        if (subVO != null) {
                            subQuestionVOs.add(subVO);
                        }
                    }
                    HomeworkDetailVO.QuestionDetailVO.MaterialDetailData materialData = new HomeworkDetailVO.QuestionDetailVO.MaterialDetailData();
                    materialData.setSubQuestions(subQuestionVOs);
                    parentVO.setMaterialData(materialData);
                }
            }
            return;
        }

        Map<Long, List<AirpHomeworkQuestionSubRelation>> childrenMap = relations.stream()
                .filter(r -> r.getParentQuestionSubId() != null)
                .collect(Collectors.groupingBy(AirpHomeworkQuestionSubRelation::getParentQuestionSubId));

        List<AirpHomeworkQuestionSubRelation> directSubs = relations.stream()
                .filter(r -> r.getParentQuestionSubId() == null)
                .sorted(Comparator.comparing(AirpHomeworkQuestionSubRelation::getHomeworkOrder, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(AirpHomeworkQuestionSubRelation::getRelationId))
                .collect(Collectors.toList());

        if (QUESTION_TYPE_MATERIAL.equals(parentVO.getQuestionType())) {
            List<HomeworkDetailVO.QuestionDetailVO> subQuestionVOs = new ArrayList<>();
            for (AirpHomeworkQuestionSubRelation subRelation : directSubs) {
                Long subQuestionId = subRelation.getQuestionSubId();
                HomeworkDetailVO.QuestionDetailVO subVO = getSubQuestionDetailForHomework(subQuestionId);
                if (subVO == null) {
                    continue;
                }
                subVO.setHomeworkOrder(subRelation.getHomeworkOrder());
                subVO.setHomeworkScore(subRelation.getHomeworkScore());

                if (QUESTION_TYPE_FILL.equals(subVO.getQuestionType())) {
                    List<AirpHomeworkQuestionSubRelation> blankRelations = childrenMap.get(subQuestionId);
                    // 兜底：若未按父子关系记录，则按空位ID匹配过滤
                    if ((blankRelations == null || blankRelations.isEmpty()) && subVO.getFillData() != null
                            && subVO.getFillData().getFillBlanks() != null && !subVO.getFillData().getFillBlanks().isEmpty()) {
                        java.util.Set<Long> blankIds = subVO.getFillData().getFillBlanks().stream()
                                .map(QuestionCreateRequest.FillData.FillBlankItem::getBlankId)
                                .filter(java.util.Objects::nonNull)
                                .collect(java.util.stream.Collectors.toSet());
                        blankRelations = relations.stream()
                                .filter(r -> r.getQuestionSubId() != null && blankIds.contains(r.getQuestionSubId()))
                                .sorted(java.util.Comparator.comparing(AirpHomeworkQuestionSubRelation::getHomeworkOrder, java.util.Comparator.nullsLast(Integer::compareTo))
                                        .thenComparing(AirpHomeworkQuestionSubRelation::getRelationId))
                                .collect(java.util.stream.Collectors.toList());
                    }
                    attachBlankSubs(subVO, blankRelations);
                }

                subQuestionVOs.add(subVO);
            }

            HomeworkDetailVO.QuestionDetailVO.MaterialDetailData materialData = new HomeworkDetailVO.QuestionDetailVO.MaterialDetailData();
            materialData.setSubQuestions(subQuestionVOs);
            parentVO.setMaterialData(materialData);
        } else if (QUESTION_TYPE_FILL.equals(parentVO.getQuestionType())) {
            List<AirpHomeworkQuestionSubRelation> blankRelations;
            // 直接根据空位ID匹配过滤，避免依赖parentQuestionSubId填充方式差异
            if (parentVO.getFillData() != null && parentVO.getFillData().getFillBlanks() != null && !parentVO.getFillData().getFillBlanks().isEmpty()) {
                java.util.Set<Long> blankIds = parentVO.getFillData().getFillBlanks().stream()
                        .map(QuestionCreateRequest.FillData.FillBlankItem::getBlankId)
                        .filter(java.util.Objects::nonNull)
                        .collect(java.util.stream.Collectors.toSet());
                blankRelations = relations.stream()
                        .filter(r -> r.getQuestionSubId() != null && blankIds.contains(r.getQuestionSubId()))
                        .sorted(java.util.Comparator.comparing(AirpHomeworkQuestionSubRelation::getHomeworkOrder, java.util.Comparator.nullsLast(Integer::compareTo))
                                .thenComparing(AirpHomeworkQuestionSubRelation::getRelationId))
                        .collect(java.util.stream.Collectors.toList());
            } else {
                blankRelations = java.util.Collections.emptyList();
            }
            attachBlankSubs(parentVO, blankRelations);
        }
    }

    /**
     * 将填空题空位的作业顺序与分值附加到 VO
     */
    private void attachBlankSubs(HomeworkDetailVO.QuestionDetailVO fillQuestionVO,
                                 List<AirpHomeworkQuestionSubRelation> blankRelations) {
        // 只根据作业子项关系表进行回填；无记录则保留为 null
        Map<Long, AirpHomeworkQuestionSubRelation> relByBlankId = Collections.emptyMap();
        if (blankRelations != null && !blankRelations.isEmpty()) {
            relByBlankId = blankRelations.stream()
                    .filter(r -> r.getQuestionSubId() != null)
                    .collect(Collectors.toMap(AirpHomeworkQuestionSubRelation::getQuestionSubId, r -> r, (a, b) -> a));
        }

        // 将作业顺序和分值填充到 fillData.fillBlanks 中；若无关系表记录则使用默认值
        QuestionCreateRequest.FillData fd = fillQuestionVO.getFillData();
        if (fd != null && fd.getFillBlanks() != null && !fd.getFillBlanks().isEmpty()) {
            for (QuestionCreateRequest.FillData.FillBlankItem item : fd.getFillBlanks()) {
                Long bid = item.getBlankId();
                AirpHomeworkQuestionSubRelation rel = bid != null ? relByBlankId.get(bid) : null;
                if (rel != null) {
                    item.setHomeworkOrder(rel.getHomeworkOrder());
                    item.setHomeworkScore(rel.getHomeworkScore());
                }
            }
        }
    }

    private String resolveQuestionType(Long questionId, Map<Long, String> cache) {
        if (questionId == null) {
            return null;
        }
        return cache.computeIfAbsent(questionId, id -> {
            AirpQuestionBase question = questionMapper.selectQuestionById(id);
            if (question == null) {
                question = questionMapper.selectQuestionByIdAll(id);
            }
            if (question != null) {
                return question.getQuestionType();
            }
            // 如果不是题目ID，可能是填空题空位ID
            List<AirpQuestionFillBlank> blanks = fillBlankMapper.selectByBlankIds(java.util.Collections.singletonList(id));
            if (blanks != null && !blanks.isEmpty()) {
                return QUESTION_TYPE_FILL;
            }
            return null;
        });
    }

    /**
     * 获取子题目详情（用于材料题，不递归处理材料题数据）
     *
     * @param subQuestionId 子题目ID
     * @return 子题目详情
     */
    private HomeworkDetailVO.QuestionDetailVO getSubQuestionDetailForHomework(Long subQuestionId) {
        AirpQuestionBase question = questionMapper.selectQuestionById(subQuestionId);
        if (question == null) {
            question = questionMapper.selectQuestionByIdAll(subQuestionId);
        }
        if (question == null) {
            return null;
        }

        HomeworkDetailVO.QuestionDetailVO vo = new HomeworkDetailVO.QuestionDetailVO();
        vo.setQuestionId(question.getQuestionId());
        vo.setQuestionTitle(question.getQuestionTitle());
        vo.setQuestionContent(question.getQuestionContent());
        vo.setQuestionType(question.getQuestionType());
        vo.setDifficulty(question.getDifficulty());
        vo.setTotalScore(question.getTotalScore());
        vo.setAnalysisContent(question.getAnalysisContent());

        // 根据题目类型查询子表数据，填充题型数据对象
        // 如果是材料题，则跳过，避免递归
        String questionType = question.getQuestionType();
        if (!QUESTION_TYPE_MATERIAL.equals(questionType)) {
            fillSubTableDataForHomework(subQuestionId, questionType, vo);
        }

        return vo;
    }

    /**
     * 获取作业引用详情
     *
     * @param homeworkId 作业ID
     * @return 引用该作业的课程列表
     */
    public List<Map<String, Object>> getReferences(Long homeworkId) {
        // 查询引用该作业的课程信息
        List<Map<String, Object>> courses = courseCatalogHomeworkMapper.selectCatalogsByHomeworkId(homeworkId);
        
        // 转换为返回格式
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> course : courses) {
            Map<String, Object> item = new HashMap<>();
            
            // 课程基本信息
            item.put("courseId", course.get("courseId"));
            item.put("courseName", course.get("courseName"));
            item.put("courseCategoryId", course.get("courseCategoryId"));
            item.put("courseCategory", course.get("courseCategory"));
            item.put("subjectCategory", course.get("subjectCategory"));
            item.put("courseCover", course.get("courseCover"));
            item.put("courseStatus", course.get("courseStatus"));
            item.put("publicSetting", course.get("publicSetting"));
            item.put("resourcePermission", course.get("resourcePermission"));
            item.put("description", course.get("description"));
            item.put("status", course.get("status"));
            item.put("remark", course.get("remark"));
            item.put("createTime", course.get("createTime"));
            item.put("updateTime", course.get("updateTime"));
            
            // 设置课程的创建人信息
            if (course.get("createBy") != null) {
                UserInfoVO createBy = new UserInfoVO();
                createBy.setUserId((String) course.get("createBy"));
                createBy.setUserName((String) course.get("createUser"));
                item.put("createBy", createBy);
            }
            
            // 设置课程的更新人信息
            if (course.get("updateBy") != null) {
                UserInfoVO updateBy = new UserInfoVO();
                updateBy.setUserId((String) course.get("updateBy"));
                updateBy.setUserName((String) course.get("updateUser"));
                item.put("updateBy", updateBy);
            }
            
            result.add(item);
        }
        
        return result;
    }

    /**
     * 判断作业是否被课程引用
     *
     * @param homeworkId 作业ID
     * @return true 表示存在引用
     */
    public boolean isHomeworkReferenced(Long homeworkId) {
        if (homeworkId == null) {
            return false;
        }
        int count = courseCatalogHomeworkMapper.countReferencesByHomeworkId(homeworkId);
        return count > 0;
    }
}
