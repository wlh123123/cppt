package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("wrong_item")
public class WrongItemEntity {
  @TableId
  private Long id;
  private String userId;
  private String assessmentId;
  private Long attemptId;
  private String questionId;
  private String questionType;
  private String title;
  private String abilityId;
  private String dim;
  private BigDecimal maxScore;
  private BigDecimal earnedScore;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

