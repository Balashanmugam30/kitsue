package studio.kitsue;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.Build;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import androidx.annotation.RequiresApi;

// The workbench and the glass sample the same immutable texture in local coordinates.
// Draw only the shallow bottom strip. Camera and app contents never enter the shader.
final class OrbitDock extends LinearLayout {

  final float dip = getResources().getDisplayMetrics().density;
  final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
  final RectF box = new RectF();
  final Matrix mapping = new Matrix();
  Bitmap photo;
  BitmapShader source;
  private Optics optics;
  ValueAnimator flight;
  float selected, stretch;
  boolean reduced;

  OrbitDock(Context c) {
    super(c);
    setWillNotDraw(false);
    setGravity(Gravity.CENTER_VERTICAL);
    setPadding(dp(17), dp(19), dp(17), dp(15));
    setMinimumHeight(dp(96));
    if (Build.VERSION.SDK_INT >= 33) try {
      optics = new Optics();
    } catch (IllegalArgumentException e) {
      android.util.Log.w("Kitsue", "Optical tier unavailable", e);
    }
  }

  int dp(int x) {
    return Math.round(x * dip);
  }

  void scene(Bitmap next, boolean quiet) {
    reduced = quiet;
    if (next != photo) {
      photo = next;
      source = new BitmapShader(
        photo,
        Shader.TileMode.CLAMP,
        Shader.TileMode.CLAMP
      );
    }
    invalidate();
  }

  void select(int target, boolean animate) {
    if (flight != null) flight.cancel();
    stretch = 0;
    if (!animate || target == selected) {
      selected = target;
      invalidate();
      return;
    }
    flight = ValueAnimator.ofFloat(selected, target);
    flight.setDuration(335);
    flight.setInterpolator(new OvershootInterpolator(.85f));
    flight.addUpdateListener(a -> {
      selected = (float) a.getAnimatedValue();
      stretch =
        .16f * (float) Math.sin(Math.PI * Math.min(1, a.getAnimatedFraction()));
      invalidate();
    });
    flight.start();
  }

  @Override
  protected void onDetachedFromWindow() {
    if (flight != null) flight.cancel();
    super.onDetachedFromWindow();
  }

  @Override
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    int w = getWidth(),
      h = getHeight();
    if (w == 0) return;
    if (source == null) {
      brush.setColor(0xfff7f7f4);
      c.drawRect(0, 0, w, h, brush);
      return;
    }
    float scale = Math.max(
      (float) w / photo.getWidth(),
      (float) h / photo.getHeight()
    );
    mapping.setScale(scale, scale);
    mapping.postTranslate(
      (w - photo.getWidth() * scale) / 2,
      (h - photo.getHeight() * scale) / 2
    );
    source.setLocalMatrix(mapping);
    brush.setShader(source);
    brush.setColor(0xffffffff);
    c.drawRect(0, 0, w, h, brush);
    brush.setShader(null);
    brush.setColor(reduced ? 0xfff7f7f4 : 0x37fffefa);
    c.drawRect(0, 0, w, h, brush);
    box.set(dp(11), dp(13), w - dp(11), h - dp(9));
    float r = box.height() / 2,
      cy = box.centerY(),
      dx = (w - 2f * getPaddingLeft()) / Math.max(1, getChildCount()),
      cx = getPaddingLeft() + dx * (selected + .5f);
    float rx = dx * .5f * (1 + stretch),
      ry = r - dp(5);
    brush.setColor(0x380d1c22);
    c.drawRoundRect(
      box.left,
      box.top + dp(3),
      box.right,
      box.bottom + dp(3),
      r,
      r,
      brush
    );
    if (
      !reduced &&
      Build.VERSION.SDK_INT >= 33 &&
      optics != null &&
      c.isHardwareAccelerated()
    ) {
      brush.setColor(Color.WHITE);
      brush.setShader(
        optics.bind(source, w / 2f, cy, box.width() / 2, r, cx, rx, ry, dip)
      );
      c.drawRoundRect(box, r, r, brush);
      brush.setShader(null);
    } else {
      if (
        Build.VERSION.SDK_INT >= 31 && !reduced && c.isHardwareAccelerated()
      ) Frost.draw(c, source, box, r, brush);
      brush.setColor(reduced ? Color.WHITE : 0xd9ffffff);
      c.drawRoundRect(box, r, r, brush);
    }
    brush.setColor(reduced ? 0xffffded9 : 0x94ffcec1);
    c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, brush);
    brush.setStyle(Paint.Style.STROKE);
    brush.setStrokeWidth(dip * 1.25f);
    brush.setColor(0xfaffffff);
    c.drawRoundRect(box, r, r, brush);
    brush.setColor(0xfffffcf5);
    c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, brush);
    brush.setColor(0x77b7352c);
    c.drawArc(cx - rx, cy - ry, cx + rx, cy + ry, 18, 126, false, brush);
    brush.setStyle(Paint.Style.FILL);
  }

  @RequiresApi(31)
  static class Frost {

    static void draw(
      Canvas canvas,
      Shader texture,
      RectF rect,
      float r,
      Paint brush
    ) {
      RenderNode layer = new RenderNode("dock");
      layer.setPosition(0, 0, canvas.getWidth(), (int) rect.bottom);
      Canvas c = layer.beginRecording();
      brush.setShader(texture);
      brush.setColor(Color.WHITE);
      c.drawRoundRect(rect, r, r, brush);
      brush.setShader(null);
      layer.endRecording();
      layer.setRenderEffect(
        RenderEffect.createBlurEffect(8, 8, Shader.TileMode.CLAMP)
      );
      canvas.drawRenderNode(layer);
    }
  }

  @RequiresApi(33)
  static final class Optics {

    final RuntimeShader lens = new RuntimeShader(
      """
      uniform shader scene;
      uniform float4 bounds;
      uniform float4 oval;
      half4 main(float2 p) {
      float2 d=p-bounds.xy;
      float radius=bounds.w;
      float side=bounds.z-radius;
      float2 normal=d-float2(clamp(d.x,-side,side),0.);
      float edge=radius-length(normal);
      normal/=max(1.,length(normal));
      float rim=1.-smoothstep(0.,oval.w*11.,edge);
      float2 z=(p-float2(oval.x,bounds.y))/oval.yz;
      float q=length(z);
      float ring=1.-smoothstep(0.,.30,abs(1.-q));
      float2 offset=normal*rim*13.*oval.w+d*float2(.025,.095);
      offset+=z*oval.yz*(ring*.22+.13*(1.-smoothstep(.7,1.,q)));
      half3 bg=scene.eval(p-offset).rgb;
      float gleam=pow(abs(dot(normal,float2(-.53,-.848))),4.);
      float fill=.76-.4*rim-.23*ring;
      half3 tint=mix(bg,half3(1.,.995,.98),half(fill));
      return half4(tint+half(.38*rim*gleam+.2*ring*max(0.,-z.y)),1.);
      }
      """
    );

    Shader bind(
      Shader src,
      float x,
      float y,
      float w,
      float h,
      float cx,
      float rx,
      float ry,
      float density
    ) {
      lens.setInputShader("scene", src);
      lens.setFloatUniform("bounds", x, y, w, h);
      lens.setFloatUniform("oval", cx, rx, ry, density);
      return lens;
    }
  }
}
