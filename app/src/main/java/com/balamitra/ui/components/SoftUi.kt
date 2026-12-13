package com.balamitra.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balamitra.app.R
import com.balamitra.ui.theme.CardBackground
import com.balamitra.ui.theme.DeepBlack
import com.balamitra.ui.theme.GoldDeep
import com.balamitra.ui.theme.GoldEdge
import com.balamitra.ui.theme.Hairline
import com.balamitra.ui.theme.MicGold
import com.balamitra.ui.theme.MicGoldDeep
import com.balamitra.ui.theme.MicGoldLight
import com.balamitra.ui.theme.MicGoldMid
import com.balamitra.ui.theme.NeonGreen
import com.balamitra.ui.theme.NeonGreenDeep
import com.balamitra.ui.theme.NeonGreenLight
import com.balamitra.ui.theme.NeonGreenMid
import com.balamitra.ui.theme.NeonInk
import com.balamitra.ui.theme.SoftHighlight
import com.balamitra.ui.theme.SoftShade
import com.balamitra.ui.theme.TextPrimary
import com.balamitra.ui.theme.TextSecondary
import com.balamitra.ui.theme.WarmSandBackground

/*
 * Soft UI × Balamitra building blocks (see design/soft-fusion.html).
 * Rule: things you tap are raised; numbers and text are flat; the main action is gold.
 */

/** Raised Soft UI surface: reliable elevation shadow across all API levels (API 26+). */
fun Modifier.softRaised(corner: Dp, depth: Dp = 6.dp, surface: Color = WarmSandBackground): Modifier =
    this.shadow(
        elevation = depth,
        shape = RoundedCornerShape(corner),
        ambientColor = SoftShade,
        spotColor = SoftShade
    )

/** White grouped card that sits up from the cream background. */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    corner: Dp = 18.dp,
    color: Color = CardBackground,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier
            .softRaised(corner, 6.dp, color)
            .clip(shape)
            .background(color, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) { content() }
}

/** Pressed-in well, for things you type or speak into. */
fun Modifier.softWell(corner: Dp = 14.dp): Modifier =
    clip(RoundedCornerShape(corner))
        .background(Color(0xFFF4F0E7), RoundedCornerShape(corner))
        .border(1.dp, SoftShade, RoundedCornerShape(corner))

/** Soft pill button (chosen in design/button-options.html, option 1). */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    icon: ImageVector? = null,
    compact: Boolean = false
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, tween(90), label = "pillPress")
    val shape = RoundedCornerShape(50)
    val base = modifier.scale(scale)
    val skin = if (primary) {
        base.shadow(if (pressed) 2.dp else 7.dp, shape, ambientColor = GoldEdge, spotColor = GoldEdge)
            .background(Brush.verticalGradient(listOf(Color(0xFFF6C445), Color(0xFFEBAA12))), shape)
    } else {
        base.softRaised(28.dp, if (pressed) 1.dp else 4.dp)
            .background(if (pressed) Color(0xFFF1ECE1) else WarmSandBackground, shape)
    }
    Row(
        modifier = skin
            .clip(shape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .heightIn(min = if (compact) 40.dp else 52.dp)
            .padding(horizontal = if (compact) 14.dp else 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (primary) DeepBlack else GoldDeep, modifier = Modifier.size(if (compact) 18.dp else 21.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 14.sp else 16.sp,
            lineHeight = if (compact) 20.sp else 22.sp,
            color = if (primary) DeepBlack else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Full-width action: picture + action word + arrow, on a key with a solid edge that sinks when pressed.
 * Used for the main jobs on Today so rural users never confuse them with information.
 */
@Composable
fun ActionKeyButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val edge = 2.5.dp
    val shape = RoundedCornerShape(16.dp)
    val edgeColor = if (primary) GoldEdge else Color(0xFFDDAA2C)
    Box(
        modifier
            .fillMaxWidth()
            .shadow(if (pressed) 2.dp else 6.dp, shape, ambientColor = SoftShade, spotColor = if (primary) GoldEdge else SoftShade)
            .background(edgeColor, shape)
            .padding(bottom = edge)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { translationY = if (pressed) edge.toPx() else 0f }
                .clip(shape)
                .background(if (primary) Color(0xFFF0B31C) else CardBackground, shape)
                .then(if (primary) Modifier else Modifier.border(1.dp, edgeColor, shape))
                .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
                .heightIn(min = 60.dp)
                .padding(start = 10.dp, end = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (primary) Color.White.copy(alpha = 0.45f) else Color(0xFFFDF0CC)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = if (primary) DeepBlack else Color(0xFF8A5F00), modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(text, fontWeight = FontWeight.Bold, fontSize = 16.5.sp, lineHeight = 22.sp, color = if (primary) DeepBlack else TextPrimary, modifier = Modifier.weight(1f), maxLines = 2)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextPrimary.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
            }
        }
    }
}

/** One flat number with a coloured dot and a label. Numbers are information, so they have no box. */
data class StatItem(val value: String, val label: String, val dot: Color)

@Composable
fun StatStrip(items: List<StatItem>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        items.forEachIndexed { i, item ->
            if (i > 0) Box(Modifier.width(1.5.dp).padding(vertical = 2.dp).fillMaxHeight().background(Hairline))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(item.dot))
                    Spacer(Modifier.width(7.dp))
                    Text(item.value, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
                }
                Spacer(Modifier.height(2.dp))
                Text(item.label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary, lineHeight = 18.sp, maxLines = 3)
            }
        }
    }
}

