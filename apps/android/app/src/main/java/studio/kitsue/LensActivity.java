package studio.kitsue;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.util.Rational;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.core.UseCaseGroup;
import androidx.camera.core.ViewPort;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import java.io.InputStream;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A user-framed experimental category classifier. It cannot identify variants or count parts. */
public final class LensActivity extends InspectionActivity {

  private final ExecutorService worker = Executors.newSingleThreadExecutor();
  private volatile int epoch;
  private LensModel model;
  private PreviewView preview;
  private TextView caption;
  private Button start, stop, review;
  private String candidate;
  private long freshUntil;
  private final Runnable expire = () -> {
    if (candidate != null && SystemClock.elapsedRealtime() >= freshUntil) {
      candidate = null;
      review.setVisibility(View.GONE);
      status.setText(R.string.camera_state_3);
      caption.setText(R.string.uncertain);
    }
  };
  private ProcessCameraProvider provider;
  private ImageAnalysis analysis;

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);
    heading("Lens lab");
    line(
      "Experimental · Centre one loose part in the square. Multiple objects, clutter and unknown parts can give false matches. No frames are saved."
    );
    status = line(
      "Camera off. Your kit changes only after you confirm an exact model and quantity."
    );
    status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    FrameLayout box = add(new FrameLayout(this), dp(248));
    preview = new PreviewView(this);
    preview.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
    preview.setScaleType(PreviewView.ScaleType.FILL_CENTER);
    box.addView(
      preview,
      new FrameLayout.LayoutParams(dp(248), dp(248), Gravity.CENTER)
    );
    GradientDrawable guide = new GradientDrawable();
    guide.setStroke(dp(3), getColor(R.color.action));
    preview.setForeground(guide);
    caption = new TextView(this);
    caption.setTextColor(getColor(R.color.white));
    caption.setBackgroundColor(getColor(R.color.ink));
    caption.setPadding(dp(8), dp(5), dp(8), dp(5));
    caption.setGravity(Gravity.CENTER);
    caption.setText(R.string.camera_state_2);
    box.addView(
      caption,
      new FrameLayout.LayoutParams(
        dp(242),
        -2,
        Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
      )
    );
    start = action("Start analysis", true, this::camera);
    stop = action("Stop analysis", false, () -> stopCamera("Preview stopped."));
    review = action("Review category", true, this::review);
    review.setVisibility(View.GONE);
    stop.setVisibility(View.GONE);
    action("Back to Lens", false, this::finish);
    TextView credit = line(
      Html.fromHtml(
        "Model trained with crops from <a href=\"https://doi.org/10.17632/6scy6h8sjz.2\">ElectroCom61 v2</a>, Faiyaz et al. · <a href=\"https://creativecommons.org/licenses/by/4.0/\">CC BY 4.0</a>",
        Html.FROM_HTML_MODE_LEGACY
      )
    );
    credit.setMovementMethod(LinkMovementMethod.getInstance());
  }

  private void review() {
    if (candidate == null || SystemClock.elapsedRealtime() > freshUntil) {
      status.setText(R.string.camera_state_3);
      review.setVisibility(View.GONE);
      return;
    }
    String label = candidate;
    stopCamera("Preview stopped.");
    new android.app.AlertDialog.Builder(this)
      .setTitle("Review “" + label + "”")
      .setMessage(
        "Is this the correct category for the single part you showed? Check the markings next. Nothing has been added."
      )
      .setNegativeButton("Discard", null)
      .setPositiveButton("Choose exact model", (d, which) -> {
        setResult(RESULT_OK, new Intent().putExtra("category", label));
        finish();
      })
      .show();
  }

  @Override
  void onCameraGranted() {
    final int token = ++epoch;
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
          if (epoch == token) bind(token, since);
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
        provider.unbindAll();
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
        ViewPort square = new ViewPort.Builder(new Rational(1, 1), rotation)
          .setScaleType(ViewPort.FILL_CENTER)
          .build();
        var group = new UseCaseGroup.Builder()
          .addUseCase(live)
          .addUseCase(analysis)
          .setViewPort(square)
          .build();
        var camera = provider.bindToLifecycle(
          this,
          CameraSelector.DEFAULT_BACK_CAMERA,
          group
        );
        camera
          .getCameraInfo()
          .getCameraState()
          .observe(this, state -> {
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

  private void stopCamera(String message) {
    epoch++;
    status.removeCallbacks(expire);
    if (analysis != null) analysis.clearAnalyzer();
    analysis = null;
    if (provider != null) provider.unbindAll();
    provider = null;
    candidate = null;
    status.setText(message);
    caption.setText(R.string.camera_state_2);
    start.setVisibility(View.VISIBLE);
    stop.setVisibility(View.GONE);
    review.setVisibility(View.GONE);
  }

  @Override
  protected void onStop() {
    if (stop.getVisibility() == View.VISIBLE) stopCamera(
      "Preview stopped. Start analysis to resume."
    );
    super.onStop();
  }

  @Override
  protected void onDestroy() {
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
        ImageProxy.PlaneProxy y = image.getPlanes()[0];
        boolean lit = LensModel.sample(
          y.getBuffer(),
          y.getRowStride(),
          y.getPixelStride(),
          crop.left,
          crop.top,
          crop.width(),
          crop.height(),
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
        String state = !lit
          ? "Poor visibility"
          : stable == null
            ? getString(R.string.uncertain)
            : stable + " · score " + (int) (score * 100) + "%";
        runOnUiThread(() -> {
          if (
            token != epoch || SystemClock.elapsedRealtime() > time + 700
          ) return;
          candidate = stable;
          freshUntil = time + 700;
          status.removeCallbacks(expire);
          if (stable != null) status.postDelayed(
            expire,
            Math.max(1, freshUntil - SystemClock.elapsedRealtime() + 1)
          );
          review.setVisibility(stable != null ? View.VISIBLE : View.GONE);
          if (!state.contentEquals(caption.getText())) caption.setText(state);
          String hint = !lit
            ? "Improve light and contrast."
            : stable == null
              ? "No stable match. Try one item on a plain background."
              : "Model scores can be wrong. Check the category and part markings.";
          if (!hint.contentEquals(status.getText())) status.setText(hint);
        });
      } catch (RuntimeException malformed) {
        fail(token, "Could not analyse this camera format. Use manual entry.");
      } finally {
        image.close();
      }
    }
  }
}
