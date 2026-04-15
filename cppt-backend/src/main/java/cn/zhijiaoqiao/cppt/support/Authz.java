package cn.zhijiaoqiao.cppt.support;

import cn.dev33.satoken.stp.StpUtil;
import cn.zhijiaoqiao.cppt.exception.BusinessException;

public class Authz {
  public static String role() {
    if (!StpUtil.isLogin()) return "";
    Object role = StpUtil.getSession().get("role");
    return role == null ? "" : String.valueOf(role);
  }

  public static void requireTeacher() {
    if (!StpUtil.isLogin()) throw new BusinessException(40100, "未登录");
    String r = role();
    if (!"teacher".equalsIgnoreCase(r) && !"admin".equalsIgnoreCase(r)) {
      throw new BusinessException(40300, "无权限");
    }
  }

  public static void requireAdmin() {
    if (!StpUtil.isLogin()) throw new BusinessException(40100, "未登录");
    String r = role();
    if (!"admin".equalsIgnoreCase(r)) throw new BusinessException(40301, "仅管理员可操作");
  }

  public static void requireStudent() {
    if (!StpUtil.isLogin()) throw new BusinessException(40100, "未登录");
    String r = role();
    if (!"student".equalsIgnoreCase(r)) throw new BusinessException(40300, "无权限");
  }
}
