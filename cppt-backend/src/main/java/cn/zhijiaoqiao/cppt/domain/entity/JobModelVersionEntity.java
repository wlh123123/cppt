package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("job_model_version")
public class JobModelVersionEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long modelId;
  private String versionNo;
  private Integer enabled;
  private String interestProfileJson;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
