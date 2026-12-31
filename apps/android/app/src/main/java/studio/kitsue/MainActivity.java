package studio.kitsue;

import static studio.kitsue.Engine.*;

import android.app.AlertDialog;
import android.content.*;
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
import androidx.core.view.*;
import androidx.lifecycle.ViewModelProvider;
import java.time.Instant;
import java.util.*;
import org.json.*;

public final class MainActivity extends ComponentActivity {

  static final int INK = Pulse.PAPER,
    MUTED = Pulse.SECOND,
    ACTION = Pulse.HOT;
  boolean light = true;
  final Spark spark = new Spark(this);
  String caller = "You",
    projectParent = "Workspace";

  final Map<String, Integer> positions = new HashMap<>();
  static final String[] TABS = { "Today", "Explore", "Projects", "You" };
  static final int[] ICONS = {
    R.drawable.pulse_today,
    R.drawable.pulse_explore,
    R.drawable.pulse_projects,
    R.drawable.pulse_you,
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
  String returnTo = "Explore";
  int systemBottom;
  boolean editing, manualEntry;
  final Studio studio = new Studio(this);
  // Reserve a stable range away from framework-generated label IDs.
  static final int FIRST_FIELD = 0x00ee0001;
  int viewId;
  int sectionId;
  Bundle restore;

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
    if (saved != null) {
      caller = saved.getString("caller", "You");
      projectParent = saved.getString("projectParent", "Workspace");
    }
    book = new ViewModelProvider(this).get(Notebook.class);
    WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    root = new FrameLayout(this);
    root.setBackgroundColor(Spark.PAPER);
    scene = new Workbench(this);
    root.addView(scene);
    ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
      var b = insets.getInsets(
        WindowInsetsCompat.Type.systemBars() |
          WindowInsetsCompat.Type.displayCutout() |
          WindowInsetsCompat.Type.ime()
      );
      systemBottom = b.bottom;
      editing = insets.isVisible(WindowInsetsCompat.Type.ime());
      FrameLayout.LayoutParams box =
        (FrameLayout.LayoutParams) scroll.getLayoutParams();
      box.setMargins(b.left, b.top, b.right, box.bottomMargin);
      scroll.setLayoutParams(box);
      FrameLayout.LayoutParams d =
        (FrameLayout.LayoutParams) nav.getLayoutParams();
      int gutter = Math.max(
        dp(7),
        (view.getWidth() - b.left - b.right - dp(540)) / 2
      );
      d.setMargins(b.left + gutter, 0, b.right + gutter, b.bottom + dp(3));
      nav.setLayoutParams(d);
      reserveDock();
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
      Button b = button(
        tab.equals("Projects") ? "Workshop" : tab,
        0,
        false,
        () -> go(tab)
      );
      b.setTextSize(12);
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
            case "Preferences" -> go(caller);
            case "Workspace" -> go("Projects");
            case "Lab" -> go(projectParent);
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
      if (!state.equals("ready")) {
        scroll.removeAllViews();
        LinearLayout stack = column();
        stack.setGravity(Gravity.CENTER);
        stack.setPadding(dp(28), dp(30), dp(28), dp(30));
        scroll.addView(stack);
        stack.addView(
          new Pip(
            this,
            state.equals("loading") ? Pip.Mood.WELCOME : Pip.Mood.RECOVERY
          ),
          dp(160),
          dp(160)
        );
        boolean recover = state.equals("recover");
        TextView headline = text(
          recover
            ? "Restore your notebook?"
            : state.equals("loading")
              ? "kitsue"
              : "Couldn’t open your notebook",
          26,
          INK
        );
        headline.setGravity(Gravity.CENTER);
        stack.addView(headline);
        if (!state.equals("loading")) {
          TextView help = text(
            recover
              ? "The latest save is unreadable. The previous local copy may be missing recent edits."
              : "Reopen Kitsue to try again. Your saved files are unchanged.",
            16,
            MUTED
          );
          help.setPadding(0, dp(12), 0, dp(24));
          stack.addView(help);
          if (recover) stack.addView(
            button("Review recovery", R.drawable.ic_recovery, true, () ->
              confirm(
                "Restore the previous local copy? Cancel to leave both files untouched.",
                book::recover
              )
            ),
            -1,
            -2
          );
        }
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
      if ("Lens".equals(book.route)) book.route = "Today";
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
    out.putString("caller", caller);
    out.putString("projectParent", projectParent);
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
    g.setStroke(Math.max(1, dp(1) / 2), 0x4dc4def4);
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

  // Android keeps variation axes on the TextView. Cache the family, then set
  // the weight on each control so new Views retain their intended hierarchy.
  private Typeface geist;

  void setWeight(TextView view, int weight) {
    if (geist == null) geist = getResources().getFont(R.font.geist);
    view.setTypeface(geist);
    view.setFontVariationSettings("'wght' " + weight);
  }

  TextView text(String s, int size, int color) {
    TextView t = new TextView(this);
    t.setText(s);
    t.setTextSize(size);
    t.setTextColor(
      light
        ? color == INK
          ? Spark.INK
          : color == MUTED
            ? Spark.SUB
            : color == ACTION
              ? Spark.LAGOON
              : color
        : color
    );
    t.setLineSpacing(0, 1.12f);
    setWeight(t, size >= 18 ? 705 : 470);
    if (size >= 24) {
      t.setLetterSpacing(-.036f);
      t.setLineSpacing(0, 1f);
    }
    return t;
  }

  void title(String s) {
    TextView t = text(s, 32, INK);
    ViewCompat.setAccessibilityHeading(t, true);
    LinearLayout top = row();
    top.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
    if (Arrays.asList(TABS).contains(book.route) || book.route.equals("Swap")) {
      ImageView logo = new ImageView(this);
      if (book.route.equals("Swap")) {
        logo.setImageResource(R.drawable.pulse_swap);
        logo.setColorFilter(Pulse.HOT);
        if (
          animate() && logo.getDrawable() instanceof Animatable icon
        ) icon.start();
      } else logo.setImageResource(R.drawable.spark_foreground);
      top.addView(logo, dp(39), dp(39));
    }
    add(top, 6);
  }

  void meter(JSONObject x, JSONObject p) {
    int count = p.optJSONArray("steps").length(),
      done = x.optInt("done");
    LinearLayout segments = row();
    for (int i = 0; i < count; i++) {
      View tick = new View(this);
      tick.setBackground(surface(i < done ? Pulse.HOT : 0xff375675, 4));
      LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(
        0,
        dp(6),
        1
      );
      if (i > 0) size.setMarginStart(dp(5));
      segments.addView(tick, size);
      if (i < done && animate()) {
        tick.setPivotX(0);
        tick.setScaleX(.01f);
        tick
          .animate()
          .scaleX(1)
          .setDuration(270)
          .setStartDelay(Math.min(i, 6) * 36L);
      }
    }
    add(segments, 10);
    add(text(progress(x, p), 14, MUTED), 5);
  }

  LinearLayout fold(String name, int icon, boolean open) {
    LinearLayout inside = column();
    inside.setTag("fold:" + ++sectionId);
    if (restore != null) open = restore.getBoolean(
      (String) inside.getTag(),
      open
    );
    Button toggle = button(name, icon, false, () -> {});
    studio.toggle(toggle, name, open);
    add(toggle, 8);
    add(inside, 0);
    inside.setVisibility(open ? View.VISIBLE : View.GONE);
    toggle.setOnClickListener(v -> {
      boolean reveal = inside.getVisibility() != View.VISIBLE;
      inside.setVisibility(reveal ? View.VISIBLE : View.GONE);
      studio.toggle(toggle, name, reveal);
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
    v.setBackground(
      light
        ? Spark.surface(this, 17, Spark.PAPER, Spark.ICE)
        : Pulse.panel(this, 17, 0xff203a54, 0xff10263c)
    );
    v.setPadding(dp(16), dp(15), dp(16), dp(15));
    add(v, 10);
  }

  void toast(String s) {
    Toast.makeText(this, s, Toast.LENGTH_LONG).show();
  }

  boolean animate() {
    return !Pulse.still(this);
  }

  Button button(String s, int icon, boolean solid, Runnable action) {
    Button b = new Button(this);
    b.setText(s);
    b.setAllCaps(false);
    b.setTextSize(15);
    setWeight(b, 655);
    b.setStateListAnimator(null);
    int color = light ? Spark.INK : solid ? Pulse.DARK : INK;
    b.setTextColor(color);
    b.setMinHeight(dp(54));
    b.setMinimumWidth(0);
    b.setMinWidth(0);
    b.setPadding(dp(16), dp(10), dp(16), dp(10));
    b.setGravity(light && solid ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
    b.setBackground(
      light ? Spark.control(this, solid) : Pulse.controls(this, solid)
    );
    if (light && solid) {
      spark.lift(b, 4);
      b.setTextSize(16);
      b.setMinHeight(dp(58));
    }
    Pulse.press(b);
    if (icon != 0) {
      Drawable d = getDrawable(icon).mutate();
      d.setTint(solid ? color : light ? Spark.LAGOON : Pulse.HOT);
      if (animate() && d instanceof Animatable moving) moving.start();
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
          case "Mark step complete" -> R.drawable.pulse_completion;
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
    t.setTextColor(light ? Spark.INK : INK);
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
    t.setTypeface(getResources().getFont(R.font.geist));
    t.setBackground(
      light
        ? Spark.surface(this, 14, 0xffedf4f0, 0xffffffff)
        : surface(Pulse.NIGHT, 13)
    );
    t.setOnFocusChangeListener((v, on) -> {
      GradientDrawable bg = light
        ? Spark.surface(this, 14, 0xffedf4f0, 0xffffffff)
        : surface(Pulse.NIGHT, 13);
      if (on) bg.setStroke(dp(2), light ? Spark.LAGOON : Pulse.HOT);
      v.setBackground(bg);
    });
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
    c.setTextColor(light ? Spark.INK : INK);
    if (light) c.setButtonTintList(
      android.content.res.ColorStateList.valueOf(Spark.LAGOON)
    );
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
        light
          ? new ContextThemeWrapper(this, android.R.style.Theme_Material_Light)
          : this,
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
    s.setBackground(
      light ? Spark.control(this, false) : Pulse.controls(this, false)
    );
    s.setPopupBackgroundDrawable(
      surface(light ? Spark.PAPER : Pulse.PETROL, 12)
    );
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
    boolean visible = page != null && !book.route.equals("Welcome") && !editing;
    nav.setVisibility(visible ? View.VISIBLE : View.GONE);
    int height =
      systemBottom + (visible ? Math.max(nav.getHeight(), dp(80)) + dp(3) : 0);
    if (bounds.bottomMargin != height) {
      bounds.bottomMargin = height;
      scroll.setLayoutParams(bounds);
    }
  }

  void go(String route) {
    if ("Lens".equals(route)) {
      inspect(LensActivity.class);
      return;
    }
    Pulse.preferences(prefs.optBoolean("reduce"), prefs.optBoolean("plain"));
    if (getCurrentFocus() != null) getSystemService(
      android.view.inputmethod.InputMethodManager.class
    ).hideSoftInputFromWindow(root.getWindowToken(), 0);
    if (
      route.equals("Kit") && !book.route.equals("Kit") && restore == null
    ) kitParent = switch (book.route) {
      case "Today", "Projects", "Parts" -> book.route;
      default -> "You";
    };
    if (!route.equals("Kit")) pendingCategory = "";
    if (restore == null && route.equals("Preferences")) caller = Arrays.asList(
      TABS
    ).contains(book.route)
      ? book.route
      : "You";
    if (restore == null && route.equals("Lab")) projectParent = Arrays.asList(
      TABS
    ).contains(book.route)
      ? book.route
      : "Workspace";
    if (page != null && Arrays.asList(TABS).contains(book.route)) positions.put(
      book.route,
      scroll.getScrollY()
    );
    book.route = route;
    viewId = FIRST_FIELD - 1;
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
      case "You", "Preferences" -> 3;
      case "Kit" -> kitParent.equals("You")
        ? 3
        : kitParent.equals("Today")
          ? 0
          : 2;
      default -> 2;
    };
    light = Spark.pilot(route);
    var bars = WindowCompat.getInsetsController(getWindow(), root);
    bars.setAppearanceLightStatusBars(light);
    bars.setAppearanceLightNavigationBars(light);
    scene.show(route, animate(), nav);
    reserveDock();
    if (tabIndex != group || firstFrame) {
      nav.select(group, animate() && tabIndex >= 0 && !quiet);
      tabIndex = group;
      for (int i = 0; i < TABS.length; i++) {
        boolean active = i == group;
        Button b = (Button) nav.getChildAt(i);
        b.setSelected(active);
        setWeight(b, active ? 700 : 510);
        b.setFocusable(true);
        Drawable icon = getDrawable(ICONS[i]).mutate();
        int tint = active ? Spark.DARK : Spark.SUB;
        icon.setTint(tint);
        b.setTextColor(tint);
        if (
          active && animate() && icon instanceof Animatable moving
        ) moving.start();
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
      case "Lab" -> {
        if (projects.optJSONObject(book.index) != null) tools.lab();
        else studio.missing();
      }
      case "Search" -> tools.search();
      case "Explore" -> {
        completed();
        explore();
      }
      case "Idea" -> idea();
      case "Kit" -> inventory();
      case "Blueprint" -> blueprint(e.plans.get(book.preview), true);
      case "Projects" -> list();
      case "You" -> you();
      case
        "Workspace",
        "Build",
        "Troubleshoot",
        "Parts",
        "Swap",
        "Journal",
        "Showcase",
        "Code",
        "Revise",
        "Sandbox" -> {
        if (projects.optJSONObject(book.index) != null) workspace(route);
        else studio.missing();
      }
      default -> studio.missing();
    }
    // Fading a whole scroll document requires a potentially very tall offscreen layer.
    if (restore == null && !firstFrame && animate()) {
      page.setTranslationY(dp(9));
      page
        .animate()
        .translationY(0)
        .setDuration(205)
        .setInterpolator(new android.view.animation.DecelerateInterpolator())
        .start();
    }
    int position =
      restore == null
        ? positions.getOrDefault(route, 0)
        : restore.getInt("scroll");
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
      case "uno", "board", "range", "heartbeat" -> R.drawable.uno_studio;
      case "esp", "wifi" -> R.drawable.esp;
      case
        "adder",
        "pwm",
        "divide",
        "full",
        "debounce",
        "adc",
        "hysteresis",
        "heartbeat-gap",
        "pulse" -> R.drawable.pulse;
      case "iris", "grow" -> R.drawable.grow;
      case
        "spectrum",
        "threshold",
        "histogram",
        "overlap",
        "optic" -> R.drawable.optic;
      case "log", "code" -> R.drawable.code;
      case "bridge" -> R.drawable.bridge;
      case "sketch", "manual" -> R.drawable.sketch;
      case "tray" -> R.drawable.tray;
      case "rain", "rain-window" -> R.drawable.rain;
      case "studio" -> R.drawable.studio;
      case "motor-balance", "rover", "gears" -> R.drawable.gears;
      default -> e != null && e.plans.containsKey(name)
        ? R.drawable.code
        : R.drawable.arm;
    };
  }

  ImageView art(String name, int height) {
    ImageView v = new ObjectStage(this, name, height);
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

  private View pageFor(View trigger) {
    LinearLayout parent = (LinearLayout) trigger.getParent();
    return parent.getChildAt(parent.indexOfChild(trigger) + 1);
  }

  void profile(boolean first) {
    if (first) {
      spark.welcome();
    } else title("Preferences");
    LinearLayout parent = page;
    if (first) {
      page = fold("Get started", R.drawable.ic_arrow, false);
      Button start = (Button) parent.getChildAt(parent.getChildCount() - 2);
      start.setBackground(Spark.control(this, true));
      start.setGravity(Gravity.CENTER);
      start.setTextColor(Spark.INK);
      start.setCompoundDrawables(null, null, null, null);
      start.setMinHeight(dp(61));
      ((LinearLayout.LayoutParams) start.getLayoutParams()).topMargin = dp(28);
      spark.lift(start, 4);
      start.setOnClickListener(v -> {
        boolean show = pageFor(start).getVisibility() != View.VISIBLE;
        pageFor(start).setVisibility(show ? View.VISIBLE : View.GONE);
        start.setText(show ? "Close setup" : "Get started");
        start.setContentDescription(null);
        start.setSelected(show);
        if (show) scroll.post(() -> scroll.smoothScrollTo(0, start.getTop()));
      });
    }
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
    if (!first) body(
      "Lens uses the camera during analysis. Change camera access in You → Open app settings."
    );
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
    studio.label("LOCAL PROFILE");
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
    studio.pair(
      "Find an idea",
      R.drawable.ic_explore,
      "Explore",
      "I have an idea",
      R.drawable.ic_idea,
      "Idea"
    );
  }

  void today() {
    spark.today();
  }

  void card(Engine.Match m) {
    if (light) spark.result(m);
    else studio.result(m);
  }

  void show(String id) {
    returnTo = book.route;
    book.preview = id;
    set(book.state, "last", id);
    book.save("blueprint_opened");
    go("Blueprint");
  }

  void explore() {
    spark.mast(false);
    spark.head("Explore projects", 32);
    body("Guided builds matched to your tools and budget.");
    var matches = e.rank(prefs, kit);
    EditText input = field("Search by subject or skill", "", false);
    input.setHint("Try Arduino or logic");
    input.setHintTextColor(Spark.SUB);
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
    Button filter = button("Filters", R.drawable.ic_settings, false, () ->
      filters.setVisibility(
        filters.getVisibility() == View.GONE ? View.VISIBLE : View.GONE
      )
    );
    LinearLayout actions = row();
    add(actions, 7);
    filter.setPadding(dp(9), 0, dp(9), 0);
    filter.setCompoundDrawablePadding(dp(6));
    actions.addView(filter, spark.weight());
    spark.slot(actions, "Search all", R.drawable.ic_search, () -> go("Search"));
    TextView active = text("", 14, MUTED);
    add(active, 2);
    LinearLayout results = column();
    int[] limit = { 6 };
    Runnable[] refresh = new Runnable[1];
    Runnable update = () -> {
      StringJoiner details = new StringJoiner("  ·  ");
      for (Spinner option : new Spinner[] { level, kind, stage })
        if (option.getSelectedItemPosition() > 0) details.add(pick(option));
      for (CheckBox option : new CheckBox[] { within, time, solo })
        if (option.isChecked()) details.add(option.getText());
      active.setText(details.toString());
      active.setVisibility(details.length() == 0 ? View.GONE : View.VISIBLE);
      page = results;
      results.removeAllViews();
      int seen = 0;
      for (var m : matches) {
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
    Button apply = button("Show projects", R.drawable.ic_arrow, true, () -> {
      limit[0] = 6;
      filters.setVisibility(View.GONE);
      update.run();
    });
    apply.setTextSize(14);
    apply.setMinHeight(dp(50));
    add(apply, 8);
    input.setSingleLine(true);
    input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
    input.setOnEditorActionListener((v, action, event) -> {
      if (
        action != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
      ) return false;
      limit[0] = 6;
      update.run();
      getSystemService(
        android.view.inputmethod.InputMethodManager.class
      ).hideSoftInputFromWindow(v.getWindowToken(), 0);
      return true;
    });
    Button reset = spark.mini(
      "Clear search and filters",
      R.drawable.ic_close,
      () -> go("Explore")
    );
    add(reset, 6);
    reset.setVisibility(View.GONE);
    active.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
      reset.setVisibility(
        active.length() > 0 || input.length() > 0 ? View.VISIBLE : View.GONE
      )
    );
    input.addTextChangedListener(
      new android.text.TextWatcher() {
        public void beforeTextChanged(
          CharSequence s,
          int start,
          int count,
          int after
        ) {}

        public void onTextChanged(
          CharSequence s,
          int start,
          int before,
          int count
        ) {
          reset.setVisibility(
            s.length() > 0 || active.length() > 0 ? View.VISIBLE : View.GONE
          );
        }

        public void afterTextChanged(Editable e) {}
      }
    );
    spark.head("Recommended for you", 20);
    add(results, 6);
    link("I have an idea", R.drawable.ic_idea, "Idea");
    LinearLayout list = page;
    page = fold("Project spotlight", R.drawable.ic_explore, false);
    studio.featured(matches);
    page = list;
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
    action("Identify with Lens", R.drawable.ic_lens, () ->
      inspect(LensActivity.class)
    );
    if (kit.length() == 0) art("tray", 116);
    LinearLayout shelf = page,
      editor = fold(
        "Add component",
        R.drawable.ic_add,
        suggested || manualEntry
      );
    manualEntry = false;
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
      confirm(
        "Create " +
          pick(pattern) +
          "?\n\n" +
          str(original) +
          "\n" +
          money(number(budget, 0) * 100) +
          "  ·  " +
          str(hours) +
          " h  ·  Team of " +
          str(team) +
          "\n" +
          str(output) +
          "\n\nReview equipment and constraints before building.",
        () ->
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
          )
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
    spark.workshop();
  }

  void blueprint(JSONObject p, boolean preview) {
    if (p == null) {
      studio.missing();
      return;
    }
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
    studio.flow(p.optString("path"));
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
        art(id, 128);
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
        studio.instruction(next(x, p));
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
        studio.label("TO BUY  /  ESTIMATE");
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
        studio.budget(q.saved, q.due);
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
        spark.head("Smart Swap", 30);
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
        spark.guidance(
          "Compare tally builds. Wiring and firmware change with the board.",
          Pip.Mood.THINKING
        );
        String to = id.equals("uno") ? "esp" : "uno";
        JSONObject other = e.plans.get(to);
        LinearLayout pair = row();
        add(pair, 14);
        LinearLayout surface = page;
        TextView comparison = text("", 16, INK);
        List<Button> choices = new ArrayList<>();
        for (JSONObject option : new JSONObject[] { p, other }) {
          String key = option.optString("id");
          JSONObject part = e.parts.optJSONObject(key);
          var price = e.quote(option, kit);
          page = column();
          page.setBackground(Spark.surface(this, 22, 0xffffffff, 0xffeaf5f1));
          spark.inset(page, 11);
          LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(
            0,
            -2,
            1
          );
          size.setMarginEnd(dp(7));
          pair.addView(page, size);
          ImageView item = art(key, 108);
          Button select = button(
            key.equals("uno") ? "Uno R3" : "ESP32",
            0,
            false,
            () -> {
              for (Button btn : choices) {
                boolean chosen = choices.indexOf(btn) == (option == p ? 0 : 1);
                btn.setSelected(chosen);
                btn.setBackground(Spark.control(this, chosen));
                btn.setTextColor(Spark.INK);
              }
              comparison.setText(
                option.optString("path") +
                  "\n" +
                  Advisor.join(option.optJSONArray("pins"))
              );
              Pulse.enter(item, 10, 240);
              Pulse.enter(comparison, 5, 180);
            }
          );
          select.setGravity(Gravity.CENTER);
          choices.add(select);
          add(select, 6);
          item.setOnClickListener(v -> select.performClick());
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
        comparison.setBackground(
          Spark.surface(this, 13, 0xffeef7f4, Spark.ICE)
        );
        spark.inset(comparison, 12);
        add(comparison, 14);
        choices.get(0).callOnClick();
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
        spark.build(x, p);
        if (!manual) body(p.optString("risk"));
        if (x.optInt("done") < p.optJSONArray("steps").length()) primary(
          "Mark step complete",
          () -> {
            milestone(x, "Student marked complete", next(x, p));
            set(x, "done", x.optInt("done") + 1);
            go("Build");
            LinearLayout destination = page;
            book.save("progress", () -> {
              if (
                !isDestroyed() &&
                !isFinishing() &&
                page == destination &&
                destination.isAttachedToWindow()
              ) spark.saved(destination);
            });
          }
        );

        if (!manual) link("Check required parts", R.drawable.ic_parts, "Parts");
        if (!manual) {
          LinearLayout bench = page;
          page = fold("Setup and tests", R.drawable.ic_settings, false);
          body(
            "Prerequisites · " +
              Advisor.join(p.optJSONArray("prerequisites")) +
              "\nTarget · " +
              p.optString("target") +
              "\nTest · " +
              Advisor.join(p.optJSONArray("tests"))
          );
          page = bench;
        }
        if (VisualRule.supports(p)) action(
          "Placement guide",
          R.drawable.ic_lens,
          () -> inspect(PlacementActivity.class)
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
        LinearLayout editor = page;
        page = fold("Setup and expected output", R.drawable.ic_settings, false);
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
        page = editor;
        EditText code = field(
          p.optString("path"),
          x.optString("code", p.optString("code")),
          false
        );
        code.setBackground(surface(0xff05121e, 16));
        code.setTextColor(0xffbce8ff);
        code.setMinLines(7);
        code.setGravity(Gravity.TOP);
        code.setTextSize(14);
        code.setInputType(
          InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE |
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        );
        code.setTypeface(getResources().getFont(R.font.plex_mono));
        code.setLineSpacing(dp(4), 1);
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
        studio.label(p.optString("title"));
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
        studio.label("OBSERVATIONS   /   REV " + x.optInt("rev"));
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
}
