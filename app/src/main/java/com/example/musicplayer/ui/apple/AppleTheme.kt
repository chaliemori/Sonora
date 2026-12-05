package com.example.musicplayer.ui.apple
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

object AppleColors {
    val Background = Color(0xFF000000)
    val GroupSurface = Color(0xFF1C1C1E)
    val SegmentThumb = Color(0xFF3A3A3C)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF8E8E93)
    val Separator = Color(0xFF38383A)
    val Accent = Color(0xFFFA233B)
    val GlassActivePill = Color.White.copy(alpha = 0.14f)
    val GlassBackdropTint = Color.Black.copy(alpha = 0.58f)
}

object AppleDimens {
    val screenPadding = 20.dp
    val floatingMargin = 16.dp
    val floatingGap = 8.dp
    val radiusCover = 20.dp
    val radiusRowArt = 14.dp
    val radiusGroup = 28.dp
    val radiusSettingsIcon = 12.dp
    val settingsIconBoxSize = 32.dp
    val settingsIconGlyphSize = 18.dp
    val rowArtSize = 48.dp
    val rowArtTextGap = 12.dp
    val hairlineThickness = 0.5.dp
    val topBarActionSize = 28.dp
    val topBarActionIconSize = 22.dp
    val searchFieldHeight = 38.dp
    val segmentedHeight = 34.dp
    val buttonHeight = 44.dp
    val miniPlayerHeight = 56.dp
    val navBarHeight = 62.dp
    val bottomPaddingExtra = 16.dp
    val pillShape = CircleShape
}

object AppleTypography {
    val largeTitle = TextStyle(color = AppleColors.TextPrimary, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold)
    val sectionTitle = TextStyle(color = AppleColors.TextPrimary, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold)
    val playerTitle = TextStyle(color = AppleColors.TextPrimary, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
    val rowTitle = TextStyle(color = AppleColors.TextPrimary, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium)
    val rowSubtitle = TextStyle(color = AppleColors.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
    val buttonLabel = TextStyle(color = AppleColors.Accent, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
    val navLabel = TextStyle(fontSize = 10.sp, lineHeight = 12.sp)
}
