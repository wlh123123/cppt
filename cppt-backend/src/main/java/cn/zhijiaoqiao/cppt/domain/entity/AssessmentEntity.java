package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("assessment")
public class AssessmentEntity {
  @TableId
  private String id;
  private String name;
  private String type;
  private Integer required;
  private String scope;
  private String status;
  private String testType;
  private String testId;
  private String testName;
  private LocalDateTime startAt;
  private LocalDateTime endAt;
  private Integer needMarking;
  private String participantsJson;
  private String statsJson;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

