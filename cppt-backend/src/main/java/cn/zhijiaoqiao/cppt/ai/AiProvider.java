package cn.zhijiaoqiao.cppt.ai;

/**
 * AI Provider 抽象（不绑定厂商）。
 */
public interface AiProvider {
  /**
   * 调用大模型生成结构化 JSON（字符串形式）。
   * - 上层负责构造 prompt
   * - provider 负责与模型服务交互并返回 content
   */
  String chatToJson(String systemPrompt, String userPrompt);
}

