# <img src="docs/logo.png" width="44" height="44" align="absmiddle" alt=""> Bulbul

Control your Android phone by voice. Ask Bulbul to open an app, scroll a page or point out a button, and a winged crystal cursor shows exactly where it is working.

Bulbul is a personal fork of [Joyride](https://github.com/fundotinc/joyride) by fun.inc, developed by VK. It is not affiliated with OpenAI.

Bulbul requires access to OpenAI’s Skydive, which is currently available to **ChatGPT Pro** users in supported regions outside the EU, Switzerland and the UK. See the [OpenAI announcement](https://openai.com/index/meet-skydive/) for full eligibility criteria.

You’ll also need an ARM64 phone running **Android 13 or later**.

## What’s different from Joyride

- The winged crystal cursor is the new logo, launcher icon, widget and on-screen pointer.
- The theme is purple and green, with a purple-to-green launcher gradient.
- Bulbul pauses and shows **Bulbul Paused** in banking, UPI, wallet and password apps, and keeps OTP, PIN and password boxes private.
- A **Stop Bulbul** button stays on screen during every session.
- A Tamil greeting is spoken when a session connects.

## How to use

1. Install the APK built by the **Build Bulbul debug APK** workflow (Actions tab, `bulbul-debug-apk` artifact).
2. Sign in with ChatGPT.
3. Tap **Enable app access**, then turn on **Bulbul Controls** in Android’s Accessibility settings. If Android blocks it, open App info, tap ⋮ and choose **Allow restricted settings**.
4. Tap **Start**.

On Samsung Galaxy, go to **Accessibility → Installed apps → Bulbul Controls** and turn on the top switch.

To launch from Quick Settings, open the **•••** menu, choose **Add to Quick Settings**, and confirm. To add a home screen widget, choose **Add Widget to Home**.

During a session, Bulbul shares your screen and microphone audio with OpenAI. Tap **Stop Bulbul** to end sharing. Sessions end automatically after 10 minutes.

## Develop

Use JDK 21, Android SDK 37, Build Tools 37.0.0 or 36.0.0, and Node 24+. Set `JAVA_HOME` and `ANDROID_HOME`.

For a debug build, run `./gradlew assembleDebug` and install `app/build/outputs/apk/debug/app-debug.apk`.
Look for **Joyride Dev** and **Joyride Controls (Dev)** when testing alongside the release app (the debug app id suffix is unchanged).

```sh
./gradlew testDebugUnitTest lintRelease
node --test tests/*.test.mjs
./gradlew connectedDebugAndroidTest  # Set ANDROID_SERIAL first
```

The [device benchmark](docs/benchmark.md) runs locally without a ChatGPT account.

## Release

Bump `versionCode` and `versionName` in `app/build.gradle.kts`. Point `SKYDROID_KEY_DIR` (default `~/.local/share/skydroid`) at the original `release.p12` (alias `skydroid`) and its one-line `password` file.

Run `./scripts/release.sh` to test, sign, and verify. Attach `joyride.apk` and `joyride.apk.sha256` from `app/build/outputs/apk/release/` to a private GitHub Release.

---

[MIT License](LICENSE). Made by [fun.inc](https://fun.inc/). Not affiliated with OpenAI.