/** Section header in the iOS style: small capitals, dark enough to read in sunlight. */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(), fontSize = 13.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 0.5.sp, modifier = Modifier.weight(1f))
        trailing()
    }
}

/** The logo art (no wordmark) as a black vector, shown without a box. */
@Composable
fun BalamitraMark(modifier: Modifier = Modifier, height: Dp = 38.dp) {
    Image(
        painter = painterResource(id = R.drawable.balamitra_mark),
        contentDescription = "Balamitra",
        modifier = modifier.height(height).width(height * (692f / 391f))
    )
}

/**
 * 3D voice button. Deep gold dome when off; sinks and turns neon green when pressed or listening,
 * with a green ring pulsing outwards and moving bars while it listens.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VoiceMicButton(
    listening: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    contentDescription: String = "Speak",
    onLongClick: (() -> Unit)? = null
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val on = listening || pressed
    val pulse = rememberInfiniteTransition(label = "micPulse")
    val ring by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart), label = "ring")
    val wave by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "wave")
    val ink by animateColorAsState(if (on) NeonInk else Color(0xFF2B1D00), label = "ink")
    val glow by animateColorAsState(if (on) NeonGreen else MicGoldDeep, label = "glow")

    Box(
        modifier
            .size(size)
            .offset(y = if (pressed) 2.dp else 0.dp)
            .shadow(if (on) 18.dp else 10.dp, CircleShape, ambientColor = glow, spotColor = glow)
            .drawBehind {
                val w = this.size.width
                if (listening) {
                    drawCircle(
                        color = NeonGreen.copy(alpha = 0.75f * (1f - ring)),
                        radius = w / 2f * (1f + 0.45f * ring),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                val colors = if (on) listOf(NeonGreenLight, Color(0xFF7DFFB0), NeonGreen, NeonGreenMid, NeonGreenDeep)
                             else listOf(MicGoldLight, MicGold, MicGoldMid, MicGoldDeep, MicGoldDeep)
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to colors[0], 0.25f to colors[1], 0.45f to colors[2], 0.75f to colors[3], 1f to colors[4],
                        center = Offset(w * 0.34f, w * 0.28f), radius = w * 0.85f
                    )
                )
                // shade at the bottom of the dome
                drawCircle(brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x55402800)), startY = w * 0.55f, endY = w))
                // shine near the top-left
                drawOval(
                    brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), Color.Transparent), center = Offset(w * 0.37f, w * 0.22f), radius = w * 0.2f),
                    topLeft = Offset(w * 0.18f, w * 0.12f), size = Size(w * 0.38f, w * 0.2f)
                )
            }
            .clip(CircleShape)
            .combinedClickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        val heights = listOf(10f, 18f, 27f, 18f, 10f)
        Row(horizontalArrangement = Arrangement.spacedBy(3.5.dp), verticalAlignment = Alignment.CenterVertically) {
            heights.forEachIndexed { i, h ->
                val f = if (listening) 0.45f + 0.55f * (((wave + i * 0.18f) % 1f).let { if (it > 0.5f) 1f - it else it } * 2f) else 1f
                Box(Modifier.width(4.dp).height((h * f).dp).clip(RoundedCornerShape(2.dp)).background(ink))
            }
        }
    }
}

/** One tab of the bottom bar. */
data class BarTab(val key: Any, val label: String, val icon: ImageVector)

/** Bottom tab bar: large dark icons; the open tab sits on a gold key. */
@Composable
fun SoftTabBar(tabs: List<BarTab>, selected: Any, onSelect: (Any) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(0.dp), ambientColor = SoftShade, spotColor = SoftShade)
            .background(WarmSandBackground)
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        tabs.forEach { tab ->
            val on = tab.key == selected
            Column(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Tab) { onSelect(tab.key) }
                    .padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(width = if (tabs.size > 5) 44.dp else 52.dp, height = 34.dp)
                        .then(
                            if (on) Modifier
                                .shadow(4.dp, RoundedCornerShape(12.dp), ambientColor = GoldEdge, spotColor = GoldEdge)
                                .background(GoldEdge, RoundedCornerShape(12.dp))
                                .padding(bottom = 2.dp)
                                .background(Color(0xFFF0B31C), RoundedCornerShape(12.dp))
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(tab.icon, contentDescription = null, tint = if (on) DeepBlack else Color(0xFF3A4550), modifier = Modifier.size(if (tabs.size > 5) 22.dp else 25.dp))
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    tab.label,
                    fontSize = if (tabs.size > 5) 10.sp else 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (on) TextPrimary else Color(0xFF3A4550),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
