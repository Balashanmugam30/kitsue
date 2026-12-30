package studio.kitsue;

import static studio.kitsue.Engine.*;
import static studio.kitsue.MainActivity.*;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import androidx.core.view.ViewCompat;
import java.util.*;
import org.json.*;

/** Workshop compositions. All costs, identifiers and progress come from the notebook. */
final class Studio {

  final MainActivity a;

  Studio(MainActivity owner) {
    a = owner;
  }

  int d(int dp) {
    return a.dp(dp);
  }

  void label(String s) {
    TextView tag = a.text(s, 12, 0xffffadc0);
    tag.setLetterSpacing(.09f);
    tag.setTypeface(a.getResources().getFont(R.font.plex_mono));
    a.add(tag, 16);
  }

  void toggle(Button b, String name, boolean open) {
    Drawable end = a
      .getDrawable(open ? R.drawable.ic_close : R.drawable.ic_add)
      .mutate();
    end.setTint(MUTED);
    b.setCompoundDrawablesRelativeWithIntrinsicBounds(
      b.getCompoundDrawablesRelative()[0],
      null,
      end,
      null
    );
    b.setSelected(open);
    b.setContentDescription(name + (open ? ", collapse" : ", expand"));
  }

  void missing() {
    a.title("Plan unavailable");
    a.body("Return to your saved projects. Nothing was changed.");
    a.primary("View projects", () -> a.go("Projects"));
  }

  void instruction(String s) {
    TextView lead = a.text(s, 21, INK);
    lead.setPadding(d(16), d(15), d(16), d(15));
    lead.setBackground(Pulse.panel(a, 18, 0xff253f59, 0xff142940));
    a.add(lead, 8);
  }

  void flow(String path) {
    String[] nodes = path.split("→");
    for (int i = 0; i < nodes.length; i++) {
      LinearLayout line = a.row();
      a.add(line, 3);
      TextView stage = a.text(
        i == 0 ? "IN" : i == nodes.length - 1 ? "OUT" : "↓",
        14,
        i == 0 ? ACTION : MUTED
      );
      stage.setGravity(Gravity.CENTER);
      stage.setTypeface(a.getResources().getFont(R.font.plex_mono));
      line.addView(stage, d(52), d(44));
      TextView step = a.text(nodes[i].trim(), 16, INK);
      step.setPadding(d(14), d(11), d(14), d(11));
      step.setBackground(
        a.surface(i == nodes.length - 1 ? Pulse.STEEL : Pulse.PETROL, 12)
      );
      line.addView(step, new LinearLayout.LayoutParams(0, -2, 1));
    }
  }

  void budget(int saved, int due) {
    int known = saved + due;
    if (known <= 0) return;
    LinearLayout rail = a.row();
    a.add(rail, 11);
    rail.setContentDescription("Known avoided and remaining costs");
    for (int value : new int[] { saved, due }) {
      View v = new View(a);
      v.setBackground(
        a.surface(rail.getChildCount() == 0 ? 0xff79c7ed : Pulse.HOT, 5)
      );
      rail.addView(v, new LinearLayout.LayoutParams(0, d(9), value));
    }
  }

  void pair(
    String left,
    int icon,
    String first,
    String right,
    int icon2,
    String last
  ) {
    LinearLayout group = a.row();
    a.add(group, 9);
    boolean wide =
      a.getResources().getConfiguration().fontScale > 1.17 ||
      a.getResources().getConfiguration().screenWidthDp < 365;
    if (wide) group.setOrientation(LinearLayout.VERTICAL);
    for (Button b : new Button[] {
      a.button(left, icon, false, () -> a.go(first)),
      a.button(right, icon2, false, () -> a.go(last)),
    }) {
      b.setTextSize(14);
      b.setPadding(d(11), d(11), d(8), d(11));
      b.setCompoundDrawablePadding(d(7));
      LinearLayout.LayoutParams lp = wide
        ? new LinearLayout.LayoutParams(-1, -2)
        : new LinearLayout.LayoutParams(0, -2, 1);
      if (group.getChildCount() > 0) {
        if (wide) lp.topMargin = d(8);
        else lp.setMarginStart(d(9));
      }
      group.addView(b, lp);
    }
  }

