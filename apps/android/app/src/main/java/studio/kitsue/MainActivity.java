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

  static final int INK = 0xff29243d,
    MUTED = 0xff554e6b,
    VIOLET = 0xff514288,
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
  Engine e;
  JSONObject prefs, kit;
  JSONArray projects;
  LinearLayout page, nav, root;
  ScrollView scroll;
  String returnTo = "Explore",
    cameraStatus = "Camera is off";
  ProcessCameraProvider provider;
  int ticket;
  int viewId;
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
    root = column();
    root.setBackground(
      new GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        new int[] { 0xffdcd4fa, 0xffe2f3fb, 0xfff9f8fa, 0xffd7f1e7 }
      )
    );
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
    root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    nav = row();
    root.addView(nav);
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
            case "Kit", "Preferences" -> go("You");
            case "Workspace" -> go("Projects");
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
    book.status.observe(this, state -> {
      if (state.equals("unsaved")) {
        toast("Save failed. Retry from You.");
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
        scroll.removeAllViews();
        scroll.addView(loading);
        return;
      }
      e = book.engine;
      prefs = book.state.optJSONObject("profile");
      kit = book.state.optJSONObject("kit");
      projects = book.state.optJSONArray("projects");
      if (saved != null) {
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
    });
  }

  @Override
  protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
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
      else if (v instanceof ViewGroup child) saveForm(child, out);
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
    t.setTypeface(getResources().getFont(R.font.manrope), Typeface.NORMAL);
    t.setFontVariationSettings(size >= 18 ? "'wght' 750" : "'wght' 500");
    if (size >= 26) t.setLetterSpacing(-.045f);
    return t;
  }

  void title(String s) {
    TextView t = text(s, 32, INK);
    ViewCompat.setAccessibilityHeading(t, true);
    if (animate() && restore == null && t.getTextSize() >= dp(28)) {
      t.setTranslationY(dp(7));
      t.animate().translationY(0).setDuration(170).start();
    }
    add(t, 12);
  }

  void sub(String s) {
    TextView t = text(s, 19, INK);
    ViewCompat.setAccessibilityHeading(t, true);
    if (animate() && restore == null && t.getTextSize() >= dp(28)) {
      t.setTranslationY(dp(7));
      t.animate().translationY(0).setDuration(170).start();
    }
    add(t, 20);
  }

  void body(String s) {
    add(text(s, 15, MUTED), 7);
  }

  void sheet(String s) {
    TextView v = text(s, 15, INK);
    v.setBackground(surface(0xfaffffff, 18));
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
    b.setFontVariationSettings("'wght' 650");
    b.setTextSize(15);
    int color = solid ? WHITE : INK;
    b.setTextColor(color);
    b.setMinHeight(dp(54));
    b.setMinimumWidth(0);
    b.setMinWidth(0);
    b.setPadding(dp(16), dp(10), dp(16), dp(10));
    b.setGravity(Gravity.CENTER_VERTICAL);
    b.setBackground(
      new RippleDrawable(
        android.content.res.ColorStateList.valueOf(0x426e65cd),
        surface(solid ? INK : 0xcaffffff, 18),
        null
      )
    );
    if (icon != 0) {
      Drawable d = getDrawable(icon).mutate();
      d.setTint(color);
      b.setCompoundDrawablesRelativeWithIntrinsicBounds(d, null, null, null);
      b.setCompoundDrawablePadding(dp(13));
    }
    b.setOnClickListener(v -> action.run());
    return b;
  }

  void action(String s, int icon, Runnable task) {
    Button button = button(s, icon, false, task);
    if (icon == R.drawable.ic_back) {
      button.setBackground(null);
      button.setPadding(0, 0, 0, 0);
      button.setMinHeight(dp(48));
      button.setTextColor(VIOLET);
    } else if ("Workspace".equals(book.route)) {
      button.setBackground(
        new RippleDrawable(
          android.content.res.ColorStateList.valueOf(0x337460ba),
          surface(0x99ffffff, 10),
          null
        )
      );
      button.setElevation(0);
      button.setStateListAnimator(null);
      button.setCompoundDrawablesWithIntrinsicBounds(
        icon,
        0,
        R.drawable.ic_arrow,
        0
      );
    }
    add(button, "Workspace".equals(book.route) ? 4 : 9);
  }

  void primary(String s, Runnable task) {
    add(button(s, R.drawable.ic_arrow, true, task), 15);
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
    t.setFontVariationSettings("'wght' 500");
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
    t.setBackground(surface(0xeeffffff, 12));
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

  void go(String route) {
    ticket++;
    if (provider != null) {
      provider.unbindAll();
      provider = null;
    }
    if (getCurrentFocus() != null) getSystemService(
      android.view.inputmethod.InputMethodManager.class
    ).hideSoftInputFromWindow(root.getWindowToken(), 0);
    book.route = route;
    viewId = 0;
    scroll.removeAllViews();
    page = column();
    int pad = dp(
      Math.max(20, (getResources().getConfiguration().screenWidthDp - 590) / 2)
    );
    page.setPadding(pad, dp(16), pad, dp(30));
    scroll.addView(page);
    nav.removeAllViews();
    if (!route.equals("Welcome")) {
      nav.setBackground(surface(0xdfffffff, 26));
      nav.setElevation(dp(4));
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
      lp.setMargins(dp(9), dp(3), dp(9), dp(9));
      nav.setLayoutParams(lp);
      for (int i = 0; i < TABS.length; i++) {
        String tab = TABS[i];
        boolean active =
          tab.equals(route) ||
          (i == 3 &&
            Arrays.asList(
              "Workspace",
              "Build",
              "Parts",
              "Journal",
              "Showcase",
              "Swap",
              "Revise",
              "Sandbox"
            ).contains(route)) ||
          (i == 1 && Arrays.asList("Blueprint", "Idea").contains(route)) ||
          (i == 4 && Arrays.asList("Kit", "Preferences").contains(route));
        Button b = button(tab, 0, false, () -> go(tab));
        b.setTextSize(11);
        b.setPadding(0, dp(9), 0, dp(9));
        b.setSelected(active);
        b.setCompoundDrawablesWithIntrinsicBounds(0, ICONS[i], 0, 0);
        b.setGravity(Gravity.CENTER);
        b.setBackground(surface(active ? 0xffded5f6 : 0x00ffffff, 22));
        nav.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
      }
    }
    if (
      !Arrays.asList(TABS).contains(route) && !route.equals("Welcome")
    ) action("Back", R.drawable.ic_back, () ->
      getOnBackPressedDispatcher().onBackPressed()
    );
    switch (route) {
      case "Welcome", "Preferences" -> profile(route.equals("Welcome"));
      case "Today" -> today();
      case "Explore" -> explore();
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
  }

  ImageView art(String name, int height) {
    ImageView v = new ImageView(this);
    v.setImageResource(
      switch (name) {
        case "board" -> R.drawable.board;
        case "code" -> R.drawable.code;
        case "forest" -> R.drawable.forest;
        case "bridge" -> R.drawable.bridge;
        default -> R.drawable.rover;
      }
    );
    v.setScaleType(
      name.equals("rover")
        ? ImageView.ScaleType.FIT_CENTER
        : ImageView.ScaleType.CENTER_CROP
    );
    v.setBackground(surface(0x33ffffff, 24));
    v.setClipToOutline(true);
    add(v, 15);
    v.getLayoutParams().height = dp(height);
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
      TextView word = text("  Kitsue", 22, INK);
      word.setCompoundDrawablesWithIntrinsicBounds(R.drawable.mark, 0, 0, 0);
      add(word, 0);
      if (animate()) {
        word.setScaleX(.88f);
        word.animate().scaleX(1).setDuration(310).start();
      }
      art("rover", 175);
      title("Your ideas.\nMade real.");
      body(
        "Start with a question or a part you already own. Your work stays on this device."
      );
      action("Skip for now", R.drawable.ic_arrow, () -> {
        set(prefs, "started", true);
        book.save("onboarding_skipped");
        go("Today");
      });
    } else title("Preferences");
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
    EditText stage = field("Academic stage", prefs.optString("stage"), false);
    EditText skills = field("Skills", prefs.optString("skills"), false);
    EditText goal = field(
      "Learning objective",
      prefs.optString("objective"),
      false
    );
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
    CheckBox pc = first ? check("I have a computer with USB-A", false) : null;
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
        obj("count", 1, "confirmed", true)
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
      set(prefs, "reduce", reduce.isChecked());
      book.save("budget_recalculated");
      go("Today");
    });
  }

  void you() {
    title("You");
    body(
      prefs.optString("interests", "Your workshop") +
        " · " +
        money(prefs.optInt("budget", 100000))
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
    action("Save again", R.drawable.ic_confirm, () -> book.save("retry"));
    sub("Image credits");
    body(
      "Cropped from Wikimedia Commons. Arduino Uno - R3 by SparkFun Electronics (CC BY 2.0). Steel truss arch 8095 by Chris Light (CC BY-SA 4.0, crop shares this licence). Laptop Programmcode by Negative Space and Waterfalls in forest - Bidar by Anonymous0006 (CC0). Rover concept illustration."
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
    body(
      "Your workshop   /   " + money(prefs.optInt("budget", 100000)) + " budget"
    );
    if (projects.length() > 0) {
      int n = book.state.optInt("recent", projects.length() - 1);
      JSONObject x = projects.optJSONObject(n),
        p = pattern(x);
      sub("Continue building");
      sheet(x.optString("goal") + "\n" + progress(x, p) + "\n" + next(x, p));
      primary("Open workspace", () -> open(n));
      if (!p.isNull("bom")) body(
        "Parts to gather · " + e.quote(p, kit).summary()
      );
    } else art("rover", 190);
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
    ImageView photo = art(p.optString("image"), 146);
    photo.setTag(p.optString("id"));
    photo.setOnClickListener(v -> show(p.optString("id")));
    photo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    action(p.optString("title"), R.drawable.ic_blueprint, () ->
      show(p.optString("id"))
    );
    body(
      LEVELS[p.optInt("level")] +
        " · " +
        p.optInt("hours") +
        " h · " +
        m.quote().summary() +
        "\n" +
        m.why()
    );
  }

  void show(String id) {
    returnTo = book.route;
    book.preview = id;
    set(book.state, "last", id);
    book.save("blueprint_opened");
    View source = page.findViewWithTag(id);
    int[] start = new int[2];
    boolean shared =
      animate() &&
      source != null &&
      source.isShown() &&
      source.getLocalVisibleRect(new Rect());
    if (shared) source.getLocationInWindow(start);
    go("Blueprint");
    if (shared) {
      View target = page.findViewWithTag(id);
      target.post(() -> {
        int[] end = new int[2];
        target.getLocationInWindow(end);
        target.setTranslationY(start[1] - end[1]);
        target.setScaleY(146f / 166);
        target.animate().translationY(0).scaleY(1).setDuration(300).start();
      });
    }
  }

  void explore() {
    title("Explore");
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
    Runnable update = () -> {
      page = results;
      results.removeAllViews();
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
        card(m);
      }
      if (results.getChildCount() == 0) body(
        "No match. Try a shorter search or widen your filters."
      );
      if (animate()) {
        results.setTranslationY(dp(8));
        results.animate().translationY(0).setDuration(200).start();
      }
      page = outer;
      book.log("recommendation_evaluated");
    };
    primary("Show projects", () -> {
      filters.setVisibility(View.GONE);
      update.run();
    });
    add(results, 6);
    update.run();
  }

  void inventory() {
    title("My Kit");
    body("Only exact, confirmed working models count toward a build.");
    art("board", 112);
    List<String> ids = new ArrayList<>(),
      names = new ArrayList<>();
    for (Iterator<String> it = e.parts.keys(); it.hasNext(); ) {
      String k = it.next();
      ids.add(k);
      names.add(e.parts.optJSONObject(k).optString("name"));
    }
    ids.add("");
    names.add("Other equipment");
    Spinner type = choice("Model", names.toArray(new String[0]), 0);
    EditText other = field("Other equipment name or variant", "", false);
    EditText count = field("Quantity", "1", true),
      note = field("Condition and notes", "", false);
    CheckBox working = check("Confirmed working", true);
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
      set(
        kit,
        id,
        obj(
          "count",
          qty,
          "confirmed",
          working.isChecked(),
          "notes",
          str(note),
          "source",
          "manual"
        )
      );
      book.save("inventory_matched");
      go("Kit");
      scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    });
    sub("On your bench");
    if (kit.length() == 0) body(
      "Add equipment above. Saving the same model replaces its quantity."
    );
    for (Iterator<String> it = kit.keys(); it.hasNext(); ) {
      String id = it.next();
      JSONObject item = kit.optJSONObject(id);
      JSONObject part = e.parts.optJSONObject(id);
      sheet(
        (part == null
          ? id
          : part.optString("name") + " · " + part.optString("kind")) +
          " × " +
          item.optInt("count") +
          "\n" +
          (owned(kit, id) > 0 ? "Confirmed" : "Not counted") +
          " · " +
          item.optString("notes")
      );
      action("Edit quantity or condition", R.drawable.ic_settings, () -> {
        type.setSelection(part == null ? ids.size() - 1 : ids.indexOf(id));
        other.setText(part == null ? id.substring(7) : "");
        count.setText(item.optString("count"));
        note.setText(item.optString("notes"));
        working.setChecked(item.optBoolean("confirmed"));
        scroll.scrollTo(0, 0);
      });
    }
  }

  void idea() {
    title("Idea Studio");
    body(
      "Choose a pattern yourself or keep a manual plan. Custom requirements need your review."
    );
    EditText original = field("Your idea", "", false),
      goal = field("Goal", "", false),
      budget = field(
        "Budget in rupees",
        String.valueOf(prefs.optInt("budget", 100000) / 100),
        true
      ),
      hours = field("Hours", prefs.optString("hours", "8"), true),
      team = field("Team size", prefs.optString("team", "1"), true);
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
    Spinner pattern = choice(
      "Starting pattern",
      patterns.toArray(new String[0]),
      0
    );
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
      if (id.equals("uno") && contains(str(caps).replace("-", ""), "wifi")) {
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
    chooseIdea();
    sub("Workspaces");
    if (projects.length() == 0) body("Your first plan will live here.");
    for (int i = projects.length() - 1; i >= 0; i--) {
      int n = i;
      JSONObject x = projects.optJSONObject(i);
      action(
        x.optString("goal") + "\n" + progress(x, pattern(x)),
        R.drawable.ic_projects,
        () -> open(n)
      );
    }
  }

  void blueprint(JSONObject p, boolean preview) {
    if (preview) {
      art(p.optString("image"), 166).setTag(p.optString("id"));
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
    sub("Blueprint");
    body(p.optString("goal"));
    if (!p.has("bom")) return;
    sheet(p.optString("path") + "\n\n" + p.optString("target"));
    body(
      "Requires " +
        p.optString("skill") +
        " · " +
        p.optInt("hours") +
        " hours · " +
        p.optInt("team") +
        (p.optInt("team") == 1 ? " learner" : " learners")
    );
    var q = e.quote(p, kit);
    body("Estimated purchases · " + q.summary());
    sheet(p.optString("risk"));
    sub("Milestones");
    var steps = p.optJSONArray("steps");
    for (int i = 0; i < steps.length(); i++) body(
      i + 1 + "   " + steps.optString(i)
    );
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
        body(progress(x, p));
        sheet(next(x, p));
        primary("Continue build", () -> go("Build"));
        if (!manual) link(
          "Parts · " + q.summary(),
          R.drawable.ic_parts,
          "Parts"
        );
        if (hardware) link("Smart Swap", R.drawable.ic_swap, "Swap");
        if (id.equals("adder")) link(
          "Logic sandbox",
          R.drawable.ic_sandbox,
          "Sandbox"
        );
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
        }
      }
      case "Parts" -> {
        title("Parts");
        body("Illustrative INR estimates · not supplier quotes");
        sheet(
          "Known total " +
            money(q.due + q.saved) +
            "\nTo buy " +
            q.summary() +
            "\nAvoided " +
            money(q.saved) +
            "\nOptional " +
            money(q.extras) +
            (q.optionalUnknown ? " + unknown" : "")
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
        for (String line : q.lines) sheet(line);
        link("Edit My Kit", R.drawable.ic_kit, "Kit");
        if (hardware) link("Compare boards", R.drawable.ic_swap, "Swap");
      }
      case "Swap" -> {
        title("Smart Swap");
        body(
          "Both count over USB. Only ESP32 scans Wi-Fi. No direct board substitution."
        );
        String to = id.equals("uno") ? "esp" : "uno";
        JSONObject other = e.plans.get(to);
        for (JSONObject option : new JSONObject[] { p, other }) {
          String key = option.optString("id");
          JSONObject part = e.parts.optJSONObject(key);
          var price = e.quote(option, kit);
          sub(
            (option == p ? "Current · " : "Alternative · ") +
              part.optString("name")
          );
          sheet(
            (owned(kit, key) > 0 ? "Owned" : "Board required") +
              " · " +
              LEVELS[option.optInt("level")] +
              "\n" +
              part.optString("spec") +
              "\n" +
              option.optString("path") +
              "\n" +
              (key.equals("esp")
                ? "Female–male leads · Wi-Fi scan"
                : "Male–male leads · local only") +
              "\n" +
              price.summary() +
              "\n" +
              option.optString("risk")
          );
        }
        body("Known cost change · " + money(e.quote(other, kit).due - q.due));
        primary("Switch to " + (to.equals("uno") ? "Uno" : "ESP32"), () ->
          confirm(
            "Replace the wiring, cable, firmware and tests? " +
              (to.equals("uno")
                ? "Remove Wi-Fi scanning. "
                : "Add a Wi-Fi scan. ") +
              "Steps reset. Prior evidence stays labelled.",
            () -> {
              JSONObject changed = revision(
                x,
                to,
                x.optString("goal").equals(p.optString("goal"))
                  ? other.optString("goal")
                  : x.optString("goal"),
                x.optString("constraints") +
                  "\nScope changed to " +
                  other.optString("title") +
                  ". Review original requirements.",
                Instant.now().toString()
              );
              replace(changed);
            }
          )
        );
      }
      case "Revise" -> {
        title("Revise plan");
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
        body(progress(x, p));
        sheet(next(x, p));
        if (!manual) body(p.optString("risk"));
        if (x.optInt("done") < p.optJSONArray("steps").length()) primary(
          "Mark step complete",
          () -> {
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
            book.save("progress");
            go("Build");
          }
        );
        link("Record observation", R.drawable.ic_journal, "Journal");
        if (!manual) {
          sub("Code Studio");
          body(
            p.optString("target") +
              " · Editable starter. Review before running externally."
          );
          EditText code = field(
            p.optString("path"),
            x.optString("code", p.optString("code")),
            false
          );
          code.setTypeface(Typeface.MONOSPACE);
          code.setTextSize(14);
          action("Save snippet", R.drawable.ic_code, () -> {
            set(x, "code", str(code));
            book.save("snippet_saved");
            toast("Snippet updated for this revision.");
          });
          sub("Troubleshoot");
          action("Unexpected output", R.drawable.ic_trouble, () ->
            sheet(
              "1  Check the selected target · " +
                p.optString("target") +
                "\n2  " +
                p.optString("risk") +
                "\n3  Repeat the last milestone and record the difference."
            )
          );
        }
      }
      case "Journal", "Showcase" -> {
        title(route);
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
        } else sheet(summary.toString());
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
            sheet(entry);
            summary.append("\n").append(entry).append("\n");
          }
        }
        if (route.equals("Showcase")) action(
          "Copy portfolio text",
          R.drawable.ic_showcase,
          () -> {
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
        body("Change either input to inspect the two outputs.");
        CheckBox a = check("Input A", false),
          b = check("Input B", false);
        TextView out = text("", 24, INK);
        add(out, 20);
        CompoundButton.OnCheckedChangeListener update = (v, on) ->
          out.setText(
            "Sum " +
              (a.isChecked() ^ b.isChecked() ? 1 : 0) +
              " · Carry " +
              (a.isChecked() && b.isChecked() ? 1 : 0)
          );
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

  void lens() {
    title("Lens");
    body(
      "Local camera preview only. Recognition, AR and assembly checks are unavailable. Nothing is recorded."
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
    link("Camera and privacy settings", R.drawable.ic_settings, "You");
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
        body("Recognition and AR unavailable");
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
