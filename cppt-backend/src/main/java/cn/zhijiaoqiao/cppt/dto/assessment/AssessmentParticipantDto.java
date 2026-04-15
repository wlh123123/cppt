package cn.zhijiaoqiao.cppt.dto.assessment;

import lombok.Data;

@Data
public class AssessmentParticipantDto {
  private String userId;
  private String name;
  private String code;
  private String className;
  private String majorName;
  private String status;
  private String invitedAt;
  private String submittedAt;
  private Double score;
  private Long taskId;
  private Long attemptId;
}

