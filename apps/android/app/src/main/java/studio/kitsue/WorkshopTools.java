package studio.kitsue;

import static studio.kitsue.Advisor.join;
import static studio.kitsue.Engine.*;

import android.content.*;
import android.view.View;
import android.widget.*;
import java.time.Instant;
import java.util.*;
import org.json.*;

/** View bindings for offline workshop tools. */
final class WorkshopTools {

  final MainActivity a;

  WorkshopTools(MainActivity host) {
    a = host;
  }

  void lab() {
    a.title("Interactive lab");
    a.body("Ideal models · simulated values only");
    String[] titles = new String[Experiments.labs.length];
    for (int i = 0; i < titles.length; i++) titles[i] = Experiments.labs[
      i
    ].title();
    Spinner select = a.choice("Experiment", titles, 0);
    LinearLayout box = a.column();
    a.add(box, 10);
    select.setOnItemSelectedListener(
      onSelect(k -> {
        var lab = Experiments.labs[k];
        int[] v = lab.start().clone();
        LinearLayout parent = a.page;
        a.page = box;
        box.removeAllViews();
        a.sub(lab.title());
        a.body(lab.objective());
        SignalScope plot = new SignalScope(a, k, v);
        a.add(plot, 8);
        plot.getLayoutParams().height = a.dp(104);
        TextView output = a.text("", 16, MainActivity.INK);
        output.setTypeface(a.getResources().getFont(R.font.plex_mono));
        output.setAccessibilityLiveRegion(
          View.ACCESSIBILITY_LIVE_REGION_POLITE
        );
        String[] captions = new String[v.length];
        SeekBar[] controls = new SeekBar[v.length];
        for (int j = 0; j < v.length; j++) {
          int index = j;
          String name = lab.labels()[j];
          TextView label = a.text("", 16, MainActivity.INK);
          a.add(label, 8);
          SeekBar bar = (controls[j] = new SeekBar(a));
          bar.setMin(lab.min()[j]);
          bar.setMax(lab.max()[j]);
          bar.setProgress(v[j]);
          bar.setContentDescription(name);
          bar.setMinimumHeight(a.dp(48));
          a.add(bar, 2);
          Runnable update = () -> {
            captions[index] = name + " · " + v[index];
            label.setText(captions[index]);
            output.setText(Experiments.solve(k, v));
            plot.invalidate();
          };
          bar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
              public void onProgressChanged(
                SeekBar b,
                int value,
                boolean user
              ) {
                v[index] = value;
                update.run();
              }

              public void onStartTrackingTouch(SeekBar b) {}

              public void onStopTrackingTouch(SeekBar b) {}
            }
          );
          update.run();
        }
        a.add(output, 10);
        a.action("Reset inputs", R.drawable.ic_retry, () -> {
          for (int j = 0; j < controls.length; j++) controls[j].setProgress(
            lab.start()[j]
          );
        });
        a.primary("Record simulation", () ->
          a.addNote(
            "Simulation",
            lab.title() +
              "\n" +
              String.join("\n", captions) +
              "\n" +
              Experiments.solve(k, v),
            "simulation"
          )
        );
        a.page = parent;
      })
    );
  }

  static AdapterView.OnItemSelectedListener onSelect(
    java.util.function.IntConsumer change
  ) {
    return new AdapterView.OnItemSelectedListener() {
      public void onItemSelected(
        AdapterView<?> parent,
        View v,
        int position,
        long id
      ) {
        change.accept(position);
      }

      public void onNothingSelected(AdapterView<?> parent) {}
    };
  }

  void diagnose() {
    JSONArray trees = a.e.catalog.optJSONArray("diagnostics");
    String[] names = new String[trees.length() + 1];
    names[trees.length()] = "Other or unknown";
    for (int i = 0; i < trees.length(); i++) names[i] = trees
      .optJSONObject(i)
      .optString("symptom");
    Spinner symptom = a.choice("Symptom", names, 0);
    TextView ask = a.text("", 17, MainActivity.INK);
    a.add(ask, 10);
    Spinner answer = a.choice(
      "Observed",
      new String[] { "Not checked", "Yes", "No" },
      0
    );
    TextView next = a.text("", 16, MainActivity.INK);
    next.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    a.add(next, 10);
    a.action("Suggest next check", R.drawable.ic_trouble, () -> {
      JSONObject t = trees.optJSONObject(symptom.getSelectedItemPosition());
      if (t == null) {
        next.setText(R.string.symptom_unsupported);
        return;
      }
      int i = answer.getSelectedItemPosition();
      if (i == 0) {
        next.setText(t.optString("question"));
        return;
      }
      String details =
        t.optString(i == 1 ? "yes" : "no") +
        "\n" +
        a.e.catalog.optJSONObject("sources").optString(t.optString("source"));
      next.setText(details);
    });
    Spinner retest = a.choice(
      "After the check",
      new String[] { "Not tested", "Resolved", "Still failing" },
      0
    );
    symptom.setOnItemSelectedListener(
      onSelect(i -> {
        ask.setText(
          i == trees.length()
            ? "Describe the symptom in your journal."
            : trees.optJSONObject(i).optString("question")
        );
        answer.setSelection(0);
        retest.setSelection(0);
        next.setText("");
      })
    );
    answer.setOnItemSelectedListener(
      onSelect(i -> {
        next.setText("");
        retest.setSelection(0);
      })
    );
    a.action("Record diagnostic", R.drawable.ic_journal, () -> {
      if (symptom.getSelectedItemPosition() == trees.length()) {
        a.toast(
          "Record an observation in Journal. This symptom is unsupported."
        );
        return;
      }
      if (answer.getSelectedItemPosition() == 0 || next.length() == 0) {
        a.toast("Choose an observation and request a check.");
        return;
      }
      a.addNote(
        "Diagnostic",
        a.pick(symptom) +
          " · " +
          ask.getText() +
          " · " +
          a.pick(answer) +
          "\n" +
          next.getText() +
          "\n" +
          a.pick(retest) +
          (retest.getSelectedItemPosition() == 2
            ? " · Recheck prerequisites and the revision target. Ask a mentor before proceeding."
            : ""),
        "diagnostic"
      );
    });
  }

  void idea(
    EditText input,
    EditText tools,
    EditText output,
    Spinner selection,
    List<String> ids
  ) {
    LinearLayout suggestions = a.column();
    a.action("Find patterns", R.drawable.ic_idea, () -> {
      LinearLayout parent = a.page;
      a.page = suggestions;
      suggestions.removeAllViews();
      Advisor.Draft draft = Advisor.draft(
        a.e,
        a.str(input) + " " + a.str(tools) + " " + a.str(output)
      );
      a.body(draft.message());
      if (a.str(tools).isEmpty()) a.body("Which board and tools do you have?");
      if (a.str(output).isEmpty()) a.body("What should the result look like?");
      for (String id : draft.ids()) {
        JSONObject p = a.e.plans.get(id);
        a.action("Use " + p.optString("title"), R.drawable.ic_blueprint, () ->
          selection.setSelection(ids.indexOf(id))
        );
        a.body(
          p.optString("domain") +
            " · " +
            p.optString("path") +
            "\nLearn · " +
            join(p.optJSONArray("prerequisites")) +
            "\nTest · " +
            join(p.optJSONArray("tests"))
        );
      }
      a.page = parent;
    });
    a.add(suggestions, 4);
  }

  void search() {
    a.title("Workshop search");
    EditText q = a.field("Model, alias, concept or symptom", "", false);
    Spinner category = a.choice(
      "Search in",
      new String[] {
        "Everything",
        "Parts",
        "Plans",
        "Diagnostics",
        "My projects",
        "References",
      },
      0
    );
    LinearLayout results = a.column();
    Runnable search = () -> {
      String query = a.str(q);
      LinearLayout parent = a.page;
      a.page = results;
      results.removeAllViews();
      int c = category.getSelectedItemPosition();
      JSONObject sources = a.e.catalog.optJSONObject("sources");
      if (c == 0 || c == 4) for (int i = 0; i < a.projects.length(); i++) {
        JSONObject x = a.projects.optJSONObject(i);
        int index = i;
        if (
          Advisor.matches(
            x.optString("goal") +
              " " +
              x.optString("original") +
              " " +
              x.optString("pattern"),
            query
          )
        ) a.action(
          "Saved · " + x.optString("goal"),
          R.drawable.ic_projects,
          () -> a.open(index)
        );
      }
      if (c == 0 || c == 1) {
        List<String> hits = new ArrayList<>();
        for (Iterator<String> it = a.e.parts.keys(); it.hasNext(); ) {
          String k = it.next();
          JSONObject p = a.e.parts.optJSONObject(k);
          if (
            Advisor.matches(
              k +
                " " +
                p.optString("name") +
                " " +
                join(p.optJSONArray("aliases")) +
                " " +
                p.optString("spec") +
                " " +
                p.optString("family"),
              query
            )
          ) {
            if (
              k.equalsIgnoreCase(query) ||
              p.optString("name").equalsIgnoreCase(query)
            ) hits.add(0, k);
            else hits.add(k);
          }
        }
        int i = 0;
        for (String k : hits) {
          if (i++ >= 10) {
            a.body("More results · narrow your query.");
            break;
          }
          JSONObject p = a.e.parts.optJSONObject(k);
          a.sheet(
            p.optString("name") +
              "\n" +
              p.optString("spec") +
              "\n" +
              sources.optString(p.optJSONArray("refs").optString(0))
          );
        }
      }
      if (c == 0 || c == 2) for (JSONObject p : a.e.plans.values()) {
        if (
          Advisor.matches(
            Advisor.terms(p) + " " + join(p.optJSONArray("steps")),
            query
          )
        ) a.action(p.optString("title"), R.drawable.ic_blueprint, () ->
          a.show(p.optString("id"))
        );
      }
      if (c == 0 || c == 3) {
        JSONArray trees = a.e.catalog.optJSONArray("diagnostics");
        for (int i = 0; i < trees.length(); i++) {
          JSONObject t = trees.optJSONObject(i);
          if (
            Advisor.matches(
              t.optString("symptom") + " " + t.optString("question"),
              query
            )
          ) a.sheet(
            t.optString("symptom") +
              "\n" +
              t.optString("question") +
              "\n" +
              sources.optString(t.optString("source"))
          );
        }
      }
      if (c == 5) for (Iterator<String> it = sources.keys(); it.hasNext(); ) {
        String k = it.next();
        if (Advisor.matches(k + " " + sources.optString(k), query)) a.sheet(
          k + "\n" + sources.optString(k)
        );
      }
      if (results.getChildCount() == 0) a.body(
        "No match. Try a shorter name or a different category."
      );
      a.page = parent;
    };
    q.setSingleLine(true);
    q.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
    q.setOnEditorActionListener((v, key, ev) -> {
      if (
        key != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
      ) return false;
      search.run();
      a.getSystemService(
        android.view.inputmethod.InputMethodManager.class
      ).hideSoftInputFromWindow(v.getWindowToken(), 0);
      return true;
    });
    a.primary("Search offline", search);
    a.action("Clear search", R.drawable.ic_close, () -> {
      q.setText("");
      category.setSelection(0);
      results.removeAllViews();
      q.requestFocus();
    });
    a.add(results, 6);
  }

  void inspection(Intent result) {
    if (result.getBooleanExtra("manual", false)) {
      a.manualEntry = true;
      a.go("Kit");
      return;
    }
    String category = result.getStringExtra("category");
    if (category != null) {
      a.confirm(
        "Possible " +
          category +
          ". Check the label, select the exact model and confirm working condition. No items have been added.",
        () -> {
          a.pendingCategory = category;
          a.go("Kit");
        }
      );
      return;
    }
    String value = result.getStringExtra("observation");
    if (value == null) return;
    if (a.book.index < 0 || a.book.index >= a.projects.length()) {
      a.toast("Open a project and use Build to attach evidence.");
      return;
    }
    JSONObject x = a.projects.optJSONObject(a.book.index);
    if (
      !VisualRule.supports(a.pattern(x)) ||
      !"Build".equals(a.book.route) ||
      !VisualRule.sameRevision(
        x,
        result.getStringExtra("project"),
        result.getIntExtra("revision", -1)
      )
    ) {
      a.toast("Open Build in an Uno R3 project to attach this practice check.");
      return;
    }
    try {
      JSONObject evidence = new JSONObject(value);
      set(evidence, "mission", "uno-disconnected-v1");
      set(evidence, "project", x.optString("uuid"));
      set(evidence, "revision", x.optInt("rev"));
      String summary =
        evidence.optString("task") +
        " · " +
        evidence.optString("result") +
        "\n" +
        evidence.optString("reason") +
        "\nSource · " +
        evidence.optString("source") +
        " · Student confirmed · " +
        evidence.optBoolean("confirmed");
      a.confirm(
        "Attach to " +
          a.pattern(x).optString("title") +
          " · revision " +
          x.optInt("rev") +
          "?\n" +
          summary,
        () -> {
          if (
            a.projects.optJSONObject(a.book.index) != x ||
            !VisualRule.sameRevision(
              x,
              result.getStringExtra("project"),
              result.getIntExtra("revision", -1)
            )
          ) {
            a.toast("The project changed. Repeat the check.");
            return;
          }
          x.optJSONArray("notes").put(
            obj(
              "rev",
              x.optInt("rev"),
              "kind",
              "Placement check",
              "at",
              Instant.now().toString(),
              "body",
              summary,
              "format",
              "observation",
              "evidence",
              evidence
            )
          );
          a.book.save("verification_saved");
          a.go("Journal");
        }
      );
    } catch (JSONException invalid) {
      a.toast("Could not read observation.");
    }
  }

  void feedback(String id) {
    String less = a.prefs.optString("less");
    boolean hidden = Advisor.exact(less, id);
    a.action(
      hidden ? "Restore recommendation" : "Lower priority",
      R.drawable.ic_settings,
      () -> {
        List<String> ids = new ArrayList<>(Arrays.asList(less.split(",")));
        ids.remove("");
        if (hidden) ids.remove(id);
        else ids.add(id);
        set(a.prefs, "less", String.join(",", ids));
        a.book.save("feedback");
        a.go("Explore");
      }
    );
  }

  void export(JSONObject project, JSONObject plan) {
    a.action("Copy project JSON", R.drawable.ic_code, () ->
      a.confirm(
        "Copy your written notes, goals and results to the clipboard? Image references are excluded.",
        () -> {
          String json = Advisor.portfolio(project, plan, a.e, a.kit).toString();
          if (json.length() > 128000) {
            a.toast("Summary too large for clipboard.");
            return;
          }
          a.getSystemService(ClipboardManager.class).setPrimaryClip(
            ClipData.newPlainText("Kitsue project", json)
          );
          a.toast("Copied project summary.");
        }
      )
    );
  }
}
