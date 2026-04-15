package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("org_major")
public class OrgMajorEntity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long collegeId;
  private String name;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

