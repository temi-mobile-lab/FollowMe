package kr.ac.kw.followme.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.ui.components.PlaceGuideLayout
import kr.ac.kw.followme.ui.theme.Ink
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.data.sampleDestination
import kr.ac.kw.followme.ui.components.RouteProgress
import kr.ac.kw.followme.ui.components.SecondaryButton
import kr.ac.kw.followme.ui.components.StatusScreen
import kr.ac.kw.followme.ui.theme.AccentPalette
import kr.ac.kw.followme.ui.theme.FollowMeTheme

/** 4-1. 이동 중. */
@Composable
fun NavigatingScreen(
    dest: Destination,
    seg: Int,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlaceGuideLayout(dest, "이동 중", modifier, preferPlan = true, navigation = {
        SecondaryButton("안내 취소", onCancel, icon = Icons.Rounded.Close)
    }) {
        Surface(shape = MaterialTheme.shapes.large, color = Ink, contentColor = Color.White,
            modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("목적지", style = MaterialTheme.typography.titleSmall)
                Text(dest.displayName, style = MaterialTheme.typography.displaySmall)
                Text("테미 뒤를 따라와 주세요.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("동행 경로", style = MaterialTheme.typography.titleMedium)
                HorizontalDivider()
                dest.route.forEachIndexed { index, step ->
                    val status = when {
                        index < seg -> "완료"
                        index == seg -> "이동 중"
                        else -> "예정"
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(step.location, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(status, style = MaterialTheme.typography.titleSmall,
                            color = if (index == seg) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (dest.viaElevator) {
                    Text("엘리베이터에 도착하면 층별 안내도를 확인할 수 있어요.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** 4-2. 갈림길 경유지에서 방향을 안내하는 중. 안내 문구 자체를 가장 크게 띄운다. */
@Composable
fun WaypointGuideScreen(
    dest: Destination,
    seg: Int,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val say = dest.route.getOrNull(seg)?.say.orEmpty().ifBlank { "계속 따라와 주세요" }
    StatusScreen(
        modifier = modifier,
        accent = AccentPalette.Navigate,
        icon = Icons.Rounded.Campaign,
        eyebrow = "${dest.displayName} 가는 길",
        title = say,
        body = { RouteProgress(total = dest.route.size, current = seg, accent = AccentPalette.Navigate) },
        actions = {
            SecondaryButton(text = "안내 취소", icon = Icons.Rounded.Close, onClick = onCancel)
        },
    )
}

/** (확장) 사용자가 따라오지 않아 제자리에서 기다리는 중. */
@Composable
fun WaitingUserScreen(
    dest: Destination,
    seg: Int,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusScreen(
        modifier = modifier,
        accent = AccentPalette.Recover,
        icon = Icons.Rounded.HourglassTop,
        pulsing = true,
        eyebrow = "${dest.displayName} 가는 길",
        title = "여기서 기다리고 있을게요",
        subtitle = "가까이 오시면 다시 출발합니다.",
        body = { RouteProgress(total = dest.route.size, current = seg, accent = AccentPalette.Recover) },
        actions = {
            SecondaryButton(text = "안내 취소", icon = Icons.Rounded.Close, onClick = onCancel)
        },
    )
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun NavigatingScreenPreview() {
    FollowMeTheme { NavigatingScreen(dest = sampleDestination, seg = 0, onCancel = {}) }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun WaypointGuideScreenPreview() {
    FollowMeTheme { WaypointGuideScreen(dest = sampleDestination, seg = 0, onCancel = {}) }
}
