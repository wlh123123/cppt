package cn.zhijiaoqiao.cppt.dto.jobmodel;

import lombok.Data;

@Data
public class JobModelUpdateReq {
  private String name;
  private String jobName;
  private String modelType;
  private Boolean enabled;
}

