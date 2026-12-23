package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, Error Correction Level M, Versions 1–6).
 * Generates genuinely scannable QR code Bitmaps completely offline with zero third-party dependencies.
 */
object QrCodeGenerator {

    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val totalDataCodewords: Int,
        val numBlocks: Int,
        val ecPerBlock: Int,
        val alignmentCenters: IntArray
    )

    // ISO/IEC 18004 Error Correction Level M specifications (Versions 1..6)
    private val VERSION_SPECS = arrayOf(
        VersionSpec(1, 21, 16, 1, 10, intArrayOf()),
        VersionSpec(2, 25, 28, 1, 16, intArrayOf(6, 18)),
        VersionSpec(3, 29, 44, 1, 26, intArrayOf(6, 22)),
        VersionSpec(4, 33, 64, 2, 18, intArrayOf(6, 26)),
        VersionSpec(5, 37, 86, 2, 24, intArrayOf(6, 30)),
        VersionSpec(6, 41, 108, 4, 16, intArrayOf(6, 34))
    )

    // Precomputed GF(256) exp and log tables with primitive polynomial 0x11D
    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun rsComputeEc(data: IntArray, ecLen: Int): IntArray {
        val gen = rsGeneratorPoly(ecLen)
        val buffer = IntArray(data.size + ecLen)
        System.arraycopy(data, 0, buffer, 0, data.size)
        for (i in data.indices) {
            val coef = buffer[i]
            if (coef != 0) {
                for (j in 1 until gen.size) {
                    buffer[i + j] = buffer[i + j] xor gfMul(gen[j], coef)
                }
            }
        }
        return buffer.copyOfRange(data.size, data.size + ecLen)
    }

    fun generateBitmap(
        content: String,
        targetSizePx: Int = 512,
        darkColor: Int = Color.BLACK,
        lightColor: Int = Color.WHITE,
        quietZoneModules: Int = 4
    ): Bitmap {
        val matrix = encode(content)
        val moduleCount = matrix.size
        val totalModules = moduleCount + quietZoneModules * 2
        val scale = (targetSizePx / totalModules).coerceAtLeast(1)
        val imgSize = totalModules * scale

        val pixels = IntArray(imgSize * imgSize) { lightColor }
        for (row in 0 until moduleCount) {
            for (col in 0 until moduleCount) {
                if (matrix[row][col]) {
                    val startX = (col + quietZoneModules) * scale
                    val startY = (row + quietZoneModules) * scale
                    for (dy in 0 until scale) {
                        val rowOffset = (startY + dy) * imgSize
                        for (dx in 0 until scale) {
                            pixels[rowOffset + startX + dx] = darkColor
                        }
                    }
                }
            }
        }

        val rawBitmap = Bitmap.createBitmap(imgSize, imgSize, Bitmap.Config.ARGB_8888)
        rawBitmap.setPixels(pixels, 0, imgSize, 0, 0, imgSize, imgSize)
        return if (imgSize == targetSizePx) rawBitmap
        else Bitmap.createScaledBitmap(rawBitmap, targetSizePx, targetSizePx, false)
    }

    fun encode(content: String): Array<BooleanArray> {
        val rawBytes = content.toByteArray(Charsets.UTF_8)
        val spec = VERSION_SPECS.firstOrNull { rawBytes.size + 2 <= it.totalDataCodewords }
            ?: VERSION_SPECS.last()
        val maxPayload = spec.totalDataCodewords - 2
        val payload = if (rawBytes.size > maxPayload) rawBytes.copyOf(maxPayload) else rawBytes

        val dataCodewords = buildDataCodewords(payload, spec.totalDataCodewords)
        val interleaved = interleaveWithEc(dataCodewords, spec)

        // Build base matrix with function patterns
        val size = spec.size
        val modules = Array(size) { BooleanArray(size) }
        val isFunction = Array(size) { BooleanArray(size) }

        drawFinderPattern(modules, isFunction, 0, 0)
        drawFinderPattern(modules, isFunction, size - 7, 0)
        drawFinderPattern(modules, isFunction, 0, size - 7)
        drawTimingPatterns(modules, isFunction)
        drawAlignmentPatterns(modules, isFunction, spec.alignmentCenters)
        reserveFormatAreas(modules, isFunction, size)

        placeDataBits(modules, isFunction, interleaved)

        // Evaluate all 8 masks and pick the lowest penalty
        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestMatrix = modules
        for (mask in 0..7) {
            val candidate = Array(size) { r -> modules[r].clone() }
            applyMask(candidate, isFunction, mask)
            drawFormatInfo(candidate, mask)
            val penalty = calculatePenalty(candidate)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestMatrix = candidate
            }
        }
        return bestMatrix
    }

    private fun buildDataCodewords(payload: ByteArray, totalDataCodewords: Int): IntArray {
        val bits = ArrayList<Int>(totalDataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        // Byte mode indicator: 0100
        appendBits(0b0100, 4)
        // Character count (8 bits for versions 1–9)
        appendBits(payload.size, 8)
        // Data bytes
        for (b in payload) {
            appendBits(b.toInt() and 0xFF, 8)
        }
        // Terminator (up to 4 zero bits)
        val maxBits = totalDataCodewords * 8
        val terminatorLen = minOf(4, maxBits - bits.size)
        repeat(terminatorLen) { bits.add(0) }
        // Byte alignment
        while (bits.size % 8 != 0) bits.add(0)

        val codewords = IntArray(totalDataCodewords)
        val dataBytesCount = bits.size / 8
        for (i in 0 until dataBytesCount) {
            var byteVal = 0
            for (b in 0 until 8) {
                byteVal = (byteVal shl 1) or bits[i * 8 + b]
            }
            codewords[i] = byteVal
        }
        val padBytes = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        for (i in dataBytesCount until totalDataCodewords) {
            codewords[i] = padBytes[padIdx % 2]
            padIdx++
        }
        return codewords
    }

    private fun interleaveWithEc(data: IntArray, spec: VersionSpec): IntArray {
        val blockSize = spec.totalDataCodewords / spec.numBlocks
        val dataBlocks = Array(spec.numBlocks) { b ->
            data.copyOfRange(b * blockSize, (b + 1) * blockSize)
        }
        val ecBlocks = Array(spec.numBlocks) { b ->
            rsComputeEc(dataBlocks[b], spec.ecPerBlock)
        }

        val result = ArrayList<Int>(spec.totalDataCodewords + spec.numBlocks * spec.ecPerBlock)
        for (i in 0 until blockSize) {
            for (b in 0 until spec.numBlocks) {
                result.add(dataBlocks[b][i])
            }
        }
        for (i in 0 until spec.ecPerBlock) {
            for (b in 0 until spec.numBlocks) {
                result.add(ecBlocks[b][i])
            }
        }
        return result.toIntArray()
    }

    private fun setFunc(modules: Array<BooleanArray>, isFunction: Array<BooleanArray>, r: Int, c: Int, dark: Boolean) {
        if (r in modules.indices && c in modules.indices) {
            modules[r][c] = dark
            isFunction[r][c] = true
        }
    }

    private fun drawFinderPattern(modules: Array<BooleanArray>, isFunction: Array<BooleanArray>, top: Int, left: Int) {
        for (dr in -1..7) {
            for (dc in -1..7) {
                val r = top + dr
                val c = left + dc
                if (r !in modules.indices || c !in modules.indices) continue
                val inOuter = dr in 0..6 && dc in 0..6
                val isDark = inOuter && (
                    dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4)
                )
                setFunc(modules, isFunction, r, c, isDark)
            }
        }
    }

    private fun drawTimingPatterns(modules: Array<BooleanArray>, isFunction: Array<BooleanArray>) {
        val size = modules.size
        for (i in 8 until size - 8) {
            val dark = i % 2 == 0
            setFunc(modules, isFunction, 6, i, dark)
            setFunc(modules, isFunction, i, 6, dark)
        }
    }

    private fun drawAlignmentPatterns(
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>,
        centers: IntArray
    ) {
        for (cr in centers) {
            for (cc in centers) {
                // Skip finder pattern corners
                if ((cr <= 8 && cc <= 8) || (cr <= 8 && cc >= modules.size - 8) || (cr >= modules.size - 8 && cc <= 8)) {
                    continue
                }
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val isDark = maxOf(abs(dr), abs(dc)) != 1
                        setFunc(modules, isFunction, cr + dr, cc + dc, isDark)
                    }
                }
            }
        }
    }

    private fun reserveFormatAreas(modules: Array<BooleanArray>, isFunction: Array<BooleanArray>, size: Int) {
        for (i in 0..8) {
            if (i != 6) {
                setFunc(modules, isFunction, 8, i, false)
                setFunc(modules, isFunction, i, 8, false)
            }
        }
        for (i in 0..7) {
            setFunc(modules, isFunction, 8, size - 1 - i, false)
            setFunc(modules, isFunction, size - 1 - i, 8, false)
        }
        // Dark module always set at (size - 8, 8)
        setFunc(modules, isFunction, size - 8, 8, true)
    }

    private fun drawFormatInfo(modules: Array<BooleanArray>, mask: Int) {
        // EC Level M indicator = 00
        val data = (0b00 shl 3) or mask
        var rem = data shl 10
        val poly = 0b10100110111
        for (i in 4 downTo 0) {
            if (((rem ushr (i + 10)) and 1) != 0) {
                rem = rem xor (poly shl i)
            }
        }
        val bits = ((data shl 10) or rem) xor 0b101010000010010
        fun bit(index: Int): Boolean = ((bits ushr index) and 1) != 0

        val size = modules.size
        // Around top-left finder (ISO/IEC 18004 Figure 25: MSB bit 14 -> LSB bit 0)
        for (i in 0..5) modules[8][i] = bit(14 - i)
        modules[8][7] = bit(8)
        modules[8][8] = bit(7)
        modules[7][8] = bit(6)
        for (i in 0..5) modules[5 - i][8] = bit(5 - i)

        // Split bottom-left (bits 14..8 going up) and top-right (bits 7..0 going right)
        for (i in 0..6) modules[size - 1 - i][8] = bit(14 - i)
        for (i in 0..7) modules[8][size - 8 + i] = bit(7 - i)
        modules[size - 8][8] = true
    }

    private fun placeDataBits(modules: Array<BooleanArray>, isFunction: Array<BooleanArray>, codewords: IntArray) {
        val size = modules.size
        val totalBits = codewords.size * 8
        var bitIdx = 0
        var upward = true
        var right = size - 1
        while (right >= 1) {
            if (right == 6) right--
            for (step in 0 until size) {
                val row = if (upward) size - 1 - step else step
                for (dx in 0..1) {
                    val col = right - dx
                    if (!isFunction[row][col]) {
                        val dark = if (bitIdx < totalBits) {
                            val cw = codewords[bitIdx ushr 3]
                            val shift = 7 - (bitIdx and 7)
                            ((cw ushr shift) and 1) != 0
                        } else false
                        modules[row][col] = dark
                        bitIdx++
                    }
                }
            }
            upward = !upward
            right -= 2
        }
    }

    private fun applyMask(modules: Array<BooleanArray>, isFunction: Array<BooleanArray>, mask: Int) {
        val size = modules.size
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (isFunction[r][c]) continue
                val invert = when (mask) {
                    0 -> (r + c) % 2 == 0
                    1 -> r % 2 == 0
                    2 -> c % 3 == 0
                    3 -> (r + c) % 3 == 0
                    4 -> ((r / 2) + (c / 3)) % 2 == 0
                    5 -> ((r * c) % 2) + ((r * c) % 3) == 0
                    6 -> (((r * c) % 2) + ((r * c) % 3)) % 2 == 0
                    else -> (((r + c) % 2) + ((r * c) % 3)) % 2 == 0
                }
                if (invert) modules[r][c] = !modules[r][c]
            }
        }
    }

    private fun calculatePenalty(m: Array<BooleanArray>): Int {
        val n = m.size
        var penalty = 0

        // Rule 1: 5+ consecutive same-color modules
        for (r in 0 until n) {
            var run = 1
            for (c in 1 until n) {
                if (m[r][c] == m[r][c - 1]) {
                    run++
                } else {
                    if (run >= 5) penalty += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) penalty += 3 + (run - 5)
        }
        for (c in 0 until n) {
            var run = 1
            for (r in 1 until n) {
                if (m[r][c] == m[r - 1][c]) {
                    run++
                } else {
                    if (run >= 5) penalty += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) penalty += 3 + (run - 5)
        }

        // Rule 2: 2x2 blocks
        for (r in 0 until n - 1) {
            for (c in 0 until n - 1) {
                val v = m[r][c]
                if (v == m[r][c + 1] && v == m[r + 1][c] && v == m[r + 1][c + 1]) {
                    penalty += 3
                }
            }
        }

        // Rule 4: dark ratio deviation from 50%
        var darkCount = 0
        for (r in 0 until n) for (c in 0 until n) if (m[r][c]) darkCount++
        val total = n * n
        val percent = (darkCount * 100) / total
        penalty += (abs(percent - 50) / 5) * 10
        return penalty
    }
}
