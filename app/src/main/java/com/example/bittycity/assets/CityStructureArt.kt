package com.example.bittycity.assets

import android.graphics.Bitmap
import com.example.bittycity.model.BuildingArchetype
import com.example.bittycity.model.TILE_SIZE

object CityStructureArt {
    fun buildAll(): Map<BuildingArchetype, Bitmap> =
        BuildingArchetype.entries.associateWith { buildBuilding(it) }

    /**
     * Builds a crisp 2.5D oblique comic-book building bitmap whose bottom edge aligns
     * with the ground footprint bottom (y2), and whose height is depthPx + roofHeight + topPad.
     */
    private fun buildBuilding(arch: BuildingArchetype): Bitmap {
        val w = arch.widthTiles * TILE_SIZE.toInt()
        val depth = arch.depthTiles * TILE_SIZE.toInt()
        val wallH = arch.roofHeight.toInt()
        val topPad = if (arch == BuildingArchetype.AEGIS_SPIRE_HQ || arch == BuildingArchetype.BEACON_CLOCK_TOWER) 28 else 14
        val totalH = topPad + depth + wallH
        val c = PixelCanvas(w, totalH)

        when (arch) {
            BuildingArchetype.AEGIS_SPIRE_HQ -> drawAegisHq(c, w, depth, wallH, topPad)
            BuildingArchetype.BEACON_CLOCK_TOWER -> drawBeaconTower(c, w, depth, wallH, topPad)
            BuildingArchetype.OBSERVATORY -> drawObservatory(c, w, depth, wallH, topPad)
            BuildingArchetype.CITY_HALL -> drawCityHall(c, w, depth, wallH, topPad)
            BuildingArchetype.TEAL_GLASS_TOWER -> drawGlassTower(c, w, depth, wallH, topPad)
            BuildingArchetype.SUNNY_APARTMENTS -> drawBoxBuilding(
                c, w, depth, wallH, topPad,
                wallColor = 0xFFF7B267.toInt(),
                roofColor = 0xFFE8EEF5.toInt(),
                trimColor = 0xFFFFE5B4.toInt(),
                awningA = 0xFF2EC4B6.toInt(),
                awningB = 0xFFFFFFFF.toInt(),
                windowColor = 0xFF2C4A70.toInt(),
                hasWaterTower = true
            )
            BuildingArchetype.CORAL_BROWNSTONE -> drawBoxBuilding(
                c, w, depth, wallH, topPad,
                wallColor = 0xFFE06D53.toInt(),
                roofColor = 0xFF8D99AE.toInt(),
                trimColor = 0xFFF5D5C6.toInt(),
                awningA = null,
                awningB = null,
                windowColor = 0xFF25324D.toInt(),
                hasWaterTower = false
            )
            BuildingArchetype.CREAM_BAKERY -> drawBoxBuilding(
                c, w, depth, wallH, topPad,
                wallColor = 0xFFFFF1D0.toInt(),
                roofColor = 0xFFF4A261.toInt(),
                trimColor = 0xFFE76F51.toInt(),
                awningA = 0xFFE63946.toInt(),
                awningB = 0xFFFFFFFF.toInt(),
                windowColor = 0xFF6EC1E4.toInt(),
                hasWaterTower = false
            )
            BuildingArchetype.COMIC_SHOP -> drawBoxBuilding(
                c, w, depth, wallH, topPad,
                wallColor = 0xFF7C3AED.toInt(),
                roofColor = 0xFFFFD23F.toInt(),
                trimColor = 0xFFFFD23F.toInt(),
                awningA = 0xFFFFD23F.toInt(),
                awningB = 0xFFE63946.toInt(),
                windowColor = 0xFF38BDF8.toInt(),
                hasWaterTower = false,
                isComicShop = true
            )
            BuildingArchetype.MINT_CAFE -> drawBoxBuilding(
                c, w, depth, wallH, topPad,
                wallColor = 0xFF80ED99.toInt(),
                roofColor = 0xFF38A3A5.toInt(),
                trimColor = 0xFFF8FAFC.toInt(),
                awningA = 0xFF1B3B6F.toInt(),
                awningB = 0xFFFFFFFF.toInt(),
                windowColor = 0xFF56CFE1.toInt(),
                hasWaterTower = false
            )
        }
        return c.toBitmap()
    }

