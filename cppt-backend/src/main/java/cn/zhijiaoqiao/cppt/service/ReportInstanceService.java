package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public interface ReportInstanceService {
  List<JsonNode> list(String type, String dimension, String status, String q, String studentId, Integer isBatch, String batchId);
  JsonNode get(String id);
  void upsert(JsonNode report);
  void delete(String id);

  /**
   * 重新生成报告（需求文档 5.1.3.4）。
   * 说明：当前仓库的报告生成主要由前端组合 reportJson/payloadJson；后端提供“重新生成”能力，
   * 用于在不改变实例身份（id）的情况下，基于现有 payloadJson 做一次可追溯的再计算/再填充。
   */
  void regenerate(String id);

  /**
   * 导出报告 PDF（需求文档 5.2.1.3）。
   * 说明：本实现采用“reportJson -> 纯文本 PDF”的轻量方案，用于满足下载闭环与归档需求。
   */
  byte[] exportPdf(String id);
}
