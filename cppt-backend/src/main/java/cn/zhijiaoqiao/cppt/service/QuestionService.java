package cn.zhijiaoqiao.cppt.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/**
 * 题库服务：
 * - 后端以 JSON 透传前端题目结构，保证与原型页面完全兼容
 * - 同时提供列表筛选能力（分组/文件夹范围、关键词、列筛选、排序），用于对齐需求文档 5.1.1.1
 */
public interface QuestionService {
  /**
   * 列表筛选：
   * - groupId/folderId：筛选范围（需求文档 5.1.1.1 限制说明 1）
   * - q：关键词（仅题干内容模糊匹配，需求文档 5.1.1.1 限制说明 2）
   * - types/difficulties/sources：列筛选（同列多选 OR）
   * - sortKey/sortDir：排序（引用次数/最近修改/来源）
   */
  List<JsonNode> list(Long groupId, String folderId, String q, String types, String difficulties, String sources, String sortKey, String sortDir);

  JsonNode get(String id);

  void upsert(JsonNode question);

  /**
   * 系统抽题：按题型数量与难度比例，从指定题库范围抽取题目（用于试卷/作业编辑器“系统抽题”）。
   */
  JsonNode draw(JsonNode body);

  void delete(String id);

  /**
   * 引用详情：返回“该题目被哪些作业/试卷引用”。
   */
  List<JsonNode> listRefs(String questionId);

  /**
   * 批量移动：将题目移动到目标分组/文件夹（folderId=null 代表根目录）。
   */
  void move(List<String> ids, Long groupId, String folderId);

  /**
   * 批量复制：复制题目到目标分组/文件夹，返回新题目的 id 列表。
   */
  List<String> copy(List<String> ids, Long groupId, String folderId);

  /**
   * 批量删除：按需求文档规则跳过“已被引用(refCount>0)”的题目，返回删除/跳过统计。
   */
  JsonNode batchDelete(List<String> ids);
}
