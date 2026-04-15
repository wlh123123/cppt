package cn.zhijiaoqiao.cppt.dto.assessment;

import lombok.Data;

@Data
public class MarkingJobListItemDto {
  private String assessmentId;
  private String assessmentName;
  private String type;
  private String scope;
  private String startAt;
  private String endAt;
  private long pendingCount;
  private long reviewedCount;
  private String status;
  private String updatedAt;
}

