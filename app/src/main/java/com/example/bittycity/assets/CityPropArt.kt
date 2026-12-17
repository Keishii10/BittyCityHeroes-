package com.example.bittycity.assets

import android.graphics.Bitmap
import com.example.bittycity.model.PropType

object CityPropArt {
    fun buildAll(): Map<PropType, Bitmap> = PropType.entries.associateWith { buildProp(it) }

    private fun buildProp(type: PropType): Bitmap {
        val c = PixelCanvas(type.spriteW, type.spriteH)
        when (type) {
            PropType.OAK_TREE -> {
                c.rect(13, 24, 6, 13, 0xFF8C5630.toInt())
                c.rect(14, 24, 2, 13, 0xFFA96D42.toInt())
                c.ellipse(16f, 17f, 12f, 10f, 0xFF2F855A.toInt())
                c.ellipse(11f, 15f, 7f, 6f, 0xFF38A169.toInt())
                c.ellipse(21f, 15f, 7f, 6f, 0xFF38A169.toInt())
                c.ellipse(16f, 11f, 9f, 7f, 0xFF48BB78.toInt())
                c.ellipse(13f, 8f, 5f, 3f, 0xFF9AE6B4.toInt())
                c.addOutline(INK)
            }
            PropType.PINE_TREE -> {
                c.rect(11, 29, 4, 8, 0xFF7B4B2A.toInt())
                drawTriangle(c, 13, 3, 28, 10, 0xFF1E6049.toInt())
                drawTriangle(c, 13, 3, 22, 8, 0xFF2B7A5B.toInt())
                drawTriangle(c, 13, 2, 14, 6, 0xFF3E9C73.toInt())
                c.addOutline(INK)
            }
            PropType.CHERRY_TREE -> {
                c.rect(13, 24, 6, 13, 0xFF7C4A32.toInt())
                c.ellipse(16f, 17f, 12f, 10f, 0xFFF472B6.toInt())
                c.ellipse(11f, 14f, 7f, 6f, 0xFFF9A8D4.toInt())
                c.ellipse(21f, 15f, 7f, 6f, 0xFFF9A8D4.toInt())
                c.ellipse(16f, 11f, 9f, 7f, 0xFFFBCFE8.toInt())
                c.ellipse(14f, 8f, 4f, 3f, 0xFFFDF2F8.toInt())
                c.addOutline(INK)
            }
            PropType.STREETLAMP -> {
                c.rect(4, 27, 4, 3, 0xFF334155.toInt())
                c.rect(5, 10, 2, 18, 0xFF475569.toInt())
                c.rect(3, 5, 6, 6, 0xFFFEF08A.toInt())
                c.rect(2, 3, 8, 2, 0xFF1E293B.toInt())
                c.addOutline(INK)
            }
            PropType.BENCH -> {
                c.rect(3, 9, 2, 4, 0xFF334155.toInt())
                c.rect(19, 9, 2, 4, 0xFF334155.toInt())
                c.rect(2, 7, 20, 3, 0xFFB46936.toInt())
                c.rect(2, 3, 20, 3, 0xFFCC7C44.toInt())
                c.addOutline(INK)
            }
            PropType.HYDRANT -> {
                c.rect(3, 6, 6, 8, 0xFFE63946.toInt())
                c.rect(2, 8, 8, 2, 0xFFDC2626.toInt())
                c.rect(4, 3, 4, 3, 0xFFFF6B6B.toInt())
                c.set(5, 2, 0xFFF8FAFC.toInt())
                c.addOutline(INK)
            }
            PropType.MAILBOX -> {
                c.rect(3, 13, 2, 3, 0xFF1E3A8A.toInt())
                c.rect(7, 13, 2, 3, 0xFF1E3A8A.toInt())
                c.rect(2, 5, 8, 9, 0xFF2563EB.toInt())
                c.rect(3, 3, 6, 3, 0xFF3B82F6.toInt())
                c.rect(3, 7, 6, 2, 0xFFF8FAFC.toInt())
                c.addOutline(INK)
            }
            PropType.MARKET_STALL -> {
                c.rect(3, 15, 26, 9, 0xFFB46936.toInt())
                c.rect(5, 13, 6, 3, 0xFFFF6B35.toInt())
                c.rect(13, 13, 6, 3, 0xFF84CC16.toInt())
                c.rect(21, 13, 6, 3, 0xFFFFD23F.toInt())
                c.rect(4, 9, 2, 6, 0xFF78350F.toInt())
                c.rect(26, 9, 2, 6, 0xFF78350F.toInt())
                for (x in 2 until 30 step 4) {
                    c.rect(x, 3, 4, 7, if (((x - 2) / 4) % 2 == 0) 0xFFE63946.toInt() else 0xFFFFFFFF.toInt())
                }
                c.addOutline(INK)
            }
            PropType.PLANTER -> {
                c.rect(2, 9, 14, 5, 0xFFD97757.toInt())
                c.rect(3, 5, 12, 5, 0xFF38A169.toInt())
                c.rect(4, 4, 3, 3, 0xFFFFD23F.toInt())
                c.rect(8, 3, 3, 3, 0xFFFF758F.toInt())
                c.rect(12, 4, 3, 3, 0xFF7DD3FC.toInt())
                c.addOutline(INK)
            }
            PropType.FOUNTAIN -> {
                c.ellipse(24f, 22f, 21f, 11f, 0xFFE2E8F0.toInt())
                c.ellipse(24f, 20f, 18f, 8.5f, 0xFF38BDF8.toInt())
                c.ellipse(24f, 20f, 12f, 5.5f, 0xFF7DD3FC.toInt())
                c.rect(21, 9, 6, 12, 0xFFF1F5F9.toInt())
                c.ellipse(24f, 10f, 7f, 3.5f, 0xFFE2E8F0.toInt())
                c.ellipse(24f, 6f, 4f, 4f, 0xFFBAE6FD.toInt())
                c.set(24, 3, 0xFFFFFFFF.toInt())
                c.addOutline(INK)
            }
            PropType.STATUE -> {
                // Pedestal
                c.rect(4, 24, 16, 11, 0xFFE2E8F0.toInt())
                c.rect(6, 22, 12, 3, 0xFFF8FAFC.toInt())
                c.rect(8, 28, 8, 4, 0xFFCBD5E1.toInt())
                // Golden founder hero silhouette
                c.rect(9, 10, 6, 12, 0xFFFFD23F.toInt())
                c.ellipse(12f, 7f, 3.5f, 3.5f, 0xFFFFE066.toInt())
                // Raised fist & cape
                c.rect(14, 4, 2, 7, 0xFFFFD23F.toInt())
                c.rect(6, 11, 4, 10, 0xFFEAB308.toInt())
                c.addOutline(INK)
            }
            PropType.NEWSSTAND -> {
                c.rect(3, 10, 22, 12, 0xFF1E88E5.toInt())
                c.rect(6, 13, 16, 6, 0xFFFEF3C7.toInt())
                c.rect(2, 4, 24, 6, 0xFF1B3B6F.toInt())
                c.rect(6, 6, 16, 2, 0xFFFFD23F.toInt())
                c.addOutline(INK)
            }
            PropType.TRAFFIC_CONE -> {
                c.rect(2, 9, 6, 2, 0xFFFF6B35.toInt())
                c.rect(3, 6, 4, 3, 0xFFFF6B35.toInt())
                c.rect(3, 5, 4, 1, 0xFFFFFFFF.toInt())
                c.rect(4, 3, 2, 2, 0xFFFF6B35.toInt())
                c.addOutline(INK)
            }
        }
        return c.toBitmap()
    }

    private fun drawTriangle(c: PixelCanvas, cx: Int, topY: Int, bottomY: Int, halfW: Int, color: Int) {
        val h = (bottomY - topY).coerceAtLeast(1)
        for (y in topY..bottomY) {
            val t = (y - topY).toFloat() / h
            val hw = (halfW * t).toInt()
            c.hLine(cx - hw, y, hw * 2 + 1, color)
        }
    }
}