    private fun drawBoxBuilding(
        c: PixelCanvas,
        w: Int,
        depth: Int,
        wallH: Int,
        topPad: Int,
        wallColor: Int,
        roofColor: Int,
        trimColor: Int,
        awningA: Int?,
        awningB: Int?,
        windowColor: Int,
        hasWaterTower: Boolean,
        isComicShop: Boolean = false
    ) {
        val roofY = topPad
        val wallY = topPad + depth

        // Roof deck with recessed parapet
        c.rectOutline(2, roofY, w - 4, depth, trimColor, INK)
        c.rectOutline(6, roofY + 4, w - 12, depth - 8, roofColor, shade(trimColor, 0.72f))
        c.hLine(7, roofY + 5, w - 14, shade(roofColor, 0.85f))

        // Rooftop skylight & AC unit
        if (w >= 96) {
            c.rectOutline(14, roofY + 12, 22, 16, 0xFF7DD3FC.toInt(), INK)
            c.vLine(25, roofY + 13, 14, 0xFF3B82F6.toInt())
            c.hLine(15, roofY + 20, 20, 0xFFBAE6FD.toInt())
        }
        c.rectOutline(w - 28, roofY + 12, 14, 12, 0xFFCBD5E1.toInt(), INK)
        c.rect(w - 25, roofY + 15, 8, 6, 0xFF64748B.toInt())
        c.set(w - 21, roofY + 18, 0xFFCBD5E1.toInt())

        if (hasWaterTower) {
            c.rectOutline(16, roofY - 6, 18, 18, 0xFFB07D56.toInt(), INK)
            c.hLine(17, roofY - 1, 16, 0xFF52525B.toInt())
            c.hLine(17, roofY + 6, 16, 0xFF52525B.toInt())
            for (dy in 0 until 7) {
                val inset = dy + 1
                c.hLine(16 + inset - 1, roofY - 7 - dy, (18 - inset * 2 + 2).coerceAtLeast(2), 0xFF64748B.toInt())
            }
            c.addPartialCapOutline(16, roofY - 14, 18, 8)
        }

        // Front south facade wall
        c.rectOutline(2, wallY, w - 4, wallH, wallColor, INK)
        // Right side subtle ambient shade for 2.5D depth
        c.rect(w - 10, wallY + 1, 7, wallH - 2, shade(wallColor, 0.86f))
        // Cornice lip
        c.rectOutline(1, wallY - 3, w - 2, 6, trimColor, INK)
        // Foundation plinth
        c.rect(3, wallY + wallH - 5, w - 6, 4, shade(wallColor, 0.62f))

        // Windows on upper floors
        val floors = ((wallH - 24) / 20).coerceAtLeast(1)
        val cols = ((w - 20) / 18).coerceAtLeast(2)
        val spanX = (w - 24) / cols
        for (f in 0 until floors) {
            val wy = wallY + 9 + f * 20
            for (col in 0 until cols) {
                val wx = 12 + col * spanX + (spanX - 10) / 2
                drawWindow(c, wx, wy, 10, 12, windowColor, trimColor, lit = (f + col) % 3 == 0)
            }
        }

        // Ground floor doorway & storefront
        val doorX = w / 2 - 7
        val doorY = wallY + wallH - 20
        c.rectOutline(doorX, doorY, 14, 19, 0xFF4A3525.toInt(), INK)
        c.rect(doorX + 2, doorY + 2, 10, 9, 0xFFBAE6FD.toInt())
        c.set(doorX + 10, doorY + 13, 0xFFFFD23F.toInt())

        if (w >= 90) {
            drawWindow(c, 10, wallY + wallH - 18, 22, 12, 0xFF7DD3FC.toInt(), trimColor, lit = true)
            drawWindow(c, w - 32, wallY + wallH - 18, 22, 12, 0xFF7DD3FC.toInt(), trimColor, lit = false)
        }

        // Striped awning
        if (awningA != null && awningB != null) {
            val ay = wallY + wallH - 24
            for (x in 6 until w - 6 step 6) {
                val sw = (w - 6 - x).coerceAtMost(6)
                val col = if (((x - 6) / 6) % 2 == 0) awningA else awningB
                c.rect(x, ay, sw, 6, col)
                c.hLine(x, ay + 5, sw, shade(col, 0.72f))
            }
            c.hLine(6, ay, w - 12, INK)
            c.hLine(6, ay + 6, w - 12, INK)
            c.vLine(6, ay, 7, INK)
            c.vLine(w - 7, ay, 7, INK)
        }

        if (isComicShop) {
            // Bold comic-book yellow/red POW! marquee sign
            c.rectOutline(w / 2 - 22, wallY + 4, 44, 12, 0xFFFFD23F.toInt(), INK)
            c.rect(w / 2 - 20, wallY + 6, 40, 8, 0xFFE63946.toInt())
            // Tiny golden star burst dots
            c.rect(w / 2 - 14, wallY + 8, 4, 4, 0xFFFFD23F.toInt())
            c.rect(w / 2 - 2, wallY + 8, 4, 4, 0xFFFFD23F.toInt())
            c.rect(w / 2 + 10, wallY + 8, 4, 4, 0xFFFFD23F.toInt())
        }
    }

