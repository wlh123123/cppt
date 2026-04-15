package cn.zhijiaoqiao.cppt.controller;

import cn.zhijiaoqiao.cppt.domain.entity.UserAccountEntity;
import cn.zhijiaoqiao.cppt.dto.ApiResponse;
import cn.zhijiaoqiao.cppt.dto.auth.UserCreateReq;
import cn.zhijiaoqiao.cppt.dto.auth.UserResetPasswordReq;
import cn.zhijiaoqiao.cppt.exception.BusinessException;
import cn.zhijiaoqiao.cppt.mapper.UserAccountMapper;
import cn.zhijiaoqiao.cppt.support.Authz;
import cn.zhijiaoqiao.cppt.support.PasswordHasher;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private final UserAccountMapper mapper;

  public UserController(UserAccountMapper mapper) {
    this.mapper = mapper;
  }

  @GetMapping
  public ApiResponse<List<UserAccountEntity>> list() {
    Authz.requireAdmin();
    List<UserAccountEntity> list = mapper.selectList(Wrappers.lambdaQuery(UserAccountEntity.class)
        .orderByDesc(UserAccountEntity::getId));
    list.forEach(u -> {
      u.setPasswordHash(null);
      u.setPasswordSalt(null);
    });
    return ApiResponse.ok(list);
  }

  @PostMapping
  public ApiResponse<Long> create(@Valid @RequestBody UserCreateReq req) {
    Authz.requireAdmin();
    String username = req.getUsername().trim();
    if (username.isEmpty()) throw new BusinessException(40010, "username 不能为空");
    if (mapper.findByUsername(username) != null) throw new BusinessException(40910, "username 已存在");
    String role = req.getRole().trim();
    if (role.isEmpty()) role = "student";
    if (!"admin".equals(role) && !"teacher".equals(role) && !"student".equals(role)) throw new BusinessException(40011, "role 非法");
    PasswordHasher.HashedPassword hp = PasswordHasher.hash(req.getPassword());
    UserAccountEntity u = new UserAccountEntity();
    u.setUsername(username);
    u.setPasswordSalt(hp.saltB64);
    u.setPasswordHash(hp.hashB64);
    u.setRole(role);
    u.setName(req.getName());
    u.setEnabled(1);
    mapper.insert(u);
    return ApiResponse.ok(u.getId());
  }

  @PostMapping("/{id}/reset-password")
  public ApiResponse<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody UserResetPasswordReq req) {
    Authz.requireAdmin();
    UserAccountEntity u = mapper.selectById(id);
    if (u == null) throw new BusinessException(40411, "账号不存在");
    PasswordHasher.HashedPassword hp = PasswordHasher.hash(req.getPassword());
    u.setPasswordSalt(hp.saltB64);
    u.setPasswordHash(hp.hashB64);
    mapper.updateById(u);
    return ApiResponse.ok(null);
  }
}
