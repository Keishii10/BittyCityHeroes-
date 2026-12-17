package com.example.bittycity.character

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.bittycity.assets.INK
import com.example.bittycity.assets.PixelCanvas
import com.example.bittycity.assets.shade
import com.example.bittycity.model.AccessoryStyle
import com.example.bittycity.model.BodyConfig
import com.example.bittycity.model.BottomStyle
import com.example.bittycity.model.CapeStyle
import com.example.bittycity.model.EyeStyle
import com.example.bittycity.model.GenderPresentation
import com.example.bittycity.model.GloveStyle
import com.example.bittycity.model.HairStyle
import com.example.bittycity.model.HeadwearStyle
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.OutfitConfig
import com.example.bittycity.model.PixelEdits
import com.example.bittycity.model.PreviewPose
import com.example.bittycity.model.SPRITE_SIZE
import com.example.bittycity.model.ShoeStyle
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.model.TopStyle
import com.example.bittycity.model.TRANSPARENT_CUTOUT_ARGB

/**
 * Modular 24x24 pixel-art hero rasterizer with LRU bitmap caching.
 * Composites body silhouette, all 8 clothing categories, crisp dark comic outline,
 * and sparse player-painted pixel overrides without modifying any source assets.
 */
object HeroSpriteRenderer {
    private val cache = LruCache<String, ImageBitmap>(192)

    fun getSprite(
        hero: HeroProfile,
        facing: SpriteFacing,
        pose: PreviewPose = PreviewPose.IDLE,
        frame: Int = 0
    ): ImageBitmap {
        val f = frame and 3
        val key = "${hero.id}_${hero.revision}_${facing.key}_${pose.name}_$f"
        cache.get(key)?.let { return it }
        val bmp = renderBitmap(hero, facing, pose, f, applyEdits = true).asImageBitmap()
        cache.put(key, bmp)
        return bmp
    }

    fun renderBasePixels(hero: HeroProfile, facing: SpriteFacing): IntArray {
        val canvas = renderToCanvas(hero, facing, PreviewPose.IDLE, 0, applyEdits = false)
        return canvas.pixels
    }

    fun renderCompositePixels(hero: HeroProfile, facing: SpriteFacing): IntArray {
        val canvas = renderToCanvas(hero, facing, PreviewPose.IDLE, 0, applyEdits = true)
        return canvas.pixels
    }

    fun renderBitmap(
        hero: HeroProfile,
        facing: SpriteFacing,
        pose: PreviewPose = PreviewPose.IDLE,
        frame: Int = 0,
        applyEdits: Boolean = true
    ): Bitmap = renderToCanvas(hero, facing, pose, frame, applyEdits).toBitmap()

    private fun renderToCanvas(
        hero: HeroProfile,
        facing: SpriteFacing,
        pose: PreviewPose,
        frame: Int,
        applyEdits: Boolean
    ): PixelCanvas {
        val c = PixelCanvas(SPRITE_SIZE, SPRITE_SIZE)
        val m = HeroPixelMetrics.forBody(hero.body)
        val b = hero.body
        val o = hero.outfit

        val bobY = when (pose) {
            PreviewPose.IDLE -> if (frame == 2) -1 else 0
            PreviewPose.WALK -> if (frame == 1 || frame == 3) -1 else 0
            PreviewPose.FLY -> 0
        }
        val stride = when (pose) {
            PreviewPose.WALK -> when (frame) {
                1 -> 1
                3 -> -1
                else -> 0
            }
            else -> 0
        }
        val isFlying = pose == PreviewPose.FLY
        val capeFlutter = if (isFlying || pose == PreviewPose.WALK) (if (frame % 2 == 0) 0 else 1) else 0

        // 1. Back cape / wings (behind body on FRONT & SIDE)
        if (facing != SpriteFacing.BACK && o.capeStyle != CapeStyle.NONE) {
            drawCape(c, m, o, facing, bobY, capeFlutter, isFlying, inFront = false)
        }

        // 2. Back hair behind head/torso on FRONT
        if (facing == SpriteFacing.FRONT) {
            drawHairBack(c, m, o, bobY)
        }

        // 3. Legs, bottoms, shoes
        drawLegsAndShoes(c, m, b, o, facing, bobY, stride, isFlying)

        // 4. Torso, tops
        drawTorsoAndTop(c, m, b, o, facing, bobY)

        // 5. Arms & gloves
        drawArmsAndGloves(c, m, b, o, facing, bobY, stride, isFlying)

        // 6. Accessories on body (belt, emblem, pauldrons, backpack)
        drawBodyAccessory(c, m, o, facing, bobY)

        // 7. Head, face, eyes
        drawHeadAndFace(c, m, b, facing, bobY)

        // 8. Front/back/side hair
        drawHair(c, m, o, facing, bobY)

        // 9. Headwear (mask, cowl, visor, cap, beanie, tiara) & glasses
        drawHeadwear(c, m, o, facing, bobY)
        if (o.accessoryStyle == AccessoryStyle.GLASSES && facing != SpriteFacing.BACK) {
            drawGlasses(c, m, o.accessoryColor, facing, bobY)
        }

        // 10. Cape on top when viewing BACK
        if (facing == SpriteFacing.BACK && o.capeStyle != CapeStyle.NONE) {
            drawCape(c, m, o, facing, bobY, capeFlutter, isFlying, inFront = true)
        }

        // 11. Crisp 1px comic-book dark plum-black outline matching Kenney sprite style
        c.addOutline(INK)

        // 12. Apply sparse player-painted pixel overrides (never mutating base logic)
        if (applyEdits) {
            val edits = hero.pixelEdits.forFacing(facing)
            for ((key, argb) in edits) {
                val x = PixelEdits.xOf(key)
                val y = PixelEdits.yOf(key) + bobY
                if (x in 0 until SPRITE_SIZE && y in 0 until SPRITE_SIZE) {
                    c.set(x, y, if (argb == TRANSPARENT_CUTOUT_ARGB) 0 else argb)
                }
            }
        }
        return c
    }

