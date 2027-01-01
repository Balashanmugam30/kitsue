package studio.kitsue;

import android.animation.*;
import android.content.*;
import android.view.*;
import android.view.animation.*;

/** Motion and reduced-transparency preferences shared by the workshop and camera activities. */
final class Pulse {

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
