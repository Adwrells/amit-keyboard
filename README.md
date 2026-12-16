# Amit Keyboard

An offline Android keyboard for English and Romanized Nepali. Type `namaste` on a familiar QWERTY layout to compose **नमस्ते**, or tap the original spelling to keep it in Latin letters.

## Screenshots

| Light · expanded suggestions | Dark | AMOLED |
| --- | --- | --- |
| ![Light keyboard showing घर and alternatives for ghar](screenshots/light.png) | ![Dark keyboard with Romanized Nepali on Space](screenshots/dark.png) | ![AMOLED keyboard with a black background](screenshots/amoled.png) |

<details>
<summary>See the three-step setup and practice field</summary>

<img src="screenshots/setup.png" alt="Amit Keyboard setup at step three with a practice field and typing tips" width="300">

</details>

Captured on the Android emulator. The keyboard images are cropped to show the keys.

## Typing

| Action | Result |
| --- | --- |
| Tap Space | Accept the current reading and insert a space |
| Hold Space and release | Switch between English and Romanized Nepali |
| Hold Space and drag left or right | Move the cursor |
| Hold Backspace | Keep deleting until you lift your finger |
| Tap the suggestion arrow | See more readings when available |
| Tap the theme icon | Choose Light, Dark or AMOLED |

In Romanized Nepali, try `ghar` → **घर**, `aae` → **आए** or `00125` → **००१२५**. You can change a suggestion after pressing Space until you start the next word.

## Performance

> [!WARNING]
> These emulator results measure a short, repeated editing sequence. They do not measure Nepali spelling accuracy, sustained fast typing or Galaxy S23 performance. Occasional pauses are possible. The slowest English letter took 131 ms even though the median was 64 ms.

**Android emulator · API 37 · x86-64 · two virtual cores.** All 240 measured inputs produced the expected text. Each row covers 60 actions across three warm runs. Galaxy S23 timing and memory measurements are pending.

| Action | Median | 95th percentile | Slowest |
| --- | ---: | ---: | ---: |
| English letter | 64.15 ms | 82.30 ms | 131.32 ms |
| Nepali letter | 62.65 ms | 74.87 ms | 96.92 ms |
| English Backspace | 27.50 ms | 36.07 ms | 49.58 ms |
| Nepali Backspace | 27.96 ms | 36.24 ms | 39.48 ms |

The test repeated `k`, `a`, Backspace, Backspace at a target interval of 180 ms. Timing starts at simulated touch-down and ends when the editor draws the expected text. Letters register on release, so their times include a 35 ms simulated press. Backspace registers immediately on touch-down. Display presentation time is excluded.

The median describes a typical tap. The 95th percentile shows how long 95% of measured actions took or less. A longer finger press, emulator scheduling, keyboard updates and the receiving app's drawing work can all affect the delay. This test cannot tell which caused a particular pause.

- **Setup screen** opened in 3,222 ms on the first observed cold launch after updating. Three further cold launches took 956, 568 and 427 ms. First keyboard opening was not measured.
- **Memory** was 27.75 MiB proportional set size in one process snapshot three seconds after opening the test editor. Peak usage is unknown.
- **Signed test APK** was 28.75 KiB. Screenshots are stored outside the app resources.

## Build on Windows

Use PowerShell 7, JDK 17 and the Android SDK. The tested toolchain uses SDK Platform 37.0 and Build-Tools 36.0.0. Set `JAVA_HOME` or put the JDK on your path. Set `ANDROID_HOME` if your SDK is outside the standard Android Studio location.

```powershell
./tests/check.ps1
./build.ps1
```

The checks run synthetic typing, editing and stress cases and verify Android registration. They need only the JDK and PowerShell. The build reruns them, compiles the Java sources and resources, and produces an aligned **unsigned** APK at `out/Amit-unsigned.apk`. No Gradle or third-party runtime libraries are required.

## Try it on Android

Sign the APK with your own test key using [Android's signing tools](https://developer.android.com/tools/apksigner). Install it on a test device or emulator, then open **Amit Keyboard** from the app drawer. The setup screen guides you through enabling it, choosing it as your input method and trying the practice field.

## Privacy and limitations

The keyboard requests no network permission. It processes text on the device and stores language and theme preferences. Password fields bypass predictions. The small built-in vocabulary supports phonetic readings, prefix suggestions and simple typo matching. Some words and ambiguous spellings will need manual selection.

This is a development build. It targets Android API 35 with a minimum of API 26. Emulator checks do not establish compatibility or performance on every phone.

### What happens with unfamiliar words?

The [engine](src/Engine.java) includes 102 Roman spellings in its `WORDS` table. Some are variants of the same word. For unknown input it combines sounds into Devanagari and offers nearby spellings when available. The first slot keeps the exact Latin input. Predictions are approximate and Space accepts the current reading.

For example, `kshitij` currently produces क्शितिज instead of क्षितिज, and `jigyasa` produces जिग्यासा instead of जिज्ञासा. Conjuncts, vowel length and context need more work. A future accuracy test should use independently reviewed words that were held out during development.

## Feedback

Help improve Amit Keyboard by [opening an issue](https://github.com/Adwrells/amit-keyboard/issues). For a spelling suggestion, share a made-up Romanized example and the Nepali word you expected. For a bug, include your phone model, Android version and steps to reproduce it. Please leave out private messages, passwords and personal details.
