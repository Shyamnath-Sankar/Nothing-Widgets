package com.example.model

import org.json.JSONArray
import org.json.JSONObject

const val CUSTOM_BUILDER_TYPE_ID = "custom_builder_widget"

data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

enum class CustomLayoutPreset(
    val label: String,
    val supportedSizes: Set<WidgetGridSize>,
    val slots: List<NormalizedRect>
) {
    SINGLE(
        label = "HERO",
        supportedSizes = setOf(WidgetGridSize.SMALL_2X2, WidgetGridSize.WIDE_4X2, WidgetGridSize.LARGE_4X4),
        slots = listOf(NormalizedRect(0f, 0f, 1f, 1f))
    ),
    SPLIT_V(
        label = "STACK 2",
        supportedSizes = setOf(WidgetGridSize.SMALL_2X2, WidgetGridSize.WIDE_4X2, WidgetGridSize.LARGE_4X4),
        slots = listOf(
            NormalizedRect(0f, 0f, 1f, 0.5f),
            NormalizedRect(0f, 0.5f, 1f, 1f)
        )
    ),
    SPLIT_H(
        label = "DUAL 2",
        supportedSizes = setOf(WidgetGridSize.WIDE_4X2, WidgetGridSize.LARGE_4X4),
        slots = listOf(
            NormalizedRect(0f, 0f, 0.5f, 1f),
            NormalizedRect(0.5f, 0f, 1f, 1f)
        )
    ),
    HERO_SIDE(
        label = "1 + 2 SIDE",
        supportedSizes = setOf(WidgetGridSize.WIDE_4X2, WidgetGridSize.LARGE_4X4),
        slots = listOf(
            NormalizedRect(0f, 0f, 0.58f, 1f),
            NormalizedRect(0.58f, 0f, 1f, 0.5f),
            NormalizedRect(0.58f, 0.5f, 1f, 1f)
        )
    ),
    TRIO_H(
        label = "TRIO 3",
        supportedSizes = setOf(WidgetGridSize.WIDE_4X2),
        slots = listOf(
            NormalizedRect(0f, 0f, 0.333f, 1f),
            NormalizedRect(0.333f, 0f, 0.666f, 1f),
            NormalizedRect(0.666f, 0f, 1f, 1f)
        )
    ),
    HERO_BOTTOM(
        label = "TOP + 2",
        supportedSizes = setOf(WidgetGridSize.LARGE_4X4),
        slots = listOf(
            NormalizedRect(0f, 0f, 1f, 0.52f),
            NormalizedRect(0f, 0.52f, 0.5f, 1f),
            NormalizedRect(0.5f, 0.52f, 1f, 1f)
        )
    ),
    QUAD(
        label = "QUAD 4",
        supportedSizes = setOf(WidgetGridSize.SMALL_2X2, WidgetGridSize.LARGE_4X4),
        slots = listOf(
            NormalizedRect(0f, 0f, 0.5f, 0.5f),
            NormalizedRect(0.5f, 0f, 1f, 0.5f),
            NormalizedRect(0f, 0.5f, 0.5f, 1f),
            NormalizedRect(0.5f, 0.5f, 1f, 1f)
        )
    ),
    SIX_GRID(
        label = "DECK 6",
        supportedSizes = setOf(WidgetGridSize.LARGE_4X4),
        slots = listOf(
            NormalizedRect(0f, 0f, 0.5f, 0.333f),
            NormalizedRect(0.5f, 0f, 1f, 0.333f),
            NormalizedRect(0f, 0.333f, 0.5f, 0.666f),
            NormalizedRect(0.5f, 0.333f, 1f, 0.666f),
            NormalizedRect(0f, 0.666f, 0.5f, 1f),
            NormalizedRect(0.5f, 0.666f, 1f, 1f)
        )
    );

    companion object {
        fun forSize(size: WidgetGridSize): List<CustomLayoutPreset> =
            entries.filter { size in it.supportedSizes }

        fun defaultForSize(size: WidgetGridSize): CustomLayoutPreset = when (size) {
            WidgetGridSize.SMALL_2X2 -> SPLIT_V
            WidgetGridSize.WIDE_4X2 -> HERO_SIDE
            WidgetGridSize.LARGE_4X4 -> HERO_BOTTOM
        }
    }
}

