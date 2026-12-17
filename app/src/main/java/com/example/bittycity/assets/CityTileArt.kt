package com.example.bittycity.assets

import android.graphics.Bitmap
import com.example.bittycity.model.TileType
import kotlin.math.abs

internal const val INK = 0xFF2C1E31.toInt()

internal class PixelCanvas(val width: Int, val height: Int) {
    val pixels = IntArray(width * height)

    fun set(x: Int, y: Int, color: Int) {
        if (x in 0 until width && y in 0 until height) {
            pixels[y * width + x] = color
        }
    }

    fun get(x: Int, y: Int): Int {
        if (x !in 0 until width || y !in 0 until height) return 0
        return pixels[y * width + x]
    }

    fun blend(x: Int, y: Int, color: Int) {
        if (x !in 0 until width || y !in 0 until height) return
        val sa = (color ushr 24) and 0xFF
        if (sa == 0) return
        if (sa == 255) {
            pixels[y * width + x] = color
            return
        }
        val dst = pixels[y * width + x]
        val da = (dst ushr 24) and 0xFF
        val inv = 255 - sa
        val oa = sa + (da * inv) / 255
        if (oa == 0) return
        val sr = (color ushr 16) and 0xFF
        val sg = (color ushr 8) and 0xFF
        val sb = color and 0xFF
        val dr = (dst ushr 16) and 0xFF
        val dg = (dst ushr 8) and 0xFF
        val db = dst and 0xFF
        val r = (sr * sa + dr * inv) / 255
        val g = (sg * sa + dg * inv) / 255
        val b = (sb * sa + db * inv) / 255
        pixels[y * width + x] = (oa shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun fill(color: Int) {
        pixels.fill(color)
    }

    fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) {
        for (py in y until y + h) {
            for (px in x until x + w) {
                set(px, py, color)
            }
        }
    }

    fun rectOutline(x: Int, y: Int, w: Int, h: Int, fill: Int, border: Int = INK) {
        rect(x, y, w, h, fill)
        hLine(x, y, w, border)
        hLine(x, y + h - 1, w, border)
        vLine(x, y, h, border)
        vLine(x + w - 1, y, h, border)
    }

    fun hLine(x: Int, y: Int, len: Int, color: Int) {
        for (px in x until x + len) set(px, y, color)
    }

    fun vLine(x: Int, y: Int, len: Int, color: Int) {
        for (py in y until y + len) set(x, py, color)
    }

    fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float, color: Int) {
        val minX = (cx - rx - 1).toInt().coerceAtLeast(0)
        val maxX = (cx + rx + 1).toInt().coerceAtMost(width - 1)
        val minY = (cy - ry - 1).toInt().coerceAtLeast(0)
        val maxY = (cy + ry + 1).toInt().coerceAtMost(height - 1)
        for (y in minY..maxY) {
            for (x in minX..maxX) {
                val dx = (x + 0.5f - cx) / rx
                val dy = (y + 0.5f - cy) / ry
                if (dx * dx + dy * dy <= 1f) set(x, y, color)
            }
        }
    }

    fun addOutline(outlineColor: Int = INK) {
        val copy = pixels.copyOf()
        for (y in 0 until height) {
            for (x in 0 until width) {
                if ((copy[y * width + x] ushr 24) == 0) {
                    val hasNeighbor =
                        (x > 0 && (copy[y * width + (x - 1)] ushr 24) > 200) ||
                            (x < width - 1 && (copy[y * width + (x + 1)] ushr 24) > 200) ||
                            (y > 0 && (copy[(y - 1) * width + x] ushr 24) > 200) ||
                            (y < height - 1 && (copy[(y + 1) * width + x] ushr 24) > 200)
                    if (hasNeighbor) pixels[y * width + x] = outlineColor
                }
            }
        }
    }

    fun toBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, width, 0, 0, width, height)
        return bmp
    }
}

