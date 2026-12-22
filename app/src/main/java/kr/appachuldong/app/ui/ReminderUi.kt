package kr.appachuldong.app.ui

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import kr.appachuldong.app.data.Reminder

/** 알림 켜기. 안드로이드 13 이상이면 알림 권한을 먼저 물어봐요. 켜졌는지 결과를 알려줘요. */
@Composable
fun rememberTurnOnReminder(onResult: (Boolean) -> Unit): (Int) -> Unit {
    val ctx = LocalContext.current
    var pendingHour = Reminder.hour(ctx)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        Reminder.set(ctx, ok, pendingHour)
        onResult(ok)
    }
    return { hour ->
        pendingHour = hour
        if (Reminder.canNotify(ctx) || Build.VERSION.SDK_INT < 33) {
            Reminder.set(ctx, true, hour)
            onResult(true)
        } else {
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
