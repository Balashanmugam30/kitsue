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

  private final LruCache<Integer, Bitmap> photos = new LruCache<>(8);
  private final ExecutorService decoder = Executors.newSingleThreadExecutor();
  private volatile int generation;
  private final Paint base = new Paint(),
    glow = new Paint();
  private int accent = Spark.PEACH;
  private float bias = .96f,
    strength = 1;
  private ValueAnimator light;
  private View floating;

  Workbench(Context c) {
    super(c);
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }

  void photo(int id, Consumer<Bitmap> apply) {
    Bitmap cached = photos.get(id);
    if (cached != null) {
      apply.accept(cached);
      return;
    }
    int token = generation;
    if (decoder.isShutdown()) return;
    decoder.execute(() -> {
      if (token != generation) return;
      Bitmap b = photos.get(id);
      if (b == null) {
        // Illustration dimensions are bounded at export.
        b = BitmapFactory.decodeResource(getResources(), id);
        if (b == null) return;
        b.prepareToDraw();
        photos.put(id, b);
      }
      Bitmap ready = b;
      post(() -> {
        if (token == generation && !decoder.isShutdown()) apply.accept(ready);
      });
    });
  }

  void stop() {
    if (light != null) light.cancel();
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
      case "Welcome", "Idea", "Journal", "Showcase" -> 0xffffd2b0;
      case "Today", "Workspace", "Lab", "Kit" -> 0xffbdeae1;
      default -> 0xffd3ede9;
    };
    illuminate(color, false, dock);
  }

  void illuminate(int color, boolean motion, OrbitDock dock) {
    if (light != null) light.cancel();
    accent = color;
    bias = .08f;
    strength = 1;
    if (getWidth() > 0) shaders(getWidth(), getHeight());
    dock.tint(color);
    invalidate();
    if (motion && !Pulse.still(getContext())) {
      light = ValueAnimator.ofFloat(.3f, 1);
      light.setDuration(385);
      light.addUpdateListener(a -> {
        strength = (float) a.getAnimatedValue();
        invalidate();
      });
      light.start();
    }
  }

  private void shaders(int w, int h) {
    base.setShader(
      new LinearGradient(
        0,
        0,
        0,
        h,
        new int[] { Spark.PAPER, 0xffffffff, 0xfff4f9f5 },
        new float[] { 0, .48f, 1 },
        Shader.TileMode.CLAMP
      )
    );
    glow.setShader(
      new RadialGradient(
        w * bias,
        h * .21f,
        Math.max(w * .9f, h * .39f),
        new int[] {
          accent,
          androidx.core.graphics.ColorUtils.setAlphaComponent(accent, 105),
          accent & 0xffffff,
        },
        new float[] { 0, .5f, 1 },
        Shader.TileMode.CLAMP
      )
    );
  }

  @Override
  protected void onDraw(Canvas c) {
    c.drawPaint(base);
    glow.setAlpha((int) (207 * strength));
    c.drawPaint(glow);
  }
}
