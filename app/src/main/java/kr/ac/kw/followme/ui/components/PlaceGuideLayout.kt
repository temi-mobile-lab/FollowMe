package kr.ac.kw.followme.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.data.Destination

/** 목적지 사진 또는 층별 도면과 해당 단계의 안내를 태블릿에서 나란히 배치한다. */
@Composable
fun PlaceGuideLayout(
    dest: Destination,
    stage: String,
    modifier: Modifier = Modifier,
    preferPlan: Boolean = false,
    navigation: @Composable () -> Unit = {},
    details: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val showPlan = (preferPlan || dest.photo == null) && dest.floorPlan() != null
    BoxWithConstraints(modifier.fillMaxSize().background(colors.background)) {
        val wide = maxWidth >= 800.dp
        val imageHeight = if (wide) (maxHeight * .59f).coerceIn(215.dp, 480.dp) else 205.dp
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = if (wide) 32.dp else 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(10.dp).background(colors.primary, CircleShape))
                    Text(stage, style = MaterialTheme.typography.titleMedium)
                }
                navigation()
            }
            val visual: @Composable (Modifier) -> Unit = { columnModifier ->
                Surface(
                    modifier = columnModifier, color = colors.surface, shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, colors.outline),
                ) {
                    Column {
                        PlaceVisual(dest, Modifier.fillMaxWidth().height(imageHeight), showPlan = showPlan)
                        Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                            Text(dest.placeLabel, style = MaterialTheme.typography.labelMedium, color = colors.primary)
                            Text(
                                when {
                                    showPlan -> "${dest.displayName} · 층별 안내도"
                                    dest.photo != null && dest.category == "강의실" -> "${dest.displayName} · ${dest.photo?.caption}"
                                    else -> dest.photo?.caption ?: dest.displayName
                                },
                                style = MaterialTheme.typography.headlineMedium,
                            )
                        }
                    }
                }
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    visual(Modifier.weight(1.38f))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp), content = details)
                }
            } else {
                visual(Modifier.fillMaxWidth())
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp), content = details)
            }
        }
    }
}
