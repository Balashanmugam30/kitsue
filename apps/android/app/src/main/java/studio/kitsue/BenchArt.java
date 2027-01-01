package studio.kitsue;

import static studio.kitsue.Spark.*;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Static display lists behind movable workshop parts. All coordinates in a square lens. */
final class BenchArt extends View {

  enum Mode {
    ORBIT,
    BENCH,
    SCALE,
    GRID,
    PRINT,
    SCANNER,
    PROJECT,
  }

  private final Mode mode;
  private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final RectF r = new RectF();
  private final Path line = new Path();
  private final float progress;
  private static final Shader edge = new LinearGradient(
    -132,
    0,
    132,
    0,
    new int[] { 0xff2b8883, 0xffbbf6e8, 0xff79c5b8, 0xff48a69c, 0xff227369 },
    new float[] { 0, .25f, .58f, .83f, 1 },
    Shader.TileMode.CLAMP
  );
  private static final Shader top = new LinearGradient(
    0,
    66,
    0,
    127,
    0xff7ad2c4,
    0xffe3fff4,
    Shader.TileMode.CLAMP
  );
  private static final Shader shadow = new RadialGradient(
    0,
    0,
    1,
    0x70163832,
    0x00163832,
    Shader.TileMode.CLAMP
  );
  private static final Shader lit = new RadialGradient(
    -40,
    -49,
    163,
    new int[] { 0xfffff9db, 0xffffcc8d, 0xffff9051 },
    null,
    Shader.TileMode.CLAMP
  );
  private static final Shader mint = new RadialGradient(
    -50,
    -44,
    165,
    0xfff5fff9,
    0xff78cfc3,
    Shader.TileMode.CLAMP
  );

  BenchArt(Context c, Mode mode) {
    this(c, mode, 0);
  }

  BenchArt(Context c, Mode mode, float fraction) {
    super(c);
    this.mode = mode;
    progress = fraction;
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    pen.setStrokeCap(Paint.Cap.ROUND);
    pen.setStrokeJoin(Paint.Join.ROUND);
  }

  void paint(int color, float stroke) {
    pen.setShader(null);
    pen.setColor(color);
    pen.setStyle(stroke == 0 ? Paint.Style.FILL : Paint.Style.STROKE);
    pen.setStrokeWidth(stroke);
  }

  void shader(Shader s) {
    paint(Color.WHITE, 0);
    pen.setShader(s);
  }

  void rim(Canvas c, float radius, int color, float width) {
    paint(color, width);
    c.drawCircle(0, 0, radius, pen);
  }

  void drop(Canvas c, float x, float y, float w, float h) {
    c.save();
    c.translate(x, y);
    c.scale(w, h);
    shader(shadow);
    c.drawCircle(0, 0, 1, pen);
    c.restore();
  }

  void flash(Canvas c, float x, float y, float size, int color) {
    c.save();
    c.translate(x, y);
    c.scale(size, size);
    paint(color, 0);
    line.reset();
    line.moveTo(0, -1.3f);
    line.quadTo(.08f, -.15f, 1, 0);
    line.quadTo(.08f, .14f, 0, 1.3f);
    line.quadTo(-.08f, .14f, -1, 0);
    line.quadTo(-.08f, -.14f, 0, -1.3f);
    c.drawPath(line, pen);
    c.restore();
  }

  void grid(Canvas c, float span, boolean dark) {
    paint(dark ? 0x31bcfff3 : 0x3512666a, 1.8f);
    for (int y = -8; y <= 8; y++) for (
      int x = -((int) span) / 16;
      x <= span / 16;
      x++
    ) c.drawPoint(x * 16, y * 16, pen);
  }

  void pedestal(Canvas c) {
    drop(c, 12, 122, 162, 31);
    shader(edge);
    c.drawRoundRect(-127, 89, 127, 111, 10, 10, pen);
    c.drawOval(-127, 83, 127, 136, pen);
    shader(top);
    c.drawOval(-127, 63, 127, 116, pen);
    paint(0xccffffff, 1.6f);
    c.drawOval(-126, 63, 126, 116, pen);
    paint(0x38105654, .9f);
    c.drawOval(-110, 68, 110, 110, pen);
    drop(c, 4, 89, 105, 17);
  }

