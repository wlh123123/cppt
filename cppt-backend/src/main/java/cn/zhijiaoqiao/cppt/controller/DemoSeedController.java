package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.bootstrap.DemoDataSeeder;
import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.support.Authz;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("demo")
@RequestMapping("/api/demo/seed")
public class DemoSeedController {
  private final DemoDataSeeder seeder;
  private final ObjectMapper objectMapper;

  public DemoSeedController(DemoDataSeeder seeder, ObjectMapper objectMapper) {
    this.seeder = seeder;
    this.objectMapper = objectMapper;
  }

  @PostMapping("/apply")
  public ApiResponse<ObjectNode> apply() {
    Authz.requireAdmin();
    return ApiResponse.ok(seeder.seedIfEmpty());
  }

  @PostMapping("/reset")
  public ApiResponse<ObjectNode> reset(@RequestParam(required = false) String confirm) {
    Authz.requireAdmin();
    String c = confirm == null ? "" : confirm.trim();
    if (!"YES".equalsIgnoreCase(c)) {
      ObjectNode out = objectMapper.createObjectNode();
      out.put("reset", false);
      out.put("seeded", false);
      out.put("reason", "confirm_required");
      return ApiResponse.ok(out);
    }
    return ApiResponse.ok(seeder.resetAndSeed());
  }
}
