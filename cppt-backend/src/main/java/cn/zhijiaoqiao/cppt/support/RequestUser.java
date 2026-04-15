package cn.zhijiaoqiao.cppt.support;

import cn.dev33.satoken.stp.StpUtil;

public class RequestUser {
  public static String getUserId() {
    try {
      if (!StpUtil.isLogin()) return "";
      String uid = StpUtil.getLoginIdAsString();
      return uid == null ? "" : uid.trim();
    } catch (Exception ignored) {
      return "";
    }
  }
}
