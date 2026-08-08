# VK — Virtual Keyboard

Turn your Android phone into a keyboard for your Windows PC. No cables, no Bluetooth pairing hassle — just Wi-Fi.

VK is a real Android Input Method (IME), so it works like any other keyboard on your phone. When connected, everything you type also gets sent to your PC and typed into whatever app is focused there.

## Features (V1)

- Full custom Android keyboard: letters, numbers, symbols, shift, backspace, enter, space
- Dark, flat, iOS-style keyboard design with haptic tap feedback
- Connects to your PC over your local Wi-Fi network (same router/network required)
- Windows companion app with live connection status
- Works as a normal keyboard on your phone even when not connected to a PC

## How it works

```
Android IME  --Wi-Fi (TCP)-->  Windows Companion  --SendInput-->  Focused Windows app
```

Your phone sends each keystroke as a small JSON message over your local network. The Windows companion receives it and simulates a real keystroke using Windows' native input APIs — so it works in Notepad, browsers, games, anywhere you can type.

## Requirements

- An Android phone (Android 8.0 / API 26 or newer)
- A Windows PC
- Both devices on the **same Wi-Fi network**

## Installation

### 1. Install VK on your phone

1. Download the latest `VK.apk` from the [Releases page](../../releases)
2. On your phone, open the downloaded file and tap **Install**
   - If blocked, enable "Install unknown apps" for whichever app you used to open it (Settings > Apps > Special access > Install unknown apps)
3. Open VK, tap **Enable VK Keyboard**, turn it on in system settings, then select it when prompted

### 2. Install the Windows Companion

1. Download `VK Companion.exe` from the same [Releases page](../../releases)
2. Double-click it to run — no installation or Python required
   - If Windows SmartScreen warns you, click **More info > Run anyway** (this is normal for any unsigned app)

### 3. Connect

1. Note the IP address shown in the VK Companion window (e.g. `192.168.1.42`)
2. On your phone, open VK, type that IP into the **Connect to PC** field, tap **Connect**
3. Both sides should show green **Connected**
4. Open Notepad (or any app) on your PC, tap a text field on your phone, and start typing

## Building from source

### Android
1. Open the project root in Android Studio
2. Let Gradle sync
3. Run on a device (Run ▶) for a debug build, or **Build > Generate Signed App Bundle / APK** for a signed release build

### Windows Companion
```
cd windows
pip install -r requirements.txt
python vk_companion.py
```

To build a standalone `.exe`:
```
python -m PyInstaller --onefile --windowed --name "VK Companion" vk_companion.py
```
The output appears in `windows/dist/`.

## Troubleshooting

- **Can't connect**: make sure both devices are on the same Wi-Fi network (not one on mobile data, not different networks/guest Wi-Fi)
- **Connected but nothing types**: click into the target window (e.g. Notepad) so it's actually focused before typing on your phone
- **"Connected" but stopped working**: the connection can go stale if the PC side restarts — reconnect from the phone
- **Windows Defender flags the .exe**: this is a known false positive with PyInstaller-built executables (self-extracting apps look similar to malware packers to antivirus heuristics). The source code is fully visible in this repo if you want to verify it yourself.

## Roadmap

**V2**: USB-C connection option, mouse/touchpad mode, media controls, more symbols/layouts, multi-language support

**V3**: True Bluetooth HID mode, customizable layouts, macros, gaming controls, broader tablet support

## License

MIT — see [LICENSE](LICENSE)
