package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("assessment_scope_rule")
public class AssessmentScopeRuleEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String assessmentId;
  private Integer scopeVersion;
  private String ruleType;
  private Long refId;
  private String refKey;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
