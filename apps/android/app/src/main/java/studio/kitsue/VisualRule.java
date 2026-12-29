package studio.kitsue;

import org.json.JSONException;
import org.json.JSONObject;

/** Checks visibility of the printed reference alone. No image can certify a circuit. */
final class VisualRule {

  static final String MARKER = "tray-v1";
  static final String VERSION = "reference-1";

  static boolean sameRevision(JSONObject project, String id, int revision) {
    return (
      id != null &&
      !id.isEmpty() &&
      id.equals(project.optString("uuid")) &&
      revision > 0 &&
      revision == project.optInt("rev")
    );
  }

  // Sensor timestamps and elapsed real time need not share a clock origin.
  // A repeated texture can be drawn briefly but must never renew evidence.
  static final class Freshness {

    private long latest, received;
    boolean advanced;

    boolean current(long timestamp, long nowMs) {
      advanced = timestamp > latest;
      if (advanced) {
        latest = timestamp;
        received = nowMs;
      }
      return timestamp > 0 && timestamp == latest && nowMs - received < 300;
    }
  }

  static boolean supports(JSONObject plan) {
    return (
      plan != null &&
      "uno".equals(plan.optString("controller")) &&
      plan.optJSONObject("bom") != null &&
      plan.optJSONObject("bom").optInt("uno") == 1
    );
  }

  static String decide(
    String task,
    boolean visible,
    String marker,
    int frames,
    boolean confirmed
  ) {
    if (
      !"marker".equals(task) && !"placement".equals(task)
    ) return "unsupported";
    if (
      !visible || marker == null || marker.isEmpty()
    ) return "insufficient_visibility";
    if (frames < 5 || frames > 10000) return "uncertain";
    if (!MARKER.equals(marker)) return "mismatch";
    // A person's decision is a separate field and never promotes an automatic outcome.
    return "marker".equals(task) ? "verified" : "manual_required";
  }

  static String observation(String task, int frames, boolean confirmed) {
    boolean observed = frames > 0;
    String marker = observed ? MARKER : "";
    String result = decide(task, observed, marker, frames, confirmed);
    String reason = switch (result) {
      case "verified" -> "Printed reference visible in five or more consecutive observations.";
      case "manual_required" -> "Check placement by hand. Only the reference was tracked.";
      case "insufficient_visibility" -> "No live marker evidence. Manual report only.";
      case "uncertain" -> "Tracking was not stable.";
      default -> "No supported reference.";
    };
    try {
      return new JSONObject()
        .put("task", task)
        .put("model", observed ? "ARCore SDK 1.58.0" : "none")
        .put("rule", VERSION)
        .put("source", observed ? "arcore" : "manual")
        .put("result", result)
        .put("reason", reason)
        .put("confirmed", confirmed)
        .put("timestamp", System.currentTimeMillis())
        .put("confidence", JSONObject.NULL)
        .put("visible", observed)
        .put("marker", marker)
        .put("frames", frames)
        .toString();
    } catch (JSONException unexpected) {
      throw new IllegalStateException(unexpected);
    }
  }

  /** Requires distinct, consecutive frames. A pause or a stale observation invalidates the run. */
  static final class Run {

    private long last;
    private int count;

    int observe(long timestampNs, boolean fullTracking) {
      if (!fullTracking || timestampNs <= 0) {
        last = 0;
        count = 0;
      } else if (timestampNs != last) {
        if (timestampNs < last || timestampNs - last > 300_000_000L) count = 0;
        count = Math.min(count + 1, 10000);
        last = timestampNs;
      }
      return count;
    }
  }
}
