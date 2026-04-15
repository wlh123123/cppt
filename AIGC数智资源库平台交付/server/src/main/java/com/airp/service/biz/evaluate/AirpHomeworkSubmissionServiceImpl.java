package com.airp.service.biz.evaluate;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpEvalAnswerMapper;
import com.airp.mapper.AirpEvalSubmissionMapper;
import com.airp.mapper.AirpCourseCatalogHomeworkMapper;
import com.airp.mapper.AirpCourseStudentGroupRelationMapper;
import com.airp.mapper.AirpOrgStudentMapper;
import com.airp.mapper.AirpHomeworkMapper;
import com.airp.model.entity.evaluate.AirpHomework;
import com.airp.model.entity.org.AirpOrgStudent;
import com.airp.model.entity.course.AirpCourseStudentGroupRelation;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.airp.model.dto.common.HomeworkAnswerItem;
import com.airp.model.dto.common.HomeworkAnswerNode;
import com.airp.model.dto.request.evaluate.HomeworkSubmissionRequest;
import com.airp.model.dto.request.evaluate.QuestionCreateRequest;
import com.airp.model.dto.response.evaluate.HomeworkDetailVO;
import com.airp.model.dto.response.evaluate.SubmissionReviewResponseVO;
import com.airp.model.dto.common.HomeworkSnapshot;
import com.airp.model.dto.response.evaluate.HomeworkSubmissionDetailVO;
import com.airp.model.dto.response.evaluate.HomeworkSubmissionResponse;
import com.airp.model.dto.response.evaluate.StudentReviewListResponseVO;
import com.airp.model.dto.response.evaluate.StudentReviewListItemVO;
import com.airp.model.entity.evaluate.AirpEvalAnswer;
import com.airp.model.entity.evaluate.AirpEvalSubmission;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习端作业提交服务
 */
@Service
@Slf4j
public class AirpHomeworkSubmissionServiceImpl {

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final int STATUS_IN_PROGRESS = 1;
    private static final int STATUS_SUBMITTED = 2;

    @Autowired
    private AirpEvalSubmissionMapper submissionMapper;

    @Autowired
    private AirpEvalAnswerMapper answerMapper;

    @Autowired
    private AirpHomeworkServiceImpl homeworkService;

    @Autowired
    private AirpCourseCatalogHomeworkMapper catalogHomeworkMapper;

    @Autowired
    private AirpCourseStudentGroupRelationMapper courseStudentGroupRelationMapper;

    @Autowired
    private AirpOrgStudentMapper orgStudentMapper;

    @Autowired
    private AirpHomeworkMapper homeworkMapper;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 用于快照序列化的ObjectMapper，配置忽略null值以减少存储空间
     */
    private ObjectMapper snapshotMapper;

    /**
     * 初始化snapshotMapper，配置忽略null值
     */
    @javax.annotation.PostConstruct
    public void initSnapshotMapper() {
        // 创建新的ObjectMapper实例，配置忽略null值
        this.snapshotMapper = new ObjectMapper();
        this.snapshotMapper.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
        // 复制objectMapper的其他配置（如日期格式等）
        if (objectMapper != null) {
            this.snapshotMapper.setDateFormat(objectMapper.getDateFormat());
        }
    }

    /**
     * 学习端提交答题
     *
     * <p>支持三种场景：</p>
     * <ol>
     *   <li>首次开始作答：不带 submissionId，isFinalSubmit=false，生成新的 submission 与快照</li>
     *   <li>中途保存：携带 submissionId，isFinalSubmit=false，仅合并答案并更新快照</li>
     *   <li>最终提交：携带 submissionId，isFinalSubmit=true，合并答案并更新 submission 状态、落库明细</li>
     * </ol>
     */
    @Transactional(rollbackFor = Exception.class)
    public HomeworkSubmissionResponse submit(Long homeworkId, HomeworkSubmissionRequest request) {
        boolean isFinalSubmit = Boolean.TRUE.equals(request.getIsFinalSubmit());
        Long studentId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        Date now = new Date();

        // 权限检查：判断提交的学生是否属于课程关联的学生，以及是否在作业布置的分组中
        Long courseId = request.getCourseId();
        Long catalogId = request.getCatalogId();
        if (courseId != null) {
            // 1. 检查是否是课程学生
            AirpCourseStudentGroupRelation relation =
                    courseStudentGroupRelationMapper.selectRelationByStudentId(courseId, String.valueOf(studentId));
            if (relation == null) {
                throw new BusinessException(ResponseCode.ACCESS_DENIED, "您不是课程作业分配的学生，无法提交作业");
            }

            // 2. 检查是否在作业布置的分组中（如果作业设置了分组限制）
            if (catalogId != null && homeworkId != null) {
                if (!isStudentAllowedToSubmitHomework(courseId, catalogId, homeworkId, studentId)) {
                    throw new BusinessException(ResponseCode.ACCESS_DENIED, "该作业未布置给您所在的分组，无法提交");
                }
            }
        }

        AirpEvalSubmission submission = null;
        //如果提交ID不为空，判断是否有存在提交记录，如果有，则比较一下作业id是否一致
        if (request.getSubmissionId() != null) {
            submission = submissionMapper.selectByIdAndStudent(request.getSubmissionId(), studentId);
            if (submission == null) {
                throw new BusinessException(ResponseCode.PARAM_ERROR, "提交ID无效或不属于当前学生");
            }
            if (!Objects.equals(submission.getHomeworkId(), homeworkId)) {
                throw new BusinessException(ResponseCode.PARAM_ERROR, "提交记录不属于该作业");
            }
        }

        //首次提交要下发最新作业并且创建作业快照
        if (submission == null) {
            if (isFinalSubmit) {
                throw new BusinessException(ResponseCode.PARAM_ERROR, "首次提交必须先开始作答获取 submissionId");
            }
            return createNewSubmission(homeworkId, request, studentId, username, now);
        }

        // 非最终提交：仅合并作答并返回结构（草稿保存）
        if (!isFinalSubmit) {
            // 如果已经提交，不允许再保存草稿
            Integer currentStatus = submission.getSubmissionStatus();
            if (currentStatus != null && (currentStatus == STATUS_SUBMITTED || currentStatus == 3)) {
                throw new BusinessException(ResponseCode.PARAM_ERROR,
                        "该提交记录已完成提交，无法再保存草稿。如需重新作答，请创建新的尝试。");
            }

            HomeworkSnapshot snapshot = ensureSnapshotLoaded(submission, homeworkId);
            mergeAnswers(snapshot, request.getAnswers());
            persistSnapshotOnly(submission, snapshot, studentId, username, now);

            // 获取快照中的作业结构（包含答案），然后清理后返回给学习端
            HomeworkDetailVO fullMeta = ensureMeta(snapshot, homeworkId);
            HomeworkDetailVO studentMeta = removeAnswersFromHomework(fullMeta);

            HomeworkSubmissionResponse response = new HomeworkSubmissionResponse();
            response.setSubmissionId(submission.getSubmissionId());
            response.setAttemptNumber(submission.getAttemptNumber());
            response.setHomeworkStructure(studentMeta);
            return response;
        }

        // 最终提交
        // 检查提交状态：如果已经提交或已批阅，不允许重复提交（重做应创建新的提交记录）
        Integer currentStatus = submission.getSubmissionStatus();
        if (currentStatus != null) {
            if (currentStatus == STATUS_SUBMITTED) {
                throw new BusinessException(ResponseCode.PARAM_ERROR,
                        "该提交记录已完成提交，无法重复提交。如需重新作答，请创建新的尝试。");
            }
            if (currentStatus == 3) { // 已批阅
                throw new BusinessException(ResponseCode.PARAM_ERROR,
                        "该提交记录已完成批阅，无法重复提交。如需重新作答，请创建新的尝试。");
            }
            // 状态4（已超时）和状态5（已放弃）可以根据业务需要决定是否允许提交
            // 这里暂时允许提交，以便支持补交或重新开始
        }

        HomeworkSnapshot snapshot = ensureSnapshotLoaded(submission, homeworkId);
        mergeAnswers(snapshot, request.getAnswers());
        HomeworkDetailVO structure = ensureMeta(snapshot, homeworkId);

        submission.setSubmissionStatus(STATUS_SUBMITTED);
        submission.setSubmitTime(now);
        if (submission.getStartTime() != null) {
            long seconds = Math.max(0L, (now.getTime() - submission.getStartTime().getTime()) / 1000);
            submission.setTimeUsed((int) seconds);
        }
        submission.setUpdateBy(String.valueOf(studentId));
        submission.setUpdateUser(username);
        submission.setUpdateTime(now);
        submission.setHomeworkSnapshot(toJson(snapshot));
        submissionMapper.updateById(submission);

        // 持久化题目作答详情
        persistAnswerDetails(submission, snapshot, structure, studentId, username, now);

        HomeworkSubmissionResponse response = new HomeworkSubmissionResponse();
        response.setSubmissionId(submission.getSubmissionId());
        response.setAttemptNumber(submission.getAttemptNumber());
        return response;
    }

