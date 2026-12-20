package kr.appachuldong.app.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import kr.appachuldong.app.data.MonthReport
import java.io.File

/** 플레이스토어 주소 (출시 후 이 주소로 열려요) */
const val STORE_URL = "https://play.google.com/store/apps/details?id=kr.appachuldong.app"

/** 엄마가 아빠에게 보내는 출동 요청 */
fun shareDadRequest(ctx: Context, day: String, time: String, hours: Int) {
    val text = """
        |🚀 아빠출동 요청!
        |$day $time, 아이랑 ${hours}시간만 나갔다 와 줄래?
        |코스는 '아빠출동' 앱이 3초 만에 짜 줘요. 놀이터, 놀이 2개, 간식까지!
        |그동안 나는 커피 한 잔 할게요 ☕
        |
        |👉 $STORE_URL
    """.trimMargin()
    ctx.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
            "아빠에게 출동 요청 보내기",
        ),
    )
}

/** 아는 집끼리 놀이 모임 초대장 */
fun shareGroupInvite(ctx: Context, place: String, `when`: String, play: kr.appachuldong.app.data.Play) {
    val text = """
        |${play.emoji} [아빠출동 놀이 모임]
        |📅 ${`when`}
        |📍 $place
        |🎲 오늘의 놀이: ${play.title} (준비물: ${play.materials})
        |
        |아빠가 놀이를 진행할게요. 아이와 보호자 함께 와 주세요!
        |오실 분은 답장으로 "참가" 남겨 주세요 🙋
        |
        |👉 $STORE_URL
    """.trimMargin()
    ctx.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
            "놀이 모임 초대장 보내기",
        ),
    )
}

/** 앱 소개 공유 */
fun shareApp(ctx: Context) {
    val text = "오늘 뭐 하고 놀지? 세 번만 누르면 아빠 놀이가 나와요. 누워서 하는 놀이도 있어요 😆\n👉 $STORE_URL"
    ctx.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
            "아빠출동 소개하기",
        ),
    )
}

/** 월간 아빠 리포트를 1080×1350 이미지로 그려서 공유해요 (인스타·카톡용). */
fun shareMonthReport(ctx: Context, r: MonthReport) {
    val w = 1080
    val h = 1350
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val orange = 0xFFFF7A1A.toInt()
    val navy = 0xFF1F2A44.toInt()
    val cream = 0xFFFFFBF5.toInt()
    c.drawColor(orange)

    fun paint(size: Float, color: Int, bold: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    c.drawText("${r.year}년 ${r.month}월", 80f, 150f, paint(46f, cream))
    c.drawText("아빠출동 리포트", 80f, 240f, paint(84f, 0xFFFFFFFF.toInt(), bold = true))
    c.drawText("${r.title.emoji} ${r.title.label}", 80f, 330f, paint(52f, navy, bold = true))

    val card = RectF(60f, 390f, w - 60f, 1150f)
    c.drawRoundRect(card, 48f, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cream })

    val rows = listOf(
        "함께 논 횟수" to "${r.count}회",
        "함께한 시간" to hoursText(r.minutes),
        "엄마 자유시간" to hoursText(r.freeMinutes),
        "아이가 \"최고\"라고 한 날" to "${r.laughs}번",
    )
    var y = 520f
    rows.forEach { (k, v) ->
        c.drawText(k, 120f, y, paint(42f, 0xFF5A5F6E.toInt()))
        val vp = paint(64f, navy, bold = true)
        c.drawText(v, w - 120f - vp.measureText(v), y + 8f, vp)
        y += 140f
    }
    r.topPlay?.let {
        c.drawText("이번 달 최애 놀이", 120f, y, paint(42f, 0xFF5A5F6E.toInt()))
        c.drawText("${it.emoji} ${it.title}", 120f, y + 80f, paint(58f, orange, bold = true))
    }
    c.drawText("엄마는 쉬고, 아빠는 영웅이 되는 시간 · 아빠출동", 80f, 1250f, paint(36f, 0xFFFFFFFF.toInt()))

    val dir = File(ctx.filesDir, "photos").apply { mkdirs() }
    val file = File(dir, "report.jpg")
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/jpeg"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "이번 달 아빠출동 리포트 🚀 $STORE_URL")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    ctx.startActivity(Intent.createChooser(intent, "아빠 리포트 공유하기"))
}
