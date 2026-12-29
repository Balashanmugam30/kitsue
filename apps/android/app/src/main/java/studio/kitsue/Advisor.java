package studio.kitsue;

import static studio.kitsue.Engine.*;

import java.util.*;
import org.json.*;

/** Advisory projections only. Applying an alternative is a separate, confirmed revision. */
final class Advisor {

  static String join(JSONArray a) {
    StringJoiner j = new StringJoiner(" · ");
    if (a != null) for (int i = 0; i < a.length(); i++) j.add(a.optString(i));
    return j.toString();
  }

  static String terms(JSONObject p) {
    return (
      p.optString("title") +
      " " +
      p.optString("goal") +
      " " +
      p.optString("domain") +
      " " +
      p.optString("skill") +
      " " +
      p.optString("mode") +
      " " +
      p.optString("kind") +
      " " +
      join(p.optJSONArray("tags")) +
      " " +
      join(p.optJSONObject("bom").names())
    ).toLowerCase(Locale.ROOT);
  }

  static boolean exact(String list, String item) {
    for (String s : list.split(","))
      if (s.trim().equalsIgnoreCase(item)) return true;
    return false;
  }

  record Result(Match match, int tier) {}

  static List<Match> rank(Engine e, JSONObject a, JSONObject kit) {
    List<Result> all = new ArrayList<>();
    for (JSONObject p : e.plans.values()) {
      Quote q = e.quote(p, kit);
      int count = 0,
        missing = 0;
      JSONObject bom = p.optJSONObject("bom");
      for (Iterator<String> it = bom.keys(); it.hasNext(); ) {
        String id = it.next();
        int required = bom.optInt(id);
        int have = Math.min(required, owned(kit, id));
        count += have;
        missing += required - have;
      }
      String key = p.optString("id"),
        hay = terms(p);
      int budget = a.optInt("budget", 100000);
      ArrayList<String> blocks = new ArrayList<>();
      if (q.due > budget) blocks.add("budget");
      if (p.optInt("hours") > a.optInt("hours", 8)) blocks.add("time");
      if (p.optInt("team") > a.optInt("team", 1)) blocks.add("team");
      if (
        p.optBoolean("internet") &&
        a.has("internet") &&
        !a.optBoolean("internet")
      ) blocks.add("internet");
      boolean skill = exact(a.optString("skills"), p.optString("skill"));
      int tier = !blocks.isEmpty()
        ? 4
        : q.unknown || (p.optBoolean("internet") && !a.has("internet"))
          ? 3
          : !skill && p.optInt("level") > a.optInt("experience", 1)
            ? 2
            : 1;
      String band = switch (tier) {
        case 4 -> "Blocked by " + String.join(", ", blocks);
        case 3 -> "Insufficient information";
        case 2 -> "Learn first · " + p.optString("skill");
        default -> missing == 0
          ? "Ready with your kit"
          : "Additional items needed";
      };
      boolean interest = anyMatch(hay, a.optString("interests"));
      boolean objective = contains(hay, a.optString("objective"));
      boolean tech = contains(hay, a.optString("technology"));
      int score =
        (interest ? 24 : 0) +
        Math.min(24, count * 4) +
        (owned(kit, p.optString("controller")) > 0 ? 6 : 0) +
        Math.max(0, 8 - missing) +
        8 -
        3 * Math.abs(p.optInt("level") - a.optInt("level", 1)) +
        (skill ? 6 : 0) +
        (objective ? 10 : 0) +
        (tech ? 10 : 0) +
        (a.optString("mode").equals(p.optString("mode")) ? 5 : 0) +
        (a.optString("stage").equals(p.optString("stage")) ? 3 : 0) +
        (q.unknown ? 0 : q.due <= budget ? 8 : -8) -
        (exact(a.optString("completed"), key) || exact(a.optString("less"), key)
          ? 28
          : 0);
      String why =
        band +
        "\n" +
        (interest ? "Matches your interest · " : "") +
        (objective ? "Learning goal · " : "") +
        (tech ? "Preferred technology · " : "") +
        count +
        " units available · " +
        missing +
        " missing\n" +
        (q.unknown
          ? "Cost incomplete"
          : q.due > budget
            ? "Over budget"
            : "Within estimate") +
        " · " +
        p.optString("skill");
      all.add(new Result(new Match(p, score, why, q), tier));
    }
    all.sort(
      Comparator.comparingInt(Result::tier)
        .thenComparingInt(r -> -r.match().score())
        .thenComparingInt(r -> r.match().quote().due)
    );
    ArrayList<Match> rows = new ArrayList<>();
    for (Result r : all) rows.add(r.match());
    if (rows.size() > 2) {
      String domain = rows.get(0).plan().optString("domain");
      if (domain.equals(rows.get(1).plan().optString("domain"))) for (
        int i = 2;
        i < rows.size();
        i++
      ) {
        if (
          all.get(i).tier() == all.get(1).tier() &&
          !domain.equals(rows.get(i).plan().optString("domain")) &&
          rows.get(i).score() >= rows.get(1).score() - 3
        ) {
          rows.add(1, rows.remove(i));
          break;
        }
      }
    }
    return rows;
  }

