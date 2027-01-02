# Printing

## Pipeline

1. **Document** — PDF via `PdfRenderer` (`PageSession` / `PageRenderer`) or images (`decodeImageUri` + `PagePlacement.render`).
2. **Placement** (`PagePlacement`) — fit page / shrink fit / actual size, portrait or landscape, margins (0/10/20/25 mm), 3×3 position.
3. **Raster → JPEG** (`PageRenderer`) — `ARGB_8888` bitmap (required by `PdfRenderer.Page.render`), optional luminance conversion for greyscale, JPEG encoding. Greyscale uses single-channel 8-bit JPEG (`eGray`); there is no 1-bit path.
4. **PCL XL page** (`PclxlPage.writePage`) — one embedded JPEG per page (`CompressMode = 2`).
5. **USB transfer** (`PrintTransmitter.sendPages` + `UsbPrinterConnection.sendPrint`) — 16 KB blocks; the sender waits out printer back-pressure (up to 5 min per chunk) instead of resending. Header and footer are always written completely.
6. **Job tail** — the stream ends with the Windows-driver tail: CloseDataSource, EndSession, bare `@PJL EOJ`, UEL. A `NAME=` EOJ leaves the PJL job open on this firmware (LCD stuck on "Printing document").
7. **Finish** — after a successful job the app polls the BIDI status channel until the panel reports Ready before declaring the job done.

## Print options (Print tab)

- Quality: Draft 300 dpi / Best 600 dpi
- Colour: Colour / Greyscale
- Document: copies (1–99, repeated by the engine via `@PJL COPIES`), page ranges (`1-3, 5, 8-10`)
- Page order: all / odd only / even only, reverse, skip blank pages
- Pages per sheet: normal, 2-up, 4-up, booklet
- Paper: 21 sizes — A4, Letter, Legal, Executive, A5, A6, B5 (JIS), 8.5×13, Photo 4×6, Photo 5×8, #10/DL/C5/B5/Monarch envelopes, Postcard, Postcard 2×, and 16K variants
- Placement: fit page, shrink fit, actual size, landscape, margins, position grid

## Preview

Every PDF opens a preview dialog first: thumbnails of up to 6 planned pages rendered through the placement engine, a plan summary, and the placement controls. Changing Fit / Landscape / Margin / Position re-renders the thumbnails live, so the preview always shows exactly what will print. Nothing prints until "Print now".

## Manual duplex and booklet

Two-pass jobs (`ManualDuplexPlanner`): pass 1 prints the backs (even pages reversed; booklet fronts reversed), the app waits for the panel to report Ready, then shows the flip prompt on the printer LCD (`@PJL RDYMSG` inside its own PJL job) and on the phone. After the user flips the stack and confirms, pass 2 prints the fronts.
