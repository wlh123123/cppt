package cn.zhijiaoqiao.cppt.dto.org;

import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrgUserProfileUpsertReq {
  private String name;
  private String code;
  @NotNull
  private Long classId;
}

