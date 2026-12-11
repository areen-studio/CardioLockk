package com.cardiolock.app

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var statusText: TextView
    private lateinit var timerText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var activityText: TextView
    private lateinit var startButton: Button
    private lateinit var setupText: TextView
    private lateinit var setupButton: Button
    private var wasUnlocked = false

    private val ticker = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 1000)
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun label(
        content: String,
        sizeSp: Float,
        bold: Boolean = false,
        color: String = "#0F172A",
        topDp: Int = 0
    ): TextView = TextView(this).apply {
        text = content
        textSize = sizeSp
        setTextColor(Color.parseColor(color))
        if (bold) setTypeface(null, Typeface.BOLD)
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(topDp) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(36), dp(20), dp(28))
        }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F8FAFC"))
            addView(root)
        })

        root.addView(label("CardioLock", 30f, bold = true))
        root.addView(
            label("Instagram stays locked until you finish 60 minutes of cardio today.", 15f, color = "#475569", topDp = 4)
        )

        statusText = label("", 22f, bold = true, topDp = 24)
        root.addView(statusText)

        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = (Store.GOAL_MS / 1000L).toInt()
            layoutParams = LinearLayout.LayoutParams(MATCH, dp(14)).apply { topMargin = dp(12) }
        }
        root.addView(progressBar)

        timerText = label("", 18f, topDp = 8)
        root.addView(timerText)

        activityText = label("", 16f, color = "#334155", topDp = 16)
        root.addView(activityText)

        startButton = Button(this).apply {
            setOnClickListener { toggleSession() }
        }
        root.addView(startButton, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(12) })

        root.addView(label("Setup", 18f, bold = true, topDp = 28))
        setupText = label("", 14f, color = "#475569", topDp = 6)
        root.addView(setupText)
        setupButton = Button(this).apply {
            text = "Open Accessibility settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        root.addView(setupButton)

        root.addView(label("50 cardio activities (tap one to pick it)", 18f, bold = true, topDp = 28))
        addActivityList(root)

        wasUnlocked = Store.isUnlocked(this)
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    private fun toggleSession() {
        if (Store.isRunning(this)) Store.stop(this) else Store.start(this)
        refresh()
    }

    private fun refresh() {
        val total = Store.totalMs(this)
        val unlocked = total >= Store.GOAL_MS

        progressBar.progress = (minOf(total, Store.GOAL_MS) / 1000L).toInt()
        timerText.text = "${Store.fmt(total)} / ${Store.fmt(Store.GOAL_MS)}"

        if (unlocked) {
            statusText.text = "🔓 Instagram is unlocked until midnight"
            statusText.setTextColor(Color.parseColor("#16A34A"))
        } else {
            statusText.text = "🔒 Instagram is locked, ${Store.fmt(Store.GOAL_MS - total)} to go"
            statusText.setTextColor(Color.parseColor("#DC2626"))
        }

        activityText.text = "Activity: ${Store.activity(this)}"
        startButton.text = if (Store.isRunning(this)) "Pause" else "Start cardio"

        val enabled = serviceEnabled()
        setupText.text = if (enabled) {
            "✅ The lock is active."
        } else {
            "⚠️ The lock is OFF. Open Accessibility settings, find CardioLock and turn it on. " +
                "If the switch is greyed out: App info, then the three-dot menu, then Allow restricted settings, and try again."
        }
        setupButton.visibility = if (enabled) View.GONE else View.VISIBLE

        if (unlocked && !wasUnlocked) {
            Toast.makeText(this, "Goal reached. Instagram is unlocked!", Toast.LENGTH_LONG).show()
        }
        wasUnlocked = unlocked
    }

    private fun serviceEnabled(): Boolean {
        val me = ComponentName(this, InstagramWatcherService::class.java)
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == me }
    }

    private fun addActivityList(root: LinearLayout) {
        var lastCategory = ""
        Activities.all.forEachIndexed { index, item ->
            if (item.category != lastCategory) {
                root.addView(label(item.category, 15f, bold = true, color = "#16A34A", topDp = 16))
                lastCategory = item.category
            }
            val row = label("${index + 1}. ${item.name}", 16f).apply {
                setPadding(0, dp(10), 0, dp(10))
                setOnClickListener {
                    Store.setActivity(this@MainActivity, item.name)
                    refresh()
                }
            }
            root.addView(row)
        }
    }
}