enum class CustomElementType(
    val shortLabel: String,
    val defaultTitle: String
) {
    CLOCK_DIGITAL("CLOCK", "TIME"),
    CLOCK_ANALOG("ANALOG", "DIAL"),
    DATE_DAY("DATE", "TODAY"),
    BATTERY("BATTERY", "POWER"),
    STORAGE("STORAGE", "FLASH"),
    RAM("RAM", "MEMORY"),
    WIFI_STATUS("WI-FI", "WI-FI"),
    BLUETOOTH_STATUS("BT", "BT"),
    AUDIO_EQ("AUDIO", "SOUND"),
    LUNAR_PHASE("MOON", "LUNAR"),
    DAY_PROGRESS("PROGRESS", "DAY %"),
    CUSTOM_TEXT("TEXT", "NOTE"),
    QUOTE("QUOTE", "WISDOM"),
    PHOTO("PHOTO", "STUDIO"),
    COUNTER("COUNTER", "COUNT"),
    COUNTDOWN("COUNTDOWN", "LAUNCH")
}

enum class SlotVisualStyle(val label: String) {
    CLASSIC("CLASSIC"),
    MATRIX("DOTS"),
    MINIMAL("MINIMAL")
}

enum class SlotAccentMode(val label: String) {
    NORMAL("MONO"),
    RED_ACCENT("RED"),
    SUBTLE("MUTED")
}

enum class SlotAlignment(val label: String) {
    LEFT("LEFT"),
    CENTER("CENTER")
}

enum class CustomTapAction(val label: String) {
    AUTO("AUTO SMART"),
    WIFI("WI-FI PANEL"),
    BLUETOOTH("BLUETOOTH"),
    INTERNET("INTERNET"),
    AUDIO_PLAY_PAUSE("PLAY / PAUSE"),
    INCREMENT_COUNTER("+1 COUNTER"),
    NEXT_QUOTE("NEXT QUOTE"),
    OPEN_APP("OPEN APP")
}

data class CustomSlotConfig(
    val element: CustomElementType = CustomElementType.CLOCK_DIGITAL,
    val label: String = "",
    val textValue: String = "",
    val style: SlotVisualStyle = SlotVisualStyle.CLASSIC,
    val accent: SlotAccentMode = SlotAccentMode.NORMAL,
    val alignment: SlotAlignment = SlotAlignment.LEFT
)

