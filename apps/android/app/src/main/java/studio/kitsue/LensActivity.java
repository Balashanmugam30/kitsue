package studio.kitsue;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.CameraState;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.core.UseCaseGroup;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LiveData;
import java.io.InputStream;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** CameraX occupies the entire window. Only the marked, centred crop reaches the offline model. */
public final class LensActivity extends InspectionActivity {

  private final ExecutorService worker = Executors.newSingleThreadExecutor();
  private volatile int epoch;
  private LensModel model;
  private PreviewView preview;
  private OpticsAim aim;
  private Pip companion;
  private Probe part;
  private Button start, stop, review, retake;
  private ProcessCameraProvider provider;
  private Preview stream;
  private LiveData<CameraState> cameraState;
  private ImageAnalysis analysis;
  private boolean running;
  private String candidate;
  private int family;
  private long freshUntil;
  private final Runnable expire = () -> {
    if (running && SystemClock.elapsedRealtime() >= freshUntil) {
      candidate = null;
      aim.show(true, false, -1);
      review.setVisibility(View.GONE);
      state("View interrupted");
      message("Hold one part steady or restart analysis.");
    }
  };

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);
    preview = new PreviewView(this);
    preview.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
    preview.setScaleType(PreviewView.ScaleType.FILL_CENTER);
    preview.setVisibility(View.GONE);
    stage.addView(preview, FILL, FILL);
    aim = new OpticsAim(this);
    stage.addView(aim, FILL, FILL);
    Button placement = new Button(this);
    style(placement, "Placement guide", false, () -> {
      if (running) stopCamera("Start again when you’re ready.");
      startActivity(new Intent(this, PlacementActivity.class));
    });
    placement.setBackground(
      new android.graphics.drawable.RippleDrawable(
        android.content.res.ColorStateList.valueOf(0x38ffffff),
        glass(25),
        null
      )
    );
    placement.setMaxWidth(dp(wide ? 175 : 138));
    bar.addView(
      placement,
      new android.widget.LinearLayout.LayoutParams(AUTO, AUTO)
    );
    companion = new Pip(this, Pip.Mood.CURIOUS);
    android.widget.FrameLayout.LayoutParams pose =
      new android.widget.FrameLayout.LayoutParams(
        dp(wide ? 96 : 186),
        dp(wide ? 96 : 186),
        android.view.Gravity.TOP |
          (wide
            ? android.view.Gravity.START
            : android.view.Gravity.CENTER_HORIZONTAL)
      );
    pose.topMargin = dp(wide ? 102 : 126);
    pose.leftMargin = wide ? dp(60) : 0;
    stage.addView(companion, pose);
    part = new Probe(this);
    android.widget.FrameLayout.LayoutParams framing =
      new android.widget.FrameLayout.LayoutParams(
        dp(243),
        dp(64),
        android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL
      );
    framing.topMargin = dp(318);
    if (
      !wide &&
      getResources().getConfiguration().screenHeightDp > 748 &&
      getResources().getConfiguration().fontScale < 1.18f
    ) stage.addView(part, framing);
    aim.setVisibility(View.GONE);
    state("Identify parts with Lens");
    message(
      "Centre one loose part on a plain surface. Lens suggests a family. You confirm the model. Analysis stays on device. No frames saved."
    );
    start = action("Start analysis", true, this::camera);
    review = action("Review category", true, this::review);
    review.setVisibility(View.GONE);
    retake = action("Retake", false, this::camera);
    retake.setVisibility(View.GONE);
    stop = action("Stop analysis", false, () ->
      stopCamera("Start again when you’re ready.")
    );
    stop.setVisibility(View.GONE);
    action("Choose manually", false, () -> {
      setResult(RESULT_OK, new Intent().putExtra("manual", true));
      finish();
    });
    (
      (android.widget.LinearLayout.LayoutParams) placement.getLayoutParams()
    ).setMarginEnd(dp(8));
    icon(R.drawable.ic_idea, "About Lens", this::about);
  }

  private void about() {
    TextView text = label(15, MUTED, false);
    text.setPadding(dp(24), dp(16), dp(24), dp(16));
    text.setLinkTextColor(LIGHT);
    text.setBackgroundColor(0xff14273b);
    text.setText(
      Html.fromHtml(
        "Keep one loose item in the centre. Clutter, low light and unfamiliar objects can cause false matches. " +
          "Check the markings, exact model and quantity yourself. Lens cannot test condition or wiring." +
          "<br><br>RGB model trained on crops from " +
          "<a href=\"https://doi.org/10.17632/6scy6h8sjz.2\">ElectroCom61 v2</a>, Faiyaz et al. · " +
          "<a href=\"https://creativecommons.org/licenses/by/4.0/\">CC BY 4.0</a>.",
        Html.FROM_HTML_MODE_LEGACY
      )
    );
    text.setMovementMethod(LinkMovementMethod.getInstance());
    var scroll = new android.widget.ScrollView(this);
    scroll.addView(text);
    new android.app.AlertDialog.Builder(
      this,
      android.R.style.Theme_Material_Dialog_Alert
    )
      .setTitle("Experimental Lens")
      .setView(scroll)
      .setPositiveButton("Close", null)
      .show();
  }

  void showResult(
    String stable,
    int best,
    boolean lit,
    boolean other,
    long time
  ) {
    boolean changed = candidate == null && stable != null;
    candidate = stable;
    family = best;
    freshUntil = time + 700;
    status.removeCallbacks(expire);
    status.postDelayed(
      expire,
      Math.max(1, freshUntil - SystemClock.elapsedRealtime() + 1)
    );
    part.setVisibility(View.GONE);
    companion.setVisibility(View.GONE);
    aim.setVisibility(View.VISIBLE);
    aim.show(true, stable != null, -1);
    review.setVisibility(stable != null ? View.VISIBLE : View.GONE);
    if (stable != null) {
      state("Possible " + stable.toLowerCase(java.util.Locale.ROOT));
      message("Family suggestion only. Check the markings yourself.");
      if (changed) reveal();
    } else if (!lit) {
      state("Poor visibility");
      message("Improve the light and contrast.");
    } else if (other) {
      state("Unknown part");
      message("Try one part against a plain background.");
    } else {
      state("Uncertain");
      message("Centre one part inside the corners. Hold steady.");
    }
  }

  private void review() {
    if (candidate == null || SystemClock.elapsedRealtime() >= freshUntil) {
      expire.run();
      return;
    }
    String label = candidate;
    stopCamera(
      "Confirm the exact model and count in My Kit. Nothing has been added."
    );
    part.setVisibility(View.GONE);
    companion.setVisibility(View.GONE);
    aim.setVisibility(View.VISIBLE);
    aim.show(false, false, family);
    state("Possible " + label.toLowerCase(java.util.Locale.ROOT));
    style(start, "Choose exact model", true, () -> {
      setResult(RESULT_OK, new Intent().putExtra("category", label));
      finish();
    });
    retake.setVisibility(View.VISIBLE);
    reveal();
  }

  @Override
  void onPermissionRestored() {
    start.setVisibility(View.VISIBLE);
  }

  @Override
  void onDenied(boolean blocked) {
    aim.setVisibility(View.GONE);
    part.setVisibility(View.VISIBLE);
    companion.setVisibility(View.VISIBLE);
    companion.react(Pip.Mood.UNCERTAIN);
    state("Camera off");
    message(
      blocked
        ? "Allow camera access in app settings or choose a part manually."
        : "Camera permission denied. Retry or choose a part manually."
    );
    style(start, "Start analysis", true, this::camera);
    start.setVisibility(blocked ? View.GONE : View.VISIBLE);
    retake.setVisibility(View.GONE);
  }

  @Override
  void onCameraGranted() {
    if (running || isFinishing() || isDestroyed()) return;
    running = true;
    final int token = ++epoch;
    part.setVisibility(View.GONE);
    companion.setVisibility(View.GONE);
    aim.setVisibility(View.VISIBLE);
    preview.setVisibility(View.VISIBLE);
    aim.show(true, false, -1);
    state("Getting ready");
    retake.setVisibility(View.GONE);
    start.setVisibility(View.GONE);
    stop.setVisibility(View.VISIBLE);
    status.setText(R.string.camera_state_4);
    long since = SystemClock.elapsedRealtime();
    worker.execute(() -> {
      try {
        if (model == null) {
          try (InputStream bytes = getAssets().open("color.json")) {
            model = LensModel.color(bytes);
          }
          Log.i(
            "KitsueLens",
            "model_load_ms=" + (SystemClock.elapsedRealtime() - since)
          );
        }
        runOnUiThread(() -> {
          if (epoch == token) preview.post(() -> {
            if (epoch == token) bind(token, since);
          });
        });
      } catch (Exception e) {
        fail(token, "Local model unavailable or damaged. Use manual entry.");
      }
    });
  }

  private void fail(int token, String message) {
    runOnUiThread(() -> {
      if (token == epoch) stopCamera(message);
    });
  }

  private void bind(int token, long since) {
    status.setText(R.string.camera_state_5);
    var future = ProcessCameraProvider.getInstance(this);
    future.addListener(() -> {
      if (token != epoch) return;
      try {
        provider = future.get();
        if (preview.getDisplay() == null || preview.getViewPort() == null) {
          fail(token, "Camera view changed. Start again.");
          return;
        }
        int rotation = preview.getDisplay().getRotation();
        Preview live = new Preview.Builder()
          .setTargetRotation(rotation)
          .build();
        live.setSurfaceProvider(preview.getSurfaceProvider());
        analysis = new ImageAnalysis.Builder()
          .setTargetRotation(rotation)
          .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
          .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
          .build();
        analysis.setAnalyzer(worker, new Pipeline(token, since));
        stream = live;
        var group = new UseCaseGroup.Builder()
          .addUseCase(live)
          .addUseCase(analysis)
          .setViewPort(preview.getViewPort())
          .build();
        var camera = provider.bindToLifecycle(
          this,
          CameraSelector.DEFAULT_BACK_CAMERA,
          group
        );
        cameraState = camera.getCameraInfo().getCameraState();
        cameraState.observe(this, state -> {
          if (state.getError() != null) fail(
            token,
            "Camera unavailable. Close other camera apps and retry."
          );
        });
      } catch (Exception failure) {
        fail(token, "Rear camera unavailable. Use manual entry.");
      }
    }, ContextCompat.getMainExecutor(this));
  }

  private void stopCamera(String reason) {
    epoch++;
    running = false;
    status.removeCallbacks(expire);
    if (cameraState != null) cameraState.removeObservers(this);
    cameraState = null;
    if (analysis != null) analysis.clearAnalyzer();
    if (provider != null && stream != null && analysis != null) provider.unbind(
      stream,
      analysis
    );
    stream = null;
    analysis = null;
    provider = null;
    candidate = null;
    preview.setVisibility(View.GONE);
    aim.show(false, false, -1);
    aim.setVisibility(View.GONE);
    part.setVisibility(View.VISIBLE);
    companion.setVisibility(View.VISIBLE);
    companion.react(Pip.Mood.UNCERTAIN);
    state("Camera off");
    message(reason);
    style(start, "Start analysis", true, this::camera);
    start.setVisibility(View.VISIBLE);
    stop.setVisibility(View.GONE);
    review.setVisibility(View.GONE);
  }

  @Override
  protected void onPause() {
    if (running) stopCamera("Preview paused. Start analysis to resume.");
    super.onPause();
  }

  @Override
  protected void onDestroy() {
    status.removeCallbacks(expire);
    epoch++;
    worker.shutdown();
    super.onDestroy();
  }

  private final class Pipeline implements ImageAnalysis.Analyzer {

    private final int token;
    private final long since;
    private final LensModel.Filter filter = new LensModel.Filter();
    private final long[] conversion = new long[40];
    private final long[] inference = new long[40],
      processing = new long[40];
    private long next;
    private int samples;
    private boolean first = true;

    Pipeline(int token, long since) {
      this.token = token;
      this.since = since;
    }

    @Override
    public void analyze(ImageProxy image) {
      try {
        long time = SystemClock.elapsedRealtime();
        if (token != epoch || time < next) return;
        next = time + 150; // no faster than ~7 sampled frames per second
        if (first) {
          Log.i("KitsueLens", "first_frame_ms=" + (time - since));
          first = false;
        }
        long began = System.nanoTime();
        var crop = image.getCropRect();
        int side = OpticsAim.sampleSide(crop.width(), crop.height());
        ImageProxy.PlaneProxy y = image.getPlanes()[0];
        boolean lit = LensModel.sample(
          y.getBuffer(),
          y.getRowStride(),
          y.getPixelStride(),
          crop.centerX() - side / 2,
          crop.centerY() - side / 2,
          side,
          side,
          image.getImageInfo().getRotationDegrees(),
          model.pixels
        );
        long startNs = System.nanoTime();
        int best = lit ? model.predict() : -1;
        long endNs = System.nanoTime();
        if (lit && samples < inference.length) {
          conversion[samples] = (startNs - began) / 1000;
          inference[samples] = (endNs - startNs) / 1000;
          processing[samples] = (endNs - began) / 1000;
          if (++samples == inference.length) {
            Arrays.sort(conversion);
            Arrays.sort(inference);
            Arrays.sort(processing);
            Log.i(
              "KitsueLens",
              "n=40 inference_us_p50=" +
                inference[19] +
                " p95=" +
                inference[37] +
                " sample_inference_us_p50=" +
                processing[19] +
                " p95=" +
                processing[37] +
                " preprocess_us_p50=" +
                conversion[19] +
                " p95=" +
                conversion[37]
            );
          }
        }
        float score = lit ? model.scores[best] : 0;
        String stable = filter.update(
          image.getImageInfo().getTimestamp(),
          lit ? model.labels[best] : null,
          score,
          model.threshold
        );
        boolean other = lit && "Other".equalsIgnoreCase(model.labels[best]);
        runOnUiThread(() -> {
          if (
            token != epoch || SystemClock.elapsedRealtime() >= time + 700
          ) return;
          showResult(stable, best, lit, other, time);
        });
      } catch (RuntimeException malformed) {
        fail(token, "Could not analyse this camera format. Use manual entry.");
      } finally {
        image.close();
      }
    }
  }
}
