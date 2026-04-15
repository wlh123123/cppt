package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("attempt")
public class AttemptEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String assessmentId;
  private String userId;
  private String status;
  private LocalDateTime startedAt;
  private LocalDateTime submittedAt;
  private BigDecimal objectiveScore;
  private BigDecimal subjectiveScore;
  private BigDecimal totalScore;
  private String answersJson;
  private String markingScoresJson;
  private String jobFitJson;
  private BigDecimal fitOverall;
  private BigDecimal coveragePct;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