  void circuitry(Canvas c, float span, int ink) {
    for (int i = 0; i < 2; i++) {
      paint(ink, 1.6f);
      for (int j = 0; j < 3; j++) {
        float y = -72 + 19 * j;
        float x = -span + 31 + j * 14;
        line.reset();
        line.moveTo(-span - 20, y);
        line.lineTo(x, y);
        line.lineTo(x + 17, y + 17);
        line.lineTo(x + 39, y + 17);
        c.drawPath(line, pen);
        c.drawCircle(x + 43, y + 17, 4, pen);
      }
      c.rotate(180);
    }
  }

  @Override
  protected void onDraw(Canvas c) {
    float size = (float) Math.min(getHeight(), getWidth()) / 320f;
    if (size <= 0) return;
    c.translate(getWidth() / 2f, getHeight() / 2f);
    c.scale(size, size);
    float span = getWidth() / (2 * size);
    switch (mode) {
      case ORBIT -> {
        shader(lit);
        c.drawCircle(0, -9, 126, pen);
        rim(c, 146, 0x8cffffff, 1.6f);
        c.save();
        c.rotate(-23);
        paint(0xbfffffff, 1.5f);
        c.drawOval(-187, -64, 187, 64, pen);
        c.restore();
        pedestal(c);
        flash(c, 92, -106, 11, 0xffffffff);
        flash(c, -105, 36, 8, 0xffffffff);
        flash(c, 131, -2, 7, 0xffef6632);
      }
      case BENCH -> {
        circuitry(c, span, 0x64248d83);
        shader(mint);
        c.drawOval(-121, -138, 159, 129, pen);
        paint(0xbaffffff, 2);
        c.drawOval(-135, -151, 170, 144, pen);
        drop(c, 2, 116, 216, 36);
        flash(c, 169, -85, 10, 0xffffffff);
        flash(c, -133, -105, 6, 0xffe66c39);
      }
      case SCALE -> {
        r.set(-126, -126, 126, 126);
        paint(0x504ec0b6, 17);
        c.drawArc(r, 130, 280, false, pen);
        paint(0xff84ecce, 17);
        c.drawArc(r, 130, 280 * progress, false, pen);
        c.save();
        c.rotate(130);
        for (int i = 0; i <= 28; i++) {
          paint(i % 7 == 0 ? 0xffe0fff4 : 0xff65afa6, i % 7 == 0 ? 4 : 2);
          c.drawLine(97, 0, i % 7 == 0 ? 110 : 105, 0, pen);
          c.rotate(10);
        }
        c.restore();
        c.rotate(130 + 280 * progress);
        paint(0xffffc181, 0);
        c.drawCircle(126, 0, 14, pen);
        paint(CORE, 0);
        c.drawCircle(126, 0, 9, pen);
      }
      case GRID -> {
        grid(c, span, false);
        circuitry(c, span, 0x8096bdb2);
      }
      case PRINT, PROJECT -> {
        grid(c, span, true);
        circuitry(c, span, 0x6c73d5c3);
        if (mode == Mode.PRINT) {
          paint(0x5574dcce, 1.2f);
          c.drawCircle(0, 0, 121, pen);
          for (int i = 0; i < 4; i++) {
            paint(0xb8b0e6d8, 2);
            c.drawLine(span - 22, 125, span - 22, 102, pen);
            c.drawLine(span - 22, 125, span - 45, 125, pen);
            c.scale(i % 2 == 0 ? -1 : 1, i % 2 == 0 ? 1 : -1);
          }
          drop(c, 0, 98, 148, 29);
        }
      }
      case SCANNER -> {
        grid(c, span, true);
        rim(c, 142, 0x506ed7c4, 1.1f);
        rim(c, 96, 0x476ed7c4, 1);
        for (int i = 0; i < 4; i++) {
          paint(0xffa8fbe2, 4);
          line.reset();
          line.moveTo(112, 80);
          line.lineTo(112, 98);
          line.quadTo(112, 112, 98, 112);
          line.lineTo(80, 112);
          c.drawPath(line, pen);
          paint(0xfff8b476, 3.2f);
          c.drawLine(136, 0, 148, 0, pen);
          c.rotate(90);
        }
        drop(c, 1, 36, 81, 11);
      }
    }
  }
}
