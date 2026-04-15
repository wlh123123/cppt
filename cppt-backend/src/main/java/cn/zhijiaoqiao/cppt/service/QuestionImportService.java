package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.multipart.MultipartFile;

public interface QuestionImportService {
  byte[] buildTemplateXlsx();

  JsonNode importXlsx(Long groupId, MultipartFile file);

  byte[] getErrorFile(String token);
}

