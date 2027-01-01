package studio.kitsue;

import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JourneyTest {

  void tap(String s) {
    onView(withText(s)).perform(scrollTo(), click());
  }

  @Test
  public void journey() throws Exception {
    try (
      ActivityScenario<MainActivity> activity = ActivityScenario.launch(
        MainActivity.class
      )
    ) {
      // Wait for asynchronous first read, with a bounded timeout.
      long limit = System.currentTimeMillis() + 5000;
      while (true) {
        try {
          // The welcome controls can exist behind the launch scene before handoff.
          onView(org.hamcrest.Matchers.allOf(withText("Skip for now"), isDisplayed()))
            .check(matches(isDisplayed()));
          break;
        } catch (androidx.test.espresso.NoMatchingViewException e) {
          if (System.currentTimeMillis() >= limit) throw e;
          Thread.sleep(80);
        }
      }
      GalleryTest.shot("onboarding");
      tap("Get started");
      tap("I have a working computer with USB-A");
      GalleryTest.shot("profile");
      tap("Save preferences");
      GalleryTest.shot("empty-today");
      onView(withText("You")).perform(click());
      onView(withText(startsWith("My Kit"))).perform(scrollTo(), click());
      GalleryTest.shot("inventory");
      tap("Add component");
      tap("Confirmed working");
      tap("Save item");
      onView(withText(containsString("Arduino Uno R3 · board × 1")))
        .perform(scrollTo())
        .check(matches(isDisplayed()));
      onView(withText("Today")).perform(click());
      tap("Find an idea");
      GalleryTest.shot("discovery");
      tap("Pocket tally counter");
      GalleryTest.shot("preview");
      tap("Create workspace");
      GalleryTest.shot("workspace-uno");
      onView(withText("Today")).perform(click());
      GalleryTest.shot("spark-today");
      tap("Open workspace");
      tap("Parts · ₹210");
      onView(withText(containsString("Avoided ₹650"))).check(
        matches(isDisplayed())
      );
      GalleryTest.shot("budget");
      tap("Back");
      tap("Continue build");
      tap("Placement guide");
      GalleryTest.shot("manual-placement");
      tap("I checked placement by hand");
      onView(withText("Record check")).perform(click());
      onView(withText("Confirm")).inRoot(isDialog()).perform(click());
      onView(withText(containsString("insufficient_visibility")))
        .perform(scrollTo())
        .check(matches(isDisplayed()));
      tap("Back");
      tap("Interactive lab");
      GalleryTest.shot("lab-gates");
      tap("Reset inputs");
      tap("Record simulation");
      onView(withText(containsString("AND 0")))
        .perform(scrollTo())
        .check(matches(isDisplayed()));
      tap("Back");
      tap("Smart Swap");
      GalleryTest.shot("compare");
      tap("ESP32");
      GalleryTest.shot("compare-selection");
      tap("Switch to ESP32");
      onView(withText("Cancel")).inRoot(isDialog()).perform(click());
      tap("Switch to ESP32");
      onView(withText("Confirm")).inRoot(isDialog()).perform(click());
      onView(withText("Wi-Fi tally counter")).check(matches(isDisplayed()));
      onView(withText("Parts · ₹724")).check(matches(isDisplayed()));
      tap("Continue build");
      onView(withText("Placement guide")).check(doesNotExist());
      GalleryTest.shot("step");
      tap("Mark step complete");
      GalleryTest.shot("progress");
      tap("Undo last step");
      tap("Code Studio");
      GalleryTest.shot("editor");
      tap("Save snippet");
      tap("Back");
      tap("Troubleshoot");
      tap("Unexpected output");
      tap("Retest");
      tap("Back");
      tap("Project tools");
      tap("Journal");
      onView(isAssignableFrom(android.widget.EditText.class)).perform(
        scrollTo(),
        replaceText("Fixture note only"),
        androidx.test.espresso.action.ViewActions.closeSoftKeyboard()
      );
      tap("Save entry");
      activity.recreate();
      onView(withText(containsString("Fixture note only")))
        .perform(scrollTo())
        .check(matches(isDisplayed()));
      onView(withText("Today")).perform(click());
      onView(withText("Lens")).perform(scrollTo(), click());
      onView(withText("Start analysis")).check(matches(isDisplayed()));
      androidx.test.espresso.Espresso.pressBack();
      onView(withText("Workshop")).perform(click());
      GalleryTest.shot("projects-uno");
      tap("I have an idea");
      onView(withId(MainActivity.FIRST_FIELD)).perform(
        scrollTo(),
        replaceText("Fixture manual idea"),
        androidx.test.espresso.action.ViewActions.closeSoftKeyboard()
      );
      GalleryTest.shot("idea-review");
      tap("Create plan");
      onView(withText("Confirm")).inRoot(isDialog()).perform(click());
      onView(withText("Manual plan")).check(matches(isDisplayed()));
      tap("Project tools");
      tap("Revise plan");
      onView(withId(MainActivity.FIRST_FIELD)).perform(
        scrollTo(),
        replaceText("A narrower goal"),
        androidx.test.espresso.action.ViewActions.closeSoftKeyboard()
      );
      tap("Save revision");
      onView(withText("Confirm")).inRoot(isDialog()).perform(click());
      tap("Project tools");
      onView(withText("Fixture manual idea"))
        .perform(scrollTo())
        .check(matches(isDisplayed()));
      tap("Restore revision 1");
      onView(withText("Cancel")).inRoot(isDialog()).perform(click());
      onView(withText(startsWith("A narrower goal")))
        .perform(scrollTo())
        .check(matches(isDisplayed()));
    }
  }
}
