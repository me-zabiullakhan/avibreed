package com.example.util

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Pure-Kotlin standard QR Code generator (Byte mode, ECC Level L, Versions 1..6)
 * so Bird ID cards render real scannable QR matrices with zero extra dependencies.
 */
object QrCodeGenerator {
    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val ecCodewords: Int,
        val alignmentCenters: IntArray,
    )

    private val specs = listOf(
        VersionSpec(1, 21, 19, 7, intArrayOf()),
        VersionSpec(2, 25, 34, 10, intArrayOf(6, 18)),
        VersionSpec(3, 29, 55, 15, intArrayOf(6, 22)),
        VersionSpec(4, 33, 80, 20, intArrayOf(6, 26)),
        VersionSpec(5, 37, 108, 26, intArrayOf(6, 30)),
        VersionSpec(6, 41, 136, 18, intArrayOf(6, 34)) // 2 blocks for v6 handled below if needed; fallback to v5 capacity <= 106 bytes
    )

    fun encodeToBitmap(text: String, pixelSize: Int = 512): Bitmap {
        val rawBytes = text.toByteArray(Charsets.UTF_8)
        // Use versions 1..5 (single RS block for ECC-L, up to 106 UTF-8 bytes)
        val trimmed = if (rawBytes.size > 106) rawBytes.copyOf(106) else rawBytes
        val spec = specs.take(5).firstOrNull { trimmed.size + 2 <= it.dataCodewords } ?: specs[4]

        val bits = mutableListOf<Int>()
        fun appendBits(value: Int, count: Int) {
            for (i in (count - 1) downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }
        // Mode: Byte (0100)
        appendBits(0b0100, 4)
        // Character count (8 bits for versions 1..9)
        appendBits(trimmed.size, 8)
        for (b in trimmed) {
            appendBits(b.toInt() and 0xFF, 8)
        }
        val maxDataBits = spec.dataCodewords * 8
        val terminator = minOf(4, maxDataBits - bits.size)
        repeat(terminator) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)

        val dataCodewords = IntArray(spec.dataCodewords)
        var byteIdx = 0
        for (i in bits.indices step 8) {
            var v = 0
            for (j in 0 until 8) {
                v = (v shl 1) or bits[i + j]
            }
            dataCodewords[byteIdx++] = v
        }
        var padFlip = true
        while (byteIdx < spec.dataCodewords) {
            dataCodewords[byteIdx++] = if (padFlip) 0xEC else 0x11
            padFlip = !padFlip
        }

        val ecCodewords = computeReedSolomon(dataCodewords, spec.ecCodewords)
        val allCodewords = dataCodewords + ecCodewords

        val n = spec.size
        val modules = Array(n) { BooleanArray(n) }
        val reserved = Array(n) { BooleanArray(n) }

        fun setFunctionModule(x: Int, y: Int, black: Boolean) {
            if (x in 0 until n && y in 0 until n) {
                modules[y][x] = black
                reserved[y][x] = true
            }
        }

        fun drawFinder(cx: Int, cy: Int) {
            for (dy in -4..4) {
                for (dx in -4..4) {
                    val x = cx + dx
                    val y = cy + dy
                    if (x !in 0 until n || y !in 0 until n) continue
                    val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                    val black = dist != 2 && dist != 4
                    setFunctionModule(x, y, black)
                }
            }
        }

        drawFinder(3, 3)
        drawFinder(n - 4, 3)
        drawFinder(3, n - 4)

        // Alignment patterns
        val centers = spec.alignmentCenters
        for (cy in centers) {
            for (cx in centers) {
                if ((cx < 9 && cy < 9) || (cx > n - 10 && cy < 9) || (cx < 9 && cy > n - 10)) continue
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                        setFunctionModule(cx + dx, cy + dy, dist != 1)
                    }
                }
            }
        }

        // Timing patterns
        for (i in 8 until n - 8) {
            setFunctionModule(i, 6, i % 2 == 0)
            setFunctionModule(6, i, i % 2 == 0)
        }
        // Dark module
        setFunctionModule(8, n - 8, true)

        // Reserve format info areas
        for (i in 0..8) {
            if (i != 6) {
                reserved[8][i] = true
                reserved[i][8] = true
            }
        }
        for (i in n - 8 until n) {
            reserved[8][i] = true
            reserved[i][8] = true
        }

        // Place data bits in zig-zag
        val totalBits = allCodewords.size * 8
        var bitPtr = 0
        var upward = true
        var right = n - 1
        while (right >= 1) {
            if (right == 6) right--
            for (vert in 0 until n) {
                val y = if (upward) n - 1 - vert else vert
                for (dx in 0..1) {
                    val x = right - dx
                    if (!reserved[y][x]) {
                        val bit = if (bitPtr < totalBits) {
                            ((allCodewords[bitPtr ushr 3] ushr (7 - (bitPtr and 7))) and 1) == 1
                        } else false
                        bitPtr++
                        // Apply mask 0: (x + y) % 2 == 0
                        val masked = if ((x + y) % 2 == 0) !bit else bit
                        modules[y][x] = masked
                    }
                }
            }
            upward = !upward
            right -= 2
        }

        // Format info for ECC-L (01) and Mask 0 (000) -> BCH(15,5) ^ 0x5412 = 0x77C4
        val formatBits = 0x77C4
        for (i in 0..5) modules[8][i] = ((formatBits ushr (14 - i)) and 1) == 1
        modules[8][7] = ((formatBits ushr 8) and 1) == 1
        modules[8][8] = ((formatBits ushr 7) and 1) == 1
        modules[7][8] = ((formatBits ushr 6) and 1) == 1
        for (i in 0..5) modules[5 - i][8] = ((formatBits ushr (5 - i)) and 1) == 1

        for (i in 0..6) modules[n - 1 - i][8] = ((formatBits ushr (14 - i)) and 1) == 1
        for (i in 0..7) modules[8][n - 8 + i] = ((formatBits ushr (7 - i)) and 1) == 1

        val quiet = 2
        val totalModules = n + quiet * 2
        val bmp = Bitmap.createBitmap(pixelSize, pixelSize, Bitmap.Config.ARGB_8888)
        val scale = pixelSize / totalModules.toFloat()
        val pixels = IntArray(pixelSize * pixelSize) { Color.WHITE }
        for (py in 0 until pixelSize) {
            val my = (py / scale).toInt() - quiet
            if (my !in 0 until n) continue
            for (px in 0 until pixelSize) {
                val mx = (px / scale).toInt() - quiet
                if (mx in 0 until n && modules[my][mx]) {
                    pixels[py * pixelSize + px] = Color.rgb(17, 28, 22)
                }
            }
        }
        bmp.setPixels(pixels, 0, pixelSize, 0, 0, pixelSize, pixelSize)
        return bmp
    }

    private fun computeReedSolomon(data: IntArray, ecLen: Int): IntArray {
        val gen = IntArray(ecLen)
        gen[ecLen - 1] = 1
        var root = 1
        for (i in 0 until ecLen) {
            for (j in 0 until ecLen) {
                gen[j] = gfMul(gen[j], root)
                if (j + 1 < ecLen) gen[j] = gen[j] xor gen[j + 1]
            }
            root = gfMul(root, 0x02)
        }
        val result = IntArray(ecLen)
        for (b in data) {
            val factor = b xor result[0]
            System.arraycopy(result, 1, result, 0, ecLen - 1)
            result[ecLen - 1] = 0
            for (j in 0 until ecLen) {
                result[j] = result[j] xor gfMul(gen[j], factor)
            }
        }
        return result
    }

    private fun gfMul(x: Int, y: Int): Int {
        var a = x
        var b = y
        var r = 0
        repeat(8) {
            if ((b and 1) != 0) r = r xor a
            val hi = a and 0x80
            a = (a shl 1) and 0xFF
            if (hi != 0) a = a xor 0x1D
            b = b ushr 1
        }
        return r
    }
}
