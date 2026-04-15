package cn.zhijiaoqiao.cppt.service.impl;

import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.service.QuestionImportService;
import cn.zhijiaoqiao.cppt.service.QuestionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class QuestionImportServiceImpl implements QuestionImportService {
  private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
  private static final List<String> TEMPLATE_HEADERS = Arrays.asList(
      "title", "type", "difficulty", "content", "source", "creator"
  );

  // 错误文件临时缓存：用于“下载错误文件”（需求文档 5.1.1.4）
  // - 采用内存缓存以快速闭环；后续可替换为对象存储/MinIO
  private static final Map<String, byte[]> ERROR_FILES = new ConcurrentHashMap<>();
  private static final Map<String, Long> ERROR_FILES_TS = new ConcurrentHashMap<>();
  private static final long ERROR_TTL_MS = 30 * 60 * 1000L;

  private final ObjectMapper objectMapper;
  private final QuestionService questionService;

  public QuestionImportServiceImpl(ObjectMapper objectMapper, QuestionService questionService) {
    this.objectMapper = objectMapper;
    this.questionService = questionService;
  }

  @Override
  public byte[] buildTemplateXlsx() {
    try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sh = wb.createSheet("questions");
      Row h = sh.createRow(0);
      for (int i = 0; i < TEMPLATE_HEADERS.size(); i++) {
        h.createCell(i).setCellValue(TEMPLATE_HEADERS.get(i));
      }
      Row s = sh.createRow(1);
      s.createCell(0).setCellValue("示例题目");
      s.createCell(1).setCellValue("single");
      s.createCell(2).setCellValue("easy");
      s.createCell(3).setCellValue("Python 中用于定义函数的关键字是？");
      s.createCell(4).setCellValue("MANUAL");
      s.createCell(5).setCellValue("Admin");
      for (int i = 0; i < TEMPLATE_HEADERS.size(); i++) sh.autoSizeColumn(i);
      wb.write(out);
      return out.toByteArray();
    } catch (Exception e) {
      throw new BusinessException(50010, "模板生成失败");
    }
  }

  @Override
  public JsonNode importXlsx(Long groupId, MultipartFile file) {
    if (groupId == null) throw new BusinessException(40020, "请选择保存到哪一个题目分组");
    if (file == null || file.isEmpty()) throw new BusinessException(40021, "未选择文件");

    cleanupErrorFiles();

    String name = String.valueOf(file.getOriginalFilename() == null ? "" : file.getOriginalFilename()).toLowerCase(Locale.ROOT);
    boolean isXlsx = name.endsWith(".xlsx");
    boolean isXls = name.endsWith(".xls");
    if (!isXlsx && !isXls) throw new BusinessException(40022, "文件格式存在错误，请检查文件格式");

    Workbook wb;
    try (InputStream in = file.getInputStream()) {
      wb = isXls ? new HSSFWorkbook(in) : new XSSFWorkbook(in);
    } catch (Exception e) {
      throw new BusinessException(40023, "文件解析失败，请检查文件内容");
    }

    try (Workbook w = wb) {
      Sheet sh = w.getNumberOfSheets() > 0 ? w.getSheetAt(0) : null;
      if (sh == null) throw new BusinessException(40023, "文件解析失败，请检查文件内容");

      List<String> headers = readHeader(sh);
      if (!templateMatches(headers)) {
        throw new BusinessException(40024, "文件模板与系统模板不匹配，请检查文件模板");
      }

      List<Map<String, String>> rows = readRows(sh, headers);
      if (rows.isEmpty()) {
        ObjectNode resp = objectMapper.createObjectNode();
        resp.put("successCount", 0);
        resp.put("failCount", 0);
        resp.putNull("errorToken");
        return resp;
      }

      List<ObjectNode> valid = new ArrayList<>();
      List<Map<String, String>> invalid = new ArrayList<>();
      for (Map<String, String> r : rows) {
        String err = validateRow(r);
        if (!err.isEmpty()) {
          Map<String, String> bad = new HashMap<>(r);
          bad.put("__error__", err);
          invalid.add(bad);
          continue;
        }
        valid.add(toQuestionJson(groupId, r));
      }

      for (ObjectNode q : valid) {
        // 导入规则：逐条写入题库（若部分失败，走错误文件反馈）
        try {
          questionService.upsert(q);
        } catch (Exception ex) {
          Map<String, String> bad = new HashMap<>();
          TEMPLATE_HEADERS.forEach(k -> bad.put(k, q.path(k).asText("")));
          bad.put("__error__", "写入失败：" + String.valueOf(ex.getMessage() == null ? "" : ex.getMessage()));
          invalid.add(bad);
        }
      }

      String token = null;
      if (!invalid.isEmpty()) {
        token = UUID.randomUUID().toString().replace("-", "");
        ERROR_FILES.put(token, buildErrorXlsx(invalid));
        ERROR_FILES_TS.put(token, System.currentTimeMillis());
      }

      ObjectNode resp = objectMapper.createObjectNode();
      resp.put("successCount", valid.size());
      resp.put("failCount", invalid.size());
      if (token == null) resp.putNull("errorToken");
      else resp.put("errorToken", token);
      return resp;
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException(40025, "文件数据存在异常，请检查文件数据");
    }
  }

  @Override
  public byte[] getErrorFile(String token) {
    cleanupErrorFiles();
    String t = String.valueOf(token == null ? "" : token).trim();
    if (t.isEmpty()) return null;
    return ERROR_FILES.get(t);
  }

  private void cleanupErrorFiles() {
    long now = System.currentTimeMillis();
    for (Map.Entry<String, Long> e : new HashMap<>(ERROR_FILES_TS).entrySet()) {
      if (e.getValue() == null) continue;
      if (now - e.getValue() > ERROR_TTL_MS) {
        ERROR_FILES_TS.remove(e.getKey());
        ERROR_FILES.remove(e.getKey());
      }
    }
  }

  private List<String> readHeader(Sheet sh) {
    Row r0 = sh.getRow(0);
    if (r0 == null) return new ArrayList<>();
    List<String> out = new ArrayList<>();
    for (int i = 0; i < TEMPLATE_HEADERS.size(); i++) {
      out.add(readCellAsString(r0.getCell(i)));
    }
    return out;
  }

  private boolean templateMatches(List<String> headers) {
    if (headers == null || headers.size() != TEMPLATE_HEADERS.size()) return false;
    for (int i = 0; i < TEMPLATE_HEADERS.size(); i++) {
      String got = String.valueOf(headers.get(i) == null ? "" : headers.get(i)).trim().toLowerCase(Locale.ROOT);
      String exp = TEMPLATE_HEADERS.get(i).toLowerCase(Locale.ROOT);
      if (!exp.equals(got)) return false;
    }
    return true;
  }

  private List<Map<String, String>> readRows(Sheet sh, List<String> headers) {
    List<Map<String, String>> out = new ArrayList<>();
    int last = sh.getLastRowNum();
    for (int i = 1; i <= last; i++) {
      Row r = sh.getRow(i);
      if (r == null) continue;
      Map<String, String> row = new HashMap<>();
      boolean any = false;
      for (int c = 0; c < headers.size(); c++) {
        String v = readCellAsString(r.getCell(c));
        if (v != null && !v.trim().isEmpty()) any = true;
        row.put(headers.get(c), v);
      }
      if (!any) continue;
      out.add(row);
    }
    return out;
  }

  private String validateRow(Map<String, String> row) {
    String type = String.valueOf(row.getOrDefault("type", "")).trim().toLowerCase(Locale.ROOT);
    if (type.isEmpty()) type = "single";
    if ("material".equals(type)) return "暂不支持材料题导入，请使用逐个新增";

    String content = String.valueOf(row.getOrDefault("content", "")).trim();
    if (content.isEmpty()) return "题干(content)不能为空";

    String diff = normalizeDifficulty(row.get("difficulty"));
    if (diff.isEmpty()) return "难度(difficulty)不合法（支持：easy/medium/hard/veryhard 或 简单/中等/难/较难）";

    if (!Arrays.asList("single", "multi", "judge", "blank", "essay").contains(type)) {
      return "题型(type)不合法（支持：single/multi/judge/blank/essay）";
    }

    String src = String.valueOf(row.getOrDefault("source", "MANUAL")).trim().toUpperCase(Locale.ROOT);
    if (!src.isEmpty() && !Arrays.asList("MANUAL", "AI").contains(src)) {
      return "来源(source)不合法（支持：MANUAL/AI）";
    }
    return "";
  }

  private ObjectNode toQuestionJson(Long groupId, Map<String, String> row) {
    String nowId = "imp-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 9000 + 1000);
    String type = String.valueOf(row.getOrDefault("type", "")).trim().toLowerCase(Locale.ROOT);
    if (type.isEmpty()) type = "single";
    String diff = normalizeDifficulty(row.get("difficulty"));
    String content = String.valueOf(row.getOrDefault("content", "")).trim();
    String title = String.valueOf(row.getOrDefault("title", "")).trim();
    if (title.isEmpty()) title = content.length() > 20 ? content.substring(0, 20) : content;
    String creator = String.valueOf(row.getOrDefault("creator", "Admin")).trim();
    if (creator.isEmpty()) creator = "Admin";
    String source = String.valueOf(row.getOrDefault("source", "MANUAL")).trim().toUpperCase(Locale.ROOT);
    if (!Arrays.asList("MANUAL", "AI").contains(source)) source = "MANUAL";

    ObjectNode q = objectMapper.createObjectNode();
    q.put("id", nowId);
    q.put("title", title);
    q.put("content", content);
    q.put("fullContent", content);
    q.put("type", type);
    q.put("difficulty", diff);
    q.put("group", groupId);
    q.putNull("folderId");
    q.put("source", source);
    q.put("creator", creator);
    q.put("refCount", 0);
    q.put("lock", false);
    q.put("status", true);
    q.put("updatedAt", DT.format(LocalDateTime.now()));
    q.set("tags", objectMapper.createArrayNode());
    q.set("materials", objectMapper.createArrayNode());

    // 为了避免导入后编辑器出现“字段缺失”导致异常，这里为不同题型补齐最小结构
    if ("single".equals(type) || "multi".equals(type)) {
      ArrayNode opts = objectMapper.createArrayNode();
      opts.add(obj("label", "A", "text", "选项A"));
      opts.add(obj("label", "B", "text", "选项B"));
      opts.add(obj("label", "C", "text", "选项C"));
      opts.add(obj("label", "D", "text", "选项D"));
      q.set("options", opts);
      ArrayNode ans = objectMapper.createArrayNode();
      ans.add("A");
      q.set("answer", ans);
    } else if ("judge".equals(type)) {
      q.put("answer", true);
    } else if ("blank".equals(type)) {
      ArrayNode blanks = objectMapper.createArrayNode();
      ObjectNode b = objectMapper.createObjectNode();
      b.put("id", "b1");
      ArrayNode answers = objectMapper.createArrayNode();
      answers.add("答案");
      b.set("answers", answers);
      b.put("score", 0);
      blanks.add(b);
      q.set("blankItems", blanks);
      ObjectNode bs = objectMapper.createObjectNode();
      bs.put("scoringMode", "exact");
      q.set("blankSettings", bs);
    } else if ("essay".equals(type)) {
      q.put("essayRefAnswer", "参考答案");
      q.put("rubric", "");
    }
    return q;
  }

  private ObjectNode obj(String k1, String v1, String k2, String v2) {
    ObjectNode o = objectMapper.createObjectNode();
    o.put(k1, v1);
    o.put(k2, v2);
    return o;
  }

  private String normalizeDifficulty(String v) {
    String raw = String.valueOf(v == null ? "" : v).trim();
    if (raw.isEmpty()) return "medium";
    String lower = raw.toLowerCase(Locale.ROOT);
    if ("简单".equals(raw) || "easy".equals(lower)) return "easy";
    if ("中等".equals(raw) || "medium".equals(lower)) return "medium";
    if ("难".equals(raw) || "困难".equals(raw) || "hard".equals(lower)) return "hard";
    if ("较难".equals(raw) || "veryhard".equals(lower) || "very_hard".equals(lower)) return "veryhard";
    return "";
  }

  private byte[] buildErrorXlsx(List<Map<String, String>> badRows) {
    try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sh = wb.createSheet("errors");
      List<String> cols = new ArrayList<>(TEMPLATE_HEADERS);
      cols.add("error");
      Row h = sh.createRow(0);
      for (int i = 0; i < cols.size(); i++) h.createCell(i).setCellValue(cols.get(i));
      int r = 1;
      for (Map<String, String> row : badRows) {
        Row rr = sh.createRow(r++);
        for (int i = 0; i < TEMPLATE_HEADERS.size(); i++) {
          String k = TEMPLATE_HEADERS.get(i);
          rr.createCell(i).setCellValue(String.valueOf(row.getOrDefault(k, "")));
        }
        rr.createCell(cols.size() - 1).setCellValue(String.valueOf(row.getOrDefault("__error__", "")));
      }
      for (int i = 0; i < cols.size(); i++) sh.autoSizeColumn(i);
      wb.write(out);
      return out.toByteArray();
    } catch (Exception e) {
      return "error file build failed".getBytes(StandardCharsets.UTF_8);
    }
  }

  private String readCellAsString(Cell c) {
    if (c == null) return "";
    CellType t = c.getCellType();
    if (t == CellType.STRING) return String.valueOf(c.getStringCellValue());
    if (t == CellType.BOOLEAN) return c.getBooleanCellValue() ? "true" : "false";
    if (t == CellType.NUMERIC) {
      double v = c.getNumericCellValue();
      if (Math.floor(v) == v) return String.valueOf((long) v);
      return String.valueOf(v);
    }
    if (t == CellType.FORMULA) {
      try { return String.valueOf(c.getStringCellValue()); } catch (Exception ignored) { }
      try { return String.valueOf(c.getNumericCellValue()); } catch (Exception ignored) { }
    }
    return "";
  }
}

