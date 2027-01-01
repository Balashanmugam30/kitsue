package studio.kitsue;

import static studio.kitsue.Engine.*;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import androidx.core.view.ViewCompat;
import org.json.*;

/** Shared Spark materials and pilot compositions. */
final class Spark {

  static final int PAPER = 0xfffcfdfb,
    INK = 0xff182522,
    SUB = 0xff435e59,
    LAGOON = 0xff12666a,
    DARK = 0xff103f43,
    ICE = 0xffdef3ed,
    MINT = 0xffb7e4df,
    PEACH = 0xffffd0a8,
    CORE = 0xffff7838,
    MIST = 0xffe6f5f0,
    TRACK = 0xffdce9e4,
    SHELL = 0xffedf3f0,
    EMBER = 0xffaf4015;

  static int d(Context c, int n) {
    return Pulse.d(c, n);
  }

  static GradientDrawable surface(Context c, int r, int start, int end) {
    GradientDrawable shape = new GradientDrawable(
      GradientDrawable.Orientation.TL_BR,
      new int[] { start, end }
    );
    shape.setCornerRadius(d(c, r));
    shape.setStroke(Math.max(1, d(c, 1) / 2), 0x26285956);
    return shape;
  }

  static Drawable control(Context c, boolean accent) {
    GradientDrawable face = surface(
      c,
      accent ? 18 : 15,
      accent ? 0xffffa65c : 0xffffffff,
      accent ? 0xffff7737 : 0xffedf6f3
    );
    face.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
    LayerDrawable key = new LayerDrawable(new Drawable[] {
      surface(
        c,
        accent ? 18 : 15,
        accent ? 0xffcf5c1d : 0xffccddd9,
        accent ? 0xffb2400d : 0xffbacdca
      ),
      face,
    });
    key.setLayerInset(1, 0, 0, 0, d(c, accent ? 4 : 2));
    return new RippleDrawable(
      android.content.res.ColorStateList.valueOf(0x35103f43),
      key,
      null
    );
  }

  final MainActivity a;

  Spark(MainActivity owner) {
    a = owner;
  }

  int d(int n) {
    return a.dp(n);
  }

  void lift(View v, int level) {
    v.setElevation(d(level));
    if (android.os.Build.VERSION.SDK_INT >= 28) {
      v.setOutlineAmbientShadowColor(DARK);
      v.setOutlineSpotShadowColor(0xff225c55);
    }
  }

  TextView type(String s, int n, int color) {
    return a.text(s, n, color);
  }

  TextView head(String s, int n) {
    TextView h = type(s, n, INK);
    ViewCompat.setAccessibilityHeading(h, true);
    a.add(h, 6);
    return h;
  }

  TextView micro(String s) {
    TextView q = type(s, 12, LAGOON);
    q.setLetterSpacing(.055f);
    q.setTypeface(a.getResources().getFont(R.font.plex_mono));
    return q;
  }

  LinearLayout.LayoutParams weight() {
    return new LinearLayout.LayoutParams(0, -2, 1);
  }

  void space(LinearLayout row) {
    row.addView(new Space(a), weight());
  }

  void inset(View v, int dp) {
    v.setPadding(d(dp), d(dp), d(dp), d(dp));
  }

  Button mini(String title, int icon, Runnable action) {
    Button b = a.button(title, icon, false, action);
    b.setTextSize(14);
    b.setMinHeight(d(48));
    b.setCompoundDrawablePadding(d(6));
    inset(b, 10);
    b.setGravity(Gravity.CENTER);
    return b;
  }

  boolean narrow() {
    return (
      a.getResources().getConfiguration().screenWidthDp < 360 ||
      a.getResources().getConfiguration().fontScale > 1.18f
    );
  }

  int vh(int pct, int min, int max) {
    return Math.max(
      min,
      Math.min(
        max,
        (a.getResources().getConfiguration().screenHeightDp * pct) / 100
      )
    );
  }

