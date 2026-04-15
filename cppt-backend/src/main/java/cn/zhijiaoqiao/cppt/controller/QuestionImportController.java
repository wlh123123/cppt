package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.service.QuestionImportService;
import com.fasterxml.jackson.databind.JsonNode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/questions/import")
public class QuestionImportController {
  private final QuestionImportService service;

  public QuestionImportController(QuestionImportService service) {
    this.service = service;
  }

  /**
   * 下载模板（需求文档 5.1.1.4）：xlsx 模板文件。
   */
  @GetMapping("/template")
  public ResponseEntity<byte[]> template() {
    byte[] bytes = service.buildTemplateXlsx();
    String filename;
    try {
      filename = URLEncoder.encode("题目导入模板.xlsx", StandardCharsets.UTF_8.name());
    } catch (Exception ex) {
      filename = "题目导入模板.xlsx";
    }
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
        .body(bytes);
  }

  /**
   * 批量导入：返回成功/失败条数；若存在失败行，返回 errorToken 用于下载错误文件。
   */
  @PostMapping
  public ApiResponse<JsonNode> importFile(@RequestParam Long groupId, @RequestParam MultipartFile file) {
    return ApiResponse.ok(service.importXlsx(groupId, file));
  }

  /**
   * 下载错误文件：当导入结果存在 errorToken 时可下载。
   */
  @GetMapping("/errors/{token}")
  public ResponseEntity<byte[]> errorFile(@PathVariable String token) {
    byte[] bytes = service.getErrorFile(token);
    if (bytes == null) return ResponseEntity.notFound().build();
    String filename;
    try {
      filename = URLEncoder.encode("题目导入错误文件.xlsx", StandardCharsets.UTF_8.name());
    } catch (Exception ex) {
      filename = "题目导入错误文件.xlsx";
    }
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
        .body(bytes);
  }
}