    private fun drawAegisHq(c: PixelCanvas, w: Int, depth: Int, wallH: Int, topPad: Int) {
        val roofY = topPad
        val wallY = topPad + depth

        // Grand rooftop landing deck with glowing gold star helipad
        c.rectOutline(2, roofY, w - 4, depth, 0xFFF8FAFC.toInt(), INK)
        c.rectOutline(8, roofY + 6, w - 16, depth - 12, 0xFF284B8C.toInt(), 0xFF1B3B6F.toInt())
        // Corner gold trim accents
        for ((cx, cy) in listOf(10 to roofY + 8, w - 20 to roofY + 8, 10 to roofY + depth - 18, w - 20 to roofY + depth - 18)) {
            c.rectOutline(cx, cy, 10, 10, 0xFFFFD23F.toInt(), INK)
        }
        // Circular helipad
        val hcx = w / 2f
        val hcy = roofY + depth / 2f
        c.ellipse(hcx, hcy, 34f, 28f, 0xFF38BDF8.toInt())
        c.ellipse(hcx, hcy, 29f, 23f, 0xFF1B3B6F.toInt())
        drawPixelStar(c, w / 2, roofY + depth / 2, 16, 0xFFFFD23F.toInt())

        // Twin flanking spire beacons at north parapet
        for (sx in listOf(22, w - 26)) {
            c.rectOutline(sx, 6, 4, topPad - 4, 0xFFE2E8F0.toInt(), INK)
            c.ellipse(sx + 2f, 5f, 4f, 4f, 0xFFFFD23F.toInt())
        }
        // Central heroic pinnacle
        c.rectOutline(w / 2 - 3, 2, 6, topPad, 0xFFFFD23F.toInt(), INK)

        // Towering cobalt Art-Deco facade
        c.rectOutline(2, wallY, w - 4, wallH, 0xFF1E4E8C.toInt(), INK)
        c.rect(w - 14, wallY + 1, 11, wallH - 2, 0xFF163A6B.toInt())
        // White marble vertical pilasters
        for (px in listOf(12, 42, w - 50, w - 20)) {
            c.rectOutline(px, wallY + 2, 8, wallH - 3, 0xFFF1F5F9.toInt(), INK)
        }
        // Bright cornice
        c.rectOutline(0, wallY - 4, w, 8, 0xFFFFD23F.toInt(), INK)

        // Glowing glass ribbon windows
        for (row in 0 until 5) {
            val wy = wallY + 14 + row * 22
            c.rectOutline(22, wy, 18, 12, 0xFF38BDF8.toInt(), INK)
            c.hLine(24, wy + 2, 10, 0xFFBAE6FD.toInt())
            c.rectOutline(w - 40, wy, 18, 12, 0xFF38BDF8.toInt(), INK)
            c.hLine(w - 38, wy + 2, 10, 0xFFBAE6FD.toInt())
            if (row >= 2) {
                c.rectOutline(54, wy, w - 108, 12, 0xFF7DD3FC.toInt(), INK)
                c.hLine(58, wy + 2, w - 120, 0xFFE0F2FE.toInt())
            }
        }
        // Giant emblem crest on upper center facade
        c.ellipse(w / 2f, wallY + 34f, 18f, 18f, INK)
        c.ellipse(w / 2f, wallY + 34f, 16f, 16f, 0xFFE63946.toInt())
        drawPixelStar(c, w / 2, wallY + 34, 12, 0xFFFFD23F.toInt())

        // Grand arched hero entrance
        val ex = w / 2 - 18
        val ey = wallY + wallH - 26
        c.rectOutline(ex, ey, 36, 25, 0xFFFFD23F.toInt(), INK)
        c.rectOutline(ex + 4, ey + 4, 28, 21, 0xFF38BDF8.toInt(), INK)
        c.vLine(w / 2, ey + 4, 21, INK)
    }

