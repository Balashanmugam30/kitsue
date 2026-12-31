package studio.kitsue;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.ComponentActivity;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/** Immersive instruments share a full-bleed stage and a separately inset control layer. */
abstract class InspectionActivity extends ComponentActivity {

  static final int INK = 0xfff6f5f1,
    MUTED = 0xffc1d3e3,
    LIGHT = 0xffffa15b;
  static final int FILL = ViewGroup.LayoutParams.MATCH_PARENT;
  static final int AUTO = ViewGroup.LayoutParams.WRAP_CONTENT;
  FrameLayout stage;
  LinearLayout page, bar;
  TextView status, title;
  ScrollView sheet;
  private Button settings;
  private boolean awaitingPermission;
  boolean wide;

  private final androidx.activity.result.ActivityResultLauncher<String> permission =
    registerForActivityResult(
      new ActivityResultContracts.RequestPermission(),
      granted -> {
        awaitingPermission = false;
        if (isFinishing() || isDestroyed()) return;
        if (granted) onCameraGranted();
        else {
          boolean blocked = !shouldShowRequestPermissionRationale(
            Manifest.permission.CAMERA
          );
          settings.setVisibility(blocked ? View.VISIBLE : View.GONE);
          onDenied(blocked);
        }
      }
    );

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);
    WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    var bars = WindowCompat.getInsetsController(
      getWindow(),
      getWindow().getDecorView()
    );
    bars.setAppearanceLightStatusBars(false);
    bars.setAppearanceLightNavigationBars(false);
    FrameLayout root = new FrameLayout(this);
    root.setBackground(
      new GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        new int[] { 0xff247c7a, 0xff103f43, 0xff0a2527 }
      )
    );
    stage = new FrameLayout(this);
    root.addView(stage, new FrameLayout.LayoutParams(FILL, FILL));
    View veil = new View(this);
    veil.setBackground(
      new GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        new int[] { 0xb8091724, 0x00091724, 0x00091724, 0x00091724, 0x9f091724 }
      )
    );
    root.addView(veil, new FrameLayout.LayoutParams(FILL, FILL));

    FrameLayout controls = new FrameLayout(this);
    ViewCompat.setOnApplyWindowInsetsListener(controls, (v, insets) -> {
      var pad = insets.getInsets(
        WindowInsetsCompat.Type.systemBars() |
          WindowInsetsCompat.Type.displayCutout()
      );
      v.setPadding(
        pad.left + dp(14),
        pad.top + dp(10),
        pad.right + dp(14),
        pad.bottom + dp(14)
      );
      return insets;
    });
    root.addView(controls, new FrameLayout.LayoutParams(FILL, FILL));
    bar = new LinearLayout(this);
    bar.setGravity(Gravity.CENTER_VERTICAL);
    controls.addView(
      bar,
      new FrameLayout.LayoutParams(FILL, AUTO, Gravity.TOP)
    );
    icon(R.drawable.ic_close, "Close", this::finish);
    var heading = label(22, INK, true);
    heading.setPadding(dp(12), 0, dp(8), 0);
    heading.setShadowLayer(dp(5), 0, dp(1), Color.BLACK);
    heading.setText(this instanceof LensActivity ? "Lens" : "Placement guide");
    ViewCompat.setAccessibilityHeading(heading, true);
    bar.addView(heading, new LinearLayout.LayoutParams(0, AUTO, 1));

    wide =
      getResources().getConfiguration().screenWidthDp >
      getResources().getConfiguration().screenHeightDp;
    sheet = new ScrollView(this) {
      @Override
      protected void onMeasure(int width, int height) {
        int space =
          MeasureSpec.getSize(height) - bar.getMeasuredHeight() - dp(6);
        int cap = wide ? space : Math.round(MeasureSpec.getSize(height) * .60f);
        super.onMeasure(
          width,
          MeasureSpec.makeMeasureSpec(
            Math.max(1, Math.min(space, cap)),
            MeasureSpec.AT_MOST
          )
        );
      }
    };
    sheet.setBackground(glass(28));
    sheet.setElevation(dp(12));
    sheet.setClipToOutline(true);
    sheet.setVerticalScrollBarEnabled(true);
    page = new LinearLayout(this);
    page.setOrientation(LinearLayout.VERTICAL);
    page.setPadding(dp(16), dp(16), dp(16), dp(12));
    sheet.addView(page);
    int width = wide
      ? dp(
          Math.min(
            330,
            (getResources().getConfiguration().screenWidthDp * 36) / 100
          )
        )
      : getResources().getConfiguration().screenWidthDp > 580
        ? dp(530)
        : FILL;
    controls.addView(
      sheet,
      new FrameLayout.LayoutParams(
        width,
        AUTO,
        Gravity.BOTTOM | (wide ? Gravity.END : Gravity.CENTER_HORIZONTAL)
      )
    );
    title = add(label(22, INK, true), 0);
    title.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    status = add(label(15, MUTED, false), 4);
    status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    settings = action("Open app settings", false, () -> {
      try {
        startActivity(
          new Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", getPackageName(), null)
          )
        );
      } catch (android.content.ActivityNotFoundException failure) {
        message("Open Settings, then Apps, Kitsue and Permissions.");
      }
    });
    settings.setVisibility(View.GONE);
    setContentView(root);
    reveal();
  }

  void reveal() {
    if (Pulse.still(this)) return;
    sheet.animate().cancel();
    sheet.setTranslationY(dp(15));
    sheet.setAlpha(.78f);
    sheet
      .animate()
      .translationY(0)
      .alpha(1)
      .setDuration(265)
      .setInterpolator(new android.view.animation.OvershootInterpolator(.5f))
      .start();
  }

  void message(String value) {
    if (!value.contentEquals(status.getText())) status.setText(value);
  }

  void state(String value) {
    if (!value.contentEquals(title.getText())) title.setText(value);
  }

  void camera() {
    if (awaitingPermission) return;
    if (
      checkSelfPermission(Manifest.permission.CAMERA) ==
      PackageManager.PERMISSION_GRANTED
    ) {
      settings.setVisibility(View.GONE);
      onCameraGranted();
    } else {
      awaitingPermission = true;
      permission.launch(Manifest.permission.CAMERA);
    }
  }

  @Override
  protected void onResume() {
    super.onResume();
    if (
      settings.getVisibility() == View.VISIBLE &&
      checkSelfPermission(Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    ) {
      settings.setVisibility(View.GONE);
      onPermissionRestored();
      state("Camera available");
      message("Start when you’re ready.");
    }
  }

  @Override
  protected void onStop() {
    sheet.animate().cancel();
    sheet.setAlpha(1);
    sheet.setTranslationY(0);
    super.onStop();
  }

  void onPermissionRestored() {}

  abstract void onCameraGranted();

  abstract void onDenied(boolean blocked);

  int dp(int value) {
    return Math.round(getResources().getDisplayMetrics().density * value);
  }

  GradientDrawable glass(int radius) {
    boolean solid = Pulse.solid(this);
    GradientDrawable lens = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR,
      solid
        ? new int[] { 0xff14273b, 0xff091724 }
        : new int[] { 0xfa164b4d, 0xf0123539, 0xf00a2428, 0xf2193738 }
    );
    lens.setCornerRadius(dp(radius));
    lens.setStroke(dp(1), solid ? 0xffb5c8d9 : 0x5bb5c8d9);
    return lens;
  }

  void icon(int resource, String label, Runnable action) {
    ImageButton button = new ImageButton(this);
    button.setContentDescription(label);
    button.setBackground(
      new RippleDrawable(ColorStateList.valueOf(0x48ffffff), glass(26), null)
    );
    button.setImageResource(resource);
    button.setImageTintList(ColorStateList.valueOf(INK));
    button.setOnClickListener(v -> action.run());
    button.setElevation(dp(4));
    bar.addView(button, new LinearLayout.LayoutParams(dp(48), dp(48)));
  }

  <T extends View> T add(T view, int gap) {
    var params = new LinearLayout.LayoutParams(FILL, AUTO);
    params.topMargin = dp(gap);
    page.addView(view, params);
    return view;
  }

  TextView label(int size, int color, boolean bold) {
    TextView text = new TextView(this);
    text.setTextColor(color);
    text.setTextSize(size);
    text.setIncludeFontPadding(false);
    text.setLineSpacing(0, 1.12f);
    text.setTypeface(
      getResources().getFont(R.font.geist),
      bold ? Typeface.BOLD : Typeface.NORMAL
    );
    return text;
  }

  Button action(String text, boolean primary, Runnable run) {
    Button button = add(new Button(this), primary ? 12 : 6);
    style(button, text, primary, run);
    return button;
  }

  void style(Button button, String text, boolean primary, Runnable run) {
    button.setText(text);
    button.setAllCaps(false);
    button.setMinHeight(dp(48));
    button.setMinWidth(0);
    button.setTextSize(15);
    button.setTypeface(getResources().getFont(R.font.geist), Typeface.BOLD);
    button.setPadding(dp(12), dp(8), dp(12), dp(8));
    button.setTextColor(primary ? 0xff101820 : INK);
    GradientDrawable shape = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR,
      primary
        ? new int[] { LIGHT, Spark.CORE }
        : new int[] { 0x263e6589, 0x4a223e5c }
    );
    shape.setCornerRadius(dp(25));
    shape.setStroke(
      dp(1),
      new ColorStateList(
        new int[][] { { android.R.attr.state_focused }, {} },
        new int[] { Color.WHITE, primary ? 0x68ffffff : 0x50b5c8d9 }
      )
    );
    button.setBackground(
      new RippleDrawable(ColorStateList.valueOf(0x38ffffff), shape, null)
    );
    if (primary) button.setBackground(Spark.control(this, true));
    Pulse.press(button);
    button.setOnClickListener(v -> run.run());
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
