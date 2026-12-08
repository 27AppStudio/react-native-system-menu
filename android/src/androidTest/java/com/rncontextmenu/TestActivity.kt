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
    card = View(this)
    root.addView(card, FrameLayout.LayoutParams(400, 400).apply { leftMargin = 40; topMargin = 300 })
    rightCard = View(this)
    root.addView(
      rightCard,
      FrameLayout.LayoutParams(400, 400, Gravity.TOP or Gravity.RIGHT).apply { rightMargin = 40; topMargin = 300 },
    )
    bottomCard = View(this)
    root.addView(
      bottomCard,
      FrameLayout.LayoutParams(400, 400, Gravity.BOTTOM or Gravity.LEFT).apply { leftMargin = 40; bottomMargin = 40 },
    )
    setContentView(root)
  }
}
