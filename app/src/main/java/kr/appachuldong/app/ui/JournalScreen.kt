@file:OptIn(ExperimentalMaterial3Api::class)

package kr.appachuldong.app.ui

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kr.appachuldong.app.data.JournalEntry
import kr.appachuldong.app.data.JournalStore
import kr.appachuldong.app.data.Plays
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dayFmt = DateTimeFormatter.ofPattern("M월 d일 (E)", java.util.Locale.KOREAN)

@Composable
fun JournalScreen(store: JournalStore, onAdd: () -> Unit) {
    var toDelete by remember { mutableStateOf<JournalEntry?>(null) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("아빠 놀이 일지", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = onAdd) {
                        Icon(Icons.Filled.Add, null)
                        Text("기록하기")
                    }
                }
                Text("내가 이만큼 놀아줬다는 증거가 여기 쌓여요.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(16.dp)) {
                        Stat("전체 놀이", "${store.entries.size}회", Modifier.weight(1f))
                        Stat("함께한 시간", hoursText(store.entries.sumOf { it.minutes }), Modifier.weight(1f))
                        Stat("배지", "🏅 ${store.badgeCount()}", Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                MonthCalendar(store)
                Spacer(Modifier.height(10.dp))
                val ctx = LocalContext.current
                Button(
                    onClick = {
                        val now = LocalDate.now()
                        shareMonthReport(ctx, store.reportFor(now.year, now.monthValue))
                    },
                    enabled = store.entries.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("📊 ${LocalDate.now().monthValue}월 아빠 리포트 공유하기") }
            } }
            if (store.entries.isEmpty()) item {
                Text(
                    "아직 기록이 없어요. 오늘 10분만 놀아도 첫 기록이 생겨요!",
                    modifier = Modifier.padding(vertical = 24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(store.entries, key = { it.id }) { e -> EntryCard(e, onDelete = { toDelete = e }) }
        }
    }
    toDelete?.let { e ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("이 기록을 지울까요?") },
            text = { Text("지운 기록과 사진은 되돌릴 수 없어요.") },
            confirmButton = { TextButton(onClick = { store.delete(e); toDelete = null }) { Text("지우기") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("취소") } },
        )
    }
}

@Composable
private fun EntryCard(e: JournalEntry, onDelete: () -> Unit) {
    val ctx = LocalContext.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            e.photoPath?.let { path ->
                val bmp = remember(path) { decodeThumb(path) }
                bmp?.let {
                    Image(
                        it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                    )
                }
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e.date.format(dayFmt), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text(JournalEntry.reactions.getOrNull(e.reaction)?.first ?: "", fontSize = 22.sp)
                }
                Text(e.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                if (e.memo.isNotBlank()) Text(e.memo)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        buildString {
                            if (e.minutes > 0) append("⏱ ${hoursText(e.minutes)}")
                            if (e.freeMinutes > 0) append("  · 엄마 자유시간 ${hoursText(e.freeMinutes)}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { shareEntry(ctx, e) }) { Icon(Icons.Filled.Share, "엄마에게 보내기") }
                    IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "지우기") }
                }
            }
        }
    }
}

private fun decodeThumb(path: String) = runCatching {
    BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = 2 })
}.getOrNull()

/** 귀가할 때 오늘의 사진 한 장 + 한 줄을 엄마에게 (카톡 등으로) 보내요. */
private fun shareEntry(ctx: Context, e: JournalEntry) {
    val text = buildString {
        append("[아빠출동 일지] ${e.date.format(dayFmt)}\n${e.title}")
        if (e.memo.isNotBlank()) append("\n\"${e.memo}\"")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, text)
        val file = e.photoPath?.let { File(it) }?.takeIf { it.exists() }
        if (file != null) {
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
        }
    }
    ctx.startActivity(Intent.createChooser(intent, "엄마에게 보내기"))
}

@Composable
fun AddLogScreen(
    store: JournalStore,
    playId: String,
    presetTitle: String,
    presetMinutes: Int,
    freeMinutes: Int,
    onSaved: () -> Unit,
) {
    val play = Plays.byId(playId)
    var title by rememberSaveable { mutableStateOf(play?.title ?: presetTitle) }
    var memo by rememberSaveable { mutableStateOf("") }
    var reaction by rememberSaveable { mutableIntStateOf(0) }
    val minuteOptions = listOf(10, 30, 60, 120, 180)
    var minutes by rememberSaveable {
        mutableIntStateOf(
            presetMinutes.takeIf { it > 0 }?.let { m -> minuteOptions.minBy { kotlin.math.abs(it - m) } }
                ?: play?.minutes ?: 30,
        )
    }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) store.importPhoto(uri)?.let { photo = it }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        OutlinedTextField(
            value = title, onValueChange = { title = it.take(60) },
            label = { Text("오늘 한 놀이") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        Text("아이 반응", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JournalEntry.reactions.forEachIndexed { i, (emoji, label) ->
                FilterChip(reaction == i, { reaction = i }, { Text("$emoji $label", fontSize = 16.sp) })
            }
        }
        Text("함께한 시간", fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            minuteOptions.forEach { m ->
                FilterChip(minutes == m, { minutes = m }, { Text(hoursText(m)) })
            }
        }
        OutlinedTextField(
            value = memo, onValueChange = { memo = it.take(100) },
            label = { Text("한 줄 기록 (예: 오늘 처음으로 아빠를 이겼다며 뿌듯해함)") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (photo != null) {
            val bmp = remember(photo) { photo?.let { decodeThumb(it) } }
            bmp?.let {
                Image(
                    it.asImageBitmap(), null, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)),
                )
            }
        }
        OutlinedButton(
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (photo == null) "📷 사진 한 장 고르기" else "📷 사진 바꾸기") }

        Button(
            onClick = {
                store.add(
                    JournalEntry(
                        id = System.currentTimeMillis(),
                        epochDay = LocalDate.now().toEpochDay(),
                        title = title.ifBlank { "아빠랑 놀이" },
                        playId = play?.id,
                        memo = memo.trim(),
                        reaction = reaction,
                        minutes = minutes,
                        freeMinutes = freeMinutes,
                        photoPath = photo,
                    ),
                )
                onSaved()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("저장하기", fontSize = 17.sp) }
    }
}

/** 이번 달 달력. 아빠가 놀아준 날에 도장이 찍혀요. */
@Composable
private fun MonthCalendar(store: JournalStore) {
    val today = LocalDate.now()
    val first = today.withDayOfMonth(1)
    val days = today.lengthOfMonth()
    val played = store.daysPlayed(today.year, today.monthValue)
    val lead = first.dayOfWeek.value % 7 // 일요일 시작
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${today.monthValue}월 놀이 도장 ${played.size}개", fontWeight = FontWeight.Bold)
            Row {
                listOf("일", "월", "화", "수", "목", "금", "토").forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            val cells = List(lead) { 0 } + (1..days).toList()
            cells.chunked(7).forEach { week ->
                Row {
                    (0 until 7).forEach { i ->
                        val d = week.getOrNull(i) ?: 0
                        Box(Modifier.weight(1f).height(34.dp), contentAlignment = Alignment.Center) {
                            when {
                                d == 0 -> {}
                                d in played -> Text("🚀", fontSize = 18.sp)
                                else -> Text(
                                    "$d",
                                    fontSize = 13.sp,
                                    fontWeight = if (d == today.dayOfMonth) FontWeight.ExtraBold else FontWeight.Normal,
                                    color = if (d == today.dayOfMonth) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
