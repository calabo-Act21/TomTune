package com.tomtune.audio

import kotlin.math.*

/** FFT extraction independent of frequency selection. Diagnostic evidence never changes A eligibility. */
internal data class Peak(val hz: Double, val power: Double, val noiseRatio: Double = 0.0, val bandFraction: Double = 0.0, val widthHz: Double = 0.0)
internal data class Spectrum(val peaks: List<Peak>, val concentration: Double, val observed: List<Peak> = peaks, val energyCells: List<DiagnosticEnergyCell> = emptyList())
internal object SpectralPeakExtractor {
    fun spectrum(samples: List<Float>, rate: Int, start: Double, parameters: AnalysisParameters, observe: Boolean): Spectrum {
        // 128 ms Hann windows resampled to 8 kHz; 4096-point zero-padded FFT.
        val size = 4096
        val re = DoubleArray(size); val im = DoubleArray(size)
        var signalPower = 0.0
        // Low-pass before decimation: prevent high capture-rate partials folding into the band.
        val radius = ceil(rate / 8000.0 * 8).toInt()
        val cutoff = 1600.0 / rate
        val filter = DoubleArray(radius * 2 + 1) { tap ->
            val x = tap - radius
            val sinc = if (x == 0) 2 * cutoff else sin(2 * PI * cutoff * x) / (PI * x)
            sinc * (0.54 + 0.46 * cos(PI * x / radius))
        }
        val filterSum = filter.sum()
        for (i in 0 until 1024) {
            val position = (start + i / 8000.0) * rate
            val j = position.toInt()
            val fraction = position - j
            var filtered = 0.0
            for (tap in filter.indices) {
                val at = j + tap - radius
                val a = samples.getOrElse(at) { 0f }.toDouble()
                val b = samples.getOrElse(at + 1) { 0f }.toDouble()
                filtered += (a + (b - a) * fraction) * filter[tap]
            }
            re[i] = filtered / filterSum * (0.5 - 0.5 * cos(2 * PI * i / 1023))
            signalPower += re[i] * re[i]
        }
        if (signalPower < 0.00001) return Spectrum(emptyList(), 0.0)
        fft(re, im)
        val power = DoubleArray(size / 2) { re[it] * re[it] + im[it] * im[it] }
        val lo = (parameters.minHz * size / 8000).toInt().coerceAtLeast(2)
        val hi = (parameters.maxHz * size / 8000).toInt().coerceAtMost(power.size - 2)
        val maximum = (lo..hi).maxOf { power[it] }
        val local = (lo..hi).filter { power[it] > power[it - 1] && power[it] >= power[it + 1] && power[it] > maximum * 0.035 }
        fun peaksAt(bins: List<Int>) = bins.map { bin ->
            val left = ln(power[bin - 1].coerceAtLeast(1e-30)); val middle = ln(power[bin].coerceAtLeast(1e-30)); val right = ln(power[bin + 1].coerceAtLeast(1e-30))
            val shift = (0.5 * (left - right) / (left - 2 * middle + right)).coerceIn(-0.5, 0.5)
            Peak((bin + shift) * 8000 / size, power[bin])
        }
        val bandPower = (lo..hi).sumOf { power[it] }.coerceAtLeast(1e-20)
        val maxima = (lo..hi).filter { power[it] > power[it - 1] && power[it] >= power[it + 1] && power[it] > maximum * .001 }
        val background = (lo..hi).filter { bin -> maxima.none { abs(bin - it) <= 4 } }.map { power[it] }.sorted()
        val noisePower = (background.getOrNull(background.size / 2) ?: maximum).coerceAtLeast(1e-20)
        fun evidence(p: Peak): Peak {
            val bin = (p.hz * size / 8000).roundToInt()
            val energy = ((bin - 4).coerceAtLeast(lo)..(bin + 4).coerceAtMost(hi)).sumOf { power[it] }
            if (!observe) return p
            // Half-power width helps abstain when a single broad maximum hides an unresolved pair.
            var leftBin = bin
            var rightBin = bin
            while (leftBin > lo && power[leftBin] > p.power * .5) leftBin--
            while (rightBin < hi && power[rightBin] > p.power * .5) rightBin++
            fun crossing(a: Int, b: Int): Double {
                val delta = power[b] - power[a]
                return a + if (abs(delta) < 1e-30) 0.0 else ((p.power * .5 - power[a]) / delta).coerceIn(0.0, 1.0) * (b - a)
            }
            val width = (crossing(rightBin - 1, rightBin) - crossing(leftBin, leftBin + 1)) * 8000 / size
            return p.copy(noiseRatio = p.power / noisePower, bandFraction = energy / bandPower, widthHz = width)
        }
        val peaks = peaksAt(local.sortedByDescending { power[it] }.take(6)).map(::evidence)
        // Debug-only lower floor reveals peaks discarded by production's -14.56 dB cutoff.
        // It does not feed concentration, eligibility, frequency choice or stability.
        val observed = if (!observe) peaks else peaksAt((lo..hi).filter {
            power[it] > power[it - 1] && power[it] >= power[it + 1] && power[it] > maximum * .001
        }.sortedByDescending { power[it] }.take(12)).map(::evidence)
        val covered = BooleanArray(power.size)
        local.sortedByDescending { power[it] }.take(6).forEach { bin -> for (j in (bin - 4).coerceAtLeast(0)..(bin + 4).coerceAtMost(power.lastIndex)) covered[j] = true }
        val total = power.sum()
        val concentration = power.indices.filter { covered[it] }.sumOf { power[it] } / total.coerceAtLeast(1e-20)
        val cells = if (!observe) emptyList() else (lo..hi step 4).map { first ->
            val last = minOf(first + 3, hi)
            DiagnosticEnergyCell((first - .5) * 8000 / size, (last + .5) * 8000 / size,
                (first..last).sumOf { power[it] } / bandPower)
        }
        return Spectrum(peaks, concentration, observed, cells)
    }

    private fun fft(re: DoubleArray, im: DoubleArray) {
        val n = re.size; var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) { val a = re[i]; re[i] = re[j]; re[j] = a }
        }
        var length = 2
        while (length <= n) {
            val angle = -2 * PI / length
            val wr = cos(angle); val wi = sin(angle)
            var offset = 0
            while (offset < n) {
                var ur = 1.0; var ui = 0.0
                for (k in 0 until length / 2) {
                    val a = offset + k; val b = a + length / 2
                    val vr = re[b] * ur - im[b] * ui; val vi = re[b] * ui + im[b] * ur
                    re[b] = re[a] - vr; im[b] = im[a] - vi; re[a] += vr; im[a] += vi
                    val next = ur * wr - ui * wi; ui = ur * wi + ui * wr; ur = next
                }
                offset += length
            }
            length *= 2
        }
    }
}
