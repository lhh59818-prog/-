@file:OptIn(ExperimentalMaterial3Api::class)

package kr.appachuldong.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kr.appachuldong.app.data.JournalStore
import kr.appachuldong.app.data.Play

private data class Tab(val route: String, val emoji: String, val label: String)

private val tabs = listOf(
    Tab("today", "🎯", "오늘 놀이"),
    Tab("cards", "🃏", "놀이 카드"),
    Tab("plan", "🚀", "출동 플랜"),
    Tab("journal", "📒", "놀이 일지"),
)

@Composable
fun App(store: JournalStore) {
    if (!store.onboarded) {
        OnboardingScreen(onDone = { store.finishOnboarding() })
        return
    }
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "today"
    val isTab = tabs.any { it.route == route }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            route.startsWith("play/") -> "놀이 카드"
                            route.startsWith("playing/") -> "놀이 중"
                            route.startsWith("situation/") -> "상황별 놀이"
                            route.startsWith("addLog") -> "일지 쓰기"
                            route == "settings" -> "설정"
                            else -> "아빠출동"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    if (!isTab) IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로")
                    }
                },
                actions = {
                    if (isTab) IconButton(onClick = { nav.navigate("settings") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "설정")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            if (isTab) NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = {
                            if (tab.route == "today") {
                                // 첫 탭은 저장된 상태를 되살리지 않고 그냥 맨 아래로 돌아가요.
                                // (되살리면 방금 보던 다른 탭이 다시 열리는 문제가 있었어요)
                                nav.popBackStack("today", inclusive = false)
                            } else {
                                nav.navigate(tab.route) {
                                    popUpTo("today") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Text(tab.emoji, fontSize = 22.sp) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { inner ->
        NavHost(nav, startDestination = "today", modifier = Modifier.padding(inner)) {
            composable("today") {
                TodayScreen(
                    store,
                    onOpen = { nav.openPlay(it) },
                    onStart = { nav.navigate("playing/${it.id}") },
                    onSituation = { nav.navigate("situation/${it.name}") },
                )
            }
            composable("situation/{name}") { e ->
                SituationScreen(store, e.arguments?.getString("name").orEmpty(), onOpen = { nav.openPlay(it) })
            }
            composable("playing/{id}") { e ->
                PlayModeScreen(e.arguments?.getString("id").orEmpty(), onFinish = { p, min ->
                    nav.navigate("addLog?playId=${p.id}&minutes=$min") { popUpTo("play/${p.id}") { inclusive = false } }
                })
            }
            composable("cards") { CardsScreen(store, onOpen = { nav.openPlay(it) }) }
            composable("plan") {
                PlanScreen(onOpen = { nav.openPlay(it) }, onDone = { title, minutes ->
                    nav.navigate("addLog?title=${Uri.encode(title)}&minutes=$minutes&free=$minutes")
                })
            }
            composable("journal") { JournalScreen(store, onAdd = { nav.navigate("addLog") }) }
            composable("settings") { SettingsScreen(store) }
            composable(
                "play/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                PlayDetailScreen(
                    store = store,
                    id = entry.arguments?.getString("id").orEmpty(),
                    onDone = { play -> nav.navigate("addLog?playId=${play.id}") },
                    onStart = { play -> nav.navigate("playing/${play.id}") },
                )
            }
            composable(
                "addLog?playId={playId}&title={title}&minutes={minutes}&free={free}",
                arguments = listOf(
                    navArgument("playId") { type = NavType.StringType; defaultValue = "" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" },
                    navArgument("minutes") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("free") { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { entry ->
                val a = entry.arguments
                AddLogScreen(
                    store = store,
                    playId = a?.getString("playId").orEmpty(),
                    presetTitle = a?.getString("title").orEmpty(),
                    presetMinutes = a?.getInt("minutes") ?: 0,
                    freeMinutes = a?.getInt("free") ?: 0,
                    onSaved = {
                        nav.popBackStack("today", inclusive = false)
                        nav.navigate("journal") { launchSingleTop = true }
                    },
                )
            }
        }
    }
}

private fun NavHostController.openPlay(p: Play) = navigate("play/${p.id}")

/** 목록에서 쓰는 작은 놀이 카드 */
@Composable
fun PlayRow(play: Play, onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Text(play.emoji, fontSize = 30.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(play.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(
                    "${play.energy.emoji} ${play.energy.label} · ⏱ ${play.minutes}분 · ${play.place.emoji} ${play.place.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            trailing?.invoke()
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
}
