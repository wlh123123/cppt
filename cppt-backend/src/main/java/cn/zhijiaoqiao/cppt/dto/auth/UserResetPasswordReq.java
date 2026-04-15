package cn.zhijiaoqiao.cppt.dto.auth;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserResetPasswordReq {
  @NotBlank
  private String password;
}

