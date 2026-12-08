package kr.ac.kw.followme.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Elevator
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Wc
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.R
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.data.toFloorLabel

// 광운대학교 인공지능융합대학 캠퍼스 안내의 호실별 사진. 건물 전경은 캠퍼스투어에서 제공한다.
data class PlacePhoto(@get:DrawableRes val image: Int, val caption: String)

private val photos = mapOf(
    "saebit_entrance" to PlacePhoto(R.drawable.saebit_exterior, "새빛관 전경"),
    "saebit_room_101" to PlacePhoto(R.drawable.saebit_room_101, "컨퍼런스홀"),
    "saebit_room_102" to PlacePhoto(R.drawable.saebit_room_102, "계단강의실"),
    "saebit_room_103" to PlacePhoto(R.drawable.saebit_room_103, "정보융합학부 실습실 1"),
    "saebit_room_104" to PlacePhoto(R.drawable.saebit_room_104, "정보융합학부 실습실 2"),
    "saebit_room_105" to PlacePhoto(R.drawable.saebit_room_105, "코딩컨설팅룸"),
    "saebit_room_201" to PlacePhoto(R.drawable.saebit_room_201, "로봇게임단 로빛"),
    "saebit_room_202" to PlacePhoto(R.drawable.saebit_room_202, "강의실"),
    "saebit_room_204" to PlacePhoto(R.drawable.saebit_room_204, "강의실"),
    "saebit_room_205" to PlacePhoto(R.drawable.saebit_room_205, "강의실"),
    "saebit_room_301" to PlacePhoto(R.drawable.saebit_room_301, "소프트웨어학부 실습실 1"),
    "saebit_room_302" to PlacePhoto(R.drawable.saebit_room_302, "소프트웨어학부 실습실 2"),
    "saebit_room_303" to PlacePhoto(R.drawable.saebit_room_303, "컴퓨터정보공학부 실습실 1"),
    "saebit_room_304" to PlacePhoto(R.drawable.saebit_room_304, "컴퓨터정보공학부 실습실 2"),
)

val Destination.photo: PlacePhoto? get() = photos[id]

val Destination.placeLabel: String
    get() = listOfNotNull(building.takeIf { it.isNotBlank() }, floor?.toFloorLabel()).joinToString(" · ")

internal val saebitFloorPlans = mapOf(
    1 to R.drawable.saebit_plan_1,
    2 to R.drawable.saebit_plan_2,
    3 to R.drawable.saebit_plan_3,
)

@DrawableRes
fun Destination.floorPlan(): Int? = if (building == "새빛관") saebitFloorPlans[floor] else null

// QR 안내도 원본에서 각 호수 표지의 중심을 0~1 좌표로 기록한다.
private val roomCenters = mapOf(
    "101" to Offset(.784f, .370f), "102" to Offset(.843f, .747f),
    "103" to Offset(.631f, .791f), "104" to Offset(.157f, .787f),
    "105" to Offset(.157f, .496f), "106" to Offset(.290f, .323f),
    "201" to Offset(.814f, .657f), "202" to Offset(.505f, .441f),
    "203" to Offset(.265f, .701f), "204" to Offset(.131f, .701f),
    "205" to Offset(.267f, .327f), "206" to Offset(.122f, .398f),
    "207" to Offset(.566f, .732f), "301" to Offset(.251f, .418f),
    "302" to Offset(.404f, .418f), "303" to Offset(.552f, .418f),
    "304" to Offset(.707f, .418f), "305" to Offset(.726f, .704f),
    "305_1" to Offset(.726f, .794f), "306" to Offset(.247f, .747f),
    "307" to Offset(.579f, .688f),
)

@Composable
private fun FloorPlanImage(dest: Destination, @DrawableRes plan: Int, modifier: Modifier) {
    val painter = painterResource(plan)
    val center = roomCenters[dest.id.removePrefix("saebit_room_")]
    val accent = MaterialTheme.colorScheme.primary
    Image(
        painter, "${dest.placeLabel} 안내도 · ${dest.displayName}",
        modifier = modifier.background(Color.White).padding(12.dp).drawWithContent {
            drawContent()
            if (center != null) {
                val imageSize = painter.intrinsicSize
                val scale = minOf(size.width / imageSize.width, size.height / imageSize.height)
                val width = imageSize.width * scale
                val height = imageSize.height * scale
                val point = Offset((size.width - width) / 2 + width * center.x,
                    (size.height - height) / 2 + height * center.y)
                val radius = width * .051f
                drawCircle(accent.copy(alpha = .12f), radius, point)
                drawCircle(Color.White, radius, point, style = Stroke(5.dp.toPx()))
                drawCircle(accent, radius, point, style = Stroke(3.dp.toPx()))
            }
        },
        contentScale = ContentScale.Fit,
    )
}

@Composable
fun PlaceVisual(dest: Destination, modifier: Modifier = Modifier, showPlan: Boolean = false) {
    val plan = if (showPlan) dest.floorPlan() else null
    val photo = dest.photo
    when {
        plan != null -> FloorPlanImage(dest, plan, modifier)
        photo != null -> Image(
            painterResource(photo.image), photo.caption,
            modifier = modifier, contentScale = ContentScale.Crop,
        )
        else -> Box(
            modifier.background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            val icon = when {
                dest.id == "saebit_elevator_1f" -> Icons.Rounded.Elevator
                dest.id == "saebit_restroom_1f" -> Icons.Rounded.Wc
                dest.category == "강의실" -> Icons.Rounded.MeetingRoom
                else -> Icons.Rounded.Place
            }
            Icon(icon, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}
