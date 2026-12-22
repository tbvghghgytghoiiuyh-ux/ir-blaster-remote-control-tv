# IR BLASTER REMOTE CONTROL TV

Native Android universal TV remote (Kotlin + Jetpack Compose) that sends **real infrared** through a physically connected IR blaster.

## Download the APK
**https://github.com/tbvghghgytghoiiuyh-ux/ir-blaster-remote-control-tv/releases/latest/download/IRBlasterRemoteTV.apk**

Open the link on your Android phone, tap the downloaded file and allow "Install unknown apps" when asked.

## How it works
1. **Real hardware detection** – on start the app checks the hardware every second:
   - built-in IR emitter (Android `ConsumerIrManager.hasIrEmitter()`), or
   - an IR blaster plugged into the 3.5 mm jack / USB-C audio port (Android `AudioManager` output devices).
   Only then it shows **IR BLASTER DETECTED / WAIT YOUR REMOTE...** and opens the remote after 3 seconds.
   Otherwise: **IR BLASTER NOT DETECTED / PLEASE CONNECT YOUR IR BLASTER TO CONTINUE.** and it keeps checking.
2. **No TV selection** – the app never asks you to pick a TV. Press any button and it searches **all brands**
   automatically: for 30 seconds it transmits that button in every IR code profile of the database
   (NEC, NEC-Ext, Samsung32, Sony SIRC 12/15, Philips RC5/RC6, Panasonic Kaseikyo, JVC, Sharp, RCA).
3. When the TV reacts, tap **TV-UL A RĂSPUNS ✓**. The profile is saved permanently and every button then sends directly.
   BACK cancels the scan. "CAUTĂ DIN NOU" forgets the saved TV.

## Buttons
POWER, VOL +/-, MUTE, CH +/-, HOME, MENU, BACK, UP, DOWN, LEFT, RIGHT, OK, SOURCE, SETTINGS, PLAY, PAUSE.

## Brands covered
Sony, Panasonic, Sharp, Toshiba, Hitachi, Mitsubishi, JVC, Sanyo, Aiwa, Akai, Funai, Pioneer, NEC, Fujitsu, Orion,
Samsung, LG, Daewoo, GoldStar, Hyundai, TCL, Hisense, Xiaomi, Skyworth, Haier, Konka, Changhong, Coocaa, KTC,
Philips, Loewe, Grundig, Metz, Thomson, Telefunken, Blaupunkt, Nordmende, Schneider, Finlux, Vestel, Beko, Salora,
RCA, Zenith, Vizio, Westinghouse, Magnavox, Insignia, Roku TV, Amazon, Vu, Walton, AOC – mapped onto 20 IR code families
(`app/src/main/java/com/irblaster/remote/ir/IrDatabase.kt`).

## Limits
- Infrared has no reply channel: the phone cannot "hear" the TV, so you confirm when it reacts.
- USB IR blasters that only work with their maker's own app (proprietary USB protocol) are not supported.
- Audio-jack blasters handle carriers up to 48 kHz (RCA 56 kHz works only with built-in IR).
- Some navigation/playback codes for less common brands may differ between models.

## Build
GitHub Actions (`.github/workflows/build.yml`) builds the APK on every push and publishes it in Releases.
Locally: `gradle assembleDebug` (JDK 17, Android SDK 34).
