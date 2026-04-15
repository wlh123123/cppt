package cn.zhijiaoqiao.cppt.ai;

import com.fasterxml.jackson.databind.node.ObjectNode;

public interface AiTaskStore {
  String create(ObjectNode request);

  ObjectNode get(String taskId);
}

