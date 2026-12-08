package com.rncontextmenu

import android.graphics.Color
import android.text.Spanned
import android.os.SystemClock
import android.text.style.ForegroundColorSpan
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.Collections
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** The popup against the real AppCompat menu with the library's Material 3 theme. */
@RunWith(AndroidJUnit4::class)
class MenuPopupTest {
  private lateinit var scenario: ActivityScenario<TestActivity>
  private val picked: MutableList<String> = Collections.synchronizedList(mutableListOf())
  private var popup: MenuPopup? = null

  private val actions =
    listOf(
      MenuAction("invite", "Invite", ICON, destructive = false),
      MenuAction("edit", "Edit", null, destructive = false),
      MenuAction("delete", "Delete", ICON, destructive = true),
    )

  @Before
  fun setUp() {
    nightMode(AppCompatDelegate.MODE_NIGHT_NO)
    scenario = ActivityScenario.launch(TestActivity::class.java)
  }

  @After
  fun tearDown() {
    scenario.onActivity { popup?.dismiss() }
    idle()
    scenario.close()
    nightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
  }

  @Test
  fun showsEveryItemInOrder() {
    show()
    for (title in listOf("Invite", "Edit", "Delete")) {
      onView(withText(title)).inRoot(isPlatformPopup()).check(matches(isDisplayed()))
    }
  }

  @Test
  fun reportsThePickedId() {
    show()
    onView(withText("Edit")).inRoot(isPlatformPopup()).perform(click())
    idle()
    assertEquals(listOf("edit"), picked)
  }

  @Test
  fun colorsDestructiveItems() {
    show(destructiveColor = RED)
    onView(withText("Delete")).inRoot(isPlatformPopup()).check { view, _ ->
      val text = (view as TextView).text as Spanned
      val spans = text.getSpans(0, text.length, ForegroundColorSpan::class.java)
      assertEquals(RED, spans.single().foregroundColor)
    }
    onView(withText("Edit")).inRoot(isPlatformPopup()).check { view, _ ->
      val text = (view as TextView).text
      assertTrue(text !is Spanned || text.getSpans(0, text.length, ForegroundColorSpan::class.java).isEmpty())
    }
  }

  @Test
  fun opensWithItsCornerAtTheTouch() {
    show(x = 120f, y = 150f)
    onView(withText("Invite")).inRoot(isPlatformPopup()).check { view, _ ->
      val menu = view.rootView
      val at = IntArray(2).also(menu::getLocationOnScreen)
      val card = IntArray(2)
      scenario.onActivity { it.card.getLocationOnScreen(card) }
      // The popup's window may add a few pixels of shadow inset around the menu.
      assertTrue("left ${at[0]} vs ${card[0] + 120}", Math.abs(at[0] - (card[0] + 120)) < 48)
      assertTrue("top ${at[1]} vs ${card[1] + 150}", Math.abs(at[1] - (card[1] + 150)) < 48)
    }
  }

  @Test
  fun removesItsAnchorWhenDismissed() {
    show()
    scenario.onActivity { activity ->
      assertEquals(2, content(activity).childCount)
      popup?.dismiss()
    }
    idle()
    scenario.onActivity { activity -> assertEquals(1, content(activity).childCount) }
  }

  @Test
  fun followsNightMode() {
    // AppCompat recreates the activity itself.
    nightMode(AppCompatDelegate.MODE_NIGHT_YES)
    idle()
    show()
    onView(withText("Edit")).inRoot(isPlatformPopup()).check { view, _ ->
      val color = (view as TextView).currentTextColor
      // Material 3's dark surface text is light.
      assertTrue("text color ${Integer.toHexString(color)}", Color.luminance(color) > 0.5f)
    }
  }

  @Test
  fun picksTheRowTheFingerSlidesOntoAndLiftsFrom() {
    show()
    val edit = rowCentre("Edit")
    slide(MotionEvent.ACTION_MOVE, edit)
    slide(MotionEvent.ACTION_UP, edit)
    assertEquals(listOf("edit"), picked)
  }

  @Test
  fun staysOpenWhenTheFingerLiftsOffTheRows() {
    show()
    val edit = rowCentre("Edit")
    val away = floatArrayOf(edit[0], edit[1] + 2000f)
    slide(MotionEvent.ACTION_MOVE, edit)
    slide(MotionEvent.ACTION_MOVE, away)
    slide(MotionEvent.ACTION_UP, away)
    assertTrue(picked.isEmpty())
    onView(withText("Edit")).inRoot(isPlatformPopup()).check(matches(isDisplayed()))
  }

