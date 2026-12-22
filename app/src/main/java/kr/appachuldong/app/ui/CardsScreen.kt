@file:OptIn(ExperimentalMaterial3Api::class)

package kr.appachuldong.app.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.Alignment
import kr.appachuldong.app.data.JournalStore
import kr.appachuldong.app.data.minAge
import kr.appachuldong.app.data.safety
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kr.appachuldong.app.data.Energy
import kr.appachuldong.app.data.Play
import kr.appachuldong.app.data.PlayPlace
import kr.appachuldong.app.data.Plays

@Composable
fun CardsScreen(store: JournalStore, onOpen: (Play) -> Unit) {
    var energy by rememberSaveable { mutableStateOf<Energy?>(null) }
    var place by rememberSaveable { mutableStateOf<PlayPlace?>(null) }
    var favOnly by rememberSaveable { mutableStateOf(false) }
    val list = Plays.all.filter {
        (energy == null || it.energy == energy) && (place == null || it.place == place) &&
            (!favOnly || store.isFavorite(it.id))
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { Column {
            Text("놀이 카드 ${Plays.all.size}장", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "준비물 0~1개, 3단계 설명, 첫마디 대본까지 담았어요.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(favOnly, { favOnly = !favOnly }, { Text("❤️ 찜 ${store.favorites.size}") })
                Energy.entries.forEach { e ->
                    FilterChip(energy == e, { energy = if (energy == e) null else e }, { Text("${e.emoji} ${e.label}") })
                }
                PlayPlace.entries.forEach { p ->
                    FilterChip(place == p, { place = if (place == p) null else p }, { Text("${p.emoji} ${p.label}") })
                }
            }
        } }
        if (list.isEmpty()) item {
            Text(
                if (favOnly) "아직 찜한 놀이가 없어요. 놀이 카드에서 ♡를 눌러 보세요." else "조건에 맞는 놀이가 없어요.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 20.dp),
            )
        }
        items(list, key = { it.id }) { p ->
            PlayRow(p, onClick = { onOpen(p) }) { if (store.isFavorite(p.id)) Text("❤️") }
        }
    }
}

@Composable
fun PlayDetailScreen(store: JournalStore, id: String, onDone: (Play) -> Unit, onStart: (Play) -> Unit) {
    val play = Plays.byId(id) ?: run { Text("놀이를 찾을 수 없어요."); return }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(play.emoji, fontSize = 56.sp, modifier = Modifier.weight(1f))
            val fav = store.isFavorite(play.id)
            OutlinedButton(onClick = { store.toggleFavorite(play.id) }) { Text(if (fav) "❤️ 찜했어요" else "♡ 찜하기") }
        }
        Text(play.title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "${play.energy.emoji} 아빠 체력 ${play.energy.label} (${play.energy.desc}) · ⏱ ${play.minutes}분 · ${play.place.emoji} ${play.place.label}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = { onStart(play) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("▶ 지금 시작 (한 단계씩 보여 드려요)", fontSize = 17.sp)
        }
        if (play.minAge > 4) Text("👶 ${play.minAge}세부터 더 재밌어요", color = MaterialTheme.colorScheme.onSurfaceVariant)
        InfoCard("🧺 준비물", play.materials)
        InfoCard("💬 첫마디 대본", play.script, highlight = true)
        Text("이렇게 놀아요", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        play.steps.forEachIndexed { i, s ->
            Row {
                Text("${i + 1}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, fontSize = 20.sp)
                Text(s, modifier = Modifier.padding(start = 12.dp), fontSize = 17.sp)
            }
        }
        InfoCard("😎 아빠도 재밌는 포인트", play.dadPoint)
        play.safety?.let { InfoCard("⚠️ 안전 한 줄", it) }
        OutlinedButton(onClick = { onDone(play) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("다 놀았어요! 일지에 남기기", fontSize = 17.sp)
        }
    }
}

@Composable
fun InfoCard(title: String, body: String, highlight: Boolean = false) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(body, fontSize = 16.sp)
        }
    }
}
