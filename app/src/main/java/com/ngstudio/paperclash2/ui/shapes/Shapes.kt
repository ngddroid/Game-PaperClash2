package com.ngstudio.paperclash2.ui.shapes

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ngstudio.paperclash2.R
import com.ngstudio.paperclash2.ads.Placements
import com.ngstudio.paperclash2.audio.Sfx
import com.ngstudio.paperclash2.data.Progress
import com.ngstudio.paperclash2.engine.level.Journey
import com.ngstudio.paperclash2.engine.surface.SolidCategory
import com.ngstudio.paperclash2.ui.AppState
import com.ngstudio.paperclash2.ui.LocalFx
import com.ngstudio.paperclash2.ui.art.ShapeThumb
import com.ngstudio.paperclash2.ui.components.CoinPill
import com.ngstudio.paperclash2.ui.components.GameButton
import com.ngstudio.paperclash2.ui.components.GameDialog
import com.ngstudio.paperclash2.ui.components.OutlinedText
import com.ngstudio.paperclash2.ui.components.ProgressStrip
import com.ngstudio.paperclash2.ui.components.VSpace
import com.ngstudio.paperclash2.ui.theme.PC
import com.ngstudio.paperclash2.ui.theme.Type

/** Card colour per object family. */
fun familyColor(c: SolidCategory): Color = when (c) {
    SolidCategory.BASICS -> PC.Sky
    SolidCategory.TREATS -> PC.Coral
    SolidCategory.ANIMALS -> PC.Mint
    SolidCategory.THINGS -> PC.Grape
    SolidCategory.SKY -> PC.SkyDark
}

/**
 * The Shape Journey map: all 100 objects in the order they open. Each card shows the object,
 * how much of it you have conquered, a crown once it is yours and a lock until the one before it
 * is conquered. Tap an open shape to play it.
 */
@Composable
fun ShapesTab(state: AppState) {
    val save by state.save.state.collectAsState()
    val current = Progress.currentShape(save)
    val conquered = Progress.shapesConquered(save)
    val grid = rememberLazyGridState()
    LaunchedEffect(Unit) { grid.scrollToItem((current - 3).coerceAtLeast(0)) }
    Column(Modifier.fillMaxSize().background(PC.Cream)) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedText("SHAPES", Type.title.copy(color = Color.White), outline = PC.Ink, width = 9f)
            Spacer(Modifier.weight(1f))
            CoinPill(save.coins)
        }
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
        VSpace(8.dp)
        LazyVerticalGrid(
            GridCells.Fixed(3), state = grid,
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 130.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(Journey.count, key = { Journey.order[it] }) { k ->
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
