# Changelog

## 0.1.1 — v1 clean-up (unreleased)

- Wi-Fi bridge removed completely (app client/host modes, foreground bridge
  service, PC `windows-bridge/`); USB OTG is the only transport
- Windows-speed 1-bit B&W path removed; greyscale uses the 8-bit JPEG path only
- Print jobs fully write header/footer (`@PJL EOJ`/UEL can no longer truncate)
  and wait for the panel to report Ready, so the LCD no longer sticks on
  "Printing document" after a job
- Manual duplex flip prompt is sent as a proper PJL job (bare RDYMSG was
  ignored by the firmware) with panel-fit text
- Job footer now matches the Windows driver byte-exactly (bare `@PJL EOJ` +
  UEL; the `NAME=` form left the PJL job open and the LCD stuck)
- 200 dpi scan option removed (no usable scans at 200 on this engine);
  saved 200 dpi migrates to 300

## v0.1 — first release (re-cut)

- App name **M175a Print**, package `com.m175astudio` (was `com.ganesan.m175otg`)
- Release APK is **R8-minified** (`minify + shrinkResources`, debug-signed for sideload)
- Notification permission fixed: `POST_NOTIFICATIONS` is now declared, asked on
  first launch, and re-askable from Setup → Notifications (incl. app-Settings
  path when permanently denied)
- Setup tab now carries the full phone-bridge guide (host steps + client steps)
- 300dpi centering fixed: SetPageOrigin/SetCursor are dpi-unit values and were
  hardcoded from the 600dpi capture (double physical offset at 300dpi) — now
  scaled per dpi on both JPEG and fast-mono paths, with byte-level tests
- Preview thumbnails keep true page aspect (Fit, no crop); Copies/Pages fields
  stack on narrow screens; long job/stat lines ellipsize instead of clipping
- Critical print fix: preview used RGB_565, which PdfRenderer rejects
  ("Unsupported pixel format") — every PDF print died at preview; now ARGB_8888
- Explicit Colour/Greyscale selector; cancel button on the flip dialog;
  stale USB cancel latch cleared at every job start; zero-write/blocked-drain guards
- Phone-bridge reliability: fixed-length uploads + chunked-body decoding
  (chunked posts arrived as zero bytes), engine-realistic timeouts
  (print 15 min, scan 5/10 min), live serving-IP display, loopback self-check

Android app (`com.m175astudio`, versionCode 1) + PC bridge + reverse-engineering DevKit.

**Printing (USB OTG, PCL XL)**

- PDFs & images, 300/600 dpi, color/greyscale, 21 byte-verified paper sizes
- Fast B&W 1-bit RLE mono path (Windows-GDI parity) + printer-side `@PJL COPIES`
- Thumbnail preview of the exact page plan before printing
- Manual duplex & booklet: engine-idle wait (BIDI poll), then flip prompt on the
  printer display (`@PJL RDYMSG`) and the phone together
- N-up, booklet imposition, page ranges, odd/even, reverse, skip-blank, copies
- System `PrintService`, share-sheet intake, job history, notifications

**Scanning**

- Flatbed + ADF over WS-Scan/WIA paths, JPEG/PDF output, 200/300/600 dpi
  (1200 dpi step removed: 15+ min/page, no visible gain on this engine)
- DIME/chunked-framing hardened against the printer's misframed transfers,
  integrity gate with auto-retry, auto-levels, lineart mode

**Wi-Fi (no cable)**

- Bridge client: print/scan/status through a PC bridge or a phone bridge
- Phone bridge host: old phone on OTG becomes the Wi-Fi printer —
  foreground service (wake + Wi-Fi locks), FIFO engine queue, lazy multi-page
  eSCL sessions, mDNS (`_ipp._tcp` / `_uscan._tcp`)
- PC bridge (`windows-bridge/`): IPP/eSCL → WinSpool/WIA on `:8080`,
  with `requirements.txt` and web UI

**Status & health**

- Live toner/drum levels, lifetime counters, low-toner alerts
- Cooperative cancel (USB + scan paths), printer rescue sequences

Verified: `./gradlew assembleDebug testDebugUnitTest` — 40 unit tests green,
including wire-byte regression tests against real captures.