    /**
     * 创建新的 submission 记录，并返回结构
     *
     * <p>只在"开始作答"阶段调用：生成快照、写入 submission 表，并把作业结构返回前端。</p>
     *
     * <p>注意：</p>
     * <ul>
     *   <li>快照中保存完整作业详情（包含答案），供老师查看</li>
     *   <li>返回给学习端的结构使用清理后的版本（不包含答案），保护安全性</li>
     * </ul>
     */
    private HomeworkSubmissionResponse createNewSubmission(Long homeworkId,
                                                           HomeworkSubmissionRequest request,
                                                           Long studentId,
                                                           String username,
                                                           Date now) {
        //根据作业ID，获取最新作业（完整版本，包含答案）
        HomeworkDetailVO fullDetail = homeworkService.getInfo(homeworkId);
        //构建作业快照（使用完整详情，包含答案，供老师查看）
        HomeworkSnapshot snapshot = buildInitialSnapshot(fullDetail);

        //获取尝试次数（按课程 + 作业 + 目录 + 学生维度区分）
        Integer maxAttempt = submissionMapper.selectMaxAttempt(request.getCourseId(), homeworkId, request.getCatalogId(), studentId);
        int nextAttempt = (maxAttempt == null ? 0 : maxAttempt) + 1;

        AirpEvalSubmission submission = new AirpEvalSubmission();
        submission.setStudentId(studentId);
        submission.setHomeworkId(homeworkId);
        submission.setCourseId(request.getCourseId());
        submission.setCatalogId(request.getCatalogId());
        submission.setAttemptNumber(nextAttempt);
        submission.setStartTime(now);
        submission.setSubmissionStatus(STATUS_IN_PROGRESS);
        submission.setReviewStatus(0);
        submission.setReviewMode(0);
        submission.setGradedQuestionCount(0);
        submission.setTotalQuestionCount(countQuestions(fullDetail));
        submission.setTimeUsed(0);
        submission.setTotalScore(ZERO);
        submission.setObjectiveScore(ZERO);
        submission.setSubjectiveScore(ZERO);
        submission.setHomeworkSnapshot(toJson(snapshot));
        submission.setCreateBy(String.valueOf(studentId));
        submission.setCreateUser(username);
        submission.setCreateTime(now);
        submission.setUpdateBy(String.valueOf(studentId));
        submission.setUpdateUser(username);
        submission.setUpdateTime(now);
        submissionMapper.insert(submission);

        // 创建清理后的副本返回给学习端（不包含答案，保护安全性）
        HomeworkDetailVO studentDetail = removeAnswersFromHomework(fullDetail);

        HomeworkSubmissionResponse response = new HomeworkSubmissionResponse();
        response.setSubmissionId(submission.getSubmissionId());
        response.setAttemptNumber(submission.getAttemptNumber());
        response.setHomeworkStructure(studentDetail);
        return response;
    }

    /**
     * 保证 submission 中存在可用的快照；若快照损坏或为空，则重新构建。
     */
    private HomeworkSnapshot ensureSnapshotLoaded(AirpEvalSubmission submission, Long homeworkId) {
        if (StringUtils.isNotBlank(submission.getHomeworkSnapshot())) {
            try {
                HomeworkSnapshot snapshot = objectMapper.readValue(submission.getHomeworkSnapshot(), HomeworkSnapshot.class);
                if (snapshot.getAnswers() == null) {
                    snapshot.setAnswers(new ArrayList<>());
                }
                if (snapshot.getReview() == null) {
                    snapshot.setReview(new HomeworkSnapshot.ReviewSection());
                }
                return snapshot;
            } catch (Exception e) {
                log.warn("解析homeworkSnapshot失败，submissionId={}，将重新生成", submission.getSubmissionId(), e);
            }
        }
        HomeworkDetailVO detail = homeworkService.getInfo(homeworkId);
        HomeworkSnapshot snapshot = buildInitialSnapshot(detail);
        submission.setHomeworkSnapshot(toJson(snapshot));
        submissionMapper.updateById(submission);
        return snapshot;
    }

    /**
     * 确保快照中包含题面结构（meta）；若缺失则重新查询作业详情。
     */
    private HomeworkDetailVO ensureMeta(HomeworkSnapshot snapshot, Long homeworkId) {
        if (snapshot.getMeta() != null) {
            return snapshot.getMeta();
        }
        HomeworkDetailVO detail = homeworkService.getInfo(homeworkId);
        snapshot.setMeta(detail);
        return detail;
    }

    /**
     * 基于作业详情构建初始快照（meta + 空 answers + 空 review）。
     */
    private HomeworkSnapshot buildInitialSnapshot(HomeworkDetailVO detail) {
        HomeworkSnapshot snapshot = new HomeworkSnapshot();
        HomeworkDetailVO meta = new HomeworkDetailVO();
        if (detail != null) {
            BeanUtils.copyProperties(detail, meta);
            meta.setQuestions(detail.getQuestions());
        }
        snapshot.setMeta(meta);
        snapshot.setAnswers(new ArrayList<>());
        snapshot.setReview(new HomeworkSnapshot.ReviewSection());
        return snapshot;
    }

    /**
     * 合并前端传入的增量答案到快照（按 questionId + parentId 去重）。
     */
    private void mergeAnswers(HomeworkSnapshot snapshot, List<HomeworkAnswerItem> answerItems) {
        if (CollectionUtils.isEmpty(answerItems)) {
            return;
        }
        List<HomeworkAnswerItem> stored = snapshot.getAnswers();
        if (stored == null) {
            stored = new ArrayList<>();
            snapshot.setAnswers(stored);
        }
        Map<String, HomeworkAnswerItem> recordMap = stored.stream()
                .collect(Collectors.toMap(
                        record -> buildAnswerKey(record.getQuestionId(), record.getParentQuestionId()),
                        record -> record,
                        (a, b) -> a,
                        LinkedHashMap::new));

        for (HomeworkAnswerItem item : answerItems) {
            if (item == null || item.getQuestionId() == null) {
                continue;
            }
            String key = buildAnswerKey(item.getQuestionId(), item.getParentQuestionId());
            HomeworkAnswerItem record = recordMap.get(key);
            if (record == null) {
                record = new HomeworkAnswerItem();
                record.setQuestionId(item.getQuestionId());
                record.setParentQuestionId(item.getParentQuestionId());
                stored.add(record);
                recordMap.put(key, record);
            }
            record.setTimeUsed(item.getTimeUsed());
            record.setAnswer(item.getAnswer());
        }
    }

    private String buildAnswerKey(Long questionId, Long parentId) {
        long parent = parentId == null ? 0L : parentId;
        return questionId + ":" + parent;
    }

    /**
     * 仅更新 submission 表中的快照内容（用于非最终提交的保存草稿）。
     */
    private void persistSnapshotOnly(AirpEvalSubmission submission,
                                     HomeworkSnapshot snapshot,
                                     Long studentId,
                                     String username,
                                     Date now) {
        submission.setHomeworkSnapshot(toJson(snapshot));
        submission.setUpdateBy(String.valueOf(studentId));
        submission.setUpdateUser(username);
        submission.setUpdateTime(now);
        submissionMapper.updateById(submission);
    }

    /**
     * 最终提交时，把快照中的最新答案展开成明细写入 airp_eval_answer。
     * 同时统计客观题总分并更新submission记录。
     */
    private void persistAnswerDetails(AirpEvalSubmission submission,
                                      HomeworkSnapshot snapshot,
                                      HomeworkDetailVO structure,
                                      Long studentId,
                                      String username,
                                      Date now) {
        List<HomeworkAnswerItem> records = snapshot.getAnswers();
        if (CollectionUtils.isEmpty(records)) {
            answerMapper.deleteBySubmissionId(submission.getSubmissionId());
            // 重置分数统计
            submission.setTotalScore(ZERO);
            submission.setObjectiveScore(ZERO);
            submission.setSubjectiveScore(ZERO);
            submissionMapper.updateById(submission);
            return;
        }

        Map<Long, HomeworkDetailVO.QuestionDetailVO> questionIndex = buildQuestionIndex(structure);
        List<AirpEvalAnswer> entities = new ArrayList<>();
        BigDecimal objectiveTotal = ZERO;
        BigDecimal subjectiveTotal = ZERO;

        for (HomeworkAnswerItem record : records) {
            if (record.getQuestionId() == null) {
                continue;
            }
            AirpEvalAnswer entity = convertToAnswerEntity(submission, record, questionIndex, studentId, username, now);
            entities.add(entity);

            // 统计客观题和主观题总分
            if (entity.getIsObjective() == 1) {
                objectiveTotal = objectiveTotal.add(entity.getStudentScore());
            } else {
                subjectiveTotal = subjectiveTotal.add(entity.getStudentScore());
            }
        }

        answerMapper.deleteBySubmissionId(submission.getSubmissionId());
        if (!entities.isEmpty()) {
            answerMapper.insertBatch(entities);
        }

        // 更新submission的分数统计
        BigDecimal totalScore = objectiveTotal.add(subjectiveTotal);
        submission.setTotalScore(totalScore);
        submission.setObjectiveScore(objectiveTotal);
        submission.setSubjectiveScore(subjectiveTotal);
        
        // 更新快照中的客观题自动打分信息
        updateSnapshotObjectiveReview(snapshot, entities, objectiveTotal, structure);
        submission.setHomeworkSnapshot(toJson(snapshot));
        
        submissionMapper.updateById(submission);
    }

    /**
     * 将单题作答记录转换为 airp_eval_answer 实体。
     * 如果是客观题，自动进行评分。
     */
    private AirpEvalAnswer convertToAnswerEntity(AirpEvalSubmission submission,
                                                 HomeworkAnswerItem record,
                                                 Map<Long, HomeworkDetailVO.QuestionDetailVO> questionIndex,
                                                 Long studentId,
                                                 String username,
                                                 Date now) {
        AirpEvalAnswer entity = new AirpEvalAnswer();
        entity.setSubmissionId(submission.getSubmissionId());
        entity.setHomeworkId(submission.getHomeworkId());
        entity.setCatalogId(submission.getCatalogId());
        entity.setQuestionId(record.getQuestionId());
        entity.setParentQuestionId(record.getParentQuestionId() == null ? 0L : record.getParentQuestionId());
        HomeworkDetailVO.QuestionDetailVO questionDetail = questionIndex.get(record.getQuestionId());

        BigDecimal questionScore = ZERO;
        boolean isObj = false;
        if (questionDetail != null) {
            entity.setQuestionType(questionDetail.getQuestionType());
            questionScore = Optional.ofNullable(questionDetail.getHomeworkScore()).orElse(ZERO);
            entity.setQuestionScore(questionScore);
            isObj = isObjective(questionDetail.getQuestionType());
            entity.setIsObjective(isObj ? 1 : 0);
        } else {
            entity.setQuestionScore(ZERO);
            entity.setIsObjective(0);
        }

        // 如果是客观题，自动进行评分
        BigDecimal studentScore = ZERO;
        int isCorrect = 0;
        if (isObj && questionDetail != null && record.getAnswer() != null) {
            AutoGradeResult gradeResult = autoGrade(questionDetail, record.getAnswer(), questionScore);
            studentScore = gradeResult.getScore();
            isCorrect = gradeResult.isCorrect() ? 1 : 0;
        }

        entity.setStudentScore(studentScore);
        entity.setIsCorrect(isCorrect);
        entity.setTimeUsed(record.getTimeUsed());
        entity.setStudentAnswer(toJson(record.getAnswer()));
        entity.setQuestionSnapshot(buildQuestionSnapshot(questionDetail, record.getAnswer()));
        entity.setReviewMode(0);
        entity.setReviewStatus(0);
        entity.setCreateBy(String.valueOf(studentId));
        entity.setCreateUser(username);
        entity.setCreateTime(now);
        entity.setUpdateBy(String.valueOf(studentId));
        entity.setUpdateUser(username);
        entity.setUpdateTime(now);
        return entity;
    }