    private fun PixelCanvas.sym(halfW: Int, y: Int, color: Int) {
        if (halfW <= 0) return
        hLine(12 - halfW, y, halfW * 2, color)
    }

    private fun drawCape(
        c: PixelCanvas,
        m: HeroPixelMetrics,
        o: OutfitConfig,
        facing: SpriteFacing,
        bobY: Int,
        flutter: Int,
        isFlying: Boolean,
        inFront: Boolean
    ) {
        val col = o.capeColor
        val dark = shade(col, 0.78f)
        val trim = o.capeAccent
        val topY = m.torsoTop + bobY
        when (o.capeStyle) {
            CapeStyle.NONE -> Unit
            CapeStyle.CLASSIC, CapeStyle.HIGH_COLLAR -> {
                val botY = (if (isFlying) 20 else 21) + bobY
                if (facing == SpriteFacing.SIDE) {
                    val reach = (if (isFlying) 6 else 4) + flutter
                    for (y in topY..botY) {
                        val t = (y - topY).toFloat() / (botY - topY).coerceAtLeast(1)
                        val left = (11 - m.sideTorsoHalfW - (reach * t).toInt()).coerceAtLeast(1)
                        val right = 11 - m.sideTorsoHalfW + 1
                        c.hLine(left, y, (right - left + 1).coerceAtLeast(1), if (y == botY) trim else if ((y + flutter) % 3 == 0) dark else col)
                    }
                    if (o.capeStyle == CapeStyle.HIGH_COLLAR) {
                        c.rect(10 - m.sideTorsoHalfW, topY - 3, 2, 4, trim)
                    }
                } else {
                    val baseHw = m.shoulderHalfW + 1
                    val flare = (if (isFlying) 3 else 1) + flutter
                    for (y in topY..botY) {
                        val t = (y - topY).toFloat() / (botY - topY).coerceAtLeast(1)
                        val hw = (baseHw + (flare * t).toInt()).coerceAtMost(9)
                        val rowCol = if (y == botY) trim else if (inFront && (y % 4 == 0)) dark else col
                        c.sym(hw, y, rowCol)
                        if (inFront && hw >= 3) {
                            c.set(12 - hw + 1, y, dark)
                            c.set(11 + hw - 1, y, shade(col, 1.12f))
                        }
                    }
                    if (o.capeStyle == CapeStyle.HIGH_COLLAR) {
                        c.rect(12 - baseHw - 1, topY - 3, 2, 4, col)
                        c.rect(11 + baseHw, topY - 3, 2, 4, col)
                        c.set(12 - baseHw - 1, topY - 3, trim)
                        c.set(11 + baseHw + 1, topY - 3, trim)
                    }
                }
            }
            CapeStyle.SHORT -> {
                val botY = m.torsoBottom + bobY
                if (facing == SpriteFacing.SIDE) {
                    c.rect(10 - m.sideTorsoHalfW - 2 - flutter, topY, 4 + flutter, botY - topY + 1, col)
                    c.hLine(10 - m.sideTorsoHalfW - 2 - flutter, botY, 4 + flutter, trim)
                } else {
                    for (y in topY..botY) {
                        val hw = (m.shoulderHalfW + 1 + if (y > topY + 2) 1 else 0).coerceAtMost(8)
                        c.sym(hw, y, if (y == botY) trim else col)
                    }
                }
            }
            CapeStyle.SCARF -> {
                if (facing == SpriteFacing.SIDE) {
                    c.rect(10 - m.sideTorsoHalfW - 3 - flutter, topY + 1, 5 + flutter, 3, col)
                    c.hLine(10 - m.sideTorsoHalfW - 3 - flutter, topY + 2, 4, trim)
                } else {
                    c.sym(m.shoulderHalfW + 1, topY, col)
                    c.rect(12 + m.shoulderHalfW - 1, topY, 3 + flutter, 5, col)
                    c.hLine(12 + m.shoulderHalfW - 1, topY + 3, 3 + flutter, trim)
                }
            }
            CapeStyle.JET_WINGS -> {
                val spread = (if (isFlying) 4 else 2) + flutter
                if (facing == SpriteFacing.SIDE) {
                    val left = (9 - m.sideTorsoHalfW - spread).coerceAtLeast(1)
                    c.rect(left, topY - 1, spread + 2, 6, col)
                    c.rect(left, topY + 4, spread, 3, trim)
                } else {
                    val hw = (m.shoulderHalfW + 2 + spread).coerceAtMost(10)
                    c.sym(hw, topY, col)
                    c.sym(hw, topY + 1, col)
                    c.sym((hw - 1).coerceAtLeast(3), topY + 2, col)
                    c.sym((hw - 2).coerceAtLeast(3), topY + 3, trim)
                    if (isFlying) {
                        c.set(12 - hw + 1, topY + 2, 0xFF38BDF8.toInt())
                        c.set(11 + hw - 1, topY + 2, 0xFF38BDF8.toInt())
                    }
                }
            }
        }
    }

