package com.irblaster.remote.ir

/** Brands and series the scanner covers (from Japan, Korea, China, Europe, USA and other countries). */
object BrandCatalog {
    val series: Map<String, String> = linkedMapOf(
        "Sony" to "BRAVIA 9, 8, 7, A95, A90, A80, X95, X90, X85, X80, W, V, WEGA, Trinitron",
        "Panasonic" to "Z95, Z90, Z85, MZ2000, LZ2000, JZ2000, HZ2000, GZ2000, VT, ST, Viera",
        "Sharp" to "AQUOS, AQUOS XLED, Quattron, LC, LE, GA",
        "Toshiba" to "REGZA, Z, X, M, C, L, WL, XV, RV",
        "Hitachi" to "Wooo, UltraVision, LCD, Plasma, C, L",
        "Mitsubishi" to "Diamond, Diamond Vision, WD, LT, CRT",
        "JVC" to "", "Sanyo" to "", "Aiwa" to "", "Akai" to "", "Funai" to "", "Pioneer" to "",
        "NEC" to "", "Fujitsu" to "", "Orion" to "", "Eizo" to "",
        "Samsung" to "S95, S90, QN, Q, TU, AU, KS, KU, H, F, D",
        "LG" to "G, C, B, A, Z, M, CX, GX, OLED, QNED, NanoCell",
        "Daewoo" to "DTQ, DLP, LCD, CRT",
        "GoldStar" to "GCT, CNR, CRT, Color TV",
        "Hyundai" to "", "Hansol" to "",
        "TCL" to "X, C, QM, Q, P, S",
        "Hisense" to "UX, U9, U8, U7, U6, A",
        "Xiaomi" to "TV Max, S, A, Q, Master",
        "Skyworth" to "S, Q, G, OLED, Wallpaper",
        "Haier" to "", "Konka" to "QLED, OLED, LED", "Changhong" to "", "Huawei" to "", "Coocaa" to "",
        "LeTV" to "", "KTC" to "", "FFalcon" to "",
        "Philips" to "OLED, PML, PUS, The One, Ambilight",
        "Loewe" to "Stellar, Bild, We. SEE, Iconic",
        "Grundig" to "Vision, OLED, Fire TV, GUB",
        "Metz" to "Classic, Blue, OLED",
        "Thomson" to "", "Telefunken" to "", "Blaupunkt" to "", "Nordmende" to "", "Schneider" to "",
        "Bang & Olufsen" to "", "Finlux" to "", "Vestel" to "", "Beko" to "", "Salora" to "",
        "RCA" to "CT, XL, ColorTrak, CRT",
        "Zenith" to "Chromacolor, System 3, CRT",
        "Vizio" to "OLED, P, M, V",
        "Westinghouse" to "WD, WR, Roku TV",
        "Magnavox" to "Odyssey, CRT, LCD",
        "Insignia" to "Fire TV, F series",
        "Roku" to "Pro, Plus, Select",
        "Amazon" to "Omni, Omni QLED, 4-Series",
        "Vu" to "GloLED, Masterpiece, Premium",
        "Walton" to "Smart, LED, Android TV",
        "AOC" to "Roku, Google TV, LED"
    )
    val brandCount get() = series.size
}
