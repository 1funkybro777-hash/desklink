package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeckLinkTokens
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo600
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

/**
 * Minimalist geometric DeckLink monogram mark (precision laptop-phone sync badge).
 */
@Composable
fun DeckLinkBrandMark(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    Surface(
        shape = RoundedCornerShape(size * 0.28f),
        color = Color(0xFF13131A),
        border = BorderStroke(1.dp, if (palette.isDark) Color(0xFF2F2F3D) else Color(0xFF272734)),
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Indigo600.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(w * 0.3f, h * 0.25f),
                    radius = w * 0.85f
                )
            )
            val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
            // Laptop screen frame
            drawRoundRect(
                color = Indigo400,
                topLeft = Offset(w * 0.14f, h * 0.24f),
                size = Size(w * 0.48f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
                style = stroke
            )
            // Laptop base line
            drawLine(
                color = PureWhite,
                start = Offset(w * 0.09f, h * 0.67f),
                end = Offset(w * 0.57f, h * 0.67f),
                strokeWidth = w * 0.085f,
                cap = StrokeCap.Round
            )
            // Phone overlapping frame
            drawRoundRect(
                color = Color(0xFF13131A),
                topLeft = Offset(w * 0.56f, h * 0.32f),
                size = Size(w * 0.30f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            drawRoundRect(
                color = PureWhite,
                topLeft = Offset(w * 0.56f, h * 0.32f),
                size = Size(w * 0.30f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = stroke
            )
            // Live cyan/indigo node indicator
            drawCircle(
                color = Color(0xFF38BDF8),
                radius = w * 0.055f,
                center = Offset(w * 0.71f, h * 0.45f)
            )
        }
    }
}

/**
 * Calibrated uppercase monospace section divider label (Linear / Vercel style).
 */
@Composable
fun StudioSectionHeader(
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            color = palette.inkMuted,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.1.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = palette.border
        )
        if (!trailing.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = trailing,
                color = palette.inkSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Precision live/standby indicator dot with subtle pulse when active.
 */
@Composable
fun StudioLiveDot(
    active: Boolean,
    activeColor: Color = DeckLinkTokens.palette.live,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    if (!active) {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(palette.inkMuted.copy(alpha = 0.45f))
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "live_dot")
    val haloAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )
    Box(
        modifier = modifier.size(size * 2f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 1.9f)
                .clip(CircleShape)
                .background(activeColor.copy(alpha = haloAlpha))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(activeColor)
        )
    }
}

@Composable
fun StudioStatusPill(
    label: String,
    active: Boolean,
    accentMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    val bg = when {
        active && accentMode -> palette.accentSoft
        active -> palette.liveSoft
        else -> palette.surfaceSubtle
    }
    val fg = when {
        active && accentMode -> palette.accent
        active -> palette.live
        else -> palette.inkMuted
    }
    val borderColor = when {
        active && accentMode -> palette.accent.copy(alpha = 0.35f)
        active -> palette.live.copy(alpha = 0.35f)
        else -> palette.border
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = label,
                color = fg,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            )
        }
    }
}

/**
 * Pure Kotlin ISO/IEC 18004 Version 3-L (29x29) Byte-mode QR Code Generator.
 * Supports up to 53 ASCII bytes (e.g. "http://192.168.1.105:8765").
 */
