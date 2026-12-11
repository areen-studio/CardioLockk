package com.cardiolock.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/** Full-screen "Instagram is locked" screen shown over Instagram. */
class LockActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var info: TextView
    private lateinit var bar: ProgressBar

    private val ticker = object : Runnable {
        override fun run() {
            update()
            handler.postDelayed(this, 1000)
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(dp(28), dp(28), dp(28), dp(28))
        }

        fun tv(content: String, size: Float, bold: Boolean = false, top: Int = 0): TextView =
            TextView(this).apply {
                text = content
                textSize = size
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                if (bold) setTypeface(null, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(top) }
            }

        root.addView(tv("🔒", 64f))
        root.addView(tv("Instagram is locked", 26f, bold = true, top = 8))

        info = tv("", 16f, top = 12)
        root.addView(info)

        bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = (Store.GOAL_MS / 1000L).toInt()
            layoutParams = LinearLayout.LayoutParams(MATCH, dp(12)).apply { topMargin = dp(16) }
        }
        root.addView(bar)

        val startButton = Button(this).apply {
            text = "Start cardio"
            setOnClickListener {
                startActivity(Intent(this@LockActivity, MainActivity::class.java))
                finish()
            }
        }
        root.addView(startButton, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(28) })

        val homeButton = Button(this).apply {
            text = "Not now"
            setOnClickListener { goHome() }
        }
        root.addView(homeButton, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(8) })

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    private fun update() {
        val total = Store.totalMs(this)
        if (total >= Store.GOAL_MS) {
            finish()
            return
        }
        info.text = "Do 60 minutes of cardio to unlock it.\nToday: ${Store.fmt(total)} / ${Store.fmt(Store.GOAL_MS)}"
        bar.progress = (total / 1000L).toInt()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        goHome()
    }

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }
}