  @Test
  fun opensUnderTheCardFlushWithItsStart() {
    showUnder { it.card }
    val (menu, card) = bounds { it.card }
    assertNear("top", menu[1], card[3] + gap())
    assertNear("left", menu[0], card[0])
  }

  @Test
  fun opensFlushWithTheEndOfACardOnTheRight() {
    showUnder { it.rightCard }
    val (menu, card) = bounds { it.rightCard }
    assertNear("top", menu[1], card[3] + gap())
    assertNear("right", menu[2], card[2])
  }

  @Test
  fun opensAboveACardWithNoRoomBelow() {
    showUnder { it.bottomCard }
    val (menu, card) = bounds { it.bottomCard }
    assertNear("bottom", menu[3], card[1] - gap())
    assertNear("left", menu[0], card[0])
  }

  @Test
  fun keepsToTheCardsOuterEdgeRightToLeft() {
    scenario.onActivity { it.card.layoutDirection = View.LAYOUT_DIRECTION_RTL }
    showUnder { it.card }
    val (menu, card) = bounds { it.card }
    assertNear("left", menu[0], card[0])
  }

  private fun show(x: Float = 20f, y: Float = 20f, destructiveColor: Int? = null) {
    scenario.onActivity { activity ->
      popup = MenuPopup(activity.card, actions, destructiveColor) { picked += it }
      assertTrue(popup!!.show(activity, x, y))
    }
    settle()
  }

  private fun showUnder(host: (TestActivity) -> View) {
    scenario.onActivity { activity ->
      popup = MenuPopup(host(activity), actions, null) { picked += it }
      assertTrue(popup!!.showUnderHost(activity))
    }
    settle()
  }

  // Espresso doesn't wait for the popup's enter animation, and clicks refuse a row that
  // is still growing in. Emulators keep animations on.
  private fun settle() {
    idle()
    SystemClock.sleep(500)
    idle()
  }

  // The menu's visible surface and the host, as left, top, right, bottom on screen.
  private fun bounds(host: (TestActivity) -> View): Pair<IntArray, IntArray> {
    var menu = IntArray(4)
    onView(withText("Invite")).inRoot(isPlatformPopup()).check { view, _ -> menu = surface(view) }
    val card = IntArray(4)
    scenario.onActivity { activity ->
      val view = host(activity)
      val at = IntArray(2).also(view::getLocationOnScreen)
      card[0] = at[0]
      card[1] = at[1]
      card[2] = at[0] + view.width
      card[3] = at[1] + view.height
    }
    return menu to card
  }

  // The popup window's root. Its children can report stale screen positions right after
  // the window is placed; the root's is the window's.
  private fun surface(inside: View): IntArray {
    val root = inside.rootView
    val at = IntArray(2).also(root::getLocationOnScreen)
    return intArrayOf(at[0], at[1], at[0] + root.width, at[1] + root.height)
  }

  private fun gap() = (8 * InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics.density).toInt()

  private fun assertNear(edge: String, actual: Int, expected: Int) =
    assertTrue("$edge $actual vs $expected", Math.abs(actual - expected) <= 4)

  // The centre of a row, in the card's coordinates.
  private fun rowCentre(title: String): FloatArray {
    var centre = FloatArray(2)
    onView(withText(title)).inRoot(isPlatformPopup()).check { view, _ ->
      var row = view
      while (row.parent !is android.widget.ListView) row = row.parent as View
      val at = IntArray(2).also(row::getLocationOnScreen)
      centre = floatArrayOf(at[0] + row.width / 2f, at[1] + row.height / 2f)
    }
    val card = IntArray(2)
    scenario.onActivity { it.card.getLocationOnScreen(card) }
    return floatArrayOf(centre[0] - card[0], centre[1] - card[1])
  }

  private fun slide(action: Int, at: FloatArray) {
    scenario.onActivity {
      val now = SystemClock.uptimeMillis()
      val event = MotionEvent.obtain(now, now, action, at[0], at[1], 0)
      popup!!.forward(event)
      event.recycle()
    }
    idle()
  }

  private fun content(activity: TestActivity): FrameLayout =
    activity.findViewById<View>(android.R.id.content) as FrameLayout

  private fun nightMode(mode: Int) =
    InstrumentationRegistry.getInstrumentation().runOnMainSync {
      AppCompatDelegate.setDefaultNightMode(mode)
    }

  private fun idle() = InstrumentationRegistry.getInstrumentation().waitForIdleSync()

  private companion object {
    const val ICON = "ic_test"
    val RED = Color.rgb(255, 59, 48)
  }
}