  static String compatibility(
    Engine e,
    String id,
    String candidate,
    boolean keepWifi
  ) {
    JSONObject p = e.plans.get(id);
    if (
      p == null || !e.parts.has(candidate) || p.isNull("controller")
    ) return "unknown";
    String from = p.optString("controller");
    if (candidate.equals(from)) return "direct";
    if (
      candidate.equals("uno") &&
      ((id.equals("esp") && keepWifi) ||
        (!id.equals("esp") && join(p.optJSONArray("caps")).contains("wifi")))
    ) return "incompatible";
    JSONArray rules = e.catalog.optJSONArray("relations");
    if (rules != null) for (int i = 0; i < rules.length(); i++) {
      JSONObject r = rules.optJSONObject(i);
      if (
        r.optString("scope").equals(id) &&
        r.optString("from").equals(from) &&
        r.optString("to").equals(candidate)
      ) return r.optString("outcome");
    }
    return (from.equals("uno") || from.equals("esp")) &&
      (candidate.equals("uno") || candidate.equals("esp"))
      ? "partial"
      : "unknown";
  }

  static boolean matches(String text, String query) {
    String s = text.toLowerCase(Locale.ROOT),
      q = query.trim().toLowerCase(Locale.ROOT);
    if (s.contains(q)) return true;
    if (q.length() < 5 || q.length() > 80) return false;
    for (String word : s.split("[^a-z]+")) {
      if (word.length() != q.length()) continue;
      int d = 0;
      for (int i = 0; i < word.length() && d < 2; i++) if (
        q.charAt(i) != word.charAt(i)
      ) d++;
      if (d == 1) return true;
    }
    return false;
  }

  record Draft(List<String> ids, String message) {}

