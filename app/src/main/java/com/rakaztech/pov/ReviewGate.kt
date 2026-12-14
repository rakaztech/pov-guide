package com.rakaztech.pov

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * تقييم التطبيق بطريقة جوجل الرسمية (In-App Review API: نافذة النجوم داخل التطبيق).
 * نفس قواعد نسخة الآيفون:
 * - ما تطلع أول ما يفتح التطبيق: تنتظر لين يفتحه 3 مرات، ويتصفح 6 أماكن، ويمر يومين.
 * - تطلع بلحظة حلوة: بعد ما يسكّر صفحة مكان، أو بعد ما يعجبه مكان.
 * - بدون نافذة من عندنا وبدون سؤال قبلها، ومرة وحدة لكل إصدار وكل 120 يوم.
 *   (وجوجل نفسها تحدد كم مرة تطلع النافذة.)
 */
class ReviewGate(private val ctx: Context) {
    private val p = ctx.getSharedPreferences("review", Context.MODE_PRIVATE)
    private val main = Handler(Looper.getMainLooper())

    companion object {
        const val MIN_SESSIONS = 3
        const val MIN_PLACE_OPENS = 6
        const val MIN_DAYS = 2
        const val DAYS_BETWEEN_ASKS = 120
        private const val DAY = 86_400_000L
        private const val SESSION_GAP = 30 * 60_000L
    }

    init {
        if (!p.contains("firstSeen")) p.edit().putLong("firstSeen", now()).apply()
    }

    private fun now() = System.currentTimeMillis()

    /** كل مرة يرجع للتطبيق بعد غياب نص ساعة أو أكثر = جلسة جديدة */
    fun sessionStarted() {
        val last = p.getLong("lastSession", 0L)
        val e = p.edit()
        if (now() - last > SESSION_GAP) e.putInt("sessions", p.getInt("sessions", 0) + 1)
        e.putLong("lastSession", now()).apply()
    }

    fun placeOpened() = p.edit().putInt("placeOpens", p.getInt("placeOpens", 0) + 1).apply()

    /** سكّر صفحة مكان: لحظة مناسبة */
    fun placeClosed(activity: Activity) = considerAsking(activity, 800)

    /** عجبه مكان: أحلى لحظة */
    fun placeLiked(activity: Activity) {
        p.edit().putInt("likes", p.getInt("likes", 0) + 1).apply()
        considerAsking(activity, 1200)
    }

    val isEligible: Boolean
        get() {
            val days = (now() - p.getLong("firstSeen", now())) / DAY.toDouble()
            return p.getInt("sessions", 0) >= MIN_SESSIONS &&
                p.getInt("placeOpens", 0) >= MIN_PLACE_OPENS &&
                days >= MIN_DAYS &&
                now() - p.getLong("lastAsk", 0L) > DAYS_BETWEEN_ASKS * DAY &&
                p.getString("askedVersion", null) != BuildConfig.VERSION_NAME
        }

    private fun considerAsking(activity: Activity, delayMs: Long) {
        if (!isEligible) return
        main.postDelayed({
            if (!isEligible || activity.isFinishing) return@postDelayed
            p.edit().putLong("lastAsk", now()).putString("askedVersion", BuildConfig.VERSION_NAME).apply()
            val manager = ReviewManagerFactory.create(activity)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful && !activity.isFinishing) {
                    manager.launchReviewFlow(activity, task.result)
                }
            }
        }, delayMs)
    }
}
