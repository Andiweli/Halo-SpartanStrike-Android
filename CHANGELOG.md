# Changelog

## 1.0.1

- OUYA: game files on a USB drive are now in `Android/data/com.ast.halospartanstrike/files`, the same folder as on the device. Before, they were in `HaloSpartanStrike`.
- Game files from version 1.0 are moved there at the first start. This takes a moment only, the IPA is not needed again. Saves are not touched.
- OUYA: game files and saves are found on both the internal storage and the USB drive. The system can change which of the two is the app's own folder, and a save on the other one would not have been found.

## 1.0

First version of Halo: Spartan Strike for Android and OUYA.

- Runs the original iOS game (version 1.1.1) on Android 4.1 and newer. The device must support 32-bit apps, because the iOS version contains 32-bit code only.
- First start: choose your own IPA file. The game files are read from it and converted for the device (about 900 MB). No game files are included in the app.
- When the device is short of space, the game files go to a USB drive (OUYA) or memory card; saves stay on the device.
- Full controller support in menus and missions, touch controls as on the iPhone. The game follows the input you use, without asking at every start.
- All films, music, voices and languages of the original.
- No Microsoft account: no sign-in, no Xbox Live hints in the main menu.
- Picture in 720p, up to 1080p on devices with plenty of power.
- OUYA: button pictures O, U, Y, A in menus and tutorial.
- B (A on the OUYA) in the main menu closes the game.
