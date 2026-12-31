package studio.kitsue;

import static studio.kitsue.Engine.*;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import androidx.core.view.ViewCompat;
import org.json.*;

/** The pilot is limited to the eight owner-review destinations. */
final class Spark {

  static final int PAPER = 0xfffcfdfb,
    INK = 0xff182522,
    SUB = 0xff435e59,
    LAGOON = 0xff12666a,
    DARK = 0xff103f43,
    ICE = 0xffdef3ed,
    MINT = 0xffb7e4df,
    PEACH = 0xffffd0a8,
    CORE = 0xffff7838;

  static boolean pilot(String route) {
    return switch (route) {
      case "Welcome", "Today", "Explore", "Projects", "Swap", "Build" -> true;
      default -> false;
    };
  }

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

  void mast(boolean welcome) {
    LinearLayout row = a.row();
    ImageView logo = new ImageView(a);
    logo.setImageResource(R.drawable.spark_foreground);
    logo.setScaleX(1.55f);
    logo.setScaleY(1.55f);
    row.addView(logo, d(43), d(43));
    row.addView(type("kitsue", 25, DARK));
    space(row);
    if (welcome) {
      Button b = mini("Skip for now", 0, () -> {
        set(a.prefs, "started", true);
        a.book.save("onboarding_skipped");
        a.go("Today");
      });
      b.setBackgroundColor(Color.TRANSPARENT);
      b.setTextColor(DARK);
      row.addView(b);
    } else {
      Button lens = mini("Lens", R.drawable.ic_lens, () -> a.go("Lens"));
      if (!"Projects".equals(a.book.route)) row.addView(lens);
      Button settings = mini("", R.drawable.ic_settings, () ->
        a.go("Preferences")
      );
      settings.setContentDescription("Preferences");
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
        d(48),
        d(48)
      );
      lp.setMarginStart(d(9));
      settings.setPadding(d(12), 0, d(12), 0);
      row.addView(settings, lp);
    }
    a.add(row, 0);
  }

  void welcome() {
    mast(true);
    FrameLayout hero = new FrameLayout(a);
    hero.setBackground(surface(a, 38, 0xffffebd1, 0xffffbd91));
    lift(hero, 9);
    a.add(hero, 26);
    int height = Math.min(
      335,
      Math.max(
        192,
        (a.getResources().getConfiguration().screenHeightDp * 35) / 100
      )
    );
    hero.getLayoutParams().height = d(height);
    Pip pip = new Pip(a, Pip.Mood.WAVE);
    hero.addView(pip, -1, -1);
    hero.setClipToOutline(true);
    for (int i = 0; i < 3; i++) {
      int[] icons = {
        R.drawable.ic_code,
        R.drawable.ic_lab,
        R.drawable.ic_parts,
      };
      ImageView v = new ImageView(a);
      v.setImageResource(icons[i]);
      v.setColorFilter(i == 1 ? 0xffa04112 : LAGOON);
      inset(v, 10);
      v.setRotation(i == 0 ? -18 : i == 1 ? 12 : 19);
      v.setBackground(surface(a, 14, 0xfffffcf3, 0xffffecda));
      lift(v, 4);
      FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
        d(42),
        d(42),
        (i == 1 ? Gravity.END : Gravity.START) | Gravity.TOP
      );
      lp.setMargins(
        d(i == 2 ? 12 : 29),
        d(i == 2 ? (height * 57) / 100 : i == 1 ? 20 : 43),
        d(31),
        0
      );
      hero.addView(v, lp);
    }
    TextView badge = micro("ON DEVICE   /   OFFLINE");
    badge.setBackground(surface(a, 17, PAPER, 0xfff4fffd));
    badge.setPadding(d(14), d(10), d(14), d(10));
    lift(badge, 12);
    LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(-2, -2);
    b.topMargin = -d(19);
    b.setMarginStart(d(15));
    a.page.addView(badge, b);
    head("Make something\nreal.", 42);
    a.body(
      "Find a project, plan with parts you own and build one step at a time."
    );
  }

  FrameLayout stage(String id, boolean character, int height) {
    FrameLayout stage = new FrameLayout(a);
    stage.setTag("technicalStage");
    stage.setBackground(surface(a, 26, 0xfff7fffa, 0xffa9ded7));
    stage.setClipToOutline(true);
    lift(stage, 5);
    boolean board =
      a.asset(id) == R.drawable.uno_studio || a.asset(id) == R.drawable.esp;
    ObjectStage art = new ObjectStage(a, id, height);
    stage.addView(art, -1, -1);
    if (character) {
      if (board) {
        art.floating = true;
        art.setBackground(null);
        art.setTranslationX(d(57));
        art.setScaleX(.82f);
        art.setScaleY(.82f);
      }
      Pip pip = new Pip(a, Pip.Mood.CURIOUS);
      int side = Math.min(
        height + 4,
        (a.getResources().getConfiguration().screenWidthDp * 42) / 100
      );
      FrameLayout.LayoutParams pose = new FrameLayout.LayoutParams(
        d(side),
        d(side),
        Gravity.START | Gravity.BOTTOM
      );
      stage.addView(pip, pose);
    }
    a.add(stage, 14);
    stage.getLayoutParams().height = d(height);
    return stage;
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
    a.add(row, 12);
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
      if (i < done && a.animate()) {
        seg.setScaleX(.1f);
        seg.setPivotX(0);
        seg.animate().scaleX(1).setDuration(220);
      }
    }
  }

  void today() {
    mast(false);
    if (a.projects.length() == 0) {
      stage("uno", true, 211);
      head("What will you build?", 34);
      a.body("Choose a guided project or start with an idea of your own.");
      a.chooseIdea();
      a.sub("Selected for you");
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
    stage(p.optString("id"), true, 180);
    a.add(micro(complete ? "STEPS COMPLETE" : "ACTIVE PROJECT"), 19);
    head(p.has("bom") ? p.optString("title") : x.optString("goal"), 31);
    steps(x, p);
    LinearLayout line = a.row();
    line.addView(type(a.progress(x, p), 14, SUB), weight());
    Button open = mini("Open workspace", 0, () -> a.open(n));
    open.setBackgroundColor(Color.TRANSPARENT);
    open.setTextColor(LAGOON);
    line.addView(open);
    a.add(line, 1);
    LinearLayout parent = a.page,
      box = a.column();
    box.setBackground(surface(a, 23, 0xfffff8ed, 0xffffddbf));
    inset(box, 16);
    lift(box, 5);
    a.add(box, 0);
    a.page = box;
    a.add(
      micro(
        complete
          ? "FINAL REVIEW"
          : "NEXT STEP   /   " + (done + 1) + " OF " + count
      ),
      0
    );
    head(a.next(x, p), 19);
    a.primary(complete ? "Review showcase" : "Continue build", () ->
      direct(n, complete ? "Showcase" : "Build")
    );
    a.page = parent;
    a.sub("Workshop shortcuts");
    LinearLayout shortcuts = a.row();
    a.add(shortcuts, 9);
    if (p.has("bom")) slot(shortcuts, "Parts", R.drawable.ic_parts, () ->
      direct(n, "Parts")
    );
    slot(shortcuts, "My Kit", R.drawable.ic_kit, () -> a.go("Kit"));
    slot(shortcuts, "Lab", R.drawable.ic_lab, () -> direct(n, "Lab"));
    a.chooseIdea();
    if (a.e.plans.containsKey(a.book.state.optString("last"))) {
      String id = a.book.state.optString("last");
      a.action(
        "Last opened · " + a.e.plans.get(id).optString("title"),
        R.drawable.ic_blueprint,
        () -> a.show(id)
      );
    }
  }

  void slot(LinearLayout line, String name, int icon, Runnable go) {
    LinearLayout.LayoutParams lp = weight();
    if (line.getChildCount() > 0) lp.setMarginStart(d(7));
    line.addView(mini(name, icon, go), lp);
  }

  void result(Engine.Match m) {
    var p = m.plan();
    String id = p.optString("id");
    LinearLayout line = a.row();
    line.setBackground(surface(a, 22, 0xffffffff, 0xfff9fcfa));
    inset(line, 12);
    lift(line, 2);
    a.add(line, 11);
    ObjectStage image = new ObjectStage(a, id, 82);
    line.addView(image, d(79), d(84));
    image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    LinearLayout content = a.column();
    content.setPadding(d(12), 0, 0, 0);
    line.addView(content, weight());
    TextView category = micro(
      p.optString("domain").toUpperCase(java.util.Locale.ROOT)
    );
    content.addView(category);
    Runnable open = () -> {
      int[] xy = new int[2];
      image.getLocationInWindow(xy);
      a.originY = xy[1];
      a.show(id);
    };
    Button title = mini(p.optString("title"), 0, open);
    title.setBackgroundColor(Color.TRANSPARENT);
    title.setPadding(0, 0, 0, 0);
    title.setGravity(Gravity.CENTER_VERTICAL);
    title.setTextSize(18);
    title.setTypeface(a.styled(1));
    title.setFontVariationSettings("'wght' 700");
    content.addView(title, -1, -2);
    content.addView(type(a.studio.details(m), 14, SUB));
    line.setOnClickListener(v -> open.run());
    line.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    Button more = mini("", R.drawable.ic_idea, () ->
      new android.app.AlertDialog.Builder(a)
        .setTitle("Why this project?")
        .setMessage(m.why())
        .setPositiveButton("Close", null)
        .show()
    );
    more.setContentDescription("Why " + p.optString("title") + "?");
    more.setBackgroundColor(Color.TRANSPARENT);
    more.setPadding(d(12), 0, d(12), 0);
    line.addView(more, d(48), d(48));
  }

  void workshop() {
    mast(false);
    head("Workshop", 34);
    int n = recent();
    if (a.projects.length() > 0) {
      JSONObject x = a.projects.optJSONObject(n),
        p = a.pattern(x);
      LinearLayout parent = a.page,
        box = a.column();
      box.setBackground(surface(a, 24, 0xfff6fffc, 0xffcce8e4));
      inset(box, 16);
      a.add(box, 14);
      lift(box, 6);
      a.page = box;
      a.add(micro(a.progress(x, p).toUpperCase(java.util.Locale.ROOT)), 0);
      LinearLayout row = a.row();
      a.add(row, 6);
      row.addView(
        type(
          p.has("bom") ? p.optString("title") : x.optString("goal"),
          24,
          INK
        ),
        weight()
      );
      row.addView(new ObjectStage(a, p.optString("id"), 84), d(93), d(84));
      steps(x, p);
      if (p.has("bom")) {
        var q = a.e.quote(p, a.kit);
        a.action("To gather · " + q.summary(), R.drawable.ic_parts, () ->
          direct(n, "Parts")
        );
      }
      a.primary("Resume project", () -> a.open(n));
      a.page = parent;
    } else {
      stage("uno", true, 155);
      a.body("Start a project to unlock build and lab tools.");
    }
    LinearLayout row = a.row();
    a.add(row, 16);
    LinearLayout saved = a.column();
    tile(
      row,
      "My projects",
      a.projects.length() + " saved",
      R.drawable.ic_projects,
      () -> {
        boolean show = saved.getVisibility() == View.GONE;
        saved.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) a.scroll.post(() ->
          a.scroll.smoothScrollTo(0, saved.getTop() - d(50))
        );
      },
      0xffe9f6f2
    );
    tile(
      row,
      "My Kit",
      a.kit.length() + " items",
      R.drawable.ic_kit,
      () -> a.go("Kit"),
      0xffffebd8
    );
    a.add(saved, 3);
    LinearLayout parent = a.page;
    a.page = saved;
    if (a.projects.length() == 0) a.body(
      "No projects saved. Start with an idea below."
    );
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
    row = a.row();
    a.add(row, 11);
    tile(
      row,
      "Lab",
      "7 simulations",
      R.drawable.ic_lab,
      () -> {
        if (a.projects.length() > 0) direct(n, "Lab");
        else a.toast("Create a project to save lab observations.");
      },
      0xffe2f1f6
    );
    tile(
      row,
      "Lens",
      "Scan a part",
      R.drawable.ic_lens,
      () -> a.go("Lens"),
      0xffffedd9
    );
    a.chooseIdea();
  }

  void tile(
    LinearLayout row,
    String name,
    String detail,
    int icon,
    Runnable go,
    int color
  ) {
    LinearLayout.LayoutParams lp = weight();
    if (row.getChildCount() > 0) lp.setMarginStart(d(11));
    LinearLayout col = a.column();
    inset(col, 14);
    col.setBackground(surface(a, 21, 0xffffffff, color));
    lift(col, 3);
    row.addView(col, lp);
    ImageView im = new ImageView(a);
    im.setImageResource(icon);
    im.setColorFilter(LAGOON);
    col.addView(im, d(27), d(27));
    TextView t = type(name, 19, INK);
    t.setPadding(0, d(7), 0, 0);
    col.addView(t);
    col.addView(type(detail, 14, SUB));
    col.setFocusable(true);
    col.setContentDescription(name + ", " + detail);
    col.setOnClickListener(v -> go.run());
    Pulse.press(col);
    col.setForeground(
      a.getDrawable(android.R.drawable.list_selector_background)
    );
    col.setAccessibilityDelegate(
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

  void guidance(String s, Pip.Mood mood) {
    LinearLayout line = a.row();
    line.setBackground(surface(a, 20, 0xffeaf8f2, 0xffd7eee9));
    line.addView(new Pip(a, mood), d(68), d(68));
    TextView t = type(s, 16, DARK);
    t.setTypeface(a.styled(2));
    t.setFontVariationSettings("'wght' 640");
    t.setPadding(0, d(9), d(12), d(9));
    line.addView(t, weight());
    a.add(line, 13);
  }

  void saved(LinearLayout destination) {
    FrameLayout stage = destination.findViewWithTag("technicalStage");
    if (stage == null) return;
    Pip badge = new Pip(a, Pip.Mood.CELEBRATION);
    stage.addView(
      badge,
      new FrameLayout.LayoutParams(d(88), d(88), Gravity.BOTTOM | Gravity.END)
    );
    stage.announceForAccessibility("Step saved");
    stage.postDelayed(() -> stage.removeView(badge), 1800);
  }

  void build(JSONObject x, JSONObject p) {
    int step = x.optInt("done"),
      count = p.optJSONArray("steps").length();
    a.add(
      micro(
        (step < count ? "STEP " + (step + 1) + " OF " + count : "REVIEW") +
          "    /    REV " +
          x.optInt("rev")
      ),
      13
    );
    steps(x, p);
    stage(p.optString("id"), false, 167);
    a.add(type(p.optString("title"), 15, LAGOON), 17);
    head(a.next(x, p), 25);
    if (step == count) guidance(
      "All steps marked. Review the evidence you recorded.",
      Pip.Mood.ENCOURAGEMENT
    );
  }
}
