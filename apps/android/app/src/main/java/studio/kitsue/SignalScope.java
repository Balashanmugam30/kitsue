package studio.kitsue;

import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/** Plot the values produced by the existing ideal labs, never substitute physical measurements. */
final class SignalScope extends View {

  final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Path wire = new Path();
  final int lab;
  final int[] values;
  private final int[] rows = new int[5];

  SignalScope(MainActivity a, int k, int[] v) {
    super(a);
    lab = k;
    values = v;
    setBackground(Spark.surface(a, 20, Spark.PAPER, Spark.MIST));
    ink.setStrokeCap(Paint.Cap.ROUND);
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }

  @Override
  protected void onDraw(Canvas c) {
    float w = getWidth(),
      h = getHeight(),
      step = w / 16;
    ink.setColor(0x2912666a);
    ink.setStrokeWidth(1);
    for (int i = 1; i < 16; i++) c.drawLine(step * i, 0, step * i, h, ink);
    for (int i = 1; i < 8; i++) c.drawLine(0, (h * i) / 8, w, (h * i) / 8, ink);
    int a = values[0],
      b = values[1],
      z = values.length == 3 ? values[2] : 0;
    ink.setStrokeWidth(6);
    ink.setColor(Spark.EMBER);
    ink.setStyle(Paint.Style.STROKE);
    wire.reset();
    if (lab <= 2) {
      rows[0] = a;
      rows[1] = b;
      rows[2] = lab == 0 ? a & b : z;
      rows[3] = lab == 0 ? a | b : (a + b + z) % 2;
      rows[4] = lab == 0 ? a ^ b : (a + b + z) / 2;
      for (int j = 0; j < rows.length; j++) {
        float x = (w * (j + .5f)) / 5,
          y = h * (rows[j] == 0 ? .71f : .28f);
        ink.setColor(rows[j] == 1 ? Spark.EMBER : Spark.LAGOON);
        c.drawLine(x, h * .8f, x, y, ink);
        c.drawCircle(x, y, 9, ink);
      }
    } else if (lab == 4) {
      float period = w / 3,
        high = h * (.8f - (.6f * a) / Experiments.labs[lab].max()[0]);
      wire.moveTo(0, h * .8f);
      for (int i = 0; i < 3; i++) {
        float x = period * i;
        wire.lineTo(x, high);
        wire.lineTo(x + (period * b) / 100, high);
        wire.lineTo(x + (period * b) / 100, h * .8f);
        wire.lineTo(x + period, h * .8f);
      }
    } else {
      float value =
        lab == 3
          ? (a * (float) z) / (b + z)
          : lab == 5
            ? ((float) a * b) / 1023
            : Math.max(0, a - b) / (float) z;
      float max =
        lab == 5
          ? Experiments.labs[lab].max()[1]
          : Experiments.labs[lab].max()[0];
      if (lab == 6) max /= Experiments.labs[lab].min()[2];
      for (int i = 0; i < 24; i++) {
        ink.setColor(i < (value * 24) / max ? Spark.EMBER : 0xff95bdb8);
        float x = (w * (i + 1)) / 25;
        c.drawLine(x, h * .27f, x, h * .73f, ink);
      }
    }
    c.drawPath(wire, ink);
  }
}
