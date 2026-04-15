package cn.zhijiaoqiao.cppt.dto.jobmodel;

import lombok.Data;

@Data
public class JobModelAbilityDto {
  private String abilityId;
  private String dim;
  private String name;
  private Double p;
  private String pLabel;
  private Double r;
  private String rLabel;
  private Double ai;
  private Double manual;
  private Boolean active;
  private Boolean userAdded;
  private Boolean importanceLocked;
  private Integer importance;
  private Double weight;
}

