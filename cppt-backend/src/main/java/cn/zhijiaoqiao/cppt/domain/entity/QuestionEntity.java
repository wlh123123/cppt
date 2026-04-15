package cn.zhijiaoqiao.cppt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题库题目实体：
 * - contentJson 保存前端题目完整结构（包含选项/答案/材料题子题/能力点/素材等）
 * - 为了列表检索与筛选，冗余存储 title/type/groupId/status 等字段
 */
@Data
@TableName("question")
public class QuestionEntity {
  @TableId
  private String id;
  private String title;
  private String type;
  private String difficulty;
  private Integer status;
  private Long groupId;
  private String folderId;
  private String source;
  private Integer lockFlag;
  private Integer refCount;
  private String contentText;
  private String contentJson;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

