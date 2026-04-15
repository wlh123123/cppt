package cn.zhijiaoqiao.cppt.dto.assessment;

import lombok.Data;

/**
 * 测评作答记录列表项（用于测评管理页/导出/作答记录查询）。
 */
@Data
public class AttemptListItemDto {
  private Long attemptId;
  private String assessmentId;
  private String userId;
  private String status;
  private String submittedAt;
  private Double objectiveScore;
  private Double subjectiveScore;
  private Double totalScore;

  private Long markingTaskId;
  private String markingStatus;
}

