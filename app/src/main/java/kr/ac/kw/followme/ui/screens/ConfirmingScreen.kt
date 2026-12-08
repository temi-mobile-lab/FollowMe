package kr.ac.kw.followme.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.data.toFloorLabel
import kr.ac.kw.followme.ui.components.PlaceGuideLayout
import kr.ac.kw.followme.ui.components.PrimaryButton
import kr.ac.kw.followme.ui.components.SecondaryButton

@Composable
fun ConfirmingScreen(
    dest: Destination,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    departureMessage: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    PlaceGuideLayout(dest, "목적지 확인", modifier, navigation = {
        SecondaryButton("다시 선택", onBack, icon = Icons.AutoMirrored.Rounded.ArrowBack)
    }) {
        Surface(
            shape = MaterialTheme.shapes.large, color = colors.surface,
            border = BorderStroke(1.dp, colors.outline), modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(26.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("선택한 목적지", style = MaterialTheme.typography.titleSmall, color = colors.primary)
                Text(dest.displayName, style = MaterialTheme.typography.displaySmall)
                HorizontalDivider(color = colors.outline)
                Text(
                    if (dest.viaElevator) "${dest.finalLocation}까지 함께 이동해요." +
                        (dest.floor?.let { "\n엘리베이터에서 ${it.toFloorLabel()}으로 올라가세요." } ?: "")
                    else "안내를 시작하면 테미가 앞에서 천천히 이동해요.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (departureMessage != null) {
                    Text(departureMessage, style = MaterialTheme.typography.bodyMedium, color = colors.error)
                }
            }
        }
        PrimaryButton("안내 시작", onConfirm, Modifier.fillMaxWidth(), icon = Icons.AutoMirrored.Rounded.DirectionsWalk)
    }
}
