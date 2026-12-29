package studio.kitsue;

import java.util.HashSet;
import org.json.*;

/** Used on the notebook writer thread. Each slot is a separate private preference file. */
final class Snapshots {

  interface Slot {
    String read();
    boolean write(String value);
  }

  private final Slot current, previous;
  private final Engine engine;
  private String committed;
  boolean recovery;

  private static final class FutureVersion extends Exception {}

  Snapshots(Slot current, Slot previous, Engine engine) {
    this.current = current;
    this.previous = previous;
    this.engine = engine;
  }

  JSONObject load() throws Exception {
    String raw = current.read();
    if (raw != null) {
      try {
        JSONObject parsed = checked(raw);
        committed = raw;
        return parsed;
      } catch (JSONException | IllegalArgumentException invalid) {
        if (previous.read() == null) throw invalid;
      }
    }
    String copy = previous.read();
    if (copy == null) return checked(
      "{\"profile\":{},\"projects\":[],\"kit\":{}}"
    );
    JSONObject parsed = checked(copy);
    recovery = true;
    return parsed;
  }

  boolean save(String next) {
    try {
      checked(next);
      if (committed != null && committed.equals(next)) return true;
      if (committed != null && !previous.write(committed)) return false;
      if (!current.write(next)) return false;
      committed = next;
      recovery = false;
      return true;
    } catch (Exception failure) {
      return false;
    }
  }

  private static int integer(
    JSONObject o,
    String key,
    int min,
    int max
  ) throws JSONException {
    Object n = o.get(key);
    if (
      !(n instanceof Integer i) || i < min || i > max
    ) throw new JSONException("Number out of bounds");
    return i;
  }

  private JSONObject checked(String text) throws Exception {
    if (text == null || text.length() > 4000000) throw new JSONException(
      "Snapshot size"
    );
    JSONTokener tokenizer = new JSONTokener(text);
    JSONObject data = new JSONObject(tokenizer);
    if (tokenizer.nextClean() != 0) throw new JSONException("Trailing input");
    if (
      data.has("schema") && integer(data, "schema", 1, Integer.MAX_VALUE) > 2
    ) throw new FutureVersion();
    JSONObject profile = data.getJSONObject("profile");
    if (profile.has("budget")) integer(profile, "budget", 0, 100000000);
    JSONObject kit = data.getJSONObject("kit");
    for (var keys = kit.keys(); keys.hasNext(); ) {
      String key = keys.next();
      if (
        !engine.parts.has(key) &&
        !(key.startsWith("custom ") && key.length() > 7)
      ) throw new JSONException("Unknown stock");
      JSONObject row = kit.getJSONObject(key);
      integer(row, "count", 1, 999);
      if (!(row.get("confirmed") instanceof Boolean)) throw new JSONException(
        "Ownership"
      );
      String condition = row.optString(
        "condition",
        row.getBoolean("confirmed") ? "working" : "unknown"
      );
      if (
        !condition.equals("working") &&
        !condition.equals("broken") &&
        !condition.equals("unknown")
      ) throw new JSONException("Condition");
    }
    Notebook.migrate(data);
    JSONArray projects = data.getJSONArray("projects");
    HashSet<String> ids = new HashSet<>();
    for (int i = 0; i < projects.length(); i++) {
      JSONObject p = projects.getJSONObject(i);
      String id = p.getString("uuid");
      if (id.isEmpty() || !ids.add(id)) throw new JSONException(
        "Duplicate project"
      );
      int rev = integer(p, "rev", 1, Integer.MAX_VALUE);
      if (p.has("budget")) integer(p, "budget", 0, 100000000);
      String plan = p.getString("pattern");
      JSONObject pattern = engine.plans.get(plan);
      if (pattern == null && !"manual".equals(plan)) throw new JSONException(
        "Unknown plan"
      );
      integer(
        p,
        "done",
        0,
        pattern == null ? 3 : pattern.getJSONArray("steps").length()
      );
      JSONArray history = p.getJSONArray("history");
      if (history.length() != rev - 1) throw new JSONException(
        "Revision chain"
      );
      for (int j = 0; j < history.length(); j++) integer(
        history.getJSONObject(j),
        "rev",
        j + 1,
        j + 1
      );
      JSONArray notes = p.getJSONArray("notes");
      for (int j = 0; j < notes.length(); j++) {
        JSONObject note = notes.getJSONObject(j);
        int n = integer(note, "rev", 1, rev);
        if (
          "photo".equals(note.optString("format")) &&
          !note.getString("body").startsWith("content://")
        ) throw new JSONException("Image reference");
        if (note.has("evidence")) {
          JSONObject evidence = note.getJSONObject("evidence");
          if (
            !id.equals(evidence.getString("project"))
          ) throw new JSONException("Evidence scope");
          integer(evidence, "revision", n, n);
        }
      }
    }
    return data;
  }
}
