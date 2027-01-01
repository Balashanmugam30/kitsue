package studio.kitsue;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import java.util.Random;

/** Articulated clay pose in a 400 unit stage. Only this layer redraws during a gesture. */
final class Pip extends View {

  enum Mood {
    IDLE,
    BLINK,
    BREATHING,
    WELCOME,
    WAVE,
    HAPPY,
    CURIOUS,
    THINKING,
    FOCUSED,
    ACKNOWLEDGMENT,
    ENCOURAGEMENT,
    CONCERNED,
    UNCERTAIN,
    SUCCESS,
    CELEBRATION,
    RECOVERY,
    REDUCED,
  }

  private final Paint p = new Paint(
    Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG
  );
  private final Rect visible = new Rect();
  private final Path mouth = new Path();
  private final RectF rect = new RectF();
  private final Bitmap body, hand, foot, eye;
  private final Random random = new Random();
  private final Shader shadow = new RadialGradient(
    0,
    0,
    1,
    0x80443521,
    0x00443521,
    Shader.TileMode.CLAMP
  );
  private Mood mood;
  private long began, blink;
  private float raised,
    tilt,
    lift,
    look,
    smile = 1,
    baseArm,
    baseTilt,
    baseLift,
    baseLook,
    baseSmile;

  private static Bitmap smallBody;

  Pip(Context c, Mood state) {
    this(c, state, false);
  }

