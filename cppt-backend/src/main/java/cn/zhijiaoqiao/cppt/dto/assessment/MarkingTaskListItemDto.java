package cn.zhijiaoqiao.cppt.dto.assessment;

import lombok.Data;

@Data
public class MarkingTaskListItemDto {
  private Long taskId;
  private String assessmentId;
  private String assessmentName;
  private String studentId;
  private String studentName;
  private String className;
  private String status;
  private String submittedAt;
  private Double objectiveScore;
  private Double subjectiveScore;
  private Double totalScore;
  private Long attemptId;
}

