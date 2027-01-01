package studio.kitsue;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** The actual print reference, with its nominal width outside the image. */
final class OpticsPrint extends View {

  private final Bitmap tray;
  private final Paint ink = new Paint(
    Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG
  );
  private final RectF image = new RectF();
  private final float density;
  private final boolean wide;

  OpticsPrint(InspectionActivity screen) {
    super(screen);
    tray = BitmapFactory.decodeResource(getResources(), R.drawable.tray);
    density = getResources().getDisplayMetrics().density;
    wide = screen.wide;
    ink.setTypeface(getResources().getFont(R.font.plex_mono));
    ink.setTextAlign(Paint.Align.CENTER);
    ink.setTextSize(getResources().getDisplayMetrics().scaledDensity * 14f);
    setContentDescription(
      "Tray reference. Print the original 120 millimetres wide."
    );
  }

  @Override
  protected void onDraw(Canvas c) {
    float w = getWidth(),
      h = getHeight();
    float side = Math.min(
      260 * density,
      Math.min(w * (wide ? .36f : .56f), h * (wide ? .46f : .23f))
    );
    float x = w * (wide ? .30f : .50f);
    float y = h * (wide ? .52f : .275f);
    float half = side / 2;
    c.save();
    c.translate(x, y);
    image.set(-half, -half, half, half);
    ink.setColor(0x640b2628);
    c.drawRoundRect(
      -half - density * 6,
      -half + density * 4,
      half + density * 6,
      half + density * 18,
      10 * density,
      10 * density,
      ink
    );
    ink.setColor(0xfffcfdfb);
    float d = density * 6;
    c.drawRoundRect(-half - d, -half - d, half + d, half + d, d, d, ink);
    c.drawBitmap(tray, null, image, ink);
    float baseline = half + density * 28;
    float r = ink.measureText("120 mm") * .5f + density * 8;
    ink.setStrokeWidth(1.35f * density);
    if (half - r > 8 * density) {
      ink.setColor(Spark.EMBER);
      c.drawLine(-half, baseline, -r, baseline, ink);
      c.drawLine(r, baseline, half, baseline, ink);
      c.drawLine(-half, baseline - d, -half, baseline + d, ink);
      c.drawLine(half, baseline - d, half, baseline + d, ink);
    }
    ink.setColor(Spark.DARK);
    c.drawText("120 mm", 0, baseline - (ink.ascent() + ink.descent()) / 2, ink);
    c.restore();
  }
}
