package com.danashahr.purplenebula

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private data class AppEntry(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)
    private val apps = mutableListOf<AppEntry>()
    private lateinit var grid: GridLayout
    private lateinit var search: EditText
    private lateinit var timeView: TextView
    private lateinit var dateView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 4, 18)
        window.navigationBarColor = Color.rgb(8, 4, 18)
        buildApps()
        setContentView(createHome())
        renderApps("")
    }

    override fun onResume() {
        super.onResume()
        if (::timeView.isInitialized) {
            timeView.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            dateView.text = SimpleDateFormat("EEEE، d MMMM", Locale("fa" )).format(Date())
        }
    }

    private fun buildApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(intent, 0)
        for (ri in resolved) {
            val ai = ri.activityInfo.applicationInfo
            if (ai.packageName == packageName) continue
            val label = ri.loadLabel(packageManager)?.toString() ?: ai.packageName
            apps.add(AppEntry(label, ai.packageName, ri.loadIcon(packageManager)))
        }
        apps.sortBy { it.label.lowercase(Locale.getDefault()) }
    }

    private fun createHome(): View {
        val root = FrameLayout(this)
        val wallpaper = ImageView(this).apply {
            setImageResource(R.drawable.purple_nebula_wallpaper)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        root.addView(wallpaper, FrameLayout.LayoutParams(-1, -1))
        val shade = View(this).apply { setBackgroundColor(0x66060012) }
        root.addView(shade, FrameLayout.LayoutParams(-1, -1))

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(12))
        }
        root.addView(content, FrameLayout.LayoutParams(-1, -1))

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val clockBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        timeView = TextView(this).apply {
            textSize = 42f; setTextColor(Color.WHITE); typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            setShadowLayer(18f, 0f, 0f, 0xFFB44CFF.toInt())
        }
        dateView = TextView(this).apply {
            textSize = 14f; setTextColor(0xFFE4D5FF.toInt())
            text = SimpleDateFormat("EEEE، d MMMM", Locale("fa")).format(Date())
        }
        clockBox.addView(timeView); clockBox.addView(dateView)
        val brand = TextView(this).apply {
            text = "PURPLE\nNEBULA"; textSize = 15f; gravity = Gravity.END
            setTextColor(0xFFE8C8FF.toInt()); typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.12f
        }
        top.addView(clockBox); top.addView(brand)
        content.addView(top)

        val subtitle = TextView(this).apply {
            text = "فضای شخصی تو، با رنگ بنفش"; textSize = 13f; setTextColor(0xFFDCC5F5.toInt())
            setPadding(0, dp(12), 0, dp(16))
        }
        content.addView(subtitle)

        search = EditText(this).apply {
            hint = "جست‌وجوی برنامه‌ها…"; textSize = 15f; setTextColor(Color.WHITE); setHintTextColor(0xFFB9A6C9.toInt())
            singleLine = true; setPadding(dp(16), 0, dp(16), 0)
            background = rounded(0xB8170D25.toInt(), 0xFF9B42E8.toInt(), 28)
        }
        content.addView(search, LinearLayout.LayoutParams(-1, dp(50)))

        val appsTitle = TextView(this).apply {
            text = "برنامه‌های من"; textSize = 17f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD; setPadding(2, dp(20), 0, dp(12))
        }
        content.addView(appsTitle)

        val scroll = ScrollView(this).apply { clipToPadding = false }
        grid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = false }
        scroll.addView(grid, ScrollView.LayoutParams(-1, -2))
        content.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "✦  BLACK  •  PURPLE  •  NEBULA  ✦"; gravity = Gravity.CENTER
            textSize = 10f; letterSpacing = 0.16f; setTextColor(0xFFDCB6FF.toInt())
            setPadding(0, dp(10), 0, dp(4))
        }
        content.addView(footer)

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { renderApps(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: Editable?) {}
        })
        return root
    }

    private fun renderApps(query: String) {
        if (!::grid.isInitialized) return
        grid.removeAllViews()
        val filtered = apps.filter { it.label.contains(query, true) }
        val width = resources.displayMetrics.widthPixels
        val cellWidth = (width - dp(44)) / 4
        for (app in filtered) {
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(dp(3), dp(8), dp(3), dp(12))
                isClickable = true; isFocusable = true
                background = android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x55D18BFF), rounded(0x00000000, 0, 18), null)
                setOnClickListener {
                    val launch = packageManager.getLaunchIntentForPackage(app.packageName)
                    if (launch != null) startActivity(launch) else Toast.makeText(this@MainActivity, "برنامه باز نشد", Toast.LENGTH_SHORT).show()
                }
            }
            val iconFrame = FrameLayout(this).apply {
                background = rounded(0xD90B0617.toInt(), 0xFF9D39F5.toInt(), 22)
                elevation = dp(5).toFloat()
            }
            val icon = ImageView(this).apply { setImageDrawable(app.icon); scaleType = ImageView.ScaleType.FIT_CENTER; setPadding(dp(13), dp(13), dp(13), dp(13)) }
            iconFrame.addView(icon, FrameLayout.LayoutParams(-1, -1))
            item.addView(iconFrame, LinearLayout.LayoutParams(dp(58), dp(58)))
            val label = TextView(this).apply {
                text = app.label; textSize = 11f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
                maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
                setShadowLayer(5f, 0f, 1f, Color.BLACK); setPadding(0, dp(6), 0, 0)
            }
            item.addView(label, LinearLayout.LayoutParams(-1, dp(38)))
            grid.addView(item, GridLayout.LayoutParams().apply {
                width = cellWidth; height = dp(112); setMargins(0, 0, 0, 0)
            })
        }
        if (filtered.isEmpty()) {
            val empty = TextView(this).apply { text = "برنامه‌ای پیدا نشد"; setTextColor(Color.WHITE); textSize = 14f; gravity = Gravity.CENTER; setPadding(0, dp(24), 0, dp(24)) }
            grid.addView(empty, GridLayout.LayoutParams().apply { width = -1; height = dp(70); columnSpec = GridLayout.spec(0, 4) })
        }
    }

    private fun rounded(fill: Int, stroke: Int, radius: Int): GradientDrawable = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(radius).toFloat()
        if (stroke != 0) setStroke(dp(1), stroke)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