    private fun drawLegsAndShoes(
        c: PixelCanvas,
        m: HeroPixelMetrics,
        b: BodyConfig,
        o: OutfitConfig,
        facing: SpriteFacing,
        bobY: Int,
        stride: Int,
        isFlying: Boolean
    ) {
        val skin = b.skinColor
        val pants = o.bottomColor
        val pantsDark = shade(pants, 0.8f)
        val shoe = o.shoeColor
        val shoeDark = shade(shoe, 0.78f)
        val bootTopY = when (o.shoeStyle) {
            ShoeStyle.TALL_BOOTS, ShoeStyle.SABATONS -> m.legBottom - 2
            ShoeStyle.ANKLE_BOOTS, ShoeStyle.WRAPS -> m.legBottom - 1
            ShoeStyle.SNEAKERS, ShoeStyle.LOAFERS -> m.legBottom
        }
        val shortsEnd = m.legTop + 1

        if (facing == SpriteFacing.SIDE) {
            val leftOff = if (isFlying) -1 else -stride
            val rightOff = if (isFlying) 1 else stride
            for (y in m.legTop..m.legBottom) {
                val py = y + bobY - if (isFlying && y == m.legBottom) 1 else 0
                val isShoe = y >= bootTopY
                val isBare = o.bottomStyle == BottomStyle.SHORTS && y > shortsEnd && !isShoe
                val backCol = when {
                    isShoe -> shoeDark
                    isBare -> shade(skin, 0.85f)
                    else -> pantsDark
                }
                val frontCol = when {
                    isShoe -> shoe
                    isBare -> skin
                    else -> pants
                }
                c.hLine(11 + leftOff, py, m.legWidth.coerceAtMost(2), backCol)
                c.hLine(12 + rightOff, py, m.legWidth.coerceAtMost(2), frontCol)
            }
            if (o.bottomStyle == BottomStyle.SKIRT) {
                c.rect(12 - m.sideTorsoHalfW - 1, m.legTop + bobY, m.sideTorsoHalfW * 2 + 2, 3, pants)
            }
        } else {
            val lx = 12 - m.legOuterHalfW
            val rx = 12 + m.legOuterHalfW - m.legWidth
            val lLift = if (stride > 0) -1 else 0
            val rLift = if (stride < 0 || isFlying) -1 else 0
            for (y in m.legTop..m.legBottom) {
                val isShoe = y >= bootTopY
                val isBare = (o.bottomStyle == BottomStyle.SHORTS || o.bottomStyle == BottomStyle.SKIRT) && y > shortsEnd && !isShoe
                val col = when {
                    isShoe -> shoe
                    isBare -> skin
                    o.bottomStyle == BottomStyle.GREAVES && y == m.legTop + 2 -> shade(pants, 1.25f)
                    else -> pants
                }
                c.hLine(lx, y + bobY + lLift, m.legWidth, col)
                c.hLine(rx, y + bobY + rLift, m.legWidth, col)
                if (isShoe && o.shoeStyle == ShoeStyle.SNEAKERS) {
                    c.hLine(lx, y + bobY + lLift, m.legWidth, 0xFFF8FAFC.toInt())
                    c.set(lx, y + bobY + lLift, shoe)
                    c.hLine(rx, y + bobY + rLift, m.legWidth, 0xFFF8FAFC.toInt())
                    c.set(rx + m.legWidth - 1, y + bobY + rLift, shoe)
                }
                if (o.bottomStyle == BottomStyle.CARGO && y == m.legTop + 2) {
                    c.set(lx, y + bobY + lLift, pantsDark)
                    c.set(rx + m.legWidth - 1, y + bobY + rLift, pantsDark)
                }
            }
            if (o.bottomStyle == BottomStyle.SKIRT) {
                c.sym(m.hipHalfW, m.legTop + bobY, pants)
                c.sym((m.hipHalfW + 1).coerceAtMost(6), m.legTop + 1 + bobY, pants)
                c.sym((m.hipHalfW + 1).coerceAtMost(6), m.legTop + 2 + bobY, pantsDark)
            } else {
                // Crotch seam / hero briefs
                val briefCol = if (o.bottomStyle == BottomStyle.TIGHTS) shade(o.topAccent, 0.95f) else pants
                c.sym(m.legOuterHalfW, m.legTop + bobY, briefCol)
            }
        }
    }

