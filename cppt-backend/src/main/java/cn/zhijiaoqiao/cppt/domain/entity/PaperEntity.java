package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("paper")
public class PaperEntity {
  @TableId
  private String id;
  private String name;
  private String type;
  private String status;
  // 分组/文件夹归属（用于试卷库与通用目录规则，见需求文档 3.4）
  private Long groupId;
  private String folderId;
  private String contentJson;
  private String markingJson;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
