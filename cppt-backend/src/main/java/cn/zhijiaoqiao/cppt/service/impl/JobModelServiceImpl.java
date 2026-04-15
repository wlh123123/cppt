package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.JobModelAbilityEntity;
import cn.zhijiaoqiao.cppt.domain.entity.JobModelEntity;
import cn.zhijiaoqiao.cppt.domain.entity.JobModelVersionEntity;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelAbilityDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelListItemDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelUpdateReq;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionDetailDto;
import cn.zhijiaoqiao.cppt.dto.jobmodel.JobModelVersionUpdateReq;
import cn.zhijiaoqiao.cppt.mapper.JobModelAbilityMapper;
import cn.zhijiaoqiao.cppt.mapper.JobModelMapper;
import cn.zhijiaoqiao.cppt.mapper.JobModelVersionMapper;
import cn.zhijiaoqiao.cppt.service.JobModelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobModelServiceImpl implements JobModelService {
  private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final JobModelMapper modelMapper;
  private final JobModelVersionMapper versionMapper;
  private final JobModelAbilityMapper abilityMapper;
  private final ObjectMapper objectMapper;

  @Override
  public List<JobModelListItemDto> list(String q, String enabled, String type) {
    LambdaQueryWrapper<JobModelEntity> qw = Wrappers.lambdaQuery(JobModelEntity.class);
    if (q != null && !q.trim().isEmpty()) {
      qw.like(JobModelEntity::getName, q.trim());
    }
    if (type != null && !type.trim().isEmpty() && !"all".equalsIgnoreCase(type)) {
      qw.eq(JobModelEntity::getModelType, type.trim());
    }
    if (enabled != null && !enabled.trim().isEmpty() && !"all".equalsIgnoreCase(enabled)) {
      qw.eq(JobModelEntity::getEnabled, "true".equalsIgnoreCase(enabled) || "1".equals(enabled) ? 1 : 0);
    }
    qw.orderByDesc(JobModelEntity::getUpdatedAt);
    List<JobModelEntity> models = modelMapper.selectList(qw);

    List<JobModelListItemDto> out = new ArrayList<>();
    for (JobModelEntity m : models) {
      JobModelVersionEntity v = versionMapper.selectOne(Wrappers.lambdaQuery(JobModelVersionEntity.class)
          .eq(JobModelVersionEntity::getModelId, m.getId())
          .orderByDesc(JobModelVersionEntity::getId)
          .last("limit 1"));
      Integer count = 0;
      if (v != null) {
        Long c = abilityMapper.selectCount(Wrappers.lambdaQuery(JobModelAbilityEntity.class)
            .eq(JobModelAbilityEntity::getVersionId, v.getId())
            .eq(JobModelAbilityEntity::getActive, 1));
        count = c == null ? 0 : c.intValue();
      }
      JobModelListItemDto dto = new JobModelListItemDto();
      dto.setId(m.getId());
      dto.setName(m.getName());
      dto.setVersion(v == null ? null : v.getVersionNo());
      dto.setCount(count);
      dto.setEnabled(Objects.equals(m.getEnabled(), 1));
      dto.setDate(m.getCreatedAt() == null ? null : D.format(m.getCreatedAt()));
      dto.setUpdatedAt(m.getUpdatedAt() == null ? null : D.format(m.getUpdatedAt()));
      dto.setCreator("Admin");
      dto.setProfession("auto");
      dto.setSource(m.getModelType());
      dto.setDataMode("editable");
      dto.setVersionId(v == null ? null : v.getId());
      out.add(dto);
    }
    return out;
  }

  @Override
  @Transactional
  public JobModelVersionDetailDto createModel(String name, String jobId, String jobName, String modelType, String versionNo, Boolean enabled,
      List<JobModelAbilityDto> abilities) {
    ensureSeeded();
    String mName = name == null ? "" : name.trim();
    if (mName.isEmpty()) {
      mName = "岗位模型";
    }
    String type = (modelType == null || modelType.trim().isEmpty()) ? "custom" : modelType.trim();
    String vNo = (versionNo == null || versionNo.trim().isEmpty()) ? "v1.0" : versionNo.trim();

    JobModelEntity m = new JobModelEntity();
    m.setName(mName);
    m.setJobName(jobName == null ? null : jobName.trim());
    m.setModelType(type);
    m.setEnabled(Boolean.FALSE.equals(enabled) ? 0 : 1);
    modelMapper.insert(m);

    JobModelVersionEntity v = new JobModelVersionEntity();
    v.setModelId(m.getId());
    v.setVersionNo(vNo);
    v.setEnabled(Boolean.FALSE.equals(enabled) ? 0 : 1);
    versionMapper.insert(v);

    List<JobModelAbilityDto> rows = abilities;
    if (rows == null || rows.isEmpty()) {
      if ("standard".equalsIgnoreCase(type)) {
        SeedModel seed = (jobId != null && jobId.contains("003")) ? seedBigdata() : seedAuto();
        rows = seed.abilities.stream().map(a -> {
          JobModelAbilityDto d = new JobModelAbilityDto();
          d.setAbilityId(a.abilityCode);
          d.setDim(a.dim);
          d.setName(a.name);
          d.setImportance(a.importance);
          d.setWeight(a.weight == null ? null : a.weight.doubleValue());
          d.setPLabel(a.pLabel);
          d.setP(a.p == null ? null : a.p.doubleValue());
          d.setRLabel(a.rLabel);
          d.setR(a.r == null ? null : a.r.doubleValue());
          d.setAi(a.ai == null ? null : a.ai.doubleValue());
          d.setManual(a.manual == null ? null : a.manual.doubleValue());
          d.setActive(a.active);
          d.setUserAdded(true);
          d.setImportanceLocked(false);
          return d;
        }).collect(Collectors.toList());
      } else {
        JobModelAbilityDto d = new JobModelAbilityDto();
        d.setAbilityId("custom-001");
        d.setDim("综合素质");
        d.setName("默认能力点");
        d.setImportance(3);
        d.setWeight(100.0);
        d.setManual(100.0);
        d.setAi(100.0);
        d.setActive(true);
        d.setUserAdded(true);
        d.setImportanceLocked(false);
        List<JobModelAbilityDto> only = new ArrayList<>();
        only.add(d);
        rows = only;
      }
    }

    validateWeights(rows);
    int sortNo = 1;
    for (JobModelAbilityDto a : rows) {
      if (a == null) {
        continue;
      }
      String code = a.getAbilityId() == null ? "" : a.getAbilityId().trim();
      String dim = a.getDim() == null ? "" : a.getDim().trim();
      String aname = a.getName() == null ? "" : a.getName().trim();
      if (code.isEmpty() || dim.isEmpty() || aname.isEmpty()) {
        continue;
      }
      JobModelAbilityEntity e = new JobModelAbilityEntity();
      e.setVersionId(v.getId());
      e.setSortNo(sortNo++);
      e.setAbilityCode(code);
      e.setDim(dim);
      e.setName(aname);
      e.setImportance(a.getImportance() == null ? 3 : a.getImportance());
      e.setWeight(toBd(a.getWeight(), 0.0, 2));
      e.setPLabel(emptyToNull(a.getPLabel()));
      e.setP(toBd(a.getP(), null, 3));
      e.setRLabel(emptyToNull(a.getRLabel()));
      e.setR(toBd(a.getR(), null, 3));
      e.setAi(toBd(a.getAi(), null, 2));
      e.setManual(toBd(a.getManual(), null, 2));
      e.setActive(Boolean.FALSE.equals(a.getActive()) ? 0 : 1);
      e.setUserAdded(Boolean.TRUE.equals(a.getUserAdded()) ? 1 : 0);
      e.setImportanceLocked(Boolean.TRUE.equals(a.getImportanceLocked()) ? 1 : 0);
      abilityMapper.insert(e);
    }
    return getVersion(v.getId());
  }

  @Override
  @Transactional
  public void updateModel(Long modelId, JobModelUpdateReq req) {
    if (modelId == null || req == null) {
      return;
    }
    JobModelEntity m = modelMapper.selectById(modelId);
    if (m == null) {
      return;
    }
    if (req.getName() != null && !req.getName().trim().isEmpty()) {
      m.setName(req.getName().trim());
    }
    if (req.getJobName() != null && !req.getJobName().trim().isEmpty()) {
      m.setJobName(req.getJobName().trim());
    }
    if (req.getModelType() != null && !req.getModelType().trim().isEmpty()) {
      m.setModelType(req.getModelType().trim());
    }
    if (req.getEnabled() != null) {
      m.setEnabled(Boolean.TRUE.equals(req.getEnabled()) ? 1 : 0);
    }
    modelMapper.updateById(m);
  }

  @Override
  @Transactional
  public Long copyModel(Long fromModelId, String name, String versionNo) {
    if (fromModelId == null) {
      return null;
    }
    JobModelEntity src = modelMapper.selectById(fromModelId);
    if (src == null) {
      return null;
    }
    JobModelVersionEntity srcV = versionMapper.selectOne(Wrappers.lambdaQuery(JobModelVersionEntity.class)
        .eq(JobModelVersionEntity::getModelId, fromModelId)
        .orderByDesc(JobModelVersionEntity::getId)
        .last("limit 1"));
    if (srcV == null) {
      return null;
    }
    List<JobModelAbilityEntity> srcAbilities = abilityMapper.selectList(Wrappers.lambdaQuery(JobModelAbilityEntity.class)
        .eq(JobModelAbilityEntity::getVersionId, srcV.getId())
        .orderByAsc(JobModelAbilityEntity::getSortNo)
        .orderByAsc(JobModelAbilityEntity::getId));

    JobModelEntity dst = new JobModelEntity();
    dst.setName((name == null || name.trim().isEmpty()) ? src.getName() : name.trim());
    dst.setJobName(src.getJobName());
    dst.setModelType(src.getModelType());
    dst.setEnabled(src.getEnabled());
    modelMapper.insert(dst);

    JobModelVersionEntity dstV = new JobModelVersionEntity();
    dstV.setModelId(dst.getId());
    dstV.setVersionNo((versionNo == null || versionNo.trim().isEmpty()) ? srcV.getVersionNo() : versionNo.trim());
    dstV.setEnabled(srcV.getEnabled());
    dstV.setInterestProfileJson(srcV.getInterestProfileJson());
    versionMapper.insert(dstV);

    int sortNo = 1;
    for (JobModelAbilityEntity a : srcAbilities) {
      JobModelAbilityEntity e = new JobModelAbilityEntity();
      e.setVersionId(dstV.getId());
      e.setSortNo(sortNo++);
      e.setAbilityCode(a.getAbilityCode());
      e.setDim(a.getDim());
      e.setName(a.getName());
      e.setImportance(a.getImportance());
      e.setWeight(a.getWeight());
      e.setPLabel(a.getPLabel());
      e.setP(a.getP());
      e.setRLabel(a.getRLabel());
      e.setR(a.getR());
      e.setAi(a.getAi());
      e.setManual(a.getManual());
      e.setActive(a.getActive());
      e.setUserAdded(a.getUserAdded());
      e.setImportanceLocked(a.getImportanceLocked());
      abilityMapper.insert(e);
    }
    return dst.getId();
  }

  @Override
  @Transactional
  public void deleteModel(Long modelId) {
    if (modelId == null) {
      return;
    }
    List<JobModelVersionEntity> versions = versionMapper.selectList(Wrappers.lambdaQuery(JobModelVersionEntity.class)
        .eq(JobModelVersionEntity::getModelId, modelId));
    for (JobModelVersionEntity v : versions) {
      abilityMapper.delete(Wrappers.lambdaQuery(JobModelAbilityEntity.class)
          .eq(JobModelAbilityEntity::getVersionId, v.getId()));
      versionMapper.deleteById(v.getId());
    }
    modelMapper.deleteById(modelId);
  }

  @Override
  public JobModelVersionDetailDto getVersion(Long versionId) {
    if (versionId == null) {
      return null;
    }
    JobModelVersionEntity v = versionMapper.selectById(versionId);
    if (v == null) {
      return null;
    }
    JobModelEntity m = modelMapper.selectById(v.getModelId());
    List<JobModelAbilityEntity> abilities = abilityMapper.selectList(Wrappers.lambdaQuery(JobModelAbilityEntity.class)
        .eq(JobModelAbilityEntity::getVersionId, versionId)
        .orderByAsc(JobModelAbilityEntity::getSortNo)
        .orderByAsc(JobModelAbilityEntity::getId));

    JobModelVersionDetailDto dto = new JobModelVersionDetailDto();
    dto.setModelId(v.getModelId());
    dto.setVersionId(v.getId());
    dto.setModelName(m == null ? null : m.getName());
    dto.setJobName(m == null ? null : m.getJobName());
    dto.setVersionNo(v.getVersionNo());
    dto.setEnabled(Objects.equals(v.getEnabled(), 1));
    try {
      if (v.getInterestProfileJson() != null && !v.getInterestProfileJson().trim().isEmpty()) {
        JsonNode ip = objectMapper.readTree(v.getInterestProfileJson());
        dto.setInterestProfile(ip);
      }
    } catch (Exception ignored) {
    }
    dto.setAbilityCount(abilities.size());
    dto.setAbilities(abilities.stream().map(this::toAbilityDto).collect(Collectors.toList()));
    return dto;
  }

  @Override
  @Transactional
  public JobModelVersionDetailDto updateVersion(Long versionId, JobModelVersionUpdateReq req) {
    JobModelVersionEntity v = versionMapper.selectById(versionId);
    if (v == null) {
      return null;
    }
    JobModelEntity m = modelMapper.selectById(v.getModelId());
    if (m != null) {
      if (req.getModelName() != null && !req.getModelName().trim().isEmpty()) {
        m.setName(req.getModelName().trim());
      }
      if (req.getJobName() != null && !req.getJobName().trim().isEmpty()) {
        m.setJobName(req.getJobName().trim());
      }
      modelMapper.updateById(m);
    }
    if (req.getVersionNo() != null && !req.getVersionNo().trim().isEmpty()) {
      v.setVersionNo(req.getVersionNo().trim());
    }
    if (req.getEnabled() != null) {
      v.setEnabled(Boolean.TRUE.equals(req.getEnabled()) ? 1 : 0);
    }
    // 需求文档 5.1.4.2：岗位兴趣画像（RIASEC）落库到版本维度，作为报告/推荐等功能的统一数据源。
    if (req.getInterestProfile() != null && !req.getInterestProfile().isNull()) {
      v.setInterestProfileJson(req.getInterestProfile().toString());
    }
    versionMapper.updateById(v);

    validateWeights(req.getAbilities());

    abilityMapper.delete(Wrappers.lambdaQuery(JobModelAbilityEntity.class).eq(JobModelAbilityEntity::getVersionId, versionId));
    int sortNo = 1;
    for (JobModelAbilityDto a : req.getAbilities()) {
      if (a == null) {
        continue;
      }
      String code = a.getAbilityId() == null ? "" : a.getAbilityId().trim();
      String dim = a.getDim() == null ? "" : a.getDim().trim();
      String name = a.getName() == null ? "" : a.getName().trim();
      if (code.isEmpty() || dim.isEmpty() || name.isEmpty()) {
        continue;
      }
      JobModelAbilityEntity e = new JobModelAbilityEntity();
      e.setVersionId(versionId);
      e.setSortNo(sortNo++);
      e.setAbilityCode(code);
      e.setDim(dim);
      e.setName(name);
      e.setImportance(a.getImportance() == null ? 3 : a.getImportance());
      e.setWeight(toBd(a.getWeight(), 0.0, 2));
      e.setPLabel(emptyToNull(a.getPLabel()));
      e.setP(toBd(a.getP(), null, 3));
      e.setRLabel(emptyToNull(a.getRLabel()));
      e.setR(toBd(a.getR(), null, 3));
      e.setAi(toBd(a.getAi(), null, 2));
      e.setManual(toBd(a.getManual(), null, 2));
      e.setActive(Boolean.FALSE.equals(a.getActive()) ? 0 : 1);
      e.setUserAdded(Boolean.TRUE.equals(a.getUserAdded()) ? 1 : 0);
      e.setImportanceLocked(Boolean.TRUE.equals(a.getImportanceLocked()) ? 1 : 0);
      abilityMapper.insert(e);
    }
    return getVersion(versionId);
  }

  @Override
  @Transactional
  public void ensureSeeded() {
    Long count = modelMapper.selectCount(Wrappers.lambdaQuery(JobModelEntity.class));
    if (count != null && count > 0) {
      return;
    }

    SeedModel a = seedAuto();
    insertSeed(a);

    SeedModel b = seedBigdata();
    insertSeed(b);
  }

  private void insertSeed(SeedModel sm) {
    JobModelEntity m = new JobModelEntity();
    m.setName(sm.name);
    m.setJobName(sm.jobName);
    m.setModelType(sm.modelType);
    m.setEnabled(sm.enabled ? 1 : 0);
    modelMapper.insert(m);

    JobModelVersionEntity v = new JobModelVersionEntity();
    v.setModelId(m.getId());
    v.setVersionNo(sm.versionNo);
    v.setEnabled(sm.enabled ? 1 : 0);
    versionMapper.insert(v);

    int sortNo = 1;
    for (SeedAbility sa : sm.abilities) {
      JobModelAbilityEntity e = new JobModelAbilityEntity();
      e.setVersionId(v.getId());
      e.setSortNo(sortNo++);
      e.setAbilityCode(sa.abilityCode);
      e.setDim(sa.dim);
      e.setName(sa.name);
      e.setImportance(sa.importance);
      e.setWeight(sa.weight);
      e.setPLabel(sa.pLabel);
      e.setP(sa.p);
      e.setRLabel(sa.rLabel);
      e.setR(sa.r);
      e.setAi(sa.ai);
      e.setManual(sa.manual);
      e.setActive(sa.active ? 1 : 0);
      e.setUserAdded(sa.userAdded ? 1 : 0);
      e.setImportanceLocked(sa.importanceLocked ? 1 : 0);
      abilityMapper.insert(e);
    }
  }

  private JobModelAbilityDto toAbilityDto(JobModelAbilityEntity e) {
    JobModelAbilityDto d = new JobModelAbilityDto();
    d.setAbilityId(e.getAbilityCode());
    d.setDim(e.getDim());
    d.setName(e.getName());
    d.setImportance(e.getImportance());
    d.setWeight(e.getWeight() == null ? null : e.getWeight().doubleValue());
    d.setPLabel(e.getPLabel());
    d.setP(e.getP() == null ? null : e.getP().doubleValue());
    d.setRLabel(e.getRLabel());
    d.setR(e.getR() == null ? null : e.getR().doubleValue());
    d.setAi(e.getAi() == null ? null : e.getAi().doubleValue());
    d.setManual(e.getManual() == null ? null : e.getManual().doubleValue());
    d.setActive(Objects.equals(e.getActive(), 1));
    d.setUserAdded(Objects.equals(e.getUserAdded(), 1));
    d.setImportanceLocked(Objects.equals(e.getImportanceLocked(), 1));
    return d;
  }

  private static void validateWeights(List<JobModelAbilityDto> abilities) {
    if (abilities == null) {
      return;
    }
    BigDecimal sum = BigDecimal.ZERO;
    for (JobModelAbilityDto a : abilities) {
      if (a == null) continue;
      if (Boolean.FALSE.equals(a.getActive())) continue;
      BigDecimal w = toBd(a.getWeight(), 0.0, 2);
      sum = sum.add(w);
    }
    BigDecimal diff = sum.subtract(new BigDecimal("100.00")).abs();
    if (diff.compareTo(new BigDecimal("0.50")) > 0) {
      throw new IllegalArgumentException("权重总和需为 100，当前为：" + sum.stripTrailingZeros().toPlainString());
    }
  }

  private static BigDecimal toBd(Double v, Double defaultV, int scale) {
    if (v == null) {
      if (defaultV == null) return null;
      return BigDecimal.valueOf(defaultV).setScale(scale, RoundingMode.HALF_UP);
    }
    return BigDecimal.valueOf(v).setScale(scale, RoundingMode.HALF_UP);
  }

  private static String emptyToNull(String s) {
    if (s == null) return null;
    String t = s.trim();
    return t.isEmpty() ? null : t;
  }

  private static class SeedModel {
    private final String name;
    private final String jobName;
    private final String modelType;
    private final String versionNo;
    private final boolean enabled;
    private final List<SeedAbility> abilities;

    private SeedModel(String name, String jobName, String modelType, String versionNo, boolean enabled, List<SeedAbility> abilities) {
      this.name = name;
      this.jobName = jobName;
      this.modelType = modelType;
      this.versionNo = versionNo;
      this.enabled = enabled;
      this.abilities = abilities;
    }
  }

  private static class SeedAbility {
    private final String abilityCode;
    private final String dim;
    private final String name;
    private final int importance;
    private final BigDecimal weight;
    private final String pLabel;
    private final BigDecimal p;
    private final String rLabel;
    private final BigDecimal r;
    private final BigDecimal ai;
    private final BigDecimal manual;
    private final boolean active;
    private final boolean userAdded;
    private final boolean importanceLocked;

    private SeedAbility(String abilityCode, String dim, String name, int importance, BigDecimal weight, String pLabel, BigDecimal p, String rLabel, BigDecimal r, BigDecimal ai, BigDecimal manual) {
      this(abilityCode, dim, name, importance, weight, pLabel, p, rLabel, r, ai, manual, true, false, false);
    }

    private SeedAbility(String abilityCode, String dim, String name, int importance, BigDecimal weight, String pLabel, BigDecimal p, String rLabel, BigDecimal r, BigDecimal ai, BigDecimal manual, boolean active, boolean userAdded, boolean importanceLocked) {
      this.abilityCode = abilityCode;
      this.dim = dim;
      this.name = name;
      this.importance = importance;
      this.weight = weight;
      this.pLabel = pLabel;
      this.p = p;
      this.rLabel = rLabel;
      this.r = r;
      this.ai = ai;
      this.manual = manual;
      this.active = active;
      this.userAdded = userAdded;
      this.importanceLocked = importanceLocked;
    }
  }

  private static SeedModel seedAuto() {
    List<SeedAbility> list = new ArrayList<>();
    BigDecimal unit = new BigDecimal("4.17");
    String[] dims = new String[] {"工具要求", "技术技能", "综合素质"};
    String[][] names = new String[][] {
        {"售后服务跟踪与跟进", "工单系统使用与记录", "维修资料查询与归档", "配件订购与库存跟踪", "车辆交付与质量确认", "客户回访与满意度跟进"},
        {"专业知识与技能", "车辆检测与评价", "故障现象沟通与复现", "常见故障初步判断", "维修流程理解与协调", "维修进度跟踪与反馈", "质检标准理解与执行", "稀有车型发动机调校"},
        {"服务礼仪规范", "客户关系维护", "问题解决与应对", "沟通协调能力", "跨部门协作与推进", "压力管理与情绪控制", "安全规范与风险提示", "时间管理与效率提升", "投诉处理与安抚技巧", "成本意识与透明报价"}
    };
    int idx = 1;
    BigDecimal sum = BigDecimal.ZERO;
    for (int d = 0; d < dims.length; d++) {
      for (int i = 0; i < names[d].length; i++) {
        if (idx > 24) break;
        BigDecimal w = unit;
        if (idx == 24) {
          w = new BigDecimal("100.00").subtract(sum).setScale(2, RoundingMode.HALF_UP);
        }
        sum = sum.add(w);
        list.add(new SeedAbility(
            "auto-" + String.format("%03d", idx),
            dims[d],
            names[d][i],
            3,
            w,
            (idx % 5 == 0) ? "必备" : "核心",
            new BigDecimal((idx % 5 == 0) ? "0.850" : "0.550"),
            (idx % 4 == 0) ? "专家" : "精通",
            new BigDecimal((idx % 4 == 0) ? "0.850" : "0.640"),
            w,
            w
        ));
        idx++;
      }
    }
    return new SeedModel("汽车维修接待员岗位模型", "汽车维修接待员", "standard", "v1.0", true, list);
  }

  private static SeedModel seedBigdata() {
    List<SeedAbility> list = new ArrayList<>();
    BigDecimal unit = new BigDecimal("5.00");
    String[][] dims = new String[][] {
        {"数据处理", "数据采集与清洗"},
        {"数据处理", "Pandas数据处理"},
        {"数据处理", "SQL查询与优化"},
        {"数据处理", "数据质量校验"},
        {"数据处理", "ETL流程设计"},
        {"数据分析", "指标体系构建"},
        {"数据分析", "统计分析方法"},
        {"数据分析", "可视化报表制作"},
        {"数据分析", "业务问题拆解"},
        {"数据分析", "A/B测试基础"},
        {"工程实践", "数据仓库建模"},
        {"工程实践", "任务调度与监控"},
        {"工程实践", "日志分析与告警"},
        {"工程实践", "接口联调与数据对接"},
        {"工程实践", "权限与安全合规"},
        {"综合素质", "沟通协作能力"},
        {"综合素质", "需求理解与澄清"},
        {"综合素质", "文档规范与复盘"},
        {"综合素质", "问题定位与排障"},
        {"综合素质", "时间管理与推进"}
    };
    int idx = 1;
    for (String[] it : dims) {
      list.add(new SeedAbility(
          "bigdata-" + String.format("%03d", idx),
          it[0],
          it[1],
          3,
          unit,
          (idx % 4 == 0) ? "罕见" : ((idx % 2 == 0) ? "必备" : "核心"),
          new BigDecimal((idx % 4 == 0) ? "0.320" : ((idx % 2 == 0) ? "0.850" : "0.550")),
          (idx % 3 == 0) ? "专家" : "精通",
          new BigDecimal((idx % 3 == 0) ? "0.850" : "0.640"),
          unit,
          unit
      ));
      idx++;
    }
    return new SeedModel("大数据技术专业岗位模型", "大数据技术", "custom", "v2.1", false, list);
  }
}