    private fun drawTorsoAndTop(
        c: PixelCanvas,
        m: HeroPixelMetrics,
        b: BodyConfig,
        o: OutfitConfig,
        facing: SpriteFacing,
        bobY: Int
    ) {
        val top = o.topColor
        val dark = shade(top, 0.8f)
        val light = shade(top, 1.15f)
        val accent = o.topAccent

        for (y in m.torsoTop..m.torsoBottom) {
            val py = y + bobY
            val hw = if (facing == SpriteFacing.SIDE) m.sideTorsoHalfW else m.torsoHalfWAt(y)
            val rowCol = when {
                y == m.torsoBottom -> dark
                y == m.torsoTop -> light
                else -> top
            }
            c.sym(hw, py, rowCol)

            if (facing == SpriteFacing.FRONT) {
                // Subtle neckline & chest styling by presentation and top type
                if (y == m.torsoTop && o.topStyle in listOf(TopStyle.TEE, TopStyle.TANK)) {
                    c.sym(1, py, b.skinColor)
                }
                when (o.topStyle) {
                    TopStyle.JACKET, TopStyle.VEST -> {
                        c.sym(1, py, accent)
                    }
                    TopStyle.HOODIE -> {
                        if (y == m.torsoTop) c.sym(hw.coerceAtMost(3), py, shade(top, 0.72f))
                        if (y == m.torsoBottom - 1) c.sym((hw - 1).coerceAtLeast(1), py, accent)
                    }
                    TopStyle.ARMOR -> {
                        if (y == m.torsoTop + 1 || y == m.torsoBottom - 1) c.sym(hw, py, accent)
                        c.set(12 - hw, py, dark)
                        c.set(11 + hw, py, light)
                    }
                    TopStyle.BODYSUIT -> {
                        if (y == m.torsoBottom) c.sym(hw, py, accent)
                    }
                    TopStyle.TEE, TopStyle.TANK -> Unit
                }
                if (b.presentation == GenderPresentation.FEMININE && y == m.torsoTop + 2 && hw >= 3) {
                    c.set(12 - hw + 1, py, dark)
                    c.set(11 + hw - 1, py, dark)
                }
                if (b.presentation == GenderPresentation.MASCULINE && y == m.torsoTop + 1 && hw >= 3) {
                    c.set(12 - hw + 1, py, light)
                    c.set(11 + hw - 1, py, light)
                }
            }
        }
        // Scarf/hood collar on front
        if (o.capeStyle == CapeStyle.SCARF && facing != SpriteFacing.SIDE) {
            c.sym(m.shoulderHalfW, m.torsoTop + bobY, o.capeColor)
            c.set(11, m.torsoTop + bobY, o.capeAccent)
        }
    }

