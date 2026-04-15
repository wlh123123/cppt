package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("assessment_scope_version")
public class AssessmentScopeVersionEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String assessmentId;
  private Integer version;
  private Integer isCurrent;
  private String createdBy;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

