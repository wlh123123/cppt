package cn.zhijiaoqiao.cppt.dto.auth;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthPasswordLoginReq {
  @NotBlank
  private String username;
  @NotBlank
  private String password;
}