    private fun drawArmsAndGloves(
        c: PixelCanvas,
        m: HeroPixelMetrics,
        b: BodyConfig,
        o: OutfitConfig,
        facing: SpriteFacing,
        bobY: Int,
        stride: Int,
        isFlying: Boolean
    ) {
        val skin = b.skinColor
        val sleeve = when (o.topStyle) {
            TopStyle.TANK, TopStyle.VEST -> skin
            else -> o.topColor
        }
        val sleeveEnd = when (o.topStyle) {
            TopStyle.TEE -> m.torsoTop + 2
            TopStyle.TANK, TopStyle.VEST -> m.torsoTop
            else -> m.armBottom - 2
        }
        val gloveStart = when (o.gloveStyle) {
            GloveStyle.NONE -> 99
            GloveStyle.FINGERLESS -> m.armBottom - 1
            GloveStyle.BRACERS -> m.armBottom - 2
            GloveStyle.SHORT -> m.armBottom - 1
            GloveStyle.GAUNTLETS -> m.armBottom - 3
            GloveStyle.TECH_CUFFS -> m.armBottom - 2
        }

        if (facing == SpriteFacing.SIDE) {
            val swing = if (isFlying) -1 else stride
            for (y in m.torsoTop..m.armBottom) {
                val col = armColorAt(y, m.armBottom, skin, sleeve, sleeveEnd, gloveStart, o)
                c.hLine(11 + swing, y + bobY, m.armWidth.coerceAtMost(2), col)
            }
        } else {
            val lx = (12 - m.shoulderHalfW - m.armWidth).coerceAtLeast(1)
            val rx = (12 + m.shoulderHalfW).coerceAtMost(SPRITE_SIZE - 1 - m.armWidth)
            for (y in m.torsoTop..m.armBottom) {
                val col = armColorAt(y, m.armBottom, skin, sleeve, sleeveEnd, gloveStart, o)
                val lOff = if (isFlying) 0 else -stride.coerceAtMost(0)
                val rOff = if (isFlying) -1 else stride.coerceAtLeast(0)
                c.hLine(lx, (y + bobY - lOff).coerceIn(1, 22), m.armWidth, col)
                c.hLine(rx, (y + bobY + rOff).coerceIn(1, 22), m.armWidth, col)
            }
            // Superhero raised fist when flying!
            if (isFlying && facing == SpriteFacing.FRONT) {
                c.rect(rx, (m.torsoTop - 3 + bobY).coerceAtLeast(1), m.armWidth, 3, if (o.gloveStyle == GloveStyle.NONE) skin else o.gloveColor)
            }
        }
    }

    private fun armColorAt(
        y: Int,
        armBottom: Int,
        skin: Int,
        sleeve: Int,
        sleeveEnd: Int,
        gloveStart: Int,
        o: OutfitConfig
    ): Int {
        if (y >= gloveStart) {
            if (o.gloveStyle == GloveStyle.FINGERLESS && y == armBottom) return skin
            if (o.gloveStyle == GloveStyle.BRACERS && y == armBottom) return skin
            return o.gloveColor
        }
        return if (y <= sleeveEnd) sleeve else skin
    }

    private fun drawBodyAccessory(
        c: PixelCanvas,
        m: HeroPixelMetrics,
        o: OutfitConfig,
        facing: SpriteFacing,
        bobY: Int
    ) {
        val col = o.accessoryColor
        when (o.accessoryStyle) {
            AccessoryStyle.NONE, AccessoryStyle.GLASSES -> Unit
            AccessoryStyle.UTILITY_BELT -> {
                val hw = if (facing == SpriteFacing.SIDE) m.sideTorsoHalfW else m.torsoHalfWAt(m.torsoBottom)
                c.sym(hw, m.torsoBottom + bobY, col)
                c.sym(1, m.torsoBottom + bobY, 0xFFF8FAFC.toInt())
            }
            AccessoryStyle.STAR_EMBLEM -> if (facing == SpriteFacing.FRONT) {
                val cy = m.torsoTop + 2 + bobY
                c.set(11, cy, col)
                c.set(12, cy, col)
                c.set(11, cy - 1, col)
                c.set(12, cy + 1, col)
                c.set(10, cy, col)
                c.set(13, cy, col)
            }
            AccessoryStyle.BOLT_EMBLEM -> if (facing == SpriteFacing.FRONT) {
                val cy = m.torsoTop + 1 + bobY
                c.set(12, cy, col)
                c.set(11, cy + 1, col)
                c.set(12, cy + 1, col)
                c.set(11, cy + 2, col)
            }
            AccessoryStyle.PAULDRONS -> if (facing != SpriteFacing.SIDE) {
                c.rect(12 - m.shoulderHalfW - m.armWidth, m.torsoTop + bobY, m.armWidth + 1, 2, col)
                c.rect(11 + m.shoulderHalfW, m.torsoTop + bobY, m.armWidth + 1, 2, col)
            } else {
                c.rect(10, m.torsoTop + bobY, 4, 2, col)
            }
            AccessoryStyle.BACKPACK -> when (facing) {
                SpriteFacing.BACK -> c.rect(9, m.torsoTop + 1 + bobY, 6, 5, col)
                SpriteFacing.SIDE -> c.rect(10 - m.sideTorsoHalfW - 2, m.torsoTop + 1 + bobY, 3, 5, col)
                SpriteFacing.FRONT -> Unit
            }
        }
    }

