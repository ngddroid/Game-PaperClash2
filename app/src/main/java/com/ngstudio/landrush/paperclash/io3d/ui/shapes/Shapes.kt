package com.ngstudio.landrush.paperclash.io3d.ui.shapes

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ngstudio.landrush.paperclash.io3d.R
import com.ngstudio.landrush.paperclash.io3d.ads.Placements
import com.ngstudio.landrush.paperclash.io3d.audio.Sfx
import com.ngstudio.landrush.paperclash.io3d.data.Progress
import com.ngstudio.landrush.paperclash.io3d.engine.level.Journey
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidCategory
import com.ngstudio.landrush.paperclash.io3d.engine.surface.SolidLibrary
import com.ngstudio.landrush.paperclash.io3d.ui.AppState
import com.ngstudio.landrush.paperclash.io3d.ui.LocalFx
import com.ngstudio.landrush.paperclash.io3d.ui.art.ShapeThumb
import com.ngstudio.landrush.paperclash.io3d.ui.components.CoinPill
import com.ngstudio.landrush.paperclash.io3d.ui.components.GameButton
import com.ngstudio.landrush.paperclash.io3d.ui.components.GameDialog
import com.ngstudio.landrush.paperclash.io3d.ui.components.OutlinedText
import com.ngstudio.landrush.paperclash.io3d.ui.components.ProgressStrip
import com.ngstudio.landrush.paperclash.io3d.ui.components.VSpace
import com.ngstudio.landrush.paperclash.io3d.ui.theme.PC
import com.ngstudio.landrush.paperclash.io3d.ui.theme.Type

/** Card colour per object family — vibrant, distinct per category. */
fun familyColor(c: SolidCategory): Color = when (c) {
    SolidCategory.BASICS  -> Color(0xFF4BA3FF)   // Electric Blue
    SolidCategory.TREATS  -> Color(0xFFFF6B57)   // Juicy Coral-Red
    SolidCategory.ANIMALS -> Color(0xFF2EC4A0)   // Tropical Teal
    SolidCategory.THINGS  -> Color(0xFFFF9A3D)   // Warm Amber
    SolidCategory.SKY     -> Color(0xFF7A5CFF)   // Deep Violet
}

/** Tab accent colour — richer/darker shade for selected border & text. */
private fun familyAccent(c: SolidCategory?): Color = when (c) {
    SolidCategory.BASICS  -> Color(0xFF1A6FD4)   // Navy Blue
    SolidCategory.TREATS  -> Color(0xFFD93B22)   // Deep Red
    SolidCategory.ANIMALS -> Color(0xFF1A9177)   // Deep Teal
    SolidCategory.THINGS  -> Color(0xFFD97015)   // Burnt Orange
    SolidCategory.SKY     -> Color(0xFF4E32CC)   // Indigo
    null                  -> Color(0xFFD97E00)   // Deep Gold
}

/** "All" tab colour — golden/warm so it stands apart from categories. */
private val tabAllColor = Color(0xFFFFC83D)      // Sun Yellow

/** Emoji icon per category for the tab bar. */
private fun categoryEmoji(c: SolidCategory?): String = when (c) {
    SolidCategory.BASICS  -> "🔷"
    SolidCategory.TREATS  -> "🍭"
    SolidCategory.ANIMALS -> "🐾"
    SolidCategory.THINGS  -> "⚙️"
    SolidCategory.SKY     -> "🌌"
    null                  -> "🎮"
}

/**
 * A single tab chip in the category tab bar.
 * [color] = fill/background tint; [accent] = border + text color when selected.
 */
@Composable
private fun CategoryTab(
    label: String,
    emoji: String,
    color: Color,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val fillAlpha by animateFloatAsState(if (selected) 0.92f else 0.10f, tween(220), label = "tab_fill")
    val scale by animateFloatAsState(if (selected) 1.05f else 1f, tween(200), label = "tab_scale")
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(color.copy(alpha = fillAlpha))
            .border(2.dp, if (selected) accent else color.copy(alpha = 0.40f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(emoji, style = Type.small.copy(fontSize = 15.sp))
            Text(
                label,
                style = Type.label.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) Color.White else accent,
                ),
            )
        }
    }
}

