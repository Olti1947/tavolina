# apps/device

Expo (React Native, TypeScript) app for Android: **one app, two layouts**.

| Folder | Purpose |
|---|---|
| `src/offline/` | `expo-sqlite` local store, sync outbox and sync worker. Every device keeps working with no internet. |
| `src/printing/` | ESC/POS builder and `PrinterDriver`s (Virtual, TCP 9100, Bluetooth), print queue and retry. |
| `src/fiscal/` | TypeScript mirror of `FiscalProvider`. It runs on the counter, which is the venue's fiscal hub; phones ask the hub for receipts. |
| `src/features/` | Feature screens and logic (orders, payments, shifts, ...), shared by both layouts. |
| `src/layouts/tablet/` | Counter POS layout (landscape, 10" tablet up to a 15" POS screen). |
| `src/layouts/phone/` | Waiter handheld layout (6" one-handed). |

Both layouts share the offline engine, printing and fiscal code, so those rules are written once.
The counter layout also runs on the venue's Windows touch-screen PC, inside an Electron shell
(`apps/desktop`, from M2) that loads this app's web build; the counter is the venue's fiscal hub
(see `docs/decisions.md`).

The app runs as an Expo **development build**, not in Expo Go, because TCP printing needs a native
module. The build is the native shell only: your TypeScript is served live by Metro, so you rebuild
only when native code changes.

## Run and test

```sh
npm run android -w @tavolina/device   # build the native app, install it and start Metro
npm start -w @tavolina/device         # Metro only, for an app that is already installed
npm test -w @tavolina/device          # Jest (jest-expo + Testing Library)
```

- **`npm run android`** (`expo run:android`) generates `android/` on the first run and reuses it
  afterwards. `android/` is generated and ignored by git, so native settings belong in `app.json`.
  Run it the first time, after adding or removing a native library, and after changing native
  settings in `app.json`. The first build takes about 10 minutes; later ones a minute or two.
  Add `-- --device` to choose between a connected phone and a running emulator.
- **`npm start`** is all you need the rest of the time. Open the installed app, or press `a` in
  Metro.
- To put an existing build on another device without rebuilding:
  `adb -s <device> install android/app/build/outputs/apk/debug/app-debug.apk` (from `apps/device`).
  The build only contains `arm64-v8a`, so use an arm64 emulator image.

Until devices are paired (M1), `src/App.tsx` picks the layout from the screen: shortest side
≥ 600 dp → tablet (counter), otherwise phone (waiter). A desktop window (1024×768 and up) gets the
counter layout too. Expo detects the npm workspace on its
own, so `@tavolina/shared` resolves with no custom `metro.config.js`.

## First Android build

1. **Android SDK.** Install Android Studio; you only need it for the SDK and the emulators, not as
   an editor. In SDK Manager, install an SDK Platform, Build-Tools, Platform-Tools, the Emulator
   and an arm64-v8a Google APIs system image.
2. **Environment.** Add this to `~/.zshrc` and open a new terminal:
   ```sh
   export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
   export ANDROID_HOME="$HOME/Library/Android/sdk"
   export PATH="$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator"
   ```
   Gradle needs **JDK 21**, the same JDK as the API. A newer JDK fails with
   `Unsupported class file major version`; after switching, run `./gradlew --stop` in `android/`.
3. **Disk space.** Keep about 15 GB free. The first build downloads the NDK and fills
   `~/.gradle`, and each emulator takes 5–10 GB. A full disk shows up as
   `No space left on device`; free space, delete `~/.gradle/caches/<version>/transforms`, and build
   again.
4. **A physical phone.** Turn on Developer options (tap *Build number* 7 times) and **USB
   debugging**, then accept the prompt on the phone. USB tethering is not needed. `adb devices`
   should list the phone as `device`.
5. **Emulators.** In Android Studio's Device Manager, create a phone (e.g. Pixel 8) and a ~10"
   tablet (Pixel Tablet). If the emulator is too slow, close Docker, give it about 2 GB of RAM and
   hardware graphics, and use quick boot. On a phone, `adb shell wm size 1600x2560` and
   `adb shell wm density 320` preview the tablet layout; undo with `wm size reset` and
   `wm density reset`.

## Reaching the laptop

| From | Host |
|---|---|
| Android emulator | `10.0.2.2` |
| Phone on the same Wi-Fi | the laptop's LAN IP (the fake printer prints it at startup) |

Ports: API `8080`, Bar printer `9100`, Kitchen printer `9101`. The fake printer's page
(`localhost:9180`) is reachable from the laptop only.

Quick checks, with no app code:

```sh
adb -s <device> shell "printf 'hello\n' | nc <host> 9100"   # a card appears on localhost:9180
curl localhost:8080/actuator/health                         # {"status":"UP"} (API and database)
```

From the app, `fetch('http://<host>:8080/actuator/health')` checks the same path. If a phone can't
connect, check that it is on the same Wi-Fi (guest networks often block this) and that the macOS
firewall allows incoming connections for `node` and Java.
