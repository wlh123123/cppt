package cn.zhijiaoqiao.cppt.dto.assessment;

import com.fasterxml.jackson.databind.JsonNode;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaperUpsertReq {
  @NotBlank
  private String id;

  @NotBlank
  private String name;

  @NotBlank
  private String type;

  @NotBlank
  private String status;

  @NotNull
  private JsonNode paper;

  private JsonNode markingPaper;

  // 试卷库分组/文件夹归属：用于通用目录规则（需求文档 3.4）
  // - groupId: 0=未分组，999999=全部（允许作为实际分组）
  // - folderId: null=根目录
  private Long groupId;
  private String folderId;
}
