package studio.kitsue;

import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/** The hardware silhouettes trace the two known source assets in their own coordinates. */
final class ObjectStage extends ImageView {

  private final int id;
  private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path edge = new Path();
  private final boolean uno, esp;
  private final RectF platform = new RectF();
  private Shader lighting, shade;
  boolean floating;
  private final boolean bright;
  private final boolean micro;

  ObjectStage(MainActivity a, String key, int height) {
    super(a);
    bright = a.light;
    id = a.asset(key);
    uno = id == R.drawable.uno_studio;
    esp = id == R.drawable.esp;
    micro = height < 95;
    setScaleType(uno || esp ? ScaleType.FIT_CENTER : ScaleType.CENTER_CROP);
    setBackground(
      a.surface(bright ? Spark.ICE : Pulse.PETROL, micro ? 14 : 23)
    );
    setClipToOutline(true);
    if (uno || esp) setContentDescription(
      uno ? "Arduino Uno R3" : "ESP32 DevKitC V4 illustration"
    );
    a.scene.photo(id, this::setImageBitmap);
  }

  @Override
  protected void onSizeChanged(int w, int h, int ow, int oh) {
    super.onSizeChanged(w, h, ow, oh);
    if (w <= 0 || h <= 0) return;
    lighting = new RadialGradient(
      w * .72f,
      h * .01f,
      Math.max(w * .85f, h),
      bright
        ? new int[] {
            0xffffffff, 0xffeff9f6, 0xffdcf2ef, 0xffcbe5df, 0xffbde0d8,
          }
        : new int[] {
            0xffff6585,
            Pulse.PINK,
            0xff9f2144,
            0xff402035,
            0xff162d46,
          },
      new float[] { 0, .25f, .48f, .74f, 1f },
      Shader.TileMode.CLAMP
    );
    shade = new RadialGradient(
      0,
      0,
      1,
      bright ? 0x9c103f43 : 0xd9000b1b,
      0x00000b1b,
      Shader.TileMode.CLAMP
    );
    platform.set(w * .5f - h * .59f, h * .62f, w * .5f + h * .59f, h * 1.04f);
    if (uno || esp) {
      String data = uno
        ? "M21 247L37 238L36 232L63 214L64 211L92 198L94 191L95 170L162 129L163 133L199 109L200 105L280 53L289 59L289 83L321 111L346 113L345 121L355 130L357 118L361 120L362 135L366 134L369 117L370 139L375 140L377 128L381 130L383 145L444 193L450 189L459 197L458 220L464 226L464 231L202 412L188 401L178 404L151 375L148 363L87 305L60 319L25 284Z"
        : "M66 154L534 42Q547 39 550 53L637 314Q640 328 627 331L139 449Q122 453 118 439L93 342L81 343L67 276L76 273L55 176Q51 159 66 154Z";
      edge.set(androidx.core.graphics.PathParser.createPathFromPathData(data));
    }
  }

  @Override
  protected void onDraw(Canvas c) {
    if (!uno && !esp) {
      super.onDraw(c);
      return;
    }
    float w = getWidth(),
      h = getHeight();
    pen.setStyle(Paint.Style.FILL);
    pen.setColor(Color.WHITE);
    pen.setShader(lighting);
    if (!floating) c.drawPaint(pen);
    pen.setShader(null);
    if (!micro) {
      pen.setStyle(Paint.Style.STROKE);
      pen.setStrokeWidth(getResources().getDisplayMetrics().density * .7f);
      pen.setColor(bright ? 0x64ffffff : 0x4bffebef);
      c.save();
      c.rotate(-11, w * .5f, h * .76f);
      c.drawOval(platform, pen);
      c.scale(1.20f, 1.22f, w * .5f, h * .8f);
      c.drawOval(platform, pen);
      c.restore();
      c.save();
      c.translate(w * .51f, h * .79f);
      c.scale(w * .43f, h * .20f);
      pen.setStyle(Paint.Style.FILL);
      pen.setColor(Color.WHITE);
      pen.setShader(shade);
      c.drawCircle(0, 0, 1, pen);
      pen.setShader(null);
      c.restore();
    }
    if (!(getDrawable() instanceof BitmapDrawable source)) return;
    Bitmap image = source.getBitmap();
    if (image == null) return;
    float wide = uno ? 480 : 700,
      high = uno ? 480 : 500;
    float scale = uno ? Math.min(w / 510, h / 400) : Math.min(w / 677, h / 465);
    c.save();
    c.translate(w * .5f, h * .495f);
    c.scale(scale, scale);
    c.translate(uno ? -242 : -345, uno ? -232 : -246);

    c.clipPath(edge);
    c.scale(wide / image.getWidth(), high / image.getHeight());
    pen.setStyle(Paint.Style.FILL);
    pen.setColor(Color.WHITE);
    pen.setFilterBitmap(true);
    c.drawBitmap(image, 0, 0, pen);
    c.restore();
  }
}
