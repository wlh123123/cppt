package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.service.LibraryService;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/library")
public class LibraryController {
  private final LibraryService service;

  public LibraryController(LibraryService service) {
    this.service = service;
  }

  @GetMapping("/groups")
  public ApiResponse<List<JsonNode>> listGroups(@RequestParam String type) {
    return ApiResponse.ok(service.listGroups(type));
  }

  @PostMapping("/groups/upsert")
  public ApiResponse<Void> upsertGroup(@RequestParam String type, @RequestBody JsonNode body) {
    service.upsertGroup(type, body);
    return ApiResponse.ok(null);
  }

  @DeleteMapping("/groups/{id}")
  public ApiResponse<Void> deleteGroup(@RequestParam String type, @PathVariable Long id) {
    service.deleteGroup(type, id);
    return ApiResponse.ok(null);
  }

  @GetMapping("/folders")
  public ApiResponse<List<JsonNode>> listFolders(@RequestParam String type, @RequestParam(required = false) Long groupId) {
    return ApiResponse.ok(service.listFolders(type, groupId));
  }

  @PostMapping("/folders/upsert")
  public ApiResponse<Void> upsertFolder(@RequestParam String type, @RequestBody JsonNode body) {
    service.upsertFolder(type, body);
    return ApiResponse.ok(null);
  }

  @DeleteMapping("/folders/{id}")
  public ApiResponse<Void> deleteFolder(@RequestParam String type, @PathVariable String id) {
    service.deleteFolder(type, id);
    return ApiResponse.ok(null);
  }
}

