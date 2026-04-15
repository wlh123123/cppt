package cn.zhijiaoqiao.cppt.bootstrap;

import cn.zhijiaoqiao.cppt.domain.entity.OrgClassEntity;
import cn.zhijiaoqiao.cppt.domain.entity.OrgCollegeEntity;
import cn.zhijiaoqiao.cppt.domain.entity.OrgMajorEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentParticipantEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeVersionEntity;
import cn.zhijiaoqiao.cppt.domain.entity.AttemptEntity;
import cn.zhijiaoqiao.cppt.domain.entity.HomeworkEntity;
import cn.zhijiaoqiao.cppt.domain.entity.JobModelAbilityEntity;
import cn.zhijiaoqiao.cppt.domain.entity.JobModelEntity;
import cn.zhijiaoqiao.cppt.domain.entity.JobModelVersionEntity;
import cn.zhijiaoqiao.cppt.domain.entity.LibraryFolderEntity;
import cn.zhijiaoqiao.cppt.domain.entity.LibraryGroupEntity;
import cn.zhijiaoqiao.cppt.domain.entity.MarkingRecordEntity;
import cn.zhijiaoqiao.cppt.domain.entity.MarkingTaskEntity;
import cn.zhijiaoqiao.cppt.domain.entity.PaperEntity;
import cn.zhijiaoqiao.cppt.domain.entity.QuestionEntity;
import cn.zhijiaoqiao.cppt.domain.entity.ReportInstanceEntity;
import cn.zhijiaoqiao.cppt.domain.entity.ReportTemplateComponentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.ReportTemplateEntity;
import cn.zhijiaoqiao.cppt.domain.entity.UserAccountEntity;
import cn.zhijiaoqiao.cppt.domain.entity.UserOrgProfileEntity;
import cn.zhijiaoqiao.cppt.dto.assessment.AssessmentUpsertReq;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptSubmitReq;
import cn.zhijiaoqiao.cppt.dto.assessment.PaperUpsertReq;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelAbilityDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionDetailDto;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentParticipantMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentScopeRuleMapper;
import cn.zhijiaoqiao.cppt.mapper.AssessmentScopeVersionMapper;
import cn.zhijiaoqiao.cppt.mapper.AttemptMapper;
import cn.zhijiaoqiao.cppt.mapper.JobModelAbilityMapper;
import cn.zhijiaoqiao.cppt.mapper.JobModelMapper;
import cn.zhijiaoqiao.cppt.mapper.JobModelVersionMapper;
import cn.zhijiaoqiao.cppt.mapper.LibraryFolderMapper;
import cn.zhijiaoqiao.cppt.mapper.LibraryGroupMapper;
import cn.zhijiaoqiao.cppt.mapper.MarkingRecordMapper;
import cn.zhijiaoqiao.cppt.mapper.MarkingTaskMapper;
import cn.zhijiaoqiao.cppt.mapper.OrgClassMapper;
import cn.zhijiaoqiao.cppt.mapper.OrgCollegeMapper;
import cn.zhijiaoqiao.cppt.mapper.OrgMajorMapper;
import cn.zhijiaoqiao.cppt.mapper.PaperMapper;
import cn.zhijiaoqiao.cppt.mapper.QuestionMapper;
import cn.zhijiaoqiao.cppt.mapper.ReportInstanceMapper;
import cn.zhijiaoqiao.cppt.mapper.ReportTemplateComponentMapper;
import cn.zhijiaoqiao.cppt.mapper.ReportTemplateMapper;
import cn.zhijiaoqiao.cppt.mapper.UserAccountMapper;
import cn.zhijiaoqiao.cppt.mapper.UserOrgProfileMapper;
import cn.zhijiaoqiao.cppt.mapper.HomeworkMapper;
import cn.zhijiaoqiao.cppt.mapper.WrongItemMapper;
import cn.zhijiaoqiao.cppt.service.AssessmentScopeService;
import cn.zhijiaoqiao.cppt.service.AssessmentService;
import cn.zhijiaoqiao.cppt.service.HomeworkService;
import cn.zhijiaoqiao.cppt.service.JobModelService;
import cn.zhijiaoqiao.cppt.service.LibraryService;
import cn.zhijiaoqiao.cppt.service.PaperService;
import cn.zhijiaoqiao.cppt.service.QuestionService;
import cn.zhijiaoqiao.cppt.service.ReportInstanceService;
import cn.zhijiaoqiao.cppt.service.ReportTemplateService;
import cn.zhijiaoqiao.cppt.support.PasswordHasher;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DemoDataSeeder {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private static final long GROUP_QUESTION = 10001L;
  private static final long GROUP_PAPER = 20001L;
  private static final long GROUP_HOMEWORK = 30001L;
  private static final String FOLDER_Q = "fld-demo-q-1";
  private static final String FOLDER_P = "fld-demo-p-1";
  private static final String FOLDER_H = "fld-demo-h-1";

  private final ObjectMapper objectMapper;

  private final UserAccountMapper userAccountMapper;
  private final OrgCollegeMapper orgCollegeMapper;
  private final OrgMajorMapper orgMajorMapper;
  private final OrgClassMapper orgClassMapper;
  private final UserOrgProfileMapper userOrgProfileMapper;

  private final LibraryService libraryService;
  private final QuestionService questionService;
  private final PaperService paperService;
  private final HomeworkService homeworkService;
  private final AssessmentService assessmentService;
  private final AssessmentScopeService scopeService;
  private final JobModelService jobModelService;
  private final ReportTemplateService reportTemplateService;
  private final ReportInstanceService reportInstanceService;

  private final MarkingRecordMapper markingRecordMapper;
  private final MarkingTaskMapper markingTaskMapper;
  private final AttemptMapper attemptMapper;
  private final WrongItemMapper wrongItemMapper;
  private final AssessmentParticipantMapper assessmentParticipantMapper;
  private final AssessmentScopeRuleMapper assessmentScopeRuleMapper;
  private final AssessmentScopeVersionMapper assessmentScopeVersionMapper;
  private final AssessmentMapper assessmentMapper;
  private final PaperMapper paperMapper;
  private final HomeworkMapper homeworkMapper;
  private final QuestionMapper questionMapper;
  private final LibraryFolderMapper libraryFolderMapper;
  private final LibraryGroupMapper libraryGroupMapper;
  private final ReportInstanceMapper reportInstanceMapper;
  private final ReportTemplateComponentMapper reportTemplateComponentMapper;
  private final ReportTemplateMapper reportTemplateMapper;
  private final JobModelAbilityMapper jobModelAbilityMapper;
  private final JobModelVersionMapper jobModelVersionMapper;
  private final JobModelMapper jobModelMapper;

  public boolean isBusinessDataEmpty() {
    Long q = questionMapper.selectCount(Wrappers.lambdaQuery(QuestionEntity.class));
    Long p = paperMapper.selectCount(Wrappers.lambdaQuery(PaperEntity.class));
    Long a = assessmentMapper.selectCount(Wrappers.lambdaQuery(AssessmentEntity.class));
    Long h = homeworkMapper.selectCount(Wrappers.lambdaQuery(HomeworkEntity.class));
    Long r = reportInstanceMapper.selectCount(Wrappers.lambdaQuery(ReportInstanceEntity.class));
    Long jm = jobModelMapper.selectCount(Wrappers.lambdaQuery(JobModelEntity.class));
    long qq = q == null ? 0 : q;
    long pp = p == null ? 0 : p;
    long aa = a == null ? 0 : a;
    long hh = h == null ? 0 : h;
    long rr = r == null ? 0 : r;
    long jmm = jm == null ? 0 : jm;
    return qq == 0 && pp == 0 && aa == 0 && hh == 0 && rr == 0 && jmm == 0;
  }

  @Transactional
  public ObjectNode seedIfEmpty() {
    ObjectNode out = objectMapper.createObjectNode();
    if (!isBusinessDataEmpty()) {
      out.put("seeded", false);
      out.put("reason", "business_data_not_empty");
      return out;
    }
    seedInternal(out);
    out.put("seeded", true);
    return out;
  }

  @Transactional
  public ObjectNode resetAndSeed() {
    ObjectNode out = objectMapper.createObjectNode();
    resetInternal(out);
    seedInternal(out);
    out.put("seeded", true);
    return out;
  }

  private void ensureAccount(String username, String password, String role, String name) {
    String u = username == null ? "" : username.trim();
    if (u.isEmpty()) return;
    UserAccountEntity existed = userAccountMapper.findByUsername(u);
    if (existed != null) return;
    PasswordHasher.HashedPassword hp = PasswordHasher.hash(password == null ? "" : password);
    UserAccountEntity e = new UserAccountEntity();
    e.setUsername(u);
    e.setPasswordSalt(hp.saltB64);
    e.setPasswordHash(hp.hashB64);
    e.setRole(role == null ? "student" : role);
    e.setName(name);
    e.setEnabled(1);
    userAccountMapper.insert(e);
  }

  private OrgCollegeEntity ensureCollege(String name) {
    OrgCollegeEntity existed = orgCollegeMapper.selectOne(Wrappers.lambdaQuery(OrgCollegeEntity.class).eq(OrgCollegeEntity::getName, name));
    if (existed != null) return existed;
    OrgCollegeEntity e = new OrgCollegeEntity();
    e.setName(name);
    orgCollegeMapper.insert(e);
    return e;
  }

  private OrgMajorEntity ensureMajor(Long collegeId, String name) {
    OrgMajorEntity existed = orgMajorMapper.selectOne(Wrappers.lambdaQuery(OrgMajorEntity.class)
        .eq(OrgMajorEntity::getCollegeId, collegeId)
        .eq(OrgMajorEntity::getName, name));
    if (existed != null) return existed;
    OrgMajorEntity e = new OrgMajorEntity();
    e.setCollegeId(collegeId);
    e.setName(name);
    orgMajorMapper.insert(e);
    return e;
  }

  private OrgClassEntity ensureClass(Long majorId, String name) {
    OrgClassEntity existed = orgClassMapper.selectOne(Wrappers.lambdaQuery(OrgClassEntity.class)
        .eq(OrgClassEntity::getMajorId, majorId)
        .eq(OrgClassEntity::getName, name));
    if (existed != null) return existed;
    OrgClassEntity e = new OrgClassEntity();
    e.setMajorId(majorId);
    e.setName(name);
    orgClassMapper.insert(e);
    return e;
  }

  private void upsertProfile(String username, String name, String code, Long classId) {
    String u = username == null ? "" : username.trim();
    if (u.isEmpty()) return;
    UserOrgProfileEntity existed = userOrgProfileMapper.selectOne(Wrappers.lambdaQuery(UserOrgProfileEntity.class)
        .eq(UserOrgProfileEntity::getUsername, u));
    if (existed == null) existed = new UserOrgProfileEntity();
    existed.setUsername(u);
    existed.setName(name);
    existed.setCode(code);
    existed.setClassId(classId);
    if (existed.getId() == null) userOrgProfileMapper.insert(existed);
    else userOrgProfileMapper.updateById(existed);
  }

  private void seedInternal(ObjectNode out) {
    ensureAccount("admin", "admin123", "admin", "管理员");
    ensureAccount("tch-001", "teach123", "teacher", "刘老师");
    ensureAccount("tch-002", "teach123", "teacher", "周老师");
    ensureAccount("stu-001", "stu123", "student", "张三");
    ensureAccount("stu-002", "stu123", "student", "李四");
    ensureAccount("stu-003", "stu123", "student", "王五");
    ensureAccount("stu-004", "stu123", "student", "赵六");
    ensureAccount("stu-005", "stu123", "student", "钱七");
    ensureAccount("stu-006", "stu123", "student", "孙八");

    OrgCollegeEntity college = ensureCollege("信息工程学院");
    OrgMajorEntity major = ensureMajor(college.getId(), "软件工程");
    OrgClassEntity cls1 = ensureClass(major.getId(), "计应2301");
    OrgClassEntity cls2 = ensureClass(major.getId(), "计应2302");

    upsertProfile("stu-001", "张三", "20260001", cls1.getId());
    upsertProfile("stu-002", "李四", "20260002", cls1.getId());
    upsertProfile("stu-003", "王五", "20260003", cls1.getId());
    upsertProfile("stu-004", "赵六", "20260004", cls2.getId());
    upsertProfile("stu-005", "钱七", "20260005", cls2.getId());
    upsertProfile("stu-006", "孙八", "20260006", cls2.getId());
    upsertProfile("tch-001", "刘老师", "T0001", null);
    upsertProfile("tch-002", "周老师", "T0002", null);

    reportTemplateService.ensureSeeded();
    ReportTemplateEntity jobPersonalTpl = reportTemplateMapper.selectOne(Wrappers.lambdaQuery(ReportTemplateEntity.class)
        .eq(ReportTemplateEntity::getType, "job")
        .eq(ReportTemplateEntity::getDimension, "personal")
        .orderByDesc(ReportTemplateEntity::getIsDefault)
        .last("limit 1"));

    JobModelVersionDetailDto model = jobModelService.createModel(
        "数据分析岗位模型（演示）",
        null,
        "数据分析",
        "custom",
        "v1.0",
        true,
        Arrays.asList(
            ability("ana-001", "数据处理", "数据清洗与预处理", 3, 40.0),
            ability("ana-002", "分析建模", "指标设计与建模", 4, 35.0),
            ability("ana-003", "表达沟通", "结论表达与复盘", 3, 25.0)
        )
    );
    String modelId = model == null || model.getModelId() == null ? "" : String.valueOf(model.getModelId());

    upsertLibraryBasics();
    seedQuestions();

    ObjectNode paperObjective = buildPaperObjective();
    upsertPaper("pap-demo-001", "演示试卷：网络安全基础测评", "evaluation", "published", GROUP_PAPER, FOLDER_P, "", paperObjective, paperObjective);

    ObjectNode paperSubjective = buildPaperSubjective();
    upsertPaper("pap-demo-002", "演示试卷：Web 安全综合（含问答）", "evaluation", "published", GROUP_PAPER, FOLDER_P, "", paperSubjective, paperSubjective);

    ObjectNode paperJob = buildPaperJob(modelId);
    upsertPaper("pap-demo-003", "演示试卷：数据分析岗位技能测评", "evaluation", "published", GROUP_PAPER, FOLDER_P, modelId, paperJob, paperJob);

    seedHomework(paperObjective);
    seedAssessments(cls1.getId(), cls2.getId(), paperObjective, paperSubjective, paperJob);

    seedReportInstance(jobPersonalTpl == null ? null : jobPersonalTpl.getId());

    out.put("demoUsers", 10);
  }

  private JobModelAbilityDto ability(String id, String dim, String name, Integer importance, Double weight) {
    JobModelAbilityDto d = new JobModelAbilityDto();
    d.setAbilityId(id);
    d.setDim(dim);
    d.setName(name);
    d.setImportance(importance);
    d.setWeight(weight);
    d.setActive(true);
    d.setUserAdded(true);
    d.setImportanceLocked(false);
    d.setManual(100.0);
    d.setAi(100.0);
    return d;
  }

  private void upsertLibraryBasics() {
    ObjectNode qg = objectMapper.createObjectNode();
    qg.put("id", GROUP_QUESTION);
    qg.put("parentId", 999999L);
    qg.put("name", "演示题库");
    qg.put("sortNo", 10);
    libraryService.upsertGroup("question", qg);

    ObjectNode pg = objectMapper.createObjectNode();
    pg.put("id", GROUP_PAPER);
    pg.put("parentId", 999999L);
    pg.put("name", "演示试卷");
    pg.put("sortNo", 10);
    libraryService.upsertGroup("paper", pg);

    ObjectNode hg = objectMapper.createObjectNode();
    hg.put("id", GROUP_HOMEWORK);
    hg.put("parentId", 999999L);
    hg.put("name", "演示作业");
    hg.put("sortNo", 10);
    libraryService.upsertGroup("homework", hg);

    ObjectNode qf = objectMapper.createObjectNode();
    qf.put("id", FOLDER_Q);
    qf.put("groupId", GROUP_QUESTION);
    qf.putNull("parentId");
    qf.put("name", "基础题目");
    libraryService.upsertFolder("question", qf);

    ObjectNode pf = objectMapper.createObjectNode();
    pf.put("id", FOLDER_P);
    pf.put("groupId", GROUP_PAPER);
    pf.putNull("parentId");
    pf.put("name", "测评试卷");
    libraryService.upsertFolder("paper", pf);

    ObjectNode hf = objectMapper.createObjectNode();
    hf.put("id", FOLDER_H);
    hf.put("groupId", GROUP_HOMEWORK);
    hf.putNull("parentId");
    hf.put("name", "课堂作业");
    libraryService.upsertFolder("homework", hf);
  }

  private void seedQuestions() {
    questionService.upsert(qSingle("q-demo-001", "SQL 语句中用于筛选的是？", "A", "where", "group by", "select", "order by"));
    questionService.upsert(qMulti("q-demo-002", "下列哪些属于 Web 安全常见风险？", "A,C", "SQL 注入", "内存泄漏", "XSS", "界面样式错乱"));
    questionService.upsert(qJudge("q-demo-003", "对外部输入做校验可以提升安全性。", "正确"));
    questionService.upsert(qBlank("q-demo-004", "写出一个你熟悉的性能指标（1 个即可）。", "可用性|延迟|吞吐"));
    questionService.upsert(qEssay("q-demo-005", "请描述一次排查线上故障的基本步骤（不少于 3 点）。"));
  }

  private ObjectNode qBase(String id, String title, String type) {
    ObjectNode q = objectMapper.createObjectNode();
    q.put("id", id);
    q.put("title", title);
    q.put("content", title);
    q.put("type", type);
    q.put("difficulty", "medium");
    q.put("status", 1);
    q.put("group", GROUP_QUESTION);
    q.put("folderId", FOLDER_Q);
    q.put("source", "MANUAL");
    q.put("lock", false);
    q.put("score", type.equals("essay") ? 20 : 10);
    return q;
  }

  private ObjectNode qSingle(String id, String title, String answer, String a, String b, String c, String d) {
    ObjectNode q = qBase(id, title, "single");
    ArrayNode opts = objectMapper.createArrayNode();
    opts.add(opt("A", a));
    opts.add(opt("B", b));
    opts.add(opt("C", c));
    opts.add(opt("D", d));
    q.set("options", opts);
    q.put("answer", answer);
    q.put("explain", "选择符合定义/语法的选项。");
    return q;
  }

  private ObjectNode qMulti(String id, String title, String answer, String a, String b, String c, String d) {
    ObjectNode q = qBase(id, title, "multi");
    q.put("score", 10);
    ArrayNode opts = objectMapper.createArrayNode();
    opts.add(opt("A", a));
    opts.add(opt("B", b));
    opts.add(opt("C", c));
    opts.add(opt("D", d));
    q.set("options", opts);
    q.put("answer", answer);
    ObjectNode ms = objectMapper.createObjectNode();
    ms.put("missMode", "partial");
    ms.put("missPercent", 50);
    q.set("multiScoring", ms);
    q.put("explain", "选择常见安全风险。");
    return q;
  }

  private ObjectNode qJudge(String id, String title, String answer) {
    ObjectNode q = qBase(id, title, "judge");
    q.put("score", 5);
    q.put("answer", answer);
    q.put("explain", "安全最佳实践要求对外部输入进行校验。");
    return q;
  }

  private ObjectNode qBlank(String id, String title, String answers) {
    ObjectNode q = qBase(id, title, "blank");
    q.put("score", 5);
    q.put("answer", answers);
    q.put("explain", "填写任意一个常见指标即可。");
    return q;
  }

  private ObjectNode qEssay(String id, String title) {
    ObjectNode q = qBase(id, title, "essay");
    q.put("score", 20);
    q.put("answer", "参考要点：明确现象、收集证据、定位范围、验证假设、修复与复盘。");
    q.put("rubric", "结构与条理、关键点覆盖、可执行性、表达质量");
    return q;
  }

  private ObjectNode opt(String k, String t) {
    ObjectNode o = objectMapper.createObjectNode();
    o.put("k", k);
    o.put("t", t);
    return o;
  }

  private ObjectNode buildPaperObjective() {
    ObjectNode p = objectMapper.createObjectNode();
    p.put("id", "pap-demo-001");
    p.put("name", "演示试卷：网络安全基础测评");
    ArrayNode qs = objectMapper.createArrayNode();
    qs.add(qSingle("q-pap-001", "SQL 注入主要利用了什么？", "A", "拼接不安全的 SQL", "CSS 选择器", "浏览器缓存", "CDN"));
    qs.add(qJudge("q-pap-002", "参数化查询可以降低 SQL 注入风险。", "正确"));
    qs.add(qMulti("q-pap-003", "哪些属于输入校验的常见方式？", "A,B", "白名单校验", "长度限制", "增加动画效果", "改变主题色"));
    qs.add(qBlank("q-pap-004", "写出一个你熟悉的 Web 安全防护手段（1 个即可）。", "csrf|xss|sql注入|waf"));
    p.set("questions", qs);
    return p;
  }

  private ObjectNode buildPaperSubjective() {
    ObjectNode p = objectMapper.createObjectNode();
    p.put("id", "pap-demo-002");
    p.put("name", "演示试卷：Web 安全综合（含问答）");
    ArrayNode qs = objectMapper.createArrayNode();
    qs.add(qSingle("q-pap2-001", "下列哪项最能描述 XSS？", "B", "服务器宕机", "脚本注入", "数据库备份", "网络丢包"));
    qs.add(qEssay("q-pap2-002", "请说明你会如何修复一次 XSS 漏洞，并给出验证思路。"));
    p.set("questions", qs);
    return p;
  }

  private ObjectNode buildPaperJob(String modelId) {
    ObjectNode p = objectMapper.createObjectNode();
    p.put("id", "pap-demo-003");
    p.put("name", "演示试卷：数据分析岗位技能测评");
    p.put("modelId", modelId);
    ArrayNode qs = objectMapper.createArrayNode();
    ObjectNode q1 = qSingle("q-job-001", "数据清洗中，处理缺失值的常见方式是？", "A", "删除/填充/插值", "增加随机噪声", "只改变量名", "只改颜色");
    q1.put("abilityId", "ana-001");
    qs.add(q1);
    ObjectNode q2 = qSingle("q-job-002", "用来衡量分类模型好坏的指标可以是？", "C", "像素", "帧率", "准确率/召回率", "网速");
    q2.put("abilityId", "ana-002");
    qs.add(q2);
    ObjectNode q3 = qEssay("q-job-003", "请用 3 点说明你会如何向业务同学解释一个分析结论。");
    q3.put("abilityId", "ana-003");
    qs.add(q3);
    p.set("questions", qs);
    return p;
  }

  private void upsertPaper(String id, String name, String type, String status, Long groupId, String folderId, String modelId, JsonNode paper, JsonNode markingPaper) {
    PaperUpsertReq req = new PaperUpsertReq();
    req.setId(id);
    req.setName(name);
    req.setType(type);
    req.setStatus(status);
    req.setGroupId(groupId);
    req.setFolderId(folderId);
    if (paper != null && paper.isObject() && modelId != null && !modelId.trim().isEmpty()) {
      ((ObjectNode) paper).put("modelId", modelId);
      if (markingPaper != null && markingPaper.isObject()) ((ObjectNode) markingPaper).put("modelId", modelId);
    }
    req.setPaper(paper == null ? objectMapper.createObjectNode() : paper);
    req.setMarkingPaper(markingPaper);
    paperService.upsert(req);
  }

  private void seedHomework(JsonNode paperObjective) {
    ObjectNode hw = objectMapper.createObjectNode();
    hw.put("id", "hw-demo-001");
    hw.put("name", "演示作业：安全基础练习");
    hw.put("description", "用于演示作业库与编辑器链路");
    hw.put("status", "published");
    hw.put("groupId", GROUP_HOMEWORK);
    hw.put("folderId", FOLDER_H);
    hw.put("createdBy", "admin");
    ArrayNode graders = objectMapper.createArrayNode();
    graders.add("tch-001");
    hw.set("graderIds", graders);
    hw.set("paper", paperObjective == null ? objectMapper.createObjectNode() : paperObjective.deepCopy());
    homeworkService.upsert(hw);
  }

  private void seedAssessments(Long cls1Id, Long cls2Id, JsonNode paperObjective, JsonNode paperSubjective, JsonNode paperJob) {
    String now = DT.format(LocalDateTime.now());
    String end = DT.format(LocalDateTime.now().plusDays(7));
    seedAssessmentWithScope("am-demo-001", "常规测评：网络安全基础（演示）", "regular", "pap-demo-001", "演示试卷：网络安全基础测评", false, cls1Id, now, end);
    seedAssessmentWithScope("am-demo-002", "常规测评：Web 安全综合（含问答）", "regular", "pap-demo-002", "演示试卷：Web 安全综合（含问答）", true, cls2Id, now, end);
    seedAssessmentWithScope("am-demo-003", "岗位技能测评：数据分析（演示）", "job", "pap-demo-003", "演示试卷：数据分析岗位技能测评", true, cls1Id, now, end);

    submitAttemptsForObjective("am-demo-001");
    submitAttemptsForSubjective("am-demo-002");

    assessmentService.updateStatus("am-demo-001", "ended");
    assessmentService.updateScoreStatus("am-demo-001", "published");
  }

  private void seedAssessmentWithScope(String id, String name, String type, String paperId, String paperName, boolean needMarking, Long classId, String startAt, String endAt) {
    AssessmentUpsertReq req = new AssessmentUpsertReq();
    req.setId(id);
    req.setName(name);
    req.setType(type);
    req.setRequired(true);
    req.setScope("class");
    req.setStatus("draft");
    req.setTestType(type);
    req.setTestId(paperId);
    req.setTestName(paperName);
    req.setStartAt(startAt);
    req.setEndAt(endAt);
    req.setNeedMarking(needMarking);
    req.setParticipants(objectMapper.createArrayNode());
    ObjectNode raw = objectMapper.createObjectNode();
    raw.put("maxAttempts", 1);
    raw.put("attemptStrategy", "last");
    raw.put("viewPolicy", "after_publish");
    raw.put("scoreStatus", "unpublished");
    raw.put("runStatus", "draft");
    raw.put("status", "draft");
    raw.put("startAt", startAt);
    raw.put("endAt", endAt);
    req.setRaw(raw);
    assessmentService.upsert(req);

    cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity r = new cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity();
    r.setRuleType("class");
    r.setRefId(classId);
    List<cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeRuleEntity> rules = new ArrayList<>();
    rules.add(r);
    int v = scopeService.replaceRulesNewVersion(id, "admin", rules);
    scopeService.snapshotRoster(id, v);
    scopeService.lockScopeVersion(id, v);
    assessmentService.updateStatus(id, "in_progress");
  }

  private void submitAttemptsForObjective(String assessmentId) {
    AttemptSubmitReq a1 = new AttemptSubmitReq();
    a1.setUserId("stu-001");
    a1.setResponses(respArray(
        resp("q-pap-001", "A"),
        resp("q-pap-002", "正确"),
        resp("q-pap-003", "A,B"),
        resp("q-pap-004", "waf")
    ));
    assessmentService.submitAttempt(assessmentId, a1);

    AttemptSubmitReq a2 = new AttemptSubmitReq();
    a2.setUserId("stu-002");
    a2.setResponses(respArray(
        resp("q-pap-001", "B"),
        resp("q-pap-002", "错误"),
        resp("q-pap-003", "A"),
        resp("q-pap-004", "xss")
    ));
    assessmentService.submitAttempt(assessmentId, a2);
  }

  private void submitAttemptsForSubjective(String assessmentId) {
    AttemptSubmitReq a1 = new AttemptSubmitReq();
    a1.setUserId("stu-004");
    a1.setResponses(respArray(
        resp("q-pap2-001", "B"),
        resp("q-pap2-002", "输出编码/输入校验/安全策略；验证：构造 payload、回归测试、检查 CSP。")
    ));
    assessmentService.submitAttempt(assessmentId, a1);
  }

  private ArrayNode respArray(ObjectNode... rows) {
    ArrayNode a = objectMapper.createArrayNode();
    for (ObjectNode r : rows) a.add(r);
    return a;
  }

  private ObjectNode resp(String qid, String value) {
    ObjectNode o = objectMapper.createObjectNode();
    o.put("questionId", qid);
    o.put("value", value);
    return o;
  }

  private void seedReportInstance(Long templateId) {
    ObjectNode r = objectMapper.createObjectNode();
    r.put("id", "rep-demo-001");
    r.put("templateId", templateId == null ? 0 : templateId);
    r.put("name", "岗位技能测评报告：数据分析（演示）");
    r.put("type", "job");
    r.put("dimension", "personal");
    r.put("status", "issued");
    r.put("createdBy", "admin");
    r.put("issuedAt", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now()));
    ArrayNode recipients = objectMapper.createArrayNode();
    recipients.add("stu-001");
    r.set("recipients", recipients);
    ArrayNode issueRecords = objectMapper.createArrayNode();
    ObjectNode rec = objectMapper.createObjectNode();
    rec.put("studentId", "stu-001");
    rec.put("issuedAt", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now()));
    issueRecords.add(rec);
    r.set("issueRecords", issueRecords);
    r.put("studentId", "stu-001");
    r.put("isBatch", false);
    r.put("archived", false);
    r.put("hiddenInList", false);
    ObjectNode payload = r.deepCopy();
    ObjectNode computed = objectMapper.createObjectNode();
    computed.put("aiComment", "整体表现良好，建议在薄弱点做 1-2 周专项训练后复测。");
    payload.set("computedTexts", computed);
    payload.put("title", "岗位技能测评报告");
    payload.put("createdAt", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now()));
    payload.put("assessmentId", "am-demo-003");
    r.setAll(payload);
    reportInstanceService.upsert(r);
  }

  private void resetInternal(ObjectNode out) {
    markingRecordMapper.delete(Wrappers.lambdaQuery(MarkingRecordEntity.class));
    markingTaskMapper.delete(Wrappers.lambdaQuery(MarkingTaskEntity.class));
    wrongItemMapper.delete(Wrappers.lambdaQuery(cn.zhijiaoqiao.cppt.domain.entity.WrongItemEntity.class));
    attemptMapper.delete(Wrappers.lambdaQuery(AttemptEntity.class));
    assessmentParticipantMapper.delete(Wrappers.lambdaQuery(AssessmentParticipantEntity.class));
    assessmentScopeRuleMapper.delete(Wrappers.lambdaQuery(AssessmentScopeRuleEntity.class));
    assessmentScopeVersionMapper.delete(Wrappers.lambdaQuery(AssessmentScopeVersionEntity.class));
    assessmentMapper.delete(Wrappers.lambdaQuery(AssessmentEntity.class));
    paperMapper.delete(Wrappers.lambdaQuery(PaperEntity.class));
    homeworkMapper.delete(Wrappers.lambdaQuery(HomeworkEntity.class));
    questionMapper.delete(Wrappers.lambdaQuery(QuestionEntity.class));
    libraryFolderMapper.delete(Wrappers.lambdaQuery(LibraryFolderEntity.class));
    libraryGroupMapper.delete(Wrappers.lambdaQuery(LibraryGroupEntity.class));
    reportInstanceMapper.delete(Wrappers.lambdaQuery(ReportInstanceEntity.class));
    reportTemplateComponentMapper.delete(Wrappers.lambdaQuery(ReportTemplateComponentEntity.class));
    reportTemplateMapper.delete(Wrappers.lambdaQuery(ReportTemplateEntity.class));
    jobModelAbilityMapper.delete(Wrappers.lambdaQuery(JobModelAbilityEntity.class));
    jobModelVersionMapper.delete(Wrappers.lambdaQuery(JobModelVersionEntity.class));
    jobModelMapper.delete(Wrappers.lambdaQuery(JobModelEntity.class));
    userOrgProfileMapper.delete(Wrappers.lambdaQuery(UserOrgProfileEntity.class));
    userAccountMapper.delete(Wrappers.lambdaQuery(UserAccountEntity.class));
    orgClassMapper.delete(Wrappers.lambdaQuery(OrgClassEntity.class));
    orgMajorMapper.delete(Wrappers.lambdaQuery(OrgMajorEntity.class));
    orgCollegeMapper.delete(Wrappers.lambdaQuery(OrgCollegeEntity.class));
    out.put("reset", true);
  }
}
