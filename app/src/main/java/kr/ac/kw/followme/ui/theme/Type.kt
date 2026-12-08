package kr.ac.kw.followme.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

private val Default = FontFamily.Default

private val koLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(size: Int, lineHeight: Int, weight: FontWeight, letter: Double = -0.5) = TextStyle(
    fontFamily = Default,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letter.sp,
    lineHeightStyle = koLineHeight,
)

/**
 * 10.1인치 로봇 태블릿에서 1~2m 떨어져 서서 읽는 것을 기준으로 한 타입 스케일.
 * Material 기본값보다 전체적으로 두 단계 정도 크다.
 */
val FollowMeTypography = Typography(
    displayLarge = style(68, 78, FontWeight.Bold, -2.0),
    displayMedium = style(56, 66, FontWeight.Bold, -1.5),
    displaySmall = style(44, 54, FontWeight.Bold, -1.0),
    headlineLarge = style(36, 46, FontWeight.Bold),
    headlineMedium = style(30, 40, FontWeight.SemiBold),
    headlineSmall = style(26, 36, FontWeight.SemiBold),
    titleLarge = style(23, 32, FontWeight.SemiBold),
    titleMedium = style(20, 29, FontWeight.Medium),
    titleSmall = style(17, 25, FontWeight.Medium),
    bodyLarge = style(22, 33, FontWeight.Normal, 0.0),
    bodyMedium = style(19, 29, FontWeight.Normal, 0.0),
    bodySmall = style(16, 24, FontWeight.Normal, 0.0),
    labelLarge = style(21, 28, FontWeight.Bold),
    labelMedium = style(17, 24, FontWeight.Medium),
    labelSmall = style(14, 20, FontWeight.Medium),
)
