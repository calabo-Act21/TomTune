package com.tomtune.audio

import kotlin.math.*

/** Known-mode synthetic control only; not a model validated on a real drum. No PCM files. */
object ModalPcmFixture {
    fun block(position: ModalPosition, offset: Int, count: Int, rate: Int,
        gain: Double = 1.0, lug: Int = 0): FloatArray = FloatArray(count) { i ->
        val t = (offset + i).toDouble() / rate - .2
        if (t < 0) 0f else {
            val measuring = position == ModalPosition.MEASURE
            val hz = if (measuring) 190.625 + lug * 3.0 else 184.0
            val glide = if (measuring) -31.25 else 0.0
            val mode = (if (position == ModalPosition.CENTER) .04 else .24) *
                sin(2 * PI * (hz * t + .5 * glide * t * t))
            val competitor = (if (position == ModalPosition.CENTER) .24 else .03) * sin(2 * PI * 135 * t)
            (gain * exp(-7 * t) * (mode + competitor)).toFloat()
        }
    }
}
