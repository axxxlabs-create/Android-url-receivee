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
