package cn.zhijiaoqiao.cppt.material;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * CPPT 内部“素材文本”契约（MaterialText）：
 * - summary：摘要（建议 300~800 字）
 * - excerpts：片段（建议 3~5 段）
 * - status：ok/pending/failed
 */
@Data
public class MaterialTextDto {
  private String refId;
  private String status;
  private String summary;
  private List<String> excerpts = new ArrayList<>();
  private String hash;
  private String errorMsg;
}

