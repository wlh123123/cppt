package cn.zhijiaoqiao.cppt.service;

import cn.zhijiaoqiao.cppt.dto.assessment.AssessmentUpsertReq;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptDetailDto;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptListItemDto;
import cn.zhijiaoqiao.cppt.dto.assessment.AttemptSubmitReq;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public interface AssessmentService {
  /**
   * 创建/更新测评（由试卷库发布时写入）。
   */
  void upsert(AssessmentUpsertReq req);

  /**
   * 测评列表（前端测评管理页读取）。
   */
  List<JsonNode> list();

  JsonNode get(String id);

  void updateStatus(String id, String status);

  /**
   * 发布/撤回成绩（scoreStatus: published/unpublished）。
   * 该状态写入 stats_json，保持与前端原型字段一致。
   */
  void updateScoreStatus(String id, String scoreStatus);

  JsonNode getMarkingPaperByAssessmentId(String assessmentId);

  /**
   * 提交作答：自动判分客观题，落库 attempt；若含主观题则创建 marking_task。
   */
  JsonNode submitAttempt(String assessmentId, AttemptSubmitReq req);

  /**
   * 作答记录列表（可按 userId 过滤）。
   */
  List<AttemptListItemDto> listAttempts(String assessmentId, String userId);

  /**
   * 作答记录详情（含 responses + 阅卷分数字典）。
   */
  AttemptDetailDto getAttemptDetail(String assessmentId, Long attemptId);

  /**
   * 测评统计（用于报告/结果页）：包含成绩统计与（岗位测评）胜任度/覆盖度统计。
   */
  JsonNode getStats(String assessmentId);

  JsonNode recomputeStats(String assessmentId);

  /**
   * 题目统计（需求文档 5.1.1.26：测评题目详情）。
   * 返回每道题的正确率/作答人数/正确人数等，用于前端“题目统计列表 + 导出统计详情”。
   */
  JsonNode getQuestionStats(String assessmentId);

  /**
   * 导出题目统计（需求文档 5.1.1.26：导出统计详情）。
   */
  byte[] exportQuestionStatsXlsx(String assessmentId);

  /**
   * 性格测评统计：RIASEC 类型分布（用于性格模型配置页）。
   */
  JsonNode getPersonalityStats(String assessmentId);

  /**
   * 删除测评：
   * - 主要用于“草稿测评”清理
   * - 前端会限制仅草稿可删除，后端这里不做强约束（避免阻塞数据修复/手工清理）
   */
  void delete(String id);

  /**
   * 复制测评：
   * - 复制测评配置/参与人/试卷关联
   * - 新测评默认草稿（draft），便于调整后再发布
   *
   * @return 新测评 id
   */
  String cloneAssessment(String id);
}
