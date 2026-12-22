package kr.appachuldong.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kr.appachuldong.app.data.JournalStore
import kr.appachuldong.app.data.Play
import kr.appachuldong.app.data.Plays
import kr.appachuldong.app.data.Situation
import kr.appachuldong.app.data.minAge
import kr.appachuldong.app.data.safety

/**
 * 놀이 진행 모드: 휴대폰을 옆에 두고 큰 글씨로 한 단계씩 따라 해요.
 * 화면이 꺼지지 않고, 놀이 시간이 흘러가는 게 보여요.
 */
@Composable
fun PlayModeScreen(id: String, onFinish: (Play, Int) -> Unit) {
    val play = Plays.byId(id) ?: run { Text("놀이를 찾을 수 없어요."); return }
    // 0 = 첫마디, 1..n = 단계
    var step by rememberSaveable { mutableIntStateOf(0) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    var running by rememberSaveable { mutableStateOf(true) }
    val total = play.steps.size

    var askLeave by remember { mutableStateOf(false) }
    BackHandler(enabled = step > 0 && !askLeave) { askLeave = true }
    if (askLeave) {
        AlertDialog(
            onDismissRequest = { askLeave = false },
            title = { Text("놀이를 그만할까요?") },
            text = { Text("지금까지 논 것도 일지에 남길 수 있어요.") },
            confirmButton = {
                TextButton(onClick = { askLeave = false; running = false; onFinish(play, ((seconds + 59) / 60).coerceAtLeast(1)) }) {
                    Text("일지에 남기기")
                }
            },
            dismissButton = { TextButton(onClick = { askLeave = false }) { Text("계속 놀기") } },
        )
    }

    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            seconds++
        }
    }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${play.emoji} ${play.title}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            Text(
                "⏱ %d:%02d / %d분".format(seconds / 60, seconds % 60, play.minutes),
                fontWeight = FontWeight.Bold,
                color = if (seconds >= play.minutes * 60) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        }
        LinearProgressIndicator(
            progress = { step.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (step == 0) {
                    Text("💬 이렇게 시작해 보세요", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Text(play.script, fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                } else {
                    Text("$step / $total 단계", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Text(play.steps[step - 1], fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    if (step == total) {
                        Spacer(Modifier.height(20.dp))
                        Text("😎 ${play.dadPoint}", fontSize = 16.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        play.safety?.let { Text("⚠️ $it", style = MaterialTheme.typography.bodyMedium) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { if (step > 0) step-- },
                enabled = step > 0,
                modifier = Modifier.weight(1f).height(56.dp),
            ) { Text("이전") }
            if (step < total) {
                Button(onClick = { step++ }, modifier = Modifier.weight(2f).height(56.dp)) {
                    Text(if (step == 0) "시작!" else "다음 단계", fontSize = 18.sp)
                }
            } else {
                Button(
                    onClick = {
                        running = false
                        onFinish(play, ((seconds + 59) / 60).coerceAtLeast(1))
                    },
                    modifier = Modifier.weight(2f).height(56.dp),
                ) { Text("다 놀았다! 🎉", fontSize = 18.sp) }
            }
        }
        Text(
            "한 번 더 하고 싶으면 '이전'으로 돌아가 같은 놀이를 반복해도 돼요. 화면은 꺼지지 않아요.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SituationScreen(store: JournalStore, name: String, onOpen: (Play) -> Unit) {
    val s = Situation.entries.firstOrNull { it.name == name } ?: return
    val age = store.childAge
    val list = s.plays.sortedBy { if (age > 0 && it.minAge > age) 1 else 0 }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column {
                Text("${s.emoji} ${s.label}", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text(s.desc, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(list, key = { it.id }) { p ->
            PlayRow(p, onClick = { onOpen(p) }) {
                if (age > 0 && p.minAge > age) Text("${p.minAge}세~", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
