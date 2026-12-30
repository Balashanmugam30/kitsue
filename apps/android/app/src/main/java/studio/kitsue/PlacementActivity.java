package studio.kitsue;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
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
      state("Tracking paused");
      status.setText(R.string.tracking_paused);
    }
  };
  private Session session;
  private GLSurfaceView surface;
  private Button start, stop, save, install, confirm, previous, next;
  private TextView stageNumber, instruction, notice;
  private LinearLayout pager;
  private OpticsPrint target;
  private int step;

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);
    target = new OpticsPrint(this);
    stage.addView(target, FILL, FILL);
    state("Uno R3 placement");
    message("AR tracks the print only. Check the board by hand.");
    instruction = add(label(16, INK, false), 12);
    instruction.setAccessibilityLiveRegion(
      View.ACCESSIBILITY_LIVE_REGION_POLITE
    );
    pager = add(new LinearLayout(this), 8);
    pager.setGravity(Gravity.CENTER);
    previous = new Button(this);
    style(previous, "Previous", false, () -> move(step - 1));
    next = new Button(this);
    style(next, "Next", false, () -> move(step + 1));
    stageNumber = label(14, MUTED, false);
    stageNumber.setTypeface(getResources().getFont(R.font.plex_mono));
    stageNumber.setPadding(dp(10), 0, dp(10), 0);
    pager.addView(previous, new LinearLayout.LayoutParams(0, AUTO, 1));
    pager.addView(stageNumber);
    pager.addView(next, new LinearLayout.LayoutParams(0, AUTO, 1));
    move(saved == null ? 0 : saved.getInt("guideStep", 0));

    save = action(
      attached() ? "Record visible marker" : "Review visible marker",
      true,
      () -> {
        int count = currentFrames();
        if (count >= 5) {
          if (attached()) returnObservation(
            VisualRule.observation("marker", count, false)
          );
          else release(
            "Print observed. To record a check, open the guide from an Uno build."
          );
        } else status.setText(R.string.camera_state_6);
      }
    );
    save.setVisibility(View.GONE);
    stop = action("Stop AR", false, () ->
      release("AR stopped. Continue by hand.")
    );
    stop.setVisibility(View.GONE);
    start = action("Check AR availability", true, this::check);
    install = action("Request AR service setup", false, this::requestService);
    install.setVisibility(View.GONE);
    confirm = action("I checked placement by hand", false, () -> {
      new android.app.AlertDialog.Builder(
        this,
        android.R.style.Theme_Material_Dialog_Alert
      )
        .setTitle(attached() ? "Record a manual check?" : "Finish practice?")
        .setMessage(
          attached()
            ? "Confirm you inspected placement yourself. This won’t mark a build complete."
            : "To save a check, open Placement guide from an Uno build. Practice leaves your journal unchanged."
        )
        .setPositiveButton(attached() ? "Record check" : "Done", (d, which) -> {
          if (attached()) returnObservation(
            VisualRule.observation("placement", 0, true)
          );
          else finish();
        })
        .setNegativeButton("Cancel", null)
        .show();
    });
    notice = add(label(13, MUTED, false), 10);
    notice.setText(
      Html.fromHtml(
        "Optional AR uses Google Play Services for AR (ARCore) and may connect to the network. " +
          "Kitsue saves no camera frames. <a href=\"https://policies.google.com/terms\">Terms</a> · " +
          "<a href=\"https://policies.google.com/privacy\">Privacy</a> · " +
          "<a href=\"https://support.google.com/ar?p=how-google-play-services-for-ar-handles-your-data\">How Google uses data</a>",
        Html.FROM_HTML_MODE_LEGACY
      )
    );
    notice.setLinkTextColor(0xffffaabd);
    notice.setMovementMethod(LinkMovementMethod.getInstance());
  }

  private boolean attached() {
    String project = getIntent().getStringExtra("project");
    return (
      project != null &&
      !project.isEmpty() &&
      getIntent().getIntExtra("revision", 0) > 0
    );
  }

  private void move(int cursor) {
    step = Math.min(2, Math.max(0, cursor));
    previous.setEnabled(step > 0);
    previous.setAlpha(step > 0 ? 1 : .56f);
    next.setEnabled(step < 2);
    next.setAlpha(step < 2 ? 1 : .56f);
    stageNumber.setText(getString(R.string.optics_step, step + 1));
    instruction.setText(
      switch (step) {
        case 0 -> R.string.optics_prepare;
        case 1 -> R.string.optics_position;
        default -> R.string.optics_check;
      }
    );
    if (!Pulse.still(this) && instruction.isLaidOut()) {
      instruction.animate().cancel();
      instruction.setAlpha(.6f);
      instruction.animate().alpha(1).setDuration(180).start();
    }
  }

  @Override
  protected void onSaveInstanceState(Bundle out) {
    out.putInt("guideStep", step);
    super.onSaveInstanceState(out);
  }

  private void setManual(boolean visible) {
    int visibility = visible ? View.VISIBLE : View.GONE;
    pager.setVisibility(visibility);
    notice.setVisibility(visibility);
    confirm.setVisibility(visibility);
    instruction.setVisibility(visibility);
    sheet.scrollTo(0, 0);
  }

  @Override
  void onDenied(boolean blocked) {
    release(
      blocked
        ? "Allow camera access in app settings or follow the steps by hand."
        : "Camera permission denied. Retry or follow the steps by hand."
    );
    if (blocked) start.setVisibility(View.GONE);
  }

  @Override
  void onPermissionRestored() {
    start.setVisibility(View.VISIBLE);
  }

  private int currentFrames() {
    return SystemClock.elapsedRealtime() - observedAt < 400 ? frames : 0;
  }

  private void check() {
    int token = ++epoch;
    install.setVisibility(View.GONE);
    start.setVisibility(View.GONE);
    state("Checking availability");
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
              state("Camera required");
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
    if (isFinishing() || isDestroyed() || session != null) return;
    setManual(false);
    state("Starting AR");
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
                if (time < observedAt) return;
                observedAt = time;
                frames = count;
                status.removeCallbacks(expire);
                int fresh = currentFrames();
                if (fresh > 0) status.postDelayed(
                  expire,
                  Math.max(1, 401 - (SystemClock.elapsedRealtime() - time))
                );
                boolean tracked = fresh >= 5;
                PlacementActivity.this.state(
                  tracked
                    ? "Print tracked"
                    : fresh > 0
                      ? "Hold steady"
                      : "Find the reference"
                );
                if (count > 0 && fresh == 0) status.setText(
                  R.string.tracking_paused
                );
                else message(hint);
                if (tracked && save.getVisibility() != View.VISIBLE) reveal();
                save.setVisibility(tracked ? View.VISIBLE : View.GONE);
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
      target.setVisibility(View.GONE);
      stage.addView(surface, FILL, FILL);
      surface.onResume();
      state("Find the reference");
      message("Show the entire tray print. Keep the Uno disconnected.");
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
    observedAt = 0;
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
    target.setVisibility(View.VISIBLE);
    setManual(true);
    state("Manual guide");
    message(reason);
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
