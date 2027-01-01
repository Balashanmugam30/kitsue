package studio.kitsue;

import android.widget.ImageView;

/** Illustrative only. Pin assignments and placement still come from project data. */
final class ObjectStage extends ImageView {

  ObjectStage(MainActivity a, String key, int height) {
    super(a);
    int asset = a.asset(key);
    int radius = height < 95 ? 16 : 23;
    boolean warm =
      asset == R.drawable.spark_code ||
      asset == R.drawable.spark_notes ||
      asset == R.drawable.spark_kit ||
      asset == R.drawable.spark_gears;
    setScaleType(ScaleType.FIT_CENTER);
    setBackground(
      Spark.surface(
        a,
        radius,
        warm ? 0xfffff9f0 : 0xfff6fffc,
        warm ? 0xffffe2c9 : 0xffc6ebe3
      )
    );
    setClipToOutline(true);
    if (asset == R.drawable.spark_uno || asset == R.drawable.spark_esp) {
      setContentDescription(
        asset == R.drawable.spark_uno
          ? "Arduino Uno R3 illustration"
          : "ESP32 DevKitC V4 illustration"
      );
    } else setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    a.scene.photo(asset, this::setImageBitmap);
  }
}
