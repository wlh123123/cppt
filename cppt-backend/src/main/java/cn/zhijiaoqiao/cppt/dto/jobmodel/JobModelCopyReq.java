package cn.zhijiaoqiao.cppt.dto.jobmodel;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JobModelCopyReq {
  @NotBlank
  private String name;

  @NotBlank
  private String versionNo;
}

