package kr.appachuldong.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.temporal.IsoFields

/** 아빠 놀이 일지 한 줄. 모든 데이터는 이 휴대폰 안에만 저장돼요. */
data class JournalEntry(
    val id: Long,
    val epochDay: Long,
    val title: String,
    val playId: String?,
    val memo: String,
    /** 0 = 😆 최고, 1 = 🙂 좋음, 2 = 😐 그럭저럭 */
    val reaction: Int,
    val minutes: Int,
    /** 출동 플랜으로 생긴 엄마 자유시간(분). 일반 놀이는 0 */
    val freeMinutes: Int,
    val photoPath: String?,
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(epochDay)

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("day", epochDay).put("title", title)
        .put("playId", playId ?: "").put("memo", memo).put("reaction", reaction)
        .put("minutes", minutes).put("free", freeMinutes).put("photo", photoPath ?: "")

    companion object {
        fun fromJson(o: JSONObject) = JournalEntry(
            id = o.getLong("id"),
            epochDay = o.getLong("day"),
            title = o.getString("title"),
            playId = o.optString("playId").ifBlank { null },
            memo = o.optString("memo"),
            reaction = o.optInt("reaction", 1),
            minutes = o.optInt("minutes", 0),
            freeMinutes = o.optInt("free", 0),
            photoPath = o.optString("photo").ifBlank { null },
        )
        val reactions = listOf("😆" to "최고", "🙂" to "좋음", "😐" to "그럭저럭")
    }
}

class JournalStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("journal", Context.MODE_PRIVATE)
    val entries: SnapshotStateList<JournalEntry> = mutableStateListOf()

    /** 찜한 놀이 카드 id */
    val favorites: SnapshotStateList<String> = mutableStateListOf()

    /** 첫 실행 스토리를 봤는지 */
    var onboarded by mutableStateOf(prefs.getBoolean("onboarded", false))
        private set

    init {
        val raw = prefs.getString("entries", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        for (i in 0 until arr.length()) {
            runCatching { JournalEntry.fromJson(arr.getJSONObject(i)) }.getOrNull()?.let { entries.add(it) }
        }
        entries.sortByDescending { it.id }
        favorites.addAll(prefs.getStringSet("favorites", emptySet()).orEmpty().sorted())
    }

    /** 아이 이름과 나이 (선택). 0이면 모름 */
    var childName by mutableStateOf(prefs.getString("childName", "") ?: "")
        private set
    var childAge by mutableStateOf(prefs.getInt("childAge", 0))
        private set

    fun setChild(name: String, age: Int) {
        childName = name.trim().take(10)
        childAge = age
        prefs.edit().putString("childName", childName).putInt("childAge", age).apply()
    }

    /** "민준이랑" / "서아랑" / "아이랑" (받침에 맞춰서) */
    fun withChild(): String {
        if (childName.isBlank()) return "아이랑"
        val last = childName.last()
        val batchim = last in '가'..'힣' && (last - '가') % 28 != 0
        return if (batchim) "${childName}이랑" else "${childName}랑"
    }

    /** 최근 2주 안에 한 놀이 */
    fun recentPlayIds(): Set<String> {
        val from = LocalDate.now().minusDays(14).toEpochDay()
        return entries.filter { it.epochDay >= from }.mapNotNull { it.playId }.toSet()
    }

    fun daysPlayed(year: Int, month: Int): Set<Int> =
        entries.filter { it.date.year == year && it.date.monthValue == month }.map { it.date.dayOfMonth }.toSet()

    fun finishOnboarding() {
        onboarded = true
        prefs.edit().putBoolean("onboarded", true).apply()
    }

    fun isFavorite(id: String) = id in favorites

    fun toggleFavorite(id: String) {
        if (id in favorites) favorites.remove(id) else favorites.add(id)
        prefs.edit().putStringSet("favorites", favorites.toSet()).apply()
    }

    private fun save() {
        val arr = JSONArray()
        entries.forEach { arr.put(it.toJson()) }
        prefs.edit().putString("entries", arr.toString()).apply()
    }

    fun add(entry: JournalEntry) {
        entries.add(0, entry)
        save()
    }

    fun delete(entry: JournalEntry) {
        entry.photoPath?.let { File(it).delete() }
        entries.remove(entry)
        save()
    }

    /** 설정 > 모든 기록 지우기 */
    fun deleteAll() {
        entries.clear()
        favorites.clear()
        childName = ""
        childAge = 0
        prefs.edit().clear().putBoolean("onboarded", true).apply()
        File(context.filesDir, "photos").deleteRecursively()
    }

    /** 고른 사진을 앱 안으로 줄여서 복사해요. 원본 사진 접근 권한은 필요 없어요. */
    fun importPhoto(uri: Uri): String? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
        val bmp = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val out = File(dir, "${System.currentTimeMillis()}.jpg")
        out.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        out.absolutePath
    }.getOrNull()

    // ── 통계 ──
    fun thisMonth(): List<JournalEntry> {
        val now = LocalDate.now()
        return entries.filter { it.date.year == now.year && it.date.month == now.month }
    }

    fun totalFreeMinutes(): Int = entries.sumOf { it.freeMinutes }

    /** 연속으로 놀아준 주 수 (이번 주 포함, 이번 주에 아직 없으면 지난주부터) */
    fun weekStreak(): Int {
        val weeks = entries.map { weekKey(it.date) }.toSet()
        var d = LocalDate.now()
        if (weekKey(d) !in weeks) d = d.minusWeeks(1)
        var n = 0
        while (weekKey(d) in weeks) { n++; d = d.minusWeeks(1) }
        return n
    }

    fun doneThisWeek(playId: String): Boolean {
        val wk = weekKey(LocalDate.now())
        return entries.any { it.playId == playId && weekKey(it.date) == wk }
    }

    /** 주간 미션 3개를 모두 깬 주의 수 = 배지 수 */
    fun badgeCount(): Int {
        val byWeek = entries.groupBy { weekKey(it.date) }
        return byWeek.count { (wk, list) ->
            val ids = list.mapNotNull { it.playId }.toSet()
            Missions.forWeek(wk).all { it.id in ids }
        }
    }

    fun title(): DadTitle = DadTitle.forCount(entries.size)

    fun reportFor(year: Int, month: Int): MonthReport {
        val list = entries.filter { it.date.year == year && it.date.monthValue == month }
        val top = list.mapNotNull { it.playId }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
        return MonthReport(
            year = year,
            month = month,
            count = list.size,
            minutes = list.sumOf { it.minutes },
            freeMinutes = list.sumOf { it.freeMinutes },
            laughs = list.count { it.reaction == 0 },
            topPlay = top?.let { Plays.byId(it) },
            title = title(),
        )
    }

    companion object {
        fun weekKey(d: LocalDate): Int = d.get(IsoFields.WEEK_BASED_YEAR) * 100 + d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
    }
}

