package studio.kitsue;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;
import static studio.kitsue.GalleryTest.shot;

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
    }
  }
}
