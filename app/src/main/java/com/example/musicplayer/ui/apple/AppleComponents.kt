package com.example.musicplayer.ui.apple
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.musicplayer.data.LocalTrack
import com.example.musicplayer.ui.components.*
import com.example.musicplayer.ui.screens.formatDuration
import dev.chrisbanes.haze.HazeState

@Composable
fun appleBottomListPadding(hasMiniPlayer: Boolean): Dp {
    val mini = if (hasMiniPlayer) AppleDimens.miniPlayerHeight + AppleDimens.floatingGap else 0.dp
    return mini + AppleDimens.navBarHeight + AppleDimens.floatingMargin + AppleDimens.bottomPaddingExtra
}

@Composable
fun AppleHairlineDivider(modifier: Modifier = Modifier, startIndent: Dp = 0.dp) {
    Box(modifier.fillMaxWidth().padding(start = startIndent).height(AppleDimens.hairlineThickness).background(AppleColors.Separator))
}

@Composable
fun AppleTopBar(title: String, modifier: Modifier = Modifier, leadingAction: (@Composable () -> Unit)? = null, trailingActions: @Composable () -> Unit = {}) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Column(modifier.fillMaxWidth().padding(top = statusTop + 6.dp, bottom = 10.dp).padding(horizontal = AppleDimens.screenPadding)) {
        Row(Modifier.fillMaxWidth().height(32.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Box(contentAlignment = Alignment.CenterStart) { leadingAction?.invoke() }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) { trailingActions() }
        }
        Spacer(Modifier.height(4.dp))
        Text(title, style = AppleTypography.largeTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun AppleTopIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val i = remember { MutableInteractionSource() }
    Box(modifier.size(AppleDimens.topBarActionSize).clickable(i, null, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription, tint = AppleColors.Accent, modifier = Modifier.size(AppleDimens.topBarActionIconSize))
    }
}

@Composable
fun AppleSearchField(query: String, onQueryChange: (String) -> Unit, placeholder: String = "Поиск в медиатеке", modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(AppleDimens.searchFieldHeight).clip(AppleDimens.pillShape).background(AppleColors.GroupSurface).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Search, null, tint = AppleColors.TextSecondary, modifier = Modifier.size(18.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) Text(placeholder, color = AppleColors.TextSecondary, fontSize = 15.sp, maxLines = 1)
            BasicTextField(value = query, onValueChange = onQueryChange, singleLine = true, textStyle = TextStyle(color = AppleColors.TextPrimary, fontSize = 15.sp), cursorBrush = SolidColor(AppleColors.Accent), modifier = Modifier.fillMaxWidth())
        }
        if (query.isNotEmpty()) {
            val c = remember { MutableInteractionSource() }
            Box(Modifier.size(22.dp).clickable(c, null) { onQueryChange("") }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Close, "Очистить", tint = AppleColors.TextSecondary, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
fun AppleButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, filledAccent: Boolean = false) {
    val i = remember { MutableInteractionSource() }
    val bg = if (filledAccent) AppleColors.Accent else AppleColors.GroupSurface
    val fg = if (filledAccent) AppleColors.TextPrimary else AppleColors.Accent
    Row(modifier.height(AppleDimens.buttonHeight).clip(AppleDimens.pillShape).background(bg).clickable(i, null, onClick = onClick).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(6.dp)) }
        Text(text, style = AppleTypography.buttonLabel.copy(color = fg), maxLines = 1)
    }
}