internal fun shade(argb: Int, factor: Float): Int {
    val a = (argb ushr 24) and 0xFF
    val r = (((argb ushr 16) and 0xFF) * factor).toInt().coerceIn(0, 255)
    val g = (((argb ushr 8) and 0xFF) * factor).toInt().coerceIn(0, 255)
    val b = ((argb and 0xFF) * factor).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

internal fun tint(argb: Int, target: Int, amount: Float): Int {
    val a = (argb ushr 24) and 0xFF
    val r1 = (argb ushr 16) and 0xFF
    val g1 = (argb ushr 8) and 0xFF
    val b1 = argb and 0xFF
    val r2 = (target ushr 16) and 0xFF
    val g2 = (target ushr 8) and 0xFF
    val b2 = target and 0xFF
    val r = (r1 + (r2 - r1) * amount).toInt().coerceIn(0, 255)
    val g = (g1 + (g2 - g1) * amount).toInt().coerceIn(0, 255)
    val b = (b1 + (b2 - b1) * amount).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

object CityTileArt {
    fun buildAll(): Map<TileType, Bitmap> = TileType.entries.associateWith { buildTile(it) }

    private fun buildTile(type: TileType): Bitmap {
        val c = PixelCanvas(24, 24)
        when (type) {
            TileType.GRASS -> {
                c.fill(0xFF69C163.toInt())
                for (i in 0 until 12) {
                    val x = (i * 7 + 3) % 24
                    val y = (i * 11 + 5) % 24
                    c.set(x, y, if (i % 2 == 0) 0xFF5AB054.toInt() else 0xFF7AD073.toInt())
                }
                c.vLine(5, 8, 2, 0xFF4F9E4A.toInt())
                c.set(6, 9, 0xFF4F9E4A.toInt())
                c.vLine(18, 16, 2, 0xFF4F9E4A.toInt())
                c.set(17, 17, 0xFF4F9E4A.toInt())
            }
            TileType.GRASS_CLOVER -> {
                c.fill(0xFF65BC5F.toInt())
                for (pt in listOf(4 to 5, 14 to 10, 8 to 18, 19 to 4, 18 to 19)) {
                    c.set(pt.first, pt.second, 0xFF83D97C.toInt())
                    c.set(pt.first + 1, pt.second, 0xFF4F9E4A.toInt())
                    c.set(pt.first, pt.second + 1, 0xFF4F9E4A.toInt())
                }
            }
            TileType.GRASS_FLOWERS -> {
                c.fill(0xFF6BC465.toInt())
                drawFlower(c, 5, 6, 0xFFFFD23F.toInt(), 0xFFFFFFFF.toInt())
                drawFlower(c, 16, 9, 0xFFFF758F.toInt(), 0xFFFFF3B0.toInt())
                drawFlower(c, 10, 17, 0xFFFFFFFF.toInt(), 0xFFFFD23F.toInt())
                drawFlower(c, 19, 18, 0xFF7DD3FC.toInt(), 0xFFFFFFFF.toInt())
            }
            TileType.SIDEWALK -> {
                c.fill(0xFFE7DFCF.toInt())
                c.hLine(0, 0, 24, 0xFFF3EDE0.toInt())
                c.vLine(0, 0, 24, 0xFFF3EDE0.toInt())
                c.hLine(0, 12, 24, 0xFFD2C7B4.toInt())
                c.vLine(12, 0, 24, 0xFFD2C7B4.toInt())
                c.hLine(0, 23, 24, 0xFFC5B9A3.toInt())
                c.vLine(23, 0, 24, 0xFFC5B9A3.toInt())
                c.set(4, 4, 0xFFDDD4C2.toInt())
                c.set(17, 8, 0xFFDDD4C2.toInt())
                c.set(7, 19, 0xFFDDD4C2.toInt())
            }
            TileType.ROAD, TileType.ROAD_H, TileType.ROAD_V -> {
                c.fill(0xFF4B5263.toInt())
                for (i in 0 until 16) {
                    val x = (i * 5 + 2) % 24
                    val y = (i * 9 + 1) % 24
                    c.set(x, y, if (i % 3 == 0) 0xFF565E70.toInt() else 0xFF424858.toInt())
                }
                if (type == TileType.ROAD_H) {
                    c.rect(4, 11, 8, 2, 0xFFFFD23F.toInt())
                    c.rect(16, 11, 6, 2, 0xFFFFD23F.toInt())
                } else if (type == TileType.ROAD_V) {
                    c.rect(11, 4, 2, 8, 0xFFFFD23F.toInt())
                    c.rect(11, 16, 2, 6, 0xFFFFD23F.toInt())
                }
            }
            TileType.CROSSWALK_H -> {
                c.fill(0xFF4B5263.toInt())
                for (y in listOf(3, 9, 15, 20)) {
                    c.rect(3, y, 18, 3, 0xFFF4F1EA.toInt())
                }
            }
            TileType.CROSSWALK_V -> {
                c.fill(0xFF4B5263.toInt())
                for (x in listOf(3, 9, 15, 20)) {
                    c.rect(x, 3, 3, 18, 0xFFF4F1EA.toInt())
                }
            }
            TileType.PLAZA -> {
                c.fill(0xFFF3D5B5.toInt())
                for (y in 0 until 24 step 6) {
                    c.hLine(0, y, 24, 0xFFDAB48E.toInt())
                    val offset = if ((y / 6) % 2 == 0) 0 else 6
                    for (x in offset until 24 step 12) {
                        c.vLine(x, y, 6, 0xFFDAB48E.toInt())
                        if (((x + y) / 6) % 3 == 0) {
                            c.rect(x + 1, y + 1, 10, 4, 0xFFF8E1C6.toInt())
                        }
                    }
                }
            }
            TileType.PARK_PATH -> {
                c.fill(0xFFE8C99B.toInt())
                for (i in 0 until 14) {
                    val x = (i * 7 + 1) % 24
                    val y = (i * 13 + 3) % 24
                    c.set(x, y, if (i % 2 == 0) 0xFFD6B484.toInt() else 0xFFF2D9B3.toInt())
                }
                c.rect(4, 5, 4, 3, 0xFFF1DAC0.toInt())
                c.rect(14, 13, 5, 3, 0xFFF1DAC0.toInt())
                c.rect(7, 17, 3, 2, 0xFFD0AC7A.toInt())
            }
            TileType.WATER -> {
                c.fill(0xFF38BDF8.toInt())
                c.rect(0, 0, 24, 24, 0xFF2EAEE8.toInt())
                c.hLine(3, 6, 6, 0xFF7DD3FC.toInt())
                c.hLine(13, 14, 7, 0xFF7DD3FC.toInt())
                c.hLine(5, 20, 5, 0xFFBAE6FD.toInt())
            }
            TileType.BRIDGE -> {
                c.fill(0xFFC2824E.toInt())
                for (x in 0 until 24 step 4) {
                    c.rect(x, 2, 3, 20, if ((x / 4) % 2 == 0) 0xFFD1905A.toInt() else 0xFFBE7D49.toInt())
                    c.vLine(x + 3, 2, 20, 0xFF8C562C.toInt())
                }
                c.rectOutline(0, 0, 24, 3, 0xFF9C6133.toInt(), INK)
                c.rectOutline(0, 21, 24, 3, 0xFF9C6133.toInt(), INK)
            }
        }
        return c.toBitmap()
    }

    private fun drawFlower(c: PixelCanvas, x: Int, y: Int, petal: Int, center: Int) {
        c.set(x, y - 1, petal)
        c.set(x, y + 1, petal)
        c.set(x - 1, y, petal)
        c.set(x + 1, y, petal)
        c.set(x, y, center)
    }

    fun buildWaterShimmerFrame(frame: Int): Bitmap {
        val c = PixelCanvas(24, 24)
        val shift = (frame * 6) % 24
        for (i in 0 until 3) {
            val sx = (shift + i * 8) % 24
            val sy = (5 + i * 7) % 22
            for (k in 0 until 5) {
                if (abs(k - 2) <= 2) {
                    c.set((sx + k) % 24, sy, 0x99E0F2FE.toInt())
                }
            }
        }
        return c.toBitmap()
    }
}