    private fun drawHeadAndFace(
        c: PixelCanvas,
        m: HeroPixelMetrics,
        b: BodyConfig,
        facing: SpriteFacing,
        bobY: Int
    ) {
        val skin = b.skinColor
        val skinShade = shade(skin, 0.88f)
        val hw = if (facing == SpriteFacing.SIDE) m.sideHeadHalfW else m.headHalfW

        for (y in m.headTop..m.headBottom) {
            val trim = if (y == m.headTop || y == m.headBottom) 1 else 0
            c.sym((hw - trim).coerceAtLeast(2), y + bobY, if (y == m.headBottom) skinShade else skin)
        }

        if (facing == SpriteFacing.BACK) return

        val eyeY = m.eyeY + bobY
        val eyeCol = if (b.eyeStyle == EyeStyle.GLOW) b.eyeColor else INK
        val irisCol = b.eyeColor

        if (facing == SpriteFacing.SIDE) {
            val ex = 11 + hw - 1
            if (b.eyeStyle == EyeStyle.CHEERFUL) {
                c.hLine(ex - 1, eyeY, 2, INK)
            } else {
                c.set(ex, eyeY, eyeCol)
                c.set(ex, eyeY + 1, if (b.eyeStyle == EyeStyle.GLOW) 0xFFFFFFFF.toInt() else irisCol)
            }
            c.set(ex, eyeY + 2, 0xFFF472B6.toInt())
        } else {
            val lx = 12 - (hw - 1).coerceAtLeast(2)
            val rx = 11 + (hw - 1).coerceAtLeast(2)
            when (b.eyeStyle) {
                EyeStyle.BRIGHT -> {
                    c.set(lx, eyeY, eyeCol); c.set(lx, eyeY + 1, irisCol)
                    c.set(rx, eyeY, eyeCol); c.set(rx, eyeY + 1, irisCol)
                }
                EyeStyle.DETERMINED -> {
                    c.set(lx, eyeY + 1, eyeCol); c.set(lx, eyeY, INK); c.set(lx + 1, eyeY + 1, irisCol)
                    c.set(rx, eyeY + 1, eyeCol); c.set(rx, eyeY, INK); c.set(rx - 1, eyeY + 1, irisCol)
                }
                EyeStyle.CHEERFUL -> {
                    c.hLine(lx, eyeY + 1, 2, INK)
                    c.hLine(rx - 1, eyeY + 1, 2, INK)
                }
                EyeStyle.GLOW -> {
                    c.rect(lx, eyeY, 2, 2, irisCol)
                    c.rect(rx - 1, eyeY, 2, 2, irisCol)
                    c.set(lx, eyeY, 0xFFFFFFFF.toInt())
                    c.set(rx - 1, eyeY, 0xFFFFFFFF.toInt())
                }
                EyeStyle.WINK -> {
                    c.set(lx, eyeY, eyeCol); c.set(lx, eyeY + 1, irisCol)
                    c.hLine(rx - 1, eyeY + 1, 2, INK)
                }
            }
            if (b.presentation == GenderPresentation.FEMININE) {
                c.set(lx - 1, eyeY, INK)
                c.set(rx + 1, eyeY, INK)
            }
            // Rosy tiny cheeks & friendly smile
            c.set(lx - 1, eyeY + 2, shade(skin, 0.92f))
            c.set(rx + 1, eyeY + 2, shade(skin, 0.92f))
            c.sym(1, m.headBottom - 1 + bobY, shade(skin, 0.65f))
        }
    }

