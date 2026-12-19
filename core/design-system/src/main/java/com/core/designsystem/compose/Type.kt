package com.core.designsystem.compose

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography.headline5: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.headline6: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.headline7: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.body2: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 10.sp,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.2).sp
    )


val Typography.caption1: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Light,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.caption2: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        fontWeight = FontWeight.Light,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.caption3: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 10.sp,
        fontWeight = FontWeight.Light,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.captionLarge: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 22.sp,
        fontWeight = FontWeight.Light,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )


val Typography.button: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

// My custom added text-styles
val Typography.title1: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.title2: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.title3: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.title4: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.title5: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val Typography.title6: TextStyle
    @Composable get() = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        letterSpacing = (0.4).sp
    )

val AppTypography: Typography
    @Composable get() = Typography(
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ),
    )
