package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("report_template_component")
public class ReportTemplateComponentEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long templateId;
  private Integer sortNo;
  private String defId;
  private String title;
  private String description;
  private String theme;
  private String chart;
  private Integer hidden;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

