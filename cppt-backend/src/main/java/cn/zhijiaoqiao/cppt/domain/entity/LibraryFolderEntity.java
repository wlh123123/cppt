package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("library_folder")
public class LibraryFolderEntity {
  @TableId
  private String id;
  private String libType;
  private Long groupId;
  private String parentId;
  private String name;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

