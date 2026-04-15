package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("homework")
public class HomeworkEntity {
  @TableId
  private String id;
  private String name;
  private String description;
  private String status;
  private Long groupId;
  private String folderId;
  private Integer questionCount;
  private java.math.BigDecimal totalScore;
  private Integer refCount;
  private String creator;
  private String graderIdsJson;
  private String contentText;
  private String contentJson;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

