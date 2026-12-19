package com.core.designsystem.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp

// Design-system catalog. These previews are also screenshot tests
// (convention.android.screenshot), so a change to a style shows up as an image diff.

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TypographyPreview() {
    MaterialTheme(typography = AppTypography) {
        val typography = MaterialTheme.typography
        val styles = listOf(
            "title1" to typography.title1,
            "title2" to typography.title2,
            "title3" to typography.title3,
            "title4" to typography.title4,
            "title5" to typography.title5,
            "title6" to typography.title6,
            "headline5" to typography.headline5,
            "headline6" to typography.headline6,
            "headline7" to typography.headline7,
            "body2" to typography.body2,
            "button" to typography.button,
            "captionLarge" to typography.captionLarge,
            "caption1" to typography.caption1,
            "caption2" to typography.caption2,
            "caption3" to typography.caption3
        )
        Surface(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                styles.forEach { (name, style) ->
                    Text(text = "$name: The quick brown fox", style = style)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SpacingPreview() {
    val sizes = listOf(
        "xs" to Spacing.xs,
        "sm" to Spacing.sm,
        "md" to Spacing.md,
        "lg" to Spacing.lg,
        "xl" to Spacing.xl
    )
    MaterialTheme {
        Surface(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                sizes.forEach { (name, size) -> SpacingRow(name, size) }
            }
        }
    }
}

@Composable
private fun SpacingRow(name: String, size: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Text(text = name, modifier = Modifier.size(width = Spacing.xl, height = Spacing.lg))
        Box(
            Modifier
                .size(size)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(BorderRadius.xs))
        )
    }
}
