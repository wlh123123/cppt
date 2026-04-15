package cn.zhijiaoqiao.cppt.dto.jobmodel;

import lombok.Data;

@Data
public class JobModelListItemDto {
  private Long id;
  private String name;
  private String version;
  private Integer count;
  private Boolean enabled;
  private String date;
  private String updatedAt;
  private String creator;
  private String profession;
  private String source;
  private String dataMode;
  private Long versionId;
}

