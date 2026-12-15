package com.hoshi.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private val purple = Color.rgb(174, 112, 255)
    private val backgroundColor = Color.rgb(15, 13, 22)
    private val apps = mutableListOf<AppEntry>()
    private lateinit var list: LinearLayout
    private lateinit var search: EditText

    data class AppEntry(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility = 0
        buildScreen()
        loadApps()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(12))
            setBackgroundColor(backgroundColor)
        }

        val brand = TextView(this).apply {
            text = "HOSHI"
            textSize = 27f
            letterSpacing = 0.18f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        root.addView(brand)

        val subtitle = TextView(this).apply {
            text = "خانه‌ی ساده و سریع"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(3), 0, dp(18))
        }
        root.addView(subtitle)

        search = EditText(this).apply {
            hint = "جست‌وجوی برنامه‌ها"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setPadding(dp(16), 0, dp(16), 0)
            background = rounded(Color.rgb(35, 30, 47), dp(16))
            addTextChangedListener(SimpleTextWatcher { renderApps(it) })
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(50)))

        val label = TextView(this).apply {
            text = "برنامه‌ها"
            textSize = 15f
            setTextColor(purple)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(2, dp(20), 0, dp(10))
        }
        root.addView(label)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "HOSHI  •  سبک، خلوت، بدون تبلیغ"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(12), 0, dp(4))
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val pm = packageManager
        @Suppress("DEPRECATION")
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        apps.clear()
        resolved.mapNotNull { info ->
            val packageName = info.activityInfo.packageName
            if (packageName == packageNameOfThisApp()) null
            else AppEntry(
                info.loadLabel(pm).toString(),
                packageName,
                info.loadIcon(pm)
            )
        }.distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
            .forEach { apps.add(it) }
        renderApps(search.text.toString())
    }

    private fun packageNameOfThisApp() = packageName

    private fun renderApps(query: String) {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val normalized = query.trim().lowercase(Locale.getDefault())
        val filtered = apps.filter { it.label.lowercase(Locale.getDefault()).contains(normalized) }
        if (filtered.isEmpty()) {
            list.addView(TextView(this).apply {
                text = if (apps.isEmpty()) "در حال بارگذاری برنامه‌ها…" else "برنامه‌ای پیدا نشد"
                textSize = 14f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(0, dp(28), 0, dp(28))
            })
            return
        }

        filtered.forEach { app ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(8), dp(10), dp(8))
                background = rounded(Color.rgb(25, 22, 33), dp(14))
                isClickable = true
                isFocusable = true
                setOnClickListener { launch(app.packageName) }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            row.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
            val name = TextView(this).apply {
                text = app.label
                textSize = 15f
                setTextColor(Color.WHITE)
                setPadding(dp(14), 0, 0, 0)
                maxLines = 1
            }
            row.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
            val arrow = TextView(this).apply {
                text = "›"
                textSize = 24f
                setTextColor(purple)
                gravity = Gravity.CENTER
            }
            row.addView(arrow, LinearLayout.LayoutParams(dp(24), dp(42)))
            val params = LinearLayout.LayoutParams(-1, dp(60))
            params.bottomMargin = dp(8)
            list.addView(row, params)
        }
    }

    private fun launch(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
