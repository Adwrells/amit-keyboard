# Amit Keyboard

An offline Android keyboard for English and Romanized Nepali. Type `namaste` on a familiar QWERTY layout to compose **नमस्ते**, or tap the original spelling to keep it in Latin letters.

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
