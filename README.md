# M175a Studio — HP LaserJet 100 MFP M175a control suite

A complete, self-developed printing & scanning stack for the **HP LaserJet 100
color MFP M175a** (USB VID `03F0` / PID `062A`), built from live wire captures
of the real device — every protocol byte verified, nothing guessed.

```
┌──────────────┐  USB OTG   ┌─────────────┐
│   Android    │───────────▶│  HP M175a   │   Print · Scan (flatbed+ADF) ·
│  (this app)  │            │             │   Toner/drum status · Manual
└──────────────┘            └─────────────┘   duplex · Booklet · 21 papers
```

## Repository layout

| Path | What it is |
|---|---|
| `app/` | **Android app** (Kotlin + Compose Material 3) — USB OTG print/scan/status, system PrintService |
| `docs/` | Protocol and build guides (USB endpoints, PCL XL, LEDM/eSCL scan, build & test) |

## Feature summary (app, v0.1)

- **Print**: PDFs & images over USB OTG (PCL XL), 300/600 dpi, color or greyscale,
  page ranges, copies, scale/margins/position, orientation, **21 paper sizes**
  with media names byte-verified against HP's own driver output
- **Greyscale**: single-channel 8-bit JPEG path (~1/3 of colour bytes) +
  printer-side `@PJL COPIES` — multi-page greyscale stays lean
- **Preview first**: thumbnail preview of the exact page plan before anything prints
- **Manual duplex** & **booklet imposition**: waits for the engine to really finish
  side 1 (BIDI status poll), then shows the flip prompt on the **printer display**
  (`@PJL RDYMSG`) and the phone at the same moment
- **Scan**: flatbed + ADF, JPEG/PDF output, 200/300/600 dpi (1200 removed —
  15+ min/page, no visible gain), greyscale/color/B&W, chunked-transfer hardened
  against HP's misframed HTTP chunks
- **Status**: live toner levels, drum, lifetime page counters, alerts
- **System integration**: registered Android `PrintService` (print from any
  app), share-sheet intake, persisted defaults, job history, notifications

## Building the app

**Requirements**: JDK 17, Android SDK (platform 34, build-tools 34), Gradle
8.7 (wrapper included).

```bash
./gradlew assembleDebug          # APK at app/build/outputs/apk/debug/
./gradlew testDebugUnitTest      # 37 unit tests (incl. wire-byte regression)
```

Or open the folder in Android Studio / a GitHub Codespace — the included
devcontainer provisions JDK 17 + the Android SDK automatically.

> **Hardware note**: printing/scanning needs a real M175a on the cable.
> Emulators can only exercise the UI and the pure-JVM protocol layers.

See `docs/` for the protocol guides, including the verified USB endpoint
map (`docs/09-OTG-PROTOCOL-VERIFIED.md`) and the scan-over-OTG protocol
(`docs/10-SCAN-OTG-VERIFIED.md`).
