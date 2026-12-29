package studio.kitsue;

import static org.junit.Assert.*;
import static studio.kitsue.Engine.*;

import org.json.*;
import org.junit.*;

public class SnapshotsTest {

  static final class File implements Snapshots.Slot {

    String value;
    boolean reject;

    public String read() {
      return value;
    }

    public boolean write(String v) {
      if (reject) return false;
      value = v;
      return true;
    }
  }

  File current = new File(),
    backup = new File();
  Engine e;
  Snapshots disk;

  @Before
  public void init() throws Exception {
    e = new Engine(WorkshopTest.data("knowledge"));
    disk = new Snapshots(current, backup, e);
  }

  @Test
  public void interruptedWriteAndRecovery() throws Exception {
    var state = disk.load();
    String first = state.toString();
    assertTrue(disk.save(first));
    state.getJSONObject("profile").put("budget", 24600);
    String second = state.toString();
    backup.reject = true;
    assertFalse(disk.save(second));
    assertEquals(first, current.value);
    backup.reject = false;
    current.reject = true;
    assertFalse(disk.save(second));
    assertEquals(first, backup.value);
    current.reject = false;
    assertTrue(disk.save(second));
    assertEquals(
      24600,
      new Snapshots(current, backup, e)
        .load()
        .getJSONObject("profile")
        .getInt("budget")
    );
    current.value = "{";
    var restart = new Snapshots(current, backup, e);
    var recovered = restart.load();
    assertTrue(restart.recovery);
    assertEquals("{", current.value);
    assertTrue(restart.save(recovered.toString()));
    assertEquals(first, current.value);
    assertEquals(first, backup.value);
  }

  @Test
  public void boundsAndNewerSchema() throws Exception {
    var state = disk.load();
    backup.value = state.toString();
    for (Object count : new Object[] { -1, 0, 1000, "1", true, 1.5 }) {
      var kit = obj("uno", obj("count", count, "confirmed", true));
      assertEquals(0, owned(kit, "uno"));
      assertFalse(disk.save(state.put("kit", kit).toString()));
    }
    current.value = state.put("schema", 3).toString();
    assertThrows(Exception.class, () ->
      new Snapshots(current, backup, e).load()
    );
    assertFalse(disk.save("{} followed by junk"));
    current.value = backup.value = "{";
    assertThrows(Exception.class, disk::load);
  }

  @Test
  public void scopedHistoryAndDuplicateProjects() throws Exception {
    var state = disk.load();
    var proof = obj("project", "abc", "revision", 1);
    var project = obj(
      "pattern",
      "uno",
      "uuid",
      "abc",
      "done",
      0,
      "rev",
      1,
      "history",
      new JSONArray(),
      "notes",
      new JSONArray().put(obj("rev", 1, "evidence", proof))
    );
    JSONArray rows = state.getJSONArray("projects").put(project);
    assertTrue(disk.save(state.toString()));
    proof.put("project", "other");
    assertFalse(disk.save(state.toString()));
    proof.put("project", "abc").put("revision", 2);
    assertFalse(disk.save(state.toString()));
    proof.put("revision", 1);
    var changed = revision(project, "esp", "new", "", "stamp");
    rows.put(0, changed);
    assertTrue(disk.save(state.toString()));
    rows.put(project);
    assertFalse(disk.save(state.toString()));
    var saved = new Snapshots(current, backup, e)
      .load()
      .getJSONArray("projects")
      .getJSONObject(0);
    assertEquals(1, saved.getJSONArray("notes").getJSONObject(0).getInt("rev"));
    assertEquals(
      "uno",
      saved.getJSONArray("history").getJSONObject(0).getString("id")
    );
  }
}