  Button ghost(String title, int icon, Runnable run) {
    Button b = mini(title, icon, run);
    b.setBackground(
      new RippleDrawable(
        android.content.res.ColorStateList.valueOf(0x2012666a),
        null,
        surface(a, 16, PAPER, PAPER)
      )
    );
    b.setTextColor(DARK);
    return b;
  }

  Button tool(String hint, int icon, Runnable run) {
    Button b = ghost("", icon, run);
    b.setContentDescription(hint);
    b.setPadding(d(12), 0, d(12), 0);
    b.setMinimumWidth(d(48));
    b.setMinWidth(d(48));
    b.setCompoundDrawablePadding(0);
    b.setBackground(
      surface(a, 24, Pulse.solid(a) ? PAPER : 0xdcffffff, 0xf1e7f5f0)
    );
    lift(b, 2);
    return b;
  }

  void mast(boolean welcome) {
    LinearLayout row = a.row();
    if (!welcome) {
      ImageView logo = new ImageView(a);
      logo.setImageResource(R.drawable.spark_foreground);
      logo.setScaleX(1.62f);
      logo.setScaleY(1.62f);
      row.addView(logo, d(40), d(40));
    }
    row.addView(type("kitsue", 27, DARK));
    space(row);
    if (welcome) row.addView(
      ghost("Skip for now", 0, () -> {
        set(a.prefs, "started", true);
        a.book.save("onboarding_skipped");
        a.go("Today");
      })
    );
    else {
      Button lens = ghost("Lens", R.drawable.ic_lens, () -> a.go("Lens"));
      row.addView(lens);
      row.addView(
        tool("Preferences", R.drawable.ic_settings, () -> a.go("Preferences")),
        d(48),
        d(48)
      );
    }
    a.add(row, 0);
  }

  GradientDrawable deep(int radius) {
    GradientDrawable bg = surface(a, radius, 0xff237f7f, 0xff0a3035);
    bg.setStroke(d(1), 0x6734b0a3);
    return bg;
  }

  LinearLayout panel(int gap, int pad, boolean dark) {
    LinearLayout v = a.column();
    inset(v, pad);
    v.setBackground(dark ? deep(30) : surface(a, 28, 0xffffffff, 0xfff8fcf9));
    a.add(v, gap);
    lift(v, 5);
    return v;
  }

