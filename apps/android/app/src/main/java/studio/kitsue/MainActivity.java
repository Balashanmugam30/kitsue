package studio.kitsue;

import static studio.kitsue.Engine.*;

import android.Manifest;
import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import androidx.activity.*;
import androidx.activity.result.*;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.view.*;
import androidx.lifecycle.ViewModelProvider;
import java.time.Instant;
import java.util.*;
import org.json.*;

public final class MainActivity extends ComponentActivity {

  static final int INK = 0xff172024,
    MUTED = 0xff465355,
    ACTION = 0xffaa2f2c,
    WHITE = 0xffffffff;
  static final String[] TABS = {
    "Today",
    "Explore",
    "Lens",
    "Projects",
    "You",
  };
  static final int[] ICONS = {
    R.drawable.ic_today,
    R.drawable.ic_explore,
    R.drawable.ic_lens,
    R.drawable.ic_projects,
    R.drawable.ic_you,
  };
  Notebook book;
  String pendingCategory = "";
  final WorkshopTools tools = new WorkshopTools(this);
  final ActivityResultLauncher<Intent> inspection = registerForActivityResult(
    new ActivityResultContracts.StartActivityForResult(),
    result -> {
      if (result.getResultCode() == RESULT_OK && result.getData() != null) {
        if (this.e == null) deferred = result.getData();
        else tools.inspection(result.getData());
      }
    }
  );
  Intent deferred;

  void inspect(Class<?> activity) {
    ticket++;
    if (provider != null) {
      provider.unbindAll();
      provider = null;
    }
    Intent request = new Intent(this, activity);
    if (activity == PlacementActivity.class && "Build".equals(book.route)) {
      JSONObject project = projects.optJSONObject(book.index);
      if (project == null || !VisualRule.supports(pattern(project))) return;
      request.putExtra("project", project.optString("uuid"));
      request.putExtra("revision", project.optInt("rev"));
    }
    inspection.launch(request);
  }

  void milestone(JSONObject x, String kind, String text) {
    x.optJSONArray("notes").put(
      obj(
        "kind",
        kind,
        "format",
        "text",
        "body",
        text,
        "rev",
        x.optInt("rev"),
        "at",
        Instant.now().toString()
      )
    );
  }

  void completed() {
    StringJoiner ids = new StringJoiner(",");
    for (int i = 0; i < projects.length(); i++) {
      JSONObject x = projects.optJSONObject(i);
      if (
        x.optInt("done") >= pattern(x).optJSONArray("steps").length()
      ) ids.add(x.optString("pattern"));
    }
    set(prefs, "completed", ids.toString());
  }

