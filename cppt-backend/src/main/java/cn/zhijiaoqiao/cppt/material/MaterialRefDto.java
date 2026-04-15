package cn.zhijiaoqiao.cppt.material;

import lombok.Data;

/**
 * CPPT 内部“素材引用”最小契约（MaterialRef）。
 *
 * - refId：素材中心的唯一标识（resourceId/materialId/fileId 等，统一为字符串）
 * - name/mime/updatedAt：用于 UI 展示与缓存失效判断（可选字段，不强依赖）
 */
@Data
public class MaterialRefDto {
  private String refId;
  private String name;
  private String mime;
  private String updatedAt;
  // 目录树展示用字段（素材中心如有则透传；无则为空）
  private String courseId;
  private String courseName;
  private String path;
}
