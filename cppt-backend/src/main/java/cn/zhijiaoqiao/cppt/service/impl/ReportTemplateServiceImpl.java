package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.ReportTemplateComponentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.ReportTemplateEntity;
import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateComponentDto;
import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateDto;
import cn.zhijiaoqiao.cppt.dto.report.ReportTemplateUpdateReq;
import cn.zhijiaoqiao.cppt.mapper.ReportTemplateComponentMapper;
import cn.zhijiaoqiao.cppt.mapper.ReportTemplateMapper;
import cn.zhijiaoqiao.cppt.service.ReportTemplateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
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
public class ReportTemplateServiceImpl implements ReportTemplateService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final ReportTemplateMapper templateMapper;
  private final ReportTemplateComponentMapper componentMapper;

  @Override
  public List<ReportTemplateDto> list(String type, String dimension, String q) {
    LambdaQueryWrapper<ReportTemplateEntity> qw = Wrappers.lambdaQuery(ReportTemplateEntity.class);
    if (type != null && !type.isEmpty() && !"all".equalsIgnoreCase(type)) {
      qw.eq(ReportTemplateEntity::getType, type);
    }
    if (dimension != null && !dimension.isEmpty() && !"all".equalsIgnoreCase(dimension)) {
      qw.eq(ReportTemplateEntity::getDimension, dimension);
    }
    if (q != null && !q.trim().isEmpty()) {
      qw.like(ReportTemplateEntity::getName, q.trim());
    }
    qw.orderByDesc(ReportTemplateEntity::getIsDefault).orderByDesc(ReportTemplateEntity::getUpdatedAt);
    List<ReportTemplateEntity> list = templateMapper.selectList(qw);
    return list.stream().map(this::toDtoWithoutComponents).collect(Collectors.toList());
  }

  @Override
  public ReportTemplateDto get(Long id) {
    ReportTemplateEntity t = templateMapper.selectById(id);
    if (t == null) {
      return null;
    }
    List<ReportTemplateComponentEntity> comps = componentMapper.selectList(
        Wrappers.lambdaQuery(ReportTemplateComponentEntity.class)
            .eq(ReportTemplateComponentEntity::getTemplateId, id)
            .orderByAsc(ReportTemplateComponentEntity::getSortNo)
            .orderByAsc(ReportTemplateComponentEntity::getId)
    );
    return toDto(t, comps);
  }

  @Override
  @Transactional
  public ReportTemplateDto create(String name, String type, String dimension) {
    String n = name == null ? "" : name.trim();
    String t = type == null ? "" : type.trim();
    String d = dimension == null ? "" : dimension.trim();
    if (n.isEmpty() || t.isEmpty() || d.isEmpty()) {
      return null;
    }

    ReportTemplateEntity e = new ReportTemplateEntity();
    e.setName(n);
    e.setType(t);
    e.setDimension(d);
    e.setIsDefault(0);
    templateMapper.insert(e);

    SeedTemplate seed = buildSeeds().stream()
        .filter(x -> x.type.equals(t) && x.dimension.equals(d))
        .findFirst()
        .orElse(null);
    if (seed != null) {
      int sortNo = 1;
      for (SeedComponent sc : seed.components) {
        ReportTemplateComponentEntity c = new ReportTemplateComponentEntity();
        c.setTemplateId(e.getId());
        c.setSortNo(sortNo++);
        c.setDefId(sc.defId);
        c.setTitle(sc.title);
        c.setDescription(sc.desc);
        c.setTheme(sc.theme);
        c.setChart(sc.chart);
        c.setHidden(sc.hidden ? 1 : 0);
        componentMapper.insert(c);
      }
    }
    return get(e.getId());
  }

  @Override
  @Transactional
  public ReportTemplateDto update(Long id, ReportTemplateUpdateReq req) {
    ReportTemplateEntity t = templateMapper.selectById(id);
    if (t == null) {
      return null;
    }
    if (req.getName() != null && !req.getName().trim().isEmpty()) {
      t.setName(req.getName().trim());
      templateMapper.updateById(t);
    }

    componentMapper.delete(Wrappers.lambdaQuery(ReportTemplateComponentEntity.class)
        .eq(ReportTemplateComponentEntity::getTemplateId, id));

    List<ReportTemplateComponentEntity> newComps = new ArrayList<>();
    int sort = 1;
    for (ReportTemplateComponentDto c : req.getComponents()) {
      if (c == null || c.getDefId() == null || c.getDefId().trim().isEmpty()) {
        continue;
      }
      ReportTemplateComponentEntity e = new ReportTemplateComponentEntity();
      e.setTemplateId(id);
      e.setSortNo(sort++);
      e.setDefId(c.getDefId().trim());
      e.setTitle(emptyToNull(c.getTitle()));
      e.setDescription(emptyToNull(c.getDesc()));
      e.setTheme(emptyToNull(c.getTheme()));
      e.setChart(emptyToNull(c.getChart()));
      e.setHidden(Boolean.TRUE.equals(c.getHidden()) ? 1 : 0);
      newComps.add(e);
    }
    for (ReportTemplateComponentEntity e : newComps) {
      componentMapper.insert(e);
    }
    return get(id);
  }

  @Override
  @Transactional
  public void setDefault(Long id) {
    ReportTemplateEntity t = templateMapper.selectById(id);
    if (t == null) {
      return;
    }
    templateMapper.update(null, Wrappers.lambdaUpdate(ReportTemplateEntity.class)
        .set(ReportTemplateEntity::getIsDefault, 0)
        .eq(ReportTemplateEntity::getType, t.getType())
        .eq(ReportTemplateEntity::getDimension, t.getDimension()));
    t.setIsDefault(1);
    templateMapper.updateById(t);
  }

  @Override
  @Transactional
  public void cancelDefault(Long id) {
    if (id == null) {
      return;
    }
    ReportTemplateEntity t = templateMapper.selectById(id);
    if (t == null) {
      return;
    }
    t.setIsDefault(0);
    templateMapper.updateById(t);
  }

  @Override
  @Transactional
  public void delete(Long id) {
    if (id == null) {
      return;
    }
    ReportTemplateEntity t = templateMapper.selectById(id);
    if (t == null) {
      return;
    }
    componentMapper.delete(Wrappers.lambdaQuery(ReportTemplateComponentEntity.class)
        .eq(ReportTemplateComponentEntity::getTemplateId, id));
    templateMapper.deleteById(id);
  }

  @Override
  @Transactional
  public void ensureSeeded() {
    Long count = templateMapper.selectCount(Wrappers.lambdaQuery(ReportTemplateEntity.class));
    if (count != null && count > 0) {
      return;
    }
    List<SeedTemplate> seeds = buildSeeds();
    for (SeedTemplate st : seeds) {
      ReportTemplateEntity t = new ReportTemplateEntity();
      t.setName(st.name);
      t.setType(st.type);
      t.setDimension(st.dimension);
      t.setIsDefault(st.isDefault ? 1 : 0);
      templateMapper.insert(t);
      long templateId = t.getId();
      int sortNo = 1;
      for (SeedComponent sc : st.components) {
        ReportTemplateComponentEntity c = new ReportTemplateComponentEntity();
        c.setTemplateId(templateId);
        c.setSortNo(sortNo++);
        c.setDefId(sc.defId);
        c.setTitle(sc.title);
        c.setDescription(sc.desc);
        c.setTheme(sc.theme);
        c.setChart(sc.chart);
        c.setHidden(sc.hidden ? 1 : 0);
        componentMapper.insert(c);
      }
    }
  }

  private ReportTemplateDto toDtoWithoutComponents(ReportTemplateEntity t) {
    ReportTemplateDto dto = new ReportTemplateDto();
    dto.setId(t.getId());
    dto.setName(t.getName());
    dto.setType(t.getType());
    dto.setDimension(t.getDimension());
    dto.setIsDefault(Objects.equals(t.getIsDefault(), 1));
    dto.setCreatedAt(t.getCreatedAt() == null ? null : DT.format(t.getCreatedAt()));
    dto.setUpdatedAt(t.getUpdatedAt() == null ? null : DT.format(t.getUpdatedAt()));
    return dto;
  }

  private ReportTemplateDto toDto(ReportTemplateEntity t, List<ReportTemplateComponentEntity> comps) {
    ReportTemplateDto dto = toDtoWithoutComponents(t);
    List<ReportTemplateComponentDto> list = comps.stream()
        .sorted(Comparator.comparing(ReportTemplateComponentEntity::getSortNo, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(ReportTemplateComponentEntity::getId, Comparator.nullsLast(Long::compareTo)))
        .map(c -> {
          ReportTemplateComponentDto d = new ReportTemplateComponentDto();
          d.setId(c.getId());
          d.setDefId(c.getDefId());
          d.setTitle(c.getTitle());
          d.setDesc(c.getDescription());
          d.setTheme(c.getTheme());
          d.setChart(c.getChart());
          d.setHidden(Objects.equals(c.getHidden(), 1));
          return d;
        }).collect(Collectors.toList());
    dto.setComponents(list);
    return dto;
  }

  private static String emptyToNull(String s) {
    if (s == null) {
      return null;
    }
    String t = s.trim();
    return t.isEmpty() ? null : t;
  }

  private static class SeedTemplate {
    private final String name;
    private final String type;
    private final String dimension;
    private final boolean isDefault;
    private final List<SeedComponent> components;

    private SeedTemplate(String name, String type, String dimension, boolean isDefault, List<SeedComponent> components) {
      this.name = name;
      this.type = type;
      this.dimension = dimension;
      this.isDefault = isDefault;
      this.components = components;
    }
  }

  private static class SeedComponent {
    private final String defId;
    private final String title;
    private final String desc;
    private final String theme;
    private final String chart;
    private final boolean hidden;

    private SeedComponent(String defId, String title, String desc) {
      this(defId, title, desc, "default", "auto", false);
    }

    private SeedComponent(String defId, String title, String desc, String theme, String chart, boolean hidden) {
      this.defId = defId;
      this.title = title;
      this.desc = desc;
      this.theme = theme;
      this.chart = chart;
      this.hidden = hidden;
    }
  }

  private static List<SeedTemplate> buildSeeds() {
    List<SeedTemplate> seeds = new ArrayList<>();

    seeds.add(new SeedTemplate(
        "岗位技能测评-个人模板（默认）",
        "job",
        "personal",
        true,
        list(
            c("header", "报告头部信息", "姓名 / 岗位 / 测评信息 / 生成时间"),
            c("jobFitGauge", "岗位胜任度", "胜任度、评级、可信度与维度得分"),
            c("jobFitRank", "岗位胜任排名", "专业/学院范围胜任排名"),
            c("aiComment", "AI综合点评", "综合评价与建议"),
            c("jobRadar", "岗位能力雷达图", "各维度得分对比"),
            c("scoreBars", "各技能维度得分条", "维度得分条形展示"),
            c("wrongList", "个人错题列表", "错题、关联技能与结果"),
            c("improvePlan", "个人提升建议", "3步提升计划"),
            c("privacy", "隐私提示", "报告包含个人信息，请注意保护")
        )
    ));

    seeds.add(new SeedTemplate(
        "岗位技能测评-群体模板（默认）",
        "job",
        "group",
        true,
        list(
            c("header", "报告头部信息", "群体 / 岗位 / 测评信息 / 生成时间"),
            c("jobMajorFit", "专业岗位胜任情况", "按专业统计胜任比例与人数"),
            c("jobCoreSkill", "学院岗位核心技能掌握情况", "核心技能掌握情况统计"),
            c("jobCollegePostFit", "学院岗位胜任情况", "按岗位统计胜任情况"),
            c("jobMajorDim", "各专业岗位技能胜任情况", "按专业对比胜任比例"),
            c("scoreSummary", "班级平均分/最高分/最低分", "群体关键指标与趋势"),
            c("scoreDist", "班级分数段分布", "分数段人数与占比"),
            c("classRadar", "班级整体能力雷达图", "班级整体能力画像"),
            c("wrongTop", "高频错题Top10", "Top10错题与错误率"),
            c("classWeak", "班级共性薄弱技能", "共性短板总结"),
            c("teachAdvice", "班级整体教学/训练建议", "教学训练建议"),
            c("privacy", "隐私提示", "报告包含个人信息，请注意保护")
        )
    ));

    seeds.add(new SeedTemplate(
        "性格测评-个人模板（默认）",
        "personality",
        "personal",
        true,
        list(
            c("header", "报告头部信息", "姓名 / 测评信息 / 生成时间"),
            c("hollandTag", "霍兰德性格类型标签", "类型代码与Top类型"),
            c("hollandRadar", "性格六大维度雷达图", "RIASEC六维得分"),
            c("advantages", "个人优势特质", "优势特质总结"),
            c("improve", "待提升特质", "提升建议"),
            c("career", "适配专业/职业推荐", "推荐方向"),
            c("hollandText", "性格综合解读", "综合解读文字"),
            c("privacy", "隐私提示", "报告包含个人信息，请注意保护")
        )
    ));

    seeds.add(new SeedTemplate(
        "性格测评-群体模板（默认）",
        "personality",
        "group",
        true,
        list(
            c("header", "报告头部信息", "群体 / 测评信息 / 生成时间"),
            c("hollandCount", "霍兰德六类型人数统计", "各类型人数与占比"),
            c("hollandBar", "性格类型分布柱状图", "类型分布柱状对比"),
            c("hollandPie", "性格类型分布饼图", "类型分布占比"),
            c("maskedList", "学生性格类型列表（脱敏）", "脱敏学生列表"),
            c("classSummary", "班级整体性格特征总结", "班级整体总结"),
            c("privacy", "隐私提示", "报告包含个人信息，请注意保护")
        )
    ));

    seeds.add(new SeedTemplate(
        "常规测评-个人模板（默认）",
        "normal",
        "personal",
        true,
        list(
            c("header", "报告头部信息", "姓名 / 测评信息 / 生成时间"),
            c("personalScoreRank", "个人总分/排名/班级均分", "总分、排名与趋势"),
            c("personalWrong", "个人错题/错题解析", "个人错题与解析"),
            c("personalAdvice", "个人学习建议", "学习建议"),
            c("privacy", "隐私提示", "报告包含个人信息，请注意保护")
        )
    ));

    seeds.add(new SeedTemplate(
        "常规测评-群体模板（默认）",
        "normal",
        "group",
        true,
        list(
            c("header", "报告头部信息", "群体 / 测评信息 / 生成时间"),
            c("passRate", "班级平均分/及格率/优秀率", "关键指标与趋势"),
            c("scoreDist", "班级分数段分布", "分数段人数与占比"),
            c("classWrong", "班级高频错题", "高频错题列表"),
            c("classStudy", "班级整体学情分析", "学情分析文字"),
            c("privacy", "隐私提示", "报告包含个人信息，请注意保护")
        )
    ));

    return seeds;
  }

  private static SeedComponent c(String defId, String title, String desc) {
    return new SeedComponent(defId, title, desc);
  }

  private static List<SeedComponent> list(SeedComponent... items) {
    List<SeedComponent> list = new ArrayList<>();
    for (SeedComponent it : items) {
      list.add(it);
    }
    return list;
  }
}
