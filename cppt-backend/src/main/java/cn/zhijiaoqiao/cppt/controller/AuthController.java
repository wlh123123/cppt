package cn.zhijiaoqiao.cppt.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.zhijiaoqiao.cppt.domain.entity.UserAccountEntity;
import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.auth.AuthChangePasswordReq;
import cn.zhijiaoqiao.cppt.dto.auth.AuthPasswordLoginReq;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.UserAccountMapper;
import cn.zhijiaoqiao.cppt.support.PasswordHasher;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final ObjectMapper objectMapper;
  private final UserAccountMapper userAccountMapper;

  public AuthController(ObjectMapper objectMapper, UserAccountMapper userAccountMapper) {
    this.objectMapper = objectMapper;
    this.userAccountMapper = userAccountMapper;
  }

  @PostMapping("/login")
  public ApiResponse<ObjectNode> login(@Valid @RequestBody AuthPasswordLoginReq req) {
    String username = req.getUsername().trim();
    String password = req.getPassword();
    UserAccountEntity u = userAccountMapper.findByUsername(username);
    if (u == null) throw new BusinessException(40110, "账号或密码错误");
    if (u.getEnabled() == null || u.getEnabled() != 1) throw new BusinessException(40111, "账号已禁用");
    if (!PasswordHasher.verify(password, u.getPasswordSalt(), u.getPasswordHash())) {
      throw new BusinessException(40110, "账号或密码错误");
    }
    String role = u.getRole() == null ? "student" : u.getRole().trim();
    if (role.isEmpty()) role = "student";
    StpUtil.login(u.getUsername());
    StpUtil.getSession().set("role", role);
    StpUtil.getSession().set("username", u.getUsername());
    StpUtil.getSession().set("name", u.getName() == null ? "" : u.getName());
    ObjectNode out = objectMapper.createObjectNode();
    out.put("loginId", StpUtil.getLoginIdAsString());
    out.put("accountId", u.getId());
    out.put("userId", u.getUsername());
    out.put("username", u.getUsername());
    out.put("name", u.getName() == null ? "" : u.getName());
    out.put("role", role);
    out.put("tokenName", StpUtil.getTokenName());
    out.put("tokenValue", StpUtil.getTokenValue());
    return ApiResponse.ok(out);
  }

  @PostMapping("/logout")
  public ApiResponse<Void> logout() {
    StpUtil.logout();
    return ApiResponse.ok(null);
  }

  @PostMapping("/change-password")
  public ApiResponse<Void> changePassword(@Valid @RequestBody AuthChangePasswordReq req) {
    if (!StpUtil.isLogin()) throw new BusinessException(40100, "未登录");
    String username = StpUtil.getLoginIdAsString();
    if (username == null || username.trim().isEmpty()) throw new BusinessException(40100, "未登录");
    UserAccountEntity u = userAccountMapper.findByUsername(username.trim());
    if (u == null) throw new BusinessException(40410, "账号不存在");
    if (!PasswordHasher.verify(req.getOldPassword(), u.getPasswordSalt(), u.getPasswordHash())) {
      throw new BusinessException(40020, "原密码错误");
    }
    PasswordHasher.HashedPassword hp = PasswordHasher.hash(req.getNewPassword());
    u.setPasswordSalt(hp.saltB64);
    u.setPasswordHash(hp.hashB64);
    userAccountMapper.updateById(u);
    return ApiResponse.ok(null);
  }

  @GetMapping("/me")
  public ApiResponse<ObjectNode> me() {
    ObjectNode out = objectMapper.createObjectNode();
    out.put("isLogin", StpUtil.isLogin());
    out.put("loginId", StpUtil.isLogin() ? StpUtil.getLoginIdAsString() : "");
    Object role = StpUtil.isLogin() ? StpUtil.getSession().get("role") : null;
    Object username = StpUtil.isLogin() ? StpUtil.getSession().get("username") : null;
    Object name = StpUtil.isLogin() ? StpUtil.getSession().get("name") : null;
    out.put("role", role == null ? "" : String.valueOf(role));
    out.put("username", username == null ? "" : String.valueOf(username));
    out.put("name", name == null ? "" : String.valueOf(name));
    out.put("tokenName", StpUtil.getTokenName());
    out.put("tokenValue", StpUtil.getTokenValue());
    return ApiResponse.ok(out);
  }
}
