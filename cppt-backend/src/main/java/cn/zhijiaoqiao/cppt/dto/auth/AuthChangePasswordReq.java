package cn.zhijiaoqiao.cppt.dto.auth;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthChangePasswordReq {
  @NotBlank
  private String oldPassword;
  @NotBlank
  private String newPassword;
}

