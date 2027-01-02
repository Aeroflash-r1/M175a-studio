# Scanning

## Pipeline

1. **Command channel** — WS-Scan SOAP over USB (`WscnScanClient`, default) or LEDM (`LedmScanClient`): `GetScannerElements`, `CreateScanJobRequest`, `RetrieveImageRequest`, then `GetJobInfo` and `GetPreviousImagePadInfo` to release the scanner cleanly.
2. **Image transport** — chunked HTTP responses whose payload contains DIME records; `ChunkedFraming` walks the chunk chain with resync, `DimeFraming` assembles the DIME payload and strips interleaved record headers before the JPEG is extracted.
3. **Post-processing** (`ScanAutoLevels`) — integrity gate (unreadable / truncated / channel-damaged streams are retried once), auto-levels brightness fix, optional black & white (lineart) conversion.
4. **Saving** — JPEG to `Pictures/M175Scans` or a multi-page PDF to `Download/M175Scans`.

## DPI handling

- 300 dpi is the scanner's coherent native step.
- 600 dpi is the optical glass step (flatbed only) and passes through untouched.
- 200 dpi is not offered: this engine delivers no usable scan at 200 dpi. A saved 200 dpi preference migrates to 300.
- 150 and 1200 dpi are not offered.

## Options (Scan tab)

- Resolution: 300 / 600 dpi
- Colour: Colour / Greyscale / Black & white
- Source: every launch starts on the **flatbed**; **Feeder (ADF)** is selected only when tapped in the session and the printer reports a document feeder
- Save as PDF (multi-page accumulation; glass saves after each scan, feeder accumulates until empty)
