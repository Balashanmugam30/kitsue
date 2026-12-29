package studio.kitsue;

import static org.junit.Assert.*;

import org.junit.Test;

public class TrackingTest {

  @Test
  public void oldTextureCannotRefreshEvidence() {
    var clock = new VisualRule.Freshness();
    assertFalse(clock.current(0, 0));
    assertTrue(clock.current(10, 1));
    assertTrue(clock.advanced);
    assertTrue(clock.current(10, 24));
    assertFalse(clock.advanced);
    assertFalse(clock.current(10, 301));
    assertFalse(clock.current(9, 305));
    assertTrue(clock.current(11, 306));
    assertTrue(clock.advanced);
  }

  @Test
  public void resultBelongsToExactLaunch() {
    var p = Engine.obj("uuid", "a", "rev", 2);
    assertTrue(VisualRule.sameRevision(p, "a", 2));
    assertFalse(VisualRule.sameRevision(p, "a", 1));
    assertFalse(VisualRule.sameRevision(p, "b", 2));
    assertFalse(VisualRule.sameRevision(p, null, 2));
  }
}
