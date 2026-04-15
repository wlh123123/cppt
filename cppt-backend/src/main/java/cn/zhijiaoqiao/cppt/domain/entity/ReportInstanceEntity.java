package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("report_instance")
public class ReportInstanceEntity {
  @TableId
  private String id;
  private Long templateId;
  private String name;
  private String type;
  private String dimension;
  private String status;
  private String createdBy;
  private LocalDateTime issuedAt;
  private String recipientsJson;
  private String issueRecordsJson;
  private String studentId;
  private Integer isBatch;
  private String batchId;
  private Integer archived;
  private Integer hiddenInList;
  private String payloadJson;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

