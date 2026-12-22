@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package kr.appachuldong.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import kr.appachuldong.app.data.Situation
import kr.appachuldong.app.data.Reminder
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kr.appachuldong.app.data.Energy
import kr.appachuldong.app.data.JournalStore
import kr.appachuldong.app.data.Missions
import kr.appachuldong.app.data.Play
import kr.appachuldong.app.data.PlayPlace
import kr.appachuldong.app.data.Plays

@Composable
fun TodayScreen(
    store: JournalStore,
    onOpen: (Play) -> Unit,
    onStart: (Play) -> Unit,
    onSituation: (Situation) -> Unit,
) {
    var energy by rememberSaveable { mutableStateOf<Energy?>(null) }
    var minutes by rememberSaveable { mutableIntStateOf(0) }
    var place by rememberSaveable { mutableStateOf<PlayPlace?>(null) }
    var pick by rememberSaveable { mutableIntStateOf(0) }

    val resultView = remember { BringIntoViewRequester() }
    val ready = energy != null && minutes > 0 && place != null
    val results = if (ready) remember3(energy!!, minutes, place!!, store) else emptyList()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TitleCard(store)
        ReminderInvite()
        Text("오늘 ${store.withChild()} 뭐 하고 놀지?", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text("세 번만 누르면 바로 시작할 놀이를 골라 드려요.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("이런 상황이라면 바로", fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Situation.entries.forEach { s ->
                AssistChip(onClick = { onSituation(s) }, label = { Text("${s.emoji} ${s.label}") })
            }
        }

        ChoiceRow("1. 아빠 체력", Energy.entries.map { "${it.emoji} ${it.label}" }, energy?.ordinal) {
            energy = Energy.entries[it]; pick = 0
        }
        ChoiceRow("2. 놀 시간", listOf("10분", "30분", "1시간"), listOf(10, 30, 60).indexOf(minutes).takeIf { it >= 0 }) {
            minutes = listOf(10, 30, 60)[it]; pick = 0
        }
        ChoiceRow("3. 장소", listOf("🏠 집", "🌳 밖"), place?.let { if (it == PlayPlace.HOME) 0 else 1 }) {
            place = if (it == 0) PlayPlace.HOME else PlayPlace.OUT; pick = 0
        }

        if (ready) {
            if (results.isEmpty()) {
                Text("조건에 맞는 놀이가 없어요. 시간을 늘리거나 장소를 바꿔 보세요.")
            } else {
                val play = results[pick % results.size]
                RecommendCard(
                    play,
                    onOpen = { onOpen(play) },
                    onStart = { onStart(play) },
                    onNext = { pick++ },
                    modifier = Modifier.bringIntoViewRequester(resultView),
                )
                // 세 번째를 고르면 추천 카드가 화면 밖에 있어서, 자동으로 스크롤해 보여 줘요.
                LaunchedEffect(energy, minutes, place, pick) { resultView.bringIntoView() }
            }
        }

        Spacer(Modifier.height(4.dp))
        SectionTitle("이번 주 미션")
        Text(
            "셋 다 깨면 배지 1개! 지금까지 받은 배지 🏅 ${store.badgeCount()}개",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Missions.thisWeek().forEach { m ->
            val done = store.doneThisWeek(m.id)
            PlayRow(m, onClick = { onOpen(m) }) {
                Text(if (done) "✅" else "⬜", fontSize = 22.sp)
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceAround) {
                Stat("이번 달 놀이", "${store.thisMonth().size}회", Modifier.weight(1f))
                Stat("연속 주", "${store.weekStreak()}주", Modifier.weight(1f))
                Stat("엄마 자유시간", hoursText(store.totalFreeMinutes()), Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** 선택이 바뀔 때만 순서를 섞어요. */
@Composable
private fun remember3(energy: Energy, minutes: Int, place: PlayPlace, store: JournalStore): List<Play> =
    androidx.compose.runtime.remember(energy, minutes, place, store.childAge) {
        Plays.recommend(energy, minutes, place, store.childAge, store.recentPlayIds())
    }

@Composable
private fun ChoiceRow(label: String, options: List<String>, selected: Int?, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEachIndexed { i, opt ->
                FilterChip(
                    selected = selected == i,
                    onClick = { onSelect(i) },
                    label = { Text(opt, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun RecommendCard(
    play: Play,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("오늘의 놀이", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(play.emoji, fontSize = 40.sp)
                Spacer(Modifier.width(10.dp))
                Text(play.title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("${play.energy.emoji} ${play.energy.label} · ⏱ ${play.minutes}분 · 준비물: ${play.materials}", style = MaterialTheme.typography.bodyMedium)
            Text("첫마디", fontWeight = FontWeight.Bold)
            Text(play.script, fontSize = 17.sp)
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("▶ 바로 시작", fontSize = 17.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpen, modifier = Modifier.weight(1f)) { Text("자세히 보기") }
                OutlinedButton(onClick = onNext, modifier = Modifier.weight(1f)) { Text("🔄 다른 놀이") }
            }
        }
    }
}

@Composable
fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

fun hoursText(min: Int): String = when {
    min == 0 -> "0시간"
    min % 60 == 0 -> "${min / 60}시간"
    min < 60 -> "${min}분"
    else -> "${min / 60}시간 ${min % 60}분"
}

@Composable
private fun TitleCard(store: JournalStore) {
    val count = store.entries.size
    val t = store.title()
    val next = t.next
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t.emoji, fontSize = 28.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("지금 나는", color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f), fontSize = 13.sp)
                    Text(t.label, color = MaterialTheme.colorScheme.onSecondary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
            }
            Text(t.line, color = MaterialTheme.colorScheme.onSecondary, fontSize = 14.sp)
            if (next != null) {
                LinearProgressIndicator(
                    progress = { ((count - t.min).toFloat() / (next.min - t.min)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.2f),
                )
                Text(
                    "${next.emoji} ${next.label}까지 놀이 ${next.min - count}번 남았어요",
                    color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f), fontSize = 13.sp,
                )
            }
        }
    }
}

/** 알림이 꺼져 있으면 한 번 권해요. "괜찮아요"를 누르면 다시 안 보여요. */
@Composable
private fun ReminderInvite() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("reminder", android.content.Context.MODE_PRIVATE) }
    var show by remember { mutableStateOf(!Reminder.isOn(ctx) && !prefs.getBoolean("inviteClosed", false)) }
    if (!show) return
    val close = { prefs.edit().putBoolean("inviteClosed", true).apply(); show = false }
    val turnOn = rememberTurnOnReminder { close() }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⏰ 주말 아침에 알려 드릴까요?", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("토·일 오전 9시에 \"오늘 출동할까요?\" 한 번만 알려 드려요. 설정에서 언제든 끌 수 있어요.")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { turnOn(9) }, modifier = Modifier.weight(1f)) { Text("알림 받기") }
                OutlinedButton(onClick = close, modifier = Modifier.weight(1f)) { Text("괜찮아요") }
            }
        }
    }
}
