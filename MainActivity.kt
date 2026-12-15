package com.example.parallelx

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.TextUtils

class MainActivity : Activity() {
    private val bg = Color.rgb(244, 250, 252)
    private val blue = Color.rgb(45, 129, 157)
    private val dark = Color.rgb(35, 45, 48)
    private lateinit var content: LinearLayout
    private var showingPicker = false

    data class AppItem(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        showHome()
    }

    private fun installedApps(): List<AppItem> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { ri: ResolveInfo ->
                val ai = ri.activityInfo ?: return@mapNotNull null
                AppItem(ri.loadLabel(packageManager).toString(), ai.packageName, ri.loadIcon(packageManager))
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun basePage(title: String) {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(24))
        }
        scroll.addView(content)
        setContentView(scroll)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = title
            textSize = 27f
            setTextColor(blue)
            setTypeface(null, Typeface.BOLD)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val menu = TextView(this).apply {
            text = "⋮"
            textSize = 30f
            setTextColor(dark)
            setPadding(dp(10), 0, dp(5), 0)
            setOnClickListener {
                PopupMenu(this@MainActivity, this).apply {
                    menu.add("Refresh").setOnMenuItemClickListener { showHome(); true }
                    menu.add("About").setOnMenuItemClickListener {
                        Toast.makeText(this@MainActivity, "ParallelX Multi App • Starter version", Toast.LENGTH_LONG).show()
                        true
                    }
                }.show()
            }
        }
        header.addView(menu)
        content.addView(header)
    }

    private fun showHome() {
        showingPicker = false
        basePage("ParallelX")
        addGap(42)
        addHeading("Recent")
        addGap(12)

        val recent = getSharedPreferences("recent", MODE_PRIVATE).getString("apps", "")!!
            .split("|").filter { it.isNotBlank() }.distinct().take(4)
        val all = installedApps()
        val recentApps = recent.mapNotNull { p -> all.find { it.packageName == p } }
        val recentCard = card()
        val recentRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        if (recentApps.isEmpty()) {
            val empty = TextView(this).apply {
                text = "आपके खोले गए ऐप यहाँ दिखाई देंगे"
                textSize = 14f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(20), dp(12), dp(20))
            }
            recentRow.addView(empty)
        } else {
            recentApps.forEach { app -> recentRow.addView(compactApp(app), LinearLayout.LayoutParams(0, dp(112), 1f)) }
        }
        recentCard.addView(recentRow)
        content.addView(recentCard)

        addGap(34)
        val appHeader = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val appTitle = TextView(this).apply {
            text = "App list"
            textSize = 25f
            setTextColor(dark)
        }
        appHeader.addView(appTitle, LinearLayout.LayoutParams(0, -2, 1f))
        val refresh = TextView(this).apply {
            text = "↻"
            textSize = 27f
            setTextColor(dark)
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { showHome() }
        }
        appHeader.addView(refresh)
        content.addView(appHeader)
        addGap(12)

        all.forEach { app -> content.addView(appCard(app)); addGap(12) }

        val plus = TextView(this).apply {
            text = "+"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(blue, 22)
            elevation = dp(5).toFloat()
            setOnClickListener { showPicker() }
        }
        val holder = FrameLayout(this).apply {
            addView(plus, FrameLayout.LayoutParams(dp(68), dp(68), Gravity.RIGHT))
        }
        content.addView(holder)
    }

    private fun showPicker() {
        showingPicker = true
        basePage("Add apps")
        addGap(22)
        addHeading("Choose an installed app")
        addGap(12)
        installedApps().forEach { app -> content.addView(appCard(app)); addGap(10) }
        val back = TextView(this).apply {
            text = "← Back"
            textSize = 17f
            setTextColor(blue)
            setPadding(0, dp(18), 0, dp(10))
            setOnClickListener { showHome() }
        }
        content.addView(back)
    }

    private fun appCard(app: AppItem): LinearLayout {
        val outer = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val icon = ImageView(this).apply { setImageDrawable(app.icon); scaleType = ImageView.ScaleType.FIT_CENTER }
        row.addView(icon, LinearLayout.LayoutParams(dp(66), dp(66)))
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), 0, 0, 0) }
        val name = TextView(this).apply {
            text = app.label; textSize = 19f; setTextColor(dark); maxLines = 1; ellipsize = TextUtils.TruncateAt.END
        }
        val sub = TextView(this).apply { text = app.packageName; textSize = 11f; setTextColor(Color.GRAY); maxLines = 1 }
        labels.addView(name); labels.addView(sub)
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        val open = TextView(this).apply {
            text = "Open"; textSize = 14f; setTextColor(blue)
            setPadding(dp(10), dp(10), dp(4), dp(10))
            setOnClickListener { launchApp(app) }
        }
        row.addView(open)
        outer.addView(row)
        outer.setOnClickListener { launchApp(app) }
        return outer
    }

    private fun compactApp(app: AppItem): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setOnClickListener { launchApp(app) }
            setPadding(dp(3), dp(4), dp(3), dp(4))
        }
        val icon = ImageView(this).apply { setImageDrawable(app.icon) }
        box.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
        val label = TextView(this).apply {
            text = app.label; textSize = 12f; setTextColor(dark); gravity = Gravity.CENTER
            maxLines = 1; ellipsize = TextUtils.TruncateAt.END
        }
        box.addView(label, LinearLayout.LayoutParams(-1, -2))
        return box
    }

    private fun launchApp(app: AppItem) {
        val launch = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launch != null) {
            val prefs = getSharedPreferences("recent", MODE_PRIVATE)
            val old = prefs.getString("apps", "")!!.split("|").filter { it.isNotBlank() && it != app.packageName }
            prefs.edit().putString("apps", (listOf(app.packageName) + old).take(4).joinToString("|")).apply()
            startActivity(launch)
        } else Toast.makeText(this, "यह ऐप सीधे नहीं खुल सका", Toast.LENGTH_SHORT).show()
    }

    private fun card(): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(Color.WHITE, 24)
            elevation = dp(1).toFloat()
        }
        return box
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), Color.rgb(232, 239, 241)) }

    private fun addHeading(text: String) {
        content.addView(TextView(this).apply { this.text = text; textSize = 25f; setTextColor(dark) })
    }
    private fun addGap(value: Int) { content.addView(Space(this), LinearLayout.LayoutParams(1, dp(value))) }
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
