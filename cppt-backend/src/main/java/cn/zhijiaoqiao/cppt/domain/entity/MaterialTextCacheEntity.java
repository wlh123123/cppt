package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("material_text_cache")
public class MaterialTextCacheEntity {
  @TableId
  private String refId;
  private String status;
  private String hash;
  private String summaryText;
  private String excerptsJson;
  private LocalDateTime extractedAt;
  private String errorMsg;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

