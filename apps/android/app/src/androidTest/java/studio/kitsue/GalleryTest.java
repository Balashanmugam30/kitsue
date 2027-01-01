package studio.kitsue;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.widget.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.*;
import org.junit.*;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class GalleryTest {

  static boolean enabled() {
    return (
      "yes".equals(
        InstrumentationRegistry.getArguments().getString("gallery")
      ) &&
      "studio.kitsue.qa.r".equals(
        InstrumentationRegistry.getInstrumentation()
          .getTargetContext()
          .getPackageName()
      )
    );
  }

  static void shot(String label) throws Exception {
    if (!enabled()) return;
    Thread.sleep(720);
    var env = InstrumentationRegistry.getInstrumentation();
    env.waitForIdleSync();
    var source = env.getUiAutomation().takeScreenshot();
    assertNotNull(source);
    var scaled = Bitmap.createScaledBitmap(
      source,
      540,
      Math.round((source.getHeight() * 540f) / source.getWidth()),
      true
    );
    try (
      FileOutputStream out = env
        .getTargetContext()
        .openFileOutput("screen-" + label + ".webp", 0)
    ) {
      assertTrue(scaled.compress(Bitmap.CompressFormat.WEBP, 88, out));
    }
    scaled.recycle();
    source.recycle();
  }

  @Test
  public void workshop() throws Exception {
    Assume.assumeTrue(enabled());
    try (var scenario = ActivityScenario.launch(MainActivity.class)) {
      Thread.sleep(1300);
      scenario.onActivity(a -> {
        assertNotNull(a.e);
        assertTrue(a.projects.length() > 0);
        a.book.index = 0;
      });
      for (String route : new String[] {
        "Today",
        "Explore",
        "Search",
        "Kit",
        "Projects",
        "Workspace",
        "Parts",
        "Swap",
        "Build",
        "Code",
        "Troubleshoot",
        "Journal",
        "Showcase",
        "Revise",
        "Idea",
        "You",
        "Preferences",
        "Lab",
      }) {
        scenario.onActivity(a -> a.go(route));
        shot(route.toLowerCase(java.util.Locale.ROOT));
      }
      for (int j = 0; j < Experiments.labs.length; j++) {
        int ix = j;
        scenario.onActivity(a ->
          ((Spinner) a.findViewById(MainActivity.FIRST_FIELD)).setSelection(ix)
        );
        shot("lab-" + (j + 1));
      }
      scenario.onActivity(a -> {
        a.book.preview = "uno";
        a.go("Blueprint");
      });
      shot("blueprint");
    }
  }

  @Test
  public void recovery() throws Exception {
    Assume.assumeTrue(enabled());
    var context =
      InstrumentationRegistry.getInstrumentation().getTargetContext();
    var prefs = context.getSharedPreferences("workshop", 0);
    var prev = context.getSharedPreferences("workshop_previous", 0);
    String before = prefs.getString("v1", null),
      last = prev.getString("v1", null);
    assertNotNull(before);
    assertNotNull(last);
    try {
      assertTrue(prefs.edit().putString("v1", "corrupt fixture").commit());
      try (var sc = ActivityScenario.launch(MainActivity.class)) {
        shot("recovery");
        onView(withText("Review recovery")).perform(click());
        shot("confirm-recovery");
        onView(withText("Cancel")).inRoot(isDialog()).perform(click());
        assertEquals("corrupt fixture", prefs.getString("v1", null));
        onView(withText("Review recovery")).perform(click());
        onView(withText("Confirm")).inRoot(isDialog()).perform(click());
        Thread.sleep(900);
        sc.onActivity(a -> {
          assertNotNull(a.e);
          assertTrue(a.projects.length() > 0);
        });
        assertNotEquals("corrupt fixture", prefs.getString("v1", null));
      }
    } finally {
      assertTrue(prefs.edit().putString("v1", before).commit());
      assertTrue(prev.edit().putString("v1", last).commit());
    }
  }

  @Test
  public void discovery() throws Exception {
    Assume.assumeTrue(enabled());
    try (var sc = ActivityScenario.launch(MainActivity.class)) {
      Thread.sleep(920);
      sc.onActivity(a -> {
        assertNotNull(a.e);
        a.go("Explore");
      });
      onView(withText("Project spotlight")).perform(scrollTo(), click());
      onView(withContentDescription("Next feature")).perform(
        scrollTo(),
        click()
      );
      shot("feature-2");
      onView(withContentDescription("Previous feature")).perform(
        scrollTo(),
        click()
      );
      onView(withId(MainActivity.FIRST_FIELD)).perform(
        scrollTo(),
        replaceText("nonexistent workshop word"),
        closeSoftKeyboard()
      );
      onView(withText("Show projects")).perform(scrollTo(), click());
      onView(withText(startsWith("No match.")))
        .perform(scrollTo())
        .check(matches(isDisplayed()));
      shot("empty-search");
      onView(withText("Clear search and filters")).perform(scrollTo(), click());
      onView(withId(MainActivity.FIRST_FIELD)).check(matches(withText("")));
      sc.onActivity(a -> a.go("Idea"));
      // Capture the settled form after the Explore keyboard and page transition.
      // The validation action below must reach the footer through a real scroll.
      shot("idea-empty");
      onView(withText("Create plan")).perform(scrollTo(), click());
      shot("invalid-idea");
      sc.onActivity(a -> a.go("Search"));
      onView(withId(MainActivity.FIRST_FIELD)).perform(
        scrollTo(),
        replaceText("Arduino"),
        closeSoftKeyboard()
      );
      onView(withText("Search offline")).perform(scrollTo(), click());
      shot("search-results");
      sc.onActivity(a -> {
        a.create("adder", "One-bit adder", "Logic check", "", -1);
        a.go("Sandbox");
      });
      onView(withText("Input A")).perform(scrollTo(), click());
      shot("sandbox");
      sc.onActivity(a -> {
        a.go("Today");
      });
    }
  }
}