/**
 * The Shape Journey map: all 505 objects arranged by category tabs.
 * "All" shows the full journey order; each category tab filters to that family only.
 */
@Composable
fun ShapesTab(state: AppState) {
    val save by state.save.state.collectAsState()
    val current = Progress.currentShape(save)
    val conquered = Progress.shapesConquered(save)

    // null = All, non-null = specific category filter
    var selectedCategory by rememberSaveable { mutableStateOf<SolidCategory?>(null) }

    // Build the index list to display: either all journey indices, or filtered by category
    val displayIndices = remember(selectedCategory) {
        if (selectedCategory == null) {
            (0 until Journey.count).toList()
        } else {
            val cat = selectedCategory!!
            (0 until Journey.count).filter { k -> Journey.shapeAt(k).category == cat }
        }
    }

    val grid = rememberLazyGridState()
    // Scroll to the current shape when "All" tab is active; otherwise scroll to top on tab switch
    LaunchedEffect(selectedCategory) {
        if (selectedCategory == null) {
            grid.scrollToItem((displayIndices.indexOf(current).coerceAtLeast(0) - 3).coerceAtLeast(0))
        } else {
            grid.scrollToItem(0)
        }
    }

    Column(Modifier.fillMaxSize().background(PC.Cream)) {
        // Header
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedText("SHAPES", Type.title.copy(color = Color.White), outline = PC.Ink, width = 9f)
            Spacer(Modifier.weight(1f))
            CoinPill(save.coins)
        }

        // Conquest progress summary
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_crown), null, Modifier.size(26.dp))
                Spacer(Modifier.width(6.dp))
                Text("$conquered / ${Journey.count} conquered", style = Type.label)
            }
            VSpace(4.dp)
            ProgressStrip(conquered / Journey.count.toFloat(), Modifier.fillMaxWidth(), color = PC.Sun)
            VSpace(4.dp)
            Text("Paint each shape to 100% to open the next one. Every round adds up.", style = Type.small)
        }

        VSpace(10.dp)

        // ── Category Tab Bar ──────────────────────────────────────────────────
        val tabScrollState = rememberScrollState()
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(tabScrollState)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // "All" tab
            CategoryTab(
                label = "All",
                emoji = categoryEmoji(null),
                color = tabAllColor,
                accent = familyAccent(null),
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
            )
            // One tab per category
            SolidCategory.entries.forEach { cat ->
                CategoryTab(
                    label = cat.title,
                    emoji = categoryEmoji(cat),
                    color = familyColor(cat),
                    accent = familyAccent(cat),
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                )
            }
        }

        // Category sub-title when a tab is active
        if (selectedCategory != null) {
            val cat = selectedCategory!!
            val catCount = displayIndices.size
            val catConquered = displayIndices.count { k -> Progress.shapePercent(save, k) >= 100f }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(familyAccent(cat))
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "$catConquered / $catCount conquered",
                    style = Type.small.copy(color = familyAccent(cat), fontWeight = FontWeight.Bold),
                )
            }
        } else {
            VSpace(6.dp)
        }

        // ── Shape Grid ────────────────────────────────────────────────────────
        LazyVerticalGrid(
            GridCells.Fixed(3), state = grid,
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 130.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(displayIndices, key = { k -> Journey.order[k] }) { k ->
                ShapeCard(state, k, k == current)
            }
        }
    }
}

