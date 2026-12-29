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
      String.format(Locale.US, "%,d", Math.abs(paise) / 100) +
      (paise % 100 == 0
        ? ""
        : String.format(Locale.US, ".%02d", Math.abs(paise) % 100))
    );
  }

  static int owned(JSONObject kit, String key) {
    JSONObject item = kit.optJSONObject(key);
    return item != null &&
      Boolean.TRUE.equals(item.opt("confirmed")) &&
      item.opt("count") instanceof Integer &&
      item.optInt("count") <= 999 &&
      "working".equals(item.optString("condition", "working"))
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

  // One snapshot per notebook. Both inputs can change in place, including
  // nested item counts and condition. Never key these by object identity.
  private String rankedProfile, rankedKit;
  private List<Match> matches;

  List<Match> rank(JSONObject prefs, JSONObject kit) {
    String profile = prefs.toString();
    String inventory = kit.toString();
    if (!profile.equals(rankedProfile) || !inventory.equals(rankedKit)) {
      matches = Collections.unmodifiableList(Advisor.rank(this, prefs, kit));
      rankedProfile = profile;
      rankedKit = inventory;
    }
    return matches;
  }

  static JSONObject restore(
    JSONObject active,
    JSONObject earlier,
    String stamp
  ) {
    JSONObject next = revision(
      active,
      earlier.optString("id"),
      earlier.optString("goal"),
      earlier.optString("constraints"),
      stamp
    );
    if (earlier.has("budget")) set(next, "budget", earlier.optInt("budget"));
    else next.remove("budget");
    if (!earlier.optString("code").isEmpty()) set(
      next,
      "code",
      earlier.optString("code")
    );
    return next;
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
            old.optString("code"),
            "budget",
            old.opt("budget")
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