    private fun drawHairBack(c: PixelCanvas, m: HeroPixelMetrics, o: OutfitConfig, bobY: Int) {
        val col = shade(o.hairColor, 0.8f)
        when (o.hairStyle) {
            HairStyle.LONG -> {
                c.rect(12 - m.headHalfW - 1, m.headTop + 3 + bobY, (m.headHalfW + 1) * 2, 11, col)
            }
            HairStyle.BOB -> {
                c.rect(12 - m.headHalfW - 1, m.headTop + 3 + bobY, (m.headHalfW + 1) * 2, 6, col)
            }
            HairStyle.PONYTAIL -> {
                c.rect(10, m.headTop + 2 + bobY, 4, 8, col)
            }
            HairStyle.AFRO -> {
                c.ellipse(12f, (m.headTop + 2 + bobY).toFloat(), m.headHalfW + 2.4f, 4.4f, o.hairColor)
                c.ellipse(11f, (m.headTop + bobY).toFloat(), m.headHalfW * 0.7f, 2.0f, shade(o.hairColor, 1.2f))
            }
            else -> Unit
        }
    }

    private fun drawHair(c: PixelCanvas, m: HeroPixelMetrics, o: OutfitConfig, facing: SpriteFacing, bobY: Int) {
        if (o.hairStyle == HairStyle.NONE || o.headwearStyle == HeadwearStyle.FULL_COWL) return
        val col = o.hairColor
        val hi = shade(col, 1.2f)
        val hw = if (facing == SpriteFacing.SIDE) m.sideHeadHalfW else m.headHalfW
        val top = m.headTop + bobY

        // Top crown cap
        c.sym(hw, top, col)
        c.sym((hw - 1).coerceAtLeast(2), top - 1, hi)
        if (facing == SpriteFacing.BACK) {
            for (y in m.headTop..m.headBottom) {
                val trim = if (y == m.headTop) 1 else 0
                c.sym((hw - trim).coerceAtLeast(2), y + bobY, if (y == m.headTop + 1) hi else col)
            }
        } else {
            // Side bangs
            c.vLine(12 - hw, top, 3, col)
            if (facing == SpriteFacing.FRONT) {
                c.vLine(11 + hw, top, 3, col)
                c.sym((hw - 1).coerceAtLeast(1), top + 1, col)
            } else {
                // Side view back of head covered
                c.rect(12 - hw, top, hw, m.headBottom - m.headTop, col)
            }
        }

        when (o.hairStyle) {
            HairStyle.SPIKY -> {
                c.set(10, top - 2, hi)
                c.set(12, top - 2, col)
                c.set(14, top - 2, hi)
                c.set(11, top - 1, col)
                c.set(13, top - 1, col)
            }
            HairStyle.AFRO -> {
                if (facing == SpriteFacing.BACK) {
                    c.ellipse(12f, (top + 2).toFloat(), hw + 2.4f, 4.4f, col)
                    c.ellipse(11f, top.toFloat(), hw * 0.7f, 2f, hi)
                } else {
                    c.ellipse(12f, (top - 0.5f), hw + 1.8f, 2.2f, col)
                    c.ellipse(11f, (top - 1.5f), hw * 0.65f, 1.2f, hi)
                    if (facing == SpriteFacing.SIDE) {
                        c.ellipse((12 - hw - 1).toFloat(), (top + 2).toFloat(), 2.2f, 3.0f, col)
                    } else {
                        c.sym(hw, top + 1, col)
                    }
                }
            }
            HairStyle.TWIN_PUFFS -> {
                c.ellipse((12 - hw - 1).toFloat(), (top + 1).toFloat(), 2.6f, 2.6f, col)
                c.ellipse((11 + hw + 1).toFloat(), (top + 1).toFloat(), 2.6f, 2.6f, col)
                c.set(12 - hw - 2, top, hi)
                c.set(11 + hw + 1, top, hi)
            }
            HairStyle.PONYTAIL -> when (facing) {
                SpriteFacing.SIDE -> {
                    c.rect(12 - hw - 3, top + 1, 3, 2, col)
                    c.rect(12 - hw - 4, top + 3, 3, 4, col)
                }
                SpriteFacing.BACK -> c.rect(10, top + 5, 4, 5, col)
                SpriteFacing.FRONT -> c.set(11 + hw, top - 1, hi)
            }
            HairStyle.LONG -> when (facing) {
                SpriteFacing.SIDE -> c.rect(12 - hw - 1, top + 2, 3, 9, col)
                SpriteFacing.BACK -> c.rect(12 - hw - 1, top + 3, (hw + 1) * 2, 10, col)
                SpriteFacing.FRONT -> {
                    c.rect(12 - hw - 1, top + 2, 2, 9, col)
                    c.rect(11 + hw, top + 2, 2, 9, col)
                }
            }
            HairStyle.BOB -> {
                c.rect(12 - hw - 1, top + 2, 2, 5, col)
                if (facing != SpriteFacing.SIDE) c.rect(11 + hw, top + 2, 2, 5, col)
            }
            HairStyle.SHORT, HairStyle.NONE -> Unit
        }
    }

