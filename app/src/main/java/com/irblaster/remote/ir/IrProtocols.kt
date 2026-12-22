package com.irblaster.remote.ir

/** A ready-to-send infrared frame: carrier frequency (Hz) + alternating mark/space durations (µs). */
data class IrFrame(val carrierHz: Int, val pattern: IntArray)

enum class Protocol(val label: String) {
    NEC("NEC"), NEC_EXT("NEC Extended"), SAMSUNG32("Samsung32"),
    SIRC12("Sony SIRC-12"), SIRC15("Sony SIRC-15"), SIRC20("Sony SIRC-20"),
    RC5("Philips RC5"), RC6("Philips RC6"), KASEIKYO("Panasonic Kaseikyo"),
    JVC("JVC"), SHARP("Sharp"), RCA("RCA")
}

/** Real IR protocol encoders producing timing patterns accepted by Android ConsumerIrManager. */
object IrEncoder {

    fun encode(protocol: Protocol, address: Int, command: Int): IrFrame = when (protocol) {
        Protocol.NEC -> nec(address and 0xFF, (address.inv()) and 0xFF, command)
        Protocol.NEC_EXT -> nec(address and 0xFF, (address shr 8) and 0xFF, command)
        Protocol.SAMSUNG32 -> samsung(address, command)
        Protocol.SIRC12 -> sirc(command, address, 5)
        Protocol.SIRC15 -> sirc(command, address, 8)
        Protocol.SIRC20 -> sirc(command, address, 13)
        Protocol.RC5 -> rc5(address, command)
        Protocol.RC6 -> rc6(address, command)
        Protocol.KASEIKYO -> kaseikyo(address, command)
        Protocol.JVC -> jvc(address, command)
        Protocol.SHARP -> sharp(address, command)
        Protocol.RCA -> rca(address, command)
    }

    private class Builder {
        val list = ArrayList<Int>()
        fun mark(us: Int) { if (list.size % 2 == 0) list.add(us) else list[list.size - 1] += us }
        fun space(us: Int) {
            if (list.isEmpty()) return
            if (list.size % 2 == 1) list.add(us) else list[list.size - 1] += us
        }
        fun build(): IntArray { if (list.size % 2 == 1) list.add(1000); return list.toIntArray() }
    }

    private fun lsbBits(b: Builder, value: Long, bits: Int, mark: Int, one: Int, zero: Int) {
        for (i in 0 until bits) { b.mark(mark); b.space(if ((value shr i) and 1L == 1L) one else zero) }
    }

    private fun nec(a0: Int, a1: Int, cmd: Int): IrFrame {
        val b = Builder()
        b.mark(9000); b.space(4500)
        val v = (a0.toLong()) or (a1.toLong() shl 8) or ((cmd and 0xFF).toLong() shl 16) or (((cmd.inv()) and 0xFF).toLong() shl 24)
        lsbBits(b, v, 32, 560, 1690, 560)
        b.mark(560); b.space(40000)
        return IrFrame(38000, b.build())
    }

    private fun samsung(addr: Int, cmd: Int): IrFrame {
        val b = Builder()
        b.mark(4500); b.space(4500)
        val a = addr and 0xFF
        val v = a.toLong() or (a.toLong() shl 8) or ((cmd and 0xFF).toLong() shl 16) or (((cmd.inv()) and 0xFF).toLong() shl 24)
        lsbBits(b, v, 32, 560, 1690, 560)
        b.mark(560); b.space(46000)
        return IrFrame(38000, b.build())
    }

    /** Sony SIRC: 7 command bits + 5/8/13 address bits, sent 3 times. */
    private fun sirc(cmd: Int, addr: Int, addrBits: Int): IrFrame {
        val b = Builder()
        val v = (cmd and 0x7F).toLong() or ((addr.toLong() and ((1L shl addrBits) - 1)) shl 7)
        val bits = 7 + addrBits
        repeat(3) {
            var dur = 2400 + 600
            b.mark(2400); b.space(600)
            for (i in 0 until bits) {
                val one = (v shr i) and 1L == 1L
                b.mark(if (one) 1200 else 600); b.space(600)
                dur += (if (one) 1200 else 600) + 600
            }
            b.space(maxOf(45000 - dur, 10000))
        }
        return IrFrame(40000, b.build())
    }

