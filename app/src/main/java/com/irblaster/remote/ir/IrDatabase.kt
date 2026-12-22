package com.irblaster.remote.ir

enum class RemoteKey(val label: String) {
    POWER("POWER"), VOL_UP("VOL +"), VOL_DOWN("VOL -"), MUTE("MUTE"),
    CH_UP("CH +"), CH_DOWN("CH -"), HOME("HOME"), MENU("MENU"), BACK("BACK"),
    UP("UP"), DOWN("DOWN"), LEFT("LEFT"), RIGHT("RIGHT"), OK("OK"),
    SOURCE("SOURCE"), SETTINGS("SETTINGS"), PLAY("PLAY"), PAUSE("PAUSE")
}

/** One key code. When protocol/address are null the profile defaults are used. */
data class KeyCode(val command: Int, val protocol: Protocol? = null, val address: Int? = null)

data class IrProfile(
    val id: String,
    val name: String,
    val brands: List<String>,
    val protocol: Protocol,
    val address: Int,
    val keys: Map<RemoteKey, KeyCode>
) {
    fun frameFor(key: RemoteKey): IrFrame? {
        val k = keys[key] ?: return null
        return IrEncoder.encode(k.protocol ?: protocol, k.address ?: address, k.command)
    }
}

private fun map(vararg p: Pair<RemoteKey, Int>) = p.associate { it.first to KeyCode(it.second) }

/**
 * Database of IR code sets for TV families. Every brand from the app's brand catalogue is mapped to
 * the code families its sets are known to use. The scanner tries ALL profiles automatically — the
 * user never has to choose a TV.
 */
