package kr.ac.kw.followme.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.R
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.data.sampleDestinations
import kr.ac.kw.followme.ui.components.PlaceVisual
import kr.ac.kw.followme.ui.components.PrimaryButton
import kr.ac.kw.followme.ui.components.SecondaryButton
import kr.ac.kw.followme.ui.components.photo
import kr.ac.kw.followme.ui.theme.FollowMeTheme

@Composable
fun IdleScreen(
    onStart: () -> Unit,
    destinations: List<Destination>,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    onVoiceSetup: (() -> Unit)? = null,
) {
    var showingMap by rememberSaveable { mutableStateOf(false) }
    if (showingMap) {
        BackHandler { showingMap = false }
        FloorMapScreen(onBack = { showingMap = false }, modifier = modifier)
        return
    }

    val featured = remember(destinations) {
        listOf("saebit_room_101", "saebit_room_104", "saebit_room_105").mapNotNull { id ->
            destinations.find { it.id == id }
        }
    }
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxSize().background(colors.background)) {
        val inset = if (maxWidth >= 840.dp) 36.dp else 20.dp
        val gap = 16.dp
        val wide = maxWidth >= 720.dp
        val heroHeight = (maxHeight * .53f).coerceIn(290.dp, 420.dp)
        val photoHeight = (maxHeight * .19f).coerceIn(96.dp, 172.dp)
        val cardWidth = ((maxWidth - inset * 2 - gap * 2) / 3).coerceAtLeast(200.dp)
        Column(
            Modifier.fillMaxSize()
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onStart)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = inset, vertical = 20.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.dp, Color(0xFFEBDCD5)),
                color = Color(0xFFFFF7ED),
            ) {
                val backdrop = Brush.horizontalGradient(listOf(Color(0xFFFFF9ED), Color(0xFFFBEAE6)))
                if (wide) {
                    Row(
                        Modifier.fillMaxWidth().background(backdrop).heightIn(min = heroHeight)
                            .padding(start = inset + 8.dp, end = inset, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WelcomeActions(onStart, { showingMap = true }, onVoiceSetup, Modifier.weight(1.3f))
                        WooniWelcome(Modifier.weight(1f), height = heroHeight - 28.dp)
                    }
                } else {
                    Column(Modifier.fillMaxWidth().background(backdrop).padding(20.dp)) {
                        WooniWelcome(Modifier.fillMaxWidth(), height = 156.dp)
                        WelcomeActions(onStart, { showingMap = true }, onVoiceSetup, Modifier.fillMaxWidth())
                    }
                }
            }
            if (featured.isNotEmpty()) {
                Text("사진으로 바로 찾기", style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 22.dp, bottom = 12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    items(featured, key = { it.id }) { dest ->
                        Surface(
                            onClick = { onSelect(dest) }, modifier = Modifier.width(cardWidth),
                            shape = MaterialTheme.shapes.large, color = colors.surface,
                            border = BorderStroke(1.dp, colors.outline),
                        ) {
                            Column {
                                PlaceVisual(dest, Modifier.fillMaxWidth().height(photoHeight))
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${dest.floor}층 · ${dest.displayName}", style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary)
                                        Text(dest.photo?.caption ?: dest.displayName, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeActions(
    onStart: () -> Unit,
    onShowMap: () -> Unit,
    onVoiceSetup: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Place, null, Modifier.size(20.dp), tint = colors.primary)
            Text("광운대학교", style = MaterialTheme.typography.titleSmall, color = colors.primary)
        }
        Text("새빛관 길 안내", style = MaterialTheme.typography.displayMedium, color = colors.onSurface)
        Text(
            "어디로 갈까요? 테미가 길을 안내해요.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimaryButton(
                text = "목적지 찾기",
                onClick = onStart,
                modifier = Modifier.heightIn(min = 68.dp),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
            )
            SecondaryButton(
                text = "층별 지도 보기",
                onClick = onShowMap,
                modifier = Modifier.heightIn(min = 68.dp),
                icon = Icons.Rounded.Map,
                contentColor = colors.primary,
            )
        }
        if (onVoiceSetup == null) {
            Row(
                modifier = Modifier.padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Mic, null, Modifier.size(20.dp), tint = colors.primary)
                Text("“엘리베이터로 안내해 줘”라고 말해도 돼요.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        } else {
            TextButton(onClick = onVoiceSetup) {
                Icon(Icons.Rounded.Mic, null, Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("음성 안내 설정")
            }
        }
    }
}

@Composable
private fun WooniWelcome(modifier: Modifier, height: Dp) {
    BoxWithConstraints(modifier.height(height), contentAlignment = Alignment.BottomCenter) {
        val diameter = minOf(height * .84f, maxWidth * .74f)
        Box(
            Modifier.size(diameter).clip(CircleShape).background(Color(0xFFF0CEBC)),
        ) {
            Image(
                painterResource(R.drawable.saebit_exterior), "새빛관 전경",
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                alpha = .48f,
            )
        }
        Image(
            painterResource(R.drawable.kw_wooni_walking), "노란 가방을 메고 걷는 광운대학교 마스코트 우니",
            modifier = Modifier.height(height).aspectRatio(2f / 3f)
                .offset(x = diameter * .04f, y = height * .045f),
            contentScale = ContentScale.Fit,
        )
        Column(Modifier.align(Alignment.TopStart).padding(start = maxWidth * .045f)) {
            Surface(color = Color.White, shape = CircleShape, shadowElevation = 1.dp) {
                Text(
                    "반가워요! 우니예요.",
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Canvas(Modifier.align(Alignment.End).padding(end = 20.dp).size(16.dp, 9.dp)) {
                val tail = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(tail, Color.White)
            }
        }
    }
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun IdleScreenPreview() {
    FollowMeTheme { IdleScreen(onStart = {}, destinations = sampleDestinations, onSelect = {}) }
}