  static Draft draft(Engine e, String description) {
    String query = description
      .toLowerCase(Locale.ROOT)
      .replaceAll("wi[ -]?fi", "wifi")
      .replaceAll("high[ -]?voltage|(?:220|230)\\s*(?:volts?|v)\\b", "mains");
    if (
      query.matches(
        "(?s).*\\b(mains|230v|drone|medical|weapon|220v|battery)\\b.*"
      )
    ) return new Draft(
      Collections.emptyList(),
      "Outside supported patterns. Seek qualified supervision."
    );
    if (
      query.contains("wifi") &&
      (query.contains("uno") ||
        query.contains("offline") ||
        query.contains("without wifi"))
    ) return new Draft(
      Collections.emptyList(),
      "Clarify native Wi-Fi and the board variant. Uno R3 has no native Wi-Fi."
    );
    Set<String> words = new HashSet<>(Arrays.asList(query.split("[^a-z0-9]+")));
    words.removeAll(
      Arrays.asList(
        "the",
        "make",
        "with",
        "and",
        "build",
        "for",
        "from",
        "want",
        "project",
        "using"
      )
    );
    words.removeIf(s -> s.length() < 3);
    Map<String, Integer> scores = new LinkedHashMap<>();
    Set<String> unknown = new TreeSet<>(words);
    for (JSONObject p : e.plans.values()) {
      Set<String> found = new HashSet<>(
        Arrays.asList(terms(p).replace("wi-fi", "wifi").split("[^a-z0-9]+"))
      );
      found.retainAll(words);
      unknown.removeAll(found);
      if (!found.isEmpty()) scores.put(p.optString("id"), found.size());
    }
    List<String> ids = new ArrayList<>(scores.keySet());
    ids.sort((a, b) -> scores.get(b) - scores.get(a));
    return new Draft(
      ids.subList(0, Math.min(3, ids.size())),
      (ids.isEmpty()
        ? "No matching pattern. Keep a manual plan."
        : unknown.isEmpty()
          ? "Matching patterns. Verify the exact target and test conditions."
          : "Partial match. Resolve unmatched requirements before building.") +
        (unknown.isEmpty()
          ? ""
          : "\nUnmatched words · " + String.join(", ", unknown))
    );
  }

  static JSONObject portfolio(
    JSONObject x,
    JSONObject p,
    Engine e,
    JSONObject kit
  ) {
    JSONArray notes = new JSONArray();
    JSONArray all = x.optJSONArray("notes");
    for (int i = 0; i < all.length(); i++) if (
      !"photo".equals(all.optJSONObject(i).optString("format"))
    ) notes.put(all.optJSONObject(i));
    JSONArray revisions = new JSONArray();
    JSONArray history = x.optJSONArray("history");
    if (history != null) for (int i = 0; i < history.length(); i++) {
      JSONObject item = history.optJSONObject(i);
      revisions.put(
        obj(
          "revision",
          item.optInt("rev"),
          "target",
          item.optString("id"),
          "objective",
          item.optString("goal"),
          "reportedSteps",
          item.optInt("done"),
          "savedSnippet",
          !item.optString("code").isEmpty()
        )
      );
    }
    JSONArray references = new JSONArray();
    JSONArray refs = p.optJSONArray("refs");
    if (refs != null) for (int i = 0; i < refs.length(); i++) {
      String url = e.catalog
        .optJSONObject("sources")
        .optString(refs.optString(i));
      if (!url.isEmpty()) references.put(url);
    }
    return obj(
      "format",
      "kitsue-portfolio-3",
      "problem",
      x.optString("original"),
      "requirements",
      x.optString("constraints"),
      "history",
      revisions,
      "references",
      references,
      "codeReference",
      p.has("bom")
        ? p.optString("id") +
            " · revision " +
            x.optInt("rev") +
            (x.has("code") ? " · edited locally" : " · template")
        : "Manual",
      "provenance",
      "Simulation is idealised. Diagnostics, steps and notes are student reports. A tracked print never verifies wiring.",
      "path",
      p.optString("path"),
      "expectedTests",
      p.optJSONArray("tests"),
      "objective",
      x.optString("goal"),
      "revision",
      x.optInt("rev"),
      "architecture",
      p.optString("title"),
      "target",
      p.optString("target"),
      "components",
      p.optJSONObject("bom"),
      "stages",
      p.optJSONArray("steps"),
      "stepsReportedComplete",
      x.optInt("done"),
      "records",
      notes,
      "limitations",
      p.optString("risk", "Manual plan") +
        " · Completion is self-reported. No electrical certification.",
      "source",
      e.catalog.optJSONObject("sources").optString(p.optString("source")),
      "currentEstimate",
      p.has("bom") ? e.quote(p, kit).summary() : "Unknown"
    );
  }
}
