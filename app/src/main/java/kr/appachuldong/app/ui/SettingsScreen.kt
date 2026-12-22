package kr.appachuldong.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import kr.appachuldong.app.data.Reminder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kr.appachuldong.app.data.JournalStore

/** 개인정보처리방침 웹 주소. GitHub Pages를 켜면 이 주소로 열려요. */
const val PRIVACY_URL = "https://lhh59818-prog.github.io/-/privacy-policy.html"

@Composable
fun SettingsScreen(store: JournalStore) {
    val ctx = LocalContext.current
    var confirm by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("우리 아이", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        var name by remember { mutableStateOf(store.childName) }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(10); store.setChild(name, store.childAge) },
            label = { Text("아이 이름이나 애칭 (선택)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text("나이 (나이에 맞는 놀이를 먼저 추천해요)", style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(4, 5, 6, 7, 8).forEach { a ->
                FilterChip(
                    selected = store.childAge == a,
                    onClick = { store.setChild(name, if (store.childAge == a) 0 else a) },
                    label = { Text(if (a == 8) "8세+" else "${a}세") },
                )
            }
        }
        Text(
            "이름과 나이는 이 휴대폰 안에만 저장돼요.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        InfoCard(
            "🙋 이 앱은",
            "4~7세 아이를 둔 아빠가 고민 없이 바로 놀아줄 수 있게 돕는 놀이 코치예요. " +
                "아빠가 아이와 나가 있는 동안 엄마에게는 온전한 쉬는 시간이 생겨요.",
        )
        InfoCard(
            "🔒 내 정보는 어디에?",
            "회원가입이 없고, 놀이 일지와 사진은 이 휴대폰 안에만 저장돼요. " +
                "어떤 서버로도 보내지 않아요. 사진은 직접 '엄마에게 보내기'를 누를 때만 공유돼요.",
        )
        OutlinedButton(
            onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("개인정보처리방침 보기") }

        OutlinedButton(onClick = { shareApp(ctx) }, modifier = Modifier.fillMaxWidth()) {
            Text("👍 친구 아빠에게 앱 소개하기")
        }
        Text("주말 아침 출동 알림", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        var remOn by remember { mutableStateOf(Reminder.isOn(ctx)) }
        var remHour by remember { mutableIntStateOf(Reminder.hour(ctx)) }
        var denied by remember { mutableStateOf(false) }
        val turnOn = rememberTurnOnReminder { ok -> remOn = ok; denied = !ok }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("토·일 아침에 놀이를 추천해 드려요", modifier = Modifier.weight(1f))
            Switch(
                checked = remOn,
                onCheckedChange = { on -> if (on) turnOn(remHour) else { Reminder.set(ctx, false); remOn = false } },
            )
        }
        if (remOn) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(8, 9, 10, 11).forEach { h ->
                    FilterChip(
                        selected = remHour == h,
                        onClick = { remHour = h; Reminder.set(ctx, true, h) },
                        label = { Text("오전 ${h}시") },
                    )
                }
            }
        }
        if (denied) {
            Text(
                "알림 권한이 꺼져 있어요. 휴대폰 설정 → 애플리케이션 → 아빠출동 → 알림에서 켤 수 있어요.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Text("데이터 관리", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        OutlinedButton(
            onClick = { confirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("모든 기록과 사진 지우기") }
        if (done) Text("모든 기록을 지웠어요.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "앱을 삭제해도 모든 기록이 함께 지워져요.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("모든 기록을 지울까요?") },
            text = { Text("놀이 일지, 사진, 배지가 모두 지워지고 되돌릴 수 없어요.") },
            confirmButton = {
                TextButton(onClick = { store.deleteAll(); confirm = false; done = true }) { Text("모두 지우기") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("취소") } },
        )
    }
}
