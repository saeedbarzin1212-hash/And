package com.lana.bot

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context

class MainActivity : Activity() {
    private val bg = Color.rgb(13, 20, 29)
    private val card = Color.rgb(25, 36, 49)
    private val green = Color.rgb(33, 201, 151)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 180, 195)
    private val prefs by lazy { getSharedPreferences("lana_settings", Context.MODE_PRIVATE) }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            setBackgroundColor(bg)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        scroll.addView(root)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "LANA BOT"
            textSize = 27f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }
        val badge = TextView(this).apply {
            text = "نسخه اندروید"
            textSize = 11f
            setTextColor(green)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setBackgroundColor(card)
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(badge)
        root.addView(header)
        root.addView(text("پنل مدیریت ربات معاملاتی", 14f, muted).apply { setPadding(0, dp(5), 0, dp(18)) })

        val statusCard = panel()
        statusCard.addView(text("وضعیت برنامه", 17f, white, true))
        statusCard.addView(text("آماده تنظیمات  •  اتصال به MT5 هنوز فعال نشده", 13f, muted))
        root.addView(statusCard)

        val modeCard = panel()
        modeCard.addView(text("حالت معامله", 17f, white, true))
        val mode = Spinner(this)
        val modes = listOf("طبق روند M1", "فقط خرید", "فقط فروش", "خرید و فروش یکی‌درمیان")
        mode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, modes)
        mode.setSelection(prefs.getInt("mode", 0))
        modeCard.addView(mode)
        root.addView(modeCard)

        val settingsCard = panel()
        settingsCard.addView(text("تنظیمات معاملات", 17f, white, true))
        val lot = field("حجم معامله (لات)", "0.01")
        val maxPos = field("حداکثر معاملات هم‌زمان", "10")
        val tp = field("حد سود هر معامله (دلار)", "0.08")
        val sl = field("حد ضرر هر معامله (دلار)", "1.00")
        val basketTp = field("حد سود تجمعی (دلار)", "4.00")
        val basketSl = field("حد ضرر تجمعی (دلار)", "4.00")
        val seconds = field("فاصله بررسی (ثانیه)", "5")
        val timeframe = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("M1", "M5", "M15"))
            setSelection(prefs.getInt("tf", 0))
        }
        settingsCard.addView(label("تایم‌فریم"))
        settingsCard.addView(timeframe)
        listOf(
            "lot" to lot, "max" to maxPos, "tp" to tp, "sl" to sl,
            "btp" to basketTp, "bsl" to basketSl, "sec" to seconds
        ).forEach { (_, view) -> settingsCard.addView(view) }
        root.addView(settingsCard)

        val actionCard = panel()
        actionCard.addView(text("کنترل ربات", 17f, white, true))
        val enabled = Switch(this).apply {
            text = "اجازه ورود معاملات"
            setTextColor(white)
            isChecked = prefs.getBoolean("enabled", false)
        }
        actionCard.addView(enabled)
        val emergency = Button(this).apply {
            text = "توقف اضطراری ورودهای جدید"
            setTextColor(white)
            setBackgroundColor(Color.rgb(170, 55, 65))
        }
        actionCard.addView(emergency)
        root.addView(actionCard)

        val save = Button(this).apply {
            text = "ذخیره تنظیمات"
            textSize = 16f
            setTextColor(Color.rgb(8, 25, 25))
            setBackgroundColor(green)
        }
        root.addView(save, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(12) })

        val note = text("این نسخه فعلاً رابط اندرویدی است و تنظیمات را روی گوشی ذخیره می‌کند. برای کنترل واقعی معاملات، در مرحله بعد باید اتصال امن به لپ‌تاپ و اکسپرت MT5 اضافه شود. توقف اضطراری فعلاً فقط وضعیت داخل برنامه را تغییر می‌دهد.", 12f, muted)
        note.setPadding(dp(4), dp(14), dp(4), 0)
        root.addView(note)

        save.setOnClickListener {
            try {
                prefs.edit()
                    .putInt("mode", mode.selectedItemPosition)
                    .putInt("tf", timeframe.selectedItemPosition)
                    .putString("lot", lot.text.toString())
                    .putString("max", maxPos.text.toString())
                    .putString("tp", tp.text.toString())
                    .putString("sl", sl.text.toString())
                    .putString("btp", basketTp.text.toString())
                    .putString("bsl", basketSl.text.toString())
                    .putString("sec", seconds.text.toString())
                    .putBoolean("enabled", enabled.isChecked)
                    .apply()
                Toast.makeText(this, "تنظیمات روی گوشی ذخیره شد", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "خطا در ذخیره تنظیمات", Toast.LENGTH_SHORT).show()
            }
        }
        emergency.setOnClickListener {
            enabled.isChecked = false
            prefs.edit().putBoolean("enabled", false).apply()
            Toast.makeText(this, "ورود معاملات در رابط برنامه غیرفعال شد؛ هنوز به MT5 فرمانی ارسال نشده است.", Toast.LENGTH_LONG).show()
        }
    }

    private fun panel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(13), dp(14), dp(14))
        setBackgroundColor(card)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = dp(12)
        layoutParams = lp
    }

    private fun text(s: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = s
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(7))
        }

    private fun label(s: String) = text(s, 13f, muted).apply { setPadding(0, dp(8), 0, dp(2)) }

    private fun field(hintText: String, defaultValue: String): EditText {
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        wrap.addView(label(hintText))
        val e = EditText(this).apply {
            hint = defaultValue
            setText(prefs.getString(keyFor(hintText), defaultValue))
            textSize = 15f
            setTextColor(white)
            setHintTextColor(muted)
            setSingleLine(true)
            setPadding(dp(10), 0, dp(10), 0)
            setBackgroundColor(Color.rgb(36, 49, 64))
        }
        wrap.addView(e, LinearLayout.LayoutParams(-1, dp(46)))
        // Save key is inferred from the displayed field label in the click handler mapping.
        e.tag = hintText
        return e
    }

    private fun keyFor(s: String): String = when {
        s.contains("حجم") -> "lot"
        s.contains("حداکثر") -> "max"
        s.contains("حد سود هر") -> "tp"
        s.contains("حد ضرر هر") -> "sl"
        s.contains("حد سود تجمعی") -> "btp"
        s.contains("حد ضرر تجمعی") -> "bsl"
        else -> "sec"
    }
}
