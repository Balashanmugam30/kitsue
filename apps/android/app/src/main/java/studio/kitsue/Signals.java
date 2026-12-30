package studio.kitsue;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;

final class Signals extends View {

  final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
  boolean a, b;
  float blend = 1;
  ValueAnimator anim;

  Signals(Context context) {
    super(context);
    ink.setStrokeWidth(2);
    ink.setStrokeCap(Paint.Cap.ROUND);
    ink.setTypeface(context.getResources().getFont(R.font.plex_mono));
    ink.setTextSize(14);
    ink.setTextAlign(Paint.Align.CENTER);
  }

  void show(boolean left, boolean right, boolean motion) {
    a = left;
    b = right;
    setContentDescription(
      "A " +
        (a ? 1 : 0) +
        ", B " +
        (b ? 1 : 0) +
        ", XOR " +
        (a ^ b ? 1 : 0) +
        ", AND " +
        (a && b ? 1 : 0)
    );
    if (anim != null) anim.cancel();
    if (!motion) {
      blend = 1;
      invalidate();
      return;
    }
    anim = ValueAnimator.ofFloat(0, 1);
    anim.setDuration(200);
    anim.addUpdateListener(v -> {
      blend = (float) v.getAnimatedValue();
      invalidate();
    });
    anim.start();
  }

  @Override
  protected void onDetachedFromWindow() {
    if (anim != null) anim.cancel();
    super.onDetachedFromWindow();
  }

  void signal(boolean on) {
    ink.setColor(on ? Pulse.HOT : Pulse.SECOND);
  }

  @Override
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    c.scale(getWidth() / 320f, getHeight() / 170f);
    ink.setColor(Pulse.PETROL);
    c.drawRoundRect(0, 0, 320, 170, 24, 24, ink);
    for (int i = 0; i < 2; i++) {
      boolean input = i == 0 ? a : b;
      int y = 46 + i * 78;
      signal(input);
      c.drawText((i == 0 ? "A " : "B ") + (input ? 1 : 0), 31, y + 5, ink);
      c.drawLine(53, y, 92, y, ink);
      c.drawCircle(92, y, 4, ink);
      c.drawLine(92, y, 156, y - 9, ink);
      c.drawLine(92, y, 156, 170 - y + 9, ink);
      boolean output = i == 0 ? a ^ b : a && b;
      signal(output);
      c.drawRoundRect(156, y - 22, 223, y + 22, 16, 16, ink);
      c.drawLine(223, y, 223 + blend * 44, y, ink);
      c.drawText(output ? "1" : "0", 284, y + 5, ink);
      ink.setColor(Pulse.NIGHT);
      c.drawText(i == 0 ? "XOR" : "AND", 190, y + 5, ink);
    }
  }
}
