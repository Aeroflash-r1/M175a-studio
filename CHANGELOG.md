# Changelog

## v2.0 — clean USB-only baseline (2027-01-02)

- USB OTG only: the Wi-Fi bridge (app client/host modes, foreground bridge
  service, PC bridge) is removed completely
- Greyscale printing via 8-bit JPEG only; the 1-bit fast-mono path is removed
- Print jobs write header/footer completely and end with the Windows-exact
  bare `@PJL EOJ` + UEL tail; the app waits for the panel to report Ready,
  so the LCD no longer sticks on "Printing document" after a job
- Manual duplex: flip prompt is sent as a proper PJL job (bare RDYMSG was
  ignored by the firmware) with panel-fit text
- Preview shows live placement: Fit / Landscape / Margin / Position controls
  re-render the placed thumbnails in the preview dialog
- Scanning: 200 dpi option removed (no usable scans at 200 on this engine);
  saved 200 dpi migrates to 300; every launch starts on the flatbed
- USB print sends wait out printer back-pressure until the 5 min per-chunk
  deadline instead of giving up early

Earlier: v0.1 (2026-09-20) — first release. USB OTG print/scan, PCL XL,
manual duplex and booklet.
