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
  private boolean bright = true;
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
        BitmapFactory.Options opts = new BitmapFactory.Options();
        if (id == R.drawable.uno_studio) {
          opts.inSampleSize = 1;
          opts.inJustDecodeBounds = true;
          BitmapFactory.decodeResource(getResources(), id, opts);
          opts.inJustDecodeBounds = false;
          while (opts.outWidth / opts.inSampleSize > 1700)
            opts.inSampleSize *= 2;
        }
        b = BitmapFactory.decodeResource(getResources(), id, opts);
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

  void show(String route, boolean motion, OrbitDock dock) {
    stop();
    generation++;
    bright = Spark.pilot(route);
    int color = bright
      ? route.equals("Welcome")
        ? 0xffffd2b0
        : route.equals("Today")
          ? 0xffbdeae1
          : 0xffd3ede9
      : switch (route) {
          case "Today", "Welcome", "Idea" -> 0xffc32549;
          case "Explore", "Swap", "Showcase" -> 0xff9e2447;
          case "Kit", "Projects", "Build" -> 0xff31557a;
          case "Lab", "Code", "Blueprint", "Sandbox" -> 0xff1d4267;
          case "Journal", "You", "Preferences" -> 0xff633043;
          default -> 0xff274358;
        };
    // On paper the dock and entering content carry the transition.
    illuminate(color, motion && !bright, dock);
  }

  void illuminate(int color, boolean motion, OrbitDock dock) {
    if (light != null) light.cancel();
    accent = color;
    bias = bright ? .08f : .97f;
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
        bright
          ? new int[] { Spark.PAPER, 0xffffffff, 0xfff4f9f5 }
          : new int[] { 0xff152c43, 0xff0e2032, Pulse.NIGHT },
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
