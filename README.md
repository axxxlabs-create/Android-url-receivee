# Ax Link Receiver (Branded Termux Share Project)

Overlay this zip on top of `termux-share-main/` to apply the **Ax** brand banner/theme (`#0F1115`, `#181B22`, `#4F8CFF`, `#22C55E`) and direct URL receiver forwarding.

## Included files
- `app/src/main/AndroidManifest.xml` — uses `Theme.AxLinkReceiver`, `Theme.AxLinkReceiver.Translucent`, `@string/app_name`, and adaptive launcher icons.
- `app/src/main/res/values/colors.xml` — Ax palette tokens.
- `app/src/main/res/values/strings.xml` — `Ax Link Receiver` label.
- `app/src/main/res/values/themes.xml` — dark Material theme + translucent share activity theme.
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — adaptive icon definition.
- `app/src/main/res/drawable/ax_brand_banner.png` — placeholder/banner slot (copy your exported banner image here as `ax_brand_banner.png` and generate `mipmap-*` PNGs if needed).
- `app/src/main/java/com/axxxlabs/linkreceiver/ShareActivity.java` — direct JSON `POST` receiver client.

## Build the APK

The project uses Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17,
Android SDK 35 and build-tools 35.0.0. With those tools installed:

```sh
gradle --no-daemon :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
GitHub Actions also builds and verifies a debug-signed APK on every push
to main, with an SHA-256 checksum in the build artifact.

Install the debug APK on Android 6.0 or later, start your local Termux
URL receiver on port 8000, then choose **Ax Link Receiver** in Android's
share sheet. There is deliberately no separate launcher activity.
The package name is `com.axxxlabs.linkreceiver` (version 1.0.0).
The launcher icon uses a vector Ax mark; the supplied banner placeholder
is retained separately.
