package com.irblaster.remote.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irblaster.remote.ir.IrHardware
import com.irblaster.remote.ir.RemoteKey

@Composable
fun PulseRings(color: Color, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "pulse")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "p")
    Canvas(modifier) {
        val r = size.minDimension / 2
        for (i in 0 until 3) {
            val f = (p + i / 3f) % 1f
            drawCircle(color.copy(alpha = (1f - f) * 0.7f), radius = r * (0.3f + 0.7f * f), style = Stroke(3.dp.toPx()))
        }
        drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = Offset(size.width / 2, size.height / 2), radius = r * 0.3f), radius = r * 0.3f)
    }
}

@Composable
fun DetectionScreen(detected: IrHardware?, usbCount: Int) {
    val color = if (detected != null) NeonGreen else NeonRed
    Column(
        Modifier.fillMaxSize().background(Color.Black).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Text("IR BLASTER\nREMOTE CONTROL TV", color = NeonBlue, fontSize = 22.sp, fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center, letterSpacing = 3.sp)
        Spacer(Modifier.height(40.dp))
        Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
            PulseRings(color, Modifier.fillMaxSize())
            Icon(Icons.Filled.SettingsRemote, null, tint = Color.White, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(40.dp))
        Column(Modifier.fillMaxWidth().glass(glow = color).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (detected != null) {
                Text("IR BLASTER DETECTED", color = NeonGreen, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("WAIT YOUR REMOTE...", color = Color.White, fontSize = 16.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(14.dp))
                Text(detected.title, color = NeonBlue, fontSize = 13.sp, textAlign = TextAlign.Center)
                Text(detected.detail, color = TextDim, fontSize = 12.sp, textAlign = TextAlign.Center)
            } else {
                Text("IR BLASTER NOT DETECTED", color = NeonRed, fontSize = 21.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("PLEASE CONNECT YOUR IR BLASTER TO CONTINUE.", color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Text("Se verifică hardware-ul în continuu…\nConectează un IR Blaster pe mufa 3.5mm sau USB-C, sau folosește un telefon cu IR integrat.",
                    color = TextDim, fontSize = 12.sp, textAlign = TextAlign.Center)
                if (usbCount > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text("$usbCount dispozitiv(e) USB găsite, dar niciunul nu e un emițător IR compatibil cu Android.",
                        color = TextDim, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun RemoteButton(
    label: String, icon: ImageVector? = null, modifier: Modifier = Modifier, size: Dp = 64.dp,
    glow: Color = NeonBlue, shape: RoundedCornerShape = RoundedCornerShape(20.dp), onClick: () -> Unit
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(dampingRatio = 0.5f), label = "s")
    val haptic = LocalHapticFeedback.current
    Box(
        modifier.scale(scale).heightIn(min = size).clip(shape)
            .background(if (pressed) glow.copy(alpha = 0.25f) else GlassFill)
            .glass(radius = 20.dp, glow = glow, strength = if (pressed) 0.95f else 0.4f)
            .clickable(src, indication = null) { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
            if (icon != null) Icon(icon, label, tint = glow, modifier = Modifier.size(24.dp))
            Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun RemoteScreen(
    hardware: IrHardware, savedName: String?, status: String,
    onKey: (RemoteKey) -> Unit, onForget: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF020B14), Color.Black, Color(0xFF02140A))))
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(Modifier.fillMaxWidth().glass().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(NeonGreen))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(hardware.title, color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(savedName?.let { "TV: $it" } ?: "TV: căutare automată în toate mărcile", color = Color.White, fontSize = 13.sp)
            }
            if (savedName != null) {
                Text("CAUTĂ DIN NOU", color = NeonBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onForget() }.padding(8.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(status, color = TextDim, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.height(32.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            RemoteButton("SOURCE", Icons.Filled.Input, Modifier.width(84.dp)) { onKey(RemoteKey.SOURCE) }
            RemoteButton("POWER", Icons.Filled.PowerSettingsNew, Modifier.size(84.dp), size = 84.dp, glow = NeonRed,
                shape = CircleShape) { onKey(RemoteKey.POWER) }
            RemoteButton("SETTINGS", Icons.Filled.Settings, Modifier.width(84.dp)) { onKey(RemoteKey.SETTINGS) }
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RemoteButton("HOME", Icons.Filled.Home, Modifier.weight(1f)) { onKey(RemoteKey.HOME) }
            RemoteButton("MENU", Icons.Filled.Menu, Modifier.weight(1f)) { onKey(RemoteKey.MENU) }
            RemoteButton("BACK", Icons.Filled.ArrowBack, Modifier.weight(1f)) { onKey(RemoteKey.BACK) }
        }
        Spacer(Modifier.height(20.dp))
        // D-pad
        Box(Modifier.size(250.dp).glass(radius = 125.dp, glow = NeonBlue, strength = 0.6f).clip(CircleShape), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RemoteButton("", Icons.Filled.KeyboardArrowUp, Modifier.size(70.dp), shape = CircleShape) { onKey(RemoteKey.UP) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RemoteButton("", Icons.Filled.KeyboardArrowLeft, Modifier.size(70.dp), shape = CircleShape) { onKey(RemoteKey.LEFT) }
                    Spacer(Modifier.width(6.dp))
                    RemoteButton("OK", null, Modifier.size(84.dp), size = 84.dp, glow = NeonGreen, shape = CircleShape) { onKey(RemoteKey.OK) }
                    Spacer(Modifier.width(6.dp))
                    RemoteButton("", Icons.Filled.KeyboardArrowRight, Modifier.size(70.dp), shape = CircleShape) { onKey(RemoteKey.RIGHT) }
                }
                RemoteButton("", Icons.Filled.KeyboardArrowDown, Modifier.size(70.dp), shape = CircleShape) { onKey(RemoteKey.DOWN) }
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(80.dp).glass().padding(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RemoteButton("VOL +", Icons.Filled.VolumeUp, Modifier.fillMaxWidth()) { onKey(RemoteKey.VOL_UP) }
                RemoteButton("VOL -", Icons.Filled.VolumeDown, Modifier.fillMaxWidth()) { onKey(RemoteKey.VOL_DOWN) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                RemoteButton("MUTE", Icons.Filled.VolumeOff, Modifier.width(96.dp), glow = NeonGreen) { onKey(RemoteKey.MUTE) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RemoteButton("PLAY", Icons.Filled.PlayArrow, Modifier.width(64.dp), glow = NeonGreen) { onKey(RemoteKey.PLAY) }
                    RemoteButton("PAUSE", Icons.Filled.Pause, Modifier.width(64.dp), glow = NeonGreen) { onKey(RemoteKey.PAUSE) }
                }
            }
            Column(Modifier.width(80.dp).glass().padding(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RemoteButton("CH +", Icons.Filled.KeyboardArrowUp, Modifier.fillMaxWidth()) { onKey(RemoteKey.CH_UP) }
                RemoteButton("CH -", Icons.Filled.KeyboardArrowDown, Modifier.fillMaxWidth()) { onKey(RemoteKey.CH_DOWN) }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ScanOverlay(
    key: RemoteKey, progress: Float, currentName: String, currentBrands: String, protocol: String,
    tried: Int, total: Int, onResponded: () -> Unit, onCancel: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color(0xE6000000)).clickable(enabled = false) {}, contentAlignment = Alignment.Center) {
        Column(Modifier.padding(24.dp).fillMaxWidth().glass(glow = NeonBlue, strength = 0.8f).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                PulseRings(NeonBlue, Modifier.fillMaxSize())
                Icon(Icons.Filled.Tv, null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("SEARCHING FOR COMPATIBLE TV...", color = NeonBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text("Buton: ${key.label} • se trimite în toate mărcile", color = TextDim, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Color(0x22FFFFFF))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress.coerceIn(0f, 1f)).clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(listOf(NeonBlue, NeonGreen))))
            }
            Spacer(Modifier.height(8.dp))
            Text("${(progress * 100).toInt()}%", color = NeonGreen, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            Text(currentName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Text(currentBrands, color = TextDim, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 3)
            Text("Protocol: $protocol • profil $tried / $total", color = NeonBlue, fontSize = 11.sp)
            Spacer(Modifier.height(18.dp))
            Text("Când televizorul reacționează, apasă:", color = TextDim, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            RemoteButton("TV-UL A RĂSPUNS ✓", Icons.Filled.CheckCircle, Modifier.fillMaxWidth(), glow = NeonGreen) { onResponded() }
            Spacer(Modifier.height(10.dp))
            RemoteButton("BACK • ANULEAZĂ", Icons.Filled.ArrowBack, Modifier.fillMaxWidth(), glow = NeonRed) { onCancel() }
        }
    }
}
