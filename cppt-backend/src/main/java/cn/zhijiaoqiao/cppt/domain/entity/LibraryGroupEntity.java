package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("library_group")
public class LibraryGroupEntity {
  @TableId
  private Long id;
  private String libType;
  private Long parentId;
  private String name;
  private Integer sortNo;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

