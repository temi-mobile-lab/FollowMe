package kr.ac.kw.followme.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kr.ac.kw.followme.data.Destination
import kr.ac.kw.followme.guide.GuideEvent
import kr.ac.kw.followme.guide.GuideState
import kr.ac.kw.followme.guide.GuideTransitions
import kr.ac.kw.followme.ui.screens.ArrivedScreen
import kr.ac.kw.followme.ui.screens.ConfirmingScreen
import kr.ac.kw.followme.ui.screens.ErrorScreen
import kr.ac.kw.followme.ui.screens.IdleScreen
import kr.ac.kw.followme.ui.screens.NavigatingScreen
import kr.ac.kw.followme.ui.screens.RecoveringScreen
import kr.ac.kw.followme.ui.screens.ReturningScreen
import kr.ac.kw.followme.ui.screens.SelectingScreen
import kr.ac.kw.followme.ui.screens.WaitingUserScreen
import kr.ac.kw.followme.ui.screens.WaypointGuideScreen
import kr.ac.kw.followme.ui.theme.FollowMeTheme

/**
 * 화면 라우팅은 오직 GuideState 만 보고 결정한다.
 * UI 는 어떤 상태로 가야 하는지 판단하지 않고, 사용자의 행동을 GuideEvent 로 올려보내기만 한다.
 *
 * @param onSimulateVoice 로봇 마이크 없이(에뮬레이터) 음성 입력을 흉내 낼 때만 넘긴다.
 *   null 이면(= 실제 temi 배포 시) 디버그용 입력창 자체가 보이지 않는다.
 */
