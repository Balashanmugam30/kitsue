package studio.kitsue;

import static org.junit.Assert.*;
import static studio.kitsue.Engine.*;

import java.nio.file.*;
import org.json.*;
import org.junit.*;

public class WorkshopTest {

  @Test
  public void placementScope() {
    assertTrue(VisualRule.supports(e.plans.get("uno")));
    assertFalse(VisualRule.supports(e.plans.get("esp")));
    assertFalse(VisualRule.supports(e.plans.get("wifi")));
    assertFalse(VisualRule.supports(e.plans.get("rover")));
    assertFalse(VisualRule.supports(null));
  }

  Engine e;
  JSONObject gold;

  static String data(String name) throws Exception {
    return new String(
      Files.readAllBytes(
        Paths.get("../../../packages/project-knowledge/" + name + ".json")
      ),
      java.nio.charset.StandardCharsets.UTF_8
    );
  }

  @Before
  public void setup() throws Exception {
    e = new Engine(data("knowledge"));
    gold = new JSONObject(data("golden"));
  }

  JSONObject kit(JSONObject map) throws Exception {
    JSONObject kit = obj();
    for (var it = map.keys(); it.hasNext(); ) {
      String key = it.next();
      kit.put(key, obj("confirmed", true, "count", map.getInt(key)));
    }
    return kit;
  }

  @Test
  public void rankingReusesOnlyUnchangedInputs() throws Exception {
    JSONObject profile = obj("budget", 30000, "interests", "Electronics");
    JSONObject items = kit(obj("uno", 1, "pc", 1));
    var previous = e.rank(profile, items);
    assertEquals(21000, previous.get(0).quote().due);
    assertSame(previous, e.rank(profile, items));
    items.getJSONObject("uno").put("condition", "broken");
    var changed = e.rank(profile, items);
    assertNotSame(previous, changed);
    for (var m : changed) if ("uno".equals(m.plan().getString("id"))) {
      assertEquals(86000, m.quote().due);
      return;
    }
    fail("Missing Uno plan");
  }

  @Test
  public void rankings() throws Exception {
    JSONArray rows = gold.getJSONArray("profiles");
    for (int i = 0; i < rows.length(); i++) {
      JSONArray row = rows.getJSONArray(i);
      Match m = e
        .rank(
          obj("interests", row.getString(0), "budget", 30000),
          kit(row.getJSONObject(1))
        )
        .get(0);
      assertEquals(row.getString(2), m.plan().getString("id"));
      assertEquals(row.getInt(3), m.quote().due);
    }
  }

  @Test
  public void budgets() throws Exception {
    JSONArray rows = gold.getJSONArray("quotes");
    for (int i = 0; i < rows.length(); i++) {
      JSONArray row = rows.getJSONArray(i);
      Quote q = e.quote(
        e.plans.get(row.getString(0)),
        kit(row.getJSONObject(1))
      );
      assertEquals(row.getInt(2), q.due);
      assertEquals(row.getInt(3), q.saved);
      assertEquals(row.getBoolean(4), q.unknown);
    }
    assertEquals(
      0,
      owned(
        obj("uno", obj("confirmed", true, "count", 1, "condition", "broken")),
        "uno"
      )
    );
  }

  @Test
  public void swaps() throws Exception {
    JSONArray rows = gold.getJSONArray("swaps");
    for (int i = 0; i < rows.length(); i++) {
      JSONArray row = rows.getJSONArray(i);
      assertEquals(
        row.getString(3),
        Advisor.compatibility(
          e,
          row.getString(0),
          row.getString(1),
          row.getBoolean(2)
        )
      );
    }
  }

  @Test
  public void upgrade() throws Exception {
    var f = gold.getJSONObject("revision");
    JSONObject old = obj(
      "pattern",
      f.getString("before"),
      "done",
      2,
      "rev",
      1,
      "code",
      "WiFi",
      "notes",
      new JSONArray().put(obj("body", "old"))
    );
    var s = obj("projects", new JSONArray().put(old));
    Notebook.migrate(s);
    String upgraded = s.toString();
    Notebook.migrate(s);
    assertEquals(upgraded, s.toString());
    var next = revision(old, f.getString("after"), "goal", "", "now");
    var plan = e.plans.get(next.getString("pattern"));
    assertTrue(plan.getJSONObject("bom").has(f.getString("required")));
    assertFalse(plan.getJSONObject("bom").has(f.getString("removed")));
    assertTrue(plan.getString("path").contains(f.getString("pin")));
    assertFalse(plan.getString("code").contains(f.getString("exclude")));
    assertEquals(f.getInt("steps"), next.getInt("done"));
    assertEquals(f.getInt("rev"), next.getInt("rev"));
    assertEquals(
      f.getInt("prior"),
      next.getJSONArray("history").getJSONObject(0).getInt("rev")
    );
    assertEquals(
      "old",
      next.getJSONArray("notes").getJSONObject(0).getString("body")
    );
    assertEquals(upgraded, s.toString());
    assertThrows(JSONException.class, () -> Notebook.migrate(obj("schema", 5)));
  }

  @Test
  public void planning() {
    assertTrue(Advisor.draft(e, "Uno Wi-Fi").ids().isEmpty());
    assertTrue(Advisor.draft(e, "Mains counter").ids().isEmpty());
    assertEquals(
      "range",
      Advisor.draft(e, "ultrasonic range finder").ids().get(0)
    );
    assertTrue(Advisor.matches("ultrasonic", "ultrasanic"));
  }

  @Test
  public void lab() {
    for (int a = 0; a <= 1; a++) for (int b = 0; b <= 1; b++) {
      assertEquals(
        "AND " + (a & b) + " · OR " + (a | b) + " · XOR " + (a ^ b),
        Experiments.solve(0, a, b)
      );
      assertEquals(
        "Sum " + (a ^ b) + " · Carry " + (a & b),
        Experiments.solve(1, a, b)
      );
      for (int c = 0; c <= 1; c++) assertEquals(
        "Sum " + (a ^ b ^ c) + " · Carry " + ((a & b) | (a & c) | (b & c)),
        Experiments.solve(2, a, b, c)
      );
    }
    assertTrue(Experiments.solve(3, 3300, 1000, 1000).startsWith("1650.00"));
    assertTrue(Experiments.solve(4, 5000, 25).startsWith("1250.00"));
    assertTrue(Experiments.solve(5, 1023, 3300).startsWith("3300.00"));
    assertTrue(Experiments.solve(6, 5000, 2000, 300).startsWith("10.00"));
    assertThrows(IllegalArgumentException.class, () ->
      Experiments.solve(3, 3300, 0, 0)
    );
  }
}
