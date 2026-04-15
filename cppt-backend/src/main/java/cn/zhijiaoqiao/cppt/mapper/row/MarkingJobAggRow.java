package cn.zhijiaoqiao.cppt.mapper.row;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class MarkingJobAggRow {
  private String assessmentId;
  private String assessmentName;
  private String type;
  private String scope;
  private String className;
  private String majorName;
  private LocalDateTime startAt;
  private LocalDateTime endAt;
  private long pendingCount;
  private long doneCount;
  private long totalCount;
  private LocalDateTime updatedAt;
}