@Composable
fun AppleSegmented(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val safe = selectedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0))
    val anim by animateFloatAsState(safe.toFloat(), SonoraMotion.tactileSpring(0.88f, 780f), label = "seg")
    BoxWithConstraints(modifier.fillMaxWidth().height(AppleDimens.segmentedHeight).clip(AppleDimens.pillShape).background(AppleColors.GroupSurface).padding(3.dp)) {
        val w = maxWidth / options.size.coerceAtLeast(1)
        Box(Modifier.offset(x = w * anim).width(w).height(AppleDimens.segmentedHeight - 6.dp).clip(AppleDimens.pillShape).background(AppleColors.SegmentThumb))
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            options.forEachIndexed { idx, label ->
                val i = remember { MutableInteractionSource() }
                Box(Modifier.weight(1f).height(AppleDimens.segmentedHeight - 6.dp).clickable(i, null) { onSelect(idx) }, contentAlignment = Alignment.Center) {
                    Text(label, color = if (idx == safe) AppleColors.TextPrimary else AppleColors.TextSecondary, fontSize = 13.sp, fontWeight = if (idx == safe) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun AppleListRow(title: String, subtitle: String, artworkUri: Any?, modifier: Modifier = Modifier, isCurrent: Boolean = false, fallbackIcon: ImageVector = Icons.Rounded.MusicNote, artworkShape: Shape = RoundedCornerShape(AppleDimens.radiusRowArt), onClick: (Rect?, Rect?) -> Unit = { _, _ -> }, trailingAction: (@Composable () -> Unit)? = null) {
    val ctx = LocalContext.current
    val req = remember(artworkUri) { artworkUri?.let { ImageRequest.Builder(ctx).data(it).size(128).build() } }
    val rc = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val tc = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val i = remember { MutableInteractionSource() }
    Column(modifier.fillMaxWidth().onGloballyPositioned { rc[0] = it }.clickable(i, null) { onClick(rc[0]?.takeIf { it.isAttached }?.boundsInRoot(), tc[0]?.takeIf { it.isAttached }?.boundsInRoot()) }) {
        Row(Modifier.fillMaxWidth().padding(horizontal = AppleDimens.screenPadding, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(AppleDimens.rowArtSize).onGloballyPositioned { tc[0] = it }.clip(artworkShape).background(AppleColors.GroupSurface), contentAlignment = Alignment.Center) {
                Icon(fallbackIcon, null, tint = AppleColors.TextSecondary, modifier = Modifier.size(20.dp))
                if (req != null) AsyncImage(req, title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(AppleDimens.rowArtTextGap))
            Column(Modifier.weight(1f)) {
                Text(title, style = AppleTypography.rowTitle.copy(color = if (isCurrent) AppleColors.Accent else AppleColors.TextPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = AppleTypography.rowSubtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (trailingAction != null) { Spacer(Modifier.width(8.dp)); trailingAction() }
        }
        AppleHairlineDivider(startIndent = AppleDimens.screenPadding + AppleDimens.rowArtSize + AppleDimens.rowArtTextGap)
    }
}

@Composable
fun AppleTrackListRow(track: LocalTrack, isCurrent: Boolean, showAlbumSubtitle: Boolean, onClick: (Rect?, Rect?) -> Unit, onMoreClick: () -> Unit, modifier: Modifier = Modifier) {
    val sub = remember(track.id, showAlbumSubtitle) { buildString { append(track.artist); if (showAlbumSubtitle && track.album.isNotBlank()) { append(" — "); append(track.album) }; if (track.durationMs > 0L) { append(" • "); append(formatDuration(track.durationMs)) } } }
    AppleListRow(track.title, sub, track.artworkUri ?: track.contentUri, modifier, isCurrent, onClick = onClick, trailingAction = {
        val mi = remember { MutableInteractionSource() }
        Box(Modifier.size(32.dp).clickable(mi, null, onClick = onMoreClick), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MoreHoriz, "Действия", tint = AppleColors.TextSecondary, modifier = Modifier.size(20.dp)) }
    })
}

@Composable
fun AppleSettingsGroup(modifier: Modifier = Modifier, header: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = AppleDimens.screenPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!header.isNullOrBlank()) Text(header.uppercase(), color = AppleColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(AppleDimens.radiusGroup)).background(AppleColors.GroupSurface)) { content() }
    }
}

@Composable
fun AppleSettingsRow(icon: ImageVector, color: Color, title: String, value: String? = null, showDivider: Boolean = true, showChevron: Boolean = true, trailing: (@Composable () -> Unit)? = null, onClick: (() -> Unit)? = null) {
    val i = remember { MutableInteractionSource() }
    Column(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(i, null, onClick = onClick) else Modifier)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(AppleDimens.settingsIconBoxSize).clip(RoundedCornerShape(AppleDimens.radiusSettingsIcon)).background(color), contentAlignment = Alignment.Center) { Icon(icon, null, tint = AppleColors.TextPrimary, modifier = Modifier.size(AppleDimens.settingsIconGlyphSize)) }
            Spacer(Modifier.width(12.dp))
            Text(title, color = AppleColors.TextPrimary, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() } else {
                if (!value.isNullOrBlank()) { Spacer(Modifier.width(8.dp)); Text(value, color = AppleColors.TextSecondary, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                if (showChevron) { Spacer(Modifier.width(4.dp)); Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = AppleColors.TextSecondary, modifier = Modifier.size(20.dp)) }
            }
        }
        if (showDivider) AppleHairlineDivider(startIndent = 16.dp + AppleDimens.settingsIconBoxSize + 12.dp)
    }
}

@Composable
fun AppleGlassPanel(hazeState: HazeState, modifier: Modifier = Modifier, shape: Shape = AppleDimens.pillShape, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.sonoraFrostedGlass(hazeState = hazeState, shape = shape, shadowElevation = 10.dp).background(AppleColors.GlassBackdropTint), content = content)
}

@Composable
fun AppleFloatingDock(hazeState: HazeState, currentTrack: LocalTrack?, isPlaying: Boolean, playbackProgressProvider: () -> Float, selectedTab: Int, onSelectTab: (Int) -> Unit, onTogglePlayPause: () -> Unit, onOpenNowPlaying: () -> Unit, onMiniPlayerBounds: (Rect, Rect) -> Unit, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val mc = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val cc = remember { arrayOfNulls<LayoutCoordinates>(1) }
    Column(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = AppleDimens.floatingMargin).padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(AppleDimens.floatingGap)) {
        if (currentTrack != null) {
            val req = remember(currentTrack.id) { ImageRequest.Builder(ctx).data(currentTrack.artworkUri ?: currentTrack.contentUri).size(128).build() }
            val oi = remember { MutableInteractionSource() }
            AppleGlassPanel(hazeState, Modifier.fillMaxWidth().height(AppleDimens.miniPlayerHeight).onGloballyPositioned { mc[0] = it; val c = mc[0]?.takeIf { x -> x.isAttached }?.boundsInRoot(); val k = cc[0]?.takeIf { x -> x.isAttached }?.boundsInRoot(); if (c != null && k != null) onMiniPlayerBounds(c, k) }.clickable(oi, null) { val c = mc[0]?.takeIf { x -> x.isAttached }?.boundsInRoot(); val k = cc[0]?.takeIf { x -> x.isAttached }?.boundsInRoot(); if (c != null && k != null) onMiniPlayerBounds(c, k); onOpenNowPlaying() }) {
                Box(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxSize().padding(start = 8.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).onGloballyPositioned { cc[0] = it }.clip(AppleDimens.pillShape).background(AppleColors.GroupSurface), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.MusicNote, null, tint = AppleColors.TextSecondary, modifier = Modifier.size(18.dp))
                            AsyncImage(req, currentTrack.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(currentTrack.title, color = AppleColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(currentTrack.artist, color = AppleColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        val pi = remember { MutableInteractionSource() }
                        Box(Modifier.size(38.dp).clickable(pi, null, onClick = onTogglePlayPause), contentAlignment = Alignment.Center) { Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = AppleColors.TextPrimary, modifier = Modifier.size(26.dp)) }
                    }
                    Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp).height(2.dp)) {
                        val p = playbackProgressProvider().coerceIn(0f, 1f)
                        if (p > 0.001f) drawRect(AppleColors.Accent, size = Size(size.width * p, size.height))
                    }
                }
            }
        }
        AppleGlassPanel(hazeState, Modifier.fillMaxWidth().height(AppleDimens.navBarHeight)) {
            val items = remember { listOf(Triple(3, Icons.Rounded.Home, "Главная"), Triple(0, Icons.Rounded.MusicNote, "Треки"), Triple(1, Icons.AutoMirrored.Rounded.PlaylistPlay, "Плейлисты"), Triple(2, Icons.Rounded.Settings, "Настройки")) }
            val slot = items.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)
            val anim by animateFloatAsState(slot.toFloat(), SonoraMotion.tactileSpring(0.86f, 860f), label = "anc")
            BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 5.dp)) {
                val w = maxWidth / items.size
                Box(Modifier.offset(x = w * anim).width(w).height(AppleDimens.navBarHeight - 10.dp).clip(AppleDimens.pillShape).background(AppleColors.GlassActivePill))
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    items.forEach { (id, icon, label) ->
                        val sel = selectedTab == id
                        val tint by animateColorAsState(if (sel) AppleColors.Accent else AppleColors.TextSecondary, label = "anit")
                        val ti = remember { MutableInteractionSource() }
                        Column(Modifier.weight(1f).height(AppleDimens.navBarHeight - 10.dp).clickable(ti, null) { onSelectTab(id) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(icon, label, tint = tint, modifier = Modifier.size(21.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(label, style = AppleTypography.navLabel.copy(color = tint, fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
