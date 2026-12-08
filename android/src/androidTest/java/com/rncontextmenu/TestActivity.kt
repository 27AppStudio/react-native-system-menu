package com.rncontextmenu

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

/** Cards in three corners of a plain screen, standing in for React Native views. */
class TestActivity : AppCompatActivity() {
  lateinit var card: View
  lateinit var rightCard: View
  lateinit var bottomCard: View

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val root = FrameLayout(this)
    // In dp: CI's emulator is a small mdpi screen. Each card leaves room for the menu
    // below it (top cards) or only above it (bottom card).
    val dp = resources.displayMetrics.density
    val size = (100 * dp).toInt()
    val margin = (16 * dp).toInt()
    val top = (80 * dp).toInt()
    card = View(this)
    root.addView(card, FrameLayout.LayoutParams(size, size).apply { leftMargin = margin; topMargin = top })
    rightCard = View(this)
    root.addView(
      rightCard,
      FrameLayout.LayoutParams(size, size, Gravity.TOP or Gravity.RIGHT).apply { rightMargin = margin; topMargin = top },
    )
    bottomCard = View(this)
    root.addView(
      bottomCard,
      FrameLayout.LayoutParams(size, size, Gravity.BOTTOM or Gravity.LEFT).apply { leftMargin = margin; bottomMargin = margin },
    )
    setContentView(root)
  }
}