object QrCodeEncoder {
    private const val SIZE = 29
    private const val DATA_CODEWORDS = 55
    private const val EC_CODEWORDS = 15
    private const val FORMAT_L_MASK0 = 0b111011111000100

    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if ((x and 0x100) != 0) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun generatorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val factor = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], factor)
            }
            poly = next
        }
        return poly
    }

    private fun computeEcc(data: IntArray, ecLen: Int): IntArray {
        val gen = generatorPoly(ecLen)
        val res = IntArray(data.size + ecLen)
        data.copyInto(res)
        for (i in data.indices) {
            val coef = res[i]
            if (coef != 0) {
                for (j in gen.indices) {
                    res[i + j] = res[i + j] xor gfMul(gen[j], coef)
                }
            }
        }
        return res.copyOfRange(data.size, res.size)
    }

    fun encode(text: String): Array<BooleanArray> {
        val bytes = text.toByteArray(Charsets.UTF_8).take(53)
        val bits = ArrayList<Int>(DATA_CODEWORDS * 8)

        fun pushBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        pushBits(0b0100, 4)
        pushBits(bytes.size, 8)
        for (b in bytes) {
            pushBits(b.toInt() and 0xFF, 8)
        }
        val maxBits = DATA_CODEWORDS * 8
        val term = minOf(4, maxBits - bits.size)
        pushBits(0, term)
        while (bits.size % 8 != 0) bits.add(0)

        val dataCw = IntArray(DATA_CODEWORDS)
        var cwIdx = 0
        var i = 0
        while (i < bits.size && cwIdx < DATA_CODEWORDS) {
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or bits[i + b]
            }
            dataCw[cwIdx++] = v
            i += 8
        }
        val padBytes = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        while (cwIdx < DATA_CODEWORDS) {
            dataCw[cwIdx++] = padBytes[padIdx++ % 2]
        }

        val ecc = computeEcc(dataCw, EC_CODEWORDS)
        val allCodewords = IntArray(DATA_CODEWORDS + EC_CODEWORDS)
        dataCw.copyInto(allCodewords)
        ecc.copyInto(allCodewords, DATA_CODEWORDS)

        val modules = Array(SIZE) { BooleanArray(SIZE) }
        val isFunction = Array(SIZE) { BooleanArray(SIZE) }

        fun setFunc(r: Int, c: Int, dark: Boolean) {
            if (r in 0 until SIZE && c in 0 until SIZE) {
                modules[r][c] = dark
                isFunction[r][c] = true
            }
        }

        fun drawFinder(top: Int, left: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = top + dr
                    val c = left + dc
                    if (r !in 0 until SIZE || c !in 0 until SIZE) continue
                    val dark = dr in 0..6 && dc in 0..6 && (
                        dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4)
                    )
                    setFunc(r, c, dark)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, SIZE - 7)
        drawFinder(SIZE - 7, 0)

        for (dr in -2..2) {
            for (dc in -2..2) {
                val dark = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                setFunc(22 + dr, 22 + dc, dark)
            }
        }

        for (idx in 8 until SIZE - 8) {
            val dark = (idx % 2 == 0)
            if (!isFunction[6][idx]) setFunc(6, idx, dark)
            if (!isFunction[idx][6]) setFunc(idx, 6, dark)
        }

        setFunc(SIZE - 8, 8, true)

        for (k in 0..5) setFunc(8, k, ((FORMAT_L_MASK0 ushr (14 - k)) and 1) == 1)
        setFunc(8, 7, ((FORMAT_L_MASK0 ushr 8) and 1) == 1)
        setFunc(8, 8, ((FORMAT_L_MASK0 ushr 7) and 1) == 1)
        setFunc(7, 8, ((FORMAT_L_MASK0 ushr 6) and 1) == 1)
        for (k in 0..5) setFunc(5 - k, 8, ((FORMAT_L_MASK0 ushr (5 - k)) and 1) == 1)

        for (k in 0..6) setFunc(SIZE - 1 - k, 8, ((FORMAT_L_MASK0 ushr (14 - k)) and 1) == 1)
        for (k in 0..7) setFunc(8, SIZE - 8 + k, ((FORMAT_L_MASK0 ushr (7 - k)) and 1) == 1)

        var bitIndex = 0
        val totalBits = allCodewords.size * 8
        var col = SIZE - 1
        var upward = true
        while (col > 0) {
            if (col == 6) col--
            for (step in 0 until SIZE) {
                val r = if (upward) SIZE - 1 - step else step
                for (dx in 0..1) {
                    val c = col - dx
                    if (!isFunction[r][c]) {
                        val bit = if (bitIndex < totalBits) {
                            (allCodewords[bitIndex ushr 3] ushr (7 - (bitIndex and 7))) and 1
                        } else 0
                        bitIndex++
                        val masked = if ((r + c) % 2 == 0) bit xor 1 else bit
                        modules[r][c] = masked == 1
                    }
                }
            }
            col -= 2
            upward = !upward
        }

        return modules
    }
}

@Composable
fun ScannableQrCodeCard(
    content: String,
    size: Dp = 188.dp,
    modifier: Modifier = Modifier
) {
    val palette = DeckLinkTokens.palette
    val matrix = remember(content) { QrCodeEncoder.encode(content) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, palette.borderStrong),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .padding(14.dp)
                .background(PureWhite)
                .clip(RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val n = matrix.size
                val quiet = 2
                val cell = this.size.width / (n + quiet * 2)
                drawRect(color = PureWhite, size = this.size)
                for (r in 0 until n) {
                    for (c in 0 until n) {
                        if (matrix[r][c]) {
                            drawRect(
                                color = PureBlack,
                                topLeft = Offset((c + quiet) * cell, (r + quiet) * cell),
                                size = Size(cell + 0.5f, cell + 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
