package com.example.widget

import android.graphics.Paint
import android.graphics.RectF
import com.example.data.telemetry.AstronomyCalculator
import com.example.model.CUSTOM_BUILDER_TYPE_ID
import com.example.model.CustomElementType
import com.example.model.CustomSlotConfig
import com.example.model.CustomWidgetBlueprint
import com.example.model.SlotAccentMode
import com.example.model.SlotAlignment
import com.example.model.SlotVisualStyle
import com.example.model.WidgetCatalog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun WidgetDrawCtx.drawCustomBlueprint(): Boolean {
    if (config.widgetTypeId != CUSTOM_BUILDER_TYPE_ID) return false
    val blueprint = CustomWidgetBlueprint.fromJson(config.customNote, config.gridSize)
    val slots = blueprint.normalizedSlots()
    val rects = blueprint.layout.slots

    val outerPad = 11f * dp
    val gap = if (rects.size == 1) 0f else 7f * dp
    val availW = (w - outerPad * 2f).coerceAtLeast(40f)
    val availH = (h - outerPad * 2f).coerceAtLeast(40f)

    rects.forEachIndexed { idx, norm ->
        val slotCfg = slots.getOrElse(idx) { CustomSlotConfig() }
        val left = outerPad + norm.left * availW + (if (norm.left > 0.01f) gap / 2f else 0f)
        val top = outerPad + norm.top * availH + (if (norm.top > 0.01f) gap / 2f else 0f)
        val right = outerPad + norm.right * availW - (if (norm.right < 0.99f) gap / 2f else 0f)
        val bottom = outerPad + norm.bottom * availH - (if (norm.bottom < 0.99f) gap / 2f else 0f)
        val box = RectF(left, top, right, bottom)
        if (box.width() < 16f || box.height() < 16f) return@forEachIndexed

        if (blueprint.showSlotCards && rects.size > 1 && slotCfg.element != CustomElementType.PHOTO) {
            fillPaint.color = variantInt
            canvas.drawRoundRect(box, 13f * dp, 13f * dp, fillPaint)
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 0.9f * dp
            canvas.drawRoundRect(box, 13f * dp, 13f * dp, strokePaint)
        } else if (!blueprint.showSlotCards && rects.size > 1) {
            strokePaint.color = borderInt
            strokePaint.strokeWidth = 0.8f * dp
            if (norm.left > 0.01f) {
                canvas.drawLine(box.left - gap / 2f, box.top + 6f * dp, box.left - gap / 2f, box.bottom - 6f * dp, strokePaint)
            }
            if (norm.top > 0.01f) {
                canvas.drawLine(box.left + 6f * dp, box.top - gap / 2f, box.right - 6f * dp, box.top - gap / 2f, strokePaint)
            }
        }

        drawSlotElement(box, slotCfg, isSingleSlot = rects.size == 1)
    }
    return true
}

