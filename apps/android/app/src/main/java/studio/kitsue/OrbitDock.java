package studio.kitsue;

import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/** A floating control strip with one interruptible selection animation. */
final class OrbitDock extends LinearLayout {

  private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final RectF capsule = new RectF(),
    rim = new RectF();
  private float index = 0,
    stretch;
  private ValueAnimator move;
  private Shader shell, glint, lens;
  private int accent = Pulse.PINK;

  OrbitDock(Context c) {
    super(c);
    setOrientation(HORIZONTAL);
    setGravity(Gravity.CENTER_VERTICAL);
    setPadding(d(9), d(12), d(9), d(12));
    setClipChildren(false);
    setWillNotDraw(false);
  }

  private int d(int n) {
    return Pulse.d(getContext(), n);
  }

  void tint(int color) {
    accent = color;
    if (getWidth() > 0) shade(getWidth(), getHeight());
  }

  private void shade(int w, int h) {
    boolean flat = Pulse.solid(getContext());
    int tint = androidx.core.graphics.ColorUtils.blendARGB(
      0xff28455f,
      accent,
      .15f
    );
    rim.set(d(4), d(6), w - d(4), h - d(6));
    shell = new LinearGradient(
      0,
      0,
      w,
      h,
      new int[] {
        flat ? Pulse.PETROL : tint,
        flat ? Pulse.PETROL : 0xf2173047,
        flat ? Pulse.PETROL : 0xf0102234,
        flat ? Pulse.PETROL : 0xfa233e56,
      },
      null,
      Shader.TileMode.CLAMP
    );
    glint = new LinearGradient(
      0,
      0,
      w,
      h,
      new int[] { 0xbbf8fbff, 0x27aecbde, 0x66ffe1eb, 0x258db4dd, 0x7ab5c8d9 },
      null,
      Shader.TileMode.CLAMP
    );
    lens = new LinearGradient(
      0,
      d(5),
      0,
      h - d(10),
      new int[] { 0xffff829b, Pulse.PINK, 0xffda2e52 },
      null,
      Shader.TileMode.CLAMP
    );
    invalidate();
  }

  @Override
  protected void onSizeChanged(int w, int h, int ow, int oh) {
    if (w > 0 && h > 0) shade(w, h);
  }

  void select(int to, boolean animate) {
    if (move != null) move.cancel();
    stretch = 0;
    if (!animate || Pulse.still(getContext())) {
      index = to;
      invalidate();
      return;
    }
    move = ValueAnimator.ofFloat(index, to);
    move.setDuration(305);
    move.setInterpolator(new OvershootInterpolator(.58f));
    move.addUpdateListener(a -> {
      index = (Float) a.getAnimatedValue();
      stretch = (float) Math.sin(
        Math.PI * Math.min(1f, a.getAnimatedFraction())
      );
      invalidate();
    });
    move.start();
  }

  @Override
  protected void onDetachedFromWindow() {
    if (move != null) move.cancel();
    super.onDetachedFromWindow();
  }

  private void fill(
    Canvas c,
    RectF rect,
    Shader shader,
    int color,
    float stroke
  ) {
    paint.setColor(color);
    paint.setShader(shader);
    paint.setStyle(stroke == 0 ? Paint.Style.FILL : Paint.Style.STROKE);
    paint.setStrokeWidth(stroke);
    c.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, paint);
  }

  @Override
  protected void onDraw(Canvas c) {
    if (shell == null || getChildCount() != 5) return;
    float unit = (getWidth() - getPaddingLeft() - getPaddingRight()) / 5f;
    capsule.set(rim);
    capsule.offset(0, d(4));
    fill(c, capsule, null, 0x60020a14, 0);
    fill(c, rim, shell, Color.WHITE, 0);
    fill(c, rim, glint, Color.WHITE, Math.max(1, d(1) * .6f));
    float cx = getPaddingLeft() + unit * (index + .5f),
      hw = unit * (.48f + .06f * stretch);
    capsule.set(cx - hw, rim.top + d(5), cx + hw, rim.bottom - d(5));
    fill(c, capsule, null, 0xfff6f5f1, 0);
    fill(c, capsule, null, 0xccffffff, 1f);
    float radius = Math.min(d(29), unit * .46f);
    cx = getWidth() / 2f;
    capsule.set(cx - radius, rim.top - d(4), cx + radius, rim.bottom - d(3));
    fill(c, capsule, null, Pulse.NIGHT, d(4));
    fill(c, capsule, lens, Color.WHITE, 0);
    fill(c, capsule, glint, Color.WHITE, d(1) * .65f);
  }
}
