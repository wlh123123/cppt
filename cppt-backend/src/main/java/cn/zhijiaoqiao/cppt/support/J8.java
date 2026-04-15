package cn.zhijiaoqiao.cppt.support;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class J8 {
  private J8() {
  }

  public static <T> List<T> list(T... items) {
    if (items == null || items.length == 0) return Collections.emptyList();
    return Arrays.asList(items);
  }
}

