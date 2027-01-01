package studio.kitsue;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;
import static studio.kitsue.GalleryTest.shot;

import android.view.Gravity;
import android.widget.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;

/** Only runs with explicit gallery mode on a fresh, isolated notebook. */
@RunWith(AndroidJUnit4.class)
public class PilotTest {

  void tap(String label) {
    onView(withText(label)).perform(scrollTo(), click());
  }

  void tab(String name) {
    onView(withText(name)).perform(click());
  }

  @Test
  public void review() throws Exception {
    Assume.assumeTrue(GalleryTest.enabled());
    try (var sc = ActivityScenario.launch(MainActivity.class)) {
      Thread.sleep(1300);
      sc.onActivity(a -> {
        assertNotNull(a.e);
        assertEquals(0, a.projects.length());
        assertEquals(R.drawable.spark_notes, a.asset("manual"));
        assertEquals(R.drawable.spark_notes, a.asset("future-unmapped"));
        assertEquals(R.drawable.spark_kit, a.asset("tray"));
        for (String key : a.e.plans.keySet()) {
          int image = a.asset(key);
          assertTrue(
            key,
            a.getResources().getResourceEntryName(image).startsWith("spark_")
          );
          assertNotEquals(
            "Missing project illustration for " + key,
            R.drawable.spark_notes,
            image
          );
        }
      });
      shot("welcome");
      tap("Skip for now");
      onView(withText("What will you build?")).check(matches(isDisplayed()));
      shot("first-use");
      sc.onActivity(a -> {
        a.create(
          "uno",
          "Pocket tally counter",
          a.e.plans.get("uno").optString("goal"),
          "",
          -1
        );
        a.go("Today");
      });
      shot("today");
      tap("All steps");
      onView(withContentDescription("Close details")).check(
        matches(isDisplayed())
      );
      shot("steps");
      onView(withContentDescription("Close details")).perform(click());
      tab("Explore");
      shot("explore");
      tab("Workshop");
      shot("workshop");
      tap("Resume project");
      tap("Smart Swap");
      shot("swap");
      tap("ESP32");
      shot("alternative");
      tap("Back");
      tap("Continue build");
      shot("build");
      tap("Mark step complete");
      shot("saved");
      tap("Undo last step");
      sc.onActivity(a -> {
        assertEquals(0, a.projects.optJSONObject(0).optInt("done"));
      });
      tab("Today");
      tap("Lens");
      shot("lens");
      onView(withText("Start analysis")).check(matches(isDisplayed()));
      androidx.test.espresso.Espresso.pressBack();
      sc.recreate();
      Thread.sleep(800);
      onView(withText("Continue build")).check(matches(isDisplayed()));
      sc.onActivity(a -> {
        Pip.Mood[] poses = {
          Pip.Mood.IDLE,
          Pip.Mood.WAVE,
          Pip.Mood.HAPPY,
          Pip.Mood.CURIOUS,
          Pip.Mood.THINKING,
          Pip.Mood.CONCERNED,
          Pip.Mood.ENCOURAGEMENT,
          Pip.Mood.SUCCESS,
          Pip.Mood.CELEBRATION,
        };
        String[] captions = {
          "At rest",
          "Wave",
          "Smile",
          "Curious",
          "Thinking",
          "Concern",
          "Encouragement",
          "Success",
          "Celebration",
        };
        LinearLayout panel = a.column();
        panel.setBackgroundColor(0xfffff4e7);
        panel.setPadding(a.dp(8), a.dp(26), a.dp(8), a.dp(32));
        TextView header = a.text("Pip", 34, 0xff123f42);
        header.setGravity(Gravity.CENTER);
        panel.addView(header);
        for (int row = 0; row < 3; row++) {
          LinearLayout strip = a.row();
          panel.addView(strip, new LinearLayout.LayoutParams(-1, 0, 1));
          for (int col = 0; col < 3; col++) {
            int i = row * 3 + col;
            LinearLayout cell = a.column();
            cell.setGravity(Gravity.CENTER);
            cell.addView(new Pip(a, poses[i]), -1, a.dp(151));
            TextView label = a.text(captions[i], 13, 0xff163939);
            label.setGravity(Gravity.CENTER);
            cell.addView(label);
            strip.addView(cell, new LinearLayout.LayoutParams(0, -1, 1));
          }
        }
        a.root.addView(panel, -1, -1);
      });
      shot("expressions");
    }
  }
}
