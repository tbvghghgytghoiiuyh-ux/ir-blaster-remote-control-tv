package com.irblaster.remote.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import android.hardware.usb.UsbManager
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

/** Physical IR hardware that was actually found on the phone. */
sealed class IrHardware(val title: String, val detail: String) {
    class BuiltIn(val manager: ConsumerIrManager, ranges: String) :
        IrHardware("IR integrat (ConsumerIR)", "Emițător infraroșu al telefonului • $ranges")
    class AudioJack(val device: AudioDeviceInfo) :
        IrHardware("IR Blaster pe mufa audio / USB-C", "Conectat: ${device.productName} (tip ${typeName(device.type)})")

    companion object {
        fun typeName(t: Int) = when (t) {
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "jack 3.5mm"
            AudioDeviceInfo.TYPE_WIRED_HEADSET -> "jack 3.5mm"
            AudioDeviceInfo.TYPE_USB_HEADSET -> "USB-C"
            AudioDeviceInfo.TYPE_USB_DEVICE -> "USB-C"
            AudioDeviceInfo.TYPE_USB_ACCESSORY -> "USB"
            else -> t.toString()
        }
    }
}

object IrHardwareDetector {
    private val audioTypes = setOf(
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_ACCESSORY
    )

    /** Checks the real hardware. Returns null when no IR transmitter is physically present. */
    fun detect(context: Context): IrHardware? {
        val ir = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        if (ir != null && ir.hasIrEmitter()) {
            val ranges = try {
                ir.carrierFrequencies?.joinToString { "${it.minFrequency / 1000}-${it.maxFrequency / 1000} kHz" } ?: ""
            } catch (_: Exception) { "" }
            return IrHardware.BuiltIn(ir, ranges)
        }
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val dev = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull { it.type in audioTypes }
        if (dev != null) return IrHardware.AudioJack(dev)
        return null
    }

    fun usbDevices(context: Context): Int =
        (context.getSystemService(Context.USB_SERVICE) as? UsbManager)?.deviceList?.size ?: 0
}

/** Sends IR frames through the detected hardware. */
class IrTransmitter(private val context: Context) {

    fun send(hw: IrHardware, frame: IrFrame): Boolean = try {
        when (hw) {
            is IrHardware.BuiltIn -> { hw.manager.transmit(frame.carrierHz, trimTo2s(frame.pattern)); true }
            is IrHardware.AudioJack -> { sendAudio(hw.device, frame); true }
        }
    } catch (e: Exception) { false }

    private fun trimTo2s(p: IntArray): IntArray {
        var total = 0L; val out = ArrayList<Int>()
        for (v in p) { if (total + v > 1_900_000) break; out.add(v); total += v }
        if (out.size % 2 == 1) out.add(1000)
        return out.toIntArray()
    }

    /**
     * Audio-jack / USB-C IR blasters contain two IR LEDs wired anti-parallel between the left and right
     * channels. Driving L and R with opposite-phase sine waves at half the carrier frequency makes the LEDs
     * flash at the full carrier frequency (e.g. 19 kHz -> 38 kHz).
     */
    private fun sendAudio(device: AudioDeviceInfo, frame: IrFrame) {
        val rate = 48000
        val half = frame.carrierHz / 2.0
        val totalUs = frame.pattern.sumOf { it.toLong() }
        val samples = (totalUs * rate / 1_000_000L).toInt() + 64
        val buf = ShortArray(samples * 2)
        var idx = 0
        var t = 0L
        for ((i, dur) in frame.pattern.withIndex()) {
            val n = (dur.toLong() * rate / 1_000_000L).toInt()
            for (s in 0 until n) {
                if (idx >= samples) break
                val v = if (i % 2 == 0) (sin(2 * PI * half * t / rate) * Short.MAX_VALUE).toInt().toShort() else 0
                buf[idx * 2] = v
                buf[idx * 2 + 1] = (-v).toShort()
                idx++; t++
            }
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_UNKNOWN).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build())
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(buf.size * 2)
            .build()
        track.preferredDevice = device
        track.write(buf, 0, buf.size)
        track.setVolume(AudioTrack.getMaxVolume())
        track.play()
        Thread.sleep(totalUs / 1000 + 30)
        track.release()
    }
}
