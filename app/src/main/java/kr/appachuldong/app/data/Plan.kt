package kr.appachuldong.app.data

import java.time.LocalTime

data class FreePlace(
    val emoji: String,
    val name: String,
    val indoor: Boolean,
    val tip: String,
)

object FreePlaces {
    val all = listOf(
        FreePlace("🛝", "우리 아파트·동네 놀이터", false, "걸어서 10분, 슬리퍼 신고 갈 수 있는 곳이 제일 좋은 키즈카페예요."),
        FreePlace("🌳", "근처 공원", false, "벤치 위치부터 확인하세요. 아빠 충전소예요."),
        FreePlace("🏞️", "하천 산책로", false, "돌멩이, 오리, 자전거 구경거리가 많아요. 물가에선 손 꼭 잡기."),
        FreePlace("🌲", "동네 숲길·숲 놀이터", false, "솔방울, 나뭇잎 재료가 공짜로 가득해요."),
        FreePlace("📚", "공공도서관 어린이자료실", true, "무료에 냉난방까지. 비 오는 날, 아빠 방전된 날 1순위예요."),
        FreePlace("🏛️", "구·시청 공공 실내놀이터", true, "무료이거나 아주 저렴해요. 예약제인 곳이 많으니 미리 확인하세요."),
    )
}

data class PlanStep(
    val time: LocalTime,
    val emoji: String,
    val title: String,
    val detail: String,
    val play: Play? = null,
)

data class DadPlan(
    val hours: Int,
    val place: FreePlace,
    val steps: List<PlanStep>,
    val plays: List<Play>,
)

object PlanMaker {
    private val snacks = listOf(
        "집에서 싸 온 과일 한 통과 물",
        "편의점 바나나우유 + 작은 빵 하나",
        "주먹밥이나 김밥 한 줄 나눠 먹기",
        "보리차 한 병과 쌀과자",
        "귤 두 개와 치즈 하나",
    )

    /**
     * 2~3시간 아빠 출동 코스: 무료 장소 + 놀이 2개 + 간식 + 귀가.
     * @param indoor 날씨가 나쁘면 실내 장소만
     */
    fun make(hours: Int, energy: Energy, indoor: Boolean, start: LocalTime = nowRounded()): DadPlan {
        val place = FreePlaces.all.filter { it.indoor == indoor }.random()

        // 실내 장소에선 어디서나 할 수 있는 놀이 + 도서관 미션, 바깥이면 밖 놀이
        val pool = Plays.all.filter {
            it.energy.ordinal <= energy.ordinal &&
                if (indoor) (it.place == PlayPlace.ANY && it.energy == Energy.LOW && it.id != "water-paint") || it.id == "library"
                else (it.place == PlayPlace.OUT || it.place == PlayPlace.ANY) && it.id != "library"
        }.filter { it.minutes <= 60 }
        val first = pool.filter { it.place == PlayPlace.OUT }.ifEmpty { pool }.random()
        val second = (pool - first).ifEmpty { pool }.random()

        val total = hours * 60
        val travel = 15
        val snackAt = total / 2
        val back = total - travel
        val steps = listOf(
            PlanStep(start, "🚪", "출동!", "엄마에게 \"다녀올게, 푹 쉬어\" 한마디. 물, 물티슈, 간식만 챙겨요."),
            PlanStep(start.plusMinutes(travel.toLong()), place.emoji, place.name, place.tip),
            PlanStep(start.plusMinutes(travel + 5L), first.emoji, "놀이 1 · ${first.title}", first.steps.first(), first),
            PlanStep(start.plusMinutes(snackAt.toLong()), "🍌", "간식 타임", "${snacks.random()}. 앉아서 쉬면서 아빠도 충전해요."),
            PlanStep(start.plusMinutes(snackAt + 20L), second.emoji, "놀이 2 · ${second.title}", second.steps.first(), second),
            PlanStep(start.plusMinutes(back.toLong()), "🏠", "귀가", "오늘 제일 잘 나온 사진 한 장만 엄마에게 보내요. 중간 보고는 생략!"),
        )
        return DadPlan(hours, place, steps, listOf(first, second))
    }

    private fun nowRounded(): LocalTime {
        val n = LocalTime.now().plusMinutes(10)
        return n.withMinute((n.minute / 10) * 10).withSecond(0).withNano(0)
    }
}