@Composable
private fun ShapeCard(state: AppState, k: Int, current: Boolean) {
    val save by state.save.state.collectAsState()
    val fx = LocalFx.current
    val def = Journey.shapeAt(k)
    val open = Progress.isShapeUnlocked(save, k)
    val pct = Progress.shapePercent(save, k)
    val done = pct >= 100f
    val color = familyColor(def.category)
    val shape = RoundedCornerShape(18.dp)
    val glow = if (current) {
        val t = rememberInfiniteTransition(label = "cur")
        t.animateFloat(0.5f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "g").value
    } else 0f
    Column(
        Modifier
            .aspectRatio(0.78f)
            .clip(shape)
            .background(if (open) color.copy(alpha = 0.12f) else Color(0xFFEFE7D6))
            .border(if (current) 3.dp else 2.dp, if (current) PC.Sun.copy(alpha = glow) else Color(0xFFEADFC8), shape)
            .clickable { fx.play(Sfx.UI_TAP); state.openShape(k) }
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            ShapeThumb(null, def.id, Color(0xFFC9C0AE), 78.dp, locked = !open)
            Text("${k + 1}", style = Type.small.copy(fontSize = 11.sp, color = PC.InkSoft), modifier = Modifier.align(Alignment.TopStart))
            when {
                done -> Image(painterResource(R.drawable.ic_crown), "Conquered", Modifier.size(26.dp).align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp))
                !open -> Image(painterResource(R.drawable.ic_lock), "Locked", Modifier.size(22.dp).align(Alignment.TopEnd))
            }
        }
        Text(if (open) def.name else "???", style = Type.label.copy(fontSize = 12.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (open) {
            ProgressStrip(pct / 100f, Modifier.fillMaxWidth().padding(top = 2.dp), color = if (done) PC.Sun else color, height = 8.dp)
            Text(if (done) "Conquered" else "${pct.toInt()}%", style = Type.small.copy(fontSize = 10.sp, color = if (done) PC.SunDark else PC.InkSoft))
        }
    }
}

/** A locked shape: in debug, a test rewarded ad opens it; otherwise, conquer the one before it. */
@Composable
fun ShapeUnlockDialog(state: AppState, k: Int) {
    val fx = LocalFx.current
    val ads = state.app.ads
    val def = Journey.shapeAt(k)
    val need = Progress.journeyFrontier(state.data)
    GameDialog(onDismiss = { state.unlockShape = null }, tape = PC.Grape) {
        Box(Modifier.align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
            ShapeThumb(null, def.id, Color(0xFFC9C0AE), 96.dp, locked = true)
            Image(painterResource(R.drawable.ic_lock), null, Modifier.size(46.dp))
        }
        VSpace(6.dp)
        Text("Shape ${k + 1} is locked", style = Type.heading, modifier = Modifier.align(Alignment.CenterHorizontally))
        VSpace(8.dp)
        if (ads.rewardedAvailable) {
            Text("Watch a short ad to open this shape right now.", style = Type.body, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            VSpace(18.dp)
            GameButton("WATCH AD", {
                ads.showRewarded(Placements.UNLOCK_SHAPE) { ok ->
                    if (ok) {
                        state.save.update { Progress.unlockShapeByAd(it, k) }
                        fx.play(Sfx.UNLOCK)
                        fx.haptics.click()
                        state.unlockShape = null
                        state.toast = "${def.name} is open!"
                    }
                }
            }, Modifier.fillMaxWidth(), color = PC.Grape, dark = PC.GrapeDark, icon = R.drawable.ic_ad)
            VSpace(8.dp)
            GameButton("Not now", { state.unlockShape = null }, Modifier.fillMaxWidth(), color = PC.Paper, dark = PC.PaperDim,
                style = Type.button.copy(color = PC.Ink, fontSize = 17.sp), height = 48.dp, sound = Sfx.UI_BACK)
        } else {
            val prev = Journey.shapeAt(k - 1)
            Text("Conquer ${prev.name} to open it. Shapes open one by one!", style = Type.body, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            VSpace(18.dp)
            GameButton("PLAY ${Journey.shapeAt(need).name.uppercase()}", { state.playShape(need) },
                Modifier.fillMaxWidth(), color = PC.Mint, dark = PC.MintDark, icon = R.drawable.ic_play)
            VSpace(8.dp)
            GameButton("OK", { state.unlockShape = null }, Modifier.fillMaxWidth(), color = PC.Paper, dark = PC.PaperDim,
                style = Type.button.copy(color = PC.Ink, fontSize = 17.sp), height = 48.dp, sound = Sfx.UI_BACK)
        }
    }
}

@Composable
private fun Text(text: String, style: androidx.compose.ui.text.TextStyle, modifier: Modifier = Modifier, textAlign: TextAlign? = null,
                 maxLines: Int = Int.MAX_VALUE, overflow: TextOverflow = TextOverflow.Clip) =
    androidx.compose.material3.Text(text, modifier, style = style, textAlign = textAlign, maxLines = maxLines, overflow = overflow)
