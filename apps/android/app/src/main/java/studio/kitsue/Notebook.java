package studio.kitsue;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.lifecycle.*;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.*;
import org.json.*;

public final class Notebook extends AndroidViewModel {

  private final ExecutorService io = Executors.newSingleThreadExecutor();
  final MutableLiveData<String> status = new MutableLiveData<>("loading");
  final String session = UUID.randomUUID().toString();
  Engine engine;
  JSONObject state;
  private Snapshots snapshots;
  final MutableLiveData<Boolean> unsaved = new MutableLiveData<>(false);

  private static Snapshots.Slot slot(SharedPreferences prefs) {
    return new Snapshots.Slot() {
      public String read() {
        return prefs.getString("v1", null);
      }

      public boolean write(String value) {
        return prefs.edit().putString("v1", value).commit();
      }
    };
  }

  String route = "",
    preview = "uno";
  int index = -1;

  public Notebook(Application app) {
    super(app);
    io.execute(() -> {
      try (var in = app.getAssets().open("knowledge.json")) {
        var buffer = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        while ((n = in.read(chunk)) != -1) buffer.write(chunk, 0, n);
        engine = new Engine(buffer.toString("UTF-8"));
        snapshots = new Snapshots(
          slot(app.getSharedPreferences("workshop", 0)),
          slot(app.getSharedPreferences("workshop_previous", 0)),
          engine
        );
        state = snapshots.load();
        JSONObject kit = state.getJSONObject("kit");
        JSONObject profile = state.getJSONObject("profile");
        // Prepare Today on this worker before publishing the loaded notebook.
        if (profile.has("started")) engine.rank(profile, kit);
        status.postValue(snapshots.recovery ? "recover" : "ready");
      } catch (Exception e) {
        log("read_error");
        status.postValue("error");
      }
    });
  }

  static void migrate(JSONObject data) throws JSONException {
    if (data.optInt("schema", 1) > 2) throw new JSONException("Newer notebook");
    JSONArray rows = data.getJSONArray("projects");
    for (int i = 0; i < rows.length(); i++) {
      JSONObject p = rows.getJSONObject(i);
      if (!p.has("uuid")) p.put("uuid", UUID.randomUUID().toString());
      if (!p.has("history")) p.put("history", new JSONArray());
      if (!p.has("notes")) p.put("notes", new JSONArray());
    }
    data.put("schema", 2);
  }

  void recover() {
    if (!"recover".equals(status.getValue())) return;
    status.setValue("loading");
    io.execute(() ->
      status.postValue(snapshots.save(state.toString()) ? "ready" : "recover")
    );
  }

  void save(String event) {
    save(event, null);
  }

  void save(String event, Runnable afterCommit) {
    String copy = state.toString();
    log(event);
    io.execute(() -> {
      boolean success = snapshots.save(copy);
      unsaved.postValue(!success);
      if (success && afterCommit != null) new android.os.Handler(
        android.os.Looper.getMainLooper()
      ).post(afterCommit);
      if (!success) {
        log("write_error");
      }
    });
  }

  void log(String event) {
    Log.i(
      "Kitsue",
      Engine.obj(
        "at",
        Instant.now().toString(),
        "level",
        event.endsWith("error") ? "error" : "info",
        "module",
        "android",
        "event",
        event,
        "id",
        session
      ).toString()
    );
  }

  @Override
  protected void onCleared() {
    io.shutdown();
  }
}
