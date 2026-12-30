package studio.kitsue;

import static org.junit.Assert.*;

import android.os.SystemClock;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.*;
import java.util.Arrays;
import org.junit.Assume;
import org.junit.Test;

/** Optional offline evaluation. Only accepts the grouped public test set in the isolated package. */
public class MobileModelTest {

  @Test
  public void heldOut() throws Exception {
    var ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
    File file = new File(ctx.getFilesDir(), "k03-eval.bin");
    Assume.assumeTrue(
      ctx.getPackageName().equals("studio.kitsue.qa.r") && file.isFile()
    );
    assertEquals(640L * 3073, file.length());
    LensModel net;
    try (var stream = ctx.getAssets().open("color.json")) {
      net = LensModel.color(stream);
    }
    int accepted = -1,
      rejected = -1;
    int tp = 0,
      fp = 0,
      known = 0,
      unknown = 0,
      top = 0;
    long[] times = new long[640];
    try (
      var data = new DataInputStream(
        new BufferedInputStream(new FileInputStream(file))
      )
    ) {
      for (int i = 0; i < 640; i++) {
        int expected = data.readUnsignedByte();
        assertTrue(expected < 8);
        for (int j = 0; j < net.pixels.length; j++) net.pixels[j] =
          data.readUnsignedByte() / 127.5f - 1;
        long start = SystemClock.elapsedRealtimeNanos();
        int k = net.predict();
        times[i] = SystemClock.elapsedRealtimeNanos() - start;
        if (expected == 7 && k == 7 && rejected < 0) rejected = i;
        if (
          expected < 7 &&
          k == expected &&
          net.scores[k] >= net.threshold &&
          accepted < 0
        ) accepted = i;
        if (expected < 7) {
          known++;
          if (k == expected) top++;
        }
        if (k < 7 && net.scores[k] >= net.threshold) {
          if (expected == 7) unknown++;
          if (k == expected) tp++;
          else fp++;
        }
      }
      if (GalleryTest.enabled()) {
        assertTrue(accepted >= 0 && rejected >= 0);
        try (
          var session = androidx.test.core.app.ActivityScenario.launch(
            MainActivity.class
          )
        ) {
          Thread.sleep(950);
          int[] count = { -1 };
          session.onActivity(a -> {
            count[0] = a.kit.length();
            a.inspect(LensActivity.class);
          });
          androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withText(
              "Start analysis"
            )
          ).check(
            androidx.test.espresso.assertion.ViewAssertions.matches(
              androidx.test.espresso.matcher.ViewMatchers.isDisplayed()
            )
          );
          for (int ix : new int[] { rejected, accepted }) {
            try (RandomAccessFile raw = new RandomAccessFile(file, "r")) {
              raw.seek(ix * 3073L + 1);
              for (int j = 0; j < net.pixels.length; j++) net.pixels[j] =
                raw.readUnsignedByte() / 127.5f - 1;
            }
            LensModel.Filter filter = new LensModel.Filter();
            for (int repeat = 0; repeat < 4; repeat++) {
              int family = net.predict();
              String stable = filter.update(
                SystemClock.elapsedRealtimeNanos(),
                net.labels[family],
                net.scores[family],
                net.threshold
              );
              boolean accept = ix == accepted && repeat == 3;
              assertEquals(accept, stable != null);
              InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                LensActivity a =
                  (LensActivity) androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(
                      androidx.test.runner.lifecycle.Stage.RESUMED
                    )
                    .iterator()
                    .next();
                a.showResult(
                  stable,
                  family,
                  true,
                  family == 7,
                  SystemClock.elapsedRealtime()
                );
                if (accept) {
                  java.util.ArrayList<android.view.View> views =
                    new java.util.ArrayList<>();
                  a.getWindow()
                    .getDecorView()
                    .findViewsWithText(
                      views,
                      "Review category",
                      android.view.View.FIND_VIEWS_WITH_TEXT
                    );
                  assertEquals(1, views.size());
                  views.get(0).performClick();
                }
              });
              Thread.sleep(155);
            }
            GalleryTest.shot(
              ix == accepted ? "replay-review" : "replay-unknown"
            );
          }
          androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withText(
              "Choose exact model"
            )
          ).perform(androidx.test.espresso.action.ViewActions.click());
          GalleryTest.shot("review-confirmation");
          androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withText("Confirm")
          )
            .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
            .perform(androidx.test.espresso.action.ViewActions.click());
          GalleryTest.shot("review-model");
          session.onActivity(a -> {
            assertFalse(a.pendingCategory.isEmpty());
            assertEquals(count[0], a.kit.length());
          });
        }
      }
    } finally {
      assertTrue(file.delete());
    }
    Arrays.sort(times);
    android.util.Log.i(
      "KitsueLens",
      "holdout n=640 known=" +
        known +
        " correct_top1=" +
        top +
        " TP=" +
        tp +
        " FP=" +
        fp +
        " unknown=" +
        unknown +
        " inference_ns_p50=" +
        times[319] +
        " p95=" +
        times[607]
    );
    assertEquals(336, known);
    assertEquals(294, top);
    assertEquals(212, tp);
    assertEquals(26, fp);
    assertEquals(20, unknown);
  }
}
