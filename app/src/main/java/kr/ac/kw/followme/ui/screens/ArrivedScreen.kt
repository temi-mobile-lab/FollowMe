package kr.ac.kw.followme.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.R
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.data.sampleDestination
import kr.ac.kw.followme.data.sampleDestinations
import kr.ac.kw.followme.ui.components.PrimaryButton
import kr.ac.kw.followme.ui.components.SecondaryButton
import kr.ac.kw.followme.ui.theme.FollowMeTheme
import kr.ac.kw.followme.ui.theme.Green700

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
    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(Color(0xFFF2F7F4)),
    ) {
        val wide = maxWidth >= 760.dp
        val showCardsInRow = maxWidth >= 640.dp
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 1256.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(horizontal = if (wide) 48.dp else 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (dest.showFloorMap) {
                ElevatorArrivalHeader(dest)
                val qrSize = (viewportHeight * 0.36f).coerceIn(160.dp, 288.dp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = if (showCardsInRow) 2 else 1,
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ElevatorQrCard(
                        title = "새빛관 층별 안내도",
                        caption = "층별 강의실 위치를 확인하세요",
                        image = R.drawable.floor_map_qr,
                        titleColor = Green700,
                        qrSize = qrSize,
                        modifier = Modifier.weight(1f),
                    )
                    ElevatorQrCard(
                        title = "길 안내 설문 (선택)",
                        caption = "오늘 길 안내는 어땠나요?",
                        image = R.drawable.survey_qr,
                        titleColor = MaterialTheme.colorScheme.onSurface,
                        qrSize = qrSize,
                        modifier = Modifier.weight(1f),
                    )
                }
                ArrivalActions({ choosingNext = true }, onDone, sideBySide = wide)
            } else if (wide) {
                Row(
                    modifier = Modifier.widthIn(max = 1160.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(40.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArrivalDetails(dest, { choosingNext = true }, onDone, Modifier.weight(1.25f))
                    SurveyQrCard(Modifier.weight(1f))
                }
            } else {
                ArrivalDetails(dest, { choosingNext = true }, onDone, Modifier.fillMaxWidth())
                SurveyQrCard(Modifier.widthIn(max = 460.dp).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ElevatorArrivalHeader(dest: Destination) {
    val directions = when {
        dest.viaElevator && dest.floor != null -> "${dest.displayName}에 가려면 ${dest.floor}층으로 올라가세요."
        dest.viaElevator -> dest.arrivalMessage.removePrefix("${dest.arrivalPlaceName}에 도착했습니다.").trim()
        else -> "휴대폰 카메라로 원하는 QR 코드를 스캔하세요."
    }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "${dest.arrivalPlaceName}에 도착했어요",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() },
        )
        if (directions.isNotEmpty()) {
            Text(directions, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ArrivalDetails(
    dest: Destination,
    onChooseNext: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(Green700, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Text("목적지 도착", style = MaterialTheme.typography.titleMedium, color = Green700)
        }
        Text(
            text = dest.arrivalPlaceName,
            style = MaterialTheme.typography.displaySmall,
            color = colors.onBackground,
            modifier = Modifier.padding(top = 16.dp).semantics { heading() },
        )
        val directions = dest.arrivalMessage.removePrefix("${dest.arrivalPlaceName}에 도착했습니다.").trim()
        if (directions.isNotEmpty()) {
            Text(
                text = directions,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 28.dp), color = colors.outline)
        ArrivalActions(onChooseNext, onDone, sideBySide = false)
    }
}

@Composable
private fun ArrivalActions(onChooseNext: () -> Unit, onDone: () -> Unit, sideBySide: Boolean) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        maxItemsInEachRow = if (sideBySide) 2 else 1,
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        PrimaryButton(
            text = "다른 목적지 선택",
            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
            onClick = onChooseNext,
            containerColor = Green700,
            modifier = Modifier.weight(1f),
        )
        SecondaryButton(
            text = "안내 종료 · 출입문 복귀",
            icon = Icons.Rounded.Home,
            onClick = onDone,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ElevatorQrCard(
    title: String,
    caption: String,
    @DrawableRes image: Int,
    titleColor: Color,
    qrSize: Dp,
    modifier: Modifier,
) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = Color.White) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                color = titleColor,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            QrImage(image, title, Modifier.widthIn(max = qrSize).fillMaxWidth().aspectRatio(1f))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QrImage(@DrawableRes image: Int, title: String, modifier: Modifier) {
    Image(
        bitmap = ImageBitmap.imageResource(image),
        contentDescription = "$title QR 코드",
        modifier = modifier.background(Color.White).padding(12.dp),
        filterQuality = FilterQuality.None,
    )
}

@Composable
private fun SurveyQrCard(
    modifier: Modifier,
) {
    val title = "길 안내 설문"
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = Color(0xFF184C40),
        contentColor = Color.White,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(30.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Surface(
                modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth().aspectRatio(1f),
                shape = MaterialTheme.shapes.medium,
                color = Color.White,
            ) {
                QrImage(R.drawable.survey_qr, title, Modifier.fillMaxSize())
            }
            Text(
                "휴대폰 카메라로 스캔해 주세요.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun ArrivedScreenPreview() {
    FollowMeTheme {
        ArrivedScreen(dest = sampleDestination, destinations = sampleDestinations, onSelect = {}, onDone = {})
    }
}