  void place(
    FrameLayout parent,
    View v,
    int width,
    int height,
    int gravity,
    int x,
    int y
  ) {
    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
      width < 0 ? width : d(width),
      height < 0 ? height : d(height),
      gravity
    );
    lp.setMargins(
      d(Math.max(0, x)),
      d(Math.max(0, y)),
      d(Math.max(0, -x)),
      d(Math.max(0, -y))
    );
    parent.addView(v, lp);
  }

  FrameLayout art(BenchArt.Mode mode, int height, int gap) {
    FrameLayout stage = new FrameLayout(a);
    stage.addView(new BenchArt(a, mode), -1, -1);
    a.add(stage, gap);
    stage.getLayoutParams().height = d(height);
    return stage;
  }

  ImageView object(String id, int size) {
    ImageView im = new ImageView(a);
    im.setScaleType(ImageView.ScaleType.FIT_CENTER);
    im.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    a.scene.photo(a.asset(id), size, im::setImageBitmap);
    return im;
  }

  void divider() {
    View edge = new View(a);
    edge.setBackgroundColor(0x24103f43);
    a.add(edge, 0);
    edge.getLayoutParams().height = Math.max(1, d(1) / 2);
  }

  TextView centered(String text, int size, int color, int gap) {
    TextView v = type(text, size, color);
    v.setGravity(Gravity.CENTER);
    a.add(v, gap);
    return v;
  }

  private LinearLayout opening;

  void beginLaunch() {
    if (opening != null) return;
    LinearLayout splash = a.column();
    splash.setGravity(Gravity.CENTER);
    splash.setBackground(
      new GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        new int[] { 0xfffff3e6, 0xffffdbb8, 0xfffcfdfb }
      )
    );
    int h = vh(33, 145, 255);
    FrameLayout center = new FrameLayout(a);
    center.addView(new BenchArt(a, BenchArt.Mode.ORBIT), -1, -1);
    Pip pip = new Pip(a, Pip.Mood.WELCOME);
    place(center, pip, (h * 3) / 4, (h * 3) / 4, Gravity.CENTER, 0, -h / 13);
    splash.addView(center, -1, d(h));
    TextView word = type("kitsue", 43, DARK);
    word.setGravity(Gravity.CENTER);
    splash.addView(word);
    a.root.addView(splash, -1, -1);
    opening = splash;
    a.scene.setVisibility(View.INVISIBLE);
    splash.setImportantForAccessibility(
      View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    );
    if (!a.animate()) return;
    center.setScaleX(.82f);
    center.setScaleY(.82f);
    center
      .animate()
      .scaleX(1)
      .scaleY(1)
      .setDuration(360)
      .setInterpolator(new android.view.animation.OvershootInterpolator(.9f))
      .start();
    word.setTranslationY(d(16));
    word.animate().translationY(0).setDuration(280).start();
  }

  // Keep the launch scene mounted while the notebook resolves. Recovery never waits.
  void finishLaunch(boolean motion) {
    LinearLayout splash = opening;
    if (splash == null) return;
    opening = null;
    Runnable clear = () -> {
      if (splash.getParent() != a.root) return;
      a.scene.setVisibility(View.VISIBLE);
      a.scroll.setVisibility(View.VISIBLE);
      a.root.removeView(splash);
    };
    if (!motion) {
      clear.run();
      return;
    }
    // Avoid compositing a second full screen behind the animated launch surface.
    a.scroll.setVisibility(View.INVISIBLE);
    splash.setOnClickListener(v -> clear.run());
    splash.postOnAnimation(() -> splash.postDelayed(clear, 400));
  }

  void welcome() {
    mast(true);
    int height = vh(47, 238, 405);
    FrameLayout hero = art(BenchArt.Mode.ORBIT, height, vh(3, 6, 30));
    int w = Math.min(
      a.getResources().getConfiguration().screenWidthDp - 44,
      height
    );
    Pip pip = new Pip(a, Pip.Mood.WAVE, true);
    place(
      hero,
      pip,
      (w * 85) / 100,
      (w * 85) / 100,
      Gravity.CENTER,
      0,
      -w / 11
    );
    ImageView gears = object("gears", 94);
    gears.setRotation(16);
    place(
      hero,
      gears,
      w / 4,
      w / 4,
      Gravity.START | Gravity.TOP,
      1,
      height / 7
    );
    ImageView chip = object("esp", 102);
    chip.setRotation(35);
    place(
      hero,
      chip,
      w / 4,
      w / 4,
      Gravity.BOTTOM | Gravity.END,
      0,
      -height / 6
    );
    if (a.animate()) {
      pip.setTranslationY(-d(12));
      pip
        .animate()
        .translationY(0)
        .setDuration(360)
        .setInterpolator(
          new android.view.animation.OvershootInterpolator(1.25f)
        )
        .start();
      chip.animate().rotation(17).setDuration(500).start();
    }
    hero.setOnClickListener(v -> {
      pip.react(Pip.Mood.HAPPY);
      pip.postDelayed(() -> {
        if (pip.isAttachedToWindow()) pip.react(Pip.Mood.WAVE);
      }, 1650);
    });
    hero.setContentDescription("Say hello to Pip");
    hero.setFocusable(true);
    TextView title = centered("Small parts.\nBig ideas.", 43, INK, 7);
    ViewCompat.setAccessibilityHeading(title, true);
    centered("Build your first project with Pip.", 17, SUB, 12);
  }

  void stageToday(String key, boolean fresh) {
    boolean shortScreen =
      a.getResources().getConfiguration().screenHeightDp < 500;
    int h = shortScreen ? 100 : vh(fresh ? 26 : narrow() ? 20 : 25, 132, 232);
    FrameLayout stage = art(BenchArt.Mode.BENCH, h, 2);
    int width = Math.min(
      550,
      a.getResources().getConfiguration().screenWidthDp - 48
    );
    int obj = Math.min((int) (width * .7f), (h * 5) / 4);
    ImageView board = object(key, obj);
    place(
      stage,
      board,
      obj,
      h,
      Gravity.CENTER_VERTICAL | Gravity.END,
      shortScreen ? -width / 2 + obj : -width / 33,
      0
    );
    int side = Math.min((h * 7) / 10, (width * 43) / 100);
    Pip pip = new Pip(a, fresh ? Pip.Mood.WAVE : Pip.Mood.CURIOUS);
    place(
      stage,
      pip,
      side,
      side,
      Gravity.BOTTOM | Gravity.START,
      shortScreen ? width / 2 - side - 13 : 0,
      -h / 19
    );
  }

  int recent() {
    return Math.max(
      0,
      Math.min(
        a.projects.length() - 1,
        a.book.state.optInt("recent", a.projects.length() - 1)
      )
    );
  }

  void direct(int n, String route) {
    a.book.index = n;
    a.go(route);
  }

  void steps(JSONObject x, JSONObject p) {
    int count = p.optJSONArray("steps").length();
    int done = x.optInt("done");
    LinearLayout row = a.row();
    a.add(row, 4);
    for (int i = 0; i < count; i++) {
      View seg = new View(a);
      seg.setBackground(
        surface(
          a,
          6,
          i < done ? 0xff47b1ae : i == done ? 0xffffa15b : 0xffdcebe6,
          i < done ? LAGOON : i == done ? CORE : 0xffdcebe6
        )
      );
      LinearLayout.LayoutParams lp = weight();
      lp.height = d(7);
      if (i > 0) lp.setMarginStart(d(4));
      row.addView(seg, lp);
      if (i == done - 1 && a.animate()) {
        seg.setScaleX(.1f);
        seg.setPivotX(0);
        seg.animate().scaleX(1).setDuration(220);
      }
    }
  }

  void sheet(String title, String[] entries) {
    android.app.Dialog dialog = new android.app.Dialog(a);
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    LinearLayout body = a.column();
    body.setPadding(d(23), d(12), d(23), d(32));
    body.setBackground(surface(a, 32, PAPER, 0xffecf6f2));
    LinearLayout header = a.row();
    TextView name = type(title, 23, INK);
    ViewCompat.setAccessibilityHeading(name, true);
    header.addView(name, weight());
    header.addView(
      tool("Close details", R.drawable.ic_close, dialog::dismiss),
      d(48),
      d(48)
    );
    body.addView(header);
    ScrollView sc = new ScrollView(a);
    LinearLayout lines = a.column();
    sc.addView(lines);
    body.addView(sc, new LinearLayout.LayoutParams(-1, -2));
    for (String item : entries) {
      TextView text = type(item, 16, INK);
      text.setPadding(0, d(14), 0, d(14));
      lines.addView(text, -1, -2);
      View rule = new View(a);
      rule.setBackgroundColor(TRACK);
      lines.addView(rule, -1, d(1));
    }
    dialog.setContentView(body);
    dialog.setCanceledOnTouchOutside(true);
    Window window = dialog.getWindow();
    window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    window.setGravity(Gravity.BOTTOM);
    window.setDimAmount(.32f);
    window.setWindowAnimations(0);
    dialog.show();
    window.setLayout(
      Math.min(a.getResources().getDisplayMetrics().widthPixels, d(580)),
      -2
    );
    if (a.animate()) {
      body.setTranslationY(d(64));
      body.animate().translationY(0).setDuration(230).start();
    }
  }

  void routeMap(JSONObject x, JSONObject p) {
    JSONArray steps = p.optJSONArray("steps");
    int done = x.optInt("done");
    String[] entries = new String[steps.length()];
    for (int i = 0; i < entries.length; i++) entries[i] =
      (i < done ? "✓  " : i == done ? "Next   " : "") +
      (i + 1) +
      ".  " +
      steps.optString(i);
    sheet("Build steps · rev " + x.optInt("rev"), entries);
  }

  String name(JSONObject x, JSONObject p) {
    return p.has("bom") ? p.optString("title") : x.optString("goal");
  }

  void today() {
    mast(false);
    if (a.projects.length() == 0) {
      head("What will you build?", 36);
      stageToday("uno", true);
      a.primary("Find an idea", () -> a.go("Explore"));
      a.add(ghost("I have an idea", R.drawable.ic_idea, () -> a.go("Idea")), 6);
      a.sub("Try a starter project");
      var matches = a.e.rank(a.prefs, a.kit);
      for (int i = 0; i < Math.min(2, matches.size()); i++) result(
        matches.get(i)
      );
      return;
    }
    int n = recent();
    JSONObject x = a.projects.optJSONObject(n),
      p = a.pattern(x);
    int count = p.optJSONArray("steps").length(),
      done = x.optInt("done");
    boolean complete = done >= count;
    if (
      !narrow() && a.getResources().getConfiguration().screenHeightDp >= 640
    ) a.add(micro("TODAY"), 19);
    head(name(x, p), 35);
    stageToday(p.optString("id"), false);
    LinearLayout parent = a.page;
    a.page = panel(0, 18, false);
    LinearLayout line = a.row();
    line.addView(
      micro(
        complete ? "ALL STEPS COMPLETE" : "STEP " + (done + 1) + " OF " + count
      ),
      weight()
    );
    Button map = ghost("All steps", R.drawable.ic_menu, () -> routeMap(x, p));
    line.addView(map);
    a.add(line, 0);
    steps(x, p);
    head(a.next(x, p), 20);
    a.primary(complete ? "Review showcase" : "Continue build", () ->
      direct(n, complete ? "Showcase" : "Build")
    );
    a.page = parent;
    Button open = ghost("Open workspace", R.drawable.ic_projects, () ->
      a.open(n)
    );
    a.add(open, 8);
    LinearLayout list = a.page;
    a.page = a.fold("Quick tools", R.drawable.ic_kit, false);
    if (p.has("bom")) a.action("Parts", R.drawable.ic_parts, () ->
      direct(n, "Parts")
    );
    a.link("My Kit", R.drawable.ic_kit, "Kit");
    a.action("Lab", R.drawable.ic_lab, () -> direct(n, "Lab"));
    a.chooseIdea();
    String last = a.book.state.optString("last");
    if (a.e.plans.containsKey(last)) a.action(
      "Last opened · " + a.e.plans.get(last).optString("title"),
      R.drawable.ic_blueprint,
      () -> a.show(last)
    );
    a.page = list;
  }

  void slot(LinearLayout line, String name, int icon, Runnable go) {
    line.addView(ghost(name, icon, go), weight());
  }

  void rowLink(String title, String meta, String key, Runnable open) {
    LinearLayout line = a.row();
    line.setPadding(0, d(10), 0, d(10));
    ImageView img = object(key, 75);
    line.addView(img, d(71), d(62));
    LinearLayout copy = a.column();
    copy.setPadding(d(12), 0, d(4), 0);
    line.addView(copy, weight());
    TextView label = type(title, 18, INK);
    copy.addView(label);
    if (!meta.isEmpty()) copy.addView(type(meta, 14, SUB));
    ImageView end = new ImageView(a);
    end.setImageResource(R.drawable.ic_arrow);
    end.setColorFilter(LAGOON);
    line.addView(end, d(21), d(21));
    clickable(line, title + ", " + meta, open);
    a.add(line, 0);
    divider();
  }

  void clickable(LinearLayout line, String label, Runnable action) {
    line.setContentDescription(label);
    line.setFocusable(true);
    line.setOnClickListener(v -> action.run());
    line.setBackgroundResource(android.R.drawable.list_selector_background);
    line.setAccessibilityDelegate(
      new View.AccessibilityDelegate() {
        @Override
        public void onInitializeAccessibilityNodeInfo(
          View host,
          android.view.accessibility.AccessibilityNodeInfo info
        ) {
          super.onInitializeAccessibilityNodeInfo(host, info);
          info.setClassName(Button.class.getName());
        }
      }
    );
  }

  void result(Engine.Match m) {
    JSONObject p = m.plan();
    String name = p.optString("title"),
      id = p.optString("id");
    boolean first =
      a.book.route.equals("Explore") && a.page.getChildCount() == 0;
    LinearLayout line = a.row();
    a.add(line, first ? 7 : 0);
    int size = first ? 128 : 80;
    ImageView img = object(id, size);
    Runnable open = () -> {
      int[] xy = new int[2];
      img.getLocationInWindow(xy);
      a.originY = xy[1];
      a.show(id);
    };
    LinearLayout copy = a.column();
    int fg = first ? PAPER : INK;
    if (first) {
      line.setBackground(deep(28));
      lift(line, 5);
      line.setPadding(d(19), d(24), d(8), d(22));
      line.setMinimumHeight(d(178));
      TextView tag = micro(
        p.optString("domain").toUpperCase(java.util.Locale.ROOT)
      );
      tag.setTextColor(0xffaaeade);
      copy.addView(tag);
    } else {
      line.setPadding(0, d(14), 0, d(14));
      line.addView(img, d(76), d(70));
      copy.setPadding(d(10), 0, 0, 0);
    }
    line.addView(copy, weight());
    TextView title = type(name, first ? 26 : 18, fg);
    title.setPadding(0, d(3), 0, d(4));
    copy.addView(title);
    copy.addView(
      type(
        MainActivity.LEVELS[p.optInt("level")] +
          "  ·  " +
          p.optInt("hours") +
          " h",
        14,
        first ? MINT : SUB
      )
    );
    String details = a.studio.details(m);
    if (first) {
      TextView cta = type("View project  →", 16, 0xffffc290);
      a.setWeight(cta, 675);
      cta.setPadding(0, d(14), 0, 0);
      copy.addView(cta);
      line.addView(img, d(narrow() ? 95 : 128), d(124));
    } else {
      Button why = ghost("", R.drawable.ic_idea, () ->
        sheet("Why this project?", new String[] { m.why(), details })
      );
      why.setContentDescription("Why " + name + "?");
      why.setPadding(d(12), 0, d(12), 0);
      line.addView(why, d(48), d(48));
    }
    line.setFocusable(true);
    line.setOnClickListener(v -> open.run());
    line.setOnLongClickListener(v -> {
      sheet(name, new String[] { m.why(), details });
      return true;
    });
    if (first) {
      Button why = ghost("Why this pick?", R.drawable.ic_idea, () ->
        sheet(name, new String[] { m.why(), details })
      );
      a.add(why, 1);
    } else divider();
  }

  void workshop() {
    LinearLayout bar = a.row();
    TextView heading = type("My workshop", 33, INK);
    ViewCompat.setAccessibilityHeading(heading, true);
    bar.addView(heading, weight());
    bar.addView(
      tool("Preferences", R.drawable.ic_settings, () -> a.go("Preferences")),
      d(48),
      d(48)
    );
    a.add(bar, 5);
    int n = recent();
    boolean has = a.projects.length() > 0;
    if (has) {
      JSONObject x = a.projects.optJSONObject(n),
        p = a.pattern(x);
      int done = x.optInt("done"),
        count = p.optJSONArray("steps").length();
      LinearLayout parent = a.page;
      a.page = panel(19, 20, true);
      LinearLayout line = a.row();
      LinearLayout copy = a.column();
      TextView top = micro("IN PROGRESS");
      top.setTextColor(MINT);
      if (done >= count) top.setText("STEPS COMPLETE");
      copy.addView(top);
      TextView title = type(name(x, p), 26, PAPER);
      title.setPadding(0, d(8), 0, 0);
      copy.addView(title);
      line.addView(copy, weight());
      FrameLayout dial = new FrameLayout(a);
      dial.addView(
        new BenchArt(a, BenchArt.Mode.SCALE, done / (float) Math.max(1, count)),
        -1,
        -1
      );
      TextView value = type(done + "/" + count, 21, PAPER);
      value.setGravity(Gravity.CENTER);
      dial.addView(value, -1, -1);
      dial.setContentDescription(a.progress(x, p));
      int side = d(narrow() ? 87 : 108);
      line.addView(dial, side, side);
      a.add(line, 0);
      a.primary("Resume project", () -> a.open(n));
      a.page = parent;
      if (p.has("bom")) a.add(
        ghost(
          "Parts · " + a.e.quote(p, a.kit).summary(),
          R.drawable.ic_parts,
          () -> direct(n, "Parts")
        ),
        7
      );
    } else {
      stageToday("tray", true);
      a.primary("Find an idea", () -> a.go("Explore"));
    }
    LinearLayout saved = a.column();
    rowLink("My projects", a.projects.length() + " saved", "notes", () -> {
      boolean show = saved.getVisibility() == View.GONE;
      saved.setVisibility(show ? View.VISIBLE : View.GONE);
      if (show) a.scroll.post(() ->
        a.scroll.smoothScrollTo(0, saved.getTop() - d(65))
      );
    });
    a.add(saved, 0);
    LinearLayout parent = a.page;
    a.page = saved;
    if (!has) a.body("No projects saved.");
    for (int i = a.projects.length() - 1; i >= 0; i--) {
      int j = i;
      JSONObject x = a.projects.optJSONObject(i);
      a.action(
        x.optString("goal") + "\n" + a.progress(x, a.pattern(x)),
        R.drawable.ic_projects,
        () -> a.open(j)
      );
    }
    a.page = parent;
    saved.setVisibility(View.GONE);
    rowLink("My Kit", a.kit.length() + " items", "tray", () -> a.go("Kit"));
    rowLink("Lab", "7 simulations", "pulse", () -> {
      if (has) direct(n, "Lab");
      else a.toast("Create a project to save lab observations.");
    });
    rowLink("Lens", "Scan a part", "optic", () -> a.go("Lens"));
    if (has) a.add(
      ghost("Find an idea", R.drawable.ic_explore, () -> a.go("Explore")),
      7
    );
    a.add(ghost("I have an idea", R.drawable.ic_idea, () -> a.go("Idea")), 3);
  }

  void guidance(String s, Pip.Mood mood) {
    LinearLayout line = a.row();
    line.setBackground(surface(a, 20, 0xffeaf8f2, 0xffd7eee9));
    line.addView(new Pip(a, mood), d(68), d(68));
    TextView t = type(s, 16, DARK);
    a.setWeight(t, 640);
    t.setPadding(0, d(9), d(12), d(9));
    line.addView(t, weight());
    a.add(line, 13);
  }

  void saved(LinearLayout destination, boolean finished) {
    FrameLayout stage = destination.findViewWithTag("technicalStage");
    if (stage == null) return;
    Pip badge = new Pip(a, finished ? Pip.Mood.CELEBRATION : Pip.Mood.SUCCESS);
    stage.addView(
      badge,
      new FrameLayout.LayoutParams(d(88), d(88), Gravity.BOTTOM | Gravity.END)
    );
    stage.announceForAccessibility("Step saved");
    stage.postDelayed(() -> stage.removeView(badge), 2450);
  }

  void comparison(
    JSONObject current,
    JSONObject other,
    int delta,
    boolean unpriced
  ) {
    LinearLayout pair = a.row();
    a.add(pair, 12);
    pair.setBackground(surface(a, 29, 0xffebf7f4, 0xffc3e9df));
    pair.setPadding(d(6), d(9), d(6), d(12));
    Button[] options = new Button[2];
    ImageView[] boards = new ImageView[2];
    TextView detail = type("", 15, SUB);
    Pip pip = new Pip(a, Pip.Mood.THINKING);
    for (int i = 0; i < 2; i++) {
      int ix = i;
      JSONObject p = i == 0 ? current : other;
      String key = p.optString("id");
      LinearLayout col = a.column();
      col.setGravity(Gravity.CENTER);
      inset(col, 5);
      pair.addView(col, weight());
      col.addView(micro(i == 0 ? "CURRENT" : "ALTERNATIVE"));
      boards[i] = object(key, 166);
      col.addView(boards[i], -1, d(111));
      Button button = mini(key.equals("uno") ? "Uno R3" : "ESP32", 0, () -> {
        for (int k = 0; k < 2; k++) {
          boolean on = ix == k;
          options[k].setSelected(on);
          options[k].setBackground(on ? deep(16) : surface(a, 16, PAPER, MIST));
          options[k].setTextColor(on ? PAPER : DARK);
          if (a.animate()) boards[k]
            .animate()
            .scaleX(on ? 1.05f : .88f)
            .scaleY(on ? 1.05f : .88f)
            .setDuration(210)
            .start();
        }
        detail.setText(
          (owned(a.kit, key) > 0 ? "Owned" : "Needed") +
            "  ·  " +
            a.e.parts.optJSONObject(key).optString("spec") +
            "\n" +
            Advisor.join(p.optJSONArray("pins"))
        );
        pip.react(ix == 0 ? Pip.Mood.THINKING : Pip.Mood.CURIOUS);
      });
      options[i] = button;
      col.addView(button, -1, d(49));
      boards[i].setOnClickListener(v -> button.performClick());
      TextView price = type(money(a.e.quote(p, a.kit).due), 22, DARK);
      price.setPadding(0, d(7), 0, 0);
      col.addView(price);
    }
    options[0].callOnClick();
    LinearLayout line = a.row();
    line.addView(pip, d(68), d(68));
    line.addView(detail, weight());
    a.add(line, 9);
    divider();
    LinearLayout summary = a.row();
    summary.addView(type("Known cost change", 16, SUB), weight());
    summary.addView(
      type(
        (delta > 0 ? "+" : "") + money(delta),
        24,
        delta > 0 ? EMBER : LAGOON
      )
    );
    a.add(summary, 14);
    if (unpriced) a.body("Some items are unpriced. Compare before buying.");
    a.body("Switching changes the wiring, cable and firmware.");
  }

  void build(JSONObject x, JSONObject p) {
    int step = x.optInt("done"),
      count = p.optJSONArray("steps").length();
    LinearLayout info = a.row();
    TextView title = type(p.optString("title"), 18, INK);
    info.addView(title, weight());
    info.addView(
      ghost(
        step < count ? "Step " + (step + 1) + " / " + count : "Review",
        R.drawable.ic_menu,
        () -> routeMap(x, p)
      )
    );
    a.add(info, 6);
    steps(x, p);
    int h = vh(27, 181, 248);
    FrameLayout stage = art(BenchArt.Mode.PRINT, h, 19);
    stage.setTag("technicalStage");
    stage.setBackground(deep(26));
    stage.setClipToOutline(true);
    String key = p.optString("id");
    String subject =
      step == 2 && (key.equals("uno") || key.equals("esp")) ? "code" : key;
    ImageView project = object(subject, 318);
    place(
      stage,
      project,
      Math.min(325, a.getResources().getConfiguration().screenWidthDp - 94),
      h - 30,
      Gravity.CENTER,
      0,
      0
    );
    if ((key.equals("uno") || key.equals("esp")) && step == 0) {
      TextView tag = micro(key.equals("uno") ? "UNO R3" : "ESP32");
      tag.setTextColor(MINT);
      place(stage, tag, -2, -2, Gravity.BOTTOM | Gravity.START, 14, -12);
    }
    TextView task = head(a.next(x, p), 24);
    ((LinearLayout.LayoutParams) task.getLayoutParams()).topMargin = d(21);
    if (step == count) guidance(
      "Review your evidence before sharing.",
      Pip.Mood.ENCOURAGEMENT
    );
  }

  void risk(String message) {
    TextView caution = type(message, 15, 0xff66371c);
    caution.setPadding(d(13), d(11), d(14), d(11));
    caution.setBackground(surface(a, 16, 0xfffff4dc, 0xffffe9d5));
    Drawable icon = a.getDrawable(R.drawable.ic_warning).mutate();
    icon.setTint(EMBER);
    caution.setCompoundDrawablePadding(d(10));
    caution.setCompoundDrawablesRelativeWithIntrinsicBounds(
      icon,
      null,
      null,
      null
    );
    a.add(caution, 14);
  }
}
