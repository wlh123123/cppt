package cn.zhijiaoqiao.cppt.service;

import cn.zhijiaoqiao.cppt.dto.assessment.PaperUpsertReq;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public interface PaperService {
  /**
   * 创建/更新试卷（由试卷库保存/发布时写入）。
   */
  void upsert(PaperUpsertReq req);

  /**
   * 发布试卷：
   * - 将状态置为 published
   * - 发布后不可再通过 upsert 修改内容（服务端校验）
   */
  void publish(PaperUpsertReq req);

  /**
   * 获取试卷 JSON（用于试卷编辑器打开/预览）。
   */
  JsonNode getPaper(String id);

  /**
   * 获取阅卷用 markingPaper（用于测评作答/自动判分/阅卷任务）。
   */
  JsonNode getMarkingPaper(String id);

  /**
   * 试卷列表：用于试卷库列表页展示（筛选/搜索）。
   */
  List<JsonNode> list(String type, String status, String q, Long groupId, String folderId);

  /**
   * 删除试卷：仅删除 paper 表数据（前端会限制仅草稿允许删除）。
   */
  void delete(String id);

  /**
   * 批量移动试卷到指定分组/文件夹（需求文档 3.4）。
   */
  void move(List<String> ids, Long groupId, String folderId);

  /**
   * 批量复制试卷到指定分组/文件夹（需求文档 3.4）：
   * - 新试卷默认 status=draft
   * - 内容与阅卷结构整体复制
   * @return 新试卷 id 列表
   */
  List<String> copy(List<String> ids, Long groupId, String folderId);

  /**
   * 试卷统计（用于试卷库“详情”面板）。
   */
  JsonNode getStats(String paperId);
}
