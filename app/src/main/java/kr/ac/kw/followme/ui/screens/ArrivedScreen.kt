package kr.ac.kw.followme.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.R
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.data.sampleDestination
import kr.ac.kw.followme.data.sampleDestinations
import kr.ac.kw.followme.data.toFloorLabel
import kr.ac.kw.followme.ui.components.PlaceGuideLayout
import kr.ac.kw.followme.ui.components.QrImage
import kr.ac.kw.followme.ui.components.PrimaryButton
import kr.ac.kw.followme.ui.components.SecondaryButton
import kr.ac.kw.followme.ui.theme.FollowMeTheme
import kr.ac.kw.followme.ui.theme.Ink

@Composable
fun ArrivedScreen(
    dest: Destination,
    destinations: List<Destination>,
    onSelect: (Destination) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingNext by rememberSaveable(dest.id) { mutableStateOf(false) }
    if (choosingNext) {
        SelectingScreen(
            destinations = destinations.filter { it.id != dest.id },
            onSelect = {
                choosingNext = false
                onSelect(it)
            },
            onCancel = { choosingNext = false },
            modifier = modifier,
        )
        return
    }
    val colors = MaterialTheme.colorScheme
    PlaceGuideLayout(dest, if (dest.viaElevator) "엘리베이터 도착" else "목적지 도착", modifier, navigation = {
        SecondaryButton("안내 종료 · 출입문 복귀", onDone, icon = Icons.Rounded.Home)
    }) {
        Surface(
            modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
            color = Ink, contentColor = Color.White,
        ) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("도착한 위치", style = MaterialTheme.typography.labelMedium)
                Text(dest.arrivalPlaceName, style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.semantics { heading() })
                val directions = if (dest.viaElevator && dest.floor != null) {
                    "${dest.displayName}에 가려면 ${dest.floor.toFloorLabel()}으로 올라가세요."
                } else {
                    dest.arrivalMessage.removePrefix("${dest.arrivalPlaceName}에 도착했습니다.").trim()
                }
                if (directions.isNotEmpty()) Text(directions, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), color = colors.surface, shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, colors.outline)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
                    if (dest.showFloorMap) {
                        QrCard("층별 안내도", R.drawable.floor_map_qr, Modifier.weight(1f))
                    }
                    QrCard("길 안내 설문 (선택)", R.drawable.survey_qr,
                        if (dest.showFloorMap) Modifier.weight(1f) else Modifier.fillMaxWidth())
                }
                Text("휴대폰 카메라로 스캔하세요.", modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        PrimaryButton("다른 목적지 선택", { choosingNext = true }, Modifier.fillMaxWidth(),
            icon = Icons.AutoMirrored.Rounded.DirectionsWalk)
    }
}

@Composable
private fun QrCard(title: String, @DrawableRes image: Int, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        QrImage(image, title, Modifier.widthIn(max = 170.dp).fillMaxWidth().aspectRatio(1f))
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun ArrivedScreenPreview() {
    FollowMeTheme {
        ArrivedScreen(dest = sampleDestination, destinations = sampleDestinations, onSelect = {}, onDone = {})
    }
}
