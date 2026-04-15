package cn.zhijiaoqiao.cppt.support;

public final class ScoreVisibility {
  private ScoreVisibility() {
  }

  public static boolean canRevealObjective(String viewPolicy, String scoreStatus) {
    String vp = String.valueOf(viewPolicy == null ? "" : viewPolicy).trim().toLowerCase();
    String ss = String.valueOf(scoreStatus == null ? "" : scoreStatus).trim().toLowerCase();
    if ("never".equals(vp)) return false;
    if ("after_finish".equals(vp)) return true;
    return "published".equals(ss);
  }

  public static boolean canRevealTotal(String viewPolicy, String scoreStatus, boolean needMarking, boolean markingCompleted) {
    if (!canRevealObjective(viewPolicy, scoreStatus)) return false;
    if (!needMarking) return true;
    String vp = String.valueOf(viewPolicy == null ? "" : viewPolicy).trim().toLowerCase();
    if ("after_finish".equals(vp)) return markingCompleted;
    return "published".equals(String.valueOf(scoreStatus == null ? "" : scoreStatus).trim().toLowerCase()) && markingCompleted;
  }
}

