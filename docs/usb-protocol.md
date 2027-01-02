# USB protocol

The printer is a USB composite device: HP vendor ID `0x03F0`, product ID `0x062A`. The app talks to it only through Android's USB host API over an OTG cable and declares no network permission.

## Endpoints

| Endpoint | Direction | Type | Purpose |
|---|---|---|---|
| `0x01` | OUT | bulk | Print data (PJL + PCL XL) |
| `0x09` | OUT | bulk | BIDI channel: HTTP/LEDM requests |
| `0x89` | IN | bulk | BIDI channel: HTTP/LEDM responses |
| `0x03` | OUT | bulk | Scan commands (SOAP/HTTP) |
| `0x81` | IN | bulk | Scanner status frames |
| `0x83` | IN | bulk | Scan image data (chunked HTTP + DIME) |

## Print channel (EP 0x01)

```
<ESC>%-12345X@PJL SET RET=ON
@PJL JOB NAME="..."
@PJL SET STRINGCODESET=UTF8
@PJL SET RESOLUTION=<dpi>
@PJL SET GRAYSCALE=<ON|OFF>
@PJL SET BITSPERPIXEL=8
[@PJL SET COPIES=<n>]
@PJL ENTER LANGUAGE=PCLXL
) HP-PCL XL;3;0;Comment ...
<BeginSession / OpenDataSource>
  <BeginPage ... EndPage>          one per page
<CloseDataSource / EndSession>
<ESC>%-12345X@PJL EOJ
<ESC>%-12345X
```

Each page carries one embedded JPEG (`CompressMode = 2`, `ColorSpace = eRGB` or `eGray`, `BITSPERPIXEL=8`). The page stream is built by `PclxlPage.writePage()`.

The job tail matters: the EOJ is bare (no `NAME=`) and LF-terminated, exactly as the Windows driver sends it. A `NAME=` EOJ leaves the PJL job open on this firmware — pages still print, but the LCD stays on "Printing document".

USB writes use 16 KB blocks (`UsbPrinterConnection.CHUNK`) with a 10 s per-attempt bulk-transfer timeout and a 5 min per-chunk deadline. The printer can stop draining EP 0x01 for tens of seconds while it renders a page; the sender waits instead of resending (a resend would shift the stream and blank later pages). Headers and footers are always written completely (`PrintTransmitter.sendFully`).

## Status channel (BIDI, EP 0x09 / 0x89)

Plain HTTP/1.1 over USB, `Host: localhost`, `Content-Length` responses (not chunked). Endpoints used:

- `GET /DevMgmt/ProductStatusDyn.xml` — printer state and LCD text
- `GET /DevMgmt/ProductUsageDyn.xml` — consumable levels and page counters
- `GET /DevMgmt/ProductConfigDyn.xml` — device configuration
- `GET /cdm/system/v1/identity` — serial/model information

Requests are serialized on the calling thread; stale frames are drained before each request (`BidiHttpClient`).

## Scan channels (EP 0x03 / 0x81 / 0x83)

Two implementations are available:

- **WS-Scan SOAP** (`WscnScanClient`): SOAP envelope in namespace `http://tempuri.org/wscn.xsd`, HTTP POST with chunked encoding terminated by `0\r\n\r\n`, image returned as DIME records.
- **LEDM** (`LedmScanClient`): the same WS-Scan SOAP command set with chunked HTTP responses and DIME image payloads.

Command sequence: `GetScannerElements`, `CreateScanJobRequest`, `RetrieveImageRequest`, then cleanup with `GetJobInfo` and `GetPreviousImagePadInfo`. Framing is handled by `ChunkedFraming` and `DimeFraming`.
