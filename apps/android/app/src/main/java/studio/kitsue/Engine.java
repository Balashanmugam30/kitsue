package studio.kitsue;

import java.util.*;
import org.json.*;

/** All projections are rebuilt from the active pattern and confirmed inventory. */
final class Engine {

  final JSONObject catalog, parts;
  final Map<String, JSONObject> plans = new LinkedHashMap<>();

  Engine(String source) throws JSONException {
    catalog = new JSONObject(source);
    parts = catalog.getJSONObject("parts");
    JSONArray data = catalog.getJSONArray("plans");
    for (int n = 0; n < data.length(); n++) plans.put(
      data.getJSONObject(n).getString("id"),
      data.getJSONObject(n)
    );
  }

  static JSONObject obj(Object... pairs) {
    JSONObject o = new JSONObject();
    for (int n = 0; n < pairs.length; n += 2) set(
      o,
      (String) pairs[n],
      pairs[n + 1]
    );
    return o;
  }

  static void set(JSONObject o, String key, Object value) {
    try {
      o.put(key, value);
    } catch (JSONException e) {
      throw new IllegalArgumentException(e);
    }
  }

  static String money(long paise) {
    return (
      (paise < 0 ? "−" : "") +
      "₹" +
      String.format(Locale.US, "%,d", Math.abs(paise) / 100)
    );
  }

  static int owned(JSONObject kit, String key) {
    JSONObject item = kit.optJSONObject(key);
    return item != null && item.optBoolean("confirmed")
      ? Math.max(0, item.optInt("count"))
      : 0;
  }

  static class Quote {

    int due, saved, extras, matched;
    boolean unknown, optionalUnknown;
    List<String> lines = new ArrayList<>();

    String summary() {
      return money(due) + (unknown ? " + unpriced items" : "");
    }
  }

  Quote quote(JSONObject p, JSONObject kit) {
    Quote q = new Quote();
    for (String group : new String[] { "bom", "optional" }) {
      JSONObject quantities = p.optJSONObject(group);
      if (quantities == null) continue;
      boolean optional = group.equals("optional");
      for (Iterator<String> it = quantities.keys(); it.hasNext(); ) {
        String id = it.next();
        JSONObject item = parts.optJSONObject(id);
        int qty = quantities.optInt(id),
          have = Math.min(owned(kit, id), qty),
          need = qty - have;
        boolean unpriced = item.isNull("price");
        int unit = item.optInt("price");
        if (optional) {
          q.extras += need * unit;
          q.optionalUnknown |= unpriced && need > 0;
        } else {
          q.saved += have * unit;
          q.due += need * unit;
          q.unknown |= unpriced && need > 0;
          if (have > 0) q.matched++;
        }
        q.lines.add(
          item.optString("name") +
            "  × " +
            qty +
            " · " +
            item.optString("kind") +
            "\n" +
            (optional ? "Optional · " : "") +
            have +
            " owned" +
            (need == 0
              ? ""
              : " · " +
                need +
                " to get · " +
                (unpriced ? "price unknown" : money(need * unit)))
        );
      }
    }
    return q;
  }

  static boolean contains(String text, String word) {
    return (
      !word.isEmpty() &&
      text.toLowerCase(Locale.ROOT).contains(word.toLowerCase(Locale.ROOT))
    );
  }

  static boolean anyMatch(String text, String words) {
    for (String s : words.split(",")) if (contains(text, s.trim())) return true;
    return false;
  }

  record Match(JSONObject plan, int score, String why, Quote quote) {}

  List<Match> rank(JSONObject prefs, JSONObject kit) {
    List<Match> results = new ArrayList<>();
    for (JSONObject p : plans.values()) {
      Quote q = quote(p, kit);
      boolean interest = anyMatch(
        p.optString("domain") + " " + p.optString("goal"),
        prefs.optString("interests")
      );
      int level = p.optInt("level"),
        budget = prefs.optInt("budget", 100000);
      boolean time = p.optInt("hours") <= prefs.optInt("hours", 8);
      int score =
        (interest ? 18 : 0) +
        8 -
        4 * Math.abs(prefs.optInt("level", 1) - level) +
        (level <= prefs.optInt("experience", 1) ? 4 : -4) +
        (time ? 6 : -8) +
        (p.optInt("team") <= prefs.optInt("team", 1) ? 4 : -6) +
        (p.optString("stage").equals(prefs.optString("stage")) ? 4 : 0) +
        (anyMatch(p.optString("skill"), prefs.optString("skills")) ? 7 : 0) +
        (p.optString("mode").equals(prefs.optString("mode")) ? 6 : 0) +
        (contains(p.optString("goal"), prefs.optString("objective")) ? 6 : 0) +
        q.matched * 3 +
        (q.due > budget ? -18 : q.unknown ? 0 : 12);
      results.add(
        new Match(
          p,
          score,
          (interest ? "Your interest · " : "") +
            (time ? "Fits your time" : "Longer build") +
            " · " +
            q.matched +
            (q.matched == 1 ? " kit match · " : " kit matches · ") +
            (q.due > budget
              ? "over budget"
              : q.unknown
                ? "cost incomplete"
                : "within budget"),
          q
        )
      );
    }
    results.sort((x, y) -> Integer.compare(y.score(), x.score()));
    return results;
  }

  static JSONObject revision(
    JSONObject old,
    String id,
    String goal,
    String constraints,
    String stamp
  ) {
    try {
      JSONObject next = new JSONObject(old.toString());
      next
        .optJSONArray("history")
        .put(
          obj(
            "rev",
            old.optInt("rev"),
            "id",
            old.optString("pattern"),
            "goal",
            old.optString("goal"),
            "constraints",
            old.optString("constraints"),
            "at",
            stamp,
            "done",
            old.optInt("done"),
            "code",
            old.optString("code")
          )
        );
      set(next, "pattern", id);
      set(next, "goal", goal);
      set(next, "constraints", constraints);
      set(next, "rev", old.optInt("rev") + 1);
      set(next, "done", 0);
      next.remove("code");
      return next;
    } catch (JSONException e) {
      throw new IllegalStateException(e);
    }
  }
}