    private var rc5Toggle = 0
    private fun rc5(addr: Int, cmd: Int): IrFrame {
        rc5Toggle = rc5Toggle xor 1
        val b = Builder()
        val field = if (cmd < 64) 1 else 0
        // start(1) field(1) toggle(1) addr(5) cmd(6)
        val bits = ArrayList<Int>()
        bits.add(1); bits.add(field); bits.add(rc5Toggle)
        for (i in 4 downTo 0) bits.add((addr shr i) and 1)
        for (i in 5 downTo 0) bits.add((cmd shr i) and 1)
        val t = 889
        for (bit in bits) { if (bit == 1) { b.space(t); b.mark(t) } else { b.mark(t); b.space(t) } }
        b.space(90000)
        return IrFrame(36000, b.build())
    }

    private var rc6Toggle = 0
    private fun rc6(addr: Int, cmd: Int): IrFrame {
        rc6Toggle = rc6Toggle xor 1
        val b = Builder()
        val t = 444
        b.mark(6 * t); b.space(2 * t)
        // start bit 1
        b.mark(t); b.space(t)
        // mode 000
        repeat(3) { b.space(t); b.mark(t) }
        // trailer bit (double length) = toggle
        if (rc6Toggle == 1) { b.mark(2 * t); b.space(2 * t) } else { b.space(2 * t); b.mark(2 * t) }
        val v = ((addr and 0xFF) shl 8) or (cmd and 0xFF)
        for (i in 15 downTo 0) { if ((v shr i) and 1 == 1) { b.mark(t); b.space(t) } else { b.space(t); b.mark(t) } }
        b.space(90000)
        return IrFrame(36000, b.build())
    }

    /** Panasonic/Kaseikyo 48-bit. address = (vendor 16 bit << 16) | (device 8 << 8) | subdevice 8 */
    private fun kaseikyo(address: Int, cmd: Int): IrFrame {
        val vendor = (address ushr 16) and 0xFFFF
        val device = (address shr 8) and 0xFF
        val sub = address and 0xFF
        val v0 = vendor and 0xFF; val v1 = (vendor shr 8) and 0xFF
        val vParity = (v0 xor v1).let { (it xor (it shr 4)) and 0x0F }
        val b2 = (device xor vParity) and 0xFF
        val c = cmd and 0xFF
        val chk = b2 xor sub xor c
        val b = Builder()
        b.mark(3456); b.space(1728)
        for (x in intArrayOf(v0, v1, b2, sub, c, chk)) lsbBits(b, x.toLong(), 8, 432, 1296, 432)
        b.mark(432); b.space(74000)
        return IrFrame(37000, b.build())
    }

    private fun jvc(addr: Int, cmd: Int): IrFrame {
        val b = Builder()
        b.mark(8400); b.space(4200)
        val v = (addr and 0xFF).toLong() or ((cmd and 0xFF).toLong() shl 8)
        lsbBits(b, v, 16, 525, 1575, 525)
        b.mark(525); b.space(46000)
        return IrFrame(38000, b.build())
    }

    /** Sharp: 5 addr + 8 cmd + expansion 1 + check 0, then inverted frame. */
    private fun sharp(addr: Int, cmd: Int): IrFrame {
        val b = Builder()
        fun frame(c: Int, exp: Int, chk: Int) {
            val v = (addr and 0x1F).toLong() or ((c and 0xFF).toLong() shl 5) or (exp.toLong() shl 13) or (chk.toLong() shl 14)
            lsbBits(b, v, 15, 320, 1680, 680)
            b.mark(320); b.space(40000)
        }
        frame(cmd, 1, 0)
        frame(cmd.inv() and 0xFF, 0, 1)
        return IrFrame(38000, b.build())
    }

    /** RCA: 4 addr + 8 cmd, then inverted, MSB first, 56 kHz. */
    private fun rca(addr: Int, cmd: Int): IrFrame {
        val b = Builder()
        b.mark(4000); b.space(4000)
        val v = ((addr and 0xF) shl 8) or (cmd and 0xFF)
        val inv = v.inv() and 0xFFF
        val all = (v.toLong() shl 12) or inv.toLong()
        for (i in 23 downTo 0) { b.mark(500); b.space(if ((all shr i) and 1L == 1L) 2000 else 1000) }
        b.mark(500); b.space(16000)
        return IrFrame(56000, b.build())
    }
}