    private fun drawBeaconTower(c: PixelCanvas, w: Int, depth: Int, wallH: Int, topPad: Int) {
        val roofY = topPad
        val wallY = topPad + depth

        // Golden roof deck
        c.rectOutline(2, roofY, w - 4, depth, 0xFFFFE082.toInt(), INK)
        c.rectOutline(7, roofY + 5, w - 14, depth - 10, 0xFF455A64.toInt(), INK)
        // Iconic golden Daily Beacon globe on north roof edge
        c.ellipse(w / 2f, roofY + 12f, 16f, 16f, INK)
        c.ellipse(w / 2f, roofY + 12f, 14f, 14f, 0xFFFFB703.toInt())
        c.ellipse(w / 2f - 4f, roofY + 8f, 5f, 4f, 0xFFFFF3B0.toInt())
        c.hLine(w / 2 - 13, roofY + 12, 26, 0xFFD97706.toInt())

        // Limestone tower facade
        c.rectOutline(2, wallY, w - 4, wallH, 0xFFF3E9D2.toInt(), INK)
        c.rect(w - 11, wallY + 1, 8, wallH - 2, 0xFFDCD0B4.toInt())
        c.rectOutline(0, wallY - 3, w, 7, 0xFF37474F.toInt(), INK)

        // Giant clock face
        c.ellipse(w / 2f, wallY + 26f, 17f, 17f, INK)
        c.ellipse(w / 2f, wallY + 26f, 15f, 15f, 0xFFFFFFFF.toInt())
        c.ellipse(w / 2f, wallY + 26f, 13f, 13f, 0xFFFFFBEB.toInt())
        c.vLine(w / 2, wallY + 16, 11, INK)
        c.hLine(w / 2, wallY + 26, 9, 0xFFE63946.toInt())
        c.rect(w / 2 - 1, wallY + 25, 3, 3, INK)

        for (row in 0 until 3) {
            val wy = wallY + 50 + row * 20
            for (col in 0 until 4) {
                drawWindow(c, 14 + col * 24, wy, 14, 12, 0xFF1E3A5F.toInt(), 0xFFFFD23F.toInt(), lit = (row + col) % 2 == 0)
            }
        }
        c.rectOutline(w / 2 - 12, wallY + wallH - 22, 24, 21, 0xFF37474F.toInt(), INK)
        c.rect(w / 2 - 8, wallY + wallH - 18, 16, 12, 0xFF7DD3FC.toInt())
    }

