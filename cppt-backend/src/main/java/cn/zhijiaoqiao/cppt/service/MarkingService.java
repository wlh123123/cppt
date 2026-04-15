package cn.zhijiaoqiao.cppt.service;

import cn.zhijiaoqiao.cppt.dto.assessment.MarkingSubmitReq;
import cn.zhijiaoqiao.cppt.dto.assessment.MarkingTaskListItemDto;
import cn.zhijiaoqiao.cppt.dto.common.PageResp;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

public interface MarkingService {
  List<MarkingTaskListItemDto> listTasks(String status);

  JsonNode getTaskDetail(Long taskId);

  PageResp<JsonNode> pageJobs(String q, String status, String type, String dateStart, String dateEnd, Integer page, Integer pageSize, String sortKey, String sortDir);

  JsonNode getJobOverview(String assessmentId);

  PageResp<JsonNode> pageCandidates(String assessmentId, String q, String status, Integer page, Integer pageSize, String sortKey, String sortDir);

  JsonNode claimTask(Long taskId, String graderId);

  JsonNode saveDraft(Long taskId, MarkingSubmitReq req);

  void submitMarking(Long taskId, MarkingSubmitReq req);

  void resetToPending(Long taskId);
}
