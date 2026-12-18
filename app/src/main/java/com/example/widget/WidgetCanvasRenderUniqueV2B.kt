package com.example.widget

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.model.WidgetCatalog
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal fun WidgetDrawCtx.drawUniqueV2B(): Boolean {
    val tel = snapshot.telemetry
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    when (config.widgetTypeId) {
        // ═══════════════════════════════════════════════════════════════════════
        // TIME & CLOCKS V2 (5 bespoke silhouettes)
        // ═══════════════════════════════════════════════════════════════════════
        "time_chronograph_dial" -> {
            drawTopHeader("CHRONOGRAPH", dateUpper.take(10), rightAccent = true, leftDot = true)
            val cx = w / 2f
            val cy = h * 0.53f
            val r = minSide * 0.37f
            // Outer bezel & 60 ticks
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.4f * dp
            canvas.drawCircle(cx, cy, r, strokePaint)
            for (i in 0 until 60) {
                val a = (-90.0 + i * 6.0) * PI / 180.0
                val major = i % 5 == 0
                strokePaint.color = if (i == 0) accentInt else if (major) inkInt else dotInt
                strokePaint.strokeWidth = if (major) 2.2f * dp else 1f * dp
                val inner = if (major) r * 0.86f else r * 0.93f
                canvas.drawLine(
                    cx + (inner * cos(a)).toFloat(), cy + (inner * sin(a)).toFloat(),
                    cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat(), strokePaint
                )
            }
            // Three recessed Tri-Compax sub-dials (Left: 24H, Bottom: SEC, Right: BAT)
            val subR = r * 0.25f
            val subs = listOf(
                Triple(cx - r * 0.44f, cy, hour24 / 24f to "24H"),
                Triple(cx, cy + r * 0.44f, second / 60f to "SEC"),
                Triple(cx + r * 0.44f, cy, tel.batteryPercent / 100f to "BAT")
            )
            for ((sx, sy, data) in subs) {
                val (frac, lbl) = data
                fillPaint.color = variantInt
                canvas.drawCircle(sx, sy, subR, fillPaint)
                strokePaint.color = borderInt
                strokePaint.strokeWidth = 1f * dp
                canvas.drawCircle(sx, sy, subR, strokePaint)
                val sa = (-90.0 + frac * 360.0) * PI / 180.0
                strokePaint.color = accentInt
                strokePaint.strokeWidth = 1.6f * dp
                canvas.drawLine(sx, sy, sx + (subR * 0.72f * cos(sa)).toFloat(), sy + (subR * 0.72f * sin(sa)).toFloat(), strokePaint)
                val lp = Paint(labelPaint).apply { textSize = 7.2f * dp }
                canvas.drawText(lbl, sx - lp.measureText(lbl) / 2f, sy + subR * 0.56f, lp)
            }
            // Main hour, minute, and crimson chronograph sweep hand
            val hAng = (-90.0 + ((hour24 % 12) + minute / 60.0) * 30.0) * PI / 180.0
            val mAng = (-90.0 + (minute + second / 60.0) * 6.0) * PI / 180.0
            val sAng = (-90.0 + second * 6.0) * PI / 180.0
            strokePaint.color = inkInt
            strokePaint.strokeWidth = 3.6f * dp
            canvas.drawLine(cx, cy, cx + (r * 0.50f * cos(hAng)).toFloat(), cy + (r * 0.50f * sin(hAng)).toFloat(), strokePaint)
            strokePaint.strokeWidth = 2.4f * dp
            canvas.drawLine(cx, cy, cx + (r * 0.76f * cos(mAng)).toFloat(), cy + (r * 0.76f * sin(mAng)).toFloat(), strokePaint)
            strokePaint.color = accentInt
            strokePaint.strokeWidth = 1.4f * dp
            canvas.drawLine(cx, cy, cx + (r * 0.86f * cos(sAng)).toFloat(), cy + (r * 0.86f * sin(sAng)).toFloat(), strokePaint)
            fillPaint.color = accentInt
            canvas.drawCircle(cx, cy, 4f * dp, fillPaint)
            return true
        }

        "time_matrix_bar_clock" -> {
            drawTopHeader("TIME BARS", dateUpper.take(10), rightAccent = false, leftDot = true)
            val rows = listOf(
                Triple("HR", String.format(Locale.US, "%02d", hour24), hour24 / 23f),
                Triple("MN", String.format(Locale.US, "%02d", minute), minute / 59f),
                Triple("SC", String.format(Locale.US, "%02d", second), second / 59f)
            )
            val startY = pad + 32f * dp
            val rowGap = (h - pad * 2f - 40f * dp) / 2.2f
            val barLeft = pad + 36f * dp
            val barRight = w - pad - 34f * dp
            rows.forEachIndexed { idx, (lbl, num, prog) ->
                val y = startY + idx * rowGap
                canvas.drawText(lbl, pad, y + 3f * dp, labelPaint)
                drawDotBar(y, prog, 18, leftX = barLeft, rightX = barRight)
                val p = if (idx == 0) accentLabelPaint else inkLabelPaint
                canvas.drawText(num, w - pad - p.measureText(num), y + 3f * dp, p)
            }
            return true
        }

        "time_sun_dial_arc" -> {
            val dayFrac = ((hour24 * 60 + minute) / 1440f).coerceIn(0f, 1f)
            drawTopHeader("SUNDIAL 24H", "${(dayFrac * 100).toInt()}% DAY", rightAccent = true, leftDot = true)
            val cx = w / 2f
            val baseY = h - pad - 18f * dp
            val rx = (w - pad * 2f) * 0.45f
            val ry = h * 0.46f
            // Horizon line & dashed solar dome
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.2f * dp
            canvas.drawLine(pad, baseY, w - pad, baseY, strokePaint)
            val domeDots = 24
            val activeIdx = (dayFrac * (domeDots - 1)).toInt().coerceIn(0, domeDots - 1)
            for (i in 0 until domeDots) {
                val deg = 180.0 + (180.0 * i / (domeDots - 1))
                val a = deg * PI / 180.0
                val px = cx + (rx * cos(a)).toFloat()
                val py = baseY + (ry * sin(a)).toFloat()
                val isSun = i == activeIdx
                fillPaint.color = if (isSun) accentInt else if (i < activeIdx) inkInt else dotInt
                canvas.drawCircle(px, py, if (isSun) 5.4f * dp else 2.0f * dp, fillPaint)
            }
            // Centered digital time under the dome
            fitHeroText(timeText, rx * 1.3f, 28f, 16f)
            canvas.drawText(timeText, cx - heroPaint.measureText(timeText) / 2f, baseY - 8f * dp, heroPaint)
            canvas.drawText("00:00", pad, h - pad, labelPaint)
            canvas.drawText("12:00", cx - labelPaint.measureText("12:00") / 2f, h - pad, labelPaint)
            canvas.drawText("24:00", w - pad - labelPaint.measureText("24:00"), h - pad, labelPaint)
            return true
        }

        "time_roman_minimal" -> {
            val cx = w / 2f
            val cy = h / 2f
            val r = minSide * 0.40f
            // Outer architectural ring + inner minute ring
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.4f * dp
            canvas.drawCircle(cx, cy, r, strokePaint)
            canvas.drawCircle(cx, cy, r * 0.64f, strokePaint)
            val romans = listOf("XII" to -90.0, "III" to 0.0, "VI" to 90.0, "IX" to 180.0)
            val rp = Paint(inkLabelPaint).apply { textSize = 10.5f * dp }
            for ((txt, deg) in romans) {
                val a = deg * PI / 180.0
                val tx = cx + (r * 0.82f * cos(a)).toFloat()
                val ty = cy + (r * 0.82f * sin(a)).toFloat() + rp.textSize * 0.35f
                canvas.drawText(txt, tx - rp.measureText(txt) / 2f, ty, if (txt == "XII") accentLabelPaint else rp)
            }
            val hAng = (-90.0 + ((hour24 % 12) + minute / 60.0) * 30.0) * PI / 180.0
            val mAng = (-90.0 + minute * 6.0) * PI / 180.0
            val sAng = (-90.0 + second * 6.0) * PI / 180.0
            strokePaint.color = inkInt
            strokePaint.strokeWidth = 3.2f * dp
            canvas.drawLine(cx, cy, cx + (r * 0.44f * cos(hAng)).toFloat(), cy + (r * 0.44f * sin(hAng)).toFloat(), strokePaint)
            strokePaint.strokeWidth = 2.0f * dp
            canvas.drawLine(cx, cy, cx + (r * 0.62f * cos(mAng)).toFloat(), cy + (r * 0.62f * sin(mAng)).toFloat(), strokePaint)
            // Lollipop red seconds marker
            val sx = cx + (r * 0.64f * cos(sAng)).toFloat()
            val sy = cy + (r * 0.64f * sin(sAng)).toFloat()
            fillPaint.color = accentInt
            canvas.drawCircle(sx, sy, 3.6f * dp, fillPaint)
            fillPaint.color = inkInt
            canvas.drawCircle(cx, cy, 3.2f * dp, fillPaint)
            return true
        }

        "time_day_ring_clock" -> {
            val cx = w / 2f
            val cy = h / 2f
            val r = minSide * 0.41f
            for (hIdx in 0 until 24) {
                val a = (-90.0 + hIdx * 15.0) * PI / 180.0
                val isNow = hIdx == hour24
                val isQuarter = hIdx % 6 == 0
                strokePaint.color = when {
                    isNow -> accentInt
                    hIdx < hour24 -> inkInt
                    else -> dotInt
                }
                strokePaint.strokeWidth = if (isNow) 3.4f * dp else if (isQuarter) 2.2f * dp else 1.4f * dp
                val inner = if (isNow) r * 0.78f else if (isQuarter) r * 0.84f else r * 0.88f
                canvas.drawLine(
                    cx + (inner * cos(a)).toFloat(), cy + (inner * sin(a)).toFloat(),
                    cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat(), strokePaint
                )
            }
            fitHeroText(timeText, r * 1.25f, 24f, 14f)
            canvas.drawText(timeText, cx - heroPaint.measureText(timeText) / 2f, cy + heroPaint.textSize * 0.30f, heroPaint)
            val sub = dateUpper.take(6)
            canvas.drawText(sub, cx - labelPaint.measureText(sub) / 2f, cy + heroPaint.textSize * 0.75f, accentLabelPaint)
            return true
        }

        // ═══════════════════════════════════════════════════════════════════════
        // TELEMETRY & SYSTEM V2 (4 bespoke silhouettes)
        // ═══════════════════════════════════════════════════════════════════════
        "sys_gauge_cluster_4x2" -> {
            drawTopHeader("INSTRUMENT CLUSTER", "LIVE", rightAccent = true, leftDot = true)
            val gauges = listOf(
                Triple("BAT", "${tel.batteryPercent}%", tel.batteryPercent / 100f),
                Triple("RAM", "${(tel.ramPercent * 100).toInt()}%", tel.ramPercent),
                Triple("STR", "${(tel.storagePercent * 100).toInt()}%", tel.storagePercent)
            )
            val slotW = (w - pad * 2f) / 3f
            val cy = h * 0.62f
            val r = min(slotW * 0.42f, h * 0.32f)
            gauges.forEachIndexed { idx, (lbl, valTxt, frac) ->
                val cx = pad + slotW * idx + slotW / 2f
                val oval = RectF(cx - r, cy - r, cx + r, cy + r)
                strokePaint.color = dotInt
                strokePaint.strokeWidth = 4.5f * dp
                canvas.drawArc(oval, 150f, 240f, false, strokePaint)
                strokePaint.color = if (idx == 0) accentInt else inkInt
                canvas.drawArc(oval, 150f, 240f * frac.coerceIn(0.05f, 1f), false, strokePaint)
                // Needle
                val a = (150.0 + 240.0 * frac.coerceIn(0.05f, 1f)) * PI / 180.0
                strokePaint.color = accentInt
                strokePaint.strokeWidth = 1.8f * dp
                canvas.drawLine(cx, cy, cx + (r * 0.72f * cos(a)).toFloat(), cy + (r * 0.72f * sin(a)).toFloat(), strokePaint)
                fillPaint.color = inkInt
                canvas.drawCircle(cx, cy, 3f * dp, fillPaint)
                canvas.drawText(valTxt, cx - inkLabelPaint.measureText(valTxt) / 2f, cy + r * 0.78f, inkLabelPaint)
                canvas.drawText(lbl, cx - labelPaint.measureText(lbl) / 2f, h - pad, labelPaint)
            }
            return true
        }

        "sys_voltage_oscilloscope" -> {
            drawTopHeader("POWER SCOPE", "${tel.batteryVoltageMv}mV", rightAccent = true, leftDot = true)
            val scope = RectF(pad, pad + 18f * dp, w - pad, h - pad - 16f * dp)
            fillPaint.color = variantInt
            canvas.drawRoundRect(scope, 10f * dp, 10f * dp, fillPaint)
            // Oscilloscope reticle grid
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 0.9f * dp
            for (c in 1..5) {
                val gx = scope.left + scope.width() * (c / 6f)
                canvas.drawLine(gx, scope.top, gx, scope.bottom, strokePaint)
            }
            canvas.drawLine(scope.left, scope.centerY(), scope.right, scope.centerY(), strokePaint)
            // Live stepped voltage trace
            val path = Path()
            val samples = 24
            val vNorm = ((tel.batteryVoltageMv - 3400) / 1000f).coerceIn(0.2f, 0.9f)
            for (i in 0..samples) {
                val t = i.toFloat() / samples
                val px = scope.left + 8f * dp + (scope.width() - 16f * dp) * t
                val wave = sin(t * 4.5 * PI + (second % 6) * 0.4).toFloat() * 0.28f * vNorm
                val py = scope.centerY() - wave * scope.height() * 0.85f
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            strokePaint.color = inkInt
            strokePaint.strokeWidth = 2f * dp
            canvas.drawPath(path, strokePaint)
            // Leading red phosphor dot
            fillPaint.color = accentInt
            canvas.drawCircle(scope.right - 8f * dp, scope.centerY(), 3.6f * dp, fillPaint)
            val footL = String.format(Locale.US, "%.1f°C · %s", tel.batteryTempC, tel.batteryHealthLabel)
            canvas.drawText(footL, pad, h - pad, labelPaint)
            val footR = "${tel.batteryPercent}% CELL"
            canvas.drawText(footR, w - pad - accentLabelPaint.measureText(footR), h - pad, accentLabelPaint)
            return true
        }

        "sys_storage_treemap" -> {
            drawTopHeader("STORAGE MAP", "${(tel.storagePercent * 100).toInt()}%", rightAccent = true, leftDot = true)
            val area = RectF(pad, pad + 20f * dp, w - pad, h - pad - 18f * dp)
            val usedFrac = tel.storagePercent.coerceIn(0.18f, 0.84f)
            val splitX = area.left + area.width() * usedFrac
            val gap = 5f * dp
            // Used primary block (Ink)
            val usedRect = RectF(area.left, area.top, (splitX - gap / 2f).coerceAtLeast(area.left + 16f * dp), area.bottom)
            fillPaint.color = inkInt
            canvas.drawRoundRect(usedRect, 8f * dp, 8f * dp, fillPaint)
            // Free top-right block (Variant) + System bottom-right accent block
            val rightL = (splitX + gap / 2f).coerceAtMost(area.right - 16f * dp)
            val midY = area.top + area.height() * 0.62f
            fillPaint.color = variantInt
            canvas.drawRoundRect(RectF(rightL, area.top, area.right, midY - gap / 2f), 8f * dp, 8f * dp, fillPaint)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1f * dp
            canvas.drawRoundRect(RectF(rightL, area.top, area.right, midY - gap / 2f), 8f * dp, 8f * dp, strokePaint)
            fillPaint.color = accentInt
            canvas.drawRoundRect(RectF(rightL, midY + gap / 2f, area.right, area.bottom), 8f * dp, 8f * dp, fillPaint)
            val usedTxt = String.format(Locale.US, "%.0f/%.0f GB", tel.storageUsedGb, tel.storageTotalGb)
            canvas.drawText(usedTxt, pad, h - pad, labelPaint)
            return true
        }

        "sys_battery_pill_capsule" -> {
            drawTopHeader("POWER CELL", if (tel.isCharging) "CHARGING" else "${tel.batteryPercent}%", rightAccent = tel.isCharging, leftDot = true, leftDotActive = tel.isCharging)
            val capW = 9f * dp
            val body = RectF(pad, pad + 24f * dp, w - pad - capW - 4f * dp, h - pad - 22f * dp)
            // Outer battery chassis
            strokePaint.color = inkInt
            strokePaint.strokeWidth = 2f * dp
            canvas.drawRoundRect(body, 14f * dp, 14f * dp, strokePaint)
            // Protruding positive terminal cap
            val capH = body.height() * 0.40f
            fillPaint.color = if (tel.isCharging) accentInt else inkInt
            canvas.drawRoundRect(
                RectF(body.right + 3f * dp, body.centerY() - capH / 2f, w - pad, body.centerY() + capH / 2f),
                4f * dp, 4f * dp, fillPaint
            )
            // 10 internal power chambers
            val chambers = 10
            val litChambers = ((tel.batteryPercent / 100f) * chambers).toInt().coerceIn(1, chambers)
            val innerPad = 6f * dp
            val chGap = 4f * dp
            val chW = (body.width() - innerPad * 2f - chGap * (chambers - 1)) / chambers
            for (i in 0 until chambers) {
                val left = body.left + innerPad + i * (chW + chGap)
                val isHead = i == litChambers - 1
                fillPaint.color = when {
                    isHead -> accentInt
                    i < litChambers -> inkInt
                    else -> dotInt
                }
                canvas.drawRoundRect(
                    RectF(left, body.top + innerPad, left + chW, body.bottom - innerPad),
                    4f * dp, 4f * dp, fillPaint
                )
            }
            val footL = "${tel.batteryVoltageMv}mV · ${String.format(Locale.US, "%.1f°C", tel.batteryTempC)}"
            canvas.drawText(footL, pad, h - pad, labelPaint)
            val footR = "${tel.batteryPercent}%"
            canvas.drawText(footR, w - pad - accentLabelPaint.measureText(footR), h - pad, accentLabelPaint)
            return true
        }

        // ═══════════════════════════════════════════════════════════════════════
        // FOCUS & CALENDAR V2 (4 bespoke silhouettes)
        // ═══════════════════════════════════════════════════════════════════════
        "focus_kanban_sprint" -> {
            val title = config.customTitle.ifBlank { "SPRINT BOARD" }.uppercase(Locale.US)
            drawTopHeader(title, "TAP ADVANCE", rightAccent = true, leftDot = true)
            val items = config.customNote.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                .ifEmpty { listOf("Draft spec", "Build UI", "Ship release") }
            val doneCount = Integer.bitCount(config.bitmaskState and 0b111).coerceIn(0, 3)
            val colTop = pad + 22f * dp
            val colBot = h - pad - 18f * dp
            val gap = 8f * dp
            val colW = (w - pad * 2f - gap * 2f) / 3f
            val cols = listOf("TODO", "DOING", "DONE")
            cols.forEachIndexed { cIdx, cTitle ->
                val rect = RectF(pad + cIdx * (colW + gap), colTop, pad + cIdx * (colW + gap) + colW, colBot)
                fillPaint.color = variantInt
                canvas.drawRoundRect(rect, 12f * dp, 12f * dp, fillPaint)
                strokePaint.color = if (cIdx == 1) accentInt else borderInt
                strokePaint.strokeWidth = 1.1f * dp
                canvas.drawRoundRect(rect, 12f * dp, 12f * dp, strokePaint)
                canvas.drawText(cTitle, rect.left + 8f * dp, rect.top + 16f * dp, if (cIdx == 1) accentLabelPaint else labelPaint)
                var cardY = rect.top + 26f * dp
                items.forEachIndexed { idx, task ->
                    val bucket = when {
                        idx < doneCount -> 2
                        idx == doneCount -> 1
                        else -> 0
                    }
                    if (bucket == cIdx && cardY + 38f * dp < rect.bottom) {
                        val cardR = RectF(rect.left + 6f * dp, cardY, rect.right - 6f * dp, cardY + 34f * dp)
                        fillPaint.color = surfaceInt
                        canvas.drawRoundRect(cardR, 8f * dp, 8f * dp, fillPaint)
                        val tp = Paint(bodyPaint).apply { textSize = 9.5f * dp; color = if (cIdx == 2) mutedInt else inkInt }
                        drawWrappedText(task, cardR.left + 6f * dp, cardR.top + 14f * dp, cardR.width() - 12f * dp, 2, tp)
                        cardY += 40f * dp
                    }
                }
            }
            drawDotBar(h - pad - 4f * dp, doneCount / 3f, 12)
            return true
        }

        "focus_quarter_progress" -> {
            val month = cal.get(Calendar.MONTH) // 0..11
            val currentQ = (month / 3) + 1 // 1..4
            val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
            val daysInYear = cal.getActualMaximum(Calendar.DAY_OF_YEAR)
            val qLen = (daysInYear / 4f)
            val qElapsed = ((dayOfYear - ((currentQ - 1) * qLen)).coerceIn(1f, qLen))
            val qPct = (qElapsed / qLen).coerceIn(0.05f, 1f)
            val qDaysLeft = (qLen - qElapsed).toInt().coerceAtLeast(0)
            drawTopHeader("QUARTER MATRIX", "Q$currentQ · ${(qPct * 100).toInt()}%", rightAccent = true, leftDot = true)
            val topY = pad + 22f * dp
            val botY = h - pad - 18f * dp
            val gap = 8f * dp
            val boxW = (w - pad * 2f - gap * 3f) / 4f
            for (q in 1..4) {
                val rect = RectF(pad + (q - 1) * (boxW + gap), topY, pad + (q - 1) * (boxW + gap) + boxW, botY)
                fillPaint.color = variantInt
                canvas.drawRoundRect(rect, 10f * dp, 10f * dp, fillPaint)
                val fillFrac = when {
                    q < currentQ -> 1f
                    q == currentQ -> qPct
                    else -> 0f
                }
                if (fillFrac > 0f) {
                    val fillH = rect.height() * fillFrac
                    fillPaint.color = if (q == currentQ) accentInt else inkInt
                    canvas.drawRoundRect(RectF(rect.left, rect.bottom - fillH, rect.right, rect.bottom), 10f * dp, 10f * dp, fillPaint)
                }
                val qp = Paint(inkLabelPaint).apply {
                    color = if (q < currentQ) surfaceInt else inkInt
                    textSize = 11f * dp
                }
                canvas.drawText("Q$q", rect.centerX() - qp.measureText("Q$q") / 2f, rect.top + 16f * dp, qp)
            }
            canvas.drawText("$qDaysLeft DAYS LEFT IN Q$currentQ", pad, h - pad, labelPaint)
            return true
        }

        "cal_year_dots_wide" -> {
            val week = cal.get(Calendar.WEEK_OF_YEAR).coerceIn(1, 52)
            drawTopHeader("52 WEEKS", "WK $week / 52", rightAccent = true, leftDot = true)
            val cols = 13
            val rows = 4
            val gridTop = pad + 20f * dp
            val gridBot = h - pad - 14f * dp
            val dx = (w - pad * 2f) / cols
            val dy = (gridBot - gridTop) / rows
            val r = min(dx, dy) * 0.31f
            for (i in 0 until 52) {
                val c = i % cols
                val row = i / cols
                val cx = pad + c * dx + dx / 2f
                val cy = gridTop + row * dy + dy / 2f
                val isNow = i == week - 1
                fillPaint.color = when {
                    isNow -> accentInt
                    i < week - 1 -> inkInt
                    else -> dotInt
                }
                canvas.drawCircle(cx, cy, if (isNow) r * 1.28f else r, fillPaint)
            }
            canvas.drawText("${52 - week} WEEKS REMAINING", pad, h - pad, labelPaint)
            return true
        }

        "focus_deep_work_card" -> {
            val title = config.customTitle.ifBlank { "DEEP WORK" }.uppercase(Locale.US)
            val running = config.isTimerRunning
            val elapsed = if (running) ((snapshot.nowMillis - config.timerStartedAtMillis) / 1000L).toInt().coerceAtLeast(0) else 0
            val totalSec = (config.goalValue.coerceAtLeast(5) * 60)
            val remSec = (config.timerDurationSec - elapsed).coerceIn(0, totalSec)
            val timerStr = String.format(Locale.US, "%02d:%02d", remSec / 60, remSec % 60)
            drawTopHeader(title, if (running) "RUNNING" else "TAP START", rightAccent = running, leftDot = true, leftDotActive = running)
            // Left tape counter window
            val deck = RectF(pad, pad + 20f * dp, w * 0.56f, h - pad - 18f * dp)
            fillPaint.color = variantInt
            canvas.drawRoundRect(deck, 12f * dp, 12f * dp, fillPaint)
            strokePaint.color = if (running) accentInt else borderInt
            strokePaint.strokeWidth = 1.4f * dp
            canvas.drawRoundRect(deck, 12f * dp, 12f * dp, strokePaint)
            fitHeroText(timerStr, deck.width() - 16f * dp, 30f, 18f)
            canvas.drawText(timerStr, deck.centerX() - heroPaint.measureText(timerStr) / 2f, deck.centerY() + heroPaint.textSize * 0.34f, heroPaint)
            // Right session readout + Play/Pause badge
            val rx = w * 0.62f
            canvas.drawText("SESSION", rx, pad + 34f * dp, labelPaint)
            canvas.drawText("${config.goalValue} MIN", rx, pad + 50f * dp, inkLabelPaint)
            val pill = RectF(rx, pad + 60f * dp, w - pad, h - pad - 18f * dp)
            fillPaint.color = if (running) accentInt else inkInt
            canvas.drawRoundRect(pill, 10f * dp, 10f * dp, fillPaint)
            val act = if (running) "PAUSE" else "START"
            val ap = Paint(inkLabelPaint).apply { color = surfaceInt }
            canvas.drawText(act, pill.centerX() - ap.measureText(act) / 2f, pill.centerY() + 3.5f * dp, ap)
            drawDotBar(h - pad - 4f * dp, 1f - (remSec.toFloat() / totalSec.coerceAtLeast(1)), 18)
            return true
        }

        // ═══════════════════════════════════════════════════════════════════════
        // HABITS & LIFE V2 (4 bespoke silhouettes)
        // ═══════════════════════════════════════════════════════════════════════
        "well_caffeine_curve" -> {
            val cups = config.currentValue.coerceIn(0, 12)
            val goal = config.goalValue.coerceIn(2, 8)
            drawTopHeader("CAFFEINE", "$cups / $goal CUPS", rightAccent = cups >= goal, leftDot = true)
            val graph = RectF(pad, pad + 20f * dp, w * 0.66f, h - pad - 16f * dp)
            // Half-life decay curve
            val path = Path()
            val steps = 20
            val peak = (cups.toFloat() / goal.toFloat()).coerceIn(0.15f, 1f)
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val px = graph.left + graph.width() * t
                val decay = peak * kotlin.math.exp((-2.2 * t).toDouble()).toFloat()
                val py = graph.bottom - decay * graph.height() * 0.90f
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            strokePaint.color = inkInt
            strokePaint.strokeWidth = 2.2f * dp
            canvas.drawPath(path, strokePaint)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1f * dp
            canvas.drawLine(graph.left, graph.bottom, graph.right, graph.bottom, strokePaint)
            fillPaint.color = accentInt
            canvas.drawCircle(graph.left, graph.bottom - peak * graph.height() * 0.90f, 4f * dp, fillPaint)
            // Right mg readout
            val rx = w * 0.71f
            val mg = "${cups * 80}mg"
            fitHeroText(mg, w - pad - rx, 22f, 14f)
            canvas.drawText(mg, rx, h * 0.54f, heroPaint)
            canvas.drawText("TAP +1 CUP", rx, h - pad, accentLabelPaint)
            canvas.drawText("HALF-LIFE ~5H", pad, h - pad, labelPaint)
            return true
        }

        "well_meditation_gong" -> {
            val active = config.isTimerRunning
            drawTopHeader("ZEN GONG", if (active) "BREATHE" else "TAP", rightAccent = active, leftDot = true, leftDotActive = active)
            val cx = w / 2f
            val cy = h * 0.54f
            val maxR = minSide * 0.34f
            val rings = 4
            for (i in 1..rings) {
                val r = maxR * (i / rings.toFloat())
                strokePaint.color = when {
                    active && i == 1 -> accentInt
                    active -> inkInt
                    else -> borderInt
                }
                strokePaint.strokeWidth = (if (i == 1) 2.2f else 1.2f) * dp
                canvas.drawCircle(cx, cy, r, strokePaint)
            }
            fillPaint.color = accentInt
            canvas.drawCircle(cx, cy, if (active) 7.2f * dp else 5.0f * dp, fillPaint)
            val foot = if (active) "STILLNESS ACTIVE" else "TAP FOR CALM"
            canvas.drawText(foot, cx - labelPaint.measureText(foot) / 2f, h - pad, labelPaint)
            return true
        }

        "well_weekly_scorecard" -> {
            val title = config.customTitle.ifBlank { "DAILY HABIT" }.uppercase(Locale.US)
            val doneToday = (config.bitmaskState and (1 shl 6)) != 0
            drawTopHeader(title, if (doneToday) "DONE TODAY" else "TAP TODAY", rightAccent = doneToday, leftDot = true, leftDotActive = doneToday)
            val days = listOf("M", "T", "W", "T", "F", "S", "S")
            val heights = listOf(0.82f, 0.95f, 0.68f, 0.90f, 0.76f, 0.55f, if (doneToday) 1.0f else 0.25f)
            val topY = pad + 22f * dp
            val botY = h - pad - 18f * dp
            val colW = (w - pad * 2f) / 7f
            val barW = min(colW * 0.46f, 16f * dp)
            days.forEachIndexed { idx, d ->
                val cx = pad + idx * colW + colW / 2f
                val barRect = RectF(cx - barW / 2f, topY, cx + barW / 2f, botY)
                fillPaint.color = variantInt
                canvas.drawRoundRect(barRect, barW / 2f, barW / 2f, fillPaint)
                val fillH = barRect.height() * heights[idx]
                fillPaint.color = if (idx == 6 && doneToday) accentInt else if (idx == 6) dotInt else inkInt
                canvas.drawRoundRect(RectF(barRect.left, barRect.bottom - fillH, barRect.right, barRect.bottom), barW / 2f, barW / 2f, fillPaint)
                val p = if (idx == 6) accentLabelPaint else labelPaint
                canvas.drawText(d, cx - p.measureText(d) / 2f, h - pad, p)
            }
            return true
        }

        "well_step_odometer" -> {
            val title = config.customTitle.ifBlank { "REPS LOG" }.uppercase(Locale.US)
            drawTopHeader(title, "TAP +1", rightAccent = true, leftDot = true)
            val valueStr = String.format(Locale.US, "%04d", config.currentValue.coerceIn(0, 9999))
            val drumTop = pad + 22f * dp
            val drumBot = h - pad - 20f * dp
            val gap = 8f * dp
            val drumW = (w - pad * 2f - gap * 3f) / 4f
            for (i in 0 until 4) {
                val rect = RectF(pad + i * (drumW + gap), drumTop, pad + i * (drumW + gap) + drumW, drumBot)
                val isLast = i == 3
                fillPaint.color = if (isLast) accentInt else variantInt
                canvas.drawRoundRect(rect, 10f * dp, 10f * dp, fillPaint)
                strokePaint.color = borderInt
                strokePaint.strokeWidth = 1f * dp
                canvas.drawRoundRect(rect, 10f * dp, 10f * dp, strokePaint)
                val ch = valueStr[i].toString()
                fitHeroText(ch, drumW * 0.65f, 34f, 20f)
                heroPaint.color = if (isLast) surfaceInt else inkInt
                canvas.drawText(ch, rect.centerX() - heroPaint.measureText(ch) / 2f, rect.centerY() + heroPaint.textSize * 0.34f, heroPaint)
            }
            heroPaint.color = inkInt
            val goal = config.goalValue.coerceAtLeast(10)
            drawDotBar(h - pad - 4f * dp, (config.currentValue.toFloat() / goal).coerceIn(0f, 1f), 16)
            return true
        }

        else -> return false
    }
}
