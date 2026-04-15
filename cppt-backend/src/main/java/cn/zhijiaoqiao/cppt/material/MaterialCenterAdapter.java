package cn.zhijiaoqiao.cppt.material;

import java.util.List;
import java.util.Map;

/**
 * 素材中心适配器（阶段 C）：
 * - 通过该接口把“素材中心”映射为 CPPT 内部稳定契约
 * - 这样即使素材中心接口后置确定，CPPT 只需实现一个 HttpMaterialCenterAdapter 并改配置即可
 */
public interface MaterialCenterAdapter {
  boolean configured();

  /**
   * 搜索素材：返回最小字段即可（refId/name/mime/updatedAt）。
   */
  List<MaterialRefDto> search(String q, String courseId, String path, Integer page, Integer pageSize);

  /**
   * 批量下载链接：refId -> downloadUrl（短期有效签名 URL）。
   */
  Map<String, String> getDownloadUrlBatch(List<String> refIds);

  /**
   * （可选）直接获取素材中心已抽取的文本：refId -> MaterialTextDto。
   */
  Map<String, MaterialTextDto> getExtractedTextBatch(List<String> refIds);
}

