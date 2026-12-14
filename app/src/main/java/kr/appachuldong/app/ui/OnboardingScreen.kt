package kr.appachuldong.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private data class StoryPage(val emoji: String, val small: String, val big: String, val body: String, val bg: Color)

private val pages = listOf(
    StoryPage(
        "😮‍💨", "아빠의 고백",
        "놀아주기 싫은 게 아니라,\n뭘 해야 할지 몰랐을 뿐이에요.",
        "퇴근하면 방전, 주말엔 \"오늘 뭐 하지?\"\n키즈카페는 비싸고, 아이 놀이는 솔직히 좀 지루하죠.",
        Color(0xFF1F2A44),
    ),
    StoryPage(
        "☕", "엄마의 작은 소원",
        "혼자 마시는\n따뜻한 커피 한 잔.",
        "엄마가 바라는 건 거창하지 않아요.\n아빠가 아이와 나가 있는 3시간이면 충분해요.",
        Color(0xFF7A4B2A),
    ),
    StoryPage(
        "😆", "그래서, 아빠 출동",
        "엄마는 쉬고,\n아빠는 영웅이 되는 시간.",
        "세 번만 누르면 오늘의 놀이.\n누워서 하는 놀이도 당당하게 추천해 드려요.",
        Orange,
    ),
)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val state = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val page = pages[state.currentPage]

    Box(Modifier.fillMaxSize().background(page.bg)) {
        HorizontalPager(state, Modifier.fillMaxSize()) { i ->
            val p = pages[i]
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().padding(28.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(p.emoji, fontSize = 72.sp)
                Spacer(Modifier.height(24.dp))
                Text(p.small, color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text(p.big, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 38.sp)
                Spacer(Modifier.height(18.dp))
                Text(p.body, color = Color.White.copy(alpha = 0.9f), fontSize = 17.sp, lineHeight = 26.sp)
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.indices.forEach { i ->
                    Box(
                        Modifier.size(if (i == state.currentPage) 10.dp else 8.dp).background(
                            Color.White.copy(alpha = if (i == state.currentPage) 1f else 0.4f), CircleShape,
                        ),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            val last = state.currentPage == pages.lastIndex
            Button(
                onClick = { if (last) onDone() else scope.launch { state.animateScrollToPage(state.currentPage + 1) } },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy),
                modifier = Modifier.fillMaxWidth().height(54.dp),
            ) { Text(if (last) "🚀 출동 시작" else "다음", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            if (!last) TextButton(onClick = onDone) {
                Text("건너뛰기", color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)
            }
        }
    }
}
