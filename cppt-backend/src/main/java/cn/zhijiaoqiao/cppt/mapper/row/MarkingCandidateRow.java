package cn.zhijiaoqiao.cppt.mapper.row;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class MarkingCandidateRow {
  private String userId;
  private String name;
  private String code;
  private String className;
  private String majorName;
  private String status;
  private LocalDateTime invitedAt;
  private LocalDateTime submittedAt;
  private BigDecimal score;
  private Long taskId;
  private Long attemptId;
}