data class CustomWidgetBlueprint(
    val layout: CustomLayoutPreset = CustomLayoutPreset.HERO_SIDE,
    val showSlotCards: Boolean = true,
    val tapAction: CustomTapAction = CustomTapAction.AUTO,
    val slots: List<CustomSlotConfig> = defaultSlotsFor(CustomLayoutPreset.HERO_SIDE)
) {
    fun normalizedSlots(): List<CustomSlotConfig> {
        val needed = layout.slots.size
        if (slots.size == needed) return slots
        if (slots.size > needed) return slots.take(needed)
        val defaults = defaultSlotsFor(layout)
        return slots + defaults.drop(slots.size)
    }

    fun resolveInteractiveAction(): WidgetInteractiveAction {
        return when (tapAction) {
            CustomTapAction.WIFI -> WidgetInteractiveAction.OPEN_WIFI_PANEL
            CustomTapAction.BLUETOOTH -> WidgetInteractiveAction.OPEN_BLUETOOTH_SETTINGS
            CustomTapAction.INTERNET -> WidgetInteractiveAction.OPEN_INTERNET_PANEL
            CustomTapAction.AUDIO_PLAY_PAUSE -> WidgetInteractiveAction.TOGGLE_MEDIA_PLAY_PAUSE
            CustomTapAction.INCREMENT_COUNTER -> WidgetInteractiveAction.INCREMENT_TALLY
            CustomTapAction.NEXT_QUOTE -> WidgetInteractiveAction.NEXT_QUOTE
            CustomTapAction.OPEN_APP -> WidgetInteractiveAction.NONE
            CustomTapAction.AUTO -> {
                val activeElements = normalizedSlots().map { it.element }
                when {
                    CustomElementType.COUNTER in activeElements -> WidgetInteractiveAction.INCREMENT_TALLY
                    CustomElementType.WIFI_STATUS in activeElements -> WidgetInteractiveAction.OPEN_WIFI_PANEL
                    CustomElementType.BLUETOOTH_STATUS in activeElements -> WidgetInteractiveAction.OPEN_BLUETOOTH_SETTINGS
                    CustomElementType.AUDIO_EQ in activeElements -> WidgetInteractiveAction.TOGGLE_MEDIA_PLAY_PAUSE
                    CustomElementType.QUOTE in activeElements -> WidgetInteractiveAction.NEXT_QUOTE
                    else -> WidgetInteractiveAction.NONE
                }
            }
        }
    }

    fun toJson(): String {
        val root = JSONObject()
        root.put("v", 1)
        root.put("layout", layout.name)
        root.put("cards", showSlotCards)
        root.put("tap", tapAction.name)
        val arr = JSONArray()
        normalizedSlots().forEach { s ->
            val obj = JSONObject()
            obj.put("el", s.element.name)
            obj.put("lbl", s.label)
            obj.put("txt", s.textValue)
            obj.put("st", s.style.name)
            obj.put("ac", s.accent.name)
            obj.put("al", s.alignment.name)
            arr.put(obj)
        }
        root.put("slots", arr)
        return root.toString()
    }

    companion object {
        fun defaultSlotsFor(preset: CustomLayoutPreset): List<CustomSlotConfig> {
            val seed = listOf(
                CustomSlotConfig(element = CustomElementType.CLOCK_DIGITAL, label = "TIME", style = SlotVisualStyle.CLASSIC),
                CustomSlotConfig(element = CustomElementType.BATTERY, label = "BATTERY", style = SlotVisualStyle.MATRIX),
                CustomSlotConfig(element = CustomElementType.DATE_DAY, label = "DATE", style = SlotVisualStyle.CLASSIC),
                CustomSlotConfig(element = CustomElementType.WIFI_STATUS, label = "WI-FI", style = SlotVisualStyle.CLASSIC),
                CustomSlotConfig(element = CustomElementType.DAY_PROGRESS, label = "DAY", style = SlotVisualStyle.MATRIX),
                CustomSlotConfig(element = CustomElementType.CUSTOM_TEXT, label = "NOTE", textValue = "Less noise.")
            )
            return List(preset.slots.size) { idx -> seed[idx % seed.size] }
        }

        fun defaultForSize(size: WidgetGridSize): CustomWidgetBlueprint {
            val preset = CustomLayoutPreset.defaultForSize(size)
            return CustomWidgetBlueprint(
                layout = preset,
                showSlotCards = preset != CustomLayoutPreset.SINGLE,
                tapAction = CustomTapAction.AUTO,
                slots = defaultSlotsFor(preset)
            )
        }

        fun fromJson(raw: String, fallbackSize: WidgetGridSize = WidgetGridSize.WIDE_4X2): CustomWidgetBlueprint {
            if (raw.isBlank() || !raw.trimStart().startsWith("{")) {
                return defaultForSize(fallbackSize)
            }
            return runCatching {
                val root = JSONObject(raw)
                val layout = runCatching {
                    CustomLayoutPreset.valueOf(root.optString("layout", CustomLayoutPreset.HERO_SIDE.name))
                }.getOrDefault(CustomLayoutPreset.defaultForSize(fallbackSize))
                val cards = root.optBoolean("cards", true)
                val tap = runCatching {
                    CustomTapAction.valueOf(root.optString("tap", CustomTapAction.AUTO.name))
                }.getOrDefault(CustomTapAction.AUTO)
                val arr = root.optJSONArray("slots")
                val parsed = mutableListOf<CustomSlotConfig>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val el = runCatching {
                            CustomElementType.valueOf(o.optString("el", CustomElementType.CLOCK_DIGITAL.name))
                        }.getOrDefault(CustomElementType.CLOCK_DIGITAL)
                        val st = runCatching {
                            SlotVisualStyle.valueOf(o.optString("st", SlotVisualStyle.CLASSIC.name))
                        }.getOrDefault(SlotVisualStyle.CLASSIC)
                        val ac = runCatching {
                            SlotAccentMode.valueOf(o.optString("ac", SlotAccentMode.NORMAL.name))
                        }.getOrDefault(SlotAccentMode.NORMAL)
                        val al = runCatching {
                            SlotAlignment.valueOf(o.optString("al", SlotAlignment.LEFT.name))
                        }.getOrDefault(SlotAlignment.LEFT)
                        parsed.add(
                            CustomSlotConfig(
                                element = el,
                                label = o.optString("lbl", ""),
                                textValue = o.optString("txt", ""),
                                style = st,
                                accent = ac,
                                alignment = al
                            )
                        )
                    }
                }
                CustomWidgetBlueprint(
                    layout = layout,
                    showSlotCards = cards,
                    tapAction = tap,
                    slots = if (parsed.isEmpty()) defaultSlotsFor(layout) else parsed
                ).let { bp -> bp.copy(slots = bp.normalizedSlots()) }
            }.getOrDefault(defaultForSize(fallbackSize))
        }
    }
}
