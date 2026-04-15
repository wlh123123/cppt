package cn.zhijiaoqiao.cppt.dto.auth;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserCreateReq {
  @NotBlank
  private String username;
  @NotBlank
  private String password;
  @NotBlank
  private String role;
  private String name;
}

