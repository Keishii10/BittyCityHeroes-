package com.example.bittycity.character

import com.example.bittycity.model.BodyConfig
import com.example.bittycity.model.BodyShape

/**
 * Anatomical metrics on the symmetric 24x24 pixel grid (center axis between x=11 and x=12).
 * Half-widths represent the number of pixels on EACH side of the center line.
 */
data class HeroPixelMetrics(
    val headTop: Int,
    val headBottom: Int,
    val headHalfW: Int,
    val eyeY: Int,
    val torsoTop: Int,
    val torsoBottom: Int,
    val shoulderHalfW: Int,
    val waistHalfW: Int,
    val hipHalfW: Int,
    val armWidth: Int,
    val armBottom: Int,
    val legTop: Int,
    val legBottom: Int,
    val legWidth: Int,
    val legOuterHalfW: Int,
    val sideTorsoHalfW: Int,
    val sideHeadHalfW: Int
) {
    fun torsoHalfWAt(y: Int): Int {
        val span = (torsoBottom - torsoTop).coerceAtLeast(1)
        val t = (y - torsoTop).toFloat() / span
        return when {
            t <= 0.45f -> lerpInt(shoulderHalfW, waistHalfW, t / 0.45f)
            else -> lerpInt(waistHalfW, hipHalfW, (t - 0.45f) / 0.55f)
        }
    }

    companion object {
        fun forBody(body: BodyConfig): HeroPixelMetrics {
            val headDelta = when {
                body.headScale < 0.93f -> -1
                body.headScale > 1.13f -> 1
                else -> 0
            }
            val base = when (body.shape) {
                BodyShape.AVERAGE -> HeroPixelMetrics(
                    headTop = 4, headBottom = 10, headHalfW = 4, eyeY = 7,
                    torsoTop = 11, torsoBottom = 16, shoulderHalfW = 3, waistHalfW = 3, hipHalfW = 3,
                    armWidth = 2, armBottom = 16, legTop = 17, legBottom = 21, legWidth = 2, legOuterHalfW = 3,
                    sideTorsoHalfW = 2, sideHeadHalfW = 3
                )
                BodyShape.SLIM -> HeroPixelMetrics(
                    headTop = 4, headBottom = 10, headHalfW = 4, eyeY = 7,
                    torsoTop = 11, torsoBottom = 16, shoulderHalfW = 2, waistHalfW = 2, hipHalfW = 2,
                    armWidth = 1, armBottom = 16, legTop = 17, legBottom = 21, legWidth = 2, legOuterHalfW = 2,
                    sideTorsoHalfW = 2, sideHeadHalfW = 3
                )
                BodyShape.ATHLETIC -> HeroPixelMetrics(
                    headTop = 4, headBottom = 10, headHalfW = 4, eyeY = 7,
                    torsoTop = 11, torsoBottom = 16, shoulderHalfW = 4, waistHalfW = 2, hipHalfW = 3,
                    armWidth = 2, armBottom = 16, legTop = 17, legBottom = 21, legWidth = 2, legOuterHalfW = 3,
                    sideTorsoHalfW = 3, sideHeadHalfW = 3
                )
                BodyShape.BROAD -> HeroPixelMetrics(
                    headTop = 4, headBottom = 10, headHalfW = 4, eyeY = 7,
                    torsoTop = 11, torsoBottom = 16, shoulderHalfW = 5, waistHalfW = 4, hipHalfW = 4,
                    armWidth = 2, armBottom = 16, legTop = 17, legBottom = 21, legWidth = 3, legOuterHalfW = 4,
                    sideTorsoHalfW = 3, sideHeadHalfW = 3
                )
                BodyShape.CURVY -> HeroPixelMetrics(
                    headTop = 4, headBottom = 10, headHalfW = 4, eyeY = 7,
                    torsoTop = 11, torsoBottom = 16, shoulderHalfW = 3, waistHalfW = 2, hipHalfW = 4,
                    armWidth = 1, armBottom = 16, legTop = 17, legBottom = 21, legWidth = 2, legOuterHalfW = 3,
                    sideTorsoHalfW = 3, sideHeadHalfW = 3
                )
                BodyShape.STOCKY -> HeroPixelMetrics(
                    headTop = 5, headBottom = 11, headHalfW = 4, eyeY = 8,
                    torsoTop = 12, torsoBottom = 17, shoulderHalfW = 4, waistHalfW = 4, hipHalfW = 4,
                    armWidth = 2, armBottom = 17, legTop = 18, legBottom = 21, legWidth = 3, legOuterHalfW = 4,
                    sideTorsoHalfW = 3, sideHeadHalfW = 3
                )
            }
            return base.copy(
                headHalfW = (base.headHalfW + headDelta).coerceIn(3, 5),
                sideHeadHalfW = (base.sideHeadHalfW + headDelta).coerceIn(2, 4)
            )
        }

        private fun lerpInt(a: Int, b: Int, t: Float): Int = (a + (b - a) * t + 0.5f).toInt()
    }
}
