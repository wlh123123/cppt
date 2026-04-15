package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("assessment_participant")
public class AssessmentParticipantEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String assessmentId;
  private String userId;
  private String name;
  private String code;
  private String className;
  private String majorName;
  private Integer scopeVersion;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
