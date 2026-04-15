package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.service.WrongItemService;
import cn.zhijiaoqiao.cppt.support.Authz;
import cn.zhijiaoqiao.cppt.support.RequestUser;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wrong-items")
public class WrongItemController {
  private final WrongItemService service;

  public WrongItemController(WrongItemService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<JsonNode>> list(
      @RequestParam String userId,
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String assessmentId,
      @RequestParam(required = false) Long attemptId
  ) {
    if ("student".equalsIgnoreCase(Authz.role())) {
      String uid = RequestUser.getUserId();
      if (uid == null || uid.trim().isEmpty()) throw new BusinessException(40100, "未登录");
      if (!uid.equals(userId.trim())) throw new BusinessException(40320, "无权限");
    } else {
      Authz.requireTeacher();
    }
    return ApiResponse.ok(service.listByUser(userId, q, type, assessmentId, attemptId));
  }
}
