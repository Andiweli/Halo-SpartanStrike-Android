# Halo: Spartan Strike for Android and OUYA

Unofficial Android launcher for the iOS version of **Halo: Spartan Strike**. It loads the original game code from
**your own IPA file** and replaces the Apple system functions with Android ones. The game is not emulated and not rebuilt.

[![Release](https://img.shields.io/github/v/release/Andiweli/Halo-SpartanStrike-Android?label=release)](https://github.com/Andiweli/Halo-SpartanStrike-Android/releases/latest)
![OS](https://img.shields.io/badge/Android-4.1%2B-green)
![Architecture](https://img.shields.io/badge/architecture-32bit-orange)
![Controls](https://img.shields.io/badge/Controls-Gamepad%20%2F%20Touch-blueviolet)
![AI](https://img.shields.io/badge/AI-assisted%20coding-6e7781)

[![Join The Lair on Discord](https://img.shields.io/badge/Discord-The%20Lair-5865F2?logo=discord&logoColor=white)](https://discord.gg/AB3WVBqD5G)

**[Download the latest version](https://github.com/Andiweli/Halo-SpartanStrike-Android/releases/latest)** (APK for Android and OUYA)

Looking for the first game? See [Halo: Spartan Assault for Android and OUYA](https://github.com/Andiweli/Halo-SpartanAssault-Android).

> [!IMPORTANT]
> **You need your own copy of the game.** Nothing here contains game files, and this project does not offer, link to or
> help to find them. Please don't share the files the app makes from your copy.

> [!NOTE]
> **32-bit only.** The iOS version of this game contains 32-bit code only, so the app runs only on devices that still
> support 32-bit apps. Many newer phones don't.

## Features

- Runs the original iOS game code
- Made for Android 4.1 and newer, including the **OUYA**
- One-time import of the game files from your IPA, with the textures converted for the device
- If the device is short of space, the game files go to a USB drive or memory card; the saves stay on the device
- Controller support in the menus and in the game, with the game's own button symbols; on the OUYA they show **O, U, Y, A**
- The game's own touch controls; it switches to whatever you used last, touch or controller
- 720p picture, up to 1080p on Android 9 and newer with about 4 GB of memory or more
- Films with subtitles, which can be skipped
- Starts straight into the main menu, without a Microsoft account or sign-in

## Where it stands

As of version 1.0, tested with the builds right before the release:

| Part | State |
|---|---|
| Menus, sound, films | Work on the Retroid Pocket Flip 2 and the OUYA |
| Import of the IPA | Works on the Retroid Pocket Flip 2 (two minutes) and the OUYA (seven minutes, to a USB drive) |
| Missions | All 30 start and run on both devices; none of them has been checked systematically to the end |
| Tutorial | Starts and shows the right buttons on both devices, not played to the end |
| Controller | Menus, moving, aiming and shooting work |
| Touch | Works in the menus; moving and aiming work, two fingers at the same time are not tested |
| Achievements and leaderboards | Not available, they need an online account |

### Speed

| Device | Resolution | Main menu | Missions |
|---|---|---|---|
| OUYA (Android 4.1.2, Tegra 3) | 720p | About 55 FPS | 31 FPS on average; slowest C-1 and A-4 with about 26, fastest D-5 with about 40 |
| Retroid Pocket Flip 2 (Android 13) | 720p and 1080p | 60 FPS | 60 FPS |

Measured in the first 20 seconds or so of each mission. Other devices have not been tested yet.

## Requirements

- An ARM device with Android 4.1 or newer that can run 32-bit apps, and OpenGL ES 2.0
- About 900 MB of free space for the imported game files, on the device or on a USB drive or memory card, plus room for
  the IPA itself during the import
- A game controller or a touchscreen
- Your own IPA file of Halo: Spartan Strike, **iOS version 1.1.1**

Other versions of the game don't work. An IPA that is encrypted by the App Store can't be used either; the app checks both
and tells you.

## First start

1. **Copy your IPA file to the device**, for example to the `Download` folder. On the OUYA, a USB drive is best.
2. **Install the APK** from the [latest release](https://github.com/Andiweli/Halo-SpartanStrike-Android/releases/latest).
3. **Start the app.** It looks for the file by itself. If it is not listed, pick it with *Choose a file …*
   (Android 4.4 and newer).
4. **Wait for the import.** It takes about two minutes on a fast device and longer on older ones. After that the game starts.

The import happens only once. The IPA is not needed afterwards and can be removed from the device.

The game files are in the folder `Android/data/com.ast.halospartanstrike/files`, on the device or, if it is short of space, on
a USB drive or memory card. That drive or card has to be connected whenever you play. The saves are in
`Documents` in the same folder, on an OUYA normally on the device even if the game files are on a USB drive. Uninstalling the
app can delete this folder including the saves, so copy `Documents` first if you want to keep them.

## Controls

| Button | OUYA | In the menus |
|---|---|---|
| D-pad | D-pad | Move |
| A | O | Select |
| B | A | Back; in the main menu: quit the game |
| L1, R1 | L1, R1 | Previous, next |

Start pauses a mission, on the OUYA it is the button in the middle. The other buttons for the missions are shown in the
game itself, in its settings under the controls.

## Building

You need the Android SDK (platform 36), NDK 23.2.8568313, CMake 3.22.1 and JDK 17 or newer. This NDK is the last one that
supports Android 4.1.

```
./gradlew assembleDebug
```

The result is `app/build/outputs/apk/debug/app-debug.apk`. It contains no game files.

## Legal

This is a non-commercial fan project. It is not affiliated with, endorsed by or sponsored by Microsoft, Xbox Game Studios,
Halo Studios (formerly 343 Industries) or Vanguard Games.

Halo, Halo: Spartan Strike and Xbox are trademarks of Microsoft. The game, its code, art, music, sound and films belong to
their owners. All other trademarks belong to their owners as well. They are named here only to say which game and which
devices this project is about.

## License

The project's own source code: [MIT](LICENSE).

The license does not cover the game, its files, its trademarks or pictures that show Halo artwork, such as the app icons.
