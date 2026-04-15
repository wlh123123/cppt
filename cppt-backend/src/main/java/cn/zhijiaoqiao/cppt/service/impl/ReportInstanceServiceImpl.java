package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.domain.entity.ReportInstanceEntity;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.ReportInstanceMapper;
import cn.zhijiaoqiao.cppt.service.ReportInstanceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportInstanceServiceImpl implements ReportInstanceService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private final ReportInstanceMapper mapper;
  private final ObjectMapper objectMapper;

  @Override
  public List<JsonNode> list(String type, String dimension, String status, String q, String studentId, Integer isBatch, String batchId) {
    LambdaQueryWrapper<ReportInstanceEntity> qw = Wrappers.lambdaQuery(ReportInstanceEntity.class);
    if (type != null && !type.trim().isEmpty() && !"all".equalsIgnoreCase(type.trim())) {
      qw.eq(ReportInstanceEntity::getType, type.trim());
    }
    if (dimension != null && !dimension.trim().isEmpty() && !"all".equalsIgnoreCase(dimension.trim())) {
      qw.eq(ReportInstanceEntity::getDimension, dimension.trim());
    }
    if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status.trim())) {
      qw.eq(ReportInstanceEntity::getStatus, status.trim());
    }
    if (studentId != null && !studentId.trim().isEmpty()) {
      qw.eq(ReportInstanceEntity::getStudentId, studentId.trim());
    }
    if (isBatch != null) {
      qw.eq(ReportInstanceEntity::getIsBatch, isBatch);
    }
    if (batchId != null && !batchId.trim().isEmpty()) {
      qw.eq(ReportInstanceEntity::getBatchId, batchId.trim());
    }
    if (q != null && !q.trim().isEmpty()) {
      qw.like(ReportInstanceEntity::getName, q.trim());
    }
    qw.orderByDesc(ReportInstanceEntity::getUpdatedAt);
    List<ReportInstanceEntity> list = mapper.selectList(qw);
    List<JsonNode> out = new ArrayList<>();
    for (ReportInstanceEntity e : list) {
      out.add(toJson(e));
    }
    return out;
  }

  @Override
  public JsonNode get(String id) {
    if (id == null || id.trim().isEmpty()) return null;
    ReportInstanceEntity e = mapper.selectById(id.trim());
    return e == null ? null : toJson(e);
  }

  @Override
  @Transactional
  public void upsert(JsonNode report) {
    if (report == null || report.isNull()) return;
    String id = String.valueOf(report.path("id").asText("")).trim();
    if (id.isEmpty()) return;

    ReportInstanceEntity e = mapper.selectById(id);
    if (e == null) {
      e = new ReportInstanceEntity();
      e.setId(id);
      e.setCreatedAt(LocalDateTime.now());
    }

    e.setName(String.valueOf(report.path("name").asText("")).trim().isEmpty() ? "报告" : report.path("name").asText());
    e.setType(report.path("type").asText("job"));
    e.setDimension(report.path("dimension").asText("personal"));
    e.setStatus(report.path("status").asText("unissued"));
    e.setCreatedBy(emptyToNull(report.path("createdBy").asText(null)));

    Long templateId = parseLong(report.path("templateId").asText(null));
    if (templateId == null && report.hasNonNull("templateId") && report.get("templateId").isNumber()) {
      templateId = report.get("templateId").asLong();
    }
    e.setTemplateId(templateId);

    String issuedAt = report.path("issuedAt").asText("");
    e.setIssuedAt(parseDt(issuedAt));

    JsonNode recipients = report.get("recipients");
    if (recipients != null && recipients.isArray()) {
      e.setRecipientsJson(recipients.toString());
    } else {
      e.setRecipientsJson(objectMapper.createArrayNode().toString());
    }
    JsonNode issueRecords = report.get("issueRecords");
    if (issueRecords != null && issueRecords.isArray()) {
      e.setIssueRecordsJson(issueRecords.toString());
    } else {
      e.setIssueRecordsJson(objectMapper.createArrayNode().toString());
    }

    e.setStudentId(emptyToNull(report.path("studentId").asText(null)));
    e.setIsBatch(report.path("isBatch").asBoolean(false) ? 1 : 0);
    e.setBatchId(emptyToNull(report.path("batchId").asText(null)));
    e.setArchived(report.path("archived").asBoolean(false) ? 1 : 0);
    e.setHiddenInList(report.path("hiddenInList").asBoolean(false) ? 1 : 0);
    e.setPayloadJson(report.toString());
    e.setUpdatedAt(LocalDateTime.now());

    if (mapper.selectById(e.getId()) == null) {
      mapper.insert(e);
    } else {
      mapper.updateById(e);
    }
  }

  @Override
  @Transactional
  public void delete(String id) {
    if (id == null || id.trim().isEmpty()) return;
    mapper.deleteById(id.trim());
  }

  @Override
  @Transactional
  public void regenerate(String id) {
    if (id == null || id.trim().isEmpty()) return;
    ReportInstanceEntity e = mapper.selectById(id.trim());
    if (e == null) return;
    ObjectNode report;
    try {
      JsonNode n = objectMapper.readTree(e.getPayloadJson());
      report = (n != null && n.isObject()) ? (ObjectNode) n : objectMapper.createObjectNode();
    } catch (Exception ex) {
      report = objectMapper.createObjectNode();
    }

    // 需求文档 5.1.3.4：重新生成需要“可追溯”，并且不能依赖前端随机占位。
    ObjectNode meta = report.has("meta") && report.get("meta").isObject() ? (ObjectNode) report.get("meta") : objectMapper.createObjectNode();
    meta.put("regeneratedAt", DT.format(LocalDateTime.now()));
    report.set("meta", meta);

    // 轻量“再填充”策略：基于已有统计字段（jobFit/evalSeries 等）生成确定性的文案字段，供前端组件直接消费。
    ObjectNode computed = report.has("computedTexts") && report.get("computedTexts").isObject()
        ? (ObjectNode) report.get("computedTexts")
        : objectMapper.createObjectNode();
    JsonNode jf = report.get("jobFit");
    if (jf != null && jf.isObject()) {
      int overall = (int) Math.round(jf.path("overallPct").asDouble(jf.path("fitOverall").asDouble(0)));
      computed.put("aiComment", "整体胜任度为 " + overall + "%，建议围绕薄弱维度做专项训练，并在 2–4 周后复测对比提升。");
    }
    report.set("computedTexts", computed);

    e.setPayloadJson(report.toString());
    e.setUpdatedAt(LocalDateTime.now());
    mapper.updateById(e);
  }

  @Override
  public byte[] exportPdf(String id) {
    if (id == null || id.trim().isEmpty()) throw new BusinessException(40010, "缺少报告 id");
    ReportInstanceEntity e = mapper.selectById(id.trim());
    if (e == null) throw new BusinessException(40410, "报告不存在");
    JsonNode report;
    try {
      report = objectMapper.readTree(e.getPayloadJson());
    } catch (Exception ex) {
      report = objectMapper.createObjectNode();
    }

    // 需求文档 5.2.1.3：下载报告。此处使用 PDFBox 输出“可归档”的纯文本 PDF。
    try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      PDPage page = new PDPage(PDRectangle.A4);
      doc.addPage(page);
      try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
        float margin = 48;
        float y = page.getMediaBox().getHeight() - margin;
        float x = margin;
        float leading = 14f;
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
        cs.newLineAtOffset(x, y);
        cs.showText(safePdfText(report.path("title").asText(report.path("name").asText("测评报告"))));
        cs.newLineAtOffset(0, -leading * 1.6f);
        cs.setFont(PDType1Font.HELVETICA, 11);
        cs.showText("报告编号：" + safePdfText(report.path("id").asText(String.valueOf(e.getId()))));
        cs.newLineAtOffset(0, -leading);
        cs.showText("生成时间：" + safePdfText(report.path("createdAt").asText(DT.format(e.getCreatedAt() == null ? LocalDateTime.now() : e.getCreatedAt()))));
        cs.newLineAtOffset(0, -leading * 1.6f);

        for (String line : flattenReportLines(report)) {
          if (y <= margin + leading * 2) break;
          cs.showText(safePdfText(line));
          cs.newLineAtOffset(0, -leading);
          y -= leading;
        }
        cs.endText();
      }
      doc.save(out);
      return out.toByteArray();
    } catch (Exception ex) {
      throw new BusinessException(50050, "生成 PDF 失败");
    }
  }

  private List<String> flattenReportLines(JsonNode report) {
    List<String> out = new ArrayList<>();
    if (report == null) return out;
    out.add("报告类型：" + report.path("type").asText(""));
    out.add("报告维度：" + report.path("dimension").asText(""));
    String student = report.path("studentId").asText("");
    if (!student.isEmpty()) out.add("学生：" + student);
    JsonNode eval = report.get("evalSeries");
    if (eval != null && eval.isArray() && eval.size() > 0) {
      JsonNode last = eval.get(eval.size() - 1);
      if (last != null) {
        String score = last.path("personalScore").asText(last.path("avgScore").asText(""));
        if (!score.isEmpty()) out.add("最新成绩：" + score);
        String rank = last.path("personalRank").asText("");
        String total = last.path("personalTotal").asText("");
        if (!rank.isEmpty() || !total.isEmpty()) out.add("最新排名：" + rank + "/" + total);
      }
    }
    JsonNode jf = report.get("jobFit");
    if (jf != null && jf.isObject()) {
      String overall = jf.path("overallPct").asText(jf.path("fitOverall").asText(""));
      if (!overall.isEmpty()) out.add("岗位胜任度：" + overall);
    }
    JsonNode computed = report.get("computedTexts");
    if (computed != null && computed.isObject()) {
      String c = computed.path("aiComment").asText("");
      if (!c.isEmpty()) {
        out.add("");
        out.add("综合点评：");
        out.add(c);
      }
    }
    return out;
  }

  private String safePdfText(String s) {
    if (s == null) return "";
    return s.replaceAll("[\\r\\n\\t]+", " ").trim();
  }

  private JsonNode toJson(ReportInstanceEntity e) {
    if (e.getPayloadJson() != null && !e.getPayloadJson().trim().isEmpty()) {
      try {
        return objectMapper.readTree(e.getPayloadJson());
      } catch (Exception ignored) {
      }
    }
    ObjectNode o = objectMapper.createObjectNode();
    o.put("id", e.getId());
    o.put("templateId", e.getTemplateId());
    o.put("name", e.getName());
    o.put("type", e.getType());
    o.put("dimension", e.getDimension());
    o.put("status", e.getStatus());
    o.put("createdBy", e.getCreatedBy());
    o.put("issuedAt", e.getIssuedAt() == null ? "" : DT.format(e.getIssuedAt()));
    o.put("studentId", e.getStudentId());
    o.put("isBatch", e.getIsBatch() != null && e.getIsBatch() == 1);
    o.put("batchId", e.getBatchId());
    o.put("archived", e.getArchived() != null && e.getArchived() == 1);
    o.put("hiddenInList", e.getHiddenInList() != null && e.getHiddenInList() == 1);
    ArrayNode recipients = objectMapper.createArrayNode();
    try {
      if (e.getRecipientsJson() != null && !e.getRecipientsJson().trim().isEmpty()) {
        JsonNode n = objectMapper.readTree(e.getRecipientsJson());
        if (n != null && n.isArray()) recipients = (ArrayNode) n;
      }
    } catch (Exception ignored) {
    }
    o.set("recipients", recipients);
    ArrayNode issueRecords = objectMapper.createArrayNode();
    try {
      if (e.getIssueRecordsJson() != null && !e.getIssueRecordsJson().trim().isEmpty()) {
        JsonNode n = objectMapper.readTree(e.getIssueRecordsJson());
        if (n != null && n.isArray()) issueRecords = (ArrayNode) n;
      }
    } catch (Exception ignored) {
    }
    o.set("issueRecords", issueRecords);
    o.put("createdAt", e.getCreatedAt() == null ? "" : DT.format(e.getCreatedAt()));
    o.put("updatedAt", e.getUpdatedAt() == null ? "" : DT.format(e.getUpdatedAt()));
    return o;
  }

  private static String emptyToNull(String v) {
    if (v == null) return null;
    String s = v.trim();
    return s.isEmpty() ? null : s;
  }

  private static Long parseLong(String v) {
    try {
      String s = String.valueOf(v == null ? "" : v).trim();
      if (s.isEmpty()) return null;
      return Long.parseLong(s);
    } catch (Exception ex) {
      return null;
    }
  }

  private static LocalDateTime parseDt(String s) {
    try {
      String v = String.valueOf(s == null ? "" : s).trim();
      if (v.isEmpty()) return null;
      if (v.length() == 10) return LocalDateTime.parse(v + " 00:00:00", DT);
      if (v.length() == 16) return LocalDateTime.parse(v + ":00", DT);
      if (v.length() >= 19) return LocalDateTime.parse(v.substring(0, 19), DT);
      return LocalDateTime.parse(v, DT);
    } catch (Exception ex) {
      return null;
    }
  }
}
