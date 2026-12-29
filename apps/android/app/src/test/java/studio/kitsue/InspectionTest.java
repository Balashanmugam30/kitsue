package studio.kitsue;

import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class InspectionTest {

  private static String read(Path p) throws Exception {
    return new String(
      Files.readAllBytes(p),
      java.nio.charset.StandardCharsets.UTF_8
    );
  }

  private static final Path PACKAGES = Paths.get("../../../packages");

  @Test
  public void sharedVisualRules() throws Exception {
    var cases = new JSONArray(
      read(PACKAGES.resolve("project-knowledge/visual.json"))
    );
    assertEquals(10, cases.length());
    int accepted = 0,
      rejected = 0;
    for (int i = 0; i < cases.length(); i++) {
      var example = cases.getJSONObject(i);
      String result = VisualRule.decide(
        example.getString("task"),
        example.getBoolean("visible"),
        example.getString("marker"),
        example.getInt("frames"),
        example.getBoolean("confirmed")
      );
      assertEquals(example.getString("result"), result);
      if ("verified".equals(result)) accepted++;
      if ("mismatch".equals(result)) rejected++;
    }
    assertEquals(2, accepted);
    assertEquals(1, rejected);
  }

  @Test
  public void consecutiveDistinctFramesOnly() {
    var run = new VisualRule.Run();
    assertEquals(1, run.observe(100, true));
    assertEquals(1, run.observe(100, true));
    assertEquals(2, run.observe(101, true));
    assertEquals(0, run.observe(102, false));
    assertEquals(1, run.observe(103, true));
    assertEquals(1, run.observe(500_000_103, true));
    assertEquals(1, run.observe(10, true));
    for (int i = 1; i < 5; i++) assertEquals(i + 1, run.observe(10 + i, true));
  }

  @Test
  public void manualDoesNotImplyVerification() throws Exception {
    var manual = new JSONObject(VisualRule.observation("placement", 0, true));
    assertTrue(manual.getBoolean("confirmed"));
    assertEquals("manual", manual.getString("source"));
    assertEquals("insufficient_visibility", manual.getString("result"));
    assertTrue(manual.isNull("confidence"));
    var observed = new JSONObject(VisualRule.observation("placement", 6, true));
    assertEquals("manual_required", observed.getString("result"));
    var visible = new JSONObject(VisualRule.observation("marker", 7, false));
    assertEquals("verified", visible.getString("result"));
    assertFalse(visible.getBoolean("confirmed"));
  }

  @Test
  public void rotateAndCentreWithPitchAndRowPadding() {
    ByteBuffer y = ByteBuffer.allocate(28 * 72);
    int first = 2 * 72 + 4 * 2;
    y.put(first, (byte) 25);
    y.put(first + 46, (byte) 100);
    y.put(first + 23 * 72, (byte) 150);
    y.put(first + 23 * 72 + 46, (byte) 200);
    int[] expected = { 25, 150, 200, 100 };
    float[] pixels = new float[576];
    for (int i = 0; i < 4; i++) {
      assertFalse(LensModel.sample(y, 72, 2, 2, 2, 28, 24, 90 * i, pixels));
      assertEquals(expected[i] / 127.5f - 1, pixels[0], .00001f);
    }
    for (int i = 0; i < y.capacity(); i++) y.put(i, (byte) (i % 240));
    assertTrue(LensModel.sample(y, 72, 2, 2, 2, 28, 24, 270, pixels));
    assertThrows(IllegalArgumentException.class, () ->
      LensModel.sample(y, 72, 2, 2, 2, 28, 24, 45, pixels)
    );
    assertThrows(IllegalArgumentException.class, () ->
      LensModel.sample(y, 72, 2, 2, 3, 28, 26, 90, pixels)
    );
  }

  @Test
  public void otherLowConfidenceAndLongGapsReset() {
    LensModel.Filter filter = new LensModel.Filter();
    for (int i = 1; i < 4; i++) assertNull(filter.update(i, "A", .92f, .9f));
    assertEquals("A", filter.update(4, "A", .92f, .9f));
    assertNull(filter.update(5, "A", .89f, .9f));
    assertNull(filter.update(6, "B", .95f, .9f));
    assertNull(filter.update(7, "A", .95f, .9f));
    assertNull(filter.update(8, "A", .95f, .9f));
    assertNull(filter.update(9, "A", .95f, .9f));
    assertNull(filter.update(1_000_000_009L, "A", .95f, .9f));
    for (int i = 10; i < 16; i++) assertNull(
      filter.update(i, "Other", 1f, .9f)
    );
    assertNull(filter.update(16, "A", Float.NaN, .9f));
  }

  @Test
  public void malformedOrOversizedAssetsFailClosed() {
    assertThrows(IOException.class, () ->
      LensModel.load(new ByteArrayInputStream(new byte[700001]))
    );
    assertThrows(IOException.class, () ->
      LensModel.load(new ByteArrayInputStream(new byte[4]))
    );
    assertThrows(JSONException.class, () -> new LensModel(new JSONObject()));
  }

  @Test
  public void exportedNetworkMatchesPython() throws Exception {
    Path base = PACKAGES.resolve("vision");
    try (var stream = Files.newInputStream(base.resolve("lens.json"))) {
      LensModel model = LensModel.load(stream);
      JSONObject fixture = new JSONObject(read(base.resolve("parity.json")));
      for (int i = 0; i < 576; i++) model.pixels[i] =
        fixture.getJSONArray("pixels").getInt(i) / 127.5f - 1;
      model.predict();
      for (int i = 0; i < 8; i++) assertEquals(
        fixture.getJSONArray("scores").getDouble(i),
        model.scores[i],
        0.00002
      );
    }
  }
}