    /**
     * 自动评分结果
     */
    private static class AutoGradeResult {
        private final BigDecimal score;
        private final boolean correct;

        public AutoGradeResult(BigDecimal score, boolean correct) {
            this.score = score;
            this.correct = correct;
        }

        public BigDecimal getScore() {
            return score;
        }

        public boolean isCorrect() {
            return correct;
        }
    }

    /**
     * 客观题自动评分
     *
     * @param questionDetail 题目详情
     * @param studentAnswer  学生答案
     * @param fullScore      题目满分
     * @return 评分结果（得分、是否正确）
     */
    private AutoGradeResult autoGrade(HomeworkDetailVO.QuestionDetailVO questionDetail,
                                      HomeworkAnswerNode studentAnswer,
                                      BigDecimal fullScore) {
        if (questionDetail == null || studentAnswer == null || fullScore == null) {
            return new AutoGradeResult(ZERO, false);
        }

        String questionType = questionDetail.getQuestionType();
        switch (questionType) {
            case "single_choice":
                return gradeSingleChoice(questionDetail, studentAnswer, fullScore);
            case "multiple_choice":
                return gradeMultipleChoice(questionDetail, studentAnswer, fullScore);
            case "judge":
                return gradeTrueFalse(questionDetail, studentAnswer, fullScore);
            case "fill":
                return gradeFill(questionDetail, studentAnswer, fullScore);
            default:
                return new AutoGradeResult(ZERO, false);
        }
    }

    /**
     * 单选题评分
     *
     * 评分规则：
     * 1. 使用作业中设置的分值（fullScore，从airp_homework_question_relation.homework_score获取）
     * 2. 答案完全匹配则得满分，否则0分
     * 3. 正确答案从题目表中获取（airp_question_choice_option.is_correct=1）
     */
    private AutoGradeResult gradeSingleChoice(HomeworkDetailVO.QuestionDetailVO questionDetail,
                                              HomeworkAnswerNode studentAnswer,
                                              BigDecimal fullScore) {
        if (questionDetail.getChoiceData() == null
                || CollectionUtils.isEmpty(questionDetail.getChoiceData().getOptions())
                || studentAnswer.getChoiceData() == null
                || CollectionUtils.isEmpty(studentAnswer.getChoiceData().getOptions())) {
            return new AutoGradeResult(ZERO, false);
        }

        // 找出正确答案的optionKey
        Set<String> correctKeys = questionDetail.getChoiceData().getOptions().stream()
                .filter(opt -> Boolean.TRUE.equals(opt.getIsCorrect()))
                .map(com.airp.model.dto.request.evaluate.QuestionCreateRequest.ChoiceData.OptionItem::getOptionKey)
                .collect(Collectors.toSet());

        // 找出学生选择的optionKey
        Set<String> selectedKeys = studentAnswer.getChoiceData().getOptions().stream()
                .filter(opt -> Boolean.TRUE.equals(opt.getValue()))
                .map(HomeworkAnswerNode.ChoiceOptionValue::getOptionKey)
                .collect(Collectors.toSet());

        // 单选题：答案完全匹配则得满分
        boolean isCorrect = correctKeys.equals(selectedKeys);
        BigDecimal score = isCorrect ? fullScore : ZERO;
        return new AutoGradeResult(score, isCorrect);
    }

    /**
     * 多选题评分
     *
     * 评分规则：
     * 1. 使用作业中设置的分值（fullScore，从airp_homework_question_relation.homework_score获取）
     * 2. 评分规则从题目表获取（airp_question_choice_scoring）
     *    - scoringMode=0：漏选不得分
     *    - scoringMode=1：漏选按比例得分（根据partialCreditPercentage）
     * 3. 选了错误选项得0分
     * 4. 完全正确得满分
     * 5. 部分正确（漏选）根据评分规则计算
     * 6. 正确答案从题目表中获取（airp_question_choice_option.is_correct=1）
     */
    private AutoGradeResult gradeMultipleChoice(HomeworkDetailVO.QuestionDetailVO questionDetail,
                                                HomeworkAnswerNode studentAnswer,
                                                BigDecimal fullScore) {
        if (questionDetail.getChoiceData() == null
                || CollectionUtils.isEmpty(questionDetail.getChoiceData().getOptions())
                || studentAnswer.getChoiceData() == null
                || CollectionUtils.isEmpty(studentAnswer.getChoiceData().getOptions())) {
            return new AutoGradeResult(ZERO, false);
        }

        // 找出正确答案的optionKey
        Set<String> correctKeys = questionDetail.getChoiceData().getOptions().stream()
                .filter(opt -> Boolean.TRUE.equals(opt.getIsCorrect()))
                .map(com.airp.model.dto.request.evaluate.QuestionCreateRequest.ChoiceData.OptionItem::getOptionKey)
                .collect(Collectors.toSet());

        // 找出学生选择的optionKey
        Set<String> selectedKeys = studentAnswer.getChoiceData().getOptions().stream()
                .filter(opt -> Boolean.TRUE.equals(opt.getValue()))
                .map(HomeworkAnswerNode.ChoiceOptionValue::getOptionKey)
                .collect(Collectors.toSet());

        // 检查是否有错误选项（选了不该选的）
        boolean hasWrongChoice = selectedKeys.stream().anyMatch(key -> !correctKeys.contains(key));

        // 获取评分规则
        QuestionCreateRequest.ChoiceData.ChoiceScoring scoring = questionDetail.getChoiceData().getChoiceScoring();
        Integer scoringMode = scoring != null ? scoring.getScoringMode() : null;
        // scoringMode: 0=漏选不得分, 1=漏选按比例得分

        if (hasWrongChoice) {
            // 选了错误选项，得0分
            return new AutoGradeResult(ZERO, false);
        }

        if (correctKeys.equals(selectedKeys)) {
            // 完全正确
            return new AutoGradeResult(fullScore, true);
        }

        // 部分正确（漏选）
        if (scoringMode != null && scoringMode == 1) {
            // 按比例得分
            Integer partialPercent = scoring.getPartialCreditPercentage();
            if (partialPercent != null && partialPercent > 0) {
                BigDecimal ratio = BigDecimal.valueOf(selectedKeys.size())
                        .divide(BigDecimal.valueOf(correctKeys.size()), 4, RoundingMode.HALF_UP);
                BigDecimal partialRatio = BigDecimal.valueOf(partialPercent).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                BigDecimal score = fullScore.multiply(ratio).multiply(partialRatio).setScale(2, RoundingMode.HALF_UP);
                return new AutoGradeResult(score, false);
            }
        }
        // 漏选不得分
        return new AutoGradeResult(ZERO, false);
    }

    /**
     * 判断题评分
     *
     * 评分规则：
     * 1. 使用作业中设置的分值（fullScore，从airp_homework_question_relation.homework_score获取）
     * 2. 答案匹配则得满分，否则0分
     * 3. 正确答案从题目表中获取（airp_question_true_false.is_correct）
     */
    private AutoGradeResult gradeTrueFalse(HomeworkDetailVO.QuestionDetailVO questionDetail,
                                           HomeworkAnswerNode studentAnswer,
                                           BigDecimal fullScore) {
        if (questionDetail.getTrueFalseData() == null
                || studentAnswer.getTrueFalseData() == null) {
            return new AutoGradeResult(ZERO, false);
        }

        Boolean correctAnswer = questionDetail.getTrueFalseData().getIsCorrect();
        Boolean studentAnswerValue = studentAnswer.getTrueFalseData().getValue();

        boolean isCorrect = Objects.equals(correctAnswer, studentAnswerValue);
        BigDecimal score = isCorrect ? fullScore : ZERO;
        return new AutoGradeResult(score, isCorrect);
    }

