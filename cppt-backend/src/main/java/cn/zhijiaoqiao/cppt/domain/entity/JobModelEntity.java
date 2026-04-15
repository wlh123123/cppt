package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("job_model")
public class JobModelEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String name;
  private String jobName;
  private String modelType;
  private Integer enabled;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

