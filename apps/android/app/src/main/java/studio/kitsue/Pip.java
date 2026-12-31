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

  Pip(Context c, Mood state) {
    super(c);
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    body = bitmap(R.drawable.spark_body);
    hand = bitmap(R.drawable.spark_hand);
    foot = bitmap(R.drawable.spark_foot);
    eye = bitmap(R.drawable.spark_eye);
    react(state);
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

  private final Runnable wake = this::invalidate;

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
    float inhale = quiet
      ? 0
      : (float) Math.sin(ms * .0036) *
        Math.min(1, Math.max(0, (duration - ms) / (duration * .45f)));
    raised = mix(baseArm, wave ? 1 : 0, f);
    tilt = mix(
      baseTilt,
      (peer ? -7 : unsure ? 7 : wave ? -4 : 0) + gesture * 4,
      f
    );
    lift = mix(
      baseLift,
      inhale * 3 + (yay ? Math.max(0, gesture) * 28 : nod ? gesture * 10 : 0),
      f
    );
    look = mix(baseLook, (peer ? 5 : unsure ? -3 : 0) + 2 * gesture, f);
    smile = mix(
      baseSmile,
      unsure ? .12f : peer ? .70f : wave || yay ? 1 : .73f,
      f
    );
    if (now > blink + 166) blink = now + 2300 + random.nextInt(3400);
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
    draw(c, hand, 81, 256, 51, 88, -32);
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
        y = 204 + (peer ? 5 : 0);
      if (yay) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(9);
        c.drawArc(x - 16, y - 8, x + 16, y + 20, 200, 140, false, p);
        p.setStyle(Paint.Style.FILL);
      } else draw(c, eye, x, y, 52, Math.max(5, 66 * (1 - shut)), 0);
      if (unsure || (peer && i == 1)) {
        p.setStrokeWidth(7);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(
          x - 11,
          156 + (unsure ? -4 : -2) * i,
          x + 11,
          156 - (unsure ? -4 : -2) * i,
          p
        );
      }
    }
    float x = 200 + look;
    p.setColor(0xff542119);
    c.drawOval(
      x - 8 - smile * 13,
      231 - 7 - smile * 8,
      x + 8 + smile * 13,
      231 + 7 + smile * 9,
      p
    );
    if (smile > .4f) {
      p.setColor(0xffff8263);
      c.drawOval(x - 14 * smile, 233, x + 14 * smile, 233 + 12 * smile, p);
    }
    c.restore();
    removeCallbacks(wake);
    if (!quiet && isShown() && getWindowVisibility() == VISIBLE) {
      if (active || shut > 0) postInvalidateOnAnimation();
      else postDelayed(wake, Math.max(12, blink - now + 5));
    }
  }
}
