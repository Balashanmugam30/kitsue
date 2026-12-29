package studio.kitsue;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.ComponentActivity;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Private, scrollable instrument pages that inherit the host's palette and body font. */
abstract class InspectionActivity extends ComponentActivity {

  LinearLayout page;
  TextView status;
  private final androidx.activity.result.ActivityResultLauncher<String> permission =
    registerForActivityResult(
      new ActivityResultContracts.RequestPermission(),
      granted -> {
        if (granted) onCameraGranted();
        else status.setText(R.string.camera_state_1);
      }
    );

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);
    ScrollView scroll = new ScrollView(this);
    ViewCompat.setOnApplyWindowInsetsListener(scroll, (v, insets) -> {
      var pad = insets.getInsets(
        WindowInsetsCompat.Type.systemBars() |
          WindowInsetsCompat.Type.displayCutout()
      );
      v.setPadding(pad.left, pad.top, pad.right, pad.bottom);
      return insets;
    });
    page = new LinearLayout(this);
    page.setOrientation(LinearLayout.VERTICAL);
    page.setPadding(dp(18), dp(8), dp(18), dp(32));
    scroll.addView(page);
    setContentView(scroll);
  }

  void camera() {
    if (
      checkSelfPermission(Manifest.permission.CAMERA) ==
      PackageManager.PERMISSION_GRANTED
    ) {
      onCameraGranted();
    } else permission.launch(Manifest.permission.CAMERA);
  }

  abstract void onCameraGranted();

  int dp(int value) {
    return Math.round(getResources().getDisplayMetrics().density * value);
  }

  <T extends View> T add(T view, int height) {
    var params = new LinearLayout.LayoutParams(
      ViewGroup.LayoutParams.MATCH_PARENT,
      height
    );
    params.topMargin = dp(10);
    page.addView(view, params);
    return view;
  }

  void heading(String title) {
    TextView text = line(title);
    text.setTypeface(getResources().getFont(R.font.sora), Typeface.BOLD);
    text.setTextSize(25);
    ViewCompat.setAccessibilityHeading(text, true);
  }

  TextView line(CharSequence text) {
    TextView t = add(new TextView(this), ViewGroup.LayoutParams.WRAP_CONTENT);
    t.setTextColor(getColor(R.color.ink));
    t.setTextSize(16);
    t.setText(text);
    return t;
  }

  Button action(String text, boolean primary, Runnable run) {
    Button button = add(new Button(this), ViewGroup.LayoutParams.WRAP_CONTENT);
    button.setText(text);
    button.setAllCaps(false);
    button.setMinHeight(dp(50));
    button.setPadding(dp(16), dp(10), dp(16), dp(10));
    button.setTextColor(getColor(primary ? R.color.white : R.color.ink));
    GradientDrawable shape = new GradientDrawable();
    shape.setCornerRadius(dp(26));
    shape.setColor(
      new ColorStateList(
        new int[][] {
          { android.R.attr.state_focused },
          { android.R.attr.state_pressed },
          {},
        },
        new int[] {
          getColor(primary ? R.color.ink : R.color.silver),
          getColor(primary ? R.color.ink : R.color.silver),
          getColor(primary ? R.color.action : R.color.white),
        }
      )
    );
    button.setBackground(shape);
    button.setOnClickListener(v -> run.run());
    return button;
  }

  void returnObservation(String json) {
    setResult(
      RESULT_OK,
      new Intent()
        .putExtra("observation", json)
        .putExtra("project", getIntent().getStringExtra("project"))
        .putExtra("revision", getIntent().getIntExtra("revision", -1))
    );
    finish();
  }
}
