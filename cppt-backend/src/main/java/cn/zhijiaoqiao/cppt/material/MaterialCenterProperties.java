package cn.zhijiaoqiao.cppt.material;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 素材中心配置（阶段 C，路线 1：上传入口仍在素材中心，题库侧只“选择素材”）。
 *
 * 注意：素材中心地址与接口清单可能后置确定，因此这里把关键 Path 都做成可配置项，
 * 后续只需要改配置，不需要改代码。
 */
@Data
@ConfigurationProperties(prefix = "cppt.material-center")
public class MaterialCenterProperties {
  private boolean enabled = false;
  private String baseUrl = "";

  /**
   * 鉴权方式：
   * - none：不带鉴权头
   * - bearer：Authorization: Bearer <token>
   */
  private String authType = "none";
  private String bearerToken = "";

  /**
   * 搜索接口 path（示例：/api/materials/search）。
   */
  private String searchPath = "";

  /**
   * 批量下载链接接口 path（示例：/api/materials/download/batch）。
   */
  private String downloadUrlBatchPath = "";

  /**
   * 批量文本接口 path（可选；若素材中心已有抽取能力，CPPT 可优先用它）。
   */
  private String extractedTextBatchPath = "";

  private int timeoutMs = 15000;
}