  void mast(boolean kit) {
    LinearLayout row = a.row();
    ImageView mark = new ImageView(a);
    mark.setImageResource(R.drawable.pulse_wordmark);
    mark.setContentDescription("Kitsue");
    row.addView(mark, d(136), d(38));
    row.addView(new Space(a), new LinearLayout.LayoutParams(0, 1, 1));
    if (kit) {
      Button inventory = a.button("My Kit", R.drawable.ic_kit, false, () ->
        a.go("Kit")
      );
      inventory.setMinHeight(d(48));
      inventory.setTextSize(14);
      inventory.setCompoundDrawablePadding(d(7));
      row.addView(inventory, new LinearLayout.LayoutParams(-2, -2));
    }
    a.add(row, 2);
  }

  void welcome() {
    mast(false);
    String[] heads = {
      "Find your first build",
      "Start with your kit",
      "Follow each signal",
    };
    String[] visual = { "uno", "tray", "bridge" };
    String[] notes = {
      "Explore projects by time, skill and budget.",
      "Confirm the equipment you have to see what’s left to buy.",
      "Trace the plan, try an ideal model and log what happens on your bench.",
    };
    int[] at = { 0 };
    LinearLayout stage = a.column();
    a.add(stage, 6);
    Runnable refresh = () -> {
      LinearLayout parent = a.page;
      a.page = stage;
      stage.removeAllViews();
      int i = at[0];
      a.art(visual[i], 202);
      label("YOUR WORKSHOP    0" + (i + 1) + " / 03");
      a.title(heads[i]);
      a.body(notes[i]);
      a.page = parent;
      Pulse.enter(stage, 8, 230);
    };
    refresh.run();
    Button step = a.button("Next", R.drawable.ic_arrow, true, () -> {});
    a.add(step, 12);
    step.setOnClickListener(v -> {
      if (at[0] == 2) {
        View setup = a.page.findViewWithTag("fold:10001");
        if (setup != null && setup.getVisibility() != View.VISIBLE) a.page
          .getChildAt(a.page.indexOfChild(setup) - 1)
          .performClick();
        a.scroll.post(() -> a.scroll.smoothScrollTo(0, step.getTop()));
        return;
      }
      at[0]++;
      refresh.run();
      if (at[0] == 2) step.setText("Workshop details");
    });
  }

  void today() {
    mast(true);
    if (a.projects.length() == 0) {
      label("YOUR WORKSHOP");
      TextView prompt = a.text("What will you build?", 32, INK);
      ViewCompat.setAccessibilityHeading(prompt, true);
      a.add(prompt, 4);
      a.art("uno", 210);
      a.body("Choose a project or start with your own idea.");
      return;
    }
    int n = Math.min(
      a.projects.length() - 1,
      Math.max(0, a.book.state.optInt("recent", a.projects.length() - 1))
    );
    JSONObject x = a.projects.optJSONObject(n),
      p = a.pattern(x);
    boolean finished = x.optInt("done") >= p.optJSONArray("steps").length();
    label(finished ? "READY TO REVIEW" : "ON YOUR BENCH");
    TextView headline = a.text(
      p.has("bom") ? p.optString("title") : x.optString("goal"),
      35,
      INK
    );
    ViewCompat.setAccessibilityHeading(headline, true);
    a.add(headline, 3);
    ImageView object = a.art(p.optString("id"), 224);
    a.scene.lift(object);
    LinearLayout outer = a.page,
      plate = a.column();
    a.add(plate, -16);
    plate.setBackground(Pulse.panel(a, 22, 0xff22435f, 0xff11283d, 0xff0d2031));
    plate.setPadding(d(16), d(6), d(16), d(15));
    a.page = plate;
    a.meter(x, p);
    if (p.has("bom")) {
      var quote = a.e.quote(p, a.kit);
      a.add(
        a.text(
          "To gather  " +
            quote.summary() +
            "    ·    Saved  " +
            money(quote.saved),
          15,
          INK
        ),
        6
      );
    }
    a.primary(finished ? "Review showcase" : "Continue build", () -> {
      a.book.index = n;
      a.go(finished ? "Showcase" : "Build");
    });
    a.page = outer;
    Button workspace = a.button(
      "Open workspace",
      R.drawable.ic_arrow,
      false,
      () -> a.open(n)
    );
    workspace.setBackgroundColor(Color.TRANSPARENT);
    workspace.setGravity(Gravity.CENTER);
    workspace.setMinHeight(d(48));
    a.add(workspace, 0);
  }

