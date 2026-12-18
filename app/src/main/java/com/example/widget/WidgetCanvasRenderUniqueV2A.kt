package com.example.widget

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.data.telemetry.AstronomyCalculator
import com.example.model.UniqueWidgetCatalogV2
import com.example.model.WidgetCatalog
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal fun WidgetDrawCtx.drawUniqueV2A(): Boolean {
    val tel = snapshot.telemetry
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    when (config.widgetTypeId) {
        // ═══════════════════════════════════════════════════════════════════════
        // NIGHTING V2 (5 bespoke silhouettes)
        // ═══════════════════════════════════════════════════════════════════════
        "night_constellation_sky" -> {
            drawTopHeader("CONSTELLATION", "${snapshot.lunar.illuminationPercent}% LUM", rightAccent = true, leftDot = true)
            // Star coordinates (Orion-like vector geometry)
            val leftArea = pad
            val rightArea = w * 0.62f
            val topArea = pad + 20f * dp
            val botArea = h - pad - 14f * dp
            val sx = { fx: Float -> leftArea + (rightArea - leftArea) * fx }
            val sy = { fy: Float -> topArea + (botArea - topArea) * fy }
            val pts = listOf(
                0.10f to 0.20f, 0.34f to 0.14f, 0.42f to 0.50f,
                0.50f to 0.52f, 0.58f to 0.54f, 0.24f to 0.86f,
                0.76f to 0.80f, 0.86f to 0.22f
            )
            val links = listOf(0 to 1, 0 to 2, 1 to 4, 2 to 3, 3 to 4, 2 to 5, 4 to 6, 1 to 7)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.2f * dp
            for ((a, b) in links) {
                canvas.drawLine(sx(pts[a].first), sy(pts[a].second), sx(pts[b].first), sy(pts[b].second), strokePaint)
            }
            // Background faint micro-stars
            fillPaint.color = dotInt
            for (i in 0..9) {
                val fx = ((i * 37) % 100) / 100f
                val fy = ((i * 53 + 17) % 100) / 100f
                canvas.drawCircle(sx(fx), sy(fy), 1.1f * dp, fillPaint)
            }
            pts.forEachIndexed { idx, (fx, fy) ->
                val isPolaris = idx == 7
                fillPaint.color = if (isPolaris) accentInt else inkInt
                canvas.drawCircle(sx(fx), sy(fy), if (isPolaris) 3.4f * dp else 2.2f * dp, fillPaint)
            }
            // Right column crisp time & meridian
            val rx = w * 0.66f
            fitHeroText(timeText, w - pad - rx, 26f, 16f)
            canvas.drawText(timeText, rx, h * 0.56f, heroPaint)
            canvas.drawText(dateUpper.take(10), rx, h * 0.72f, labelPaint)
            canvas.drawText("POLARIS · N", rx, h - pad, accentLabelPaint)
            return true
        }

        "night_breathing_wave" -> {
            val active = config.isTimerRunning
            drawTopHeader("NIGHT WAVE", if (active) "CALM ON" else "TAP TO CALM", rightAccent = active, leftDot = true, leftDotActive = active)
            val startX = pad
            val endX = w - pad
            val midY = h * 0.55f
            val amp = h * 0.19f
            val dots = 28
            val crestIdx = ((second + (if (active) 6 else 0)) % dots)
            for (i in 0 until dots) {
                val t = i.toFloat() / (dots - 1)
                val x = startX + (endX - startX) * t
                val y = midY - sin(t * 2.0 * PI + if (active) 0.8 else 0.0).toFloat() * amp
                val isCrest = i == crestIdx
                fillPaint.color = when {
                    isCrest -> accentInt
                    i % 2 == 0 -> inkInt
                    else -> mutedInt
                }
                canvas.drawCircle(x, y, if (isCrest) 4.2f * dp else 2.1f * dp, fillPaint)
            }
            // Horizontal reference baseline
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1f * dp
            canvas.drawLine(startX, midY, endX, midY, strokePaint)
            canvas.drawText("4S IN · 6S OUT", pad, h - pad, labelPaint)
            val rightTxt = timeText
            canvas.drawText(rightTxt, w - pad - inkLabelPaint.measureText(rightTxt), h - pad, inkLabelPaint)
            return true
        }

        "night_bedside_dock_flip" -> {
            drawTopHeader("DOCK FLIP", if (tel.isCharging) "CHARGING ${tel.batteryPercent}%" else "BAT ${tel.batteryPercent}%", rightAccent = tel.isCharging, leftDot = true, leftDotActive = tel.isCharging)
            val parts = timeText.split(":")
            val hh = parts.getOrNull(0) ?: "22"
            val mm = parts.getOrNull(1) ?: "48"
            val cardTop = pad + 18f * dp
            val cardBot = h - pad - 18f * dp
            val gap = 10f * dp
            val cardW = (w - pad * 2f - gap) / 2f
            val leftRect = RectF(pad, cardTop, pad + cardW, cardBot)
            val rightRect = RectF(pad + cardW + gap, cardTop, w - pad, cardBot)
            for ((idx, pair) in listOf(leftRect to hh, rightRect to mm).withIndex()) {
                val (r, txt) = pair
                fillPaint.color = variantInt
                canvas.drawRoundRect(r, 12f * dp, 12f * dp, fillPaint)
                strokePaint.color = borderInt
                strokePaint.strokeWidth = 1.1f * dp
                canvas.drawRoundRect(r, 12f * dp, 12f * dp, strokePaint)
                fitHeroText(txt, r.width() * 0.72f, 38f, 22f)
                heroPaint.color = if (idx == 0) inkInt else mutedInt
                val tw = heroPaint.measureText(txt)
                canvas.drawText(txt, r.centerX() - tw / 2f, r.centerY() + heroPaint.textSize * 0.34f, heroPaint)
                // Split hinge line
                strokePaint.color = surfaceInt
                strokePaint.strokeWidth = 2f * dp
                canvas.drawLine(r.left + 4f * dp, r.centerY(), r.right - 4f * dp, r.centerY(), strokePaint)
            }
            heroPaint.color = inkInt
            drawDotBar(h - pad - 4f * dp, tel.batteryPercent / 100f, 16)
            return true
        }

        "night_moon_calendar" -> {
            drawTopHeader("7-NIGHT LUNAR", snapshot.lunar.phaseName.take(14), rightAccent = true, leftDot = true)
            val count = 7
            val stepW = (w - pad * 2f) / count
            val cy = h * 0.54f
            val sphereSize = min(stepW * 0.76f, h * 0.36f)
            val basePhase = snapshot.lunar.phaseFraction
            val dayFmt = arrayOf("NOW", "+1D", "+2D", "+3D", "+4D", "+5D", "+6D")
            for (i in 0 until count) {
                val cx = pad + stepW * i + stepW / 2f
                val phase = (basePhase + i / 29.53f) % 1f
                if (i == 0) {
                    strokePaint.color = accentInt
                    strokePaint.strokeWidth = 1.6f * dp
                    canvas.drawCircle(cx, cy, sphereSize * 0.58f, strokePaint)
                }
                drawMoonSphere(cx, cy, sphereSize, phase)
                val lbl = dayFmt[i]
                val p = if (i == 0) accentLabelPaint else labelPaint
                canvas.drawText(lbl, cx - p.measureText(lbl) / 2f, h - pad, p)
            }
            return true
        }

        "night_dawn_countdown" -> {
            drawTopHeader("TO DAWN", "AUTO", rightAccent = true, leftDot = true)
            val wakeHour = snapshot.settings.autoNightEndHour
            val nowMin = hour24 * 60 + minute
            val wakeMin = wakeHour * 60
            val diffMin = if (wakeMin > nowMin) wakeMin - nowMin else (24 * 60 - nowMin) + wakeMin
            val hrsLeft = diffMin / 60
            val minsLeft = diffMin % 60
            val cx = w / 2f
            val baseY = h * 0.62f
            val r = minSide * 0.32f
            // Horizon dome
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.4f * dp
            canvas.drawArc(RectF(cx - r, baseY - r, cx + r, baseY + r), 180f, 180f, false, strokePaint)
            canvas.drawLine(pad, baseY, w - pad, baseY, strokePaint)
            // Dotted inner arc
            val prog = (1f - (diffMin / 720f).coerceIn(0f, 1f))
            val dots = 13
            for (i in 0 until dots) {
                val deg = 180.0 + (180.0 * i / (dots - 1))
                val a = deg * PI / 180.0
                val isPos = i == (prog * (dots - 1)).toInt()
                fillPaint.color = if (isPos) accentInt else if (i < prog * dots) inkInt else dotInt
                canvas.drawCircle(cx + (r * 0.78f * cos(a)).toFloat(), baseY + (r * 0.78f * sin(a)).toFloat(), if (isPos) 3.6f * dp else 1.8f * dp, fillPaint)
            }
            val label = String.format(Locale.US, "%dH %02dM", hrsLeft, minsLeft)
            fitHeroText(label, w - pad * 2f, 22f, 14f)
            canvas.drawText(label, cx - heroPaint.measureText(label) / 2f, h - pad - 12f * dp, heroPaint)
            val sub = String.format(Locale.US, "DAWN %02d:00", wakeHour)
            canvas.drawText(sub, cx - labelPaint.measureText(sub) / 2f, h - pad, labelPaint)
            return true
        }

        // ═══════════════════════════════════════════════════════════════════════
        // CONTROLS & BUDS V2 (5 bespoke silhouettes)
        // ═══════════════════════════════════════════════════════════════════════
        "ctl_eq_studio_sliders" -> {
            drawTopHeader("GRAPHIC EQ", "VOL ${tel.mediaVolumePercent}%", rightAccent = tel.isMusicPlaying, leftDot = true, leftDotActive = tel.isMusicPlaying)
            val bands = listOf("60" to 0.74f, "230" to 0.56f, "910" to 0.82f, "3.6K" to 0.64f, "14K" to 0.78f)
            val leftX = pad + 8f * dp
            val rightX = w * 0.64f
            val step = (rightX - leftX) / (bands.size - 1).coerceAtLeast(1)
            val topY = pad + 22f * dp
            val botY = h - pad - 16f * dp
            val volScale = (tel.mediaVolumePercent / 100f).coerceIn(0.25f, 1f)
            bands.forEachIndexed { idx, (freq, base) ->
                val x = leftX + step * idx
                val level = (base * volScale).coerceIn(0.15f, 0.94f)
                val thumbY = botY - (botY - topY) * level
                strokePaint.color = dotInt
                strokePaint.strokeWidth = 2.6f * dp
                canvas.drawLine(x, topY, x, botY, strokePaint)
                strokePaint.color = inkInt
                canvas.drawLine(x, thumbY, x, botY, strokePaint)
                fillPaint.color = if (idx == 2 && tel.isMusicPlaying) accentInt else inkInt
                canvas.drawCircle(x, thumbY, 5.2f * dp, fillPaint)
                fillPaint.color = surfaceInt
                canvas.drawCircle(x, thumbY, 2f * dp, fillPaint)
                canvas.drawText(freq, x - labelPaint.measureText(freq) / 2f, h - pad, labelPaint)
            }
            // Right telemetry readout
            val rx = w * 0.70f
            fitHeroText("${tel.mediaVolumePercent}%", w - pad - rx, 26f, 16f)
            canvas.drawText("${tel.mediaVolumePercent}%", rx, h * 0.54f, heroPaint)
            canvas.drawText(tel.audioOutputLabel.take(9), rx, h * 0.70f, accentLabelPaint)
            canvas.drawText("TAP HUD", rx, h - pad, labelPaint)
            return true
        }

        "ctl_air_mode_radar" -> {
            drawTopHeader("RF RADAR", tel.networkType.take(5), rightAccent = tel.isConnected, leftDot = true, leftDotActive = tel.isConnected)
            val cx = w / 2f
            val cy = h * 0.54f
            val maxR = minSide * 0.32f
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.1f * dp
            canvas.drawCircle(cx, cy, maxR, strokePaint)
            canvas.drawCircle(cx, cy, maxR * 0.66f, strokePaint)
            canvas.drawCircle(cx, cy, maxR * 0.34f, strokePaint)
            canvas.drawLine(cx - maxR, cy, cx + maxR, cy, strokePaint)
            canvas.drawLine(cx, cy - maxR, cx, cy + maxR, strokePaint)
            // Sweep line
            val sweepRad = (-42.0 * PI / 180.0)
            strokePaint.color = if (tel.isConnected) accentInt else mutedInt
            strokePaint.strokeWidth = 2f * dp
            canvas.drawLine(cx, cy, cx + (maxR * cos(sweepRad)).toFloat(), cy + (maxR * sin(sweepRad)).toFloat(), strokePaint)
            // Three orbital signal pips: Wi-Fi, 5G, BT
            val pips = listOf(
                Triple(maxR * 0.82f, -35.0, tel.wifiEnabled),
                Triple(maxR * 0.58f, 130.0, tel.isConnected),
                Triple(maxR * 0.36f, 45.0, tel.bluetoothEnabled)
            )
            for ((r, deg, on) in pips) {
                val a = deg * PI / 180.0
                fillPaint.color = if (on) accentInt else dotInt
                canvas.drawCircle(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat(), 3.6f * dp, fillPaint)
            }
            val foot = "${if (tel.wifiEnabled) "WF" else "--"} · ${if (tel.bluetoothEnabled) "BT" else "--"} · ${if (tel.isConnected) "NET" else "OFF"}"
            canvas.drawText(foot, cx - labelPaint.measureText(foot) / 2f, h - pad, labelPaint)
            return true
        }

        "ctl_sound_vu_meter" -> {
            drawTopHeader("VU METER", if (tel.isMusicPlaying) "LIVE" else "PAUSED", rightAccent = tel.isMusicPlaying, leftDot = true, leftDotActive = tel.isMusicPlaying)
            val cx = w * 0.40f
            val pivotY = h - pad - 12f * dp
            val r = min(w * 0.32f, h * 0.56f)
            // Semicircular scale ticks (-20dB to +3dB)
            val ticks = 15
            for (i in 0 until ticks) {
                val deg = 205.0 + (130.0 * i / (ticks - 1))
                val a = deg * PI / 180.0
                val isPeak = i >= 11
                strokePaint.color = if (isPeak) accentInt else inkInt
                strokePaint.strokeWidth = if (i % 3 == 0) 2.2f * dp else 1.2f * dp
                val inner = if (i % 3 == 0) r * 0.80f else r * 0.88f
                canvas.drawLine(
                    cx + (inner * cos(a)).toFloat(), pivotY + (inner * sin(a)).toFloat(),
                    cx + (r * cos(a)).toFloat(), pivotY + (r * sin(a)).toFloat(), strokePaint
                )
            }
            val deflection = ((tel.mediaVolumePercent / 100f) * (if (tel.isMusicPlaying) 1f else 0.35f)).coerceIn(0.08f, 0.96f)
            val needleDeg = 205.0 + 130.0 * deflection
            val na = needleDeg * PI / 180.0
            strokePaint.color = accentInt
            strokePaint.strokeWidth = 2.4f * dp
            canvas.drawLine(cx, pivotY, cx + (r * 0.92f * cos(na)).toFloat(), pivotY + (r * 0.92f * sin(na)).toFloat(), strokePaint)
            fillPaint.color = inkInt
            canvas.drawCircle(cx, pivotY, 4.8f * dp, fillPaint)
            // Right column dB readout
            val rx = w * 0.72f
            val dbVal = (-20 + (deflection * 23).toInt())
            val dbTxt = if (dbVal >= 0) "+${dbVal}dB" else "${dbVal}dB"
            fitHeroText(dbTxt, w - pad - rx, 22f, 14f)
            canvas.drawText(dbTxt, rx, h * 0.54f, heroPaint)
            canvas.drawText("VOL ${tel.mediaVolumePercent}%", rx, h * 0.70f, labelPaint)
            canvas.drawText("TAP PLAY/PAUSE", rx, h - pad, accentLabelPaint)
            return true
        }

        "ctl_buds_dual_pods" -> {
            val label = config.customTitle.ifBlank { tel.budsDeviceName }.uppercase(Locale.US).take(14)
            drawTopHeader(label, if (tel.budsConnected) "PAIRED" else "STANDBY", rightAccent = tel.budsConnected, leftDot = true, leftDotActive = tel.budsConnected)
            val podTop = pad + 20f * dp
            val podBot = h - pad - 18f * dp
            val gap = 10f * dp
            val halfW = (w - pad * 2f - gap) / 2f
            val lBox = RectF(pad, podTop, pad + halfW, podBot)
            val rBox = RectF(pad + halfW + gap, podTop, w - pad, podBot)
            for ((idx, box) in listOf(lBox, rBox).withIndex()) {
                fillPaint.color = variantInt
                canvas.drawRoundRect(box, 14f * dp, 14f * dp, fillPaint)
                strokePaint.color = if (tel.budsConnected) inkInt else borderInt
                strokePaint.strokeWidth = 1.1f * dp
                canvas.drawRoundRect(box, 14f * dp, 14f * dp, strokePaint)
                val sideTag = if (idx == 0) "L" else "R"
                fitHeroText(sideTag, box.width() * 0.35f, 24f, 16f)
                canvas.drawText(sideTag, box.left + 12f * dp, box.centerY() + 8f * dp, heroPaint)
                // Mini pod stem glyph on right side of capsule
                val gx = box.right - 22f * dp
                val gy = box.centerY() - 8f * dp
                fillPaint.color = if (tel.budsConnected) inkInt else mutedInt
                canvas.drawCircle(gx, gy, 7f * dp, fillPaint)
                strokePaint.color = if (tel.budsConnected) inkInt else mutedInt
                strokePaint.strokeWidth = 2f * dp
                canvas.drawLine(gx, gy + 5f * dp, gx, gy + 20f * dp, strokePaint)
                fillPaint.color = if (idx == 1 && tel.budsConnected) accentInt else dotInt
                canvas.drawCircle(gx, gy + 11f * dp, 2.2f * dp, fillPaint)
            }
            drawDotBar(h - pad - 4f * dp, tel.mediaVolumePercent / 100f, 16)
            return true
        }

        "ctl_media_cassette_mini" -> {
            drawTopHeader("REEL", if (tel.isMusicPlaying) "PLAY" else "STOP", rightAccent = tel.isMusicPlaying, leftDot = true, leftDotActive = tel.isMusicPlaying)
            val deck = RectF(pad, pad + 20f * dp, w - pad, h - pad - 20f * dp)
            fillPaint.color = variantInt
            canvas.drawRoundRect(deck, 14f * dp, 14f * dp, fillPaint)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1.2f * dp
            canvas.drawRoundRect(deck, 14f * dp, 14f * dp, strokePaint)
            val spoolR = min(deck.width() * 0.19f, deck.height() * 0.34f)
            val cy = deck.centerY()
            val lx = deck.left + deck.width() * 0.30f
            val rx = deck.left + deck.width() * 0.70f
            for ((idx, cx) in listOf(lx, rx).withIndex()) {
                strokePaint.color = inkInt
                strokePaint.strokeWidth = 2f * dp
                canvas.drawCircle(cx, cy, spoolR, strokePaint)
                for (s in 0 until 3) {
                    val a = ((s * 120.0 + if (tel.isMusicPlaying) second * 6.0 else 0.0) * PI / 180.0)
                    canvas.drawLine(cx, cy, cx + (spoolR * 0.75f * cos(a)).toFloat(), cy + (spoolR * 0.75f * sin(a)).toFloat(), strokePaint)
                }
                fillPaint.color = if (idx == 1 && tel.isMusicPlaying) accentInt else inkInt
                canvas.drawCircle(cx, cy, 3.2f * dp, fillPaint)
            }
            // Tape bridge line
            strokePaint.color = mutedInt
            strokePaint.strokeWidth = 1.2f * dp
            canvas.drawLine(lx, cy + spoolR, rx, cy + spoolR, strokePaint)
            canvas.drawText(tel.audioOutputLabel.take(10), pad, h - pad, labelPaint)
            val v = "${tel.mediaVolumePercent}%"
            canvas.drawText(v, w - pad - accentLabelPaint.measureText(v), h - pad, accentLabelPaint)
            return true
        }

        // ═══════════════════════════════════════════════════════════════════════
        // PHOTOS & QUOTES V2 (5 bespoke silhouettes)
        // ═══════════════════════════════════════════════════════════════════════
        "studio_film_contact_sheet" -> {
            val title = config.customTitle.ifBlank { "ROLL 04 · 35MM" }.uppercase(Locale.US)
            drawTopHeader(title, "CONTACT", rightAccent = true, leftDot = true)
            val sheetTop = pad + 20f * dp
            val sheetBot = h - pad - 18f * dp
            // Top & bottom sprocket strip
            val sprockets = 10
            val spStep = (w - pad * 2f) / sprockets
            fillPaint.color = dotInt
            for (i in 0 until sprockets) {
                val sx = pad + i * spStep + spStep * 0.25f
                canvas.drawRoundRect(RectF(sx, sheetTop, sx + spStep * 0.5f, sheetTop + 5f * dp), 1.5f * dp, 1.5f * dp, fillPaint)
                canvas.drawRoundRect(RectF(sx, sheetBot - 5f * dp, sx + spStep * 0.5f, sheetBot), 1.5f * dp, 1.5f * dp, fillPaint)
            }
            val gridTop = sheetTop + 10f * dp
            val gridBot = sheetBot - 10f * dp
            val gap = 8f * dp
            val cellW = (w - pad * 2f - gap) / 2f
            val cellH = (gridBot - gridTop - gap) / 2f
            val frameCodes = listOf("01A", "02A", "03A", "04A")
            for (r in 0 until 2) {
                for (c in 0 until 2) {
                    val idx = r * 2 + c
                    val rect = RectF(
                        pad + c * (cellW + gap),
                        gridTop + r * (cellH + gap),
                        pad + c * (cellW + gap) + cellW,
                        gridTop + r * (cellH + gap) + cellH
                    )
                    drawCroppedPhoto(rect, circular = false)
                    // Grease-pencil select frame on 02A
                    strokePaint.color = if (idx == 1) accentInt else borderInt
                    strokePaint.strokeWidth = if (idx == 1) 2.2f * dp else 1f * dp
                    canvas.drawRoundRect(rect, 10f * dp, 10f * dp, strokePaint)
                    canvas.drawText(frameCodes[idx], rect.left + 6f * dp, rect.bottom - 5f * dp, if (idx == 1) accentLabelPaint else inkLabelPaint)
                }
            }
            canvas.drawText("ISO 400 · MONO", pad, h - pad, labelPaint)
            canvas.drawText("SELECT #02A", w - pad - accentLabelPaint.measureText("SELECT #02A"), h - pad, accentLabelPaint)
            return true
        }

        "studio_camera_viewfinder" -> {
            val title = config.customTitle.ifBlank { "35MM · F/1.8" }.uppercase(Locale.US)
            drawTopHeader("VF · REC", title.take(14), rightAccent = true, leftDot = true)
            val vfRect = RectF(pad, pad + 18f * dp, w - pad, h - pad - 16f * dp)
            drawCroppedPhoto(vfRect, circular = false)
            // Viewfinder L-corner brackets & center focus reticle
            val arm = 12f * dp
            strokePaint.color = inkInt
            strokePaint.strokeWidth = 2f * dp
            // Top-left
            canvas.drawLine(vfRect.left + 6f * dp, vfRect.top + 6f * dp, vfRect.left + 6f * dp + arm, vfRect.top + 6f * dp, strokePaint)
            canvas.drawLine(vfRect.left + 6f * dp, vfRect.top + 6f * dp, vfRect.left + 6f * dp, vfRect.top + 6f * dp + arm, strokePaint)
            // Top-right
            canvas.drawLine(vfRect.right - 6f * dp, vfRect.top + 6f * dp, vfRect.right - 6f * dp - arm, vfRect.top + 6f * dp, strokePaint)
            canvas.drawLine(vfRect.right - 6f * dp, vfRect.top + 6f * dp, vfRect.right - 6f * dp, vfRect.top + 6f * dp + arm, strokePaint)
            // Bottom-left
            canvas.drawLine(vfRect.left + 6f * dp, vfRect.bottom - 6f * dp, vfRect.left + 6f * dp + arm, vfRect.bottom - 6f * dp, strokePaint)
            canvas.drawLine(vfRect.left + 6f * dp, vfRect.bottom - 6f * dp, vfRect.left + 6f * dp, vfRect.bottom - 6f * dp - arm, strokePaint)
            // Bottom-right
            canvas.drawLine(vfRect.right - 6f * dp, vfRect.bottom - 6f * dp, vfRect.right - 6f * dp - arm, vfRect.bottom - 6f * dp, strokePaint)
            canvas.drawLine(vfRect.right - 6f * dp, vfRect.bottom - 6f * dp, vfRect.right - 6f * dp, vfRect.bottom - 6f * dp - arm, strokePaint)
            // Center reticle
            strokePaint.color = accentInt
            strokePaint.strokeWidth = 1.6f * dp
            canvas.drawCircle(vfRect.centerX(), vfRect.centerY(), 11f * dp, strokePaint)
            fillPaint.color = accentInt
            canvas.drawCircle(vfRect.centerX(), vfRect.centerY(), 2.4f * dp, fillPaint)
            canvas.drawText("ISO 400   1/125   AF-S", pad, h - pad, labelPaint)
            return true
        }

        "studio_typewriter_slip" -> {
            // Left punched binder margin
            val marginX = pad + 18f * dp
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1f * dp
            canvas.drawLine(marginX, pad, marginX, h - pad, strokePaint)
            for (i in 0 until 4) {
                val hy = pad + 18f * dp + i * ((h - pad * 2f - 36f * dp) / 3f)
                strokePaint.color = borderInt
                canvas.drawCircle(pad + 6f * dp, hy, 4f * dp, strokePaint)
            }
            val contentX = marginX + 12f * dp
            val tag = config.customTitle.ifBlank { "FIELD MEMO" }.uppercase(Locale.US)
            canvas.drawText("■ $tag", contentX, pad + 10f * dp, accentLabelPaint)
            val (quote, author) = WidgetCatalog.resolveQuoteForDeck(
                deckIndex = config.goalValue,
                cycleIndex = config.currentValue,
                customText = config.customNote,
                customAuthor = tag
            )
            val monoBody = Paint(labelPaint).apply {
                color = inkInt
                textSize = 11.5f * dp
            }
            drawWrappedText(quote, contentX, pad + 32f * dp, w - pad - contentX, 3, monoBody)
            canvas.drawText("— $author", contentX, h - pad, labelPaint)
            return true
        }

        "studio_word_of_day" -> {
            val words = UniqueWidgetCatalogV2.lexiconWords
            val (word, phonetic, def) = words[config.currentValue.mod(words.size)]
            drawTopHeader("LEXICON", "NOUN", rightAccent = true, leftDot = true)
            fitHeroText(word, w - pad * 2f, 24f, 15f)
            canvas.drawText(word, pad, pad + 44f * dp, heroPaint)
            canvas.drawText(phonetic, pad, pad + 59f * dp, accentLabelPaint)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1f * dp
            canvas.drawLine(pad, pad + 66f * dp, w - pad, pad + 66f * dp, strokePaint)
            val bp = Paint(bodyPaint).apply { textSize = 10.2f * dp; color = mutedInt }
            drawWrappedText(def, pad, pad + 82f * dp, w - pad * 2f, 3, bp)
            canvas.drawText("TAP NEXT", pad, h - pad, labelPaint)
            return true
        }

        "studio_color_swatch_photo" -> {
            val photoRect = RectF(pad, pad, w - pad, h * 0.68f)
            drawCroppedPhoto(photoRect, circular = false)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 1f * dp
            canvas.drawRoundRect(photoRect, 12f * dp, 12f * dp, strokePaint)
            val title = config.customTitle.ifBlank { "MONO · 01" }.uppercase(Locale.US)
            fitHeroText(title, w - pad * 2f - 18f * dp, 16f, 12f)
            canvas.drawText(title, pad, h - pad - 11f * dp, heroPaint)
            canvas.drawText("ARCHIVE SPEC", pad, h - pad, labelPaint)
            fillPaint.color = accentInt
            canvas.drawCircle(w - pad - 6f * dp, h - pad - 10f * dp, 5.2f * dp, fillPaint)
            return true
        }

        else -> return false
    }
}
