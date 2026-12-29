package studio.kitsue;

import static org.junit.Assert.*;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;

public class ColorTest {

  @Test
  public void rgbRotationAndPadding() {
    ByteBuffer rgba = ByteBuffer.allocate(32 * 136);
    for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++) {
      int i = y * 136 + x * 4;
      rgba
        .put(i, (byte) (y * 8))
        .put(i + 1, (byte) (x * 8))
        .put(i + 2, (byte) 128)
        .put(i + 3, (byte) 255);
    }
    float[] dst = new float[3072];
    assertTrue(LensModel.sample(rgba, 136, 4, 0, 0, 32, 32, 90, dst));
    assertEquals(248 / 127.5f - 1, dst[0], .00001f);
    assertEquals(-1, dst[1024], .00001f);
    assertEquals(128 / 127.5f - 1, dst[2048], .00001f);
    assertFalse(
      LensModel.sample(
        ByteBuffer.allocate(32 * 136),
        136,
        4,
        0,
        0,
        32,
        32,
        0,
        dst
      )
    );
    assertThrows(IllegalArgumentException.class, () ->
      LensModel.sample(rgba, 136, 1, 0, 0, 32, 32, 0, dst)
    );
  }

  @Test
  public void integrity() throws Exception {
    byte[] data = Files.readAllBytes(
      Paths.get("../../../packages/vision/color.json")
    );
    var model = LensModel.color(new ByteArrayInputStream(data));
    assertEquals(3072, model.pixels.length);
    assertTrue(model.predict() >= 0);
    data[data.length - 1] ^= 1;
    assertThrows(IOException.class, () ->
      LensModel.color(new ByteArrayInputStream(data))
    );
  }

  @Test
  public void staleSampleDoesNotKeepASequence() {
    var f = new LensModel.Filter();
    for (int i = 1; i <= 4; i++) f.update(i, "A", .99f, .91f);
    assertNull(f.update(4, "A", .99f, .91f));
    for (int i = 5; i <= 7; i++) assertNull(f.update(i, "A", .99f, .91f));
    assertEquals("A", f.update(8, "A", .99f, .91f));
    assertNull(f.update(9, "B", .99f, .91f));
  }
}
