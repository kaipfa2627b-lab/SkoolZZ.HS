package com.aistudio.skoolzzhs.shared.data

/**
 * Reiner Offline-ISO-18004 QR-Matrix-Encoder (Version 3, 29x29, Error Correction Level L, Byte-Mode)
 * ohne externe Maven-Abhängigkeiten. Gemeinsam genutzt von Haupt-App, Scanner-App & Smartwatch-App.
 */
object QrMatrixHelper {

    private const val SIZE = 29
    private const val DATA_CODEWORDS = 55 // Version 3-L
    private const val ECC_CODEWORDS = 15  // Version 3-L (70 total codewords)

    private val expTable = IntArray(512)
    private val logTable = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            expTable[i] = x
            logTable[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            expTable[i] = expTable[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return expTable[logTable[a] + logTable[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = expTable[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun computeEcc(data: IntArray): IntArray {
        val gen = rsGeneratorPoly(ECC_CODEWORDS)
        val buffer = IntArray(data.size + ECC_CODEWORDS)
        System.arraycopy(data, 0, buffer, 0, data.size)
        for (i in data.indices) {
            val factor = buffer[i]
            if (factor != 0) {
                for (j in 1 until gen.size) {
                    buffer[i + j] = buffer[i + j] xor gfMul(gen[j], factor)
                }
            }
        }
        return buffer.copyOfRange(data.size, buffer.size)
    }

    fun encodeQrVersion3(payload: String): Array<BooleanArray> {
        val raw = payload.toByteArray(Charsets.UTF_8)
        val bytes = raw.take(DATA_CODEWORDS - 2).toByteArray()

        val bits = ArrayList<Int>(DATA_CODEWORDS * 8)
        fun appendBits(value: Int, count: Int) {
            for (b in count - 1 downTo 0) {
                bits.add((value ushr b) and 1)
            }
        }

        appendBits(0b0100, 4) // Byte mode
        appendBits(bytes.size, 8) // V3 byte length
        bytes.forEach { appendBits(it.toInt() and 0xFF, 8) }

        val capacityBits = DATA_CODEWORDS * 8
        val terminator = minOf(4, capacityBits - bits.size)
        repeat(terminator) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)

        var padToggle = true
        while (bits.size < capacityBits) {
            appendBits(if (padToggle) 0xEC else 0x11, 8)
            padToggle = !padToggle
        }

        val dataCodewords = IntArray(DATA_CODEWORDS) { idx ->
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or bits[idx * 8 + b]
            }
            v
        }
        val ecc = computeEcc(dataCodewords)
        val allCodewords = dataCodewords + ecc
        val streamBits = IntArray(allCodewords.size * 8 + 7)
        allCodewords.forEachIndexed { i, cw ->
            for (b in 0 until 8) {
                streamBits[i * 8 + b] = (cw ushr (7 - b)) and 1
            }
        }

        val modules = Array(SIZE) { BooleanArray(SIZE) }
        val isFunction = Array(SIZE) { BooleanArray(SIZE) }

        fun setModule(r: Int, c: Int, dark: Boolean, func: Boolean = true) {
            if (r in 0 until SIZE && c in 0 until SIZE) {
                modules[r][c] = dark
                if (func) isFunction[r][c] = true
            }
        }

        fun drawFinder(top: Int, left: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = top + r
                    val cc = left + c
                    if (rr !in 0 until SIZE || cc !in 0 until SIZE) continue
                    val dark = (r in 0..6 && c in 0..6) && (
                        r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4)
                        )
                    setModule(rr, cc, dark, func = true)
                }
            }
        }

        fun drawAlignment(centerR: Int, centerC: Int) {
            for (r in -2..2) {
                for (c in -2..2) {
                    val dark = kotlin.math.max(kotlin.math.abs(r), kotlin.math.abs(c)) != 1
                    setModule(centerR + r, centerC + c, dark, func = true)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, SIZE - 7)
        drawFinder(SIZE - 7, 0)
        drawAlignment(22, 22)

        for (i in 8 until SIZE - 8) {
            val dark = (i % 2 == 0)
            setModule(6, i, dark, func = true)
            setModule(i, 6, dark, func = true)
        }
        setModule(SIZE - 8, 8, dark = true, func = true)

        for (i in 0..8) {
            if (!isFunction[8][i]) isFunction[8][i] = true
            if (!isFunction[i][8]) isFunction[i][8] = true
        }
        for (i in SIZE - 8 until SIZE) {
            if (!isFunction[8][i]) isFunction[8][i] = true
            if (!isFunction[i][8]) isFunction[i][8] = true
        }

        var bitIdx = 0
        var col = SIZE - 1
        while (col > 0) {
            if (col == 6) col--
            for (step in 0 until SIZE) {
                val upward = (((SIZE - 1 - col) / 2) % 2 == 0)
                val row = if (upward) SIZE - 1 - step else step
                for (dx in 0..1) {
                    val c = col - dx
                    if (!isFunction[row][c]) {
                        val rawBit = if (bitIdx < streamBits.size) streamBits[bitIdx++] == 1 else false
                        val mask = ((row + c) % 2 == 0)
                        modules[row][c] = rawBit xor mask
                    }
                }
            }
            col -= 2
        }

        val formatBits = 0x77C4
        for (i in 0..5) {
            val bit = ((formatBits ushr (14 - i)) and 1) == 1
            modules[8][i] = bit
            modules[SIZE - 1 - i][8] = bit
        }
        val b6 = ((formatBits ushr 8) and 1) == 1
        modules[8][7] = b6
        modules[SIZE - 7][8] = b6
        val b7 = ((formatBits ushr 7) and 1) == 1
        modules[8][8] = b7
        modules[8][SIZE - 8] = b7
        val b8 = ((formatBits ushr 6) and 1) == 1
        modules[7][8] = b8
        modules[8][SIZE - 7] = b8
        for (i in 9..14) {
            val bit = ((formatBits ushr (14 - i)) and 1) == 1
            modules[14 - i][8] = bit
            modules[8][SIZE - 15 + i] = bit
        }

        return modules
    }
}
