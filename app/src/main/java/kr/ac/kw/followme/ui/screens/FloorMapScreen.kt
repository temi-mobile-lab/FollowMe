package kr.ac.kw.followme.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.R
import kr.ac.kw.followme.ui.components.QrImage
import kr.ac.kw.followme.ui.components.SecondaryButton
import kr.ac.kw.followme.ui.components.saebitFloorPlans

@Composable
internal fun FloorMapScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    var selectedFloor by rememberSaveable { mutableIntStateOf(1) }
    val colors = MaterialTheme.colorScheme

    BoxWithConstraints(modifier.fillMaxSize().background(colors.background)) {
        val wide = maxWidth >= 680.dp
        val planHeight = if (wide) (maxHeight - 190.dp).coerceIn(220.dp, 650.dp) else 290.dp
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = if (wide) 32.dp else 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "새빛관 층별 지도", modifier = Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                )
                SecondaryButton("첫 화면으로", onBack, icon = Icons.AutoMirrored.Rounded.ArrowBack)
            }
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    FloorPlanPanel(selectedFloor, { selectedFloor = it }, planHeight, Modifier.weight(2.3f))
                    MapQrPanel(Modifier.weight(1f))
                }
            } else {
                FloorPlanPanel(selectedFloor, { selectedFloor = it }, planHeight, Modifier.fillMaxWidth())
                MapQrPanel(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun FloorPlanPanel(floor: Int, onSelect: (Int) -> Unit, planHeight: Dp, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier, shape = MaterialTheme.shapes.large, color = colors.surface,
        border = BorderStroke(1.dp, colors.outline),
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${floor}층 안내도", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (number in saebitFloorPlans.keys) {
                        val selected = floor == number
                        Box(
                            modifier = Modifier.clip(MaterialTheme.shapes.small)
                                .background(if (selected) colors.primary else colors.surfaceVariant)
                                .selectable(selected, role = Role.Tab, onClick = { onSelect(number) })
                                .sizeIn(minWidth = 52.dp, minHeight = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("${number}층", Modifier.padding(horizontal = 8.dp),
                                color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.outline)
            Image(
                painterResource(saebitFloorPlans.getValue(floor)),
                contentDescription = "새빛관 ${floor}층 평면도",
                modifier = Modifier.fillMaxWidth().height(planHeight).padding(12.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun MapQrPanel(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier, shape = MaterialTheme.shapes.large, color = colors.surface,
        border = BorderStroke(1.dp, colors.outline),
    ) {
        Column(
            Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("휴대폰으로 보기", style = MaterialTheme.typography.headlineSmall)
            QrImage(R.drawable.floor_map_qr, "새빛관 층별 지도",
                Modifier.widthIn(max = 240.dp).fillMaxWidth().aspectRatio(1f))
            Text("휴대폰 카메라로 QR을 찍으면\n같은 지도를 열 수 있어요.",
                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
    }
}
