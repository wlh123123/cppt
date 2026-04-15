package cn.zhijiaoqiao.cppt.support;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ScoreVisibilityTest {
  @Test
  public void afterPublish_shouldHideWhenUnpublished() {
    Assertions.assertFalse(ScoreVisibility.canRevealObjective("after_publish", "unpublished"));
    Assertions.assertFalse(ScoreVisibility.canRevealTotal("after_publish", "unpublished", false, true));
  }

  @Test
  public void never_shouldHideAlways() {
    Assertions.assertFalse(ScoreVisibility.canRevealObjective("never", "published"));
    Assertions.assertFalse(ScoreVisibility.canRevealTotal("never", "published", false, true));
  }

  @Test
  public void afterFinish_objectiveOnly_shouldRevealTotal() {
    Assertions.assertTrue(ScoreVisibility.canRevealObjective("after_finish", "unpublished"));
    Assertions.assertTrue(ScoreVisibility.canRevealTotal("after_finish", "unpublished", false, false));
  }

  @Test
  public void afterFinish_needMarking_shouldHideTotalUntilCompleted() {
    Assertions.assertTrue(ScoreVisibility.canRevealObjective("after_finish", "unpublished"));
    Assertions.assertFalse(ScoreVisibility.canRevealTotal("after_finish", "unpublished", true, false));
    Assertions.assertTrue(ScoreVisibility.canRevealTotal("after_finish", "unpublished", true, true));
  }

  @Test
  public void afterPublish_needMarking_shouldRequirePublishAndCompleted() {
    Assertions.assertFalse(ScoreVisibility.canRevealTotal("after_publish", "unpublished", true, true));
    Assertions.assertFalse(ScoreVisibility.canRevealTotal("after_publish", "published", true, false));
    Assertions.assertTrue(ScoreVisibility.canRevealTotal("after_publish", "published", true, true));
  }
}

