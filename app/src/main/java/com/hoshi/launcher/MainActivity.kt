package com.hoshi.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class MainActivity : Activity() {
    private val purple = Color.rgb(174, 112, 255)
    private val bg = Color.rgb(13, 11, 20)
    private val panel = Color.rgb(29, 25, 39)
    private val apps = mutableListOf<AppEntry>()
    private lateinit var root: FrameLayout
    private lateinit var drawer: LinearLayout
    private lateinit var drawerList: LinearLayout
    private lateinit var drawerSearch: EditText
    private var drawerOpen = false
    private var downY = 0f

    data class AppEntry(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        loadApps()
        buildLauncher()
    }

    private fun buildLauncher() {
        root = FrameLayout(this).apply { setBackgroundColor(bg) }
        val home = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(16))
            setBackgroundColor(bg)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(22), 0, dp(22))
        }
        val clock = TextView(this).apply {
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            textSize =  fifty()
            letterSpacing = 0.04f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        top.addView(clock, LinearLayout.LayoutParams(-1, -2))
        val date = TextView(this).apply {
            text = SimpleDateFormat("EEEE، d MMMM", Locale("fa")).format(Date())
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, 0)
        }
        top.addView(date)
        home.addView(top)

        val searchBox = TextView(this).apply {
            text = "⌕     جست‌وجوی برنامه‌ها"
            textSize = 15f
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.LTGRAY)
            setPadding(dp(18), 0, dp(18), 0)
            background = rounded(panel, dp(18))
            isClickable = true
            isFocusable = true
            setOnClickListener { showDrawer() }
        }
        home.addView(searchBox, LinearLayout.LayoutParams(-1, dp(52)))

        val section = TextView(this).apply {
            text = "برنامه‌های من"
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(2), dp(25), 0, dp(12))
        }
        home.addView(section)

        val homeScroll = ScrollView(this).apply {
            overScrollMode = View.OVER_SCROLL_NEVER
            isFillViewport = false
        }
        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        val shown = apps.take(16)
        shown.forEach { app -> grid.addView(homeAppCell(app), GridLayout.LayoutParams().apply {
            width = 0
            height = dp(104)
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            setMargins(dp(2), dp(3), dp(2), dp(3))
        }) }
        homeScroll.addView(grid)
        home.addView(homeScroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(10), dp(8), dp(4))
            background = rounded(Color.rgb(25, 21, 34), dp(22))
        }
        val dock = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        apps.take(4).forEach { app ->
            dock.addView(dockIcon(app), LinearLayout.LayoutParams(0, dp(58), 1f))
        }
        bottom.addView(dock, LinearLayout.LayoutParams(-1, dp(58)))
        val allApps = TextView(this).apply {
            text = "˄     همهٔ برنامه‌ها"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(purple)
            setPadding(0, dp(5), 0, dp(2))
            setOnClickListener { showDrawer() }
        }
        bottom.addView(allApps, LinearLayout.LayoutParams(-1, dp(30)))
        home.addView(bottom)

        root.addView(home, FrameLayout.LayoutParams(-1, -1))
        buildDrawer()
        root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { downY = event.y; true }
                MotionEvent.ACTION_UP -> {
                    val delta = downY - event.y
                    if (!drawerOpen && delta > dp(65)) showDrawer()
                    else if (drawerOpen && delta < -dp(65)) hideDrawer()
                    true
                }
                else -> true
            }
        }
        setContentView(root)
    }

    private fun buildDrawer() {
        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(34), dp(20), dp(12))
            setBackgroundColor(bg)
            visibility = View.GONE
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "همهٔ برنامه‌ها"
            textSize = 23f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val close = TextView(this).apply {
            text = "⌄"
            textSize = 28f
            setTextColor(purple)
            gravity = Gravity.CENTER
            setOnClickListener { hideDrawer() }
        }
        header.addView(close, LinearLayout.LayoutParams(dp(42), dp(42)))
        drawer.addView(header)

        drawerSearch = EditText(this).apply {
            hint = "جست‌وجو"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setPadding(dp(16), 0, dp(16), 0)
            background = rounded(panel, dp(16))
            addTextChangedListener(SimpleTextWatcher { renderDrawer(it) })
        }
        val searchParams = LinearLayout.LayoutParams(-1, dp(50))
        searchParams.topMargin = dp(18)
        drawer.addView(drawerSearch, searchParams)

        val scroll = ScrollView(this).apply { overScrollMode = View.OVER_SCROLL_NEVER }
        drawerList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(drawerList)
        drawer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(drawer, FrameLayout.LayoutParams(-1, -1))
        renderDrawer("")
    }

    private fun homeAppCell(app: AppEntry): View {
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setOnClickListener { launch(app.packageName) }
        }
        val icon = ImageView(this).apply {
            setImageDrawable(app.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        cell.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
        val name = TextView(this).apply {
            text = app.label
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(0, dp(7), 0, 0)
        }
        cell.addView(name, LinearLayout.LayoutParams(-1, -2))
        return cell
    }

    private fun dockIcon(app: AppEntry): View {
        return ImageView(this).apply {
            setImageDrawable(app.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(8), dp(5), dp(8), dp(5))
            contentDescription = app.label
            setOnClickListener { launch(app.packageName) }
        }
    }

    private fun renderDrawer(query: String) {
        if (!::drawerList.isInitialized) return
        drawerList.removeAllViews()
        val q = query.trim().lowercase(Locale.getDefault())
        val filtered = apps.filter { it.label.lowercase(Locale.getDefault()).contains(q) }
        val grid = GridLayout(this).apply { columnCount = 4; alignmentMode = GridLayout.ALIGN_BOUNDS }
        filtered.forEach { app ->
            grid.addView(homeAppCell(app), GridLayout.LayoutParams().apply {
                width = 0
                height = dp(104)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(2), dp(7), dp(2), dp(7))
            })
        }
        drawerList.addView(grid)
        if (filtered.isEmpty()) drawerList.addView(TextView(this).apply {
            text = "برنامه‌ای پیدا نشد"
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(30), 0, dp(30))
        })
    }

    private fun showDrawer() {
        drawerOpen = true
        drawer.visibility = View.VISIBLE
        drawerSearch.setText("")
        drawerSearch.requestFocus()
    }

    private fun hideDrawer() {
        drawerOpen = false
        drawer.visibility = View.GONE
    }

    override fun onBackPressed() {
        if (drawerOpen) hideDrawer() else super.onBackPressed()
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val pm = packageManager
        @Suppress("DEPRECATION")
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        apps.clear()
        resolved.mapNotNull { info ->
            val packageName = info.activityInfo.packageName
            if (packageName == this@MainActivity.packageName) null else AppEntry(
                info.loadLabel(pm).toString(), packageName, info.loadIcon(pm)
            )
        }.distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
            .forEach { apps.add(it) }
    }

    private fun launch(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        startActivity(intent)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun fifty() =  fiftyValue()
    private fun fiftyValue() =  fiftyNumber()
    private fun fiftyNumber() =  fiftyFloat()
    private fun fiftyFloat() = 50f
}
