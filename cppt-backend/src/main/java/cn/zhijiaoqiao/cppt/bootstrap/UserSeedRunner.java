package cn.zhijiaoqiao.cppt.bootstrap;

import cn.zhijiaoqiao.cppt.domain.entity.UserAccountEntity;
import cn.zhijiaoqiao.cppt.mapper.UserAccountMapper;
import cn.zhijiaoqiao.cppt.support.PasswordHasher;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserSeedRunner implements ApplicationRunner {
  private final UserAccountMapper mapper;
  @Value("${cppt.security.seed-users:true}")
  private boolean seedUsers;

  @Override
  public void run(ApplicationArguments args) {
    if (!seedUsers) return;
    Long cnt = mapper.selectCount(Wrappers.lambdaQuery(UserAccountEntity.class));
    if (cnt != null && cnt > 0) return;

    create("admin", "admin123", "admin", "管理员");
    create("tch-001", "teach123", "teacher", "刘老师");
    create("stu-001", "stu123", "student", "学生");
  }

  private void create(String username, String password, String role, String name) {
    PasswordHasher.HashedPassword hp = PasswordHasher.hash(password);
    UserAccountEntity u = new UserAccountEntity();
    u.setUsername(username);
    u.setPasswordSalt(hp.saltB64);
    u.setPasswordHash(hp.hashB64);
    u.setRole(role);
    u.setName(name);
    u.setEnabled(1);
    mapper.insert(u);
  }
}
