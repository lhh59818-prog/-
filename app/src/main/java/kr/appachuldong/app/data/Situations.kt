package kr.appachuldong.app.data

/** "지금 이런 상황이에요" 바로가기. 놀이 카드를 상황별로 묶었어요. */
enum class Situation(val emoji: String, val label: String, val desc: String, val ids: List<String>) {
    TIRED(
        "🛋️", "누워서", "아빠가 완전 방전된 날",
        listOf("giant", "doctor", "massage", "mountain", "backdraw", "statue", "sticker-hunt", "robot", "restaurant", "thumbwar", "salon", "kimbap"),
    ),
    RAIN(
        "🌧️", "비 오는 날", "밖에 못 나가는 날",
        listOf("cave", "fort-tickets", "obstacle", "web", "pillowstones", "snowball", "boxcar", "tape-road", "treasure", "chef", "puppet", "balloon", "cupbowling", "planes", "rain-walk"),
    ),
    BEDTIME(
        "🌙", "잠자기 전", "흥분 없이 조용히 끝나는 놀이",
        listOf("bedtime-story", "whisper", "massage", "shadow", "backdraw", "story-relay", "sound-guess", "dad-quiz", "touchbox", "twenty"),
    ),
    WAITING(
        "🚗", "차 안·기다릴 때", "준비물 없이 말로만",
        listOf("car-color", "wordchain", "twenty", "story-relay", "opposite", "dad-quiz", "sound-guess", "staring", "simon", "drawrelay"),
    ),
    ENERGY(
        "🔥", "아이 에너지 폭발", "저녁 전에 체력 빼주기",
        listOf("tag", "zombie", "tail-tag", "obstacle", "freezedance", "pillow-fight", "animal-race", "soccer", "race", "kite-bag", "snowball", "sled"),
    ),
    GROUP(
        "👨‍👩‍👧‍👦", "여럿이", "친구네 가족과 함께",
        listOf("mugunghwa", "zombie", "tail-tag", "tug", "bottle-bowling", "animal-race", "bingo", "hopscotch", "ball-tag", "bubbles", "chalk", "rps-stairs"),
    ),
    ;

    val plays: List<Play> get() = ids.mapNotNull { Plays.byId(it) }
}

/** 이 나이부터 하기 좋은 놀이 (규칙이 있거나 글자·숫자를 쓰는 놀이). 나머지는 4세부터. */
private val minAges = mapOf(
    "wordchain" to 6, "twenty" to 6, "opposite" to 5, "simon" to 5, "story-relay" to 5,
    "hopscotch" to 5, "rps-stairs" to 5, "sticks" to 6, "count-steps" to 5, "pinecone" to 5,
    "explorer" to 5, "bingo" to 5, "web" to 5, "planes" to 5, "photo-mission" to 5,
    "chef" to 5, "kite-bag" to 5, "dad-quiz" to 5, "tree-hug" to 5, "car-color" to 5,
)

val Play.minAge: Int get() = minAges[id] ?: 4

/** 안전 한 줄. 꼭 알려줘야 하는 놀이에만 있어요. */
private val safetyTips = mapOf(
    "sled" to "모서리 없는 넓은 곳에서만, 아이 머리가 바닥에 닿지 않게 천천히.",
    "pillow-fight" to "얼굴과 머리는 절대 금지. 침대 끝에서는 하지 않아요.",
    "mountain" to "아이가 아빠 얼굴 위로 넘어가지 않게 손으로 받쳐 주세요.",
    "giant" to "아이가 아빠 얼굴 쪽으로 올라오지 않게 해 주세요.",
    "leaf-race" to "물가에서는 손이 닿는 거리에서. 얕은 곳만.",
    "bath-boats" to "욕조에 물이 있을 땐 한순간도 자리를 비우지 않아요.",
    "kickboard" to "헬멧 꼭 쓰기. 차가 다니는 길은 피해요.",
    "obstacle" to "미끄러운 양말은 벗고, 의자는 흔들리지 않게.",
    "pillowstones" to "미끄럽지 않은 쿠션만, 가구 모서리에서 떨어진 곳에서.",
    "rain-walk" to "물웅덩이 근처 차도는 피하고, 젖은 미끄럼틀은 타지 않아요.",
    "kite-bag" to "비닐봉지는 얼굴에 쓰지 않기. 다 놀면 바로 정리해요.",
    "chef" to "칼과 불은 아빠만. 아이는 바르고 올리기 담당.",
    "tug" to "갑자기 놓지 않기 약속. 뒤에 부딪힐 물건이 없는 곳에서.",
    "ball-tag" to "부드러운 공으로 다리 아래만.",
    "cup-hide" to "작은 물건은 아이 입에 들어가지 않는 크기로.",
    "touchbox" to "뾰족하거나 아주 작은 물건은 빼 주세요.",
    "tag" to "미끄럼틀 위·그네 앞에서는 뛰지 않기.",
    "zombie" to "놀이터 기구 주변에서는 걷기만.",
)

val Play.safety: String? get() = safetyTips[id]