/** 이번 주 미션 3개: 집 놀이 2개 + 밖 놀이 1개를 주마다 바꿔서 골라요. */
object Missions {
    fun forWeek(weekKey: Int): List<Play> {
        val rnd = java.util.Random(weekKey.toLong() * 7919L)
        val home = Plays.all.filter { it.place != PlayPlace.OUT }.shuffled(rnd).take(2)
        val out = Plays.all.filter { it.place == PlayPlace.OUT }.shuffled(rnd).take(1)
        return home + out
    }

    fun thisWeek(): List<Play> = forWeek(JournalStore.weekKey(LocalDate.now()))
}

/** 놀이 기록 수에 따라 오르는 아빠 칭호 */
enum class DadTitle(val min: Int, val emoji: String, val label: String, val line: String) {
    ROOKIE(0, "🐣", "초보 아빠", "첫 놀이를 기록하면 출동 아빠가 돼요."),
    STARTER(1, "🚀", "출동 아빠", "시작이 반이에요. 벌써 아이가 기다리고 있어요."),
    REGULAR(5, "🎖️", "단골 놀이 아빠", "아이 입에서 \"아빠랑 놀래\"가 나오기 시작해요."),
    CAPTAIN(15, "🦸", "놀이 대장", "놀이터에서 다른 아이들도 아빠를 찾아요."),
    HERO(30, "🏆", "동네 영웅", "엄마의 자유시간을 지켜 낸 진짜 영웅."),
    LEGEND(60, "👑", "동네 전설", "아이가 어른이 돼서도 기억할 아빠예요."),
    ;

    val next: DadTitle? get() = entries.getOrNull(ordinal + 1)

    companion object {
        fun forCount(n: Int): DadTitle = entries.last { n >= it.min }
    }
}

data class MonthReport(
    val year: Int,
    val month: Int,
    val count: Int,
    val minutes: Int,
    val freeMinutes: Int,
    val laughs: Int,
    val topPlay: Play?,
    val title: DadTitle,
)