    /**
     * 填空题评分
     *
     * 评分规则：
     * 1. 优先使用作业中设置的空位分值（homeworkScore），如果没有则使用题目原始分值（blankScore）
     * 2. 考虑参考答案的得分百分比（creditPercentage）
     * 3. 遵循填空题匹配设置（忽略大小写、忽略符号等）
     */
    private AutoGradeResult gradeFill(HomeworkDetailVO.QuestionDetailVO questionDetail,
                                      HomeworkAnswerNode studentAnswer,
                                      BigDecimal fullScore) {
        if (questionDetail.getFillData() == null
                || CollectionUtils.isEmpty(questionDetail.getFillData().getFillBlanks())
                || studentAnswer.getFillData() == null
                || CollectionUtils.isEmpty(studentAnswer.getFillData().getFillBlanks())) {
            return new AutoGradeResult(ZERO, false);
        }

        // 使用作业中题目的分值（从airp_homework_question_relation.homework_score获取）
        BigDecimal homeworkQuestionScore = questionDetail.getHomeworkScore() != null
                ? questionDetail.getHomeworkScore()
                : (questionDetail.getTotalScore() != null ? questionDetail.getTotalScore() : fullScore);

        BigDecimal totalScore = ZERO;
        int correctCount = 0;
        int totalCount = questionDetail.getFillData().getFillBlanks().size();

        // 获取填空题匹配设置（从airp_question_fill_setting获取）
        QuestionCreateRequest.FillData.FillSettings settings = questionDetail.getFillData().getFillSettings();

        // 建立学生答案映射
        Map<Long, String> studentAnswerMap = studentAnswer.getFillData().getFillBlanks().stream()
                .collect(Collectors.toMap(
                        HomeworkAnswerNode.FillBlankValue::getBlankId,
                        HomeworkAnswerNode.FillBlankValue::getValue,
                        (a, b) -> a
                ));

        // 计算题目原始总分（所有空位分值之和）
        BigDecimal questionOriginalTotalScore = questionDetail.getFillData().getFillBlanks().stream()
                .map(blank -> blank.getBlankScore() != null ? blank.getBlankScore() : ZERO)
                .reduce(ZERO, BigDecimal::add);

        // 计算作业中空位总分（所有空位作业分值之和，如果为空则使用原始分值）
        BigDecimal homeworkBlankTotalScore = ZERO;
        boolean hasHomeworkScore = false;
        for (QuestionCreateRequest.FillData.FillBlankItem blank : questionDetail.getFillData().getFillBlanks()) {
            BigDecimal blankScore = blank.getHomeworkScore() != null ? blank.getHomeworkScore() : blank.getBlankScore();
            if (blank.getHomeworkScore() != null) {
                hasHomeworkScore = true;
            }
            homeworkBlankTotalScore = homeworkBlankTotalScore.add(blankScore != null ? blankScore : ZERO);
        }

        // 逐个空位评分
        for (QuestionCreateRequest.FillData.FillBlankItem blank : questionDetail.getFillData().getFillBlanks()) {
            Long blankId = blank.getBlankId();
            String studentValue = studentAnswerMap.get(blankId);

            // 优先使用作业中设置的空位分值（从airp_homework_question_sub_relation.homework_score获取）
            // 如果没有则使用题目原始分值（从airp_question_fill_blank.blank_score获取）
            BigDecimal blankScore = blank.getHomeworkScore() != null ? blank.getHomeworkScore() : blank.getBlankScore();
            if (blankScore == null) {
                blankScore = ZERO;
            }

            if (studentValue == null || studentValue.trim().isEmpty()) {
                // 未作答，该空位得0分
                continue;
            }

            // 检查是否匹配参考答案（从airp_question_fill_blank_answer获取）
            boolean isBlankCorrect = false;
            if (!CollectionUtils.isEmpty(blank.getAnswers())) {
                for (QuestionCreateRequest.FillData.FillBlankItem.AnswerItem refAnswer : blank.getAnswers()) {
                    if (matchesFillAnswer(studentValue, refAnswer.getReferenceAnswer(), settings)) {
                        isBlankCorrect = true;
                        // 计算该空位得分（考虑得分百分比creditPercentage）
                        Integer creditPercent = refAnswer.getCreditPercentage();
                        if (creditPercent != null && creditPercent > 0 && creditPercent <= 100) {
                            BigDecimal creditRatio = BigDecimal.valueOf(creditPercent)
                                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                            BigDecimal blankFinalScore = blankScore.multiply(creditRatio)
                                    .setScale(2, RoundingMode.HALF_UP);
                            totalScore = totalScore.add(blankFinalScore);
                        } else {
                            // 默认100%
                            totalScore = totalScore.add(blankScore);
                        }
                        break;
                    }
                }
            }

            if (isBlankCorrect) {
                correctCount++;
            }
        }

        // 如果作业中设置了题目的分值，且与空位累加分值不同，需要按比例换算
        // 例如：题目原始总分10分（空位1: 5分，空位2: 5分），作业中设置为20分
        // 那么如果学生得了5分（空位1正确），应该换算为10分（20 * 5/10）
        if (hasHomeworkScore && homeworkBlankTotalScore.compareTo(ZERO) > 0
                && homeworkQuestionScore.compareTo(homeworkBlankTotalScore) != 0) {
            // 按作业题目分值比例换算
            BigDecimal ratio = homeworkQuestionScore.divide(homeworkBlankTotalScore, 4, RoundingMode.HALF_UP);
            totalScore = totalScore.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
        } else if (!hasHomeworkScore && questionOriginalTotalScore.compareTo(ZERO) > 0
                && homeworkQuestionScore.compareTo(questionOriginalTotalScore) != 0) {
            // 如果使用题目原始分值，也需要按比例换算
            BigDecimal ratio = homeworkQuestionScore.divide(questionOriginalTotalScore, 4, RoundingMode.HALF_UP);
            totalScore = totalScore.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
        }

        // 确保总分不超过作业题目分值
        if (totalScore.compareTo(homeworkQuestionScore) > 0) {
            totalScore = homeworkQuestionScore;
        }

        boolean isAllCorrect = correctCount == totalCount && totalScore.compareTo(homeworkQuestionScore) >= 0;
        return new AutoGradeResult(totalScore, isAllCorrect);
    }

    /**
     * 判断填空题答案是否匹配
     */
    private boolean matchesFillAnswer(String studentAnswer, String referenceAnswer, QuestionCreateRequest.FillData.FillSettings settings) {
        if (studentAnswer == null || referenceAnswer == null) {
            return false;
        }

        String student = studentAnswer.trim();
        String reference = referenceAnswer.trim();

        if (settings != null) {
            // 忽略大小写
            if (Boolean.TRUE.equals(settings.getCaseInsensitive())) {
                student = student.toLowerCase();
                reference = reference.toLowerCase();
            }

            // 忽略符号（简单处理，移除常见符号）
            if (Boolean.TRUE.equals(settings.getIgnoreSymbol())) {
                student = student.replaceAll("[\\p{Punct}\\s]+", "");
                reference = reference.replaceAll("[\\p{Punct}\\s]+", "");
            }
        }

        return student.equals(reference);
    }

    /**
     * 判断题型是否为客观题（自动判分）。
     */
    private boolean isObjective(String questionType) {
        if (questionType == null) {
            return false;
        }
        switch (questionType) {
            case "single_choice":
            case "multiple_choice":
            case "judge":
            case "fill":
                return true;
            default:
                return false;
        }
    }

