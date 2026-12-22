package kr.appachuldong.app.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kr.appachuldong.app.MainActivity
import kr.appachuldong.app.R
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * 주말 아침 출동 알림.
 * 토·일 고른 시간에 한 번씩 알려줘요. 정확한 시각 권한 없이 동작해서 몇 분 늦을 수 있어요.
 */
object Reminder {
    private const val CHANNEL = "weekend"
    private const val PREFS = "reminder"

    private val messages = listOf(
        "🚀 오늘 출동할까요? 세 번만 누르면 놀이가 나와요.",
        "☕ 엄마에게 커피 한 잔의 시간을 선물해 볼까요?",
        "🛋️ 방전된 아침이라도 OK. 누워서 하는 놀이도 있어요.",
        "🛝 걸어서 10분, 동네 놀이터가 제일 좋은 키즈카페예요.",
        "🏆 이번 주 미션, 아직 남아 있어요!",
    )

    fun isOn(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("on", false)
    fun hour(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("hour", 9)

    fun set(ctx: Context, on: Boolean, hour: Int = hour(ctx)) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("on", on).putInt("hour", hour).apply()
        if (on) scheduleNext(ctx) else cancel(ctx)
    }

    fun canNotify(ctx: Context) = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun pending(ctx: Context) = PendingIntent.getBroadcast(
        ctx, 1, Intent(ctx, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun scheduleNext(ctx: Context) {
        if (!isOn(ctx)) return
        val now = LocalDateTime.now()
        var t = now.toLocalDate().atTime(hour(ctx), 0)
        while (!t.isAfter(now) || (t.dayOfWeek != DayOfWeek.SATURDAY && t.dayOfWeek != DayOfWeek.SUNDAY)) {
            t = t.plusDays(1)
        }
        val ms = t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val am = ctx.getSystemService(AlarmManager::class.java)
        am.setWindow(AlarmManager.RTC_WAKEUP, ms, 15 * 60 * 1000L, pending(ctx))
    }

    private fun cancel(ctx: Context) {
        ctx.getSystemService(AlarmManager::class.java).cancel(pending(ctx))
    }

    fun show(ctx: Context) {
        if (!canNotify(ctx)) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "주말 출동 알림", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("아빠출동")
            .setContentText(messages.random())
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        nm.notify(1, n)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Reminder.scheduleNext(ctx)
            return
        }
        if (Reminder.isOn(ctx)) {
            Reminder.show(ctx)
            Reminder.scheduleNext(ctx)
        }
    }
}
