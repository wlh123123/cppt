package cn.zhijiaoqiao.cppt.dto.auth;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthLoginReq {
  @NotBlank
  private String userId;

  private String role;
}