    /**
     * 构建单题快照（题面 meta + 学生答案）。
     * 使用snapshotMapper序列化以忽略null值。
     */
    private String buildQuestionSnapshot(HomeworkDetailVO.QuestionDetailVO detail,
                                         HomeworkAnswerNode answer) {
        Map<String, Object> payload = new HashMap<>(3);
        payload.put("meta", detail);
        payload.put("answer", answer);
        // review字段暂不使用，不放入map，避免存储null值
        // payload.put("review", null);

        // 使用snapshotMapper序列化以忽略null值
        if (payload == null) {
            return null;
        }
        try {
            ObjectMapper mapper = snapshotMapper != null ? snapshotMapper : objectMapper;
            return mapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "序列化题目快照失败：" + e.getMessage());
        }
    }

    /**
     * 将作业详情展开为 {questionId -> QuestionDetailVO} 的索引，便于快速匹配题型/分值。
     */
    private Map<Long, HomeworkDetailVO.QuestionDetailVO> buildQuestionIndex(HomeworkDetailVO detail) {
        Map<Long, HomeworkDetailVO.QuestionDetailVO> index = new HashMap<>();
        if (detail == null || CollectionUtils.isEmpty(detail.getQuestions())) {
            return index;
        }
        for (HomeworkDetailVO.QuestionDetailVO question : detail.getQuestions()) {
            collectQuestion(question, index);
        }
        return index;
    }

    private void collectQuestion(HomeworkDetailVO.QuestionDetailVO question,
                                 Map<Long, HomeworkDetailVO.QuestionDetailVO> index) {
        if (question == null || question.getQuestionId() == null) {
            return;
        }
        index.put(question.getQuestionId(), question);
        if (question.getMaterialData() != null
                && !CollectionUtils.isEmpty(question.getMaterialData().getSubQuestions())) {
            for (HomeworkDetailVO.QuestionDetailVO sub : question.getMaterialData().getSubQuestions()) {
                collectQuestion(sub, index);
            }
        }
    }

    /**
     * 统计作业题目数量（含顶层题目个数）。
     */
    private int countQuestions(HomeworkDetailVO detail) {
        if (detail == null || CollectionUtils.isEmpty(detail.getQuestions())) {
            return 0;
        }
        return detail.getQuestions().size();
    }

    /**
     * JSON 序列化工具，统一抛出业务异常。
     * 快照序列化时使用snapshotMapper（忽略null值），其他情况使用objectMapper。
     */
    private String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            // 快照序列化时忽略null值
            ObjectMapper mapper = (obj instanceof HomeworkSnapshot || obj instanceof Map)
                    ? (snapshotMapper != null ? snapshotMapper : objectMapper)
                    : objectMapper;
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "序列化快照失败：" + e.getMessage());
        }
    }

    /**
     * 获取学生提交详情
     */
    public HomeworkSubmissionDetailVO getSubmissionDetail(Long submissionId) {
        AirpEvalSubmission submission = submissionMapper.selectById(submissionId);
        if (submission == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "提交记录不存在");
        }
        HomeworkSnapshot snapshot = ensureSnapshotLoaded(submission, submission.getHomeworkId());
        HomeworkDetailVO meta = ensureMeta(snapshot, submission.getHomeworkId());

        // 查询学生信息获取学生姓名
        String studentName = null;
        if (submission.getStudentId() != null) {
            AirpOrgStudent student = orgStudentMapper.selectByUserId(String.valueOf(submission.getStudentId()));
            if (student != null) {
                studentName = student.getName();
            }
        }

        HomeworkSubmissionDetailVO detailVO = new HomeworkSubmissionDetailVO();
        HomeworkSubmissionDetailVO.SubmissionInfo info = new HomeworkSubmissionDetailVO.SubmissionInfo();
        info.setSubmissionId(submission.getSubmissionId());
        info.setHomeworkId(submission.getHomeworkId());
        info.setHomeworkTitle(meta != null ? meta.getHomeworkTitle() : null);
        info.setCourseId(submission.getCourseId());
        info.setCatalogId(submission.getCatalogId());
        info.setStudentId(submission.getStudentId());
        info.setStudentName(studentName);
        info.setAttemptNumber(submission.getAttemptNumber());
        info.setSubmissionStatus(submission.getSubmissionStatus());
        info.setReviewStatus(submission.getReviewStatus());
        info.setStartTime(submission.getStartTime());
        info.setSubmitTime(submission.getSubmitTime());
        info.setTimeUsed(submission.getTimeUsed());
        info.setTotalScore(submission.getTotalScore());
        info.setObjectiveScore(submission.getObjectiveScore());
        info.setSubjectiveScore(submission.getSubjectiveScore());

        detailVO.setSubmission(info);
        detailVO.setHomeworkSnapshot(snapshot);
        return detailVO;
    }

    /**
     * 清理作业详情中的答案信息，用于返回给学习端
     *
     * <p>此方法会深拷贝作业详情并移除所有答案相关信息，包括：</p>
     * <ul>
     *   <li>选择题选项的 isCorrect 标识</li>
     *   <li>判断题的 isCorrect 标识</li>
     *   <li>填空题的参考答案列表</li>
     *   <li>问答题的参考答案</li>
     *   <li>题目的解析内容</li>
     *   <li>材料题的子题目答案（递归处理）</li>
     * </ul>
     *
     * @param homeworkDetail 原始作业详情（包含答案）
     * @return 清理后的作业详情（不包含答案）
     */
    private HomeworkDetailVO removeAnswersFromHomework(HomeworkDetailVO homeworkDetail) {
        if (homeworkDetail == null) {
            return null;
        }

        // 深拷贝作业详情
        HomeworkDetailVO cleaned = new HomeworkDetailVO();
        cleaned.setHomeworkId(homeworkDetail.getHomeworkId());
        cleaned.setHomeworkTitle(homeworkDetail.getHomeworkTitle());
        cleaned.setHomeworkContent(homeworkDetail.getHomeworkContent());
        cleaned.setTotalScore(homeworkDetail.getTotalScore());

        // 清理题目列表
        if (homeworkDetail.getQuestions() != null) {
            List<HomeworkDetailVO.QuestionDetailVO> cleanedQuestions = new ArrayList<>();
            for (HomeworkDetailVO.QuestionDetailVO question : homeworkDetail.getQuestions()) {
                HomeworkDetailVO.QuestionDetailVO cleanedQuestion = removeAnswersFromQuestion(question);
                if (cleanedQuestion != null) {
                    cleanedQuestions.add(cleanedQuestion);
                }
            }
            cleaned.setQuestions(cleanedQuestions);
        }

        return cleaned;
    }

    /**
     * 清理单个题目中的答案信息
     *
     * @param question 原始题目详情（包含答案）
     * @return 清理后的题目详情（不包含答案）
     */
    private HomeworkDetailVO.QuestionDetailVO removeAnswersFromQuestion(HomeworkDetailVO.QuestionDetailVO question) {
        if (question == null) {
            return null;
        }

        // 深拷贝题目详情
        HomeworkDetailVO.QuestionDetailVO cleaned = new HomeworkDetailVO.QuestionDetailVO();
        cleaned.setQuestionId(question.getQuestionId());
        cleaned.setQuestionTitle(question.getQuestionTitle());
        cleaned.setQuestionContent(question.getQuestionContent());
        cleaned.setQuestionType(question.getQuestionType());
        cleaned.setDifficulty(question.getDifficulty());
        cleaned.setTotalScore(question.getTotalScore());
        cleaned.setHomeworkOrder(question.getHomeworkOrder());
        cleaned.setHomeworkScore(question.getHomeworkScore());
        cleaned.setIsRequired(question.getIsRequired());
        cleaned.setBlankSubs(question.getBlankSubs()); // 填空题空位配置可以保留

        // 清理解析内容
        cleaned.setAnalysisContent(null);

        // 根据题型清理答案信息
        String questionType = question.getQuestionType();
        if (questionType == null) {
            return cleaned;
        }

        switch (questionType) {
            case "single_choice":
            case "multiple_choice":
                // 选择题：保留选项内容，移除 isCorrect 标识
                if (question.getChoiceData() != null) {
                    QuestionCreateRequest.ChoiceData cleanedChoiceData = new QuestionCreateRequest.ChoiceData();
                    cleanedChoiceData.setChoiceScoring(question.getChoiceData().getChoiceScoring()); // 评分设置可以保留

                    if (question.getChoiceData().getOptions() != null) {
                        List<QuestionCreateRequest.ChoiceData.OptionItem> cleanedOptions = new ArrayList<>();
                        for (QuestionCreateRequest.ChoiceData.OptionItem option : question.getChoiceData().getOptions()) {
                            QuestionCreateRequest.ChoiceData.OptionItem cleanedOption = new QuestionCreateRequest.ChoiceData.OptionItem();
                            cleanedOption.setOptionKey(option.getOptionKey());
                            cleanedOption.setOptionContent(option.getOptionContent());
                            cleanedOption.setSortOrder(option.getSortOrder());
                            cleanedOption.setIsCorrect(null); // 移除正确答案标识
                            cleanedOptions.add(cleanedOption);
                        }
                        cleanedChoiceData.setOptions(cleanedOptions);
                    }
                    cleaned.setChoiceData(cleanedChoiceData);
                }
                break;

            case "judge":
                // 判断题：移除 isCorrect 标识
                cleaned.setTrueFalseData(null); // 完全移除判断题答案数据
                break;

            case "fill":
                // 填空题：保留空位结构，移除参考答案列表
                if (question.getFillData() != null) {
                    QuestionCreateRequest.FillData cleanedFillData = new QuestionCreateRequest.FillData();
                    cleanedFillData.setFillSettings(question.getFillData().getFillSettings()); // 评分设置可以保留

                    if (question.getFillData().getFillBlanks() != null) {
                        List<QuestionCreateRequest.FillData.FillBlankItem> cleanedBlanks = new ArrayList<>();
                        for (QuestionCreateRequest.FillData.FillBlankItem blank : question.getFillData().getFillBlanks()) {
                            QuestionCreateRequest.FillData.FillBlankItem cleanedBlank = new QuestionCreateRequest.FillData.FillBlankItem();
                            cleanedBlank.setBlankId(blank.getBlankId());
                            cleanedBlank.setBlankName(blank.getBlankName());
                            cleanedBlank.setBlankScore(blank.getBlankScore());
                            cleanedBlank.setScoringMode(blank.getScoringMode());
                            cleanedBlank.setSortOrder(blank.getSortOrder());
                            cleanedBlank.setHomeworkOrder(blank.getHomeworkOrder());
                            cleanedBlank.setHomeworkScore(blank.getHomeworkScore());
                            cleanedBlank.setAnswers(null); // 移除参考答案列表
                            cleanedBlanks.add(cleanedBlank);
                        }
                        cleanedFillData.setFillBlanks(cleanedBlanks);
                    }
                    cleaned.setFillData(cleanedFillData);
                }
                break;

            case "essay":
                // 问答题：移除参考答案，保留评分标准
                if (question.getEssayData() != null) {
                    QuestionCreateRequest.EssayData cleanedEssayData = new QuestionCreateRequest.EssayData();
                    cleanedEssayData.setReferenceAnswer(null); // 移除参考答案
                    cleanedEssayData.setGradingStandards(question.getEssayData().getGradingStandards()); // 评分标准可以保留
                    cleaned.setEssayData(cleanedEssayData);
                }
                break;

            case "material":
                // 材料题：递归清理子题目的答案
                if (question.getMaterialData() != null && question.getMaterialData().getSubQuestions() != null) {
                    HomeworkDetailVO.QuestionDetailVO.MaterialDetailData cleanedMaterialData =
                            new HomeworkDetailVO.QuestionDetailVO.MaterialDetailData();
                    List<HomeworkDetailVO.QuestionDetailVO> cleanedSubQuestions = new ArrayList<>();
                    for (HomeworkDetailVO.QuestionDetailVO subQuestion : question.getMaterialData().getSubQuestions()) {
                        HomeworkDetailVO.QuestionDetailVO cleanedSubQuestion = removeAnswersFromQuestion(subQuestion);
                        if (cleanedSubQuestion != null) {
                            cleanedSubQuestions.add(cleanedSubQuestion);
                        }
                    }
                    cleanedMaterialData.setSubQuestions(cleanedSubQuestions);
                    cleaned.setMaterialData(cleanedMaterialData);
                }
                break;
        }

        return cleaned;
    }

    /**
     * 按学生批阅（整份作业）
     *
     * <p>对单个学生的一次提交进行批阅，更新答案表的得分、评语等信息，并更新提交表的总分和批阅状态。</p>
     *
     * @param submissionId 提交ID
     * @param request 批阅请求
     * @return 批阅响应
     */
    @Transactional(rollbackFor = Exception.class)
    public SubmissionReviewResponseVO reviewSubmission(Long submissionId,
                                                       com.airp.model.dto.request.evaluate.SubmissionReviewRequest request) {
        // 查询提交记录
        AirpEvalSubmission submission = submissionMapper.selectById(submissionId);
        if (submission == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "提交记录不存在");
        }

        // 查询该提交的所有答案记录
        List<AirpEvalAnswer> allAnswers = answerMapper.selectBySubmissionId(submissionId);
        if (CollectionUtils.isEmpty(allAnswers)) {
            throw new BusinessException(ResponseCode.PARAM_ERROR, "该提交没有答案记录，无法批阅");
        }

        // 构建答案索引：key为 questionId_parentQuestionId 的组合
        Map<String, AirpEvalAnswer> answerIndex = new HashMap<>();
        for (AirpEvalAnswer answer : allAnswers) {
            String key = buildAnswerKey(answer.getQuestionId(), answer.getParentQuestionId());
            answerIndex.put(key, answer);
        }

        Long reviewerId = SecurityUtils.getUserId();
        String reviewerName = SecurityUtils.getUsername();
        Date now = new Date();
        int updatedCount = 0;
        BigDecimal objectiveTotal = ZERO;
        BigDecimal subjectiveTotal = ZERO;

        // 处理批阅请求中的每个题目
        if (request.getQuestions() != null) {
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem item : request.getQuestions()) {
                // 如果该题及其子项都没有任何得分，则完全忽略本题（不落库、不计入总分、不算已批阅）
                if (!hasAnyScore(item)) {
                    continue;
                }
                updatedCount += processQuestionReview(item, answerIndex, reviewerId, reviewerName, now);
            }
        }

        // 重新统计总分
        for (AirpEvalAnswer answer : allAnswers) {
            if (answer.getStudentScore() != null) {
                if (answer.getIsObjective() != null && answer.getIsObjective() == 1) {
                    objectiveTotal = objectiveTotal.add(answer.getStudentScore());
                } else {
                    subjectiveTotal = subjectiveTotal.add(answer.getStudentScore());
                }
            }
        }

        // 更新提交记录的批阅信息
        BigDecimal totalScore = objectiveTotal.add(subjectiveTotal);
        submission.setTotalScore(totalScore);
        submission.setObjectiveScore(objectiveTotal);
        submission.setSubjectiveScore(subjectiveTotal);
        submission.setTeacherComment(request.getReviewComment());
        submission.setReviewStatus(2); // 已完成
        submission.setReviewTime(now);
        submission.setReviewBy(String.valueOf(reviewerId));
        submission.setReviewUser(reviewerName);
        submission.setUpdateBy(String.valueOf(reviewerId));
        submission.setUpdateUser(reviewerName);
        submission.setUpdateTime(now);

        // 加载或创建快照，并将批阅信息写入快照的review部分
        HomeworkSnapshot snapshot = ensureSnapshotLoaded(submission, submission.getHomeworkId());
        updateSnapshotReview(snapshot, request, allAnswers, objectiveTotal, subjectiveTotal, totalScore);
        submission.setHomeworkSnapshot(toJson(snapshot));

        submissionMapper.updateById(submission);

        // 构建响应
        SubmissionReviewResponseVO response = new SubmissionReviewResponseVO();
        response.setUpdatedQuestions(updatedCount);
        SubmissionReviewResponseVO.SubmissionInfo info = new SubmissionReviewResponseVO.SubmissionInfo();
        info.setSubmissionId(submission.getSubmissionId());
        info.setReviewStatus(submission.getReviewStatus());
        info.setReviewTime(submission.getReviewTime());
        info.setTotalScore(submission.getTotalScore());
        info.setObjectiveScore(submission.getObjectiveScore());
        info.setSubjectiveScore(submission.getSubjectiveScore());
        response.setSubmission(info);

        return response;
    }

    /**
     * 处理单个题目的批阅（支持嵌套结构）
     */
    private int processQuestionReview(com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem item,
                                      Map<String, AirpEvalAnswer> answerIndex,
                                      Long reviewerId,
                                      String reviewerName,
                                      Date now) {
        int updatedCount = 0;

        // 查找对应的答案记录（parentQuestionId为0表示是主题目）
        String key = buildAnswerKey(item.getQuestionId(), 0L);
        AirpEvalAnswer answer = answerIndex.get(key);

        if (answer != null && item.getReviewScore() != null) {
            // 仅在本题有得分时才更新主题目答案；得分为 null 时视为未批阅本题
            answer.setStudentScore(item.getReviewScore());
            answer.setTeacherComment(item.getReviewComment());
            if (item.getIsCorrect() != null) {
                answer.setIsCorrect(item.getIsCorrect() ? 1 : 0);
            }
            answer.setReviewStatus(2); // 已完成
            answer.setReviewTime(now);
            answer.setReviewBy(String.valueOf(reviewerId));
            answer.setReviewUser(reviewerName);
            answer.setUpdateBy(String.valueOf(reviewerId));
            answer.setUpdateUser(reviewerName);
            answer.setUpdateTime(now);
            answerMapper.updateById(answer);
            updatedCount++;
        }

        // 处理子题目（材料题）
        if (item.getSubs() != null && !item.getSubs().isEmpty()) {
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem subItem : item.getSubs()) {
                String subKey = buildAnswerKey(subItem.getQuestionId(), item.getQuestionId());
                AirpEvalAnswer subAnswer = answerIndex.get(subKey);
                if (subAnswer != null && subItem.getReviewScore() != null) {
                    subAnswer.setStudentScore(subItem.getReviewScore());
                    subAnswer.setTeacherComment(subItem.getReviewComment());
                    if (subItem.getIsCorrect() != null) {
                        subAnswer.setIsCorrect(subItem.getIsCorrect() ? 1 : 0);
                    }
                    subAnswer.setReviewStatus(2);
                    subAnswer.setReviewTime(now);
                    subAnswer.setReviewBy(String.valueOf(reviewerId));
                    subAnswer.setReviewUser(reviewerName);
                    subAnswer.setUpdateBy(String.valueOf(reviewerId));
                    subAnswer.setUpdateUser(reviewerName);
                    subAnswer.setUpdateTime(now);
                    answerMapper.updateById(subAnswer);
                    updatedCount++;
                }

                // 递归处理更深层的嵌套
                updatedCount += processQuestionReview(subItem, answerIndex, reviewerId, reviewerName, now);
            }
        }

        // 处理填空题空位（blankSubs）
        if (item.getBlankSubs() != null && !item.getBlankSubs().isEmpty()) {
            // 填空题空位的批阅信息通常存储在父题目的答案记录中，这里可以根据实际需求调整
            // 如果需要单独存储空位得分，需要额外的表结构支持
            // 当前实现中，空白子项的得分和评语可以在父题目的teacherComment中以JSON格式存储
        }

        return updatedCount;
    }

    /**
     * 更新快照中的批阅信息
     *
     * <p>将批阅请求中的批阅信息写入到快照的review部分，包括summary和questions。</p>
     *
     * @param snapshot 作业快照
     * @param request 批阅请求
     * @param allAnswers 所有答案记录（用于统计已批阅题目数量）
     * @param objectiveTotal 客观题总分
     * @param subjectiveTotal 主观题总分
     * @param totalScore 总得分
     */
    private void updateSnapshotReview(HomeworkSnapshot snapshot,
                                      com.airp.model.dto.request.evaluate.SubmissionReviewRequest request,
                                      List<AirpEvalAnswer> allAnswers,
                                      BigDecimal objectiveTotal,
                                      BigDecimal subjectiveTotal,
                                      BigDecimal totalScore) {
        if (snapshot.getReview() == null) {
            snapshot.setReview(new HomeworkSnapshot.ReviewSection());
        }

        HomeworkSnapshot.ReviewSection reviewSection = snapshot.getReview();

        // 更新summary
        HomeworkSnapshot.ReviewSummary summary = reviewSection.getSummary();
        if (summary == null) {
            summary = new HomeworkSnapshot.ReviewSummary();
            reviewSection.setSummary(summary);
        }

        // 统计已批阅的主题目数量（不包括材料题的子题）
        int gradedCount = 0;
        if (request.getQuestions() != null) {
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem item : request.getQuestions()) {
                if (hasAnyScore(item)) {
                    gradedCount++;
                }
            }
        }

        summary.setGradedQuestionCount(gradedCount);
        summary.setObjectiveScore(objectiveTotal);
        summary.setSubjectiveScore(subjectiveTotal);
        summary.setReviewScore(totalScore);
        summary.setReviewComment(request.getReviewComment());

        // 更新questions批阅信息
        List<HomeworkSnapshot.ReviewQuestion> reviewQuestions = new ArrayList<>();
        if (request.getQuestions() != null) {
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem item : request.getQuestions()) {
                // 仅将包含有效得分的题目（或子项）写入快照
                if (hasAnyScore(item)) {
                    HomeworkSnapshot.ReviewQuestion reviewQuestion = convertToReviewQuestion(item);
                    reviewQuestions.add(reviewQuestion);
                }
            }
        }
        reviewSection.setQuestions(reviewQuestions);
    }

    /**
     * 将批阅请求中的QuestionReviewItem转换为快照中的ReviewQuestion
     */
    private HomeworkSnapshot.ReviewQuestion convertToReviewQuestion(
            com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem item) {
        HomeworkSnapshot.ReviewQuestion reviewQuestion = new HomeworkSnapshot.ReviewQuestion();
        reviewQuestion.setQuestionId(item.getQuestionId());
        reviewQuestion.setSubId(item.getSubId());
        reviewQuestion.setReviewScore(item.getReviewScore());
        reviewQuestion.setReviewComment(item.getReviewComment());
        reviewQuestion.setIsCorrect(item.getIsCorrect());
        reviewQuestion.setReviewSource(item.getReviewSource() != null ? item.getReviewSource() : 1);

        // 处理子题目（材料题）
        if (item.getSubs() != null && !item.getSubs().isEmpty()) {
            List<HomeworkSnapshot.ReviewQuestion> subReviewQuestions = new ArrayList<>();
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem subItem : item.getSubs()) {
                HomeworkSnapshot.ReviewQuestion subReviewQuestion = convertToReviewQuestion(subItem);
                subReviewQuestions.add(subReviewQuestion);
            }
            reviewQuestion.setSubs(subReviewQuestions);
        }

        // 处理填空题空位（blankSubs）
        if (item.getBlankSubs() != null && !item.getBlankSubs().isEmpty()) {
            List<HomeworkSnapshot.ReviewQuestion> blankSubReviewQuestions = new ArrayList<>();
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.BlankSubReviewItem blankSubItem : item.getBlankSubs()) {
                // 仅记录有得分的空位，得分为null的空位视为未批阅，忽略
                if (blankSubItem.getReviewScore() != null) {
                    HomeworkSnapshot.ReviewQuestion blankSubReviewQuestion = new HomeworkSnapshot.ReviewQuestion();
                    blankSubReviewQuestion.setSubId(blankSubItem.getSubId());
                    blankSubReviewQuestion.setReviewScore(blankSubItem.getReviewScore());
                    blankSubReviewQuestion.setReviewComment(blankSubItem.getReviewComment());
                    blankSubReviewQuestion.setReviewSource(blankSubItem.getReviewSource() != null ? blankSubItem.getReviewSource() : 1);
                    blankSubReviewQuestions.add(blankSubReviewQuestion);
                }
            }
            reviewQuestion.setBlankSubs(blankSubReviewQuestions);
        }

        return reviewQuestion;
    }

    /**
     * 更新快照中的客观题自动打分信息
     * 
     * <p>在作业提交时，将客观题的自动打分结果写入快照的review部分，以便后续查看批阅时能看到自动打分情况。</p>
     *
     * @param snapshot 作业快照
     * @param entities 答案实体列表（包含自动打分结果）
     * @param objectiveTotal 客观题总分
     * @param structure 作业结构（用于获取题目信息）
     */
    private void updateSnapshotObjectiveReview(HomeworkSnapshot snapshot,
                                               List<AirpEvalAnswer> entities,
                                               BigDecimal objectiveTotal,
                                               HomeworkDetailVO structure) {
        if (snapshot.getReview() == null) {
            snapshot.setReview(new HomeworkSnapshot.ReviewSection());
        }

        HomeworkSnapshot.ReviewSection reviewSection = snapshot.getReview();

        // 更新summary中的客观题分数
        HomeworkSnapshot.ReviewSummary summary = reviewSection.getSummary();
        if (summary == null) {
            summary = new HomeworkSnapshot.ReviewSummary();
            reviewSection.setSummary(summary);
        }
        summary.setObjectiveScore(objectiveTotal);

        // 构建题目索引，用于获取题目信息
        Map<Long, HomeworkDetailVO.QuestionDetailVO> questionIndex = buildQuestionIndex(structure);
        
        // 提取客观题的批阅信息
        List<HomeworkSnapshot.ReviewQuestion> objectiveReviewQuestions = new ArrayList<>();
        Map<Long, HomeworkSnapshot.ReviewQuestion> reviewQuestionMap = new HashMap<>();
        
        // 先处理所有客观题答案，构建review questions
        for (AirpEvalAnswer entity : entities) {
            if (entity.getIsObjective() != null && entity.getIsObjective() == 1 && entity.getStudentScore() != null) {
                // 只处理主题目（parentQuestionId为0或null）
                if (entity.getParentQuestionId() == null || entity.getParentQuestionId() == 0) {
                    HomeworkSnapshot.ReviewQuestion reviewQuestion = new HomeworkSnapshot.ReviewQuestion();
                    reviewQuestion.setQuestionId(entity.getQuestionId());
                    reviewQuestion.setReviewScore(entity.getStudentScore());
                    reviewQuestion.setIsCorrect(entity.getIsCorrect() != null && entity.getIsCorrect() == 1);
                    reviewQuestion.setReviewSource(0); // 0表示自动打分
                    reviewQuestionMap.put(entity.getQuestionId(), reviewQuestion);
                }
            }
        }
        
        // 处理子题目（材料题的子题）
        for (AirpEvalAnswer entity : entities) {
            if (entity.getIsObjective() != null && entity.getIsObjective() == 1 && entity.getStudentScore() != null) {
                // 处理子题目
                if (entity.getParentQuestionId() != null && entity.getParentQuestionId() > 0) {
                    HomeworkSnapshot.ReviewQuestion parentReview = reviewQuestionMap.get(entity.getParentQuestionId());
                    if (parentReview != null) {
                        if (parentReview.getSubs() == null) {
                            parentReview.setSubs(new ArrayList<>());
                        }
                        HomeworkSnapshot.ReviewQuestion subReview = new HomeworkSnapshot.ReviewQuestion();
                        subReview.setQuestionId(entity.getQuestionId());
                        subReview.setSubId(entity.getQuestionId());
                        subReview.setReviewScore(entity.getStudentScore());
                        subReview.setIsCorrect(entity.getIsCorrect() != null && entity.getIsCorrect() == 1);
                        subReview.setReviewSource(0); // 0表示自动打分
                        parentReview.getSubs().add(subReview);
                    }
                }
            }
        }
        
        // 将review questions添加到列表（保持题目顺序）
        if (structure != null && structure.getQuestions() != null) {
            for (HomeworkDetailVO.QuestionDetailVO question : structure.getQuestions()) {
                HomeworkSnapshot.ReviewQuestion reviewQuestion = reviewQuestionMap.get(question.getQuestionId());
                if (reviewQuestion != null) {
                    objectiveReviewQuestions.add(reviewQuestion);
                }
            }
        } else {
            // 如果没有题目结构，直接添加所有review questions
            objectiveReviewQuestions.addAll(reviewQuestionMap.values());
        }
        
        // 合并到现有的review questions中（避免覆盖手动批阅的结果）
        List<HomeworkSnapshot.ReviewQuestion> existingQuestions = reviewSection.getQuestions();
        if (existingQuestions == null) {
            existingQuestions = new ArrayList<>();
        }
        
        // 合并逻辑：如果已有该题目的批阅信息（手动批阅），则保留；否则添加自动打分的批阅信息
        Map<Long, HomeworkSnapshot.ReviewQuestion> existingMap = new HashMap<>();
        for (HomeworkSnapshot.ReviewQuestion existing : existingQuestions) {
            if (existing.getQuestionId() != null) {
                existingMap.put(existing.getQuestionId(), existing);
            }
        }
        
        // 添加或更新客观题的自动打分信息
        for (HomeworkSnapshot.ReviewQuestion objectiveReview : objectiveReviewQuestions) {
            HomeworkSnapshot.ReviewQuestion existing = existingMap.get(objectiveReview.getQuestionId());
            if (existing == null) {
                // 如果该题目还没有批阅信息，添加自动打分的批阅信息
                existingQuestions.add(objectiveReview);
            } else {
                // 如果该题目已有批阅信息，但reviewScore为空，则使用自动打分的分数
                if (existing.getReviewScore() == null && objectiveReview.getReviewScore() != null) {
                    existing.setReviewScore(objectiveReview.getReviewScore());
                    existing.setIsCorrect(objectiveReview.getIsCorrect());
                    if (existing.getReviewSource() == null) {
                        existing.setReviewSource(0); // 设置为自动打分
                    }
                }
            }
        }
        
        reviewSection.setQuestions(existingQuestions);
    }

    /**
     * 判断当前题目（及其子题/空位）是否包含任何有效得分
     *
     * <p>存在以下任一情况即视为包含有效得分：</p>
     * <ul>
     *     <li>当前题目的 reviewScore 非空</li>
     *     <li>任意子题（subs）存在非空 reviewScore</li>
     *     <li>任意填空子项（blankSubs）存在非空 reviewScore</li>
     * </ul>
     */
    private boolean hasAnyScore(com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem item) {
        if (item == null) {
            return false;
        }
        if (item.getReviewScore() != null) {
            return true;
        }
        if (item.getSubs() != null) {
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.QuestionReviewItem sub : item.getSubs()) {
                if (hasAnyScore(sub)) {
                    return true;
                }
            }
        }
        if (item.getBlankSubs() != null) {
            for (com.airp.model.dto.request.evaluate.SubmissionReviewRequest.BlankSubReviewItem blankSub : item.getBlankSubs()) {
                if (blankSub.getReviewScore() != null) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 获取按人批阅列表
     *
     * @param courseId 课程ID
     * @param homeworkId 作业ID
     * @param catalogId 目录ID（可选，如果传入则按目录过滤）
     * @param groupId 分组ID（0或null表示全部学生）
     * @param submissionStatus 提交状态过滤（1进行中/2已提交/4已超时等）
     * @param reviewStatusList 批阅状态过滤列表（0未批/1批阅中/2已批）
     * @param keyword 姓名/学号模糊匹配
     * @param page 页码，默认1
     * @param size 每页大小，默认20
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @return 按人批阅列表响应
     */
    public StudentReviewListResponseVO getStudentReviewList(
            Long courseId, java.util.List<Long> homeworkIds, Long catalogId, Long groupId, Integer submissionStatus,
            java.util.List<Integer> reviewStatusList, String keyword, Integer page, Integer size,
            String sortField, Integer sortOrder) {

        // 参数验证
        if (courseId == null) {
            throw new BusinessException(ResponseCode.PARAM_ERROR, "课程ID不能为空");
        }
        // homeworkIds 可以为空或空列表，表示查询全部作业

        // 参数默认值处理
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 20;
        }

        // 统一默认 groupId（仅作为前端传入的初始值）
        if (groupId == null) {
            groupId = 0L;
        }

        // 计算实际用于查询的分组过滤参数：
        // - effectiveGroupId: 单个分组ID（沿用原有 groupId 语义）
        // - targetGroupIds:   多个分组ID列表（来自作业的 group_ids 配置）
        Long effectiveGroupId = groupId;
        List<Long> targetGroupIds = null;

        // 当 groupId=0 且只有一个作业、并且有 catalogId 时，
        // 根据课程作业的布置分组（airp_course_catalog_homework.group_ids）决定查询范围。
        if (courseId != null
                && (groupId == null || groupId == 0L)
                && homeworkIds != null && homeworkIds.size() == 1
                && catalogId != null) {
            Long homeworkId = homeworkIds.get(0);
            try {
                // 查询目录下的所有作业，找到当前作业对应的 group_ids
                List<Map<String, Object>> homeworks = catalogHomeworkMapper.selectHomeworksByCatalogId(catalogId);
                String groupIdsStr = null;
                for (Map<String, Object> homework : homeworks) {
                    Object hwIdObj = homework.get("homeworkId");
                    if (hwIdObj != null && hwIdObj.toString().equals(String.valueOf(homeworkId))) {
                        Object groupIdsObj = homework.get("groupIds");
                        if (groupIdsObj != null) {
                            groupIdsStr = groupIdsObj.toString().trim();
                        }
                        break;
                    }
                }

                // 如果作业没有设置分组（groupIds 为空、null 或 "[]"），则视为全部学生
                if (groupIdsStr != null
                        && !groupIdsStr.isEmpty()
                        && !"null".equalsIgnoreCase(groupIdsStr)
                        && !"[]".equals(groupIdsStr)) {

                    // 解析 groupIds JSON 数组
                    List<Long> homeworkGroupIds;
                    try {
                        // 尝试解析为 Long 列表
                        homeworkGroupIds = objectMapper.readValue(groupIdsStr,
                                objectMapper.getTypeFactory().constructCollectionType(List.class, Long.class));
                    } catch (Exception e) {
                        // 如果解析失败，尝试解析为 Integer 列表再转换
                        try {
                            List<Integer> intList = objectMapper.readValue(groupIdsStr,
                                    objectMapper.getTypeFactory().constructCollectionType(List.class, Integer.class));
                            homeworkGroupIds = intList.stream().map(Integer::longValue).collect(Collectors.toList());
                        } catch (Exception ex) {
                            // 解析失败，视为全部学生（兼容性处理）
                            homeworkGroupIds = null;
                        }
                    }

                    if (homeworkGroupIds != null && !homeworkGroupIds.isEmpty()) {
                        // 如果包含 -1（全部学生），仍然以课程学生为基准
                        if (homeworkGroupIds.contains(-1L)) {
                            effectiveGroupId = 0L;
                            targetGroupIds = null;
                        } else {
                            // 按指定分组过滤学生列表
                            targetGroupIds = homeworkGroupIds;
                            effectiveGroupId = null; // 不再使用单个 groupId 过滤
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("根据课程作业布置分组计算按人批阅学生范围失败，回退为按课程全部学生: courseId={}, catalogId={}, homeworkIds={}, error={}",
                        courseId, catalogId, homeworkIds, e.getMessage());
                // 出现异常时保持默认：effectiveGroupId = groupId (0)，targetGroupIds = null
            }
        }

        // 启动分页
        PageHelper.startPage(page, size);

        // 排序：默认按最近提交时间倒序；支持按批阅时间/提交时间切换
        String orderBy;
        if ("reviewTime".equalsIgnoreCase(sortField)) {
            orderBy = "sub.review_time " + ((sortOrder != null && sortOrder == 0) ? "ASC" : "DESC");
        } else {
            // 默认 submitTime
            orderBy = "sub.submit_time " + ((sortOrder != null && sortOrder == 0) ? "ASC" : "DESC");
        }
        PageHelper.orderBy(orderBy + ", s.name ASC");

        // 查询学生批阅列表
        List<Map<String, Object>> studentList = submissionMapper.selectStudentReviewList(
                homeworkIds, courseId, catalogId, effectiveGroupId, targetGroupIds, submissionStatus, reviewStatusList, keyword);

        PageInfo<Map<String, Object>> pageInfo = new PageInfo<>(studentList);

        // 查询统计摘要（暂时使用第一个 homeworkId，如果为空则查询全部）
        // TODO: 统计摘要也需要支持多个 homeworkId
        Long firstHomeworkId = (homeworkIds != null && !homeworkIds.isEmpty()) ? homeworkIds.get(0) : null;
        Map<String, Object> summaryMap = submissionMapper.selectStudentReviewSummary(
                firstHomeworkId, courseId, catalogId, effectiveGroupId, targetGroupIds);

        // 构建响应
        StudentReviewListResponseVO response = new StudentReviewListResponseVO();

        // 设置统计摘要
        StudentReviewListResponseVO.SummaryVO summary = new StudentReviewListResponseVO.SummaryVO();
        if (summaryMap != null) {
            Integer totalStudents = getIntegerValue(summaryMap.get("totalStudents"));
            Integer submittedCount = getIntegerValue(summaryMap.get("submittedCount"));
            summary.setTotalStudents(totalStudents != null ? totalStudents : 0);
            summary.setSubmittedCount(submittedCount != null ? submittedCount : 0);
            // unsubmittedCount = totalStudents - submittedCount
            summary.setUnsubmittedCount((totalStudents != null ? totalStudents : 0) - (submittedCount != null ? submittedCount : 0));
        } else {
            summary.setTotalStudents(0);
            summary.setSubmittedCount(0);
            summary.setUnsubmittedCount(0);
        }
        response.setSummary(summary);

        // 收集所有作业ID，批量查询作业信息
        Set<Long> homeworkIdSet = studentList.stream()
                .map(map -> getLongValue(map.get("homeworkId")))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        
        // 批量查询作业信息
        Map<Long, String> homeworkNameMap = new HashMap<>();
        if (!homeworkIdSet.isEmpty()) {
            try {
                for (Long homeworkId : homeworkIdSet) {
                    try {
                        AirpHomework homework = homeworkMapper.selectHomeworkById(homeworkId);
                        if (homework != null && homework.getHomeworkTitle() != null) {
                            homeworkNameMap.put(homeworkId, homework.getHomeworkTitle());
                        }
                    } catch (Exception e) {
                        log.warn("查询作业信息失败，homeworkId: {}", homeworkId, e);
                    }
                }
            } catch (Exception e) {
                log.warn("批量查询作业信息失败，将不填充作业名称", e);
            }
        }

        // 转换学生列表
        List<StudentReviewListItemVO> items = studentList.stream().map(map -> {
            StudentReviewListItemVO item = new StudentReviewListItemVO();
            item.setStudentId(getStringValue(map.get("studentId")));
            item.setStudentName(getStringValue(map.get("studentName")));
            Long submissionId = getLongValue(map.get("submissionId"));
            item.setSubmissionId(submissionId);
            item.setAttemptNumber(getIntegerValue(map.get("attemptNumber")));
            item.setScore(getBigDecimalValue(map.get("score")));

            // 处理批阅状态：
            // - 未提交（submissionId 为 null）                    → reviewStatus 保持为 null
            // - 有 submission 但 airp_eval_answer 中无记录        → reviewStatus 置为 null（视为未提交）
            // - 有 submission 且有答案，但 review_status 为空     → reviewStatus 置为 0（未批阅）
            Integer itemReviewStatus = getIntegerValue(map.get("reviewStatus"));
            Integer hasAnswers = getIntegerValue(map.get("hasAnswers"));
            if (submissionId != null) {
                if (hasAnswers == null || hasAnswers == 0) {
                    // 没有任何答案记录，视为"未提交"
                    itemReviewStatus = null;
                } else if (itemReviewStatus == null) {
                    // 有答案但未设置批阅状态，则默认为未批阅
                    itemReviewStatus = 0;
                }
            }
            item.setReviewStatus(itemReviewStatus);

            // 安全转换 lastSubmitTime，兼容 LocalDateTime / Timestamp 等类型
            item.setLastSubmitTime(getDateValue(map.get("lastSubmitTime")));
            // 批阅完成时间（可能为 null）
            item.setReviewTime(getDateValue(map.get("reviewTime")));
            // 设置作业ID和作业名称
            Long homeworkId = getLongValue(map.get("homeworkId"));
            item.setHomeworkId(homeworkId);
            item.setHomeworkName(homeworkId != null ? homeworkNameMap.get(homeworkId) : null);
            return item;
        }).collect(Collectors.toList());
        response.setItems(items);

        // 设置分页信息
        response.setPage(page);
        response.setSize(size);
        response.setTotal(pageInfo.getTotal());

        return response;
    }

    /**
     * 根据作业ID获取课程ID（从作业关联的课程目录中获取第一个）
     */
    private Long getCourseIdByHomeworkId(Long homeworkId) {
        List<Map<String, Object>> catalogs = catalogHomeworkMapper.selectCatalogsByHomeworkId(homeworkId);
        if (catalogs != null && !catalogs.isEmpty()) {
            Object courseIdObj = catalogs.get(0).get("courseId");
            if (courseIdObj != null) {
                return Long.valueOf(courseIdObj.toString());
            }
        }
        return null;
    }

    /**
     * 安全获取Integer值
     */
    private Integer getIntegerValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.valueOf(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 安全获取Long值
     */
    private Long getLongValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.valueOf(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 安全获取String值
     */
    private String getStringValue(Object value) {
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    /**
     * 安全获取BigDecimal值
     */
    private BigDecimal getBigDecimalValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 安全获取 Date 值（支持 LocalDateTime、LocalDate、Timestamp 等类型）
     */
    private java.util.Date getDateValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof java.util.Date) {
            return (java.util.Date) value;
        }
        if (value instanceof java.time.LocalDateTime) {
            java.time.LocalDateTime ldt = (java.time.LocalDateTime) value;
            return java.util.Date.from(ldt.atZone(java.time.ZoneId.systemDefault()).toInstant());
        }
        if (value instanceof java.time.LocalDate) {
            java.time.LocalDate ld = (java.time.LocalDate) value;
            return java.util.Date.from(ld.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        }
        if (value instanceof java.sql.Timestamp) {
            return new java.util.Date(((java.sql.Timestamp) value).getTime());
        }
        if (value instanceof java.sql.Date) {
            return new java.util.Date(((java.sql.Date) value).getTime());
        }
        // 尝试按字符串解析
        try {
            String dateStr = value.toString();
            if (dateStr != null && !dateStr.isEmpty()) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return sdf.parse(dateStr);
            }
        } catch (Exception e) {
            // 忽略解析异常
        }
        return null;
    }

    /**
     * 判断学生是否有权限提交该作业
     *
     * @param courseId 课程ID
     * @param catalogId 目录ID
     * @param homeworkId 作业ID
     * @param studentId 学生ID
     * @return true=有权限，false=无权限
     */
    private boolean isStudentAllowedToSubmitHomework(Long courseId, Long catalogId, Long homeworkId, Long studentId) {
        try {
            // 查询目录下的所有作业，找到对应的记录（包含 group_ids）
            List<Map<String, Object>> homeworks = catalogHomeworkMapper.selectHomeworksByCatalogId(catalogId);
            String groupIdsStr = null;
            for (Map<String, Object> homework : homeworks) {
                Object hwIdObj = homework.get("homeworkId");
                if (hwIdObj != null && hwIdObj.toString().equals(String.valueOf(homeworkId))) {
                    Object groupIdsObj = homework.get("groupIds");
                    if (groupIdsObj != null) {
                        groupIdsStr = groupIdsObj.toString().trim();
                    }
                    break;
                }
            }

            // 如果作业没有设置分组（groupIds 为空、null 或 "[]"），则所有课程学生都可以提交（兼容旧数据）
            if (groupIdsStr == null || groupIdsStr.isEmpty() || "null".equalsIgnoreCase(groupIdsStr) || "[]".equals(groupIdsStr)) {
                return true;
            }

            // 解析 groupIds JSON 数组
            List<Long> homeworkGroupIds;
            try {
                // 尝试解析为 Long 列表
                homeworkGroupIds = objectMapper.readValue(groupIdsStr,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Long.class));
            } catch (Exception e) {
                // 如果解析失败，尝试解析为 Integer 列表再转换
                try {
                    List<Integer> intList = objectMapper.readValue(groupIdsStr,
                            objectMapper.getTypeFactory().constructCollectionType(List.class, Integer.class));
                    homeworkGroupIds = intList.stream().map(Integer::longValue).collect(Collectors.toList());
                } catch (Exception ex) {
                    // 解析失败，视为无分组限制，允许提交（兼容性处理）
                    return true;
                }
            }

            if (homeworkGroupIds == null || homeworkGroupIds.isEmpty()) {
                return true;
            }

            // 检查是否包含 -1（全部学生）
            if (homeworkGroupIds.contains(-1L)) {
                return true;
            }

            // 获取当前学生在该课程下的所有分组ID列表
            List<com.airp.model.entity.course.AirpCourseStudentGroupRelation> studentRelations =
                    courseStudentGroupRelationMapper.selectRelationsByCourseId(courseId, null);
            Set<Long> studentGroupIds = studentRelations.stream()
                    .filter(r -> r.getStudentId().equals(String.valueOf(studentId)))
                    .map(com.airp.model.entity.course.AirpCourseStudentGroupRelation::getGroupId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 检查学生的分组ID是否与作业的分组ID有交集
            return homeworkGroupIds.stream().anyMatch(studentGroupIds::contains);
        } catch (Exception e) {
            log.warn("检查学生作业提交权限时发生异常，允许提交（兼容性处理）: courseId={}, catalogId={}, homeworkId={}, studentId={}, error={}",
                    courseId, catalogId, homeworkId, studentId, e.getMessage());
            // 发生异常时，允许提交（兼容性处理，避免影响正常流程）
            return true;
        }
    }

}

