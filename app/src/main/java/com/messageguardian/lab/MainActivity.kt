package com.messageguardian.lab

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refresh()
    }

    private fun render() {
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 40, 36, 36)
            setBackgroundColor(0xFFF4F7FB.toInt())
        }
        scroll.addView(page)

        page.addView(TextView(this).apply {
            text = "Message Guardian"
            textSize = 27f
            setTextColor(0xFF102A43.toInt())
            typeface = Typeface.DEFAULT_BOLD
        })
        page.addView(TextView(this).apply {
            text = "WhatsApp Lab • نسخة اختبار"
            textSize = 15f
            setTextColor(0xFF486581.toInt())
            setPadding(0, 4, 0, 22)
        })

        val permissionButton = Button(this).apply {
            text = "تفعيل صلاحية الوصول للإشعارات"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        page.addView(permissionButton)

        status = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFF243B53.toInt())
            setPadding(0, 12, 0, 18)
        }
        page.addView(status)

        page.addView(TextView(this).apply {
            text = "سجل أحداث واتساب"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF102A43.toInt())
            setPadding(0, 12, 0, 10)
        })

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        actions.addView(Button(this).apply {
            text = "تحديث"
            setOnClickListener { refresh() }
        })
        actions.addView(Button(this).apply {
            text = "مسح السجل"
            setOnClickListener {
                EventStore.clear(this@MainActivity)
                refresh()
            }
        })
        page.addView(actions)

        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(list)

        page.addView(TextView(this).apply {
            text = "\nحدود الاختبار:\n• التطبيق يحفظ محتوى إشعارات واتساب التي تصل بعد تفعيل الصلاحية فقط.\n• إزالة الإشعار لا تثبت أن المرسل حذف الرسالة.\n• لا يمكن استنتاج مشاهدي الحالة المخفيين أو تجاوز إعدادات الخصوصية.\n• لا يتم الاتصال بخوادم واتساب ولا إرسال بياناتك إلى أي جهة."
            textSize = 13f
            setTextColor(0xFF52606D.toInt())
            setPadding(0, 22, 0, 12)
        })

        setContentView(scroll)
        refresh()
    }

    private fun refresh() {
        if (!::list.isInitialized) return
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
            ?.contains(packageName) == true
        status.text = if (enabled) "الصلاحية مفعّلة ✓" else "الصلاحية غير مفعّلة — فعّلها من الزر أعلاه"
        list.removeAllViews()
        val events = EventStore.all(this)
        if (events.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "لا توجد أحداث بعد. فعّل الصلاحية وانتظر إشعار واتساب تجريبيًا."
                textSize = 14f
                setTextColor(0xFF627D98.toInt())
                setPadding(0, 16, 0, 16)
            })
        } else {
            events.forEach { e ->
                val card = TextView(this).apply {
                    val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                        .format(java.util.Date(e.time))
                    text = "${e.kind}\n${e.title}\n${e.body}\n$date"
                    textSize = 14f
                    setTextColor(0xFF243B53.toInt())
                    setBackgroundColor(0xFFFFFFFF.toInt())
                    setPadding(22, 18, 22, 18)
                }
                val lp = LinearLayout.LayoutParams(-1, -2)
                lp.setMargins(0, 0, 0, 12)
                list.addView(card, lp)
            }
        }
    }
}
