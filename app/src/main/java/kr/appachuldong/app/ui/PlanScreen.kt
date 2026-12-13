@file:OptIn(ExperimentalMaterial3Api::class)

package kr.appachuldong.app.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kr.appachuldong.app.data.DadPlan
import kr.appachuldong.app.data.Energy
import kr.appachuldong.app.data.Play
import kr.appachuldong.app.data.PlanMaker
import java.time.format.DateTimeFormatter

@Composable
fun PlanScreen(onOpen: (Play) -> Unit, onDone: (title: String, minutes: Int) -> Unit) {
    var hours by rememberSaveable { mutableIntStateOf(2) }
    var energy by rememberSaveable { mutableStateOf(Energy.MID) }
    var indoor by rememberSaveable { mutableStateOf(false) }
    var plan by PlanHolder.plan

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("아빠 출동 플랜", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "아이와 2~3시간 나갔다 오는 코스를 짜 드려요. 그동안 엄마는 온전히 쉬는 시간!",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Chips("얼마나 나갈까요?", listOf("2시간", "3시간"), if (hours == 2) 0 else 1) { hours = it + 2 }
        Chips("아빠 체력", Energy.entries.map { "${it.emoji} ${it.label}" }, energy.ordinal) { energy = Energy.entries[it] }
        Chips("날씨", listOf("☀️ 밖에서 놀기 좋음", "🌧️ 비·추위"), if (indoor) 1 else 0) { indoor = it == 1 }

        Button(
            onClick = { plan = PlanMaker.make(hours, energy, indoor) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text(if (plan == null) "🚀 코스 짜기" else "🔄 다시 짜기", fontSize = 17.sp) }

        plan?.let { p ->
            val fmt = DateTimeFormatter.ofPattern("a h:mm", java.util.Locale.KOREAN)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "엄마 자유시간 ${p.hours}시간 확보 작전 🎉",
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                )
            }
            p.steps.forEach { s ->
                Card(
                    onClick = { s.play?.let(onOpen) },
                    enabled = s.play != null,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp)) {
                        Text(s.time.format(fmt), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(78.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${s.emoji} ${s.title}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(s.detail, style = MaterialTheme.typography.bodyMedium)
                            if (s.play != null) Text("눌러서 놀이 방법 보기 →", color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { onDone("출동: ${p.place.name} (${p.plays.joinToString { it.title }})", p.hours * 60) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("출동 완료! 일지에 남기기", fontSize = 17.sp) }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Chips(label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEachIndexed { i, o ->
                FilterChip(
                    selected = selected == i,
                    onClick = { onSelect(i) },
                    label = { Text(o, modifier = Modifier.padding(vertical = 6.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }
    }
}

/** 놀이 설명을 보고 돌아와도 짜 둔 코스가 남아 있도록 보관해요. */
private object PlanHolder {
    val plan = mutableStateOf<DadPlan?>(null)
}
