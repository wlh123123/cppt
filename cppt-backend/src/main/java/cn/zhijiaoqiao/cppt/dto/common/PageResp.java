package cn.zhijiaoqiao.cppt.dto.common;

import java.util.List;
import lombok.Data;

@Data
public class PageResp<T> {
  private int page;
  private int pageSize;
  private long total;
  private List<T> items;
}

