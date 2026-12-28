package studio.kitsue;

import static org.junit.Assert.*;
import static studio.kitsue.Engine.*;

import java.nio.file.*;
import org.json.*;
import org.junit.*;

public class EngineTest {

  Engine engine;

  @Before
  public void setup() throws Exception {
    engine = new Engine(
      new String(
        Files.readAllBytes(
          Paths.get("../../../packages/project-knowledge/catalog.json")
        ),
        java.nio.charset.StandardCharsets.UTF_8
      )
    );
  }

  @Test
  public void quantityAndUnknown() {
    JSONObject kit = obj(
      "uno",
      obj("count", 1, "confirmed", true),
      "jumper",
      obj("count", 1, "confirmed", true)
    );
    Quote q = engine.quote(engine.plans.get("uno"), kit);
    assertEquals(20500, q.due);
    assertEquals(65500, q.saved);
    assertTrue(q.unknown);
    set(kit, "pc", obj("count", 1, "confirmed", true));
    assertFalse(engine.quote(engine.plans.get("uno"), kit).unknown);
  }

  @Test
  public void ignoreUncertain() {
    assertEquals(0, owned(obj("uno", obj("count", 1)), "uno"));
  }

  @Test
  public void preferenceBudget() {
    JSONObject prefs = obj("interests", "Electronics", "budget", 0);
    JSONObject kit = obj(
      "uno",
      obj("count", 1, "confirmed", true),
      "pc",
      obj("count", 1, "confirmed", true)
    );
    assertNotEquals(
      "uno",
      engine.rank(prefs, kit).get(0).plan().optString("id")
    );
    set(prefs, "budget", 30000);
    assertEquals("uno", engine.rank(prefs, kit).get(0).plan().optString("id"));
  }

  @Test
  public void resetsBuildOnChange() {
    JSONObject old = obj(
      "history",
      new JSONArray(),
      "rev",
      1,
      "original",
      "Own counter",
      "pattern",
      "uno",
      "done",
      2,
      "code",
      "old"
    );
    JSONObject next = revision(old, "esp", "Scan", "", "now");
    assertEquals(2, next.optInt("rev"));
    assertEquals(0, next.optInt("done"));
    assertFalse(next.has("code"));
    assertEquals("Own counter", next.optString("original"));
    assertEquals(1, next.optJSONArray("history").length());
    assertEquals(0, old.optJSONArray("history").length());
    for (String key : new String[] {
      "target",
      "steps",
      "code",
      "path",
      "bom",
      "caps",
    })
      assertNotEquals(
        engine.plans.get("uno").optString(key),
        engine.plans.get("esp").optString(key)
      );
  }
}
