package studio.kitsue;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.ar.core.ArCoreApk;
import com.google.ar.core.AugmentedImageDatabase;
import com.google.ar.core.Config;
import com.google.ar.core.Session;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** AR-optional teaching exercise. A manual placement note is independent of marker evidence. */
public final class PlacementActivity extends InspectionActivity {

  private final ExecutorService setup = Executors.newSingleThreadExecutor();
  private int epoch, frames;
  private long observedAt;
  private final Runnable expire = () -> {
    if (frames > 0 && currentFrames() == 0) {
      frames = 0;
      this.save.setVisibility(View.GONE);
      status.setText(
        R.string.tracking_paused
      );
    }
  };
  private Session session;
  private GLSurfaceView surface;
  private FrameLayout stage;
  private Button start, stop, save, install;

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);
    heading("Placement guide");
    line("1  Use an unpowered Uno. Remove all cables and batteries.");
    line(
      "2  Lay the 120 mm tray print flat. Put the board to its right with USB facing the print."
    );
    line(
      "3  Check alignment and clearance by hand. Leave the board disconnected."
    );
    stage = add(new FrameLayout(this), dp(250));
    var target = new ImageView(this);
    target.setImageResource(R.drawable.tray);
    target.setScaleType(ImageView.ScaleType.FIT_CENTER);
    target.setContentDescription(
      "Tray reference image. Print from the AR validation guide."
    );
    stage.addView(target);
    status = line(
      "Manual guide. Optional AR checks the printed marker only. No wiring or safety checks."
    );
    save = action("Record visible marker", true, () -> {
      int count = currentFrames();
      if (count >= 5) returnObservation(
        VisualRule.observation("marker", count, false)
      );
      else status.setText(R.string.camera_state_6);
    });
    save.setVisibility(View.GONE);
    stop = action("Stop AR", false, () ->
      release("AR stopped. Manual guide available.")
    );
    stop.setVisibility(View.GONE);
    action("I checked placement by hand", false, () -> {
      new android.app.AlertDialog.Builder(this)
        .setTitle("Record a manual check?")
        .setMessage(
          "Confirm that you inspected placement yourself. This will not mark the build complete."
        )
        .setPositiveButton("Record check", (d, which) ->
          returnObservation(
            VisualRule.observation("placement", currentFrames(), true)
          )
        )
        .setNegativeButton("Cancel", null)
        .show();
    });
    TextView notice = line(
      Html.fromHtml(
        "Optional AR uses Google Play Services for AR (ARCore), provided by Google under its " +
          "<a href=\"https://policies.google.com/terms\">Terms</a> and " +
          "<a href=\"https://policies.google.com/privacy\">Privacy Policy</a>. " +
          "<a href=\"https://support.google.com/ar?p=how-google-play-services-for-ar-handles-your-data\">How Google handles data</a>." +
          " Service checks may use a network connection. Kitsue stores no camera frames.",
        Html.FROM_HTML_MODE_LEGACY
      )
    );
    notice.setMovementMethod(LinkMovementMethod.getInstance());
    start = action("Check AR availability", true, this::check);
    install = action("Request AR service setup", false, this::requestService);
    install.setVisibility(View.GONE);
    action("Back to Lens", false, this::finish);
  }

  private int currentFrames() {
    return SystemClock.elapsedRealtime() - observedAt < 400 ? frames : 0;
  }

  private void check() {
    int token = ++epoch;
    install.setVisibility(View.GONE);
    start.setVisibility(View.GONE);
    status.setText(R.string.camera_state_7);
    status.postDelayed(() -> {
      if (token == epoch) release(
        "AR check timed out. Continue with manual guidance."
      );
    }, 8000);
    try {
      ArCoreApk.getInstance().checkAvailabilityAsync(this, available ->
        runOnUiThread(() -> {
          if (token != epoch || isFinishing() || isDestroyed()) return;
          epoch++;
          switch (available) {
            case SUPPORTED_INSTALLED -> {
              status.setText(R.string.camera_state_8);
              start.setVisibility(View.VISIBLE);
              camera();
            }
            case SUPPORTED_APK_TOO_OLD, SUPPORTED_NOT_INSTALLED -> {
              release(
                "Google Play Services for AR needs installation or an update. You can continue manually."
              );
              install.setVisibility(View.VISIBLE);
            }
            case UNSUPPORTED_DEVICE_NOT_CAPABLE -> release(
              "This device does not support AR. Use the manual guide."
            );
            default -> release(
              "AR service unavailable. Use the manual guide or retry online."
            );
          }
        })
      );
    } catch (RuntimeException | LinkageError failure) {
      release("Unable to check AR support. The manual guide is available.");
    }
  }

  private void requestService() {
    try {
      if (
        ArCoreApk.getInstance().requestInstall(this, true) ==
        ArCoreApk.InstallStatus.INSTALLED
      ) check();
      else status.setText(R.string.camera_state_9);
    } catch (Exception | LinkageError failure) {
      release("AR setup unavailable. Continue with manual guidance.");
    }
  }

  @Override
  void onCameraGranted() {
    int token = ++epoch;
    long since = SystemClock.elapsedRealtime();
    start.setVisibility(View.GONE);
    stop.setVisibility(View.VISIBLE);
    status.setText(R.string.camera_state_10);
    setup.execute(() -> {
      Session created = null;
      try {
        created = new Session(this);
        Config config = new Config(created);
        config.setPlaneFindingMode(Config.PlaneFindingMode.DISABLED);
        config.setLightEstimationMode(Config.LightEstimationMode.DISABLED);
        AugmentedImageDatabase database = new AugmentedImageDatabase(created);
        Bitmap image = BitmapFactory.decodeResource(
          getResources(),
          R.drawable.tray
        );
        try {
          database.addImage(VisualRule.MARKER, image, .120f);
        } finally {
          if (image != null) image.recycle();
        }
        config.setAugmentedImageDatabase(database);
        created.configure(config);
        Session ready = created;
        runOnUiThread(() -> begin(token, ready, since));
      } catch (Exception | LinkageError unavailable) {
        if (created != null) created.close();
        runOnUiThread(() -> {
          if (token == epoch) release(
            "AR could not start. Use the manual instructions."
          );
        });
      }
    });
  }

  private void begin(int token, Session ready, long since) {
    if (token != epoch || isFinishing() || isDestroyed()) {
      close(ready);
      return;
    }
    session = ready;
    try {
      session.resume();
      surface = new GLSurfaceView(this);
      surface.setEGLContextClientVersion(2);
      surface.setRenderer(
        new MarkerRenderer(
          ready,
          surface,
          new MarkerRenderer.Listener() {
            boolean first = true;

            @Override
            public void state(String hint, int count) {
              long time = SystemClock.elapsedRealtime();
              if (first) {
                first = false;
                Log.i("KitsueLens", "ar_first_state_ms=" + (time - since));
              }
              runOnUiThread(() -> {
                if (epoch != token) return;
                observedAt = time;
                frames = count;
                status.removeCallbacks(expire);
                if (count > 0) status.postDelayed(expire, 405);
                if (!hint.contentEquals(status.getText())) status.setText(hint);
                save.setVisibility(
                  currentFrames() >= 5 ? View.VISIBLE : View.GONE
                );
              });
            }

            @Override
            public void unavailable() {
              runOnUiThread(() -> {
                if (epoch == token) release(
                  "Tracking unavailable. Close other camera apps and retry."
                );
              });
            }
          }
        )
      );
      stage.getChildAt(0).setVisibility(View.GONE);
      stage.addView(surface);
      surface.onResume();
      stage.requestRectangleOnScreen(
        new android.graphics.Rect(0, 0, stage.getWidth(), stage.getHeight())
      );
    } catch (Exception | LinkageError failure) {
      release("AR camera unavailable. Continue with the manual guide.");
    }
  }

  private void close(Session ready) {
    if (setup.isShutdown()) new Thread(ready::close, "Release AR").start();
    else setup.execute(ready::close);
  }

  private void release(String reason) {
    epoch++;
    frames = 0;
    status.removeCallbacks(expire);
    if (surface != null) {
      surface.onPause();
      stage.removeView(surface);
      surface = null;
    }
    if (session != null) {
      try {
        session.pause();
      } catch (RuntimeException ignored) {
        /* A failed resume can leave no running camera. */
      }
      close(session);
      session = null;
    }
    stage.getChildAt(0).setVisibility(View.VISIBLE);
    status.setText(reason);
    start.setVisibility(View.VISIBLE);
    install.setVisibility(View.GONE);
    stop.setVisibility(View.GONE);
    save.setVisibility(View.GONE);
  }

  @Override
  protected void onPause() {
    if (start.getVisibility() == View.GONE) release(
      "AR paused. Check availability to scan again."
    );
    super.onPause();
  }

  @Override
  protected void onDestroy() {
    status.removeCallbacks(expire);
    epoch++;
    setup.shutdown();
    super.onDestroy();
  }
}
