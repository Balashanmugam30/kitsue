package studio.kitsue;

import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.util.LruCache;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** One continuous edge-to-edge light field. No camera or window capture. */
final class Workbench extends View {

  private final LruCache<Integer, Bitmap> photos = new LruCache<>(6144) {
    @Override
    protected int sizeOf(Integer key, Bitmap value) {
      return Math.max(1, value.getAllocationByteCount() / 1024);
    }
  };
  private final ExecutorService decoder = Executors.newSingleThreadExecutor();
  private volatile int generation;
  private final Paint base = new Paint();
  private final Paint filter = new Paint(Paint.FILTER_BITMAP_FLAG);
  private final Rect bounds = new Rect();
  private Bitmap field;
  private int accent = Spark.PEACH;
  private final float bias = .54f;
  private View floating;

  Workbench(Context c) {
    super(c);
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }

  void photo(int id, Consumer<Bitmap> apply) {
    photo(id, 280, apply);
  }

  void photo(int id, int dp, Consumer<Bitmap> apply) {
    int target = Pulse.d(getContext(), dp);
    int sample = target <= 160 ? 4 : target <= 360 ? 2 : 1;
    int key = id * 8 + sample;
    Bitmap cached = photos.get(key);
    if (cached != null) {
      apply.accept(cached);
      return;
    }
    int token = generation;
    if (decoder.isShutdown()) return;
    decoder.execute(() -> {
      if (token != generation) return;
      Bitmap b = photos.get(key);
      if (b == null) {
        // Illustration dimensions are bounded at export.
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        b = BitmapFactory.decodeResource(getResources(), id, opts);
        if (b == null) return;
        b.prepareToDraw();
        photos.put(key, b);
      }
      Bitmap ready = b;
      post(() -> {
        if (token == generation && !decoder.isShutdown()) apply.accept(ready);
      });
    });
  }

  void stop() {
    floating = null;
  }

  void close() {
    stop();
    generation++;
    decoder.shutdownNow();
    photos.evictAll();
  }

  void parallax(int y) {
    if (
      floating != null && !Pulse.still(getContext())
    ) floating.setTranslationY(Math.min(y * .10f, Pulse.d(getContext(), 14)));
  }

  void lift(View target) {
    floating = target;
  }

  @Override
  protected void onSizeChanged(int w, int h, int oldW, int oldH) {
    if (w > 0 && h > 0) shaders(w, h);
  }

  void show(String route, OrbitDock dock) {
    stop();
    generation++;
    // Even pages without a dedicated reference inherit the Spark White surface.
    int color = switch (route) {
      case "Welcome" -> 0xffffcc95;
      case "Idea", "Journal", "Showcase" -> 0xffffead3;
      case "Today" -> 0xff93dcd0;
      case "Workspace", "Lab", "Kit" -> 0xffcdf0e4;
      default -> 0xffd3ede9;
    };
    illuminate(color, false, dock);
  }

  void illuminate(int color, boolean motion, OrbitDock dock) {
    if (!motion && color == accent && base.getShader() != null) {
      dock.tint(color);
      return;
    }
    accent = color;

    if (getWidth() > 0) shaders(getWidth(), getHeight());
    dock.tint(color);
    invalidate();
  }

  private void shaders(int w, int h) {
    // One opaque draw covers the window. No overlaid full-height glow surface.
    int width = Math.max(1, w / 8),
      height = Math.max(1, h / 8);
    bounds.set(0, 0, w, h);
    if (
      field == null || field.getWidth() != width || field.getHeight() != height
    ) {
      field = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
      field.setHasAlpha(false);
    }
    int mid = androidx.core.graphics.ColorUtils.blendARGB(
      accent,
      Spark.PAPER,
      .50f
    );
    base.setShader(
      new RadialGradient(
        width * bias,
        height * .27f,
        Math.max(width * .78f, height * .55f),
        new int[] { accent, mid, Spark.PAPER },
        new float[] { 0, .54f, 1 },
        Shader.TileMode.CLAMP
      )
    );
    // Reuse a low-frequency color field. Only size and tint changes evaluate the gradient.
    new Canvas(field).drawPaint(base);
  }

  @Override
  protected void onDraw(Canvas c) {
    if (field != null) c.drawBitmap(field, null, bounds, filter);
  }
}