    private fun drawObservatory(c: PixelCanvas, w: Int, depth: Int, wallH: Int, topPad: Int) {
        val roofY = topPad
        val wallY = topPad + depth

        c.rectOutline(4, roofY + 8, w - 8, depth - 8, 0xFFE2E8F0.toInt(), INK)
        c.rectOutline(10, roofY + 14, w - 20, depth - 20, 0xFFCBD5E1.toInt(), 0xFF94A3B8.toInt())
        // Iconic celestial dome
        c.ellipse(w / 2f, roofY + depth / 2f - 4f, 40f, 36f, INK)
        c.ellipse(w / 2f, roofY + depth / 2f - 4f, 38f, 34f, 0xFFF8FAFC.toInt())
        c.ellipse(w / 2f - 10f, roofY + depth / 2f - 14f, 12f, 8f, 0xFFFFFFFF.toInt())
        // Telescope slit
        c.rectOutline(w / 2 - 6, roofY + 8, 12, 54, 0xFF1B3B6F.toInt(), INK)
        c.rect(w / 2 - 3, roofY + 16, 6, 14, 0xFF38BDF8.toInt())

        // Base rotunda wall
        c.rectOutline(4, wallY, w - 8, wallH, 0xFFEDF2F7.toInt(), INK)
        c.rectOutline(2, wallY - 3, w - 4, 6, 0xFF2EC4B6.toInt(), INK)
        for (row in 0 until 2) {
            for (col in 0 until 3) {
                drawWindow(c, 18 + col * 32, wallY + 14 + row * 24, 18, 14, 0xFF1B3B6F.toInt(), 0xFF2EC4B6.toInt(), lit = row == 0)
            }
        }
        c.rectOutline(w / 2 - 11, wallY + wallH - 22, 22, 21, 0xFF1B3B6F.toInt(), INK)
        c.rect(w / 2 - 7, wallY + wallH - 18, 14, 11, 0xFFFFD23F.toInt())
    }

    private fun drawCityHall(c: PixelCanvas, w: Int, depth: Int, wallH: Int, topPad: Int) {
        val roofY = topPad
        val wallY = topPad + depth

        // Terracotta civic roof
        c.rectOutline(2, roofY, w - 4, depth, 0xFFE2E8F0.toInt(), INK)
        c.rectOutline(8, roofY + 6, w - 16, depth - 12, 0xFF2EC4B6.toInt(), 0xFF1D8A80.toInt())
        // Cupola skylight
        c.rectOutline(w / 2 - 20, roofY + depth / 2 - 14, 40, 28, 0xFFF8FAFC.toInt(), INK)
        c.rect(w / 2 - 14, roofY + depth / 2 - 8, 28, 16, 0xFFFFD23F.toInt())

        // Classic columned facade
        c.rectOutline(2, wallY, w - 4, wallH, 0xFFFAF3E0.toInt(), INK)
        c.rectOutline(0, wallY - 4, w, 8, 0xFF2EC4B6.toInt(), INK)
        // Grand white pillars
        for (i in 0 until 6) {
            val px = 14 + i * 26
            c.rectOutline(px, wallY + 8, 10, wallH - 16, 0xFFFFFFFF.toInt(), INK)
        }
        // Steps
        c.rectOutline(24, wallY + wallH - 8, w - 48, 8, 0xFFE2E8F0.toInt(), INK)
        c.hLine(25, wallY + wallH - 4, w - 50, 0xFFCBD5E1.toInt())
        // Central door
        c.rectOutline(w / 2 - 14, wallY + wallH - 30, 28, 22, 0xFF7C4A2D.toInt(), INK)
    }

