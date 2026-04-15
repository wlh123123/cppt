package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("marking_record")
public class MarkingRecordEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long taskId;
  private String graderId;
  private String scoresJson;
  private BigDecimal totalScore;
  private String commentText;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

