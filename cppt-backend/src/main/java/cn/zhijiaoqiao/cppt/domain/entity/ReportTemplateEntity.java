package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("report_template")
public class ReportTemplateEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String name;
  private String type;
  private String dimension;
  private Integer isDefault;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

