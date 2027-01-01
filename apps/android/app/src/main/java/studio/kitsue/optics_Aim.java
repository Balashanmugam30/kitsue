package studio.kitsue;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Fixed framing corners indicate the precise sampled region, never a detected object's bounds. */
final class OpticsAim extends View {

  private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path blade = new Path();
  private final RectF arc = new RectF();
  private final float density;
  private final boolean wide;
  private final RadialGradient light, glass, rim;
  private boolean live, match;
  private int family = -1;

  OpticsAim(InspectionActivity host) {
    super(host);
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    wide = host.wide;
    density = getResources().getDisplayMetrics().density;
    // Scaled to the outer radius. Build gradients and paths once per instrument.
    light = new RadialGradient(
      -.4f,
      -.45f,
      1.95f,
      new int[] { 0xffff7838, 0xbcc74c12, 0x00c74c12 },
      null,
      Shader.TileMode.CLAMP
    );
    glass = new RadialGradient(
      -.28f,
      -.41f,
      1.28f,
      new int[] { 0xff59aaa4, 0xff103f43, 0xff0c2426, 0xff155859 },
      null,
      Shader.TileMode.CLAMP
    );
    rim = new RadialGradient(
      0,
      0,
      1,
      new int[] {
        0xff0b2628, 0xff206560, 0xff081f20, 0xff517a75, 0xff103f43, 0xff0b2628,
      },
      new float[] { 0, .64f, .82f, .83f, .91f, 1 },
      Shader.TileMode.CLAMP
    );
    blade.moveTo(-.13f, -.25f);
    blade.lineTo(.58f, -.25f);
    blade.quadTo(.37f, -.6f, .06f, -.61f);
    blade.close();
  }

  static int sampleSide(int width, int height) {
    return Math.round(Math.min(width, height) * (width > height ? .55f : .64f));
  }

  void show(boolean live, boolean match, int family) {
    if (
      this.live == live && this.match == match && this.family == family
    ) return;
    this.live = live;
    this.match = match;
    this.family = family;
    invalidate();
  }

  @Override
  protected void onDraw(Canvas c) {
    float w = getWidth(),
      h = getHeight();
    c.save();
    if (live) {
      float half = sampleSide(getWidth(), getHeight()) / 2f;
      c.translate(w / 2, h / 2);
      c.scale(density, density);
      half /= density;
      ink.setStyle(Paint.Style.STROKE);
      ink.setStrokeCap(Paint.Cap.ROUND);
      for (int pass = 0; pass < 2; pass++) {
        ink.setStrokeWidth(pass == 0 ? 5f : 2.5f);
        ink.setColor(pass == 0 ? 0x780b2628 : match ? 0xffffa15b : 0xfffcfdfb);
        for (int i = 0; i < 4; i++) {
          c.drawLine(-half, 28 - half, -half, 12 - half, ink);
          arc.set(-half, -half, 24 - half, 24 - half);
          c.drawArc(arc, 180, 90, false, ink);
          c.drawLine(12 - half, -half, 28 - half, -half, ink);
          c.rotate(90);
        }
      }
      ink.setColor(0xddfcfdfb);
      ink.setStrokeWidth(1.5f);
      c.drawLine(-6, 0, 6, 0, ink);
      c.drawLine(0, -6, 0, 6, ink);
    } else {
      float r = Math.min(Math.min(w * .31f, h * .175f), 162 * density);
      if (wide) r = Math.min(h * .29f, w * .19f);
      c.translate(w * (wide ? .30f : .50f), h * (wide ? .55f : .36f));
      c.scale(r, r);
      ink.setStrokeCap(Paint.Cap.BUTT);
      ink.setStyle(Paint.Style.FILL);
      ink.setShader(light);
      c.drawCircle(0, 0, 2.7f, ink);
      ink.setShader(null);
      ink.setColor(0x8003070d);
      c.drawCircle(0, .10f, 1, ink);
      ink.setShader(rim);
      c.drawCircle(0, 0, 1, ink);
      ink.setShader(glass);
      c.drawCircle(0, 0, .64f, ink);
      ink.setShader(null);
      ink.setStyle(Paint.Style.STROKE);
      ink.setStrokeWidth(.011f);
      ink.setColor(0xffff7838);
      c.drawCircle(0, 0, .70f, ink);
      ink.setColor(0x88b7e4df);
      c.drawCircle(0, 0, .785f, ink);
      for (int i = 0; i < 120; i++) {
        ink.setStrokeWidth(i % 10 == 0 ? .015f : .008f);
        ink.setColor(i % 10 == 0 ? 0xfffcfdfb : 0x7391c6bc);
        c.drawLine(0, -.98f, 0, i % 10 == 0 ? -.87f : -.93f, ink);
        c.rotate(3);
      }
      ink.setStyle(Paint.Style.FILL);
      if (family < 0) {
        for (int i = 0; i < 6; i++) {
          ink.setColor(i == 0 ? 0xffff7838 : i == 1 ? 0xffa63d0d : 0xa43c766e);
          c.drawPath(blade, ink);
          c.rotate(60);
        }
        ink.setColor(0xff0a2324);
        c.drawCircle(0, 0, .245f, ink);
        ink.setColor(0xb5ffa15b);
        c.drawCircle(-.07f, -.08f, .057f, ink);
        ink.setColor(Color.WHITE);
        c.drawCircle(-.13f, -.015f, .021f, ink);
      } else {
        drawFamily(c);
      }
    }
    ink.setShader(null);
    c.restore();
  }

  // Unlabelled part silhouettes avoid suggesting an exact variant from a family prediction.
  private void drawFamily(Canvas c) {
    ink.setStrokeWidth(.026f);
    ink.setStyle(Paint.Style.STROKE);
    ink.setColor(0xfffcfdfb);
    c.drawRoundRect(-.44f, -.31f, .44f, .31f, .052f, .052f, ink);
    switch (family) {
      case 0, 3 -> {
        for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
          float cx = x * .23f,
            cy = y * .17f;
          if (family == 3) c.drawRoundRect(
            cx - .067f,
            cy - .06f,
            cx + .067f,
            cy + .06f,
            .015f,
            .015f,
            ink
          );
          else for (int i = -1; i <= 1; i++) c.drawCircle(
            cx + i * .075f,
            cy,
            .013f,
            ink
          );
        }
      }
      case 2, 5 -> {
        c.drawCircle(0, 0, .23f, ink);
        if (family == 2) c.drawCircle(0, 0, .165f, ink);
        else c.drawArc(-.15f, -.15f, .15f, .15f, 180, 70, false, ink);
      }
      case 4 -> {
        c.drawRect(-.35f, -.20f, .35f, .20f, ink);
        c.drawLine(-.29f, -.04f, -.08f, -.04f, ink);
      }
      case 6 -> {
        c.drawCircle(-.205f, 0, .17f, ink);
        c.drawCircle(.205f, 0, .17f, ink);
      }
      default -> {
        c.drawRect(-.14f, -.12f, .14f, .12f, ink);
        for (int i = -3; i <= 3; i++) {
          c.drawPoint(i * .1f, -.225f, ink);
          c.drawPoint(i * .1f, .225f, ink);
        }
      }
    }
  }
}
