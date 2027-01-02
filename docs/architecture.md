# Architecture

## App layout

`app/src/main/java/com/m175astudio/`

| File / package | Responsibility |
|---|---|
| `MainActivity.kt` | Compose UI: Print, Scan, Printer and Setup tabs, print preview dialog, manual-duplex flip dialog, file pickers, USB permission flow and job orchestration |
| `print/` | Printing stack (see below) |
| `scan/` | Scanning stack |
| `usb/` | USB transport and BIDI/LEDM helpers |
| `Notifier.kt` | Notification channels and job/toner notifications |

## Print package

| File | Responsibility |
|---|---|
| `PclxlPage.kt` | PCL XL stream builder: page geometry, page block, session open/close, LCD message |
| `PrintTransmitter.kt` | Job streaming to EP 0x01: `sendPages`, `send`, complete header/footer writes |
| `PageRenderer.kt` | PDF page / bitmap → JPEG, `PageSession` for one open `PdfRenderer` per job |
| `PagePlacement.kt` | Placement engine: fit page / shrink fit / actual size, orientation, margins, 3×3 position |
| `PageLayout.kt` | Page range parsing, odd/even parity, 2-up/4-up composition, booklet imposition |
| `ManualDuplexPlanner.kt` | Two-pass manual duplex and booklet jobs, engine-idle waits, `@PJL RDYMSG` flip prompt |
| `PreviewHelper.kt` | Preview thumbnails, rendered through the placement engine |
| `Paper.kt` | Paper sizes, PCL media names and printable-area geometry |
| `M175PrintService.kt` | Registers the printer in Android's system print dialog |
| `PrintConnectionBridge.kt` | Shares the app's USB connection with the system print service |
| `JobControl.kt` | Job lifecycle / cancellation latch shared across threads |

## Scan package

| File | Responsibility |
|---|---|
| `WscnScanClient.kt` | WS-Scan SOAP scan client (default transport) |
| `LedmScanClient.kt` | LEDM scan client |
| `ChunkedFraming.kt` | Chunked HTTP response framing with resync |
| `DimeFraming.kt` | DIME record assembly and JPEG extraction |
| `ScanAutoLevels.kt` | Auto-levels, lineart conversion, integrity gate |
| `ScanPdfWriter.kt` | Multi-page scan PDF writer |
| `ScanControl.kt` | Scan cancellation latch |

## USB package

| File | Responsibility |
|---|---|
| `UsbPrinterConnection.kt` | USB device claim, endpoints, chunked bulk transfers with back-pressure waits |
| `BidiHttpClient.kt` | HTTP/LEDM requests over the BIDI channel: printer status, consumables, usage counters |

## State

Settings persist in `SharedPreferences("m175")`: print DPI/colour/paper/placement, scan DPI/colour/PDF mode and transport, notification flag, job history. Every launch starts scanning on the flatbed; the feeder is only used when selected in the session.

## Tests

`app/src/test/java/com/m175astudio/` holds JVM unit tests for paper geometry, PCL XL stream shape, page layout and duplex planning, DIME/chunked framing.