  Engine e;
  JSONObject prefs, kit;
  JSONArray projects;
  LinearLayout page;
  FrameLayout root;
  OrbitDock nav;
  Workbench scene;
  boolean firstFrame = true;
  int originY = -1;
  int tabIndex = -1;
  ScrollView scroll;
  String kitParent = "You";
  String returnTo = "Explore",
    cameraStatus = "Camera is off";
  ProcessCameraProvider provider;
  int ticket;
  int viewId;
  int sectionId;
  Bundle restore;
  final ActivityResultLauncher<String> permission = registerForActivityResult(
    new ActivityResultContracts.RequestPermission(),
    ok -> {
      if (!"Lens".equals(book.route)) return;
      if (ok) previewCamera();
      else {
        cameraStatus =
          "Permission denied. Enable Camera in system settings or retry.";
        book.log("camera_permission_error");
        go("Lens");
      }
    }
  );
  final ActivityResultLauncher<String[]> photo = registerForActivityResult(
    new ActivityResultContracts.OpenDocument(),
    uri -> {
      if (
        uri == null ||
        book.index < 0 ||
        !ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())
      ) return;
      try {
        getContentResolver().takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION
        );
        addNote("Image reference", uri.toString(), "photo");
      } catch (SecurityException ex) {
        toast("Choose an image with lasting read access.");
      }
    }
  );

  @Override
  public void onCreate(Bundle saved) {
    super.onCreate(saved);
    restore = saved;
    book = new ViewModelProvider(this).get(Notebook.class);
    WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    root = new FrameLayout(this);
    root.setBackgroundColor(0xfff7f7f4);
    scene = new Workbench(this);
    root.addView(scene);
    ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
      var b = insets.getInsets(
        WindowInsetsCompat.Type.systemBars() |
          WindowInsetsCompat.Type.displayCutout() |
          WindowInsetsCompat.Type.ime()
      );
      view.setPadding(b.left, b.top, b.right, b.bottom);
      return insets;
    });
    scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.setClipToPadding(false);
    root.addView(scroll);
    scroll.setOnScrollChangeListener((v, x, y, px, py) -> scene.parallax(y));
    nav = new OrbitDock(this);
    nav.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) ->
      reserveDock()
    );
    root.addView(nav, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
    for (int i = 0; i < TABS.length; i++) {
      String tab = TABS[i];
      Button b = button(tab, 0, false, () -> go(tab));
      b.setTextSize(11);
      b.setPadding(0, dp(5), 0, dp(5));
      b.setGravity(Gravity.CENTER);
      b.setCompoundDrawablePadding(dp(3));
      b.setBackgroundResource(android.R.color.transparent);
      b.setMinHeight(dp(56));
      nav.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
    }
    nav.setVisibility(View.GONE);
    setContentView(root);
    WindowCompat.getInsetsController(
      getWindow(),
      root
    ).setAppearanceLightStatusBars(true);
    WindowCompat.getInsetsController(
      getWindow(),
      root
    ).setAppearanceLightNavigationBars(true);
    getOnBackPressedDispatcher().addCallback(
      this,
      new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
          switch (book.route) {
            case "Today", "Welcome", "" -> finish();
            case "Blueprint" -> go(returnTo);
            case "Kit" -> go(kitParent);
            case "Preferences" -> go("You");
            case "Workspace" -> go("Projects");
            case "Lab" -> go("Workspace");
            case "Search" -> go("Explore");
            case "Code", "Troubleshoot" -> go("Build");
            case
              "Parts",
              "Build",
              "Journal",
              "Showcase",
              "Swap",
              "Revise",
              "Sandbox" -> go("Workspace");
            default -> go("Today");
          }
        }
      }
    );
    book.unsaved.observe(this, failed -> {
      if (failed) toast(
        "Save failed. Your last saved copy is intact. Retry from You."
      );
    });
    book.status.observe(this, state -> {
      if (state.equals("recover")) {
        scroll.removeAllViews();
        Button recover = button(
          "Review recovery",
          R.drawable.ic_retry,
          false,
          () ->
            confirm(
              "The current notebook could not be read. Restore the previous local copy? Recent changes may be missing. Cancel leaves both files unchanged.",
              book::recover
            )
        );
        scroll.addView(recover);
        return;
      }
      if (!state.equals("ready")) {
        TextView loading = text(
          state.equals("loading")
            ? "Opening Kitsue…"
            : "Could not read local work. Reopen Kitsue. Your files are unchanged.",
          18,
          INK
        );
        loading.setGravity(Gravity.CENTER);
        loading.setCompoundDrawablesWithIntrinsicBounds(
          0,
          state.equals("loading") ? R.drawable.mark : R.drawable.ic_error,
          0,
          0
        );
        scroll.removeAllViews();
        scroll.addView(loading);
        return;
      }
      e = book.engine;
      prefs = book.state.optJSONObject("profile");
      kit = book.state.optJSONObject("kit");
      projects = book.state.optJSONArray("projects");
      if (saved != null) pendingCategory = saved.getString("candidate", "");
      if (saved != null) {
        kitParent = saved.getString("kitParent", "You");
        book.preview = saved.getString("preview", "uno");
        book.index = saved.getInt("index", -1);
        book.route = saved.getString("route", "");
        returnTo = saved.getString("back", "Explore");
      }
      if (book.index >= projects.length()) {
        book.route = "Projects";
        book.index = -1;
      }
      go(
        book.route.isEmpty()
          ? prefs.has("started")
            ? "Today"
            : "Welcome"
          : book.route
      );
      if (deferred != null) {
        tools.inspection(deferred);
        deferred = null;
      }
    });
  }

  @Override
  protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
    out.putString("candidate", pendingCategory);
    out.putString("kitParent", kitParent);
    out.putString("route", book.route);
    out.putInt("index", book.index);
    out.putString("preview", book.preview);
    out.putString("back", returnTo);
    if (page != null) {
      saveForm(page, out);
      out.putInt("scroll", scroll.getScrollY());
    }
  }

  void saveForm(ViewGroup g, Bundle out) {
    for (int i = 0; i < g.getChildCount(); i++) {
      View v = g.getChildAt(i);
      String id = "f" + v.getId();
      if (v instanceof EditText t) out.putString(id, str(t));
      else if (v instanceof Spinner s) out.putInt(
        id,
        s.getSelectedItemPosition()
      );
      else if (v instanceof CheckBox c) out.putBoolean(id, c.isChecked());
      else if (v instanceof ViewGroup child) {
        if (
          child.getTag() instanceof String key && key.startsWith("fold:")
        ) out.putBoolean(key, child.getVisibility() == View.VISIBLE);
        saveForm(child, out);
      }
    }
  }

  int dp(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  GradientDrawable surface(int color, int radius) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(color);
    g.setCornerRadius(dp(radius));
    g.setStroke(dp(1), 0xcaffffff);
    return g;
  }

  LinearLayout column() {
    LinearLayout l = new LinearLayout(this);
    l.setOrientation(LinearLayout.VERTICAL);
    return l;
  }

  LinearLayout row() {
    LinearLayout l = new LinearLayout(this);
    l.setGravity(Gravity.CENTER_VERTICAL);
    return l;
  }

  void add(View v, int gap) {
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.topMargin = dp(gap);
    page.addView(v, lp);
  }

  TextView text(String s, int size, int color) {
    TextView t = new TextView(this);
    t.setText(s);
    t.setTextSize(size);
    t.setTextColor(color);
    t.setLineSpacing(0, 1.12f);
    t.setTypeface(
      getResources().getFont(size >= 18 ? R.font.sora : R.font.inter)
    );
    t.setFontVariationSettings(size >= 18 ? "'wght' 690" : "'wght' 490");
    if (size >= 26) t.setLetterSpacing(-.047f);
    return t;
  }

  void title(String s) {
    TextView t = text(s, 34, INK);
    ViewCompat.setAccessibilityHeading(t, true);
    t.setGravity(Gravity.CENTER_VERTICAL);
    LinearLayout top = row();
    top.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
    if (
      Arrays.asList(TABS).contains(book.route) || book.route.equals("Welcome")
    ) {
      FrameLayout mark = new FrameLayout(this);
      top.addView(mark, new LinearLayout.LayoutParams(dp(40), dp(40)));
      int i = 0;
      for (int part : new int[] {
        R.drawable.piece_0,
        R.drawable.piece_1,
        R.drawable.piece_2,
      }) {
        ImageView v = new ImageView(this);
        v.setImageResource(part);
        mark.addView(v);
        if (firstFrame && animate()) {
          v.setTranslationY(dp(new int[] { -24, 24, 0 }[i++]));
          v.setAlpha(.1f);
          v.animate().translationY(0).alpha(1).setDuration(350);
        }
      }
      if (firstFrame && animate()) {
        mark.setScaleX(1.6f);
        mark.setScaleY(1.6f);
        mark.setTranslationX(-dp(42));
        mark
          .animate()
          .scaleX(1)
          .scaleY(1)
          .translationX(0)
          .setStartDelay(215)
          .setDuration(310);
        View shine = new View(this);
        shine.setBackgroundColor(0x88ffffff);
        mark.addView(shine, new FrameLayout.LayoutParams(dp(5), -1));
        shine.setRotation(22);
        shine.setTranslationX(-dp(12));
        shine
          .animate()
          .translationX(dp(55))
          .setStartDelay(220)
          .setDuration(190);
      }
    }
    add(top, 8);
  }

  void meter(JSONObject x, JSONObject p) {
    int total = p.optJSONArray("steps").length();
    ProgressBar bar = new ProgressBar(
      this,
      null,
      android.R.attr.progressBarStyleHorizontal
    );
    bar.setMax(total);
    bar.setProgress(x.optInt("done"), animate());
    bar.setProgressTintList(
      android.content.res.ColorStateList.valueOf(getColor(R.color.ember))
    );
    bar.setProgressBackgroundTintList(
      android.content.res.ColorStateList.valueOf(getColor(R.color.silver))
    );
    add(bar, 8);
    body(progress(x, p));
  }

  LinearLayout fold(String name, int icon, boolean open) {
    LinearLayout inside = column();
    inside.setTag("fold:" + ++sectionId);
    if (restore != null) open = restore.getBoolean(
      (String) inside.getTag(),
      open
    );
    Button toggle = button(name, icon, false, () ->
      inside.setVisibility(
        inside.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE
      )
    );
    add(toggle, 8);
    add(inside, 0);
    inside.setVisibility(open ? View.VISIBLE : View.GONE);
    toggle.setOnClickListener(v -> {
      boolean reveal = inside.getVisibility() != View.VISIBLE;
      inside.setVisibility(reveal ? View.VISIBLE : View.GONE);
      toggle.setSelected(reveal);
      toggle.setContentDescription(name + (reveal ? ", collapse" : ", expand"));
      if (animate() && reveal) {
        inside.setTranslationY(-dp(8));
        inside.animate().translationY(0).setDuration(175);
      }
    });
    return inside;
  }

  void sub(String s) {
    TextView t = text(s, 19, INK);
    ViewCompat.setAccessibilityHeading(t, true);
    add(t, 20);
  }

  void body(String s) {
    add(text(s, 15, MUTED), 7);
  }

  void sheet(String s) {
    TextView v = text(s, 15, INK);
    v.setBackground(surface(0xcfffffff, 18));
    v.setPadding(dp(16), dp(15), dp(16), dp(15));
    add(v, 10);
  }

  void toast(String s) {
    Toast.makeText(this, s, Toast.LENGTH_LONG).show();
  }

  boolean animate() {
    return ValueAnimator.areAnimatorsEnabled() && !prefs.optBoolean("reduce");
  }

  Button button(String s, int icon, boolean solid, Runnable action) {
    Button b = new Button(this);
    b.setText(s);
    b.setAllCaps(false);
    b.setTextSize(15);
    b.setTypeface(getResources().getFont(R.font.inter));
    b.setFontVariationSettings("'wght' 650");
    b.setStateListAnimator(null);
    int color = solid ? getColor(R.color.white) : INK;
    b.setTextColor(color);
    b.setMinHeight(dp(54));
    b.setMinimumWidth(0);
    b.setMinWidth(0);
    b.setPadding(dp(16), dp(10), dp(16), dp(10));
    b.setGravity(Gravity.CENTER_VERTICAL);
    b.setBackground(
      new RippleDrawable(
        android.content.res.ColorStateList.valueOf(0x32e64b45),
        surface(solid ? ACTION : 0xeaffffff, 32),
        null
      )
    );
    if (icon != 0) {
      Drawable d = getDrawable(icon).mutate();
      d.setTint(color);
      b.setCompoundDrawablesRelativeWithIntrinsicBounds(d, null, null, null);
      b.setCompoundDrawablePadding(dp(13));
    }
    b.setOnFocusChangeListener((v, focused) -> {
      v.setScaleX(focused ? .98f : 1f);
      v.setScaleY(focused ? .98f : 1f);
      b.setPaintFlags(
        focused
          ? b.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG
          : b.getPaintFlags() & ~Paint.UNDERLINE_TEXT_FLAG
      );
    });
    b.setOnClickListener(v -> action.run());
    return b;
  }

  void action(String s, int icon, Runnable task) {
    add(button(s, icon, false, task), 9);
  }

  void primary(String s, Runnable task) {
    add(
      button(
        s,
        switch (s) {
          case "Continue build" -> R.drawable.ic_build;
          case "Start preview" -> R.drawable.ic_play;
          case "Stop preview" -> R.drawable.ic_close;
          case "Mark step complete" -> R.drawable.ic_completion;
          case "Show projects" -> R.drawable.ic_search;
          default -> s.startsWith("Save")
            ? R.drawable.ic_save
            : R.drawable.ic_arrow;
        },
        true,
        task
      ),
      15
    );
  }

  void link(String s, int icon, String route) {
    action(s, icon, () -> go(route));
  }

  EditText field(String name, String value, boolean numeric) {
    TextView label = text(name, 14, INK);
    add(label, 12);
    EditText t = new EditText(this);
    t.setId(++viewId);
    t.setSaveEnabled(false);
    label.setLabelFor(viewId);
    t.setTextColor(INK);
    t.setTextSize(16);
    t.setFilters(new InputFilter[] {
      new InputFilter.LengthFilter(numeric ? 6 : 2000),
    });
    t.setInputType(
      numeric
        ? InputType.TYPE_CLASS_NUMBER
        : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
    );
    t.setText(restore == null ? value : restore.getString("f" + viewId, value));
    t.setMinHeight(dp(50));
    t.setBackground(surface(0xfaffffff, 12));
    t.setPadding(dp(14), dp(10), dp(14), dp(10));
    add(t, 4);
    return t;
  }

  CheckBox check(String name, boolean initial) {
    CheckBox c = new CheckBox(this);
    c.setId(++viewId);
    c.setChecked(
      restore == null ? initial : restore.getBoolean("f" + viewId, initial)
    );
    c.setText(name);
    c.setTextColor(INK);
    c.setMinHeight(dp(48));
    add(c, 6);
    return c;
  }

  Spinner choice(String label, String[] opts, int selected) {
    Spinner s = new Spinner(this);
    s.setId(++viewId);
    TextView t = text(label, 14, INK);
    t.setLabelFor(viewId);
    add(t, 10);
    s.setAdapter(
      new ArrayAdapter<>(
        this,
        android.R.layout.simple_spinner_dropdown_item,
        opts
      )
    );
    s.setSelection(
      restore == null
        ? Math.max(0, selected)
        : restore.getInt("f" + viewId, selected)
    );
    s.setMinimumHeight(dp(50));
    s.setBackgroundColor(0xcaffffff);
    add(s, 4);
    return s;
  }

  String str(EditText t) {
    return t.getText().toString().trim();
  }

  int number(EditText t, int fallback) {
    try {
      return Integer.parseInt(str(t));
    } catch (NumberFormatException ex) {
      return fallback;
    }
  }

  String pick(Spinner s) {
    return String.valueOf(s.getSelectedItem());
  }

  void confirm(String message, Runnable task) {
    new AlertDialog.Builder(this)
      .setMessage(message)
      .setPositiveButton("Confirm", (d, n) -> task.run())
      .setNegativeButton("Cancel", null)
      .show();
  }

  void reserveDock() {
    FrameLayout.LayoutParams bounds =
      (FrameLayout.LayoutParams) scroll.getLayoutParams();
    int height = nav.getVisibility() == View.VISIBLE ? nav.getHeight() : 0;
    if (bounds.bottomMargin != height) {
      bounds.bottomMargin = height;
      scroll.setLayoutParams(bounds);
    }
  }

  void go(String route) {
    ticket++;
    if (provider != null) {
      provider.unbindAll();
      provider = null;
    }
    if (getCurrentFocus() != null) getSystemService(
      android.view.inputmethod.InputMethodManager.class
    ).hideSoftInputFromWindow(root.getWindowToken(), 0);
    if (
      route.equals("Kit") && !book.route.equals("Kit") && restore == null
    ) kitParent = book.route.equals("Parts") ? "Parts" : "You";
    if (!route.equals("Kit")) pendingCategory = "";
    book.route = route;
    viewId = 0;
    sectionId = 10000;
    scroll.removeAllViews();
    page = column();
    int pad = dp(
      Math.max(20, (getResources().getConfiguration().screenWidthDp - 590) / 2)
    );
    page.setPadding(pad, dp(14), pad, dp(24));
    scroll.addView(page);
    boolean first = route.equals("Welcome"),
      quiet = prefs.optBoolean("plain");
    int group = switch (route) {
      case "Today", "Welcome" -> 0;
      case "Explore", "Search", "Idea", "Blueprint" -> 1;
      case "Lens" -> 2;
      case "Kit", "Preferences", "You" -> 4;
      default -> 3;
    };
    int sceneId = switch (route) {
      case "Welcome", "Today" -> R.drawable.studio;
      case "Explore" -> R.drawable.truss;
      case "Idea", "Blueprint", "Journal", "Revise" -> R.drawable.sketch;
      case "Lens" -> R.drawable.optic;
      case "Kit", "Parts", "Swap" -> R.drawable.tray;
      case "You", "Preferences" -> R.drawable.grow;
      case "Projects", "Showcase" -> R.drawable.arm;
      case "Code", "Sandbox" -> R.drawable.code;
      case "Build", "Troubleshoot" -> R.drawable.pulse;
      default -> R.drawable.gears;
    };
    scene.show(sceneId, animate(), quiet, nav);
    nav.setVisibility(first ? View.GONE : View.VISIBLE);
    reserveDock();
    if (tabIndex != group || firstFrame) {
      nav.select(group, animate() && tabIndex >= 0 && !quiet);
      tabIndex = group;
      for (int i = 0; i < 5; i++) {
        boolean active = i == group;
        Button b = (Button) nav.getChildAt(i);
        b.setSelected(active);
        b.setFocusable(true);
        Drawable icon = getDrawable(ICONS[i]).mutate();
        icon.setTint(active ? 0xff88221f : INK);
        b.setTextColor(active ? 0xff88221f : INK);
        b.setCompoundDrawablesWithIntrinsicBounds(null, icon, null, null);
        b.animate().cancel();
        b.setTranslationY(active && animate() ? dp(5) : 0);
        if (active && animate()) b.animate().translationY(0).setDuration(270);
      }
    }
    if (!Arrays.asList(TABS).contains(route) && !first) {
      Button back = button("Back", R.drawable.ic_back, false, () ->
        getOnBackPressedDispatcher().onBackPressed()
      );
      back.setMinHeight(dp(48));
      page.addView(back, new LinearLayout.LayoutParams(-2, -2));
    }
    switch (route) {
      case "Welcome", "Preferences" -> profile(route.equals("Welcome"));
      case "Today" -> {
        completed();
        today();
      }
      case "Lab" -> tools.lab();
      case "Search" -> tools.search();
      case "Explore" -> {
        completed();
        explore();
      }
      case "Idea" -> idea();
      case "Kit" -> inventory();
      case "Blueprint" -> blueprint(e.plans.get(book.preview), true);
      case "Projects" -> list();
      case "Lens" -> lens();
      case "You" -> you();
      default -> workspace(route);
    }
    int position = restore == null ? 0 : restore.getInt("scroll");
    restore = null;
    scroll.post(() -> scroll.scrollTo(0, position));
    firstFrame = false;
  }

  @Override
  protected void onStop() {
    scene.stop();
    nav.select(Math.max(0, tabIndex), false);
    if (page != null) page.animate().cancel();
    super.onStop();
  }

  @Override
  protected void onDestroy() {
    scene.close();
    super.onDestroy();
  }

  int asset(String name) {
    return switch (name) {
      case "uno", "board", "range", "heartbeat" -> R.drawable.board;
      case "esp", "wifi" -> R.drawable.esp;
      case "adder", "pulse" -> R.drawable.pulse;
      case "iris", "grow" -> R.drawable.grow;
      case "spectrum", "optic" -> R.drawable.optic;
      case "log", "code" -> R.drawable.code;
      case "bridge" -> R.drawable.bridge;
      case "sketch", "manual" -> R.drawable.sketch;
      case "tray" -> R.drawable.tray;
      case "rain" -> R.drawable.rain;
      case "studio" -> R.drawable.studio;
      case "gears" -> R.drawable.gears;
      default -> e != null && e.plans.containsKey(name)
        ? R.drawable.code
        : R.drawable.arm;
    };
  }

  ImageView art(String name, int height) {
    ImageView v = new ImageView(this);
    scene.photo(asset(name), v::setImageBitmap);
    v.setScaleType(ImageView.ScaleType.CENTER_CROP);
    v.setBackground(surface(WHITE, 26));
    v.setClipToOutline(true);
    add(v, 16);
    v.getLayoutParams().height = dp(height);
    if (
      animate() &&
      restore == null &&
      name.equals(book.preview) &&
      originY >= 0 &&
      book.route.equals("Blueprint")
    ) {
      int start = originY;
      originY = -1;
      v.post(() -> {
        int[] xy = new int[2];
        v.getLocationInWindow(xy);
        v.setTranslationY(start - xy[1]);
        v.setScaleY(.72f);
        v.animate().translationY(0).scaleY(1).setDuration(300);
      });
    } else if (animate() && page.getChildCount() < 4) {
      v.setTranslationX(dp(12));
      v.animate().translationX(0).setDuration(245);
    }
    return v;
  }

  static final String[] LEVELS = {
    "Explore",
    "Starter",
    "Builder",
    "Advanced",
    "Capstone",
    "Research",
  };

  void profile(boolean first) {
    if (first) {
      title("Kitsue");
      art("arm", 190);
      sub("Your ideas. Made real.");
      body("Find a project. Reuse your parts. Build one step at a time.");
      action("Skip for now", R.drawable.ic_arrow, () -> {
        set(prefs, "started", true);
        book.save("onboarding_skipped");
        go("Today");
      });
    } else title("Preferences");
    LinearLayout parent = page;
    if (first) page = fold("Set up my workshop", R.drawable.ic_settings, false);
    sub("Your workshop");
    EditText interests = field(
      "Interests, comma separated",
      prefs.optString("interests"),
      false
    );
    EditText budget = field(
      "Budget in rupees",
      String.valueOf(prefs.optInt("budget", 100000) / 100),
      true
    );
    Spinner experience = choice(
      "Experience",
      LEVELS,
      prefs.optInt("experience", 1)
    );
    Spinner level = choice(
      "Preferred complexity",
      LEVELS,
      prefs.optInt("level", 1)
    );
    sub("Study and skills");
    EditText stage = field("Academic stage", prefs.optString("stage"), false);
    EditText skills = field("Skills", prefs.optString("skills"), false);
    EditText goal = field(
      "Learning objective",
      prefs.optString("objective"),
      false
    );
    sub("Time and tools");
    EditText hours = field(
      "Hours available",
      prefs.optString("hours", "8"),
      true
    );
    EditText team = field("Team size", prefs.optString("team", "1"), true);
    String[] options = { "Any", "Hardware", "Software" };
    Spinner mode = choice(
      "Project type",
      options,
      Arrays.asList(options).indexOf(prefs.optString("mode"))
    );
    CheckBox pc = first
      ? check("I have a working computer with USB-A", false)
      : null;
    EditText tech = field(
      "Preferred technology",
      prefs.optString("technology"),
      false
    );
    Spinner network = choice(
      "Internet for projects",
      new String[] { "Unknown", "Available", "Offline" },
      !prefs.has("internet") ? 0 : prefs.optBoolean("internet") ? 1 : 2
    );
    sub("Appearance");
    CheckBox plain = check("Reduce glass effects", prefs.optBoolean("plain"));
    CheckBox reduce = check("Reduce motion", prefs.optBoolean("reduce"));
    primary("Save preferences", () -> {
      if (
        number(budget, -1) < 0 || number(hours, 0) < 1 || number(team, 0) < 1
      ) {
        toast("Enter a budget and positive hours and team size.");
        return;
      }
      if (pc != null && pc.isChecked()) set(
        kit,
        "pc",
        obj("count", 1, "confirmed", true, "condition", "working")
      );
      set(prefs, "started", true);
      set(prefs, "interests", str(interests));
      set(prefs, "budget", number(budget, 0) * 100);
      set(prefs, "experience", experience.getSelectedItemPosition());
      set(prefs, "level", level.getSelectedItemPosition());
      set(prefs, "skills", str(skills));
      set(prefs, "objective", str(goal));
      set(prefs, "stage", str(stage));
      set(prefs, "mode", pick(mode));
      set(prefs, "hours", number(hours, 8));
      set(prefs, "team", number(team, 1));
      set(prefs, "technology", str(tech));
      if (network.getSelectedItemPosition() == 0) prefs.remove("internet");
      else set(prefs, "internet", network.getSelectedItemPosition() == 1);
      set(prefs, "plain", plain.isChecked());
      set(prefs, "reduce", reduce.isChecked());
      book.save("budget_recalculated");
      go("Today");
    });
    page = parent;
  }

  void you() {
    title("You");
    art("grow", 136);
    sub("Your workshop");
    body(
      money(prefs.optInt("budget", 100000)) +
        " budget   ·   " +
        projects.length() +
        " projects"
    );
    if (!prefs.optString("interests").isEmpty()) body(
      prefs.optString("interests")
    );
    link("My Kit · " + kit.length(), R.drawable.ic_kit, "Kit");
    link("Preferences", R.drawable.ic_settings, "Preferences");
    link("Project history", R.drawable.ic_journal, "Projects");
    sub("Privacy");
    body(
      "Device storage only. No analytics or camera uploads. Removing app storage in system settings clears your notebook. Export your notes first."
    );
    action("Open app settings", R.drawable.ic_settings, () ->
      startActivity(
        new Intent(
          android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
          Uri.parse("package:" + getPackageName())
        )
      )
    );
    action("Save again", R.drawable.ic_retry, () -> book.save("retry"));
    page = fold("Image credits", R.drawable.ic_journal, false);
    body(
      "Cropped from Wikimedia Commons. Arduino Uno - R3 by SparkFun Electronics (CC BY 2.0). Steel truss arch 8095 by Chris Light (CC BY-SA 4.0, crop shares this licence). Laptop Programmcode by Negative Space and Waterfalls in forest - Bidar by Anonymous0006 (CC0). Robot arm and studio scenes are illustrations. Board diagram is illustrative."
    );
    body(
      "creativecommons.org/licenses/by/2.0/\ncreativecommons.org/licenses/by-sa/4.0/"
    );
  }

  void chooseIdea() {
    link("Find an idea", R.drawable.ic_explore, "Explore");
    link("I have an idea", R.drawable.ic_idea, "Idea");
  }

  void today() {
    title("Today");
    if (projects.length() > 0) {
      int n = book.state.optInt("recent", projects.length() - 1);
      JSONObject x = projects.optJSONObject(n),
        p = pattern(x);
      art(p.optString("id"), 190);
      sub(p.optString("title"));
      meter(x, p);
      if (p.has("bom")) {
        var q = e.quote(p, kit);
        body(
          "To gather   " + q.summary() + "     ·     Saved " + money(q.saved)
        );
      }
      primary("Open workspace", () -> open(n));
    } else {
      art("arm", 200);
      sub("What will you make?");
      body("Choose a pattern or start with your own idea.");
    }
    sub("Idea Studio");
    chooseIdea();
    sub("Selected for you");
    var matches = e.rank(prefs, kit);
    for (int i = 0; i < 2; i++) card(matches.get(i));
    if (book.state.has("last")) {
      sub("Last opened");
      String id = book.state.optString("last");
      action(e.plans.get(id).optString("title"), R.drawable.ic_blueprint, () ->
        show(id)
      );
    }
  }

  void card(Engine.Match m) {
    JSONObject p = m.plan();
    String id = p.optString("id");
    ImageView v = art(id, page.getChildCount() % 2 == 0 ? 170 : 138);
    Runnable open = () -> {
      int[] xy = new int[2];
      v.getLocationInWindow(xy);
      originY = xy[1];
      show(id);
    };
    v.setOnClickListener(view -> open.run());
    v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    Button b = button(p.optString("title"), R.drawable.ic_arrow, false, open);
    b.setBackgroundColor(Color.TRANSPARENT);
    b.setPadding(0, dp(6), 0, 0);
    b.setTextSize(19);
    b.setGravity(Gravity.CENTER_VERTICAL);
    add(b, 0);
    body(
      LEVELS[p.optInt("level")] +
        "  ·  " +
        p.optInt("hours") +
        " h  ·  " +
        m.quote().summary()
    );
    LinearLayout parent = page;
    page = fold("Why this project?", R.drawable.ic_idea, false);
    body(m.why());
    page = parent;
  }

  void show(String id) {
    returnTo = book.route;
    book.preview = id;
    set(book.state, "last", id);
    book.save("blueprint_opened");
    go("Blueprint");
  }

  void explore() {
    title("Explore");
    link("Workshop search", R.drawable.ic_explore, "Search");
    link("I have an idea", R.drawable.ic_idea, "Idea");
    EditText input = field("Search by subject or skill", "", false);
    LinearLayout filters = column();
    add(filters, 6);
    LinearLayout outer = page;
    page = filters;
    Spinner level = choice(
      "Difficulty",
      new String[] {
        "All",
        "Explore",
        "Starter",
        "Builder",
        "Advanced",
        "Capstone",
        "Research",
      },
      0
    );
    Spinner kind = choice(
      "Format",
      new String[] {
        "All",
        "Hardware",
        "Software",
        "Experiment",
        "Mini-project",
        "Capstone",
        "Research",
      },
      0
    );
    Spinner stage = choice(
      "Stage",
      new String[] { "All", "Foundation", "Undergraduate", "Final year" },
      0
    );
    CheckBox within = check("Confirmed costs within budget", false),
      time = check("Fits my hours", false),
      solo = check("Solo projects", false);
    page = outer;
    filters.setVisibility(View.GONE);
    action("Filters", R.drawable.ic_settings, () ->
      filters.setVisibility(
        filters.getVisibility() == View.GONE ? View.VISIBLE : View.GONE
      )
    );
    LinearLayout results = column();
    int[] limit = { 6 };
    Runnable[] refresh = new Runnable[1];
    Runnable update = () -> {
      page = results;
      results.removeAllViews();
      int seen = 0;
      for (var m : e.rank(prefs, kit)) {
        var p = m.plan();
        var q = m.quote();
        if (
          !str(input).isEmpty() &&
          !contains(
            p.optString("domain") +
              " " +
              p.optString("title") +
              " " +
              p.optString("skill") +
              " " +
              p.optString("goal"),
            str(input)
          )
        ) continue;
        if (
          level.getSelectedItemPosition() > 0 &&
          level.getSelectedItemPosition() != 1 + p.optInt("level")
        ) continue;
        if (
          kind.getSelectedItemPosition() > 0 &&
          !pick(kind).equals(p.optString("kind")) &&
          !pick(kind).equals(p.optString("mode"))
        ) continue;
        if (
          stage.getSelectedItemPosition() > 0 &&
          !pick(stage).equals(p.optString("stage"))
        ) continue;
        if (
          (within.isChecked() &&
            (q.unknown || q.due > prefs.optInt("budget", 100000))) ||
          (solo.isChecked() && p.optInt("team") > 1) ||
          (time.isChecked() && p.optInt("hours") > prefs.optInt("hours", 8))
        ) continue;
        if (++seen > limit[0]) {
          action("More projects", R.drawable.ic_add, () -> {
            limit[0] += 6;
            refresh[0].run();
          });
          break;
        }
        card(m);
      }
      if (results.getChildCount() == 0) body(
        "No match. Try a shorter search or widen your filters."
      );
      if (animate()) {
        results.setAlpha(.3f);
        results.animate().alpha(1).setDuration(200).start();
      }
      page = outer;
      book.log("recommendation_evaluated");
    };
    refresh[0] = update;
    primary("Show projects", () -> {
      limit[0] = 6;
      filters.setVisibility(View.GONE);
      update.run();
    });
    add(results, 6);
    update.run();
  }

  void inventory() {
    title("My Kit");
    boolean suggested = !pendingCategory.isEmpty();
    if (suggested) body(
      "Lens suggestion · " +
        pendingCategory +
        " · Confirm markings before saving."
    );
    body("Only exact, confirmed working models count toward a build.");
    art("tray", 135);
    LinearLayout shelf = page,
      editor = fold("Add component", R.drawable.ic_add, suggested);
    page = editor;
    List<String> ids = new ArrayList<>(),
      names = new ArrayList<>();
    for (Iterator<String> it = e.parts.keys(); it.hasNext(); ) {
      String k = it.next();
      ids.add(k);
      names.add(e.parts.optJSONObject(k).optString("name"));
    }
    ids.add("");
    names.add("Other equipment");
    Spinner type = choice(
      "Model",
      names.toArray(new String[0]),
      suggested ? ids.size() - 1 : 0
    );
    EditText other = field("Other equipment name or variant", "", false);
    EditText count = field("Quantity", suggested ? "" : "1", true),
      note = field("Condition and notes", "", false);
    CheckBox working = check("Confirmed working", false);
    Spinner condition = choice(
      "If unconfirmed",
      new String[] { "Unknown condition", "Broken" },
      0
    );
    EditText accessories = field("Accessories or missing cables", "", false);
    body(
      "Add accessories separately to count them. Saving a model replaces its quantity."
    );
    primary("Save item", () -> {
      String id = ids.get(type.getSelectedItemPosition());
      if (id.isEmpty()) {
        if (str(other).isEmpty()) {
          toast("Enter a model.");
          return;
        }
        id = "custom " + str(other);
      }
      int qty = number(count, 0);
      if (qty <= 0 || qty > 999) {
        toast("Enter 1 to 999 items.");
        return;
      }
      String modelId = id;
      Runnable commitItem = () -> {
        set(
          kit,
          modelId,
          obj(
            "count",
            qty,
            "confirmed",
            working.isChecked(),
            "notes",
            str(note),
            "condition",
            working.isChecked()
              ? "working"
              : condition.getSelectedItemPosition() == 1
                ? "broken"
                : "unknown",
            "accessories",
            str(accessories),
            "source",
            suggested ? "reviewed " + pendingCategory : "manual"
          )
        );
        pendingCategory = "";
        book.save("inventory_matched");
        go("Kit");
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
      };
      if (kit.has(modelId)) confirm(
        "Replace the saved quantity and condition for this model?",
        commitItem
      );
      else commitItem.run();
    });
    page = shelf;
    sub("On your bench");
    if (kit.length() == 0) body(
      "Your kit is empty. Add equipment above. Saving the same model replaces its quantity."
    );
    for (Iterator<String> it = kit.keys(); it.hasNext(); ) {
      String id = it.next();
      JSONObject item = kit.optJSONObject(id);
      JSONObject part = e.parts.optJSONObject(id);
      if (id.equals("uno") || id.equals("esp")) art(id, 96);
      sheet(
        (part == null
          ? id
          : part.optString("name") + " · " + part.optString("kind")) +
          " × " +
          item.optInt("count") +
          "\n" +
          (owned(kit, id) > 0 ? "Confirmed" : "Not counted") +
          " · " +
          item.optString("notes") +
          " · " +
          item.optString(
            "condition",
            item.optBoolean("confirmed") ? "working" : "unknown"
          ) +
          " " +
          item.optString("accessories") +
          " " +
          item.optString("source")
      );
      action("Edit quantity or condition", R.drawable.ic_edit, () -> {
        editor.setVisibility(View.VISIBLE);
        type.setSelection(part == null ? ids.size() - 1 : ids.indexOf(id));
        other.setText(part == null ? id.substring(7) : "");
        count.setText(item.optString("count"));
        note.setText(item.optString("notes"));
        working.setChecked(item.optBoolean("confirmed"));
        condition.setSelection(
          "broken".equals(item.optString("condition")) ? 1 : 0
        );
        accessories.setText(item.optString("accessories"));
        scroll.scrollTo(0, 0);
      });
      action("Remove item", R.drawable.ic_remove, () ->
        confirm("Remove this item and recalculate estimates?", () -> {
          kit.remove(id);
          book.save("inventory_removed");
          go("Kit");
        })
      );
    }
  }

  void idea() {
    title("Idea Studio");
    art("sketch", 134);
    body("Start with your words. Choose a pattern or keep a manual plan.");
    sub("1   Your idea");
    EditText original = field("Your idea", "", false),
      goal = field("Goal", "", false);
    LinearLayout desk = page;
    page = fold("2   Time and budget", R.drawable.ic_budget, false);
    EditText budget = field(
        "Budget in rupees",
        String.valueOf(prefs.optInt("budget", 100000) / 100),
        true
      ),
      hours = field("Hours", prefs.optString("hours", "8"), true),
      team = field("Team size", prefs.optString("team", "1"), true);
    page = desk;
    page = fold("3   Equipment and output", R.drawable.ic_parts, false);
    EditText skills = field(
        "Existing knowledge",
        prefs.optString("skills"),
        false
      ),
      tools = field("Available equipment", "", false),
      caps = field("Required capabilities", "", false),
      output = field("Desired output", "", false);
    ArrayList<String> patterns = new ArrayList<>(),
      ids = new ArrayList<>();
    patterns.add("Manual plan");
    ids.add("manual");
    for (JSONObject p : e.plans.values()) {
      patterns.add(p.optString("title"));
      ids.add(p.optString("id"));
    }
    page = desk;
    Spinner pattern = choice(
      "Starting pattern",
      patterns.toArray(new String[0]),
      0
    );
    this.tools.idea(original, tools, output, pattern, ids);
    primary("Create plan", () -> {
      if (
        str(original).isEmpty() ||
        number(budget, -1) < 0 ||
        number(hours, 0) < 1 ||
        number(team, 0) < 1
      ) {
        toast("Add an idea, budget, hours and team size.");
        return;
      }
      String id = ids.get(pattern.getSelectedItemPosition());
      if (
        id.equals("uno") &&
        contains(
          (str(caps) + " " + str(original) + " " + str(goal)).replace("-", ""),
          "wifi"
        )
      ) {
        toast("Built-in Wi-Fi needs the ESP32 pattern.");
        return;
      }
      create(
        id,
        str(original),
        str(goal),
        "Hours · " +
          str(hours) +
          "\nTeam · " +
          str(team) +
          "\nSkills · " +
          str(skills) +
          "\nEquipment · " +
          str(tools) +
          "\nCapabilities · " +
          str(caps) +
          "\nOutput · " +
          str(output),
        number(budget, 0) * 100
      );
    });
  }

  void create(
    String id,
    String original,
    String goal,
    String constraints,
    int budget
  ) {
    JSONObject x = obj(
      "pattern",
      id,
      "original",
      original,
      "goal",
      goal.isEmpty() ? original : goal,
      "constraints",
      constraints,
      "done",
      0,
      "rev",
      1,
      "notes",
      new JSONArray(),
      "history",
      new JSONArray(),
      "created",
      Instant.now().toString()
    );
    set(x, "uuid", UUID.randomUUID().toString());
    if (budget >= 0) set(x, "budget", budget);
    projects.put(x);
    book.save("project_created");
    open(projects.length() - 1);
  }

  JSONObject pattern(JSONObject x) {
    JSONObject p = e.plans.get(x.optString("pattern"));
    if (p != null) return p;
    return obj(
      "id",
      "manual",
      "title",
      "Manual plan",
      "goal",
      "Unsupported idea. No verified build pattern. Define missing inputs and checks in Revise.",
      "steps",
      new JSONArray()
        .put("Specify inputs, output and constraints.")
        .put("Review feasibility and risks with a mentor.")
        .put("Record validation criteria and actual results separately.")
    );
  }

  void open(int n) {
    book.index = n;
    set(book.state, "recent", n);
    book.save("project_opened");
    go("Workspace");
  }

  String progress(JSONObject x, JSONObject p) {
    return (
      x.optInt("done") +
      " of " +
      p.optJSONArray("steps").length() +
      " steps · revision " +
      x.optInt("rev")
    );
  }

  String next(JSONObject x, JSONObject p) {
    return p
      .optJSONArray("steps")
      .optString(x.optInt("done"), "Review your evidence for Showcase.");
  }

  void list() {
    title("Projects");
    if (projects.length() == 0) art("sketch", 184);
    if (projects.length() == 0) body("Your first plan will live here.");
    for (int i = projects.length() - 1; i >= 0; i--) {
      int n = i;
      JSONObject x = projects.optJSONObject(i);
      JSONObject p = pattern(x);
      art(p.optString("id"), 146);
      action(x.optString("goal"), R.drawable.ic_projects, () -> open(n));
      meter(x, p);
    }
    sub("Start another");
    chooseIdea();
  }

  void blueprint(JSONObject p, boolean preview) {
    if (preview) {
      art(p.optString("id"), 220);
      title(p.optString("title"));
      primary("Create workspace", () ->
        create(
          p.optString("id"),
          p.optString("title"),
          p.optString("goal"),
          "",
          -1
        )
      );
    }
    if (preview) tools.feedback(p.optString("id"));
    sub("Blueprint");
    body(p.optString("goal"));
    if (!p.has("bom")) return;
    var q = e.quote(p, kit);
    body(
      LEVELS[p.optInt("level")] +
        " · " +
        p.optInt("hours") +
        " h · " +
        q.summary()
    );
    sheet(p.optString("path"));
    body(
      "Learn · " +
        Advisor.join(p.optJSONArray("outcomes")) +
        "\nTests · " +
        Advisor.join(p.optJSONArray("tests")) +
        "\nSourced plan · no bench sign-off"
    );
    LinearLayout drafting = page;
    page = fold("System and dependencies", R.drawable.ic_parts, false);
    body("Target · " + p.optString("target"));
    body(
      "Skill · " +
        p.optString("skill") +
        " · " +
        p.optInt("team") +
        " learner(s)"
    );
    for (String line : q.lines) body(line);
    page = drafting;
    page = fold("Milestones", R.drawable.ic_progress, false);
    var steps = p.optJSONArray("steps");
    for (int i = 0; i < steps.length(); i++) body(
      i + 1 + "   " + steps.optString(i)
    );
    page = drafting;
    sub("Before you build");
    body(p.optString("risk"));
    String url = e.catalog
      .optJSONObject("sources")
      .optString(p.optString("source"));
    action("Read source · opens browser", R.drawable.ic_explore, () -> {
      try {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
      } catch (ActivityNotFoundException ex) {
        sheet(url);
      }
    });
  }

  void workspace(String route) {
    JSONObject x = projects.optJSONObject(book.index),
      p = pattern(x);
    boolean manual = !p.has("bom"),
      hardware = p.optString("mode").equals("Hardware");
    int budget = x.optInt("budget", prefs.optInt("budget", 100000));
    String id = p.optString("id");
    var q = e.quote(p, kit);
    switch (route) {
      case "Workspace" -> {
        title(p.optString("title"));
        art(id, 142);
        meter(x, p);
        if (!manual) body(
          "Budget " +
            money(budget) +
            (q.unknown
              ? " · Check unpriced items"
              : q.due > budget
                ? " · Over budget"
                : " · Within estimate")
        );
        sheet(next(x, p));
        primary("Continue build", () -> go("Build"));
        if (!manual) link(
          "Parts · " + q.summary(),
          R.drawable.ic_parts,
          "Parts"
        );
        link("Interactive lab", R.drawable.ic_lab, "Lab");
        if (hardware) link("Smart Swap", R.drawable.ic_swap, "Swap");
        if (id.equals("adder")) link(
          "Logic sandbox",
          R.drawable.ic_sandbox,
          "Sandbox"
        );
        page = fold("Project tools", R.drawable.ic_menu, false);
        link("Journal", R.drawable.ic_journal, "Journal");
        link("Showcase", R.drawable.ic_showcase, "Showcase");
        link("Revise plan", R.drawable.ic_blueprint, "Revise");
        sub("Original idea");
        body(x.optString("original"));
        sub("Your requirements");
        body(x.optString("goal") + "\n" + x.optString("constraints"));
        body("Review any custom requirements against the pattern below.");
        blueprint(p, false);
        JSONArray history = x.optJSONArray("history");
        if (history.length() > 0) sub("Earlier configurations");
        for (int n = 0; n < history.length(); n++) {
          JSONObject h = history.optJSONObject(n);
          sheet(
            "Revision " +
              h.optInt("rev") +
              " · " +
              h.optString("id") +
              " · " +
              h.optInt("done") +
              " steps\n" +
              h.optString("goal") +
              "\n" +
              h.optString("constraints")
          );
          String previousId = h.optString("id");
          if (
            previousId.equals(id) ||
            previousId.equals("manual") ||
            (previousId.equals("uno") && id.equals("esp")) ||
            (previousId.equals("esp") && id.equals("uno"))
          ) {
            action(
              "Restore revision " + h.optInt("rev"),
              R.drawable.ic_retry,
              () ->
                confirm(
                  "Restore the earlier plan and saved code as a new revision? Recheck parts, wiring and every build step." +
                    (previousId.equals("uno") && id.equals("esp")
                      ? " This removes native Wi-Fi scanning."
                      : ""),
                  () -> replace(Engine.restore(x, h, Instant.now().toString()))
                )
            );
          }
        }
      }
      case "Parts" -> {
        title("Parts");
        sub("To buy");
        TextView cost = text(q.summary(), 30, ACTION);
        add(cost, 4);
        if (animate()) {
          cost.setTranslationY(dp(8));
          cost.animate().translationY(0).setDuration(220);
        }
        body(
          "Avoided " +
            money(q.saved) +
            "   ·   Known total " +
            money(q.due + q.saved)
        );
        int remaining = budget - q.due;
        body(
          "Limit " +
            money(budget) +
            " · " +
            (remaining < 0
              ? "Over by at least " + money(-remaining)
              : q.unknown
                ? "Balance unknown"
                : money(remaining) + " left")
        );
        link("Edit My Kit", R.drawable.ic_kit, "Kit");
        if (hardware) link("Compare boards", R.drawable.ic_swap, "Swap");
        for (String group : new String[] {
          "Already owned",
          "Required",
          "Unknown or unconfirmed",
          "Optional",
        }) {
          boolean heading = false;
          JSONObject items = p.optJSONObject(
            group.equals("Optional") ? "optional" : "bom"
          );
          if (items == null) continue;
          for (Iterator<String> it = items.keys(); it.hasNext(); ) {
            String model = it.next();
            JSONObject part = e.parts.optJSONObject(model);
            int count = items.optInt(model),
              have = Math.min(owned(kit, model), count),
              need = count - have;
            String bucket =
              part.isNull("price") || (kit.has(model) && have == 0)
                ? "Unknown or unconfirmed"
                : "Required";
            boolean optional = group.equals("Optional"),
              held = group.equals("Already owned");
            if (
              !optional &&
              (held ? have == 0 : need == 0 || !group.equals(bucket))
            ) continue;
            if (!heading) {
              sub(group);
              heading = true;
            }
            String value = held
              ? "In My Kit"
              : need == 0
                ? "Owned"
                : part.isNull("price")
                  ? "Unknown"
                  : money(need * part.optInt("price"));
            TextView entry = text(
              part.optString("name") +
                " × " +
                (held ? have : optional ? count : need) +
                "\n" +
                value,
              15,
              INK
            );
            entry.setPadding(0, dp(6), 0, dp(6));
            add(entry, 6);
            if (animate()) {
              entry.setTranslationX(dp(held ? -12 : 12));
              entry.animate().translationX(0).setDuration(230);
            }
          }
        }
        body(
          "Optional " +
            money(q.extras) +
            (q.optionalUnknown ? " + unknown" : "") +
            " · Illustrative INR estimates"
        );
      }
      case "Swap" -> {
        title("Smart Swap");
        if (!id.equals("uno") && !id.equals("esp")) {
          body(
            id.equals("wifi")
              ? "Native Wi-Fi is required. Uno R3 lacks this radio. Keep the ESP32."
              : "No reviewed replacement build for this plan. Keep the selected target."
          );
          JSONArray rules = e.catalog.optJSONArray("relations");
          for (int i = 0; i < rules.length(); i++) {
            JSONObject rule = rules.optJSONObject(i);
            if (id.equals(rule.optString("scope"))) sheet(
              rule.optString("outcome") + " · " + rule.optString("reason")
            );
          }
          link("Keep my component", R.drawable.ic_confirm, "Workspace");
          break;
        }
        body(
          "Compare tally builds. Wiring and firmware change with the board."
        );
        String to = id.equals("uno") ? "esp" : "uno";
        JSONObject other = e.plans.get(to);
        LinearLayout pair = row();
        add(pair, 14);
        LinearLayout surface = page;
        for (JSONObject option : new JSONObject[] { p, other }) {
          String key = option.optString("id");
          JSONObject part = e.parts.optJSONObject(key);
          var price = e.quote(option, kit);
          page = column();
          LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(
            0,
            -2,
            1
          );
          size.setMarginEnd(dp(7));
          pair.addView(page, size);
          ImageView item = art(key, 100);
          item.setScaleType(ImageView.ScaleType.FIT_CENTER);
          item.setBackground(surface(WHITE, 19));
          sub(key.equals("uno") ? "Uno R3" : "ESP32");
          body(
            (option == p ? "Current" : "Alternative") +
              " · " +
              (owned(kit, key) > 0 ? "Owned" : "Needed")
          );
          add(text(price.summary(), 18, ACTION), 8);
          body(part.optString("spec"));
          body(key.equals("esp") ? "Wi-Fi scan" : "USB only");
        }
        page = surface;
        var candidate = e.quote(other, kit);
        int delta = candidate.due - q.due;
        body(
          "Known cost change · " +
            money(delta) +
            (q.unknown || candidate.unknown
              ? " · Some items unpriced. Compare before buying."
              : delta < 0
                ? " · Lower purchase cost with the alternative"
                : delta > 0
                  ? " · Current build costs less"
                  : " · Equal estimates")
        );
        boolean requiresWifi =
          id.equals("esp") &&
          contains(
            (x.optString("constraints") + " " + x.optString("goal")).replace(
              "-",
              ""
            ),
            "wifi"
          );
        if (id.equals("esp")) body(
          "Uno supports local counting only. Native Wi-Fi requires ESP32. Reuse Uno only if scanning is optional."
        );
        if (!Advisor.compatibility(e, id, to, requiresWifi).equals("changes")) {
          body("Your requirements retain Wi-Fi. Revise the goal first.");
          link("Keep my component", R.drawable.ic_confirm, "Workspace");
          break;
        }
        page = fold("Wiring, tools and risks", R.drawable.ic_warning, false);
        for (JSONObject option : new JSONObject[] { p, other }) {
          String key = option.optString("id");
          sub(e.parts.optJSONObject(key).optString("name"));
          body(
            LEVELS[option.optInt("level")] + " · " + option.optString("target")
          );
          sheet(
            option.optString("path") +
              "\n" +
              (key.equals("esp")
                ? "Female–male leads · Wi-Fi scan"
                : "Male–male leads · local only") +
              "\n" +
              option.optString("risk")
          );
        }
        page = surface;
        primary("Switch to " + (to.equals("uno") ? "Uno" : "ESP32"), () ->
          confirm(
            "Replace wiring, cable, firmware and tests? " +
              other.optString("path") +
              " · " +
              other.optString("target") +
              " · " +
              other.optString("risk") +
              " " +
              (to.equals("uno")
                ? "Remove Wi-Fi scanning. "
                : "Add a Wi-Fi scan. ") +
              "Steps reset. Prior evidence stays labelled.",
            () -> {
              JSONObject changed = revision(
                x,
                to,
                other.optString("goal"),
                x.optString("constraints") +
                  "\nScope changed to " +
                  other.optString("title") +
                  ". Review original requirements.",
                Instant.now().toString()
              );
              milestone(
                changed,
                "Substitution",
                id +
                  " → " +
                  to +
                  " · " +
                  q.summary() +
                  " → " +
                  candidate.summary() +
                  " · " +
                  other.optString("path") +
                  " · Previous snippet superseded."
              );
              replace(changed);
            }
          )
        );
        link("Keep my component", R.drawable.ic_confirm, "Workspace");
      }
      case "Revise" -> {
        title("Revise plan");
        art("sketch", 106);
        body("Original · " + x.optString("original"));
        EditText goal = field("Goal", x.optString("goal"), false),
          needs = field(
            "Requirements and milestones",
            x.optString("constraints"),
            false
          ),
          cost = field(
            "Project budget in rupees",
            String.valueOf(budget / 100),
            true
          );
        primary("Save revision", () -> {
          if (str(goal).isEmpty() || number(cost, -1) < 0) {
            toast("Enter a goal and a valid budget.");
            return;
          }
          confirm(
            "Archive current progress and code? Review new requirements before building.",
            () -> {
              var changed = revision(
                x,
                id,
                str(goal),
                str(needs),
                Instant.now().toString()
              );
              set(changed, "budget", number(cost, 0) * 100);
              replace(changed);
            }
          );
        });
      }
      case "Build" -> {
        title("Build");
        meter(x, p);
        art(id, 124);
        sub(
          x.optInt("done") < p.optJSONArray("steps").length()
            ? "Step " + (1 + x.optInt("done"))
            : "Review"
        );
        sheet(next(x, p));
        if (!manual) link("Check required parts", R.drawable.ic_parts, "Parts");
        if (!manual) {
          body(p.optString("risk"));
          body(
            "Prerequisites · " +
              Advisor.join(p.optJSONArray("prerequisites")) +
              "\nTarget · " +
              p.optString("target") +
              "\nTest · " +
              Advisor.join(p.optJSONArray("tests"))
          );
        }
        if (VisualRule.supports(p)) action(
          "Placement guide",
          R.drawable.ic_lens,
          () -> inspect(PlacementActivity.class)
        );
        if (x.optInt("done") < p.optJSONArray("steps").length()) primary(
          "Mark step complete",
          () -> {
            milestone(x, "Student marked complete", next(x, p));
            set(x, "done", x.optInt("done") + 1);
            book.save("progress");
            go("Build");
          }
        );
        if (x.optInt("done") > 0) action(
          "Undo last step",
          R.drawable.ic_back,
          () -> {
            set(x, "done", x.optInt("done") - 1);
            milestone(x, "Student reopened", next(x, p));
            book.save("progress");
            go("Build");
          }
        );
        link("Record observation", R.drawable.ic_journal, "Journal");
        if (!manual) {
          link("Code Studio", R.drawable.ic_code, "Code");
          link("Troubleshoot", R.drawable.ic_trouble, "Troubleshoot");
        }
      }
      case "Code" -> {
        title("Code Studio");
        body(
          (hardware ? "Arduino C++" : "Python") +
            " · revision " +
            x.optInt("rev") +
            "\n" +
            p.optString("target")
        );
        if (hardware) body(
          "Compile offline with " +
            ("esp".equals(p.optString("controller"))
              ? "esp32:esp32:esp32 · core 3.3.13"
              : "arduino:avr:uno · core 1.8.8") +
            ". Verify the exact board before use."
        );
        body(
          "Editable starter · Review and run externally.\nPins · " +
            Advisor.join(p.optJSONArray("pins")) +
            "\nLibraries · " +
            Advisor.join(p.optJSONArray("libraries")) +
            "\nExpected · " +
            Advisor.join(p.optJSONArray("tests"))
        );
        EditText code = field(
          p.optString("path"),
          x.optString("code", p.optString("code")),
          false
        );
        code.setBackground(surface(WHITE, 16));
        code.setTypeface(Typeface.MONOSPACE);
        code.setTextSize(14);
        code.setInputType(
          InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE |
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        );
        code.setTypeface(Typeface.MONOSPACE);
        primary("Save snippet", () -> {
          set(x, "code", str(code));
          book.save("snippet_saved");
          toast("Saved to this revision.");
        });
        action("Copy code", R.drawable.ic_code, () ->
          getSystemService(
            android.content.ClipboardManager.class
          ).setPrimaryClip(
            ClipData.newPlainText("Kitsue", code.getText().toString())
          )
        );
      }
      case "Troubleshoot" -> {
        title("Troubleshoot");
        art(id, 126);
        sub("Check the setup");
        body(p.optString("risk"));
        LinearLayout diagnostics = page;
        page = fold("Unexpected output", R.drawable.ic_trouble, false);
        sheet(
          "1   Check the target · " +
            p.optString("target") +
            "\n2   Trace the signal · " +
            p.optString("path") +
            "\n3   Repeat the last milestone. Record what changed."
        );
        page = diagnostics;
        page = fold("Missing input", R.drawable.ic_parts, false);
        body(
          "Check each required input and tool against your inventory. Review the setup with your mentor."
        );
        link("Review parts", R.drawable.ic_kit, "Parts");
        page = diagnostics;
        tools.diagnose();
        primary("Retest", () -> go("Build"));
        link("Record results", R.drawable.ic_journal, "Journal");
      }
      case "Journal", "Showcase" -> {
        title(route);
        if (route.equals("Showcase")) {
          art(id, 165);
          meter(x, p);
        } else body(progress(x, p));
        StringBuilder summary = new StringBuilder(
          x.optString("goal") +
            "\n" +
            progress(x, p) +
            "\nPlan · " +
            p.optString("title") +
            "\n" +
            p.optString("path") +
            "\n"
        );
        if (route.equals("Journal")) {
          EditText note = field("Your observation or measurement", "", false);
          CheckBox test = check("Test result", false);
          primary("Save entry", () -> {
            if (str(note).isEmpty()) {
              toast("Enter an observation.");
              return;
            }
            addNote(
              test.isChecked() ? "Test" : "Observation",
              str(note),
              "text"
            );
          });
          action("Attach image reference", R.drawable.ic_upload, () ->
            photo.launch(new String[] { "image/*" })
          );
          body(
            "Images stay with their provider. Kitsue saves only a read reference."
          );
        } else {
          sheet(summary.toString());
          tools.export(x, p);
        }
        sub("Your evidence");
        JSONArray notes = x.optJSONArray("notes");
        if (notes.length() == 0) body(
          "No observations recorded. Build steps are planning guidance."
        );
        for (int n = notes.length() - 1; n >= 0; n--) {
          JSONObject item = notes.optJSONObject(n);
          String head =
            item.optString("kind") +
            " · revision " +
            item.optInt("rev") +
            "\n" +
            item.optString("at");
          if ("photo".equals(item.optString("format"))) {
            action(head, R.drawable.ic_camera, () -> {
              try {
                startActivity(
                  new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(
                      Uri.parse(item.optString("body")),
                      "image/*"
                    )
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                );
              } catch (SecurityException | ActivityNotFoundException ex) {
                toast("Image unavailable.");
              }
            });
          } else {
            String entry = head + "\n" + item.optString("body");
            LinearLayout timeline = page;
            page = fold(head, R.drawable.ic_journal, n == notes.length() - 1);
            sheet(item.optString("body"));
            page = timeline;
            summary.append("\n").append(entry).append("\n");
          }
        }
        if (route.equals("Showcase")) action(
          "Copy portfolio text",
          R.drawable.ic_showcase,
          () -> {
            if (summary.length() > 128000) {
              toast("Portfolio too large for the clipboard.");
              return;
            }
            getSystemService(
              android.content.ClipboardManager.class
            ).setPrimaryClip(
              ClipData.newPlainText("Kitsue", summary.toString())
            );
            toast("Copied without attachments.");
          }
        );
      }
      case "Sandbox" -> {
        title("Half-adder");
        body("XOR gives the sum. AND gives the carry.");
        Signals circuit = new Signals(this);
        add(circuit, 18);
        circuit.getLayoutParams().height = dp(174);
        CheckBox a = check("Input A", false),
          b = check("Input B", false);
        TextView out = text("", 24, INK);
        out.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        out.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_lab, 0, 0, 0);
        out.setCompoundDrawablePadding(dp(8));
        add(out, 20);
        CompoundButton.OnCheckedChangeListener update = (v, on) -> {
          circuit.show(a.isChecked(), b.isChecked(), animate());
          out.setText(
            getString(
              R.string.outputs,
              a.isChecked() ^ b.isChecked() ? 1 : 0,
              a.isChecked() && b.isChecked() ? 1 : 0
            )
          );
        };
        a.setOnCheckedChangeListener(update);
        b.setOnCheckedChangeListener(update);
        update.onCheckedChanged(a, false);
      }
    }
  }

  void replace(JSONObject x) {
    try {
      projects.put(book.index, x);
    } catch (JSONException ex) {
      throw new IllegalStateException(ex);
    }
    JSONObject old = x
      .optJSONArray("history")
      .optJSONObject(x.optInt("rev") - 2);
    if (
      old != null &&
      old.optInt("budget", prefs.optInt("budget", 100000)) !=
        x.optInt("budget", prefs.optInt("budget", 100000))
    ) milestone(
      x,
      "Budget revised",
      money(old.optInt("budget", prefs.optInt("budget", 100000))) +
        " → " +
        money(x.optInt("budget"))
    );
    completed();
    book.save("configuration_changed");
    go("Workspace");
  }

  void addNote(String kind, String value, String format) {
    JSONObject x = projects.optJSONObject(book.index);
    x.optJSONArray("notes").put(
      obj(
        "kind",
        kind,
        "format",
        format,
        "body",
        value,
        "at",
        Instant.now().toString(),
        "rev",
        x.optInt("rev")
      )
    );
    book.save("journal_saved");
    go("Journal");
  }

  final class Brackets extends Drawable {

    final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    public void draw(Canvas c) {
      Rect b = getBounds();
      ink.setStrokeWidth(dp(3));
      ink.setStrokeCap(Paint.Cap.ROUND);
      ink.setColor(Color.WHITE);
      ink.setShadowLayer(dp(2), 0, dp(1), INK);
      for (int x : new int[] { 1, -1 })
        for (int y : new int[] { 1, -1 }) {
          float l = b.width() * (x == 1 ? .2f : .8f),
            t = b.height() * (y == 1 ? .19f : .81f);
          c.drawLine(l, t, l + x * dp(28), t, ink);
          c.drawLine(l, t, l, t + y * dp(28), ink);
        }
    }

    @Override
    public void setAlpha(int a) {
      ink.setAlpha(a);
    }

    @Override
    public void setColorFilter(ColorFilter f) {
      ink.setColorFilter(f);
    }

    @Override
    public int getOpacity() {
      return PixelFormat.TRANSLUCENT;
    }
  }

  void lens() {
    title("Lens");
    ImageView optic = art("optic", 270);
    optic.setForeground(new Brackets());
    if (animate()) {
      optic.setScaleX(.95f);
      optic.setScaleY(.95f);
      optic.animate().scaleX(1f).scaleY(1f).setDuration(290);
    }
    body(
      "Single-item analysis is experimental. If AR is unavailable, use the manual guide. No frames saved."
    );
    action("Lens lab", R.drawable.ic_camera, () -> inspect(LensActivity.class));
    action("Placement guide", R.drawable.ic_lens, () ->
      inspect(PlacementActivity.class)
    );
    if (
      !getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    ) {
      sheet("No supported camera on this device.");
      return;
    }
    if (
      checkSelfPermission(Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED &&
      cameraStatus.startsWith("Permission")
    ) cameraStatus = "Camera is off";
    sheet(cameraStatus);
    primary("Start preview", () -> {
      if (
        checkSelfPermission(Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
      ) previewCamera();
      else permission.launch(Manifest.permission.CAMERA);
    });
    link("Camera and privacy settings", R.drawable.ic_permissions, "You");
  }

  void previewCamera() {
    int request = ++ticket;
    var future = ProcessCameraProvider.getInstance(this);
    future.addListener(() -> {
      if (request != ticket || isDestroyed() || isFinishing()) return;
      try {
        provider = future.get();
        provider.unbindAll();
        PreviewView image = new PreviewView(this);
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(image.getSurfaceProvider());
        provider.bindToLifecycle(
          this,
          CameraSelector.DEFAULT_BACK_CAMERA,
          preview
        );
        page.removeAllViews();
        title("Camera preview");
        body("Preview only · return to Lens for analysis");
        image.setForeground(new Brackets());
        add(image, 10);
        image.getLayoutParams().height = dp(320);
        primary("Stop preview", () -> {
          cameraStatus = "Camera is off";
          go("Lens");
        });
        book.log("preview_started");
      } catch (Exception ex) {
        cameraStatus = "Rear camera unavailable. Check device access.";
        book.log("camera_error");
        go("Lens");
      }
    }, androidx.core.content.ContextCompat.getMainExecutor(this));
  }
}