object IrDatabase {
    val profiles: List<IrProfile> = listOf(
        IrProfile("samsung", "Samsung", listOf("Samsung"), Protocol.SAMSUNG32, 0x7,
            map(RemoteKey.POWER to 0x02, RemoteKey.VOL_UP to 0x07, RemoteKey.VOL_DOWN to 0x0B, RemoteKey.MUTE to 0x0F, RemoteKey.CH_UP to 0x12, RemoteKey.CH_DOWN to 0x10, RemoteKey.HOME to 0x79, RemoteKey.MENU to 0x1A, RemoteKey.BACK to 0x58, RemoteKey.UP to 0x60, RemoteKey.DOWN to 0x61, RemoteKey.LEFT to 0x65, RemoteKey.RIGHT to 0x62, RemoteKey.OK to 0x68, RemoteKey.SOURCE to 0x01, RemoteKey.SETTINGS to 0x4B, RemoteKey.PLAY to 0x47, RemoteKey.PAUSE to 0x4A)),
        IrProfile("lg", "LG / GoldStar / Zenith / Vizio", listOf("LG", "GoldStar", "Zenith", "Vizio", "Hansol"), Protocol.NEC, 0x4,
            map(RemoteKey.POWER to 0x08, RemoteKey.VOL_UP to 0x02, RemoteKey.VOL_DOWN to 0x03, RemoteKey.MUTE to 0x09, RemoteKey.CH_UP to 0x00, RemoteKey.CH_DOWN to 0x01, RemoteKey.HOME to 0x7C, RemoteKey.MENU to 0x43, RemoteKey.BACK to 0x28, RemoteKey.UP to 0x40, RemoteKey.DOWN to 0x41, RemoteKey.LEFT to 0x07, RemoteKey.RIGHT to 0x06, RemoteKey.OK to 0x44, RemoteKey.SOURCE to 0x0B, RemoteKey.SETTINGS to 0x43, RemoteKey.PLAY to 0xB0, RemoteKey.PAUSE to 0xBA)),
        IrProfile("sony", "Sony BRAVIA / WEGA / Trinitron", listOf("Sony"), Protocol.SIRC12, 0x1,
            map(RemoteKey.POWER to 0x15, RemoteKey.VOL_UP to 0x12, RemoteKey.VOL_DOWN to 0x13, RemoteKey.MUTE to 0x14, RemoteKey.CH_UP to 0x10, RemoteKey.CH_DOWN to 0x11, RemoteKey.HOME to 0x60, RemoteKey.MENU to 0x60, RemoteKey.UP to 0x74, RemoteKey.DOWN to 0x75, RemoteKey.LEFT to 0x34, RemoteKey.RIGHT to 0x33, RemoteKey.OK to 0x65, RemoteKey.SOURCE to 0x25) + mapOf(RemoteKey.BACK to KeyCode(0x23, Protocol.SIRC15, 0x97), RemoteKey.SETTINGS to KeyCode(0x36, Protocol.SIRC15, 0x97), RemoteKey.PLAY to KeyCode(0x1A, Protocol.SIRC15, 0x97), RemoteKey.PAUSE to KeyCode(0x19, Protocol.SIRC15, 0x97))),
        IrProfile("philips_rc6", "Philips (RC6)", listOf("Philips", "Ambilight", "The One"), Protocol.RC6, 0x0,
            map(RemoteKey.POWER to 0x0C, RemoteKey.VOL_UP to 0x10, RemoteKey.VOL_DOWN to 0x11, RemoteKey.MUTE to 0x0D, RemoteKey.CH_UP to 0x20, RemoteKey.CH_DOWN to 0x21, RemoteKey.HOME to 0x54, RemoteKey.MENU to 0x40, RemoteKey.BACK to 0x0A, RemoteKey.UP to 0x58, RemoteKey.DOWN to 0x59, RemoteKey.LEFT to 0x5A, RemoteKey.RIGHT to 0x5B, RemoteKey.OK to 0x5C, RemoteKey.SOURCE to 0x38, RemoteKey.SETTINGS to 0x40, RemoteKey.PLAY to 0x2C, RemoteKey.PAUSE to 0x30)),
        IrProfile("rc5_eu", "Philips RC5 / Grundig / Loewe / Metz", listOf("Philips", "Grundig", "Loewe", "Metz", "Finlux", "Salora", "Schneider", "Nordmende", "Blaupunkt", "Telefunken", "Vestel", "Beko", "Bang & Olufsen"), Protocol.RC5, 0x0,
            map(RemoteKey.POWER to 0x0C, RemoteKey.VOL_UP to 0x10, RemoteKey.VOL_DOWN to 0x11, RemoteKey.MUTE to 0x0D, RemoteKey.CH_UP to 0x20, RemoteKey.CH_DOWN to 0x21, RemoteKey.HOME to 0x2E, RemoteKey.MENU to 0x30, RemoteKey.BACK to 0x0A, RemoteKey.UP to 0x50, RemoteKey.DOWN to 0x51, RemoteKey.LEFT to 0x55, RemoteKey.RIGHT to 0x56, RemoteKey.OK to 0x57, RemoteKey.SOURCE to 0x38, RemoteKey.SETTINGS to 0x30, RemoteKey.PLAY to 0x35, RemoteKey.PAUSE to 0x29)),
        IrProfile("panasonic", "Panasonic Viera", listOf("Panasonic"), Protocol.KASEIKYO, 0x20028000,
            map(RemoteKey.POWER to 0x3D, RemoteKey.VOL_UP to 0x20, RemoteKey.VOL_DOWN to 0x21, RemoteKey.MUTE to 0x32, RemoteKey.CH_UP to 0x34, RemoteKey.CH_DOWN to 0x35, RemoteKey.HOME to 0x8C, RemoteKey.MENU to 0x06, RemoteKey.BACK to 0x2B, RemoteKey.UP to 0x4A, RemoteKey.DOWN to 0x4B, RemoteKey.LEFT to 0x4E, RemoteKey.RIGHT to 0x4F, RemoteKey.OK to 0x49, RemoteKey.SOURCE to 0x05, RemoteKey.SETTINGS to 0x06, RemoteKey.PLAY to 0x8A, RemoteKey.PAUSE to 0x89)),
        IrProfile("toshiba", "Toshiba REGZA", listOf("Toshiba", "Hitachi", "Funai", "Orion"), Protocol.NEC, 0x40,
            map(RemoteKey.POWER to 0x12, RemoteKey.VOL_UP to 0x1A, RemoteKey.VOL_DOWN to 0x1E, RemoteKey.MUTE to 0x10, RemoteKey.CH_UP to 0x1B, RemoteKey.CH_DOWN to 0x1F, RemoteKey.HOME to 0x80, RemoteKey.MENU to 0x80, RemoteKey.BACK to 0x40, RemoteKey.UP to 0x19, RemoteKey.DOWN to 0x1D, RemoteKey.LEFT to 0x42, RemoteKey.RIGHT to 0x43, RemoteKey.OK to 0x21, RemoteKey.SOURCE to 0x0F, RemoteKey.SETTINGS to 0x80, RemoteKey.PLAY to 0x15, RemoteKey.PAUSE to 0x14)),
        IrProfile("sharp", "Sharp AQUOS", listOf("Sharp"), Protocol.SHARP, 0x1,
            map(RemoteKey.POWER to 0x16, RemoteKey.VOL_UP to 0x14, RemoteKey.VOL_DOWN to 0x15, RemoteKey.MUTE to 0x17, RemoteKey.CH_UP to 0x11, RemoteKey.CH_DOWN to 0x12, RemoteKey.HOME to 0xC6, RemoteKey.MENU to 0xC6, RemoteKey.BACK to 0xE4, RemoteKey.UP to 0x57, RemoteKey.DOWN to 0x20, RemoteKey.LEFT to 0xD7, RemoteKey.RIGHT to 0xD8, RemoteKey.OK to 0x52, RemoteKey.SOURCE to 0x13, RemoteKey.SETTINGS to 0xC6, RemoteKey.PLAY to 0xA6, RemoteKey.PAUSE to 0xA7)),
        IrProfile("jvc", "JVC", listOf("JVC"), Protocol.JVC, 0x3,
            map(RemoteKey.POWER to 0x17, RemoteKey.VOL_UP to 0x1E, RemoteKey.VOL_DOWN to 0x1F, RemoteKey.MUTE to 0x1C, RemoteKey.CH_UP to 0x19, RemoteKey.CH_DOWN to 0x18, RemoteKey.HOME to 0x7A, RemoteKey.MENU to 0x7A, RemoteKey.BACK to 0x7B, RemoteKey.UP to 0x7C, RemoteKey.DOWN to 0x7D, RemoteKey.LEFT to 0x7E, RemoteKey.RIGHT to 0x7F, RemoteKey.OK to 0x7A, RemoteKey.SOURCE to 0x13, RemoteKey.SETTINGS to 0x7A, RemoteKey.PLAY to 0x6F, RemoteKey.PAUSE to 0x6E)),
        IrProfile("roku", "Roku TV (TCL / Hisense / Insignia / Westinghouse / AOC)", listOf("Roku", "TCL", "Hisense", "Insignia", "Westinghouse", "AOC", "Sharp", "Philips"), Protocol.NEC_EXT, 0xEAC7,
            map(RemoteKey.POWER to 0x17, RemoteKey.VOL_UP to 0x0F, RemoteKey.VOL_DOWN to 0x10, RemoteKey.MUTE to 0x20, RemoteKey.CH_UP to 0x19, RemoteKey.CH_DOWN to 0x33, RemoteKey.HOME to 0x03, RemoteKey.MENU to 0x61, RemoteKey.BACK to 0x66, RemoteKey.UP to 0x19, RemoteKey.DOWN to 0x33, RemoteKey.LEFT to 0x1E, RemoteKey.RIGHT to 0x2D, RemoteKey.OK to 0x2A, RemoteKey.SOURCE to 0x65, RemoteKey.SETTINGS to 0x61, RemoteKey.PLAY to 0x4C, RemoteKey.PAUSE to 0x4C)),
        IrProfile("rca", "RCA / Thomson / TCL (RCA)", listOf("RCA", "Thomson", "TCL", "Magnavox"), Protocol.RCA, 0xF,
            map(RemoteKey.POWER to 0xD5, RemoteKey.VOL_UP to 0xF4, RemoteKey.VOL_DOWN to 0xF5, RemoteKey.MUTE to 0xC0, RemoteKey.CH_UP to 0xF2, RemoteKey.CH_DOWN to 0xF3, RemoteKey.HOME to 0xF7, RemoteKey.MENU to 0xF7, RemoteKey.BACK to 0xF9, RemoteKey.UP to 0x59, RemoteKey.DOWN to 0x58, RemoteKey.LEFT to 0x56, RemoteKey.RIGHT to 0x57, RemoteKey.OK to 0xF4, RemoteKey.SOURCE to 0xA3, RemoteKey.SETTINGS to 0xF7, RemoteKey.PLAY to 0xEA, RemoteKey.PAUSE to 0xE9)),
        IrProfile("hisense", "Hisense / Vidaa", listOf("Hisense", "Toshiba", "Sharp"), Protocol.NEC_EXT, 0xBF00,
            map(RemoteKey.POWER to 0x0D, RemoteKey.VOL_UP to 0x44, RemoteKey.VOL_DOWN to 0x43, RemoteKey.MUTE to 0x0E, RemoteKey.CH_UP to 0x4A, RemoteKey.CH_DOWN to 0x4B, RemoteKey.HOME to 0x7E, RemoteKey.MENU to 0x1A, RemoteKey.BACK to 0x48, RemoteKey.UP to 0x16, RemoteKey.DOWN to 0x17, RemoteKey.LEFT to 0x19, RemoteKey.RIGHT to 0x18, RemoteKey.OK to 0x15, RemoteKey.SOURCE to 0x1F, RemoteKey.SETTINGS to 0x1A, RemoteKey.PLAY to 0x5A, RemoteKey.PAUSE to 0x5B)),
        IrProfile("tcl", "TCL / Thomson (NEC)", listOf("TCL", "Thomson", "FFalcon", "Alcatel"), Protocol.NEC_EXT, 0xFB04,
            map(RemoteKey.POWER to 0x08, RemoteKey.VOL_UP to 0x02, RemoteKey.VOL_DOWN to 0x03, RemoteKey.MUTE to 0x09, RemoteKey.CH_UP to 0x00, RemoteKey.CH_DOWN to 0x01, RemoteKey.HOME to 0x7C, RemoteKey.MENU to 0x43, RemoteKey.BACK to 0x28, RemoteKey.UP to 0x40, RemoteKey.DOWN to 0x41, RemoteKey.LEFT to 0x07, RemoteKey.RIGHT to 0x06, RemoteKey.OK to 0x44, RemoteKey.SOURCE to 0x0B, RemoteKey.SETTINGS to 0x43, RemoteKey.PLAY to 0xB0, RemoteKey.PAUSE to 0xBA)),
        IrProfile("xiaomi", "Xiaomi Mi TV / Redmi", listOf("Xiaomi", "Redmi"), Protocol.NEC, 0x0,
            map(RemoteKey.POWER to 0x0C, RemoteKey.VOL_UP to 0x18, RemoteKey.VOL_DOWN to 0x10, RemoteKey.MUTE to 0x1C, RemoteKey.CH_UP to 0x5A, RemoteKey.CH_DOWN to 0x08, RemoteKey.HOME to 0x0D, RemoteKey.MENU to 0x16, RemoteKey.BACK to 0x19, RemoteKey.UP to 0x46, RemoteKey.DOWN to 0x15, RemoteKey.LEFT to 0x44, RemoteKey.RIGHT to 0x43, RemoteKey.OK to 0x40, RemoteKey.SOURCE to 0x4A, RemoteKey.SETTINGS to 0x16, RemoteKey.PLAY to 0x07, RemoteKey.PAUSE to 0x09)),
        IrProfile("china_a", "Chinese TV A (Haier / Skyworth / Konka / Changhong / Coocaa / KTC)", listOf("Haier", "Skyworth", "Konka", "Changhong", "Coocaa", "KTC", "LeTV", "Huawei", "Walton", "Vu"), Protocol.NEC, 0x1,
            map(RemoteKey.POWER to 0x12, RemoteKey.VOL_UP to 0x1A, RemoteKey.VOL_DOWN to 0x1E, RemoteKey.MUTE to 0x10, RemoteKey.CH_UP to 0x1B, RemoteKey.CH_DOWN to 0x1F, RemoteKey.HOME to 0x0D, RemoteKey.MENU to 0x0C, RemoteKey.BACK to 0x0E, RemoteKey.UP to 0x0B, RemoteKey.DOWN to 0x0E, RemoteKey.LEFT to 0x06, RemoteKey.RIGHT to 0x07, RemoteKey.OK to 0x0F, RemoteKey.SOURCE to 0x11, RemoteKey.SETTINGS to 0x0C, RemoteKey.PLAY to 0x50, RemoteKey.PAUSE to 0x51)),
        IrProfile("china_b", "Chinese TV B (Generic NEC 0x00)", listOf("Haier", "Skyworth", "Konka", "Changhong", "Daewoo", "Akai", "Aiwa", "Sanyo", "Hyundai", "Walton", "Vu", "Amazon", "Metz"), Protocol.NEC, 0x0,
            map(RemoteKey.POWER to 0x45, RemoteKey.VOL_UP to 0x46, RemoteKey.VOL_DOWN to 0x15, RemoteKey.MUTE to 0x47, RemoteKey.CH_UP to 0x09, RemoteKey.CH_DOWN to 0x07, RemoteKey.HOME to 0x40, RemoteKey.MENU to 0x44, RemoteKey.BACK to 0x43, RemoteKey.UP to 0x18, RemoteKey.DOWN to 0x52, RemoteKey.LEFT to 0x08, RemoteKey.RIGHT to 0x5A, RemoteKey.OK to 0x1C, RemoteKey.SOURCE to 0x0D, RemoteKey.SETTINGS to 0x44, RemoteKey.PLAY to 0x16, RemoteKey.PAUSE to 0x19)),
        IrProfile("sanyo", "Sanyo / Funai / Emerson", listOf("Sanyo", "Funai", "Emerson", "Sylvania", "Magnavox"), Protocol.NEC, 0x38,
            map(RemoteKey.POWER to 0x12, RemoteKey.VOL_UP to 0x0E, RemoteKey.VOL_DOWN to 0x0F, RemoteKey.MUTE to 0x18, RemoteKey.CH_UP to 0x0A, RemoteKey.CH_DOWN to 0x0B, RemoteKey.HOME to 0x17, RemoteKey.MENU to 0x17, RemoteKey.BACK to 0x1C, RemoteKey.UP to 0x0A, RemoteKey.DOWN to 0x0B, RemoteKey.LEFT to 0x0F, RemoteKey.RIGHT to 0x0E, RemoteKey.OK to 0x5B, RemoteKey.SOURCE to 0x13, RemoteKey.SETTINGS to 0x17, RemoteKey.PLAY to 0x1E, RemoteKey.PAUSE to 0x1F)),
        IrProfile("mitsubishi", "Mitsubishi / NEC / Pioneer", listOf("Mitsubishi", "NEC", "Pioneer", "Fujitsu", "Eizo"), Protocol.NEC, 0x23,
            map(RemoteKey.POWER to 0x02, RemoteKey.VOL_UP to 0x0E, RemoteKey.VOL_DOWN to 0x0F, RemoteKey.MUTE to 0x0B, RemoteKey.CH_UP to 0x0C, RemoteKey.CH_DOWN to 0x0D, RemoteKey.HOME to 0x14, RemoteKey.MENU to 0x14, RemoteKey.BACK to 0x16, RemoteKey.UP to 0x1C, RemoteKey.DOWN to 0x1D, RemoteKey.LEFT to 0x1E, RemoteKey.RIGHT to 0x1F, RemoteKey.OK to 0x15, RemoteKey.SOURCE to 0x18, RemoteKey.SETTINGS to 0x14, RemoteKey.PLAY to 0x40, RemoteKey.PAUSE to 0x41)),
        IrProfile("daewoo", "Daewoo / Hyundai", listOf("Daewoo", "Hyundai", "Orion"), Protocol.NEC, 0x14,
            map(RemoteKey.POWER to 0x0F, RemoteKey.VOL_UP to 0x13, RemoteKey.VOL_DOWN to 0x17, RemoteKey.MUTE to 0x1A, RemoteKey.CH_UP to 0x12, RemoteKey.CH_DOWN to 0x16, RemoteKey.HOME to 0x1B, RemoteKey.MENU to 0x1B, RemoteKey.BACK to 0x1E, RemoteKey.UP to 0x12, RemoteKey.DOWN to 0x16, RemoteKey.LEFT to 0x17, RemoteKey.RIGHT to 0x13, RemoteKey.OK to 0x1D, RemoteKey.SOURCE to 0x1F, RemoteKey.SETTINGS to 0x1B, RemoteKey.PLAY to 0x0A, RemoteKey.PAUSE to 0x0B))
    )

    fun byId(id: String?): IrProfile? = profiles.firstOrNull { it.id == id }
}