private fun WidgetDrawCtx.drawSlotElement(
    box: RectF,
    slot: CustomSlotConfig,
    isSingleSlot: Boolean
) {
    val tel = snapshot.telemetry
    val bw = box.width()
    val bh = box.height()
    val sMin = min(bw, bh)
    val inPad = (if (isSingleSlot) 6f else 9f) * dp
    val inner = RectF(box.left + inPad, box.top + inPad, box.right - inPad, box.bottom - inPad)
    val iw = inner.width().coerceAtLeast(16f)
    val ih = inner.height().coerceAtLeast(16f)
    val compact = sMin < 95f * dp
    val centered = slot.alignment == SlotAlignment.CENTER

    val primaryColor = when (slot.accent) {
        SlotAccentMode.RED_ACCENT -> accentInt
        SlotAccentMode.SUBTLE -> mutedInt
        SlotAccentMode.NORMAL -> inkInt
    }
    val headerText = slot.label.ifBlank { slot.element.defaultTitle }.uppercase(Locale.US).take(14)

    fun drawSlotHeader(leftLbl: String, rightLbl: String = "", rightRed: Boolean = false) {
        if (ih < 42f * dp) return
        val lp = Paint(labelPaint).apply {
            textSize = (if (compact) 7.5f else 8.8f) * dp
            color = if (slot.accent == SlotAccentMode.RED_ACCENT) accentInt else mutedInt
        }
        val baseY = inner.top + lp.textSize
        if (centered && rightLbl.isEmpty()) {
            canvas.drawText(leftLbl, inner.centerX() - lp.measureText(leftLbl) / 2f, baseY, lp)
        } else {
            canvas.drawText(leftLbl, inner.left, baseY, lp)
            if (rightLbl.isNotEmpty()) {
                val rp = Paint(lp).apply { color = if (rightRed) accentInt else mutedInt }
                canvas.drawText(rightLbl, inner.right - rp.measureText(rightLbl), baseY, rp)
            }
        }
    }

    fun drawHeroInSlot(text: String, yCenter: Float, idealDp: Float) {
        val hp = Paint(heroPaint).apply {
            color = primaryColor
            textSize = (idealDp * dp).coerceAtMost(ih * 0.56f)
        }
        val measured = hp.measureText(text)
        if (measured > iw && measured > 0f) {
            hp.textSize = (hp.textSize * (iw / measured)).coerceAtLeast(11f * dp)
        }
        val fm = hp.fontMetrics
        val baseline = yCenter - (fm.ascent + fm.descent) / 2f
        val x = if (centered) inner.centerX() - hp.measureText(text) / 2f else inner.left
        canvas.drawText(text, x, baseline, hp)
    }

    when (slot.element) {
        CustomElementType.CLOCK_DIGITAL -> {
            val rightTag = if (config.use24Hour) "24H" else AstronomyCalculator.formatAmPm(snapshot.nowMillis)
            if (slot.style != SlotVisualStyle.MINIMAL) drawSlotHeader(headerText, rightTag, rightRed = true)
            val txt = if (slot.style == SlotVisualStyle.MATRIX && bw > bh * 1.4f) {
                String.format(Locale.US, "%s:%02d", timeText, cal.get(Calendar.SECOND))
            } else timeText
            drawHeroInSlot(txt, inner.centerY() + (if (slot.style != SlotVisualStyle.MINIMAL) 4f * dp else 0f), if (isSingleSlot) 52f else 32f)
            if (slot.style == SlotVisualStyle.MATRIX && ih > 56f * dp) {
                drawDotBar(inner.bottom - 3f * dp, cal.get(Calendar.SECOND) / 60f, if (iw > 150f * dp) 14 else 8, inner.left, inner.right)
            }
        }

        CustomElementType.CLOCK_ANALOG -> {
            val cx = inner.centerX()
            val cy = inner.centerY()
            val r = min(iw, ih) * 0.44f
            val h24 = cal.get(Calendar.HOUR_OF_DAY)
            val mn = cal.get(Calendar.MINUTE)
            val sc = cal.get(Calendar.SECOND)
            val marks = if (slot.style == SlotVisualStyle.MINIMAL) 4 else 12
            for (i in 0 until marks) {
                val a = (-90.0 + i * (360.0 / marks)) * PI / 180.0
                val card = i % (marks / 4).coerceAtLeast(1) == 0
                fillPaint.color = if (card) primaryColor else dotInt
                canvas.drawCircle(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat(), (if (card) 2.2f else 1.3f) * dp, fillPaint)
            }
            val hAng = (-90.0 + ((h24 % 12) + mn / 60.0) * 30.0) * PI / 180.0
            val mAng = (-90.0 + mn * 6.0) * PI / 180.0
            val sAng = (-90.0 + sc * 6.0) * PI / 180.0
            strokePaint.color = primaryColor
            strokePaint.strokeWidth = 2.6f * dp
            canvas.drawLine(cx, cy, cx + (r * 0.48f * cos(hAng)).toFloat(), cy + (r * 0.48f * sin(hAng)).toFloat(), strokePaint)
            strokePaint.strokeWidth = 1.7f * dp
            canvas.drawLine(cx, cy, cx + (r * 0.76f * cos(mAng)).toFloat(), cy + (r * 0.76f * sin(mAng)).toFloat(), strokePaint)
            fillPaint.color = accentInt
            canvas.drawCircle(cx + (r * 0.82f * cos(sAng)).toFloat(), cy + (r * 0.82f * sin(sAng)).toFloat(), 2.6f * dp, fillPaint)
            canvas.drawCircle(cx, cy, 2.5f * dp, fillPaint)
        }

        CustomElementType.DATE_DAY -> {
            val wk = SimpleDateFormat("EEE", Locale.US).format(Date(snapshot.nowMillis)).uppercase(Locale.US)
            val mo = SimpleDateFormat("MMM", Locale.US).format(Date(snapshot.nowMillis)).uppercase(Locale.US)
            val day = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
            drawSlotHeader(wk, mo, rightRed = true)
            drawHeroInSlot(day, inner.centerY() + 6f * dp, if (isSingleSlot) 56f else 34f)
            if (ih > 74f * dp && slot.style == SlotVisualStyle.MATRIX) {
                drawDotBar(inner.bottom - 3f * dp, cal.get(Calendar.DAY_OF_MONTH) / 31f, 10, inner.left, inner.right)
            }
        }

        CustomElementType.BATTERY -> {
            val pct = tel.batteryPercent
            if (slot.style == SlotVisualStyle.MATRIX && sMin >= 70f * dp) {
                val r = min(iw, ih) * 0.40f
                drawDotRing(inner.centerX(), inner.centerY(), r, pct / 100f, 18)
                drawHeroInSlot("$pct%", inner.centerY(), 20f)
            } else {
                drawSlotHeader(headerText, if (tel.isCharging) "CHG" else "BAT", rightRed = tel.isCharging)
                drawHeroInSlot("$pct%", inner.centerY() + 2f * dp, if (isSingleSlot) 44f else 28f)
                if (slot.style != SlotVisualStyle.MINIMAL && ih > 48f * dp) {
                    drawDotBar(inner.bottom - 3f * dp, pct / 100f, if (iw > 120f * dp) 12 else 7, inner.left, inner.right)
                }
            }
        }

        CustomElementType.STORAGE -> {
            val pctInt = (tel.storagePercent * 100).roundToInt()
            if (slot.style == SlotVisualStyle.MATRIX && sMin >= 70f * dp) {
                drawDotRing(inner.centerX(), inner.centerY(), min(iw, ih) * 0.40f, tel.storagePercent, 18)
                drawHeroInSlot("$pctInt%", inner.centerY(), 19f)
            } else {
                drawSlotHeader(headerText, "$pctInt%", rightRed = true)
                val free = (tel.storageTotalGb - tel.storageUsedGb).coerceAtLeast(0f).roundToInt()
                drawHeroInSlot("${free}G", inner.centerY() + 2f * dp, 26f)
                if (slot.style != SlotVisualStyle.MINIMAL && ih > 48f * dp) {
                    drawDotBar(inner.bottom - 3f * dp, tel.storagePercent, if (iw > 120f * dp) 12 else 7, inner.left, inner.right)
                }
            }
        }

        CustomElementType.RAM -> {
            val pctInt = (tel.ramPercent * 100).roundToInt()
            if (slot.style == SlotVisualStyle.MATRIX && sMin >= 70f * dp) {
                drawDotRing(inner.centerX(), inner.centerY(), min(iw, ih) * 0.40f, tel.ramPercent, 18)
                drawHeroInSlot("$pctInt%", inner.centerY(), 19f)
            } else {
                drawSlotHeader(headerText, "$pctInt%", rightRed = true)
                drawHeroInSlot(String.format(Locale.US, "%.1fG", tel.ramUsedGb), inner.centerY() + 2f * dp, 26f)
                if (slot.style != SlotVisualStyle.MINIMAL && ih > 48f * dp) {
                    drawDotBar(inner.bottom - 3f * dp, tel.ramPercent, if (iw > 120f * dp) 12 else 7, inner.left, inner.right)
                }
            }
        }

        CustomElementType.WIFI_STATUS -> {
            drawSlotHeader(headerText, if (tel.wifiEnabled) "ON" else "OFF", rightRed = tel.wifiEnabled)
            if (slot.style == SlotVisualStyle.MINIMAL) {
                drawHeroInSlot(if (tel.wifiEnabled) "ON" else "OFF", inner.centerY() + 6f * dp, 28f)
            } else {
                drawWifiGlyph(inner.centerX(), inner.bottom - ih * 0.18f, min(iw, ih) * 0.44f, tel.wifiEnabled)
            }
        }

        CustomElementType.BLUETOOTH_STATUS -> {
            drawSlotHeader(headerText, if (tel.bluetoothEnabled) "ON" else "OFF", rightRed = tel.bluetoothEnabled)
            if (slot.style == SlotVisualStyle.MINIMAL) {
                drawHeroInSlot(if (tel.bluetoothEnabled) "BT ON" else "BT OFF", inner.centerY() + 6f * dp, 24f)
            } else {
                drawBluetoothGlyph(inner.centerX(), inner.centerY() + 5f * dp, min(iw, ih) * 0.48f, tel.bluetoothEnabled)
            }
        }

        CustomElementType.AUDIO_EQ -> {
            drawSlotHeader(headerText, "${tel.mediaVolumePercent}%", rightRed = tel.isMusicPlaying)
            val eqTop = inner.top + (if (ih > 44f * dp) 16f * dp else 4f * dp)
            drawDotEqualizer(RectF(inner.left, eqTop, inner.right, inner.bottom), tel.isMusicPlaying, tel.mediaVolumePercent / 100f)
        }

        CustomElementType.LUNAR_PHASE -> {
            drawSlotHeader(headerText, "${snapshot.lunar.illuminationPercent}%", rightRed = true)
            val side = min(iw, ih - (if (ih > 50f * dp) 18f * dp else 4f * dp)).coerceAtLeast(24f * dp) * 0.85f
            drawMoonSphere(inner.centerX(), inner.centerY() + 5f * dp, side, snapshot.lunar.phaseFraction)
        }

        CustomElementType.DAY_PROGRESS -> {
            val frac = (cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)) / 1440f
            val pctInt = (frac * 100).roundToInt()
            drawSlotHeader(headerText, "$pctInt%", rightRed = true)
            if (slot.style == SlotVisualStyle.MATRIX && sMin >= 74f * dp) {
                drawDotRing(inner.centerX(), inner.centerY() + 4f * dp, min(iw, ih) * 0.34f, frac, 16)
            } else {
                drawHeroInSlot("$pctInt%", inner.centerY() + 2f * dp, 28f)
                if (ih > 48f * dp) drawDotBar(inner.bottom - 3f * dp, frac, if (iw > 120f * dp) 14 else 8, inner.left, inner.right)
            }
        }

        CustomElementType.CUSTOM_TEXT -> {
            if (slot.style != SlotVisualStyle.MINIMAL) drawSlotHeader(headerText)
            val txt = slot.textValue.ifBlank { "Less noise. More signal." }
            if (txt.length <= 12 && slot.style != SlotVisualStyle.MATRIX) {
                drawHeroInSlot(txt.uppercase(Locale.US), inner.centerY() + 5f * dp, 26f)
            } else {
                val p = Paint(bodyPaint).apply {
                    color = primaryColor
                    textSize = (if (compact) 10.5f else 12.5f) * dp
                }
                val startY = inner.top + (if (slot.style != SlotVisualStyle.MINIMAL && ih > 44f * dp) 24f * dp else 14f * dp)
                drawWrappedText(txt, inner.left, startY, iw, if (ih > 90f * dp) 4 else 2, p)
            }
        }

        CustomElementType.QUOTE -> {
            val deckIdx = WidgetCatalog.quoteDeckLabels.indexOf(slot.textValue.uppercase(Locale.US)).takeIf { it in 0..6 } ?: 0
            val (quote, author) = WidgetCatalog.resolveQuoteForDeck(deckIdx, config.currentValue, "", "")
            drawSlotHeader(headerText, if (!compact) author.take(10) else "", rightRed = true)
            val p = Paint(bodyPaint).apply {
                color = primaryColor
                textSize = (if (compact) 9.8f else 11.5f) * dp
            }
            val startY = inner.top + (if (ih > 44f * dp) 22f * dp else 12f * dp)
            drawWrappedText("“$quote”", inner.left, startY, iw, if (ih > 90f * dp) 4 else 2, p)
        }

        CustomElementType.PHOTO -> {
            drawCroppedPhoto(box, circular = slot.style == SlotVisualStyle.MATRIX)
            if (slot.label.isNotBlank() && slot.style != SlotVisualStyle.MINIMAL) {
                val lbl = slot.label.uppercase(Locale.US).take(12)
                val pw = labelPaint.measureText(lbl) + 14f * dp
                val ph = 16f * dp
                val pill = RectF(box.left + 6f * dp, box.bottom - ph - 6f * dp, box.left + 6f * dp + pw, box.bottom - 6f * dp)
                fillPaint.color = surfaceInt
                canvas.drawRoundRect(pill, 8f * dp, 8f * dp, fillPaint)
                canvas.drawText(lbl, pill.left + 7f * dp, pill.centerY() + 3f * dp, inkLabelPaint)
            }
        }

        CustomElementType.COUNTER -> {
            val goal = config.goalValue.coerceAtLeast(1)
            drawSlotHeader(headerText, "${config.currentValue}/$goal", rightRed = true)
            drawHeroInSlot(String.format(Locale.US, "%02d", config.currentValue), inner.centerY() + 2f * dp, 30f)
            if (ih > 48f * dp) {
                drawDotBar(inner.bottom - 3f * dp, (config.currentValue.toFloat() / goal).coerceIn(0f, 1f), goal.coerceIn(4, 12), inner.left, inner.right)
            }
        }

        CustomElementType.COUNTDOWN -> {
            val days = (abs(config.targetEpochMillis - snapshot.nowMillis) / 86_400_000L).toInt()
            drawSlotHeader(headerText, "DAYS", rightRed = true)
            drawHeroInSlot(String.format(Locale.US, "%02d", days), inner.centerY() + 4f * dp, 34f)
            if (ih > 64f * dp && slot.style != SlotVisualStyle.MINIMAL) {
                drawDotBar(inner.bottom - 3f * dp, 1f - (days.coerceAtMost(30) / 30f), 10, inner.left, inner.right)
            }
        }
    }
}