@Composable
fun FollowMeApp(
    state: GuideState,
    destinations: List<Destination>,
    onEvent: (GuideEvent) -> Unit,
    modifier: Modifier = Modifier,
    maxRetry: Int = GuideTransitions.MAX_RETRY,
    onSimulateVoice: ((String) -> Unit)? = null,
    onVoiceSetup: (() -> Unit)? = null,
    departureMessage: String? = null,
    adminMode: Boolean = false,
    batteryPercent: Int? = null,
    onBatteryMode: (Boolean) -> Unit,
    onExitAdmin: () -> Unit,
) {
    FollowMeTheme {
        Surface(modifier = modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.Explore, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Follow Me", style = MaterialTheme.typography.headlineSmall)
                    Text("캠퍼스 길 안내", style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    if (onSimulateVoice != null) DebugVoiceInput(onSimulateVoice)
                    val canStartBatteryMode = state == GuideState.Idle || state is GuideState.Error
                    if (canStartBatteryMode || adminMode) {
                        BatteryAdminMenu(
                            adminMode = adminMode, batteryPercent = batteryPercent,
                            canStartTest = canStartBatteryMode, onBatteryMode = onBatteryMode, onExitAdmin = onExitAdmin,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // seg 만 바뀔 때는 화면 전체가 깜빡이지 않도록 상태 이름으로만 전환을 건다.
                Crossfade(
                    targetState = state.name,
                    animationSpec = tween(220),
                    label = "screen",
                ) { _ ->
                    when (val s = state) {
                        is GuideState.Idle ->
                            IdleScreen(
                                onStart = { onEvent(GuideEvent.StartRequested) },
                                destinations = destinations,
                                onSelect = {
                                    onEvent(GuideEvent.StartRequested)
                                    onEvent(GuideEvent.DestinationSelected(it))
                                },
                                onVoiceSetup = onVoiceSetup,
                            )

                        is GuideState.Selecting ->
                            SelectingScreen(
                                destinations = destinations,
                                onSelect = { onEvent(GuideEvent.DestinationSelected(it)) },
                                onCancel = { onEvent(GuideEvent.UserCancelled) },
                            )

                        is GuideState.Confirming ->
                            ConfirmingScreen(
                                departureMessage = departureMessage,
                                dest = s.dest,
                                onConfirm = { onEvent(GuideEvent.UserConfirmed) },
                                onBack = { onEvent(GuideEvent.UserCancelled) },
                            )

                        is GuideState.Navigating ->
                            NavigatingScreen(
                                dest = s.dest,
                                seg = s.seg,
                                onCancel = { onEvent(GuideEvent.UserCancelled) },
                            )

                        is GuideState.WaypointGuide ->
                            WaypointGuideScreen(
                                dest = s.dest,
                                seg = s.seg,
                                onCancel = { onEvent(GuideEvent.UserCancelled) },
                            )

                        is GuideState.WaitingUser ->
                            WaitingUserScreen(
                                dest = s.dest,
                                seg = s.seg,
                                onCancel = { onEvent(GuideEvent.UserCancelled) },
                            )

                        is GuideState.Arrived ->
                            ArrivedScreen(
                                dest = s.dest,
                                destinations = destinations,
                                onSelect = { onEvent(GuideEvent.DestinationSelected(it)) },
                                onDone = { onEvent(GuideEvent.ArrivalConfirmed) },
                            )

                        is GuideState.Recovering ->
                            RecoveringScreen(
                                dest = s.dest,
                                retry = s.retry,
                                maxRetry = maxRetry,
                                onCancel = { onEvent(GuideEvent.UserCancelled) },
                            )

                        is GuideState.Returning -> ReturningScreen()
                        GuideState.Docking -> ReturningScreen(
                            title = "홈베이스로 이동 중입니다",
                            subtitle = "배터리 충전을 위해 복귀합니다.",
                        )
                        GuideState.Charging -> ReturningScreen(
                            title = "홈베이스에서 충전 대기 중입니다",
                            subtitle = (batteryPercent?.let { "현재 ${it}%. " } ?: "") +
                                "100%가 되면 새빛관 출입문으로 돌아갑니다.",
                        )

                        is GuideState.Error ->
                            ErrorScreen(
                                reason = s.reason,
                                onReset = { onEvent(GuideEvent.UserCancelled) },
                            )
                    }
                }

            }
        }
    }
}

@Composable
private fun BatteryAdminMenu(
    adminMode: Boolean,
    batteryPercent: Int?,
    canStartTest: Boolean,
    onBatteryMode: (Boolean) -> Unit,
    onExitAdmin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    if (adminMode) {
        TextButton(onClick = { open = true }, modifier = modifier) { Text("관리자 모드") }
    } else {
        IconButton(onClick = { open = true }, modifier = modifier) {
            Icon(Icons.Rounded.MoreHoriz, contentDescription = "관리자 메뉴", modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text("관리자 · 배터리") },
            text = {
                Column {
                    Text(batteryPercent?.let { "테미 본체 배터리 ${it}%" } ?: "본체 배터리 확인 중")
                    Text("배터리 감시 중에는 80% 이하에서 홈베이스로 이동합니다.")
                    if (canStartTest) {
                        Text("복귀 시험을 누르면 현재 잔량과 관계없이 80% 이하로 가정하고 실제로 이동합니다.")
                        if (!adminMode) {
                            TextButton(onClick = { open = false; onBatteryMode(false) }) { Text("배터리 감시 시작") }
                        }
                        TextButton(onClick = { open = false; onBatteryMode(true) }) { Text("80% 이하 복귀 시험") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text("닫기") } },
            dismissButton = {
                if (adminMode) {
                    TextButton(onClick = { open = false; onExitAdmin() }) { Text("관리자 모드 종료") }
                }
            },
        )
    }
}

/**
 * 개발/에뮬레이터 전용 — 마이크 없이 음성 입력을 글로 흉내 낸다.
 * `onSimulateVoice = null` 이면(= 실제 temi 배포) FollowMeApp 이 이 함수를 아예 부르지 않는다.
 */
@Composable
private fun DebugVoiceInput(onSubmit: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var text by rememberSaveable { mutableStateOf("") }
    IconButton(onClick = { open = true }) {
        Icon(Icons.Rounded.Keyboard, contentDescription = "디버그 음성 입력")
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text("디버그 음성 입력") },
            text = {
                OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true,
                    label = { Text("음성 명령") })
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("닫기") } },
            confirmButton = {
                TextButton(enabled = text.isNotBlank(), onClick = {
                    open = false
                    onSubmit(text)
                    text = ""
                }) { Text("전송") }
            },
        )
    }
}
