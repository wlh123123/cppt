package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("job_model_ability")
public class JobModelAbilityEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long versionId;
  private Integer sortNo;
  private String abilityCode;
  private String dim;
  private String name;
  private Integer importance;
  private BigDecimal weight;
  private String pLabel;
  private BigDecimal p;
  private String rLabel;
  private BigDecimal r;
  private BigDecimal ai;
  private BigDecimal manual;
  private Integer active;
  private Integer userAdded;
  private Integer importanceLocked;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

