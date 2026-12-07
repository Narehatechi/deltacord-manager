package app.deltacord.manager.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import java.io.File

/**
 * Turns a picked image into an adaptive icon foreground layer.
 *
 * Adaptive icon foregrounds are 108dp, but launchers only show roughly the middle 72dp
 * through their mask. The image is center-cropped to a square and drawn into that
 * middle area, so the whole picture stays visible. The rest is transparent and shows
 * the icon background color.
 */
object CustomIcon {
    private const val SIZE = 432 // 108dp at xxxhdpi
    private const val VISIBLE = 288 // 72dp at xxxhdpi

    /**
     * Pictures this small (like a 32×32 sprite) are pixel art: they're blown up by whole numbers
     * with no smoothing, so every pixel stays a sharp square instead of turning into a blur.
     */
    private const val PIXEL_ART_MAX = 160

    /** The cropped picture at its own size, kept next to the icon file to redraw pixel art sharply. */
    private fun sourceFile(icon: File) = File(icon.parentFile, icon.nameWithoutExtension + "-source.png")

    /** Draws [square] into the middle (visible) part of a [size]×[size] icon layer. */
    private fun layer(square: Bitmap, size: Int): Bitmap {
        val visible = size * VISIBLE / SIZE
        val side = square.width
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        if (side <= PIXEL_ART_MAX) {
            // Whole-number scale, no smoothing; any leftover space shows the background colour.
            val scale = maxOf(1, visible / side)
            val drawn = side * scale
            val offset = (size - drawn) / 2
            Canvas(out).drawBitmap(square, Rect(0, 0, side, side), Rect(offset, offset, offset + drawn, offset + drawn), Paint())
        } else {
            val offset = (size - visible) / 2
            Canvas(out).drawBitmap(square, Rect(0, 0, side, side), Rect(offset, offset, offset + visible, offset + visible), Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
        }
        return out
    }

    fun save(context: Context, uri: Uri, target: File) {
        val source = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: error("Could not decode image")

        val side = minOf(source.width, source.height)
        val crop = Rect(
            (source.width - side) / 2,
            (source.height - side) / 2,
            (source.width - side) / 2 + side,
            (source.height - side) / 2 + side,
        )
        val square = Bitmap.createBitmap(source, crop.left, crop.top, side, side)
        if (square !== source) source.recycle()
        val out = layer(square, SIZE)

        target.parentFile?.mkdirs()
        target.outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
        out.recycle()
        sourceFile(target).outputStream().use { square.compress(Bitmap.CompressFormat.PNG, 100, it) }
        square.recycle()
    }

    /** Removes the picture (and its copy kept for redrawing). */
    fun remove(icon: File) {
        icon.delete()
        sourceFile(icon).delete()
    }

    /** The saved picture (432 px) resized to [size] px, as PNG bytes. */
    fun scaled(file: File, size: Int): ByteArray? {
        // Redrawn from the picture itself when there is one, so pixel art stays sharp at every size.
        BitmapFactory.decodeFile(sourceFile(file).path)?.let { square ->
            val out = layer(square, size)
            square.recycle()
            val bytes = java.io.ByteArrayOutputStream().also { out.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
            out.recycle()
            return bytes
        }
        val source = BitmapFactory.decodeFile(file.path) ?: return null
        val out = if (source.width == size && source.height == size) source else Bitmap.createScaledBitmap(source, size, size, true)
        val bytes = java.io.ByteArrayOutputStream().also { out.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        if (out !== source) out.recycle()
        source.recycle()
        return bytes
    }

    /** An adaptive icon layer's size in px for a resource folder like mipmap-xxhdpi-v4. */
    fun sizeFor(path: String): Int = when {
        "xxxhdpi" in path -> 432
        "xxhdpi" in path -> 324
        "xhdpi" in path -> 216
        "hdpi" in path -> 162
        "mdpi" in path -> 108
        else -> 432
    }

    /** Parses a #RRGGBB / #AARRGGBB string, or returns null. */
    fun parseColor(hex: String): Int? = try {
        android.graphics.Color.parseColor(hex.trim().let { if (it.startsWith("#")) it else "#$it" })
    } catch (_: IllegalArgumentException) {
        null
    }
}