  void result(Engine.Match m) {
    JSONObject p = m.plan();
    String id = p.optString("id");
    LinearLayout row = a.row();
    a.add(row, 19);
    ImageView img = new ObjectStage(a, id, 84);
    row.addView(img, d(92), d(84));
    Runnable choose = () -> {
      int[] xy = new int[2];
      img.getLocationInWindow(xy);
      a.originY = xy[1];
      a.show(id);
    };
    img.setOnClickListener(v -> choose.run());
    img.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    LinearLayout parent = a.page;
    a.page = a.column();
    a.page.setPadding(d(14), 0, 0, 0);
    row.addView(a.page, new LinearLayout.LayoutParams(0, -2, 1));
    Button b = a.button(p.optString("title"), 0, false, choose);
    b.setTextSize(19);
    b.setTypeface(a.getResources().getFont(R.font.archivo));
    b.setFontVariationSettings("'wght' 740");
    b.setPadding(0, 0, 0, 0);
    b.setMinHeight(d(48));
    b.setBackgroundColor(Color.TRANSPARENT);
    a.add(b, 0);
    a.add(a.text(details(m), 14, MUTED), 0);
    a.page = parent;
    a.page = a.fold("Why this project?", R.drawable.ic_idea, false);
    a.body(m.why());
    a.page = parent;
  }

  String details(Engine.Match m) {
    JSONObject p = m.plan();
    return (
      LEVELS[p.optInt("level")] +
      "  ·  " +
      p.optInt("hours") +
      " h  ·  " +
      m.quote().summary()
    );
  }

  void featured(java.util.List<Engine.Match> ranked) {
    ArrayList<Engine.Match> slides = new ArrayList<>();
    Set<Integer> used = new HashSet<>();
    for (var m : ranked)
      if (used.add(a.asset(m.plan().optString("id")))) {
        slides.add(m);
        if (slides.size() == 6) break;
      }
    if (slides.isEmpty()) return;
    FrameLayout deck = new FrameLayout(a);
    a.add(deck, 12);
    deck.getLayoutParams().height = d(180);
    LinearLayout controls = a.row();
    a.add(controls, 6);
    TextView name = a.text("", 19, INK);
    name.setGravity(Gravity.CENTER);
    TextView info = a.text("", 14, MUTED);
    info.setGravity(Gravity.CENTER);
    int[] at = { 0 };
    int total = slides.size();
    Runnable render = () -> {
      deck.removeAllViews();
      for (int offset : new int[] { -1, 1, 0 }) {
        var m = slides.get((at[0] + total + offset) % total);
        String key = m.plan().optString("id");
        ImageView art = new ObjectStage(a, key, 180);
        boolean front = offset == 0;
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
          -1,
          front ? -1 : d(150),
          Gravity.CENTER
        );
        lp.leftMargin = d(front ? 21 : offset > 0 ? 50 : 0);
        lp.rightMargin = d(front ? 21 : offset < 0 ? 50 : 0);
        deck.addView(art, lp);
        if (!front) {
          art.setAlpha(.48f);
          art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
          continue;
        }
        deck.setContentDescription("Open " + m.plan().optString("title"));
        deck.setOnClickListener(v -> a.show(key));
        deck.setFocusable(true);
        Pulse.enter(art, 8, 230);
        name.setText(
          at[0] + 1 + " / " + total + "   " + m.plan().optString("title")
        );
        info.setText(details(m));
        a.scene.illuminate(
          new int[] { Pulse.DEPTH, 0xff355d82, 0xff732147 }[at[0] % 3],
          a.animate(),
          a.nav
        );
      }
    };
    Button prev = a.button("", R.drawable.ic_back, false, () -> {
      at[0] = (at[0] + total - 1) % total;
      render.run();
    });
    Button next = a.button("", R.drawable.ic_arrow, false, () -> {
      at[0] = (at[0] + 1) % total;
      render.run();
    });
    for (Button arrow : new Button[] { prev, next }) {
      arrow.setPadding(d(12), 0, d(12), 0);
      arrow.setContentDescription(
        arrow == prev ? "Previous feature" : "Next feature"
      );
    }
    controls.addView(prev, d(48), d(50));
    controls.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
    controls.addView(next, d(48), d(50));
    a.add(info, 1);
    render.run();
    deck.setOnTouchListener(
      new View.OnTouchListener() {
        float x, y;

        @Override
        public boolean onTouch(View v, MotionEvent e) {
          switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
              x = e.getX();
              y = e.getY();
            }
            case MotionEvent.ACTION_UP -> {
              float dx = e.getX() - x;
              if (
                Math.abs(dx) > d(44) && Math.abs(dx) > Math.abs(e.getY() - y)
              ) (dx < 0 ? next : prev).performClick();
              else v.performClick();
            }
            default -> {
            }
          }
          return true;
        }
      }
    );
  }
}
