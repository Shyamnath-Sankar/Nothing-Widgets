package com.example.widget

import android.graphics.Paint
import android.graphics.RectF
import com.example.data.telemetry.AstronomyCalculator
import com.example.model.WidgetCatalog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun WidgetDrawCtx.drawExtendedA(): Boolean {
    val spec = WidgetCatalog.getSpec(config.widgetTypeId)
    val tpl = spec.renderTemplate
    if (tpl.isBlank()) return false
    val seed = spec.accentSeed
    val tag = spec.badgeTag.ifBlank { spec.name.uppercase(Locale.US).take(10) }
    val tel = snapshot.telemetry
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    when (tpl) {
        // =========================================================================
        // NIGHTING & BEDSIDE TEMPLATES
        // =========================================================================
        "night_vertical_clock" -> {
            val parts = timeText.split(":")
            val hh = parts.getOrElse(0) { "00" }.padStart(2, '0')
            val mm = parts.getOrElse(1) { "00" }.padStart(2, '0')
            if (seed == 3) {
                val dawn = String.format(Locale.US, "%02d:00", snapshot.settings.autoNightEndHour)
                drawTopHeader("DAWN BEACON", "AM", rightAccent = true, leftDot = true)
                fitHeroText(dawn, w - pad * 2, 34f)
                canvas.drawText(dawn, pad, h * 0.58f, heroPaint)
                drawDotBar(h - pad - 18f * dp, (hour24 / 24f), 12)
                canvas.drawText("WAKE TARGET", pad, h - pad, labelPaint)
            } else {
                drawTopHeader(tag, if (config.use24Hour) "24H" else AstronomyCalculator.formatAmPm(snapshot.nowMillis), rightAccent = true, leftDot = seed == 0)
                val sz = if (seed == 2) 44f else 38f
                fitHeroText(hh, w - pad * 2, sz)
                canvas.drawText(hh, pad, h * 0.52f, heroPaint)
                val mPaint = Paint(heroPaint).apply { color = if (seed == 2) inkInt else mutedInt }
                canvas.drawText(mm, pad, h * 0.84f, mPaint)
                fillPaint.color = accentInt
                canvas.drawCircle(w - pad - 6f * dp, h * 0.50f, 3.8f * dp, fillPaint)
                if (seed == 0) {
                    canvas.drawText("${tel.batteryPercent}%", w - pad - labelPaint.measureText("${tel.batteryPercent}%"), h - pad, labelPaint)
                }
            }
            return true
        }

        "night_colon_minimal" -> {
            val parts = timeText.split(":")
            val hh = parts.getOrElse(0) { "00" }.padStart(2, '0')
            val mm = parts.getOrElse(1) { "00" }.padStart(2, '0')
            val amPm = AstronomyCalculator.formatAmPm(snapshot.nowMillis)
            drawTopHeader(tag, if (seed == 2) amPm else dateUpper, rightAccent = seed == 2, leftDot = true)
            fitHeroText("88", w * 0.34f, if (isWide) 52f else 34f)
            val baseY = h * 0.64f
            val hhW = heroPaint.measureText(hh)
            val gap = 16f * dp
            val totalW = hhW + gap + heroPaint.measureText(mm)
            val startX = if (seed == 1) (w - totalW) / 2f else pad
            canvas.drawText(hh, startX, baseY, heroPaint)
            val cx = startX + hhW + gap / 2f
            fillPaint.color = accentInt
            canvas.drawCircle(cx, baseY - 22f * dp, 3.2f * dp, fillPaint)
            canvas.drawCircle(cx, baseY - 8f * dp, 3.2f * dp, fillPaint)
            canvas.drawText(mm, startX + hhW + gap, baseY, heroPaint)
            when (seed) {
                3 -> {
                    drawDotBar(h - pad - 5f * dp, tel.batteryPercent / 100f, 16)
                    val bat = "${tel.batteryPercent}%"
                    canvas.drawText(bat, w - pad - accentLabelPaint.measureText(bat), h * 0.62f, accentLabelPaint)
                }
                2 -> {
                    canvas.drawText(dateUpper, pad, h - pad, labelPaint)
                    canvas.drawText(if (config.use24Hour) "24H MODE" else "$amPm MERIDIAN", w - pad - labelPaint.measureText("24H MODE"), h - pad, labelPaint)
                }
                else -> {
                    canvas.drawText("OLED ZERO-GLARE", pad, h - pad, labelPaint)
                }
            }
            return true
        }

        "night_eclipse_ring" -> {
            val lunar = snapshot.lunar
            if (isWide) {
                drawTopHeader(tag, "${lunar.illuminationPercent}% LIT", rightAccent = true)
                val cx = pad + minSide * 0.34f
                val cy = h * 0.56f
                drawDotRing(cx, cy, minSide * 0.28f, lunar.phaseFraction, 20)
                drawMoonSphere(cx, cy, minSide * 0.36f, lunar.phaseFraction)
                val rx = cx + minSide * 0.38f
                val dayStr = String.format(Locale.US, "DAY %.1f", lunar.lunarDay)
                fitHeroText(dayStr, w - rx - pad, 28f)
                canvas.drawText(dayStr, rx, h * 0.56f, heroPaint)
                canvas.drawText(lunar.phaseName, rx, h * 0.74f, inkLabelPaint)
                canvas.drawText("29.5D SYNODIC ORBIT", rx, h - pad, labelPaint)
            } else {
                drawTopHeader(tag, "${lunar.illuminationPercent}%", rightAccent = true)
                val cx = w / 2f
                val cy = h * 0.52f
                if (seed == 0) {
                    drawDotRing(cx, cy, minSide * 0.34f, lunar.illuminationPercent / 100f, 24)
                    fillPaint.color = variantInt
                    canvas.drawCircle(cx, cy, minSide * 0.20f, fillPaint)
                    fillPaint.color = surfaceInt
                    canvas.drawCircle(cx + minSide * 0.07f, cy - minSide * 0.04f, minSide * 0.17f, fillPaint)
                    fillPaint.color = accentInt
                    canvas.drawCircle(cx - minSide * 0.14f, cy - minSide * 0.14f, 3f * dp, fillPaint)
                } else {
                    drawMoonSphere(cx, cy, minSide * 0.44f, lunar.phaseFraction)
                }
                canvas.drawText(lunar.phaseName.take(15), pad, h - pad, labelPaint)
            }
            return true
        }

        "night_star_compass" -> {
            val cx = w / 2f
            val cy = h / 2f
            val r = minSide * 0.40f
            for (i in 0 until 24) {
                val a = (-90.0 + i * 15.0) * PI / 180.0
                val isCard = i % 6 == 0
                fillPaint.color = if (isCard) inkInt else dotInt
                canvas.drawCircle(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat(), (if (isCard) 2.8f else 1.3f) * dp, fillPaint)
            }
            if (seed == 0) {
                val cards = listOf("N" to -90.0, "E" to 0.0, "S" to 90.0, "W" to 180.0)
                cards.forEach { (ch, deg) ->
                    val a = deg * PI / 180.0
                    val lp = if (ch == "N") accentLabelPaint else labelPaint
                    val x = cx + (r * 0.72f * cos(a)).toFloat() - lp.measureText(ch) / 2f
                    val y = cy + (r * 0.72f * sin(a)).toFloat() + 3.5f * dp
                    canvas.drawText(ch, x, y, lp)
                }
                strokePaint.color = accentInt
                strokePaint.strokeWidth = 2.0f * dp
                canvas.drawLine(cx, cy - r * 0.34f, cx, cy + r * 0.34f, strokePaint)
                strokePaint.color = mutedInt
                canvas.drawLine(cx - r * 0.24f, cy, cx + r * 0.24f, cy, strokePaint)
                fillPaint.color = inkInt
                canvas.drawCircle(cx, cy, 3.2f * dp, fillPaint)
            } else {
                val hAng = (-90.0 + ((hour24 % 12) + minute / 60.0) * 30.0) * PI / 180.0
                val mAng = (-90.0 + minute * 6.0) * PI / 180.0
                strokePaint.color = inkInt
                strokePaint.strokeWidth = 2.8f * dp
                canvas.drawLine(cx, cy, cx + (r * 0.48f * cos(hAng)).toFloat(), cy + (r * 0.48f * sin(hAng)).toFloat(), strokePaint)
                strokePaint.strokeWidth = 1.8f * dp
                canvas.drawLine(cx, cy, cx + (r * 0.76f * cos(mAng)).toFloat(), cy + (r * 0.76f * sin(mAng)).toFloat(), strokePaint)
                fillPaint.color = accentInt
                canvas.drawCircle(cx + (r * 0.85f * cos(mAng)).toFloat(), cy + (r * 0.85f * sin(mAng)).toFloat(), 3.2f * dp, fillPaint)
                canvas.drawCircle(cx, cy, 2.8f * dp, fillPaint)
            }
            return true
        }

        "night_sleep_blocks" -> {
            val cycles = config.goalValue.coerceIn(3, 6)
            val bed = config.customTitle.ifBlank { "23:00" }
            val hrs = cycles * 1.5f
            if (seed == 2) {
                drawTopHeader(tag, bed, rightAccent = true, leftDot = true)
                val targetHr = bed.substringBefore(":").toIntOrNull() ?: 22
                val diff = ((targetHr - hour24) + 24) % 24
                val str = "${diff}H LEFT"
                fitHeroText(str, w - pad * 2, 26f)
                canvas.drawText(str, pad, h * 0.58f, heroPaint)
                drawDotBar(h - pad - 5f * dp, 1f - (diff / 24f), 10)
            } else {
                drawTopHeader(tag, String.format(Locale.US, "%.1fH", hrs), rightAccent = true)
                fitHeroText(bed, w - pad * 2, if (isWide) 36f else 28f)
                canvas.drawText(bed, pad, h * 0.56f, heroPaint)
                drawDotBar(h - pad - 18f * dp, cycles / 6f, 6)
                canvas.drawText("${cycles}×90M REM CYCLES", pad, h - pad, labelPaint)
            }
            return true
        }

        "night_twilight_bar" -> {
            val pct = when (seed) {
                1 -> snapshot.lunar.illuminationPercent / 100f
                3 -> ((hour24 * 60 + minute) / 1440f)
                else -> (((hour24 * 60 + minute) - 360).coerceAtLeast(0) / 1080f).coerceIn(0f, 1f)
            }
            val rightTxt = when (seed) {
                1 -> "${snapshot.lunar.illuminationPercent}%"
                3 -> String.format(Locale.US, "%02d:%02d", 23 - hour24, 59 - minute)
                else -> "${(pct * 100).roundToInt()}%"
            }
            drawTopHeader(tag, rightTxt, rightAccent = true, leftDot = true)
            if (seed == 2) {
                val pts = 22
                val midY = h * 0.58f
                val amp = h * 0.18f
                for (i in 0..pts) {
                    val t = i.toFloat() / pts
                    val x = pad + (w - pad * 2) * t
                    val y = midY - sin((t * 2f * PI) - PI / 2).toFloat() * amp
                    val isNow = kotlin.math.abs(t - pct) < 0.05f
                    fillPaint.color = if (isNow) accentInt else if (t < pct) inkInt else dotInt
                    canvas.drawCircle(x, y, (if (isNow) 4.2f else 2.0f) * dp, fillPaint)
                }
                canvas.drawText("DAY / NIGHT EQUINOX BALANCE", pad, h - pad, labelPaint)
            } else {
                val hero = when (seed) {
                    1 -> snapshot.lunar.phaseName
                    3 -> "TO MIDNIGHT"
                    else -> if (AstronomyCalculator.isNightTimeNow(snapshot.nowMillis, snapshot.settings)) "NIGHT ACTIVE" else "UNTIL DUSK"
                }
                fitHeroText(hero, w - pad * 2, 24f)
                canvas.drawText(hero, pad, h * 0.56f, heroPaint)
                drawDotBar(h - pad - 5f * dp, pct, 18)
            }
            return true
        }

        "night_quiet_panel" -> {
            drawTopHeader(tag, dateUpper, rightAccent = true, leftDot = true)
            fitHeroText(timeText, w - pad * 2, 56f)
            canvas.drawText(timeText, pad, h * 0.34f, heroPaint)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.2f * dp
            canvas.drawLine(pad, h * 0.42f, w - pad, h * 0.42f, strokePaint)
            val moonCx = pad + minSide * 0.16f
            val moonCy = h * 0.62f
            drawMoonSphere(moonCx, moonCy, minSide * 0.25f, snapshot.lunar.phaseFraction)
            val rx = moonCx + minSide * 0.20f
            canvas.drawText(snapshot.lunar.phaseName, rx, h * 0.56f, inkLabelPaint)
            canvas.drawText("ILLUMINATION ${snapshot.lunar.illuminationPercent}%", rx, h * 0.64f, labelPaint)
            canvas.drawText("BAT ${tel.batteryPercent}% · ${if (tel.isCharging) "CHARGING" else "OLED ECO"}", rx, h * 0.72f, accentLabelPaint)
            val mantra = WidgetCatalog.nightMantras[config.currentValue.mod(WidgetCatalog.nightMantras.size)]
            bodyPaint.color = mutedInt
            bodyPaint.textSize = 12.5f * dp
            drawWrappedText(mantra, pad, h * 0.85f, w - pad * 2, 2, bodyPaint)
            return true
        }

        // =========================================================================
        // CONTROLS, CONNECTIVITY & BUDS TEMPLATES
        // =========================================================================
        "ctl_signal_bars" -> {
            val active = when (seed) {
                0 -> tel.wifiEnabled
                1 -> tel.isConnected
                2 -> tel.isConnected
                else -> tel.mediaVolumePercent > 0
            }
            val rightText = when (seed) {
                0 -> if (tel.wifiEnabled) "ON" else "OFF"
                1 -> tel.networkType.take(6)
                2 -> if (tel.isConnected) "ONLINE" else "OFF"
                else -> "${tel.mediaVolumePercent}%"
            }
            drawTopHeader(tag, rightText, rightAccent = active)
            val bars = 5
            val level = when (seed) {
                0 -> if (tel.wifiConnected) 5 else if (tel.wifiEnabled) 3 else 0
                1 -> if (tel.isConnected) 4 else 0
                2 -> if (tel.isConnected) 5 else 0
                else -> ((tel.mediaVolumePercent / 100f) * bars).roundToInt().coerceIn(0, bars)
            }
            val barW = (w - pad * 2) / bars
            val bottomY = h - pad - 18f * dp
            val maxH = h * 0.42f
            for (i in 0 until bars) {
                val bh = maxH * ((i + 1).toFloat() / bars)
                val left = pad + i * barW + 4f * dp
                val right = pad + (i + 1) * barW - 4f * dp
                val lit = i < level
                fillPaint.color = when {
                    lit && i == level - 1 -> accentInt
                    lit -> inkInt
                    else -> dotInt
                }
                canvas.drawRoundRect(RectF(left, bottomY - bh, right, bottomY), 4f * dp, 4f * dp, fillPaint)
            }
            canvas.drawText(if (seed == 3) "TAP AUDIO HUD" else "TAP TO TOGGLE", pad, h - pad, labelPaint)
            return true
        }

        "ctl_radar_tile" -> {
            val isOn = when (seed) {
                0 -> tel.wifiEnabled
                1 -> tel.isConnected
                else -> tel.bluetoothEnabled
            }
            drawTopHeader(tag, if (isOn) "ON" else "OFF", rightAccent = isOn)
            val cx = w / 2f
            val cy = h * 0.54f
            val maxR = minSide * 0.30f
            for (ring in 1..3) {
                val rad = maxR * (ring / 3f)
                val dots = ring * 6
                for (i in 0 until dots) {
                    val a = i * (2.0 * PI / dots)
                    fillPaint.color = if (isOn && ring <= 2) inkInt else dotInt
                    canvas.drawCircle(cx + (rad * cos(a)).toFloat(), cy + (rad * sin(a)).toFloat(), 1.8f * dp, fillPaint)
                }
            }
            fillPaint.color = if (isOn) accentInt else dotInt
            canvas.drawCircle(cx, cy, 5.2f * dp, fillPaint)
            val foot = when (seed) {
                0 -> if (tel.wifiConnected) "CONNECTED" else "TAP WI-FI"
                1 -> if (tel.isMetered) "METERED" else "UNMETERED"
                else -> if (tel.budsConnected) "BUDS LIVE" else "TAP BT"
            }
            canvas.drawText(foot, pad, h - pad, labelPaint)
            return true
        }

        "ctl_wide_switch" -> {
            val isOn = when (seed) {
                0 -> tel.wifiEnabled
                1 -> tel.isConnected
                2 -> tel.bluetoothEnabled
                3 -> !tel.isMetered
                else -> tel.mediaVolumePercent > 0
            }
            val mainTxt = when (seed) {
                0 -> if (tel.wifiEnabled) "WI-FI ON" else "WI-FI OFF"
                1 -> if (tel.isConnected) tel.networkType else "OFFLINE"
                2 -> if (tel.bluetoothEnabled) "BT ACTIVE" else "BT OFF"
                3 -> if (tel.isMetered) "METERED" else "UNMETERED"
                else -> tel.audioOutputLabel.take(10)
            }
            drawTopHeader(tag, if (isOn) "ACTIVE" else "STANDBY", rightAccent = isOn, leftDot = true, leftDotActive = isOn)
            fitHeroText(mainTxt, w * 0.56f, 28f)
            canvas.drawText(mainTxt, pad, h * 0.62f, heroPaint)
            // Mechanical pill switch on right
            val swW = 72f * dp
            val swH = 34f * dp
            val swLeft = w - pad - swW
            val swTop = h * 0.52f - swH / 2f
            fillPaint.color = variantInt
            canvas.drawRoundRect(RectF(swLeft, swTop, swLeft + swW, swTop + swH), swH / 2f, swH / 2f, fillPaint)
            strokePaint.color = if (isOn) accentInt else borderInt
            strokePaint.strokeWidth = 1.5f * dp
            canvas.drawRoundRect(RectF(swLeft, swTop, swLeft + swW, swTop + swH), swH / 2f, swH / 2f, strokePaint)
            val knobX = if (isOn) swLeft + swW - swH / 2f else swLeft + swH / 2f
            fillPaint.color = if (isOn) accentInt else mutedInt
            canvas.drawCircle(knobX, swTop + swH / 2f, swH * 0.34f, fillPaint)
            canvas.drawText("1-TAP QUICK PANEL", pad, h - pad, labelPaint)
            return true
        }

        "ctl_buds_edition" -> {
            val title = config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(12)
            if (seed == 3) {
                drawTopHeader("SPATIAL EQ", if (tel.isMusicPlaying) "PLAYING" else "TAP PLAY", rightAccent = tel.isMusicPlaying)
                drawDotEqualizer(RectF(pad, pad + 22f * dp, w - pad, h - pad - 18f * dp), tel.isMusicPlaying, tel.mediaVolumePercent / 100f)
                canvas.drawText("${tel.audioOutputLabel} · VOL ${tel.mediaVolumePercent}%", pad, h - pad, labelPaint)
            } else if (isWide) {
                drawTopHeader(title, if (tel.budsConnected) "LINKED" else "TAP BT", rightAccent = tel.budsConnected, leftDot = true, leftDotActive = tel.budsConnected)
                drawEarbudsGlyph(RectF(pad, pad + 20f * dp, pad + 78f * dp, h - pad - 10f * dp), tel.budsConnected)
                drawDotEqualizer(RectF(pad + 90f * dp, pad + 26f * dp, w - pad, h - pad - 20f * dp), tel.isMusicPlaying, tel.mediaVolumePercent / 100f)
                canvas.drawText("VOL ${tel.mediaVolumePercent}% · ${if (tel.isMusicPlaying) "NOW PLAYING" else "PAUSED"}", pad + 90f * dp, h - pad, labelPaint)
            } else {
                drawTopHeader(title, "${tel.mediaVolumePercent}%", rightAccent = tel.budsConnected)
                drawEarbudsGlyph(RectF(pad + 14f * dp, pad + 20f * dp, w - pad - 14f * dp, h - pad - 18f * dp), tel.budsConnected)
                canvas.drawText(if (tel.budsConnected) "CONNECTED" else "TAP CONNECT", pad, h - pad, labelPaint)
            }
            return true
        }

        "ctl_volume_knob" -> {
            val vol = tel.mediaVolumePercent
            val muted = vol == 0
            drawTopHeader(tag, if (muted) "MUTED" else "$vol%", rightAccent = !muted)
            val cx = w / 2f
            val cy = h * 0.56f
            val rad = minSide * 0.31f
            drawDotRing(cx, cy, rad, vol / 100f, 18)
            fillPaint.color = variantInt
            canvas.drawCircle(cx, cy, rad * 0.62f, fillPaint)
            val ang = (-225.0 + (vol / 100.0) * 270.0) * PI / 180.0
            fillPaint.color = if (muted) dotInt else accentInt
            canvas.drawCircle(cx + (rad * 0.36f * cos(ang)).toFloat(), cy + (rad * 0.36f * sin(ang)).toFloat(), 3.6f * dp, fillPaint)
            canvas.drawText(if (seed == 2) "TAP MUTE" else tel.audioOutputLabel.take(12), pad, h - pad, labelPaint)
            return true
        }

        "ctl_vinyl_player" -> {
            val playing = tel.isMusicPlaying
            drawTopHeader(tag, if (playing) "PLAY" else "PAUSE", rightAccent = playing, leftDot = true, leftDotActive = playing)
            if (seed == 1 && isWide) {
                val r = minSide * 0.20f
                val cy = h * 0.56f
                val lx = w * 0.32f
                val rx = w * 0.68f
                strokePaint.color = borderInt
                strokePaint.strokeWidth = 1.6f * dp
                canvas.drawRoundRect(RectF(pad, pad + 24f * dp, w - pad, h - pad - 16f * dp), 12f * dp, 12f * dp, strokePaint)
                listOf(lx, rx).forEach { cx ->
                    drawDotRing(cx, cy, r, if (playing) 0.75f else 0.35f, 12)
                    fillPaint.color = if (playing) accentInt else mutedInt
                    canvas.drawCircle(cx, cy, 4.5f * dp, fillPaint)
                }
                canvas.drawText("TAP PLAY / PAUSE · VOL ${tel.mediaVolumePercent}%", pad, h - pad, labelPaint)
            } else {
                val cx = w / 2f
                val cy = h * 0.55f
                val outer = minSide * 0.32f
                strokePaint.color = mutedInt
                strokePaint.strokeWidth = 1.3f * dp
                canvas.drawCircle(cx, cy, outer, strokePaint)
                canvas.drawCircle(cx, cy, outer * 0.74f, strokePaint)
                fillPaint.color = if (playing) accentInt else inkInt
                canvas.drawCircle(cx, cy, outer * 0.34f, fillPaint)
                fillPaint.color = surfaceInt
                canvas.drawCircle(cx, cy, outer * 0.11f, fillPaint)
                canvas.drawText("TAP TO ${if (playing) "PAUSE" else "PLAY"}", pad, h - pad, labelPaint)
            }
            return true
        }

        "ctl_hub_4x4" -> {
            drawTopHeader("CONNECTIVITY HUB", if (tel.isConnected) "LIVE" else "OFFLINE", rightAccent = tel.isConnected, leftDot = true)
            val gap = 10f * dp
            val topY = pad + 24f * dp
            val cw = (w - pad * 2 - gap) / 2f
            val ch = (h - topY - pad - gap) / 2f
            val tiles = listOf(
                Triple("WI-FI", if (tel.wifiEnabled) "ON" else "OFF", tel.wifiEnabled),
                Triple("BLUETOOTH", if (tel.bluetoothEnabled) "ON" else "OFF", tel.bluetoothEnabled),
                Triple("LINK", tel.networkType.take(7), tel.isConnected),
                Triple("AUDIO", "${tel.mediaVolumePercent}%", tel.mediaVolumePercent > 0)
            )
            tiles.forEachIndexed { idx, (lbl, st, on) ->
                val col = idx % 2
                val row = idx / 2
                val rect = RectF(pad + col * (cw + gap), topY + row * (ch + gap), pad + col * (cw + gap) + cw, topY + row * (ch + gap) + ch)
                fillPaint.color = variantInt
                canvas.drawRoundRect(rect, 14f * dp, 14f * dp, fillPaint)
                fillPaint.color = if (on) accentInt else dotInt
                canvas.drawCircle(rect.right - 12f * dp, rect.top + 14f * dp, 3.8f * dp, fillPaint)
                canvas.drawText(lbl, rect.left + 12f * dp, rect.top + 20f * dp, labelPaint)
                fitHeroText(st, cw - 20f * dp, 26f)
                canvas.drawText(st, rect.left + 12f * dp, rect.bottom - 18f * dp, heroPaint)
            }
            return true
        }

        // =========================================================================
        // PHOTO STUDIO & QUOTES TEMPLATES
        // =========================================================================
        "studio_film_strip" -> {
            val stripH = 14f * dp
            val photoRect = RectF(pad, pad + stripH, w - pad, h - pad - stripH - 12f * dp)
            drawCroppedPhoto(photoRect, circular = false)
            // Sprocket holes top & bottom
            val holes = if (isWide) 10 else 6
            val step = (w - pad * 2) / holes
            for (i in 0 until holes) {
                val hx = pad + i * step + step * 0.25f
                fillPaint.color = dotInt
                canvas.drawRoundRect(RectF(hx, pad + 2f * dp, hx + step * 0.5f, pad + 8f * dp), 2f * dp, 2f * dp, fillPaint)
                canvas.drawRoundRect(RectF(hx, photoRect.bottom + 4f * dp, hx + step * 0.5f, photoRect.bottom + 10f * dp), 2f * dp, 2f * dp, fillPaint)
            }
            if (seed == 2) {
                // Viewfinder corner brackets
                strokePaint.color = accentInt
                strokePaint.strokeWidth = 2f * dp
                val len = 14f * dp
                canvas.drawLine(photoRect.left + 8f * dp, photoRect.top + 8f * dp, photoRect.left + 8f * dp + len, photoRect.top + 8f * dp, strokePaint)
                canvas.drawLine(photoRect.left + 8f * dp, photoRect.top + 8f * dp, photoRect.left + 8f * dp, photoRect.top + 8f * dp + len, strokePaint)
                canvas.drawLine(photoRect.right - 8f * dp, photoRect.bottom - 8f * dp, photoRect.right - 8f * dp - len, photoRect.bottom - 8f * dp, strokePaint)
                canvas.drawLine(photoRect.right - 8f * dp, photoRect.bottom - 8f * dp, photoRect.right - 8f * dp, photoRect.bottom - 8f * dp - len, strokePaint)
            }
            val caption = config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(18)
            canvas.drawText(caption, pad, h - pad + 2f * dp, inkLabelPaint)
            fillPaint.color = accentInt
            canvas.drawCircle(w - pad - 4f * dp, h - pad - 2f * dp, 3.2f * dp, fillPaint)
            return true
        }

        "studio_gallery_mat" -> {
            val mat = if (seed == 1) 24f * dp else 18f * dp
            val dest = RectF(mat, mat, w - mat, h - mat - 18f * dp)
            drawCroppedPhoto(dest, circular = false)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.2f * dp
            canvas.drawRoundRect(dest, 13f * dp, 13f * dp, strokePaint)
            val title = config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(20)
            canvas.drawText(title, mat, h - pad + 1f * dp, inkLabelPaint)
            fillPaint.color = accentInt
            canvas.drawCircle(w - mat - 4f * dp, h - pad - 3f * dp, 3.5f * dp, fillPaint)
            return true
        }

        "studio_corner_stamp" -> {
            val dest = RectF(pad * 0.55f, pad * 0.55f, w - pad * 0.55f, h - pad * 0.55f)
            drawCroppedPhoto(dest, circular = false)
            val stampText = if (seed == 2) {
                SimpleDateFormat("dd·MM·yy", Locale.US).format(Date(snapshot.nowMillis))
            } else {
                config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(14)
            }
            val pillW = labelPaint.measureText(stampText) + 22f * dp
            val pillH = 20f * dp
            val pill = RectF(dest.left + 8f * dp, dest.bottom - pillH - 8f * dp, dest.left + 8f * dp + pillW, dest.bottom - 8f * dp)
            fillPaint.color = surfaceInt
            canvas.drawRoundRect(pill, 10f * dp, 10f * dp, fillPaint)
            fillPaint.color = accentInt
            canvas.drawCircle(pill.left + 9f * dp, pill.centerY(), 2.8f * dp, fillPaint)
            canvas.drawText(stampText, pill.left + 16f * dp, pill.centerY() + 3.2f * dp, inkLabelPaint)
            return true
        }

        "studio_editorial_split" -> {
            val leftW = h - pad * 2
            val photoRect = RectF(pad, pad, pad + leftW, h - pad)
            drawCroppedPhoto(photoRect, circular = seed == 1)
            val rx = photoRect.right + 14f * dp
            val rw = (w - rx - pad).coerceAtLeast(40f)
            canvas.drawText(config.customTitle.ifBlank { tag }.uppercase(Locale.US).take(14), rx, pad + 10f * dp, accentLabelPaint)
            val text = when (seed) {
                1 -> "EXPOSURE · MONO\n$dateUpper"
                2 -> {
                    val q = WidgetCatalog.stoicQuotes[config.currentValue.mod(WidgetCatalog.stoicQuotes.size)]
                    q.first
                }
                else -> config.customNote.ifBlank { "Observe the quiet geometry of everyday light." }
            }
            bodyPaint.color = inkInt
            bodyPaint.textSize = 11.5f * dp
            drawWrappedText(text, rx, pad + 28f * dp, rw, 4, bodyPaint)
            canvas.drawText(dateUpper, rx, h - pad, labelPaint)
            return true
        }

        "studio_quote_poster" -> {
            val (quote, author) = when (seed) {
                0 -> WidgetCatalog.zenQuotes[config.currentValue.mod(WidgetCatalog.zenQuotes.size)]
                1 -> WidgetCatalog.builderQuotes[config.currentValue.mod(WidgetCatalog.builderQuotes.size)]
                2 -> WidgetCatalog.nightMantras[config.currentValue.mod(WidgetCatalog.nightMantras.size)] to "NOCTURNE"
                3 -> WidgetCatalog.disciplineQuotes[config.currentValue.mod(WidgetCatalog.disciplineQuotes.size)]
                4 -> WidgetCatalog.haikuQuotes[config.currentValue.mod(WidgetCatalog.haikuQuotes.size)]
                6 -> WidgetCatalog.gratitudePrompts[config.currentValue.mod(WidgetCatalog.gratitudePrompts.size)]
                7 -> WidgetCatalog.affirmations[config.currentValue.mod(WidgetCatalog.affirmations.size)]
                else -> config.customNote.ifBlank { "Remove everything that does not serve the signal." } to config.customTitle.ifBlank { tag }.uppercase(Locale.US)
            }
            drawTopHeader(tag, author.take(14), rightAccent = true, leftDot = true)
            val isLarge = h > 220f * dp
            val quotePaint = Paint(if (seed == 5 || isLarge) heroPaint else bodyPaint).apply {
                color = inkInt
                textSize = when {
                    isLarge -> 20f * dp
                    isWide -> 13.5f * dp
                    else -> 11.5f * dp
                }
            }
            drawWrappedText("“$quote”", pad, pad + 32f * dp, w - pad * 2, if (isLarge) 6 else 4, quotePaint)
            canvas.drawText(if (seed == 5) "PERSONAL STUDIO" else "TAP FOR NEXT", pad, h - pad, labelPaint)
            return true
        }

        "studio_japanese_word" -> {
            val (word, kanji, meaning) = WidgetCatalog.japaneseConcepts[config.currentValue.mod(WidgetCatalog.japaneseConcepts.size)]
            drawTopHeader(tag, kanji, rightAccent = true, leftDot = true)
            fitHeroText(word, w - pad * 2, if (isWide) 34f else 24f)
            canvas.drawText(word, pad, h * 0.56f, heroPaint)
            bodyPaint.color = mutedInt
            bodyPaint.textSize = (if (isWide) 11.5f else 10.5f) * dp
            drawWrappedText(meaning, pad, h * 0.72f, w - pad * 2, 2, bodyPaint)
            return true
        }

        else -> return false
    }
}
