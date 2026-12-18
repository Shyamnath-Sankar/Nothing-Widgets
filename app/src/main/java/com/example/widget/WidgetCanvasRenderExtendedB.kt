package com.example.widget

import android.graphics.Paint
import android.graphics.RectF
import com.example.data.telemetry.AstronomyCalculator
import com.example.model.WidgetCatalog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun WidgetDrawCtx.drawExtendedB() {
    val spec = WidgetCatalog.getSpec(config.widgetTypeId)
    val tpl = spec.renderTemplate
    val seed = spec.accentSeed
    val tag = spec.badgeTag.ifBlank { spec.name.uppercase(Locale.US).take(10) }
    val tel = snapshot.telemetry
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    when (tpl) {
        // =========================================================================
        // TIME & WORLD CLOCKS TEMPLATES
        // =========================================================================
        "time_stacked_hero" -> {
            val parts = timeText.split(":")
            val hh = parts.getOrElse(0) { "12" }.padStart(2, '0')
            val mm = parts.getOrElse(1) { "00" }.padStart(2, '0')
            when (seed) {
                1 -> {
                    drawTopHeader(dateUpper, "", leftDot = true)
                    fitHeroText(timeText, w - pad * 2, 34f)
                    canvas.drawText(timeText, pad, h - pad - 4f * dp, heroPaint)
                }
                2 -> {
                    val mid = w / 2f
                    fillPaint.color = variantInt
                    canvas.drawRoundRect(RectF(pad, pad, mid - 4f * dp, h - pad), 14f * dp, 14f * dp, fillPaint)
                    fitHeroText(hh, mid - pad * 2, 46f)
                    val fm = heroPaint.fontMetrics
                    val cy = h / 2f - (fm.ascent + fm.descent) / 2f
                    canvas.drawText(hh, (pad + mid - 4f * dp) / 2f - heroPaint.measureText(hh) / 2f, cy, heroPaint)
                    canvas.drawText(mm, (mid + 4f * dp + w - pad) / 2f - heroPaint.measureText(mm) / 2f, cy, heroPaint)
                    fillPaint.color = accentInt
                    canvas.drawCircle(mid, h / 2f, 3.6f * dp, fillPaint)
                }
                3 -> {
                    drawTopHeader(dateUpper, "W${cal.get(Calendar.WEEK_OF_YEAR)}", rightAccent = true, leftDot = true)
                    fitHeroText(hh, w - pad * 2, 82f)
                    canvas.drawText(hh, pad, h * 0.48f, heroPaint)
                    val mPaint = Paint(heroPaint).apply { color = mutedInt }
                    canvas.drawText(mm, pad, h * 0.80f, mPaint)
                    drawDotBar(h - pad - 6f * dp, (hour24 * 60 + minute) / 1440f, 20)
                }
                else -> {
                    drawTopHeader(tag, if (config.use24Hour) "24H" else AstronomyCalculator.formatAmPm(snapshot.nowMillis), rightAccent = true)
                    fitHeroText(hh, w - pad * 2, 42f)
                    canvas.drawText(hh, pad, h * 0.52f, heroPaint)
                    strokePaint.color = accentInt
                    strokePaint.strokeWidth = 1.6f * dp
                    canvas.drawLine(pad, h * 0.58f, w - pad, h * 0.58f, strokePaint)
                    canvas.drawText(mm, pad, h * 0.88f, heroPaint)
                }
            }
        }

        "time_seven_seg" -> {
            drawTopHeader(tag, dateUpper, rightAccent = seed == 1, leftDot = true)
            val txt = if (seed == 1) String.format(Locale.US, "%s:%02d", timeText, second) else timeText
            fitHeroText(txt, w - pad * 2, if (isWide) 46f else 32f)
            canvas.drawText(txt, pad, h * 0.60f, heroPaint)
            val prog = if (seed == 2) (hour24 * 60 + minute) / 1440f else second / 60f
            drawDotBar(h - pad - 5f * dp, prog, if (isWide) 18 else 10)
        }

        "time_bauhaus_dial" -> {
            val isHybridWide = isWide && seed == 2
            val cx = if (isHybridWide) pad + minSide * 0.36f else w / 2f
            val cy = h / 2f
            val r = minSide * (if (isHybridWide) 0.34f else 0.41f)
            val marks = when (seed) {
                3 -> 4
                4 -> 24
                else -> 12
            }
            for (i in 0 until marks) {
                val a = (-90.0 + i * (360.0 / marks)) * PI / 180.0
                val card = i % (marks / 4).coerceAtLeast(1) == 0
                fillPaint.color = if (card) inkInt else dotInt
                canvas.drawCircle(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat(), (if (card) 2.8f else 1.5f) * dp, fillPaint)
            }
            val hAng = (-90.0 + ((hour24 % 12) + minute / 60.0) * 30.0) * PI / 180.0
            val mAng = (-90.0 + (minute + second / 60.0) * 6.0) * PI / 180.0
            val sAng = (-90.0 + second * 6.0) * PI / 180.0
            if (seed == 4) {
                drawDotRing(cx, cy, r * 0.68f, (hour24 % 12) / 12f, 12)
                fillPaint.color = inkInt
                canvas.drawCircle(cx + (r * 0.68f * cos(hAng)).toFloat(), cy + (r * 0.68f * sin(hAng)).toFloat(), 5.5f * dp, fillPaint)
                fillPaint.color = accentInt
                canvas.drawCircle(cx + (r * cos(mAng)).toFloat(), cy + (r * sin(mAng)).toFloat(), 4.5f * dp, fillPaint)
            } else {
                if (seed == 1) {
                    drawDotRing(cx, cy + r * 0.36f, r * 0.24f, tel.batteryPercent / 100f, 10)
                }
                if (seed == 5) {
                    strokePaint.color = dotInt
                    strokePaint.strokeWidth = 1.2f * dp
                    canvas.drawCircle(cx, cy, r * 0.60f, strokePaint)
                }
                strokePaint.color = inkInt
                strokePaint.strokeWidth = 3.2f * dp
                canvas.drawLine(cx, cy, cx + (r * 0.48f * cos(hAng)).toFloat(), cy + (r * 0.48f * sin(hAng)).toFloat(), strokePaint)
                strokePaint.strokeWidth = 2.0f * dp
                canvas.drawLine(cx, cy, cx + (r * 0.76f * cos(mAng)).toFloat(), cy + (r * 0.76f * sin(mAng)).toFloat(), strokePaint)
                strokePaint.color = accentInt
                strokePaint.strokeWidth = 1.4f * dp
                canvas.drawLine(cx, cy, cx + (r * 0.84f * cos(sAng)).toFloat(), cy + (r * 0.84f * sin(sAng)).toFloat(), strokePaint)
                fillPaint.color = accentInt
                canvas.drawCircle(cx + (r * 0.84f * cos(sAng)).toFloat(), cy + (r * 0.84f * sin(sAng)).toFloat(), 3.2f * dp, fillPaint)
                canvas.drawCircle(cx, cy, 3.0f * dp, fillPaint)
            }
            if (isHybridWide) {
                val rx = cx + r + 18f * dp
                canvas.drawText(dateUpper, rx, pad + 20f * dp, accentLabelPaint)
                fitHeroText(timeText, w - rx - pad, 34f)
                canvas.drawText(timeText, rx, h * 0.62f, heroPaint)
                canvas.drawText("HYBRID PRECISION", rx, h - pad, labelPaint)
            }
        }

        "time_world_city" -> {
            when (seed) {
                4 -> {
                    val cities = listOf("LDN" to "Europe/London", "NYC" to "America/New_York", "TYO" to "Asia/Tokyo")
                    drawTopHeader("WORLD STRIP", "UTC", rightAccent = true)
                    val cw = (w - pad * 2) / 3f
                    cities.forEachIndexed { idx, (code, tz) ->
                        val lx = pad + idx * cw
                        val t = AstronomyCalculator.formatTime(snapshot.nowMillis, config.use24Hour, tz)
                        canvas.drawText(code, lx, h * 0.44f, if (idx == 0) accentLabelPaint else labelPaint)
                        fitHeroText(t, cw - 8f * dp, 24f)
                        canvas.drawText(t, lx, h * 0.76f, heroPaint)
                    }
                }
                3 -> {
                    val tzId = config.timezoneId.ifBlank { "Europe/London" }
                    val city = (WidgetCatalog.curatedTimezones.firstOrNull { it.first == tzId }?.second ?: tzId.substringAfterLast("/")).uppercase(Locale.US)
                    val remote = AstronomyCalculator.formatTime(snapshot.nowMillis, config.use24Hour, tzId)
                    val deltaHrs = (TimeZone.getTimeZone(tzId).getOffset(snapshot.nowMillis) - TimeZone.getDefault().getOffset(snapshot.nowMillis)) / 3_600_000
                    val deltaStr = if (deltaHrs >= 0) "+${deltaHrs}H" else "${deltaHrs}H"
                    drawTopHeader("LOCAL · $city", deltaStr, rightAccent = true)
                    fitHeroText(timeText, w * 0.44f, 34f)
                    canvas.drawText(timeText, pad, h * 0.66f, heroPaint)
                    val rx = w * 0.54f
                    canvas.drawText(remote, rx, h * 0.66f, Paint(heroPaint).apply { color = mutedInt })
                    drawDotBar(h - pad - 4f * dp, (hour24 / 24f), 16)
                }
                else -> {
                    val defaultTz = when (seed) {
                        1 -> "Europe/London"
                        2 -> "America/New_York"
                        else -> "Asia/Tokyo"
                    }
                    val tzId = config.timezoneId.ifBlank { defaultTz }
                    val city = config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(10)
                    val remote = AstronomyCalculator.formatTime(snapshot.nowMillis, config.use24Hour, tzId)
                    val rCal = Calendar.getInstance(TimeZone.getTimeZone(tzId)).apply { timeInMillis = snapshot.nowMillis }
                    val isDay = rCal.get(Calendar.HOUR_OF_DAY) in 6..18
                    drawTopHeader(city, if (isDay) "DAY" else "NIGHT", rightAccent = !isDay, leftDot = true)
                    fitHeroText(remote, w - pad * 2, 34f)
                    canvas.drawText(remote, pad, h * 0.62f, heroPaint)
                    canvas.drawText(tzId.substringAfterLast("/").uppercase(Locale.US), pad, h - pad, labelPaint)
                }
            }
        }

        "time_metric_day" -> {
            val dayFrac = (hour24 * 3600 + minute * 60 + second) / 86400f
            if (seed == 1) {
                val beats = (dayFrac * 1000f).toInt().coerceIn(0, 999)
                val decH = (dayFrac * 10f).toInt()
                val decM = ((dayFrac * 1000f).toInt() % 100)
                drawTopHeader("METRIC TIME", "@$beats", rightAccent = true)
                val str = String.format(Locale.US, "%d:%02d", decH, decM)
                fitHeroText(str, w - pad * 2, 34f)
                canvas.drawText(str, pad, h * 0.60f, heroPaint)
                drawDotBar(h - pad - 5f * dp, dayFrac, 10)
            } else {
                val pct = (dayFrac * 100f).roundToInt()
                drawTopHeader("DAY ELAPSED", "$pct%", rightAccent = true, leftDot = true)
                fitHeroText(timeText, w - pad * 2, 42f)
                canvas.drawText(timeText, pad, h * 0.62f, heroPaint)
                drawDotBar(h - pad - 5f * dp, dayFrac, 18)
            }
        }

        // =========================================================================
        // DEVICE TELEMETRY & SYSTEM TEMPLATES
        // =========================================================================
        "sys_battery_cells" -> {
            val pct = tel.batteryPercent
            when (seed) {
                1 -> {
                    drawTopHeader("CELL", "$pct%", rightAccent = tel.isCharging)
                    val capW = 46f * dp
                    val capH = h - pad * 2 - 26f * dp
                    val left = (w - capW) / 2f
                    val top = pad + 22f * dp
                    strokePaint.color = borderInt
                    strokePaint.strokeWidth = 1.8f * dp
                    canvas.drawRoundRect(RectF(left, top, left + capW, top + capH), 10f * dp, 10f * dp, strokePaint)
                    val rows = 8
                    val lit = ((pct / 100f) * rows).roundToInt().coerceIn(0, rows)
                    val rowH = (capH - 12f * dp) / rows
                    for (r in 0 until rows) {
                        val idxFromBot = rows - 1 - r
                        fillPaint.color = when {
                            idxFromBot == lit - 1 && lit > 0 -> accentInt
                            idxFromBot < lit -> inkInt
                            else -> dotInt
                        }
                        canvas.drawRoundRect(RectF(left + 7f * dp, top + 6f * dp + r * rowH + 2f * dp, left + capW - 7f * dp, top + 6f * dp + (r + 1) * rowH - 2f * dp), 3f * dp, 3f * dp, fillPaint)
                    }
                }
                2 -> {
                    drawTopHeader("10-BLOCK CELL", if (tel.isCharging) "CHARGING" else "$pct%", rightAccent = true)
                    val blocks = 10
                    val lit = (pct / 10).coerceIn(0, blocks)
                    val bw = (w - pad * 2) / blocks
                    val topY = h * 0.36f
                    val botY = h - pad - 18f * dp
                    for (i in 0 until blocks) {
                        fillPaint.color = when {
                            i == lit - 1 && lit > 0 -> accentInt
                            i < lit -> inkInt
                            else -> dotInt
                        }
                        canvas.drawRoundRect(RectF(pad + i * bw + 2.5f * dp, topY, pad + (i + 1) * bw - 2.5f * dp, botY), 5f * dp, 5f * dp, fillPaint)
                    }
                    canvas.drawText("${tel.batteryVoltageMv} mV · ${String.format(Locale.US, "%.1f°C", tel.batteryTempC)}", pad, h - pad, labelPaint)
                }
                3 -> {
                    drawTopHeader("POWER", if (tel.isCharging) "CHG" else "BAT", rightAccent = tel.isCharging, leftDot = true, leftDotActive = tel.isCharging)
                    fitHeroText("$pct%", w - pad * 2, 36f)
                    canvas.drawText("$pct%", pad, h * 0.58f, heroPaint)
                    canvas.drawText("${tel.batteryVoltageMv} mV", pad, h - pad, labelPaint)
                }
                4 -> {
                    val estHrs = (pct * 0.16f).roundToInt().coerceAtLeast(1)
                    drawTopHeader("POWER RESERVE", if (tel.isPowerSaveMode) "SAVER ON" else "~${estHrs}H LEFT", rightAccent = true)
                    fitHeroText("$pct%", w - pad * 2, 40f)
                    canvas.drawText("$pct%", pad, h * 0.60f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, pct / 100f, 16)
                }
                5 -> {
                    drawTopHeader("POWER MONOLITH", tel.batteryHealthLabel, rightAccent = true, leftDot = true)
                    drawDotRing(w / 2f, h * 0.44f, minSide * 0.28f, pct / 100f, 28)
                    fitHeroText("$pct%", minSide * 0.42f, 44f)
                    canvas.drawText("$pct%", w / 2f - heroPaint.measureText("$pct%") / 2f, h * 0.48f, heroPaint)
                    canvas.drawText(if (tel.isCharging) "CHARGING · ACTIVE" else "DISCHARGING · NORMAL", pad, h * 0.80f, accentLabelPaint)
                    canvas.drawText("${String.format(Locale.US, "%.1f°C", tel.batteryTempC)} · ${tel.batteryVoltageMv} mV", pad, h - pad, labelPaint)
                }
                else -> {
                    drawTopHeader("BATTERY", if (tel.isCharging) "CHARGING" else "LIVE", rightAccent = tel.isCharging, leftDot = true)
                    fitHeroText("$pct%", w - pad * 2, 46f)
                    canvas.drawText("$pct%", pad, h * 0.62f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, pct / 100f, 18)
                }
            }
        }

        "sys_metric_gauge" -> {
            when (seed) {
                0, 5 -> {
                    val state = if (tel.batteryTempC >= 39f) "WARM" else if (tel.batteryTempC >= 33f) "NOMINAL" else "COOL"
                    drawTopHeader(tag, state, rightAccent = tel.batteryTempC >= 37f)
                    val tStr = String.format(Locale.US, "%.1f°", tel.batteryTempC)
                    fitHeroText(tStr, w - pad * 2, 34f)
                    canvas.drawText(tStr, pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, ((tel.batteryTempC - 20f) / 28f).coerceIn(0f, 1f), 10)
                }
                1 -> {
                    drawTopHeader("VOLTAGE", "CELL", rightAccent = true)
                    val v = String.format(Locale.US, "%.2fV", tel.batteryVoltageMv / 1000f)
                    fitHeroText(v, w - pad * 2, 30f)
                    canvas.drawText(v, pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, ((tel.batteryVoltageMv - 3400f) / 1000f).coerceIn(0f, 1f), 10)
                }
                2 -> {
                    val cx = w / 2f
                    val cy = h / 2f
                    drawDotRing(cx, cy, minSide * 0.39f, tel.storagePercent, 22)
                    val s = "${(tel.storagePercent * 100).roundToInt()}%"
                    fitHeroText(s, minSide * 0.50f, 24f)
                    canvas.drawText(s, cx - heroPaint.measureText(s) / 2f, cy + 5f * dp, heroPaint)
                    canvas.drawText("FLASH", cx - labelPaint.measureText("FLASH") / 2f, cy + 19f * dp, labelPaint)
                }
                3 -> {
                    val freeGb = (tel.storageTotalGb - tel.storageUsedGb).coerceAtLeast(0f)
                    drawTopHeader("FREE FLASH", "${tel.storageTotalGb.roundToInt()}G", rightAccent = true)
                    val fStr = String.format(Locale.US, "%.0fG", freeGb)
                    fitHeroText(fStr, w - pad * 2, 36f)
                    canvas.drawText(fStr, pad, h * 0.60f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, 1f - tel.storagePercent, 10)
                }
                4 -> {
                    val cx = w / 2f
                    val cy = h * 0.62f
                    val rad = minSide * 0.38f
                    val dots = 15
                    val active = (tel.ramPercent * dots).roundToInt().coerceIn(0, dots)
                    for (i in 0 until dots) {
                        val a = (-180.0 + (180.0 * i / (dots - 1))) * PI / 180.0
                        fillPaint.color = when {
                            i == active - 1 && active > 0 -> accentInt
                            i < active -> inkInt
                            else -> dotInt
                        }
                        canvas.drawCircle(cx + (rad * cos(a)).toFloat(), cy + (rad * sin(a)).toFloat(), 2.8f * dp, fillPaint)
                    }
                    val txt = "${(tel.ramPercent * 100).roundToInt()}%"
                    fitHeroText(txt, w - pad * 2, 26f)
                    canvas.drawText(txt, cx - heroPaint.measureText(txt) / 2f, cy + 2f * dp, heroPaint)
                    canvas.drawText("RAM PRESSURE", pad, h - pad, labelPaint)
                }
                else -> {
                    drawTopHeader("VITALS", "SYS", rightAccent = true)
                    val freeGb = (tel.storageTotalGb - tel.storageUsedGb).coerceAtLeast(0f)
                    fitHeroText("${tel.batteryPercent}%", w - pad * 2, 30f)
                    canvas.drawText("${tel.batteryPercent}%", pad, h * 0.54f, heroPaint)
                    canvas.drawText("${String.format(Locale.US, "%.1f°C", tel.batteryTempC)} · ${freeGb.roundToInt()}G FREE", pad, h - pad, labelPaint)
                }
            }
        }

        "sys_dual_vital" -> {
            when (seed) {
                0 -> {
                    drawTopHeader("BATTERY HEALTH", tel.batteryHealthLabel, rightAccent = true, leftDot = true)
                    val cols = listOf("LEVEL" to "${tel.batteryPercent}%", "TEMP" to String.format(Locale.US, "%.1f°", tel.batteryTempC), "VOLT" to "${tel.batteryVoltageMv}")
                    val cw = (w - pad * 2) / 3f
                    cols.forEachIndexed { idx, (k, v) ->
                        val lx = pad + idx * cw
                        canvas.drawText(k, lx, h * 0.44f, labelPaint)
                        fitHeroText(v, cw - 6f * dp, 24f)
                        canvas.drawText(v, lx, h * 0.76f, heroPaint)
                    }
                }
                1 -> {
                    drawTopHeader("STORAGE MATRIX", "${(tel.storagePercent * 100).roundToInt()}%", rightAccent = true)
                    val cols = 8
                    val rows = 4
                    val lit = (tel.storagePercent * cols * rows).roundToInt().coerceIn(1, cols * rows)
                    val topY = pad + 22f * dp
                    val cw = (w - pad * 2) / cols
                    val rh = (h - topY - pad - 14f * dp) / rows
                    var n = 0
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            n++
                            fillPaint.color = when {
                                n == lit -> accentInt
                                n < lit -> inkInt
                                else -> dotInt
                            }
                            canvas.drawRoundRect(RectF(pad + c * cw + 2f * dp, topY + r * rh + 2f * dp, pad + (c + 1) * cw - 2f * dp, topY + (r + 1) * rh - 2f * dp), 3f * dp, 3f * dp, fillPaint)
                        }
                    }
                    canvas.drawText(String.format(Locale.US, "%.0f / %.0f GB USED", tel.storageUsedGb, tel.storageTotalGb), pad, h - pad, labelPaint)
                }
                2 -> {
                    drawTopHeader("MEMORY LOAD", "${(tel.ramPercent * 100).roundToInt()}%", rightAccent = true)
                    val txt = String.format(Locale.US, "%.1f / %.0f GB", tel.ramUsedGb, tel.ramTotalGb)
                    fitHeroText(txt, w - pad * 2, 30f)
                    canvas.drawText(txt, pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, tel.ramPercent, 18)
                }
                3 -> {
                    val mid = w / 2f
                    canvas.drawText("RAM", pad, pad + 12f * dp, accentLabelPaint)
                    fitHeroText("${(tel.ramPercent * 100).roundToInt()}%", mid - pad * 1.5f, 30f)
                    canvas.drawText("${(tel.ramPercent * 100).roundToInt()}%", pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, tel.ramPercent, 8, pad, mid - 10f * dp)
                    val rx = mid + 10f * dp
                    canvas.drawText("FLASH", rx, pad + 12f * dp, labelPaint)
                    canvas.drawText("${(tel.storagePercent * 100).roundToInt()}%", rx, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, tel.storagePercent, 8, rx, w - pad)
                }
                4 -> {
                    val mins = (tel.uptimeMillis / 60_000L).coerceAtLeast(1L)
                    val days = mins / 1440L
                    val hrs = (mins % 1440L) / 60L
                    val remM = mins % 60L
                    drawTopHeader("UPTIME TELEMETRY", "SINCE BOOT", rightAccent = true)
                    val str = "${days}D ${hrs}H ${remM}M"
                    fitHeroText(str, w - pad * 2, 32f)
                    canvas.drawText(str, pad, h * 0.60f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, (hrs / 24f), 16)
                }
                5 -> {
                    drawTopHeader("ECO ENGINE", if (snapshot.settings.ultraEcoMode) "ULTRA" else "STANDARD", rightAccent = true, leftDot = true)
                    fitHeroText("ZERO NET", w - pad * 2, 32f)
                    canvas.drawText("ZERO NET", pad, h * 0.58f, heroPaint)
                    canvas.drawText("REFRESH ${snapshot.settings.refreshIntervalMinutes}M · LOCAL ONLY", pad, h - pad, labelPaint)
                }
                6 -> {
                    drawTopHeader("HARDWARE DIAGNOSTIC", "LIVE", rightAccent = true, leftDot = true)
                    val gap = 10f * dp
                    val topY = pad + 24f * dp
                    val cw = (w - pad * 2 - gap) / 2f
                    val ch = (h - topY - pad - gap) / 2f
                    val quads = listOf(
                        Triple("BATTERY", "${tel.batteryPercent}%", tel.batteryPercent / 100f),
                        Triple("STORAGE", "${(tel.storagePercent * 100).roundToInt()}%", tel.storagePercent),
                        Triple("MEMORY", "${(tel.ramPercent * 100).roundToInt()}%", tel.ramPercent),
                        Triple("NETWORK", tel.networkType.take(6), if (tel.isConnected) 1f else 0f)
                    )
                    quads.forEachIndexed { idx, (lbl, v, prog) ->
                        val rect = RectF(pad + (idx % 2) * (cw + gap), topY + (idx / 2) * (ch + gap), pad + (idx % 2) * (cw + gap) + cw, topY + (idx / 2) * (ch + gap) + ch)
                        fillPaint.color = variantInt
                        canvas.drawRoundRect(rect, 14f * dp, 14f * dp, fillPaint)
                        canvas.drawText(lbl, rect.left + 12f * dp, rect.top + 18f * dp, labelPaint)
                        fitHeroText(v, cw - 20f * dp, 26f)
                        canvas.drawText(v, rect.left + 12f * dp, rect.centerY() + 10f * dp, heroPaint)
                        drawDotBar(rect.bottom - 14f * dp, prog, 7, rect.left + 12f * dp, rect.right - 12f * dp)
                    }
                }
                else -> {
                    drawTopHeader("VITALS", "2×2", rightAccent = true)
                    val topY = pad + 22f * dp
                    val cw = (w - pad * 2) / 2f
                    val rh = (h - topY - pad) / 2f
                    val items = listOf("BAT" to "${tel.batteryPercent}%", "RAM" to "${(tel.ramPercent * 100).roundToInt()}%", "WI-FI" to if (tel.wifiEnabled) "ON" else "OFF", "BT" to if (tel.bluetoothEnabled) "ON" else "OFF")
                    items.forEachIndexed { idx, (k, v) ->
                        val x = pad + (idx % 2) * cw
                        val y = topY + (idx / 2) * rh
                        canvas.drawText(k, x, y + 10f * dp, labelPaint)
                        fitHeroText(v, cw - 6f * dp, 18f)
                        canvas.drawText(v, x, y + 32f * dp, heroPaint)
                    }
                }
            }
        }

        // =========================================================================
        // FOCUS, PROGRESS, COUNTDOWN & CALENDAR TEMPLATES
        // =========================================================================
        "focus_progress_bar" -> {
            when (seed) {
                0 -> {
                    val frac = (hour24 * 60 + minute) / 1440f
                    drawTopHeader("DAY PROGRESS", "${(frac * 100).roundToInt()}%", rightAccent = true, leftDot = true)
                    fitHeroText("${(frac * 100).roundToInt()}%", w - pad * 2, 38f)
                    canvas.drawText("${(frac * 100).roundToInt()}%", pad, h * 0.60f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, frac, 18)
                }
                1 -> {
                    val today = cal.get(Calendar.DAY_OF_MONTH)
                    val maxD = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    drawTopHeader(SimpleDateFormat("MMM", Locale.US).format(Date(snapshot.nowMillis)).uppercase(Locale.US), "$today/$maxD", rightAccent = true)
                    val cols = 7
                    val rows = 5
                    val topY = pad + 20f * dp
                    val dx = (w - pad * 2) / cols
                    val dy = (h - topY - pad) / rows
                    val r = min(dx, dy) * 0.30f
                    for (d in 1..maxD) {
                        val c = (d - 1) % cols
                        val row = (d - 1) / cols
                        fillPaint.color = if (d == today) accentInt else if (d < today) inkInt else dotInt
                        canvas.drawCircle(pad + c * dx + dx / 2f, topY + row * dy + dy / 2f, if (d == today) r * 1.25f else r, fillPaint)
                    }
                }
                2 -> {
                    val dow = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1 // 1=Mon..7=Sun
                    drawTopHeader("WEEK PROGRESS", "$dow/7", rightAccent = true)
                    fitHeroText("${(dow * 100 / 7)}%", w - pad * 2, 36f)
                    canvas.drawText("${(dow * 100 / 7)}%", pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, dow / 7f, 7)
                }
                3 -> {
                    val monthIdx = cal.get(Calendar.MONTH)
                    val q = (monthIdx / 3) + 1
                    val qProg = ((monthIdx % 3) * 30 + cal.get(Calendar.DAY_OF_MONTH)) / 91f
                    drawTopHeader("QUARTER Q$q", "${(qProg.coerceIn(0f, 1f) * 100).roundToInt()}%", rightAccent = true)
                    fitHeroText("Q$q · ${cal.get(Calendar.YEAR)}", w - pad * 2, 32f)
                    canvas.drawText("Q$q · ${cal.get(Calendar.YEAR)}", pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, qProg, 12)
                }
                else -> {
                    val doy = cal.get(Calendar.DAY_OF_YEAR)
                    val maxD = cal.getActualMaximum(Calendar.DAY_OF_YEAR).coerceAtLeast(365)
                    drawTopHeader("YEAR ${cal.get(Calendar.YEAR)}", "${(doy * 100 / maxD)}%", rightAccent = true)
                    val cols = 20
                    val rows = 19
                    val topY = pad + 22f * dp
                    val dx = (w - pad * 2) / cols
                    val dy = (h - topY - pad - 18f * dp) / rows
                    val r = min(dx, dy) * 0.30f
                    for (d in 1..maxD) {
                        val c = (d - 1) % cols
                        val row = (d - 1) / cols
                        fillPaint.color = if (d == doy) accentInt else if (d < doy) inkInt else dotInt
                        canvas.drawCircle(pad + c * dx + dx / 2f, topY + row * dy + dy / 2f, if (d == doy) r * 1.4f else r, fillPaint)
                    }
                    canvas.drawText("DAY $doy OF $maxD", pad, h - pad, labelPaint)
                }
            }
        }

        "focus_timer_deck" -> {
            if (seed == 3) {
                val s = config.currentValue + if (config.isTimerRunning) ((snapshot.nowMillis - config.timerStartedAtMillis) / 1000L).toInt().coerceAtLeast(0) else 0
                drawTopHeader("STOPWATCH", if (config.isTimerRunning) "RUNNING" else "TAP START", rightAccent = config.isTimerRunning, leftDot = true, leftDotActive = config.isTimerRunning)
                val mmss = String.format(Locale.US, "%02d:%02d", s / 60, s % 60)
                fitHeroText(mmss, w - pad * 2, 46f)
                canvas.drawText(mmss, pad, h * 0.62f, heroPaint)
                drawDotBar(h - pad - 5f * dp, (s % 60) / 60f, 15)
            } else {
                val total = config.goalValue.coerceAtLeast(5) * 60
                val rem = if (config.isTimerRunning) {
                    val el = ((snapshot.nowMillis - config.timerStartedAtMillis) / 1000L).toInt().coerceAtLeast(0)
                    (config.timerDurationSec - el).coerceAtLeast(0)
                } else config.timerDurationSec
                val prog = (1f - (rem.toFloat() / total.toFloat())).coerceIn(0f, 1f)
                drawTopHeader(config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(12), if (config.isTimerRunning) "LIVE" else "TAP", rightAccent = config.isTimerRunning, leftDot = true, leftDotActive = config.isTimerRunning)
                val mmss = String.format(Locale.US, "%02d:%02d", rem / 60, rem % 60)
                fitHeroText(mmss, w - pad * 2, if (isWide) 46f else 32f)
                canvas.drawText(mmss, pad, h * 0.60f, heroPaint)
                drawDotBar(h - pad - 5f * dp, prog, if (isWide) 18 else 10)
            }
        }

        "focus_countdown_card" -> {
            val days = when (seed) {
                2 -> cal.getActualMaximum(Calendar.DAY_OF_YEAR) - cal.get(Calendar.DAY_OF_YEAR)
                3 -> {
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) 0 else (Calendar.SATURDAY - dow)
                }
                else -> (abs(config.targetEpochMillis - snapshot.nowMillis) / 86_400_000L).toInt()
            }
            val title = when (seed) {
                2 -> "NEW YEAR"
                3 -> if (days == 0) "IT'S WEEKEND" else "TO WEEKEND"
                else -> config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(16)
            }
            drawTopHeader(title, "DAYS", rightAccent = true, leftDot = true)
            val dStr = String.format(Locale.US, "%02d", days)
            fitHeroText(dStr, w - pad * 2, if (isWide) 48f else 40f)
            canvas.drawText(dStr, pad, h * 0.64f, heroPaint)
            if (isWide) {
                val hrs = ((abs(config.targetEpochMillis - snapshot.nowMillis) % 86_400_000L) / 3_600_000L).toInt()
                val sub = if (seed == 4) "DEADLINE SPRINT" else "${hrs}H REMAINING"
                canvas.drawText(sub, pad + heroPaint.measureText(dStr) + 12f * dp, h * 0.62f, labelPaint)
                drawDotBar(h - pad - 5f * dp, (1f - (days.coerceAtMost(30) / 30f)), 16)
            } else {
                canvas.drawText(if (days == 0) "TODAY" else "REMAINING", pad, h - pad, labelPaint)
            }
        }

        "cal_tear_off" -> {
            val monthShort = SimpleDateFormat("MMM", Locale.US).format(Date(snapshot.nowMillis)).uppercase(Locale.US)
            val wk = SimpleDateFormat("EEEE", Locale.US).format(Date(snapshot.nowMillis)).uppercase(Locale.US)
            val day = cal.get(Calendar.DAY_OF_MONTH)
            when (seed) {
                0 -> {
                    fillPaint.color = accentInt
                    canvas.drawRoundRect(RectF(pad, pad, w - pad, pad + 24f * dp), 8f * dp, 8f * dp, fillPaint)
                    val mp = Paint(inkLabelPaint).apply { color = surfaceInt }
                    canvas.drawText(monthShort, w / 2f - mp.measureText(monthShort) / 2f, pad + 15.5f * dp, mp)
                    val dStr = String.format(Locale.US, "%02d", day)
                    fitHeroText(dStr, w - pad * 2, 54f)
                    canvas.drawText(dStr, w / 2f - heroPaint.measureText(dStr) / 2f, h * 0.76f, heroPaint)
                    canvas.drawText(wk.take(9), w / 2f - labelPaint.measureText(wk.take(9)) / 2f, h - pad, labelPaint)
                }
                2 -> {
                    val doy = cal.get(Calendar.DAY_OF_YEAR)
                    val maxD = cal.getActualMaximum(Calendar.DAY_OF_YEAR)
                    drawTopHeader("DAY OF YEAR", "/$maxD", rightAccent = true)
                    fitHeroText("$doy", w - pad * 2, 44f)
                    canvas.drawText("$doy", pad, h * 0.62f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, doy.toFloat() / maxD, 12)
                }
                3 -> {
                    val wkNum = cal.get(Calendar.WEEK_OF_YEAR)
                    drawTopHeader("ISO WEEK", "${cal.get(Calendar.YEAR)}", rightAccent = true)
                    val wStr = String.format(Locale.US, "W%02d", wkNum)
                    fitHeroText(wStr, w - pad * 2, 40f)
                    canvas.drawText(wStr, pad, h * 0.62f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, wkNum / 52f, 12)
                }
                4 -> {
                    drawTopHeader(monthShort, "$day", rightAccent = true)
                    val maxD = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val topY = pad + 20f * dp
                    val cw = (w - pad * 2) / 7f
                    val rh = (h - topY - pad) / 5f
                    val cp = Paint(inkLabelPaint).apply { textSize = 8f * dp }
                    for (d in 1..maxD) {
                        val c = (d - 1) % 7
                        val r = (d - 1) / 7
                        val cx = pad + c * cw + cw / 2f
                        val cy = topY + r * rh + rh * 0.65f
                        if (d == day) {
                            fillPaint.color = accentInt
                            canvas.drawCircle(cx, cy - 2.5f * dp, min(cw, rh) * 0.44f, fillPaint)
                            cp.color = surfaceInt
                        } else {
                            cp.color = inkInt
                        }
                        val s = d.toString()
                        canvas.drawText(s, cx - cp.measureText(s) / 2f, cy, cp)
                    }
                }
                else -> {
                    drawTopHeader(wk.take(9), "W${cal.get(Calendar.WEEK_OF_YEAR)}", rightAccent = true, leftDot = true)
                    val dStr = String.format(Locale.US, "%02d", day)
                    fitHeroText(dStr, w - pad * 2, 52f)
                    canvas.drawText(dStr, pad, h * 0.72f, heroPaint)
                    canvas.drawText("$monthShort ${cal.get(Calendar.YEAR)}", pad, h - pad, labelPaint)
                }
            }
        }

        // =========================================================================
        // HABITS, TALLY & MINDFULNESS TEMPLATES
        // =========================================================================
        "well_habit_grid" -> {
            val title = config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(14)
            when (seed) {
                4 -> {
                    val cols = 7
                    val rows = 2
                    val total = 14
                    val done = (0 until total).count { ((config.bitmaskState shr it) and 1) == 1 }
                    drawTopHeader(title, "$done/$total", rightAccent = true)
                    val topY = pad + 24f * dp
                    val cw = (w - pad * 2) / cols
                    val rh = (h - topY - pad - 12f * dp) / rows
                    for (i in 0 until total) {
                        val on = ((config.bitmaskState shr i) and 1) == 1
                        val col = i % cols
                        val row = i / cols
                        fillPaint.color = if (on && i == total - 1) accentInt else if (on) inkInt else dotInt
                        canvas.drawRoundRect(RectF(pad + col * cw + 3f * dp, topY + row * rh + 3f * dp, pad + (col + 1) * cw - 3f * dp, topY + (row + 1) * rh - 3f * dp), 5f * dp, 5f * dp, fillPaint)
                    }
                    canvas.drawText("TAP TO CHECK IN TODAY", pad, h - pad, labelPaint)
                }
                5 -> {
                    val total = 30
                    val done = (0 until total).count { ((config.bitmaskState shr (it % 14)) and 1) == 1 }
                    drawTopHeader(title, "$done/30", rightAccent = true, leftDot = true)
                    val cols = 6
                    val rows = 5
                    val topY = pad + 28f * dp
                    val cw = (w - pad * 2) / cols
                    val rh = (h - topY - pad - 18f * dp) / rows
                    for (i in 0 until total) {
                        val on = ((config.bitmaskState shr (i % 14)) and 1) == 1
                        val c = i % cols
                        val r = i / cols
                        fillPaint.color = if (i == 13 && on) accentInt else if (on) inkInt else dotInt
                        canvas.drawCircle(pad + c * cw + cw / 2f, topY + r * rh + rh / 2f, min(cw, rh) * 0.28f, fillPaint)
                    }
                    canvas.drawText("30-DAY CHALLENGE · TAP TODAY", pad, h - pad, labelPaint)
                }
                else -> {
                    val done = (0 until 7).count { ((config.bitmaskState shr it) and 1) == 1 }
                    drawTopHeader(title, "$done/7", rightAccent = true)
                    if (isWide) {
                        val step = (w - pad * 2) / 7f
                        for (i in 0 until 7) {
                            val on = ((config.bitmaskState shr i) and 1) == 1
                            fillPaint.color = if (on && i == 6) accentInt else if (on) inkInt else dotInt
                            canvas.drawCircle(pad + i * step + step / 2f, h * 0.58f, (if (on) 8f else 5.5f) * dp, fillPaint)
                        }
                        canvas.drawText("TAP TO LOG TODAY", pad, h - pad, labelPaint)
                    } else {
                        fitHeroText("${done}D", w - pad * 2, 34f)
                        canvas.drawText("${done}D", pad, h * 0.56f, heroPaint)
                        drawDotBar(h - pad - 5f * dp, done / 7f, 7)
                    }
                }
            }
        }

        "well_tally_card" -> {
            val g = config.goalValue.coerceAtLeast(1)
            val title = config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(12)
            when (seed) {
                3 -> {
                    val pct = (config.currentValue.toFloat() / g).coerceIn(0f, 1f)
                    val cx = w / 2f
                    val cy = h / 2f
                    drawDotRing(cx, cy, minSide * 0.39f, pct, 20)
                    val pStr = "P.${config.currentValue}"
                    fitHeroText(pStr, minSide * 0.54f, 22f)
                    canvas.drawText(pStr, cx - heroPaint.measureText(pStr) / 2f, cy + 5f * dp, heroPaint)
                    canvas.drawText("${(pct * 100).roundToInt()}%", cx - accentLabelPaint.measureText("${(pct * 100).roundToInt()}%") / 2f, cy + 19f * dp, accentLabelPaint)
                }
                4 -> {
                    drawTopHeader(title, "${config.currentValue}/$g", rightAccent = true, leftDot = true)
                    val txt = "${config.currentValue} / $g GLASSES"
                    fitHeroText(txt, w - pad * 2, 28f)
                    canvas.drawText(txt, pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, config.currentValue.toFloat() / g, g.coerceIn(4, 16))
                }
                else -> {
                    drawTopHeader(title, "${config.currentValue}/$g", rightAccent = true)
                    val v = String.format(Locale.US, "%02d", config.currentValue)
                    fitHeroText(v, w - pad * 2, 38f)
                    canvas.drawText(v, pad, h * 0.60f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, (config.currentValue.toFloat() / g).coerceIn(0f, 1f), g.coerceIn(4, 10))
                }
            }
        }

        "well_mindful_card" -> {
            when (seed) {
                0 -> {
                    drawTopHeader(tag, if (config.isTimerRunning) "PACE" else "TAP", rightAccent = config.isTimerRunning)
                    val side = minSide * 0.44f
                    val rect = RectF((w - side) / 2f, h * 0.54f - side / 2f, (w + side) / 2f, h * 0.54f + side / 2f)
                    strokePaint.color = if (config.isTimerRunning) accentInt else mutedInt
                    strokePaint.strokeWidth = 2.0f * dp
                    canvas.drawRoundRect(rect, 8f * dp, 8f * dp, strokePaint)
                    val corners = listOf(rect.left to rect.top, rect.right to rect.top, rect.right to rect.bottom, rect.left to rect.bottom)
                    corners.forEachIndexed { idx, (x, y) ->
                        fillPaint.color = if (idx == 0 && config.isTimerRunning) accentInt else inkInt
                        canvas.drawCircle(x, y, 3.6f * dp, fillPaint)
                    }
                    val lbl = "4·4·4·4"
                    heroPaint.textSize = 14f * dp
                    canvas.drawText(lbl, w / 2f - heroPaint.measureText(lbl) / 2f, h * 0.54f + 5f * dp, heroPaint)
                }
                1 -> {
                    val lvl = config.currentValue.coerceIn(1, 5)
                    val labels = listOf("DEPLETED", "LOW", "STEADY", "HIGH", "PEAK")
                    drawTopHeader("ENERGY LEVEL", "$lvl/5", rightAccent = true, leftDot = true)
                    fitHeroText(labels[lvl - 1], w - pad * 2, 30f)
                    canvas.drawText(labels[lvl - 1], pad, h * 0.58f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, lvl / 5f, 5)
                }
                2 -> {
                    drawTopHeader("ANCHOR", "", leftDot = true)
                    val word = config.customTitle.ifBlank { "PRESENT" }.uppercase(Locale.US).take(10)
                    fitHeroText(word, w - pad * 2, 26f)
                    canvas.drawText(word, pad, h * 0.60f, heroPaint)
                    drawDotBar(h - pad - 5f * dp, 0.5f, 8)
                }
                else -> {
                    val items = config.customNote.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                        .ifEmpty { listOf("Focus block", "Ship update", "Stretch") }.take(3)
                    val done = items.indices.count { ((config.bitmaskState shr it) and 1) == 1 }
                    drawTopHeader(config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(12), "$done/${items.size}", rightAccent = true)
                    val startY = pad + 30f * dp
                    val rowGap = ((h - pad - startY) / items.size.coerceAtLeast(1)).coerceAtLeast(16f * dp)
                    items.forEachIndexed { idx, item ->
                        val checked = ((config.bitmaskState shr idx) and 1) == 1
                        val cy = startY + idx * rowGap
                        fillPaint.color = if (checked) accentInt else dotInt
                        canvas.drawCircle(pad + 4f * dp, cy - 3.2f * dp, 3.8f * dp, fillPaint)
                        bodyPaint.color = if (checked) mutedInt else inkInt
                        bodyPaint.textSize = (if (isWide) 12f else 10.5f) * dp
                        canvas.drawText(item.take(if (isWide) 28 else 15), pad + 14f * dp, cy, bodyPaint)
                    }
                }
            }
        }

        else -> {
            drawTopHeader(tag, timeText, rightAccent = true, leftDot = true)
            fitHeroText(spec.name.uppercase(Locale.US).take(10), w - pad * 2, 26f)
            canvas.drawText(spec.name.uppercase(Locale.US).take(10), pad, h * 0.60f, heroPaint)
            drawDotBar(h - pad - 5f * dp, 0.65f, 12)
        }
    }
}
