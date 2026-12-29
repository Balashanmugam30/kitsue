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
