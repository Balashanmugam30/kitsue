package studio.kitsue;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** A loose, unlabelled part illustrates framing before the camera is opened. */
final class Probe extends View {

  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Shader shell = new LinearGradient(
    0,
    14,
    0,
    58,
    new int[] { 0xffdca36e, 0xfffff0cf, 0xffedc089, 0xff8a542b },
    null,
    Shader.TileMode.CLAMP
  );
  private final int[] bands = {
    0xffac4125, 0xff24433c, 0xffb23316, 0xffab742c,
  };
  private final RectF box = new RectF();

  Probe(Context c) {
    super(c);
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }

  @Override
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    float s = Math.min(getWidth() / 300f, getHeight() / 72f);
    c.translate(getWidth() / 2f - 150 * s, getHeight() / 2f - 36 * s);
    c.scale(s, s);
    p.setColor(Spark.LAGOON);
    p.setStrokeWidth(3);
    p.setStrokeCap(Paint.Cap.ROUND);
    for (int i = 0; i < 4; i++) {
      int x = i % 2 == 0 ? 4 : 296,
        y = i < 2 ? 4 : 68;
      c.drawLine(x, y, x + (x == 4 ? 16 : -16), y, p);
      c.drawLine(x, y, x, y + (y == 4 ? 16 : -16), p);
    }
    p.setStrokeWidth(5);
    p.setColor(Spark.DARK);
    c.drawLine(52, 36, 248, 36, p);
    p.setColor(0x59051a1b);
    c.drawOval(85, 49, 215, 63, p);
    p.setColor(Color.WHITE);
    p.setShader(shell);
    box.set(89, 14, 211, 58);
    c.drawRoundRect(box, 19, 19, p);
    p.setShader(null);
    for (int j = 0; j < 4; j++) {
      p.setColor(bands[j]);
      c.drawRect(109 + 23 * j, 14, 119 + 23 * j, 58, p);
    }
    p.setColor(0x5affffff);
    c.drawRoundRect(98, 20, 201, 26, 3, 3, p);
  }
}
