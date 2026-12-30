package studio.kitsue;

import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/** Palette, material and motion policy shared by the workshop and camera activities. */
final class Pulse {

  static final int PINK = 0xfff74468,
    HOT = 0xffff6685,
    DEPTH = 0xffb31d3b,
    CRIMSON = 0xff79152a,
    PETROL = 0xff14273b,
    STEEL = 0xff223e5c,
    NIGHT = 0xff091724,
    PAPER = 0xfff6f5f1,
    SECOND = 0xffb5c8d9,
    DARK = 0xff101820;
  private static boolean reduce, plain;

  static void preferences(boolean motion, boolean solid) {
    reduce = motion;
    plain = solid;
  }

  static boolean still(Context context) {
    return reduce || !ValueAnimator.areAnimatorsEnabled();
  }

  static boolean solid(Context context) {
    return plain;
  }

  static int d(Context c, int n) {
    return Math.round(c.getResources().getDisplayMetrics().density * n);
  }

  static GradientDrawable panel(Context c, int radius, int... colors) {
    GradientDrawable g = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR,
      colors
    );
    g.setCornerRadius(d(c, radius));
    g.setStroke(Math.max(1, d(c, 1) / 2), 0x42c1e1ff);
    return g;
  }

  static Drawable controls(Context c, boolean action) {
    GradientDrawable g = action
      ? panel(c, 18, 0xffff8095, HOT, 0xfffa536f)
      : panel(c, 16, 0xff223e5c, 0xff172f47);
    return new RippleDrawable(
      android.content.res.ColorStateList.valueOf(0x3dffffff),
      g,
      null
    );
  }

  static void press(View target) {
    target.setOnTouchListener((v, e) -> {
      if (!still(v.getContext())) {
        int phase = e.getActionMasked();
        if (
          phase == MotionEvent.ACTION_DOWN ||
          phase == MotionEvent.ACTION_CANCEL ||
          phase == MotionEvent.ACTION_UP
        ) {
          boolean down = phase == MotionEvent.ACTION_DOWN;
          float size = down ? .97f : 1f;
          v.animate()
            .scaleX(size)
            .scaleY(size)
            .translationZ(d(v.getContext(), down ? 1 : 4))
            .setDuration(down ? 105 : 180)
            .setInterpolator(new DecelerateInterpolator())
            .start();
        }
      }
      return false;
    });
  }

  static void enter(View v, int dy, int ms) {
    if (still(v.getContext())) return;
    v.animate().cancel();
    v.setAlpha(.65f);
    v.setTranslationY(d(v.getContext(), dy));
    v.animate()
      .alpha(1)
      .translationY(0)
      .setDuration(ms)
      .setInterpolator(new PathInterpolator(.18f, .8f, .21f, 1))
      .start();
  }
}
