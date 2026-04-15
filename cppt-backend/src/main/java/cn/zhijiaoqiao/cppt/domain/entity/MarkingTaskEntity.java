package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("marking_task")
public class MarkingTaskEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String assessmentId;
  private Long attemptId;
  private String status;
  private String graderId;
  private LocalDateTime claimedAt;
  private LocalDateTime completedAt;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
