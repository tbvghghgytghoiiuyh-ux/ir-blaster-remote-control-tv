package com.irblaster.remote

import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.irblaster.remote.ir.*
import com.irblaster.remote.ui.*
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

private enum class Stage { CHECKING, DETECTED, REMOTE }

private class Sent(val profile: IrProfile, val atMs: Long)

@Composable
fun App() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("remote_config", Context.MODE_PRIVATE) }
    val transmitter = remember { IrTransmitter(ctx) }
    val scope = rememberCoroutineScope()

    var hardware by remember { mutableStateOf<IrHardware?>(null) }
    var usbCount by remember { mutableStateOf(0) }
    var stage by remember { mutableStateOf(Stage.CHECKING) }
    var saved by remember { mutableStateOf(IrDatabase.byId(prefs.getString("profile", null))) }
    var status by remember { mutableStateOf("Apasă orice buton: aplicația caută singură televizorul.") }

    // Real hardware check, repeated every second for the whole session.
    LaunchedEffect(Unit) {
        while (isActive) {
            val hw = IrHardwareDetector.detect(ctx)
            usbCount = IrHardwareDetector.usbDevices(ctx)
            if (hw == null) { hardware = null; stage = Stage.CHECKING }
            else if (hardware == null || hardware!!::class != hw::class) {
                hardware = hw
                if (stage == Stage.CHECKING) stage = Stage.DETECTED
            }
            delay(1000)
        }
    }
    LaunchedEffect(stage) {
        if (stage == Stage.DETECTED) { delay(3000); if (hardware != null) stage = Stage.REMOTE }
    }

    // Scanning state
    var scanJob by remember { mutableStateOf<Job?>(null) }
    var scanKey by remember { mutableStateOf(RemoteKey.POWER) }
    var progress by remember { mutableStateOf(0f) }
    var current by remember { mutableStateOf<IrProfile?>(null) }
    var tried by remember { mutableStateOf(0) }
    val history = remember { mutableListOf<Sent>() }

    fun maxVolumeIfAudio(hw: IrHardware) {
        if (hw is IrHardware.AudioJack) {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)
        }
    }

    fun startScan(key: RemoteKey) {
        val hw = hardware ?: return
        maxVolumeIfAudio(hw)
        scanKey = key; progress = 0f; tried = 0; history.clear()
        val candidates = IrDatabase.profiles.filter { it.keys.containsKey(key) }
        scanJob = scope.launch {
            val totalMs = 30_000L
            val slot = totalMs / candidates.size
            val start = System.currentTimeMillis()
            val ticker = launch {
                while (isActive) {
                    progress = ((System.currentTimeMillis() - start).toFloat() / totalMs).coerceAtMost(1f)
                    delay(100)
                }
            }
            for ((i, p) in candidates.withIndex()) {
                current = p; tried = i + 1
                val frame = p.frameFor(key) ?: continue
                history.add(Sent(p, System.currentTimeMillis()))
                withContext(Dispatchers.IO) { transmitter.send(hw, frame) }
                val target = start + slot * (i + 1)
                delay(maxOf(0L, target - System.currentTimeMillis()))
            }
            progress = 1f
            ticker.cancel()
            status = "Scanare completă: ${candidates.size} profiluri IR trimise. Apasă din nou un buton și atinge „TV-ul a răspuns” când reacționează."
            scanJob = null
        }
    }

    fun cancelScan(msg: String) { scanJob?.cancel(); scanJob = null; status = msg }

    fun responded() {
        val now = System.currentTimeMillis()
        // Account for reaction time: pick the code sent at least ~450 ms before the tap.
        val pick = history.lastOrNull { now - it.atMs >= 450 } ?: history.lastOrNull()
        cancelScan("")
        if (pick != null) {
            saved = pick.profile
            prefs.edit().putString("profile", pick.profile.id).apply()
            status = "Salvat: ${pick.profile.name}. Butoanele trimit acum direct. Dacă nu merge, apasă „Caută din nou”."
        }
    }

    fun onKey(key: RemoteKey) {
        val hw = hardware ?: return
        val p = saved
        if (p == null) { startScan(key); return }
        val frame = p.frameFor(key)
        if (frame == null) { status = "${key.label} nu există în profilul ${p.name}"; return }
        maxVolumeIfAudio(hw)
        scope.launch {
            val ok = withContext(Dispatchers.IO) { transmitter.send(hw, frame) }
            status = if (ok) "Trimis ${key.label} → ${p.name} (${(p.keys[key]?.protocol ?: p.protocol).label})" else "Eroare la transmisia IR"
        }
    }

    BackHandler(enabled = scanJob != null) { cancelScan("Scanare anulată.") }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(targetState = stage, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "stage") { s ->
            when (s) {
                Stage.CHECKING -> DetectionScreen(null, usbCount)
                Stage.DETECTED -> DetectionScreen(hardware, usbCount)
                Stage.REMOTE -> hardware?.let { hw ->
                    RemoteScreen(hw, saved?.name, status, ::onKey) {
                        saved = null; prefs.edit().remove("profile").apply()
                        status = "TV uitat. Apasă orice buton pentru o nouă căutare în toate mărcile."
                    }
                } ?: DetectionScreen(null, usbCount)
            }
        }
        if (scanJob != null) {
            val c = current
            ScanOverlay(
                key = scanKey, progress = progress,
                currentName = c?.name ?: "…",
                currentBrands = c?.brands?.distinct()?.joinToString(", ") ?: "",
                protocol = c?.let { (it.keys[scanKey]?.protocol ?: it.protocol).label } ?: "",
                tried = tried, total = IrDatabase.profiles.size,
                onResponded = ::responded, onCancel = { cancelScan("Scanare anulată.") }
            )
        }
    }
}