    private fun drawHeadwear(c: PixelCanvas, m: HeroPixelMetrics, o: OutfitConfig, facing: SpriteFacing, bobY: Int) {
        val col = o.headwearColor
        val acc = o.headwearAccent
        val hw = if (facing == SpriteFacing.SIDE) m.sideHeadHalfW else m.headHalfW
        val top = m.headTop + bobY
        val eyeY = m.eyeY + bobY

        when (o.headwearStyle) {
            HeadwearStyle.NONE -> Unit
            HeadwearStyle.DOMINO_MASK -> if (facing != SpriteFacing.BACK) {
                if (facing == SpriteFacing.SIDE) {
                    c.rect(12 - hw, eyeY, hw * 2, 2, col)
                    c.set(11 + hw - 1, eyeY, 0xFFFFFFFF.toInt())
                } else {
                    c.sym(hw, eyeY, col)
                    c.sym(hw, eyeY + 1, col)
                    val lx = 12 - (hw - 1).coerceAtLeast(2)
                    val rx = 11 + (hw - 1).coerceAtLeast(2)
                    c.set(lx, eyeY, 0xFFFFFFFF.toInt())
                    c.set(rx, eyeY, 0xFFFFFFFF.toInt())
                }
            }
            HeadwearStyle.FULL_COWL -> {
                for (y in m.headTop..m.headBottom) {
                    val trim = if (y == m.headTop) 1 else 0
                    c.sym((hw - trim).coerceAtLeast(2), y + bobY, col)
                }
                if (facing == SpriteFacing.FRONT) {
                    c.sym(1, m.headBottom - 1 + bobY, 0xFFF2C29B.toInt())
                    c.sym(1, m.headBottom + bobY, 0xFFF2C29B.toInt())
                    val lx = 12 - (hw - 1).coerceAtLeast(2)
                    val rx = 11 + (hw - 1).coerceAtLeast(2)
                    c.set(lx, eyeY, acc); c.set(lx + 1, eyeY, acc)
                    c.set(rx, eyeY, acc); c.set(rx - 1, eyeY, acc)
                } else if (facing == SpriteFacing.SIDE) {
                    c.set(11 + hw - 1, eyeY, acc)
                }
                // Classic mini hero cowl fins/ears
                c.set(12 - hw + 1, top - 1, acc)
                c.set(11 + hw - 1, top - 1, acc)
            }
            HeadwearStyle.VISOR -> if (facing != SpriteFacing.BACK) {
                c.sym(hw, eyeY, col)
                c.sym(hw, eyeY + 1, col)
                c.sym((hw - 1).coerceAtLeast(1), eyeY, acc)
            } else {
                c.sym(hw, eyeY, shade(col, 0.7f))
            }
            HeadwearStyle.CAP -> {
                c.sym(hw, top, col)
                c.sym((hw - 1).coerceAtLeast(2), top - 1, col)
                if (facing == SpriteFacing.SIDE) {
                    c.hLine(12, top + 1, hw + 2, acc)
                } else if (facing == SpriteFacing.FRONT) {
                    c.sym(hw, top + 1, acc)
                    c.sym(1, top - 1, acc)
                }
            }
            HeadwearStyle.BEANIE -> {
                c.sym(hw, top, col)
                c.sym(hw, top - 1, col)
                c.sym((hw - 1).coerceAtLeast(2), top - 2, col)
                c.sym(hw, top + 1, acc)
                c.sym(1, top - 3, acc)
            }
            HeadwearStyle.TIARA -> {
                c.sym(hw, top, col)
                c.set(11, top - 1, col); c.set(12, top - 1, col)
                c.set(12 - hw + 1, top - 1, col)
                c.set(11 + hw - 1, top - 1, col)
                if (facing == SpriteFacing.FRONT) {
                    c.set(11, top, acc); c.set(12, top, acc)
                }
            }
        }
    }

    private fun drawGlasses(c: PixelCanvas, m: HeroPixelMetrics, color: Int, facing: SpriteFacing, bobY: Int) {
        val eyeY = m.eyeY + bobY
        if (facing == SpriteFacing.SIDE) {
            c.rect(12, eyeY, 3, 2, color)
        } else {
            c.hLine(8, eyeY, 3, color)
            c.hLine(13, eyeY, 3, color)
            c.hLine(11, eyeY, 2, color)
        }
    }
}
