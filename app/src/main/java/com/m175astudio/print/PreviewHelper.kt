package com.m175astudio.print

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import kotlin.math.roundToInt

/**
 * Print-preview renderer: low-res thumbnails of the exact pages that will
 * print (after range/parity/reverse filtering), so the user sees the
 * document BEFORE any USB/IPP bytes move.
 *
 * Thumbnails render at ~100 dpi (scale 100/72), capped at [maxPages] so a
 * 200-page PDF previews instantly. Full-res rendering happens after Confirm.
 *
 * MUST be ARGB_8888: PdfRenderer.Page.render() throws
 * IllegalArgumentException("Unsupported pixel format") for anything else —
 * RGB_565 here once broke ALL PDF printing (every job goes through preview).
 */
object PreviewHelper {

    data class Preview(val thumbs: List<Bitmap>, val totalPlanned: Int,
                       val shown: Int, val truncated: Boolean)

    /**
     * With [placement] given, thumbnails show the PLACED page (fit/margin/
     * position/orientation applied through the same [PagePlacement] engine
     * the print path uses), rendered at min([dpi], 300) and downscaled —
     * so the preview is exactly what will print. Without it, raw pages.
     */
    fun renderPreview(pdf: File, plannedPages: List<Int>,
                      maxPages: Int = 6,
                      placement: PagePlacement.Placement? = null,
                      paper: Paper = Paper.A4, dpi: Int = 300): Preview {
        if (plannedPages.isEmpty()) return Preview(emptyList(), 0, 0, false)
        val thumbs = ArrayList<Bitmap>(minOf(maxPages, plannedPages.size))
        ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
            PdfRenderer(fd).use { renderer ->
                for (p in plannedPages.take(maxPages)) {
                    if (p - 1 < 0 || p - 1 >= renderer.pageCount) continue
                    renderer.openPage(p - 1).use { page ->
                        if (placement == null) {
                            val scale = 100f / 72f
                            val w = (page.width * scale).roundToInt().coerceAtLeast(32)
                            val h = (page.height * scale).roundToInt().coerceAtLeast(32)
                            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                            Canvas(bmp).drawColor(Color.WHITE)
                            page.render(bmp, null, null,
                                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            thumbs.add(bmp)
                        } else {
                            val previewDpi = minOf(dpi, 300)
                            val (pw, ph) = paper.pagePx(previewDpi,
                                placement.orientation == PagePlacement.Orientation.LANDSCAPE)
                            val src = PageRenderer.renderPageBitmap(
                                page, previewDpi / 72f)
                            val placed = PagePlacement.render(
                                src, pw, ph, placement, previewDpi)
                            src.recycle()
                            val tw = 360
                            val th = (placed.height.toFloat() * tw /
                                    placed.width).roundToInt().coerceAtLeast(1)
                            val thumb = Bitmap.createScaledBitmap(placed, tw, th, true)
                            if (thumb !== placed) placed.recycle()
                            thumbs.add(thumb)
                        }
                    }
                }
            }
        }
        return Preview(thumbs, plannedPages.size, thumbs.size,
            plannedPages.size > thumbs.size)
    }

    fun recycle(p: Preview?) {
        p?.thumbs?.forEach { runCatching { it.recycle() } }
    }
}