  Pip(Context c, Mood state, boolean hero) {
    super(c);
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    // Only the large welcome pose needs the full 800px sculpt. Other poses
    // share one immutable half-size decode, including across Activity recreation.
    if (hero) body = bitmap(R.drawable.spark_body);
    else {
      if (smallBody == null) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = 2;
        smallBody = BitmapFactory.decodeResource(
          getResources(),
          R.drawable.spark_body,
          opts
        );
        smallBody.prepareToDraw();
      }
      body = smallBody;
    }
    hand = bitmap(R.drawable.spark_hand);
    foot = bitmap(R.drawable.spark_foot);
    eye = bitmap(R.drawable.spark_eye);
    react(state);
    // Start a stationary inspection pose at rest. Changes of mood still animate.
    if (state == Mood.CURIOUS || state == Mood.THINKING) began -= 700;
  }

  private Bitmap bitmap(int id) {
    return (
      (android.graphics.drawable.BitmapDrawable) getResources().getDrawable(
        id,
        getContext().getTheme()
      )
    ).getBitmap();
  }

  void react(Mood next) {
    if (next == mood) return;
    baseArm = raised;
    baseTilt = tilt;
    baseLook = look;
    baseLift = lift;
    baseSmile = smile;
    mood = next;
    began = SystemClock.uptimeMillis();
    blink = began + 1750 + random.nextInt(1800);
    invalidate();
  }

  @Override
  public void onWindowVisibilityChanged(int visibility) {
    super.onWindowVisibilityChanged(visibility);
    if (visibility == VISIBLE) invalidate();
    else removeCallbacks(wake);
  }

  @Override
  public void onVisibilityAggregated(boolean visible) {
    super.onVisibilityAggregated(visible);
    if (visible) invalidate();
    else removeCallbacks(wake);
  }

  private final Runnable wake = () -> {
    if (
      isShown() &&
      getWindowVisibility() == VISIBLE &&
      getLocalVisibleRect(visible)
    ) invalidate();
  };

  @Override
  protected void onDetachedFromWindow() {
    removeCallbacks(wake);
    super.onDetachedFromWindow();
  }

  private void draw(
    Canvas c,
    Bitmap b,
    float x,
    float y,
    float w,
    float h,
    float angle
  ) {
    c.save();
    c.rotate(angle, x, y);
    rect.set(x - w / 2, y - h / 2, x + w / 2, y + h / 2);
    c.drawBitmap(b, null, rect, p);
    c.restore();
  }

  private float mix(float from, float to, float amount) {
    return from + (to - from) * amount;
  }

  @Override
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    boolean quiet = Pulse.still(getContext()) || mood == Mood.REDUCED;
    long now = SystemClock.uptimeMillis();
    float ms = quiet ? 2400 : Math.max(0, now - began);
    boolean wave =
      mood == Mood.WAVE || mood == Mood.WELCOME || mood == Mood.CELEBRATION;
    boolean yay =
      mood == Mood.HAPPY || mood == Mood.CELEBRATION || mood == Mood.SUCCESS;
    boolean unsure =
      mood == Mood.CONCERNED || mood == Mood.UNCERTAIN || mood == Mood.RECOVERY;
    boolean peer =
      mood == Mood.CURIOUS || mood == Mood.THINKING || mood == Mood.FOCUSED;
    boolean nod = mood == Mood.ACKNOWLEDGMENT || mood == Mood.ENCOURAGEMENT;
    float duration = wave || yay || nod || mood == Mood.BREATHING ? 1560 : 620;
    boolean active = ms < duration;
    float f = Math.min(1, ms / 360f);
    f = f * f * (3 - 2 * f);
    float decay = quiet ? 0 : Math.max(0, 1 - ms / duration);
    float gesture = decay * (float) Math.sin((ms - 115) * .017);
    boolean thinking = mood == Mood.THINKING;
    boolean party = mood == Mood.CELEBRATION;
    boolean win = mood == Mood.SUCCESS;
    // Couple a short breath to the blink. No frame callbacks during the rest.
    if (now > blink + 760) blink = now + 2300 + random.nextInt(2400);
    float breathPhase = (now - blink + 390) / 1150f;
    boolean breathing = breathPhase >= 0 && breathPhase < 1;
    float inhale = quiet
      ? 0
      : breathing
        ? (float) Math.sin(Math.PI * breathPhase)
        : 0;
    raised = mix(baseArm, wave || win ? 1 : nod ? .8f : 0, f);
    tilt = mix(
      baseTilt,
      (thinking ? 9 : peer ? -10 : unsure ? 6 : wave ? -4 : nod ? -5 : 0) +
        gesture * 4,
      f
    );
    lift = mix(
      baseLift,
      inhale * 4 + (yay ? Math.max(0, gesture) * 28 : nod ? gesture * 10 : 0),
      f
    );
    look = mix(
      baseLook,
      (thinking ? -12 : peer ? 9 : unsure ? -3 : 0) + 2 * gesture,
      f
    );
    smile = mix(
      baseSmile,
      unsure ? .12f : peer ? .70f : wave || yay ? 1 : .73f,
      f
    );

    float shut = quiet ? 0 : Math.max(0, 1 - Math.abs(now - blink - 83) / 83f);
    if (mood == Mood.BLINK && ms < 180 && !quiet) shut = 1;
    if (mood == Mood.WELCOME) shut = Math.max(shut, 1 - f);
    float size = Math.min(getWidth(), getHeight()) / 400f;
    c.translate(getWidth() / 2f, getHeight() / 2f);
    c.scale(size, size);
    c.translate(-200, -200);
    c.save();
    c.translate(204, 353);
    c.scale(148, 22);
    p.setShader(shadow);
    c.drawCircle(0, 0, 1, p);
    p.setShader(null);
    c.restore();
    for (int i = -1; i <= 1; i += 2) draw(
      c,
      foot,
      200 + i * 57,
      330 - Math.max(0, lift - 5),
      71,
      46,
      i * 8
    );
    c.save();
    c.translate(0, -lift);
    c.rotate(tilt, 200, 265);
    c.scale(1 - lift * .0008f, 1 + lift * .0012f, 200, 320);
    if (party) draw(c, hand, 65, 202 + gesture * 22, 54, 98, -42);
    else if (win) draw(c, hand, 68, 235, 52, 91, -72);
    else draw(c, hand, 81, 256, 51, 88, -32);
    c.save();
    c.translate(301, 246);
    c.rotate(-25 - raised * (112 + gesture * 43));
    draw(c, hand, 0, 27, 51, 86, 0);
    if (raised > .02f) {
      for (int i = -1; i <= 1; i += 2) draw(
        c,
        hand,
        i * 13,
        56,
        21,
        40 * raised,
        -i * 22
      );
    }
    c.restore();
    draw(c, body, 200, 200, 400, 400, 0);
    p.setColor(0xff173339);
    for (int i = -1; i <= 1; i += 2) {
      float x = 200 + 50 * i + look,
        y = 204 + (thinking ? -10 : unsure ? 7 : peer ? 4 : 0);
      if (party || mood == Mood.HAPPY || ((win || nod) && i == 1)) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(9);
        c.drawArc(x - 16, y - 8, x + 16, y + 20, 200, 140, false, p);
        p.setStyle(Paint.Style.FILL);
      } else draw(
        c,
        eye,
        x,
        y,
        52,
        Math.max(5, (peer && !thinking && i == 1 ? 74 : 66) * (1 - shut)),
        0
      );
      if (unsure || (peer && i == 1)) {
        p.setStrokeWidth(7);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(
          x - 11,
          (thinking ? 141 : 156) + (unsure ? -5 : -4) * i,
          x + 11,
          (thinking ? 141 : 156) - (unsure ? -5 : -4) * i,
          p
        );
      }
    }
    float x = 200 + look;
    p.setColor(0xff55231b);
    mouth.rewind();
    if (unsure || thinking || mood == Mood.CURIOUS) {
      p.setStrokeWidth(7);
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeCap(Paint.Cap.ROUND);
      if (unsure) {
        mouth.moveTo(x - 14, 244);
        mouth.quadTo(x, 226, x + 14, 244);
      } else if (thinking) {
        mouth.moveTo(x - 9, 227);
        mouth.quadTo(x + 1, 232, x + 11, 222);
      } else {
        mouth.addOval(x - 7, 226, x + 7, 242, Path.Direction.CW);
      }
      c.drawPath(mouth, p);
      p.setStyle(Paint.Style.FILL);
      if (thinking) draw(c, hand, 155, 268, 46, 73, 27);
    } else {
      float half = 14 + 11 * smile;
      mouth.moveTo(x - half, 222);
      mouth.quadTo(x, 228, x + half, 222);
      mouth.cubicTo(
        x + half - 3,
        246 + 11 * smile,
        x - half + 3,
        246 + 11 * smile,
        x - half,
        222
      );
      c.drawPath(mouth, p);
      p.setColor(0xffff8865);
      c.drawOval(x - 12, 232, x + 12, 237 + 8 * smile, p);
    }
    c.restore();
    removeCallbacks(wake);
    if (!quiet && isShown() && getWindowVisibility() == VISIBLE) {
      if (getLocalVisibleRect(visible)) postDelayed(
        wake,
        active || shut > 0
          ? 32
          : breathing
            ? 74
            : Math.max(16, blink - now - 390)
      );
    }
  }
}
