package studio.kitsue;

import static org.junit.Assert.*;
import static studio.kitsue.Engine.*;

import org.json.*;
import org.junit.Test;

public class WorkflowTest {

  @Test
  public void restoredRevisionKeepsEvidenceWithoutAttachmentUris() throws Exception {
    Engine e = new Engine(WorkshopTest.data("knowledge"));
    JSONObject p = obj(
      "pattern",
      "uno",
      "rev",
      1,
      "done",
      2,
      "code",
      "edited",
      "budget",
      30000,
      "history",
      new JSONArray(),
      "notes",
      new JSONArray()
        .put(obj("rev", 1, "format", "photo", "body", "content://private"))
        .put(obj("rev", 1, "format", "simulation", "body", "Sum 1"))
    );
    var changed = revision(p, "esp", "scan", "", "now");
    var restored = restore(
      changed,
      changed.getJSONArray("history").getJSONObject(0),
      "later"
    );
    assertEquals(3, restored.getInt("rev"));
    assertEquals("edited", restored.getString("code"));
    assertEquals(0, restored.getInt("done"));
    assertEquals("uno", restored.getString("pattern"));
    var export = Advisor.portfolio(restored, e.plans.get("uno"), e, obj());
    assertEquals(2, export.getJSONArray("history").length());
    assertEquals(
      1,
      export.getJSONArray("records").getJSONObject(0).getInt("rev")
    );
    assertFalse(export.toString().contains("private"));
    assertFalse(export.toString().contains("\"edited\""));
    assertTrue(export.getString("currentEstimate").contains("unpriced"));
  }

  @Test
  public void constraintsAndInputBounds() throws Exception {
    Engine e = new Engine(WorkshopTest.data("knowledge"));
    for (String s : new String[] {
      "230 V range finder",
      "high-voltage counter",
      "Uno wi fi counter",
    })
      assertTrue(Advisor.draft(e, s).ids().isEmpty());
    for (int i = 0; i < Experiments.labs.length; i++) {
      int k = i;
      int[] v = Experiments.labs[i].max().clone();
      v[0]++;
      assertThrows(IllegalArgumentException.class, () ->
        Experiments.solve(k, v)
      );
    }
  }
}
