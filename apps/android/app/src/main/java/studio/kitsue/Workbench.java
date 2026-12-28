package studio.kitsue;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.util.LruCache;
import android.view.*;
import android.widget.*;

// A shallow light field plus two independent planes. No per-frame bitmap capture.
final class Workbench extends FrameLayout {

  private final LruCache<Integer, Bitmap> photos = new LruCache<>(12);
  final ImageView rear, front;
  final View light;
  int current;

  Workbench(Context context) {
    super(context);
    setBackgroundColor(0xfff7f7f4);
    setImportantForAccessibility(
      IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    );
    rear = new ImageView(context);
    front = new ImageView(context);
    for (ImageView v : new ImageView[] { rear, front }) {
      v.setScaleType(ImageView.ScaleType.CENTER_CROP);
      addView(v, new LayoutParams(-1, -1));
    }
    light = new View(context);
    light.setBackground(
      new GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        new int[] { 0xfff7f7f4, 0xf8f7f7f4, 0xcff7f7f4, 0xfbf7f7f4 }
      )
    );
    addView(light);
  }

  Bitmap photo(int id) {
    Bitmap found = photos.get(id);
    if (found == null) {
      found = BitmapFactory.decodeResource(getResources(), id);
      photos.put(id, found);
    }
    return found;
  }

  void show(int id, boolean animate, boolean plain) {
    setVisibility(plain ? GONE : VISIBLE);
    if (plain || id == current) return;
    stop();
    rear.setImageBitmap(current == 0 ? null : photo(current));
    front.setImageBitmap(photo(id));
    current = id;
    if (!animate) return;
    rear.setAlpha(1f);
    rear.animate().alpha(0).scaleX(.91f).scaleY(.91f).setDuration(250);
    front.setTranslationX(95);
    front.setAlpha(.22f);
    front.animate().translationX(0).alpha(1f).setDuration(310);
    light.setAlpha(.84f);
    light.animate().alpha(1).setDuration(380);
  }

  void parallax(int y) {
    front.setTranslationY(-Math.min(y * .13f, getHeight() * .14f));
  }

  void stop() {
    rear.animate().cancel();
    front.animate().cancel();
    light.animate().cancel();
    rear.setAlpha(0f);
    rear.setScaleX(1);
    rear.setScaleY(1);
    front.setAlpha(1f);
    front.setTranslationX(0);
    light.setAlpha(1f);
  }
}
