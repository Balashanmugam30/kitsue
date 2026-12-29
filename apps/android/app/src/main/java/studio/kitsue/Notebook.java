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
  private SharedPreferences disk;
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
        disk = app.getSharedPreferences("workshop", 0);
        state = new JSONObject(
          disk.getString("v1", "{\"profile\":{},\"projects\":[],\"kit\":{}}")
        );
        migrate(state);
        JSONObject kit = state.getJSONObject("kit");
        JSONObject profile = state.getJSONObject("profile");
        // Prepare Today on this worker before publishing the loaded notebook.
        if (profile.has("started")) engine.rank(profile, kit);
        status.postValue("ready");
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

  void save(String event) {
    String copy = state.toString();
    log(event);
    io.execute(() -> {
      if (!disk.edit().putString("v1", copy).commit()) {
        log("write_error");
        status.postValue("unsaved");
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
