package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("material_asset")
public class MaterialAssetEntity {
  @TableId
  private String refId;
  private String name;
  private String mime;
  private Long sizeBytes;
  private String sourceSystem;
  private LocalDateTime updatedAt;
  private LocalDateTime createdAt;
}

