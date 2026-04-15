package com.airp.service.biz.evaluate;

import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.common.core.domain.ResponseCode;
import com.airp.mapper.*;
import com.airp.model.dto.request.evaluate.QuestionCreateRequest;
import com.airp.model.dto.request.evaluate.QuestionRandomRequest;
import com.airp.model.dto.request.evaluate.QuestionUpdateRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.evaluate.QuestionDetailVO;
import com.airp.model.dto.response.evaluate.QuestionListItemVO;
import com.airp.model.dto.response.evaluate.QuestionRandomVO;
import com.airp.model.dto.response.evaluate.QuestionReferenceVO;
import com.airp.model.dto.response.evaluate.QuestionStatisticsVO;
import com.airp.model.dto.response.common.UserInfoVO;
import com.airp.model.entity.evaluate.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.Date;
import java.util.stream.Collectors;

/**
 * AirpQuestionServiceImpl
 *
 * <p>题目管理服务实现</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Service
@Transactional
public class AirpQuestionServiceImpl {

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
    private AirpQuestionBaseMapper questionMapper;

    @Autowired
    private AirpQuestionTrueFalseMapper trueFalseMapper;

    @Autowired
    private AirpQuestionChoiceOptionMapper choiceOptionMapper;

    @Autowired
    private AirpQuestionChoiceScoringMapper choiceScoringMapper;

    @Autowired
    private AirpQuestionFillBlankMapper fillBlankMapper;

    @Autowired
    private AirpQuestionFillBlankAnswerMapper fillBlankAnswerMapper;

    @Autowired
    private AirpQuestionFillSettingMapper fillSettingMapper;

    @Autowired
    private AirpQuestionEssayAnswerMapper essayAnswerMapper;

    @Autowired
    private AirpQuestionEssayStandardMapper essayStandardMapper;

    @Autowired
    private AirpQuestionMaterialRelationMapper materialRelationMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionGroupRelationMapper groupRelationMapper;

    @Autowired
    private com.airp.mapper.AirpQuestionGroupMapper questionGroupMapper;

    @Autowired
    private com.airp.mapper.AirpHomeworkQuestionRelationMapper homeworkQuestionRelationMapper;

    @Autowired
    private com.airp.mapper.AirpHomeworkMapper homeworkMapper;

    /**
     * 查询题目列表（分页）
     *
     * @param categoryId 分组ID
     * @param child 是否包含子分组，默认true
     * @param page 页码
     * @param size 每页大小
     * @param keyword 关键词
     * @param questionTypes 题型数组
     * @param difficulties 难度数组
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @return 分页结果
     */
    public PageResult<QuestionDetailVO> list(Long categoryId, Boolean child, Integer page, Integer size,
                                             String keyword, String[] questionTypes, Integer[] difficulties,
                                             String sortField, Integer sortOrder) {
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
        
        List<AirpQuestionBase> questionList = questionMapper.selectQuestionList(categoryIds, keyword, questionTypes, difficulties, dbSortField, sortOrder);
        PageInfo<AirpQuestionBase> pageInfo = new PageInfo<>(questionList);

        // 转换为“题目详情”结构
        List<QuestionDetailVO> voList = questionList.stream().map(question -> {
            QuestionDetailVO vo = new QuestionDetailVO();
            BeanUtils.copyProperties(question, vo);

            // status: Integer -> String
            if (question.getStatus() != null) {
                vo.setStatus(String.valueOf(question.getStatus()));
            }

            // 审计字段
            VOConverterUtils.convertAuditFields(
                vo,
                question.getCreateBy(),
                question.getCreateUser(),
                question.getCreateTime(),
                question.getUpdateBy(),
                question.getUpdateUser(),
                question.getUpdateTime()
            );

            // 填充分组信息（categoryId、categoryName）
            fillCategoryInfo(question.getQuestionId(), vo);

            // 填充题型子表数据（与详情一致）
            fillSubTableData(question.getQuestionId(), question.getQuestionType(), vo);
            return vo;
        }).collect(Collectors.toList());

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
        List<AirpQuestionGroup> allGroups = questionGroupMapper.selectAllGroups();
        
        // 构建分组映射
        Map<Long, List<AirpQuestionGroup>> childrenMap = new HashMap<>();
        for (AirpQuestionGroup group : allGroups) {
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
                                       Map<Long, List<AirpQuestionGroup>> childrenMap,
                                       List<Long> result) {
        List<AirpQuestionGroup> children = childrenMap.get(parentId);
        if (children != null && !children.isEmpty()) {
            for (AirpQuestionGroup child : children) {
                result.add(child.getGroupId());
                // 递归查找子分组的子分组
                collectChildGroupIds(child.getGroupId(), childrenMap, result);
            }
        }
    }

    /**
     * 转换排序字段：Java字段名 -> 数据库字段名（带表别名）
     *
     * @param sortField Java字段名
     * @return 数据库字段名
     */
    private String convertSortField(String sortField) {
        if (sortField == null || sortField.isEmpty()) {
            return "qb.create_time";
        }

        // 字段名映射：Java -> 数据库
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("createTime", "qb.create_time");
        fieldMap.put("updateTime", "qb.update_time");
        fieldMap.put("questionTitle", "qb.question_title");
        fieldMap.put("totalScore", "qb.total_score");
        fieldMap.put("referenceCount", "qb.reference_count");
        fieldMap.put("difficulty", "qb.difficulty");
        fieldMap.put("status", "qb.status");

        return fieldMap.getOrDefault(sortField, "qb.create_time");
    }

    /**
     * 转换为题目列表项VO
     */
    private List<QuestionListItemVO> convertToQuestionListItemVOList(List<AirpQuestionBase> questionList) {
        // TODO: 查询分组信息并填充 categoryName
        return questionList.stream().map(question -> {
            QuestionListItemVO vo = new QuestionListItemVO();
            BeanUtils.copyProperties(question, vo);

            // 使用工具类转换审计字段
            VOConverterUtils.convertAuditFields(
                vo,
                question.getCreateBy(),
                question.getCreateUser(),
                question.getCreateTime(),
                question.getUpdateBy(),
                question.getUpdateUser(),
                question.getUpdateTime()
            );

            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 获取题目详情
     *
     * @param questionId 题目ID
     * @return 题目详情
     */
    public QuestionDetailVO getInfo(Long questionId) {
        AirpQuestionBase question = questionMapper.selectQuestionById(questionId);
        if (question == null || question.getDelFlag() == 2) {
            throw new BusinessException("题目不存在，ID: " + questionId);
        }

        QuestionDetailVO vo = new QuestionDetailVO();
        BeanUtils.copyProperties(question, vo);

        // status: Integer -> String
        if (question.getStatus() != null) {
            vo.setStatus(String.valueOf(question.getStatus()));
        }

        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            question.getCreateBy(),
            question.getCreateUser(),
            question.getCreateTime(),
            question.getUpdateBy(),
            question.getUpdateUser(),
            question.getUpdateTime()
        );

        // 填充分组信息（categoryId、categoryName）
        fillCategoryInfo(questionId, vo);

        // 根据题目类型查询子表数据，填充题型数据对象
        String questionType = question.getQuestionType();
        fillSubTableData(questionId, questionType, vo);

        return vo;
    }

    /**
     * 填充子表数据到VO
     *
     * @param questionId   题目ID
     * @param questionType 题目类型
     * @param vo           题目详情VO
     */
    private void fillSubTableData(Long questionId, String questionType, QuestionDetailVO vo) {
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
                        // 返回空位ID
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
                // 材料题
                List<AirpQuestionMaterialRelation> relations = materialRelationMapper.selectByQuestionId(questionId);
                if (relations != null && !relations.isEmpty()) {
                    QuestionDetailVO.MaterialDetailData materialData = new QuestionDetailVO.MaterialDetailData();
                    // 查询子题目详情（不递归材料题）
                    List<QuestionDetailVO> subQuestions = new ArrayList<>();
                    for (AirpQuestionMaterialRelation relation : relations) {
                        Long subQuestionId = relation.getSubQuestionId();
                        QuestionDetailVO subQuestionVO = getSubQuestionDetail(subQuestionId);
                        if (subQuestionVO != null) {
                            subQuestions.add(subQuestionVO);
                        }
                    }
                    materialData.setSubQuestions(subQuestions);
                    vo.setMaterialData(materialData);
                }
                break;
        }
    }

    /**
     * 获取子题目详情（用于材料题，不递归处理材料题数据）
     *
     * @param subQuestionId 子题目ID
     * @return 子题目详情
     */
    private QuestionDetailVO getSubQuestionDetail(Long subQuestionId) {
        AirpQuestionBase question = questionMapper.selectQuestionById(subQuestionId);
        if (question == null || question.getDelFlag() == 2) {
            return null;
        }

        QuestionDetailVO vo = new QuestionDetailVO();
        BeanUtils.copyProperties(question, vo);

        // 使用工具类转换审计字段
        VOConverterUtils.convertAuditFields(
            vo,
            question.getCreateBy(),
            question.getCreateUser(),
            question.getCreateTime(),
            question.getUpdateBy(),
            question.getUpdateUser(),
            question.getUpdateTime()
        );

        // 填充分组信息（categoryId、categoryName）
        fillCategoryInfo(subQuestionId, vo);

        // 根据题目类型查询子表数据，填充题型数据对象
        // 如果是材料题，则跳过，避免递归
        String questionType = question.getQuestionType();
        if (!QUESTION_TYPE_MATERIAL.equals(questionType)) {
            fillSubTableData(subQuestionId, questionType, vo);
        }

        return vo;
    }

    /**
     * 填充分组信息到题目详情VO
     *
     * @param questionId 题目ID
     * @param vo         题目详情VO
     */
    private void fillCategoryInfo(Long questionId, QuestionDetailVO vo) {
        List<AirpQuestionGroupRelation> relations = groupRelationMapper.selectByQuestionId(questionId);
        if (relations != null && !relations.isEmpty()) {
            Long groupId = relations.get(0).getGroupId();
            vo.setCategoryId(groupId);
            AirpQuestionGroup group = questionGroupMapper.selectById(groupId);
            if (group != null) {
                vo.setCategoryName(group.getGroupName());
            }
        }
    }

    /**
     * 新增题目
     *
     * @param request 创建请求
     * @return 题目ID
     */
    public Long add(QuestionCreateRequest request) {
        AirpQuestionBase question = new AirpQuestionBase();
        BeanUtils.copyProperties(request, question);

        // 设置默认值
        // 注意：referenceCount 采用查询时计算方案（方案2）
        // 查询时会自动从 airp_homework_question_relation 表关联计算，这里设置初始值即可
        question.setReferenceCount(0);
        question.setStatus(0);
        question.setDelFlag(0);

        // 设置操作人信息
        question.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        question.setCreateUser(SecurityUtils.getUsername());
        question.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        question.setUpdateUser(SecurityUtils.getUsername());

        int result = questionMapper.insert(question);
        if (result <= 0) {
            throw new BusinessException("创建题目失败");
        }

        // 根据题目类型插入子表数据
        Long questionId = question.getQuestionId();
        insertSubTableData(questionId, request);

        // 插入题目分组关联
        if (request.getCategoryId() != null && request.getCategoryId() > 0) {
            AirpQuestionGroupRelation relation = new AirpQuestionGroupRelation();
            relation.setQuestionId(questionId);
            relation.setGroupId(request.getCategoryId());
            relation.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
            relation.setCreateUser(SecurityUtils.getUsername());
            relation.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
            relation.setUpdateUser(SecurityUtils.getUsername());
            groupRelationMapper.insert(relation);
        }

        return questionId;
    }

    /**
     * 插入子表数据
     *
     * @param questionId 题目ID
     * @param request    创建请求
     */
    private void insertSubTableData(Long questionId, QuestionCreateRequest request) {
        String questionType = request.getQuestionType();

        switch (questionType) {
            case QUESTION_TYPE_JUDGE:
                // 判断题
                if (request.getTrueFalseData() != null && request.getTrueFalseData().getIsCorrect() != null) {
                    AirpQuestionTrueFalse trueFalse = new AirpQuestionTrueFalse();
                    trueFalse.setQuestionId(questionId);
                    trueFalse.setIsCorrect(request.getTrueFalseData().getIsCorrect());
                    trueFalseMapper.insert(trueFalse);
                }
                break;

            case QUESTION_TYPE_SINGLE_CHOICE:
            case QUESTION_TYPE_MULTIPLE_CHOICE:
                // 选择题
                if (request.getChoiceData() != null) {
                    QuestionCreateRequest.ChoiceData choiceData = request.getChoiceData();

                    // 插入选项
                    if (choiceData.getOptions() != null && !choiceData.getOptions().isEmpty()) {
                        List<AirpQuestionChoiceOption> options = choiceData.getOptions().stream()
                                .map(opt -> {
                                    AirpQuestionChoiceOption option = new AirpQuestionChoiceOption();
                                    option.setQuestionId(questionId);
                                    option.setOptionKey(opt.getOptionKey());
                                    option.setOptionContent(opt.getOptionContent());
                                    option.setIsCorrect(opt.getIsCorrect());
                                    option.setSortOrder(opt.getSortOrder());
                                    return option;
                                })
                                .collect(Collectors.toList());
                        choiceOptionMapper.batchInsert(options);
                    }

                    // 多选题才插入评分设置
                    if (QUESTION_TYPE_MULTIPLE_CHOICE.equals(questionType) && choiceData.getChoiceScoring() != null) {
                        AirpQuestionChoiceScoring scoring = new AirpQuestionChoiceScoring();
                        scoring.setQuestionId(questionId);
                        scoring.setScoringMode(choiceData.getChoiceScoring().getScoringMode());
                        scoring.setPartialCreditPercentage(choiceData.getChoiceScoring().getPartialCreditPercentage());
                        choiceScoringMapper.insert(scoring);
                    }
                }
                break;

            case QUESTION_TYPE_FILL:
                // 填空题
                if (request.getFillData() != null) {
                    QuestionCreateRequest.FillData fillData = request.getFillData();

                    // 插入空位及其答案
                    if (fillData.getFillBlanks() != null && !fillData.getFillBlanks().isEmpty()) {
                        for (QuestionCreateRequest.FillData.FillBlankItem blankItem : fillData.getFillBlanks()) {
                            AirpQuestionFillBlank blank = new AirpQuestionFillBlank();
                            blank.setQuestionId(questionId);
                            blank.setBlankName(blankItem.getBlankName());
                            blank.setBlankScore(blankItem.getBlankScore());
                            blank.setScoringMode(blankItem.getScoringMode());
                            blank.setSortOrder(blankItem.getSortOrder());
                            fillBlankMapper.insert(blank);

                            // 插入该空位的答案
                            if (blankItem.getAnswers() != null && !blankItem.getAnswers().isEmpty()) {
                                List<AirpQuestionFillBlankAnswer> answers = blankItem.getAnswers().stream()
                                        .map(ans -> {
                                            AirpQuestionFillBlankAnswer answer = new AirpQuestionFillBlankAnswer();
                                            answer.setQuestionId(questionId);
                                            answer.setBlankId(blank.getBlankId());
                                            answer.setReferenceAnswer(ans.getReferenceAnswer());
                                            // 如果 creditPercentage 为 null，设置默认值 100
                                            answer.setCreditPercentage(ans.getCreditPercentage() != null ? ans.getCreditPercentage() : 100);
                                            answer.setSortOrder(ans.getSortOrder());
                                            return answer;
                                        })
                                        .collect(Collectors.toList());
                                fillBlankAnswerMapper.batchInsert(answers);
                            }
                        }
                    }

                    // 插入全局评分设置
                    if (fillData.getFillSettings() != null) {
                        AirpQuestionFillSetting setting = new AirpQuestionFillSetting();
                        setting.setQuestionId(questionId);
                        setting.setCaseInsensitive(fillData.getFillSettings().getCaseInsensitive());
                        setting.setIgnoreSymbol(fillData.getFillSettings().getIgnoreSymbol());
                        setting.setIgnoreAnswerOrder(fillData.getFillSettings().getIgnoreAnswerOrder());
                        fillSettingMapper.insert(setting);
                    }
                }
                break;

            case QUESTION_TYPE_ESSAY:
                // 问答题
                if (request.getEssayData() != null) {
                    QuestionCreateRequest.EssayData essayData = request.getEssayData();

                    // 插入参考答案
                    if (essayData.getReferenceAnswer() != null) {
                        AirpQuestionEssayAnswer answer = new AirpQuestionEssayAnswer();
                        answer.setQuestionId(questionId);
                        answer.setReferenceAnswer(essayData.getReferenceAnswer());
                        essayAnswerMapper.insert(answer);
                    }

                    // 插入评分标准
                    if (essayData.getGradingStandards() != null && !essayData.getGradingStandards().isEmpty()) {
                        List<AirpQuestionEssayStandard> standards = essayData.getGradingStandards().stream()
                                .map(std -> {
                                    AirpQuestionEssayStandard standard = new AirpQuestionEssayStandard();
                                    standard.setQuestionId(questionId);
                                    standard.setStandardContent(std.getStandardContent());
                                    standard.setStandardScore(std.getStandardScore());
                                    standard.setSortOrder(std.getSortOrder());
                                    return standard;
                                })
                                .collect(Collectors.toList());
                        essayStandardMapper.batchInsert(standards);
                    }
                }
                break;

            case QUESTION_TYPE_MATERIAL:
                // 材料题
                if (request.getMaterialData() != null && request.getMaterialData().getSubQuestionIds() != null) {
                    List<Long> subQuestionIds = request.getMaterialData().getSubQuestionIds();
                    List<AirpQuestionMaterialRelation> relations = new ArrayList<>();
                    for (int i = 0; i < subQuestionIds.size(); i++) {
                        AirpQuestionMaterialRelation relation = new AirpQuestionMaterialRelation();
                        relation.setQuestionId(questionId);
                        relation.setSubQuestionId(subQuestionIds.get(i));
                        relation.setSortOrder(i);
                        relations.add(relation);
                    }
                    if (!relations.isEmpty()) {
                        materialRelationMapper.batchInsert(relations);
                    }
                }
                break;
        }
    }

    /**
     * 修改题目
     *
     * @param questionId 题目ID
     * @param request 更新请求
     */
    public void edit(Long questionId, QuestionUpdateRequest request) {
        AirpQuestionBase question = questionMapper.selectQuestionById(questionId);
        if (question == null || question.getDelFlag() == 2) {
            throw new BusinessException("题目不存在，ID: " + questionId);
        }

        // 更新基本信息
        if (request.getQuestionTitle() != null) {
            question.setQuestionTitle(request.getQuestionTitle());
        }
        if (request.getQuestionContent() != null) {
            question.setQuestionContent(request.getQuestionContent());
        }
        if (request.getDifficulty() != null) {
            question.setDifficulty(request.getDifficulty());
        }
        if (request.getTotalScore() != null) {
            question.setTotalScore(request.getTotalScore());
        }
        if (request.getAnalysisContent() != null) {
            question.setAnalysisContent(request.getAnalysisContent());
        }
        if (request.getRemark() != null) {
            question.setRemark(request.getRemark());
        }

        question.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        question.setUpdateUser(SecurityUtils.getUsername());

        int result = questionMapper.updateById(question);
        if (result <= 0) {
            throw new BusinessException("修改题目失败");
        }

        // 根据题目类型更新子表数据（先删除再插入）
        updateSubTableData(questionId, request, question.getQuestionType());
    }

    /**
     * 更新子表数据
     *
     * @param questionId   题目ID
     * @param request      更新请求
     * @param questionType 题目类型
     */
    private void updateSubTableData(Long questionId, QuestionUpdateRequest request, String questionType) {
        switch (questionType) {
            case QUESTION_TYPE_JUDGE:
                // 判断题
                trueFalseMapper.deleteByQuestionId(questionId);
                if (request.getTrueFalseData() != null && request.getTrueFalseData().getIsCorrect() != null) {
                    AirpQuestionTrueFalse trueFalse = new AirpQuestionTrueFalse();
                    trueFalse.setQuestionId(questionId);
                    trueFalse.setIsCorrect(request.getTrueFalseData().getIsCorrect());
                    trueFalseMapper.insert(trueFalse);
                }
                break;

            case QUESTION_TYPE_SINGLE_CHOICE:
            case QUESTION_TYPE_MULTIPLE_CHOICE:
                // 选择题
                choiceOptionMapper.deleteByQuestionId(questionId);
                choiceScoringMapper.deleteByQuestionId(questionId);

                if (request.getChoiceData() != null) {
                    QuestionCreateRequest.ChoiceData choiceData = request.getChoiceData();

                    // 插入选项
                    if (choiceData.getOptions() != null && !choiceData.getOptions().isEmpty()) {
                        List<AirpQuestionChoiceOption> options = choiceData.getOptions().stream()
                                .map(opt -> {
                                    AirpQuestionChoiceOption option = new AirpQuestionChoiceOption();
                                    option.setQuestionId(questionId);
                                    option.setOptionKey(opt.getOptionKey());
                                    option.setOptionContent(opt.getOptionContent());
                                    option.setIsCorrect(opt.getIsCorrect());
                                    option.setSortOrder(opt.getSortOrder());
                                    return option;
                                })
                                .collect(Collectors.toList());
                        choiceOptionMapper.batchInsert(options);
                    }

                    // 多选题才插入评分设置
                    if (QUESTION_TYPE_MULTIPLE_CHOICE.equals(questionType) && choiceData.getChoiceScoring() != null) {
                        AirpQuestionChoiceScoring scoring = new AirpQuestionChoiceScoring();
                        scoring.setQuestionId(questionId);
                        scoring.setScoringMode(choiceData.getChoiceScoring().getScoringMode());
                        scoring.setPartialCreditPercentage(choiceData.getChoiceScoring().getPartialCreditPercentage());
                        choiceScoringMapper.insert(scoring);
                    }
                }
                break;

            case QUESTION_TYPE_FILL:
                // 填空题
                // 先删除所有空位答案
                List<AirpQuestionFillBlank> existingBlanks = fillBlankMapper.selectByQuestionId(questionId);
                for (AirpQuestionFillBlank blank : existingBlanks) {
                    fillBlankAnswerMapper.deleteByBlankId(blank.getBlankId());
                }
                // 再删除所有空位
                fillBlankMapper.deleteByQuestionId(questionId);
                fillSettingMapper.deleteByQuestionId(questionId);

                if (request.getFillData() != null) {
                    QuestionCreateRequest.FillData fillData = request.getFillData();

                    // 插入空位及其答案
                    if (fillData.getFillBlanks() != null && !fillData.getFillBlanks().isEmpty()) {
                        for (QuestionCreateRequest.FillData.FillBlankItem blankItem : fillData.getFillBlanks()) {
                            AirpQuestionFillBlank blank = new AirpQuestionFillBlank();
                            blank.setQuestionId(questionId);
                            blank.setBlankName(blankItem.getBlankName());
                            blank.setBlankScore(blankItem.getBlankScore());
                            blank.setScoringMode(blankItem.getScoringMode());
                            blank.setSortOrder(blankItem.getSortOrder());
                            fillBlankMapper.insert(blank);

                            // 插入该空位的答案
                            if (blankItem.getAnswers() != null && !blankItem.getAnswers().isEmpty()) {
                                List<AirpQuestionFillBlankAnswer> answers = blankItem.getAnswers().stream()
                                        .map(ans -> {
                                            AirpQuestionFillBlankAnswer answer = new AirpQuestionFillBlankAnswer();
                                            answer.setQuestionId(questionId);
                                            answer.setBlankId(blank.getBlankId());
                                            answer.setReferenceAnswer(ans.getReferenceAnswer());
                                            // 如果 creditPercentage 为 null，设置默认值 100
                                            answer.setCreditPercentage(ans.getCreditPercentage() != null ? ans.getCreditPercentage() : 100);
                                            answer.setSortOrder(ans.getSortOrder());
                                            return answer;
                                        })
                                        .collect(Collectors.toList());
                                fillBlankAnswerMapper.batchInsert(answers);
                            }
                        }
                    }

                    // 插入全局评分设置
                    if (fillData.getFillSettings() != null) {
                        AirpQuestionFillSetting setting = new AirpQuestionFillSetting();
                        setting.setQuestionId(questionId);
                        setting.setCaseInsensitive(fillData.getFillSettings().getCaseInsensitive());
                        setting.setIgnoreSymbol(fillData.getFillSettings().getIgnoreSymbol());
                        setting.setIgnoreAnswerOrder(fillData.getFillSettings().getIgnoreAnswerOrder());
                        fillSettingMapper.insert(setting);
                    }
                }
                break;

            case QUESTION_TYPE_ESSAY:
                // 问答题
                essayAnswerMapper.deleteByQuestionId(questionId);
                essayStandardMapper.deleteByQuestionId(questionId);

                if (request.getEssayData() != null) {
                    QuestionCreateRequest.EssayData essayData = request.getEssayData();

                    // 插入参考答案
                    if (essayData.getReferenceAnswer() != null) {
                        AirpQuestionEssayAnswer answer = new AirpQuestionEssayAnswer();
                        answer.setQuestionId(questionId);
                        answer.setReferenceAnswer(essayData.getReferenceAnswer());
                        essayAnswerMapper.insert(answer);
                    }

                    // 插入评分标准
                    if (essayData.getGradingStandards() != null && !essayData.getGradingStandards().isEmpty()) {
                        List<AirpQuestionEssayStandard> standards = essayData.getGradingStandards().stream()
                                .map(std -> {
                                    AirpQuestionEssayStandard standard = new AirpQuestionEssayStandard();
                                    standard.setQuestionId(questionId);
                                    standard.setStandardContent(std.getStandardContent());
                                    standard.setStandardScore(std.getStandardScore());
                                    standard.setSortOrder(std.getSortOrder());
                                    return standard;
                                })
                                .collect(Collectors.toList());
                        essayStandardMapper.batchInsert(standards);
                    }
                }
                break;

            case QUESTION_TYPE_MATERIAL:
                // 材料题
                materialRelationMapper.deleteByQuestionId(questionId);

                if (request.getMaterialData() != null && request.getMaterialData().getSubQuestionIds() != null) {
                    List<Long> subQuestionIds = request.getMaterialData().getSubQuestionIds();
                    List<AirpQuestionMaterialRelation> relations = new ArrayList<>();
                    for (int i = 0; i < subQuestionIds.size(); i++) {
                        AirpQuestionMaterialRelation relation = new AirpQuestionMaterialRelation();
                        relation.setQuestionId(questionId);
                        relation.setSubQuestionId(subQuestionIds.get(i));
                        relation.setSortOrder(i);
                        relations.add(relation);
                    }
                    if (!relations.isEmpty()) {
                        materialRelationMapper.batchInsert(relations);
                    }
                }
                break;
        }
    }

    /**
     * 批量删除题目
     *
     * @param questionIds 题目ID列表
     */
    public void removeBatch(List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            throw new BusinessException("题目ID列表不能为空");
        }
        // 删除前校验：若题目被未删除的作业引用，则不允许删除
        List<Long> blocked = new ArrayList<>();
        for (Long qid : questionIds) {
            List<AirpHomeworkQuestionRelation> relations = homeworkQuestionRelationMapper.selectByQuestionId(qid);
            if (relations == null || relations.isEmpty()) {
                continue;
            }
            boolean referencedByActiveHomework = false;
            for (AirpHomeworkQuestionRelation rel : relations) {
                Long homeworkId = rel.getHomeworkId();
                if (homeworkId == null) {
                    continue;
                }
                AirpHomework hw = homeworkMapper.selectHomeworkById(homeworkId);
                if (hw != null && (hw.getDelFlag() == null || hw.getDelFlag() != 2)) {
                    referencedByActiveHomework = true;
                    break;
                }
            }
            if (referencedByActiveHomework) {
                blocked.add(qid);
            }
        }

        if (!blocked.isEmpty()) {
            throw new BusinessException(ResponseCode.BUSINESS_ERROR,
                    "题目已被未删除的作业引用，无法删除。");
        }

        questionMapper.deleteQuestionByIds(questionIds);
    }

    /**
     * 批量移动/复制题目到分组
     *
     * @param questionIds 题目ID数组
     * @param targetCategoryId 目标分组ID
     * @param action 操作类型：move=移动，copy=复制
     * @return 成功操作的题目数量
     */
    public int copyOrMove(List<Long> questionIds, Long targetCategoryId, String action) {
        if (questionIds == null || questionIds.isEmpty()) {
            throw new BusinessException("题目ID列表不能为空");
        }
        if (targetCategoryId == null) {
            throw new BusinessException("目标分组ID不能为空");
        }

        // 验证目标分组是否存在
        AirpQuestionGroup targetGroup = questionGroupMapper.selectById(targetCategoryId);
        if (targetGroup == null) {
            throw new BusinessException("目标分组不存在，ID: " + targetCategoryId);
        }

        int successCount = 0;
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        for (Long questionId : questionIds) {
            try {
                AirpQuestionBase question = questionMapper.selectQuestionById(questionId);
                if (question == null || question.getDelFlag() == 2) {
                    continue; // 跳过已删除的题目
                }

                if ("move".equals(action)) {
                    // 移动操作：删除原分组关联，添加新分组关联
                    // 先删除原分组关联（如果原分组就是目标分组，则跳过）
                    List<AirpQuestionGroupRelation> oldRelations = groupRelationMapper.selectByQuestionId(questionId);
                    boolean needUpdate = true;
                    for (AirpQuestionGroupRelation relation : oldRelations) {
                        if (relation.getGroupId().equals(targetCategoryId)) {
                            needUpdate = false; // 已经在目标分组中
                            break;
                        }
                    }

                    if (needUpdate) {
                        // 删除所有原分组关联
                        groupRelationMapper.deleteByQuestionId(questionId);
                        
                        // 添加新分组关联（使用最新的时间和用户信息）
                        AirpQuestionGroupRelation newRelation = new AirpQuestionGroupRelation();
                        newRelation.setQuestionId(questionId);
                        newRelation.setGroupId(targetCategoryId);
                        Date moveCurrentTime = new Date();
                        newRelation.setCreateBy(userId);
                        newRelation.setCreateUser(username);
                        newRelation.setCreateTime(moveCurrentTime);
                        newRelation.setUpdateBy(userId);
                        newRelation.setUpdateUser(username);
                        newRelation.setUpdateTime(moveCurrentTime);
                        groupRelationMapper.insert(newRelation);
                    }
                    successCount++;
                } else {
                    // 复制操作：创建新的题目记录，复制所有题型数据，并添加分组关联
                    AirpQuestionBase newQuestion = new AirpQuestionBase();
                    BeanUtils.copyProperties(question, newQuestion);
                    newQuestion.setQuestionId(null); // 清空ID，让数据库自动生成
                    // 注意：referenceCount 采用查询时计算方案（方案2），这里设置初始值即可
                    newQuestion.setReferenceCount(0);
                    // 使用最新的时间和用户信息（不复制原时间）
                    Date currentTime = new Date();
                    newQuestion.setCreateBy(userId);
                    newQuestion.setCreateUser(username);
                    newQuestion.setCreateTime(currentTime);
                    newQuestion.setUpdateBy(userId);
                    newQuestion.setUpdateUser(username);
                    newQuestion.setUpdateTime(currentTime);
                    questionMapper.insert(newQuestion);

                    Long newQuestionId = newQuestion.getQuestionId();

                    // 根据题目类型复制子表数据
                    copySubTableData(questionId, newQuestionId, question.getQuestionType());

                    // 添加新分组关联
                    AirpQuestionGroupRelation newRelation = new AirpQuestionGroupRelation();
                    newRelation.setQuestionId(newQuestionId);
                    newRelation.setGroupId(targetCategoryId);
                    // 使用最新的时间和用户信息
                    Date relationCurrentTime = new Date();
                    newRelation.setCreateBy(userId);
                    newRelation.setCreateUser(username);
                    newRelation.setCreateTime(relationCurrentTime);
                    newRelation.setUpdateBy(userId);
                    newRelation.setUpdateUser(username);
                    newRelation.setUpdateTime(relationCurrentTime);
                    groupRelationMapper.insert(newRelation);

                    successCount++;
                }
            } catch (Exception e) {
                // 记录错误但继续处理其他题目
                continue;
            }
        }

        return successCount;
    }

    /**
     * 复制题目的子表数据
     *
     * @param sourceQuestionId 源题目ID
     * @param targetQuestionId 目标题目ID
     * @param questionType 题目类型
     */
    private void copySubTableData(Long sourceQuestionId, Long targetQuestionId, String questionType) {
        switch (questionType) {
            case QUESTION_TYPE_JUDGE:
                // 判断题
                AirpQuestionTrueFalse trueFalse = trueFalseMapper.selectByQuestionId(sourceQuestionId);
                if (trueFalse != null) {
                    AirpQuestionTrueFalse newTrueFalse = new AirpQuestionTrueFalse();
                    newTrueFalse.setQuestionId(targetQuestionId);
                    newTrueFalse.setIsCorrect(trueFalse.getIsCorrect());
                    trueFalseMapper.insert(newTrueFalse);
                }
                break;

            case QUESTION_TYPE_SINGLE_CHOICE:
            case QUESTION_TYPE_MULTIPLE_CHOICE:
                // 选择题
                List<AirpQuestionChoiceOption> options = choiceOptionMapper.selectByQuestionId(sourceQuestionId);
                if (options != null && !options.isEmpty()) {
                    List<AirpQuestionChoiceOption> newOptions = options.stream()
                            .map(opt -> {
                                AirpQuestionChoiceOption newOpt = new AirpQuestionChoiceOption();
                                newOpt.setQuestionId(targetQuestionId);
                                newOpt.setOptionKey(opt.getOptionKey());
                                newOpt.setOptionContent(opt.getOptionContent());
                                newOpt.setIsCorrect(opt.getIsCorrect());
                                newOpt.setSortOrder(opt.getSortOrder());
                                return newOpt;
                            })
                            .collect(Collectors.toList());
                    choiceOptionMapper.batchInsert(newOptions);
                }

                // 多选题复制评分设置
                if (QUESTION_TYPE_MULTIPLE_CHOICE.equals(questionType)) {
                    AirpQuestionChoiceScoring scoring = choiceScoringMapper.selectByQuestionId(sourceQuestionId);
                    if (scoring != null) {
                        AirpQuestionChoiceScoring newScoring = new AirpQuestionChoiceScoring();
                        newScoring.setQuestionId(targetQuestionId);
                        newScoring.setScoringMode(scoring.getScoringMode());
                        newScoring.setPartialCreditPercentage(scoring.getPartialCreditPercentage());
                        choiceScoringMapper.insert(newScoring);
                    }
                }
                break;

            case QUESTION_TYPE_FILL:
                // 填空题
                List<AirpQuestionFillBlank> blanks = fillBlankMapper.selectByQuestionId(sourceQuestionId);
                if (blanks != null && !blanks.isEmpty()) {
                    for (AirpQuestionFillBlank blank : blanks) {
                        AirpQuestionFillBlank newBlank = new AirpQuestionFillBlank();
                        newBlank.setQuestionId(targetQuestionId);
                        newBlank.setBlankName(blank.getBlankName());
                        newBlank.setBlankScore(blank.getBlankScore());
                        newBlank.setScoringMode(blank.getScoringMode());
                        newBlank.setSortOrder(blank.getSortOrder());
                        fillBlankMapper.insert(newBlank);

                        // 复制空位的答案
                        List<AirpQuestionFillBlankAnswer> answers = fillBlankAnswerMapper.selectByBlankId(blank.getBlankId());
                        if (answers != null && !answers.isEmpty()) {
                            List<AirpQuestionFillBlankAnswer> newAnswers = answers.stream()
                                    .map(ans -> {
                                        AirpQuestionFillBlankAnswer newAns = new AirpQuestionFillBlankAnswer();
                                        newAns.setQuestionId(targetQuestionId);
                                        newAns.setBlankId(newBlank.getBlankId());
                                        newAns.setReferenceAnswer(ans.getReferenceAnswer());
                                        newAns.setCreditPercentage(ans.getCreditPercentage());
                                        newAns.setSortOrder(ans.getSortOrder());
                                        return newAns;
                                    })
                                    .collect(Collectors.toList());
                            fillBlankAnswerMapper.batchInsert(newAnswers);
                        }
                    }
                }

                // 复制全局评分设置
                AirpQuestionFillSetting setting = fillSettingMapper.selectByQuestionId(sourceQuestionId);
                if (setting != null) {
                    AirpQuestionFillSetting newSetting = new AirpQuestionFillSetting();
                    newSetting.setQuestionId(targetQuestionId);
                    newSetting.setCaseInsensitive(setting.getCaseInsensitive());
                    newSetting.setIgnoreSymbol(setting.getIgnoreSymbol());
                    newSetting.setIgnoreAnswerOrder(setting.getIgnoreAnswerOrder());
                    fillSettingMapper.insert(newSetting);
                }
                break;

            case QUESTION_TYPE_ESSAY:
                // 问答题
                AirpQuestionEssayAnswer essayAnswer = essayAnswerMapper.selectByQuestionId(sourceQuestionId);
                if (essayAnswer != null) {
                    AirpQuestionEssayAnswer newAnswer = new AirpQuestionEssayAnswer();
                    newAnswer.setQuestionId(targetQuestionId);
                    newAnswer.setReferenceAnswer(essayAnswer.getReferenceAnswer());
                    essayAnswerMapper.insert(newAnswer);
                }

                // 复制评分标准
                List<AirpQuestionEssayStandard> standards = essayStandardMapper.selectByQuestionId(sourceQuestionId);
                if (standards != null && !standards.isEmpty()) {
                    List<AirpQuestionEssayStandard> newStandards = standards.stream()
                            .map(std -> {
                                AirpQuestionEssayStandard newStd = new AirpQuestionEssayStandard();
                                newStd.setQuestionId(targetQuestionId);
                                newStd.setStandardContent(std.getStandardContent());
                                newStd.setStandardScore(std.getStandardScore());
                                newStd.setSortOrder(std.getSortOrder());
                                return newStd;
                            })
                            .collect(Collectors.toList());
                    essayStandardMapper.batchInsert(newStandards);
                }
                break;

            case QUESTION_TYPE_MATERIAL:
                // 材料题 - 复制子题目关联
                List<AirpQuestionMaterialRelation> materialRelations = materialRelationMapper.selectByQuestionId(sourceQuestionId);
                if (materialRelations != null && !materialRelations.isEmpty()) {
                    List<AirpQuestionMaterialRelation> newRelations = materialRelations.stream()
                            .map(rel -> {
                                AirpQuestionMaterialRelation newRel = new AirpQuestionMaterialRelation();
                                newRel.setQuestionId(targetQuestionId);
                                newRel.setSubQuestionId(rel.getSubQuestionId());
                                newRel.setSortOrder(rel.getSortOrder());
                                return newRel;
                            })
                            .collect(Collectors.toList());
                    materialRelationMapper.batchInsert(newRelations);
                }
                break;
        }
    }

    /**
     * 根据条件随机抽题
     *
     * @param request 抽题请求
     * @return 题目列表
     */
    public List<QuestionRandomVO> random(QuestionRandomRequest request) {
        List<QuestionRandomVO> result = new ArrayList<>();

        // 1. 计算实际用于抽题的分组ID集合：
        //    将前端传入的分组ID扩展为「选中分组 + 其所有子分组」的并集。
        List<Long> effectiveCategoryIds = null;
        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            // 使用有序去重集合，保证顺序稳定且无重复
            LinkedHashSet<Long> allIds = new LinkedHashSet<>();
            for (Long rootId : request.getCategoryIds()) {
                if (rootId == null) {
                    continue;
                }
                // 复用已有的 getChildGroupIds 方法，获取某个分组及其所有子分组ID
                List<Long> childIds = getChildGroupIds(rootId);
                if (childIds != null && !childIds.isEmpty()) {
                    allIds.addAll(childIds);
                }
            }
            if (!allIds.isEmpty()) {
                effectiveCategoryIds = new ArrayList<>(allIds);
            }
        }

        if (request.getQuestionCounts() != null && !request.getQuestionCounts().isEmpty()) {
            for (Map.Entry<String, Integer> entry : request.getQuestionCounts().entrySet()) {
                String questionType = entry.getKey();
                Integer count = entry.getValue();

                // 查询指定题型指定数量的随机题目
                List<AirpQuestionBase> questions = questionMapper.selectRandomQuestions(
                        effectiveCategoryIds, questionType, count);

                // 转换为VO
                for (AirpQuestionBase question : questions) {
                    QuestionRandomVO vo = new QuestionRandomVO();
                    BeanUtils.copyProperties(question, vo);

                    // 查询分组信息并填充 categoryId 和 categoryName
                    fillCategoryInfo(question.getQuestionId(), vo);

                    // 根据题目类型查询子表数据，填充题型数据对象
                    fillSubTableDataForRandomVO(question.getQuestionId(), question.getQuestionType(), vo);

                    result.add(vo);
                }
            }
        }

        return result;
    }

    /**
     * 根据分组获取各题型数量
     *
     * @param categoryIds 分组ID列表
     * @return 统计结果
     */
    public QuestionStatisticsVO getStatistics(List<Long> categoryIds) {
        List<AirpQuestionBaseMapper.QuestionTypeCount> statistics = questionMapper.countQuestionsByType(categoryIds);

        QuestionStatisticsVO vo = new QuestionStatisticsVO();
        List<QuestionStatisticsVO.StatisticsItem> items = statistics.stream().map(count -> {
            QuestionStatisticsVO.StatisticsItem item = new QuestionStatisticsVO.StatisticsItem();
            item.setQuestionType(count.getQuestionType());
            item.setCount(count.getCount());
            return item;
        }).collect(Collectors.toList());
        vo.setStatistics(items);

        return vo;
    }

    /**
     * 填充分组信息到VO
     *
     * @param questionId 题目ID
     * @param vo         题目抽题VO
     */
    private void fillCategoryInfo(Long questionId, QuestionRandomVO vo) {
        // 查询题目所属分组关联（一个题目可能属于多个分组，取第一个）
        List<AirpQuestionGroupRelation> relations = groupRelationMapper.selectByQuestionId(questionId);
        if (relations != null && !relations.isEmpty()) {
            Long groupId = relations.get(0).getGroupId();
            vo.setCategoryId(groupId);
            
            // 查询分组信息
            AirpQuestionGroup group = questionGroupMapper.selectById(groupId);
            if (group != null) {
                vo.setCategoryName(group.getGroupName());
            }
        }
    }

    /**
     * 填充子表数据到抽题VO
     *
     * @param questionId   题目ID
     * @param questionType 题目类型
     * @param vo           题目抽题VO
     */
    private void fillSubTableDataForRandomVO(Long questionId, String questionType, QuestionRandomVO vo) {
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
                        // 返回空位ID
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
                // 材料题 - 返回完整的子题目详情
                List<AirpQuestionMaterialRelation> relations = materialRelationMapper.selectByQuestionId(questionId);
                if (relations != null && !relations.isEmpty()) {
                    QuestionRandomVO.MaterialRandomData materialData = new QuestionRandomVO.MaterialRandomData();
                    // 查询子题目详情（递归填充，但不递归材料题）
                    List<QuestionRandomVO> subQuestions = new ArrayList<>();
                    for (AirpQuestionMaterialRelation relation : relations) {
                        Long subQuestionId = relation.getSubQuestionId();
                        QuestionRandomVO subQuestionVO = getSubQuestionRandomDetail(subQuestionId);
                        if (subQuestionVO != null) {
                            subQuestions.add(subQuestionVO);
                        }
                    }
                    materialData.setSubQuestions(subQuestions);
                    vo.setMaterialData(materialData);
                }
                break;
        }
    }

    /**
     * 获取子题目抽题详情（用于材料题，不递归处理材料题数据）
     *
     * @param subQuestionId 子题目ID
     * @return 子题目抽题详情
     */
    private QuestionRandomVO getSubQuestionRandomDetail(Long subQuestionId) {
        AirpQuestionBase question = questionMapper.selectQuestionById(subQuestionId);
        if (question == null || question.getDelFlag() == 2) {
            return null;
        }

        QuestionRandomVO vo = new QuestionRandomVO();
        BeanUtils.copyProperties(question, vo);

        // 填充分组信息
        fillCategoryInfo(subQuestionId, vo);

        // 根据题目类型查询子表数据，填充题型数据对象
        // 如果是材料题，则跳过，避免递归
        String questionType = question.getQuestionType();
        if (!QUESTION_TYPE_MATERIAL.equals(questionType)) {
            fillSubTableDataForRandomVO(subQuestionId, questionType, vo);
        }

        return vo;
    }

    /**
     * 获取题目引用详情
     *
     * @param questionId 题目ID
     * @return 引用该题目的作业列表
     */
    public List<QuestionReferenceVO> getReferences(Long questionId) {
        // 查询引用该题目的作业关联信息
        List<AirpHomeworkQuestionRelation> relations =
            homeworkQuestionRelationMapper.selectByQuestionId(questionId);

        if (relations == null || relations.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> homeworkIds = relations.stream()
                .map(AirpHomeworkQuestionRelation::getHomeworkId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Integer> questionCountMap = new HashMap<>();
        if (!homeworkIds.isEmpty()) {
            List<Map<String, Object>> countRows = homeworkQuestionRelationMapper.countByHomeworkIds(homeworkIds);
            for (Map<String, Object> row : countRows) {
                Object idObj = row.get("homework_id");
                Object countObj = row.get("question_count");
                if (idObj instanceof Number) {
                    Long homeworkId = ((Number) idObj).longValue();
                    Integer cnt = countObj instanceof Number ? ((Number) countObj).intValue() : 0;
                    questionCountMap.put(homeworkId, cnt);
                }
            }
        }

        List<QuestionReferenceVO> result = new ArrayList<>();
        for (AirpHomeworkQuestionRelation relation : relations) {
            QuestionReferenceVO vo = new QuestionReferenceVO();
            vo.setHomeworkId(relation.getHomeworkId());
            vo.setHomeworkTitle(relation.getHomeworkTitle());
            vo.setHomeworkContent(relation.getHomeworkContent());
            vo.setTotalScore(relation.getTotalScore());
            vo.setHomeworkOrder(relation.getHomeworkOrder());
            vo.setHomeworkScore(relation.getHomeworkScore());
            vo.setIsRequired(relation.getIsRequired());
            vo.setQuestionCount(questionCountMap.getOrDefault(relation.getHomeworkId(), 0));
            VOConverterUtils.convertAuditFields(
                    vo,
                    relation.getHomeworkCreateBy(),
                    relation.getHomeworkCreateUser(),
                    relation.getCreateTime(),
                    relation.getHomeworkUpdateBy(),
                    relation.getHomeworkUpdateUser(),
                    relation.getHomeworkUpdateTime()
            );
            result.add(vo);
        }

        return result;
    }
}
