package cn.zhijiaoqiao.cppt.material;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 素材中心未配置时的适配器实现：
 * - 阶段 C 允许“后置确定素材中心地址与接口清单”
 * - 因此 CPPT 默认以该实现兜底，避免系统启动失败
 */
@Component
@ConditionalOnProperty(prefix = "cppt.material-center", name = "enabled", havingValue = "false", matchIfMissing = true)
public class DisabledMaterialCenterAdapter implements MaterialCenterAdapter {
  @Override
  public boolean configured() {
    return false;
  }

  @Override
  public List<MaterialRefDto> search(String q, String courseId, String path, Integer page, Integer pageSize) {
    return Collections.emptyList();
  }

  @Override
  public Map<String, String> getDownloadUrlBatch(List<String> refIds) {
    return Collections.emptyMap();
  }

  @Override
  public Map<String, MaterialTextDto> getExtractedTextBatch(List<String> refIds) {
    return Collections.emptyMap();
  }
}