    private fun drawGlassTower(c: PixelCanvas, w: Int, depth: Int, wallH: Int, topPad: Int) {
        val roofY = topPad
        val wallY = topPad + depth
        c.rectOutline(2, roofY, w - 4, depth, 0xFF94A3B8.toInt(), INK)
        c.rectOutline(6, roofY + 4, w - 12, depth - 8, 0xFF64748B.toInt(), INK)
        c.rectOutline(14, roofY + 14, 18, 14, 0xFFCBD5E1.toInt(), INK)
        c.rectOutline(w - 34, roofY + 26, 20, 20, 0xFF38BDF8.toInt(), INK)

        c.rectOutline(2, wallY, w - 4, wallH, 0xFF0E7490.toInt(), INK)
        c.rectOutline(1, wallY - 3, w - 2, 6, 0xFFCBD5E1.toInt(), INK)
        for (row in 0 until 5) {
            val wy = wallY + 10 + row * 19
            for (col in 0 until 4) {
                val wx = 9 + col * 20
                c.rectOutline(wx, wy, 16, 13, 0xFF38BDF8.toInt(), 0xFF155E75.toInt())
                c.hLine(wx + 2, wy + 2, 10, 0xFFBAE6FD.toInt())
                c.vLine(wx + 2, wy + 2, 6, 0xFFBAE6FD.toInt())
            }
        }
        c.rectOutline(w / 2 - 12, wallY + wallH - 18, 24, 17, 0xFF1E293B.toInt(), INK)
        c.rect(w / 2 - 9, wallY + wallH - 15, 18, 12, 0xFF7DD3FC.toInt())
    }

    private fun drawWindow(
        c: PixelCanvas,
        x: Int,
        y: Int,
        w: Int,
        h: Int,
        glass: Int,
        frame: Int,
        lit: Boolean
    ) {
        c.rectOutline(x, y, w, h, if (lit) 0xFFFFF3B0.toInt() else glass, INK)
        if (!lit) {
            c.hLine(x + 2, y + 2, (w - 5).coerceAtLeast(1), 0xFFBAE6FD.toInt())
        }
        c.hLine(x - 1, y + h, w + 2, frame)
    }

    private fun drawPixelStar(c: PixelCanvas, cx: Int, cy: Int, r: Int, color: Int) {
        for (y in -r..r) {
            for (x in -r..r) {
                val angle = kotlin.math.atan2(y.toDouble(), x.toDouble()) + Math.PI / 2.0
                val dist = kotlin.math.hypot(x.toDouble(), y.toDouble())
                val sector = Math.PI * 2.0 / 5.0
                val a = ((angle % sector) + sector) % sector
                val half = sector / 2.0
                val t = kotlin.math.abs(a - half) / half
                val inner = r * 0.44
                val outer = r.toDouble()
                val edge = inner + (outer - inner) * t
                if (dist <= edge) {
                    c.set(cx + x, cy + y, if (y < 0 && x < 2) 0xFFFFF08A.toInt() else color)
                }
            }
        }
    }

    private fun PixelCanvas.addPartialCapOutline(rx: Int, ry: Int, rw: Int, rh: Int) {
        val copy = pixels.copyOf()
        for (y in (ry - 1).coerceAtLeast(0)..(ry + rh).coerceAtMost(height - 1)) {
            for (x in (rx - 1).coerceAtLeast(0)..(rx + rw).coerceAtMost(width - 1)) {
                if ((copy[y * width + x] ushr 24) == 0) {
                    val hasN = (x > 0 && (copy[y * width + x - 1] ushr 24) > 200) ||
                        (x < width - 1 && (copy[y * width + x + 1] ushr 24) > 200) ||
                        (y > 0 && (copy[(y - 1) * width + x] ushr 24) > 200) ||
                        (y < height - 1 && (copy[(y + 1) * width + x] ushr 24) > 200)
                    if (hasN) pixels[y * width + x] = INK
                }
            }
        }
    }
}
