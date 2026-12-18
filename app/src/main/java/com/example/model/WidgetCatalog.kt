package com.example.model

object WidgetCatalog {

    private val baseNighting: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "night_bedside_clock",
            number = 1,
            name = "Nightstand Dot Clock",
            subtitle = "Zero-glare OLED dot-matrix bedside clock with red AM/PM pip",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true
        ),
        WidgetSpec(
            typeId = "night_lunar_matrix",
            number = 2,
            name = "Lunar Phase Matrix",
            subtitle = "Real-time astronomical moon phase dot sphere & illumination",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.SMALL_2X2,
            isNightingFeatured = true
        ),
        WidgetSpec(
            typeId = "night_solar_horizon",
            number = 3,
            name = "Nocturnal Horizon Arc",
            subtitle = "On-device day/night solar arc aligned to your Auto-Night schedule",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true
        ),
        WidgetSpec(
            typeId = "night_sleep_cycles",
            number = 4,
            name = "Sleep Window Cycles",
            subtitle = "Bedtime target & 90-minute REM sleep cycle dot blocks",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true,
            customFieldType = WidgetCustomFieldType.SLEEP_TARGET,
            defaultTitle = "23:00",
            defaultGoal = 5
        ),
        WidgetSpec(
            typeId = "night_dimmer_mantra",
            number = 5,
            name = "Night Dimmer Mantra",
            subtitle = "Low-luminance nocturnal reflection for calm late hours",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true,
            interactiveAction = WidgetInteractiveAction.NEXT_QUOTE,
            defaultTitle = "SILENCE IS A FORM OF CLARITY."
        ),
        WidgetSpec(
            typeId = "night_circadian_ribbon",
            number = 6,
            name = "Circadian 24h Ribbon",
            subtitle = "24-dot daily rhythm bar tracking your current hour",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true
        ),
        WidgetSpec(
            typeId = "night_starlight_analog",
            number = 7,
            name = "Starlight Red-Pip Dial",
            subtitle = "Ultra-minimal OLED analog dial with single red hour pip",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.SMALL_2X2,
            isNightingFeatured = true
        ),
        WidgetSpec(
            typeId = "night_quiet_hours",
            number = 8,
            name = "Quiet Hours Status",
            subtitle = "Wind-down window indicator & auto-night schedule monitor",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.SMALL_2X2,
            isNightingFeatured = true,
            customFieldType = WidgetCustomFieldType.SLEEP_TARGET,
            defaultTitle = "22:00"
        )
    )

    private val baseControls: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "ctl_wifi_toggle",
            number = 31,
            name = "Wi-Fi Toggle Tile",
            subtitle = "Live Wi-Fi ON/OFF arcs — 1-tap toggle or quick Wi-Fi switch panel",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.OPEN_WIFI_PANEL
        ),
        WidgetSpec(
            typeId = "ctl_bluetooth_toggle",
            number = 32,
            name = "Bluetooth Toggle Tile",
            subtitle = "Live Bluetooth ON/OFF glyph — 1-tap enable prompt or BT switch",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.OPEN_BLUETOOTH_SETTINGS
        ),
        WidgetSpec(
            typeId = "ctl_internet_switch",
            number = 33,
            name = "Internet On / Off Pill",
            subtitle = "Live Wi-Fi & 5G/LTE status — 1-tap floating Internet switch panel",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.OPEN_INTERNET_PANEL
        ),
        WidgetSpec(
            typeId = "ctl_buds_card",
            number = 34,
            name = "Ear Buds Audio Card",
            subtitle = "Live wireless buds badge & volume — tap to enable BT or adjust audio",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.OPEN_BLUETOOTH_SETTINGS,
            customFieldType = WidgetCustomFieldType.BUDS_LABEL,
            defaultTitle = "EAR (2)"
        ),
        WidgetSpec(
            typeId = "ctl_buds_volume",
            number = 35,
            name = "Buds Music Control",
            subtitle = "Live earphone output & equalizer — 1-tap direct Play / Pause music",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_MEDIA_PLAY_PAUSE
        ),
        WidgetSpec(
            typeId = "ctl_quick_trio",
            number = 36,
            name = "Connectivity Trio Bar",
            subtitle = "Wi-Fi, Bluetooth & Internet ON/OFF strip — 1-tap floating toggle sheet",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.OPEN_INTERNET_PANEL
        ),
        WidgetSpec(
            typeId = "ctl_link_guard",
            number = 37,
            name = "Data & Link Guard",
            subtitle = "Live network & metered state — 1-tap Internet quick toggle panel",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.OPEN_INTERNET_PANEL
        ),
        WidgetSpec(
            typeId = "ctl_buds_night",
            number = 38,
            name = "Night Listening Buds",
            subtitle = "Low-glare OLED earbuds volume — 1-tap direct mute / volume HUD",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            isNightingFeatured = true,
            interactiveAction = WidgetInteractiveAction.OPEN_AUDIO_PANEL,
            customFieldType = WidgetCustomFieldType.BUDS_LABEL,
            defaultTitle = "EAR BUDS"
        )
    )

    private val baseStudio: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "studio_photo_mono",
            number = 61,
            name = "Studio Photo Frame",
            subtitle = "Zero-permission Photo Picker — switch Square or Circle aperture in Customize",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.SMALL_2X2,
            customFieldType = WidgetCustomFieldType.PHOTO_PICKER,
            defaultTitle = "FRAME 01"
        ),
        WidgetSpec(
            typeId = "studio_photo_polaroid",
            number = 62,
            name = "Studio Print Polaroid",
            subtitle = "Gallery matte photo print with custom title & signature red dot",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.LARGE_4X4,
            customFieldType = WidgetCustomFieldType.PHOTO_PICKER,
            defaultTitle = "ARCHIVE · 2026"
        ),
        WidgetSpec(
            typeId = "studio_photo_circle",
            number = 63,
            name = "Dot-Aperture Portrait",
            subtitle = "Circular studio crop with dot-matrix viewfinder ring",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.SMALL_2X2,
            customFieldType = WidgetCustomFieldType.PHOTO_PICKER,
            defaultTitle = "PORTRAIT"
        ),
        WidgetSpec(
            typeId = "studio_photo_wide",
            number = 64,
            name = "Cinematic Photo Strip",
            subtitle = "Wide 4×2 editorial studio photo frame with subtle caption bar",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.WIDE_4X2,
            customFieldType = WidgetCustomFieldType.PHOTO_PICKER,
            defaultTitle = "STUDIO STILL"
        ),
        WidgetSpec(
            typeId = "studio_quote_stoic",
            number = 65,
            name = "Daily Wisdom Quote",
            subtitle = "Tap to cycle — pick Stoic, Design, Zen, Craft, Haiku, or Custom in Customize",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.NEXT_QUOTE,
            customFieldType = WidgetCustomFieldType.CUSTOM_QUOTE,
            defaultTitle = "PERSONAL ETHOS",
            defaultSecondaryText = "Build things that respect people's attention.",
            defaultGoal = 0
        ),
        WidgetSpec(
            typeId = "studio_quote_design",
            number = 66,
            name = "Design Ethos Quote",
            subtitle = "Industrial & minimalist design maxims — tap for next principle",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.NEXT_QUOTE
        ),
        WidgetSpec(
            typeId = "studio_quote_custom",
            number = 67,
            name = "Custom Personal Quote",
            subtitle = "Pin your own custom quote & author signature on the home screen",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.WIDE_4X2,
            customFieldType = WidgetCustomFieldType.CUSTOM_QUOTE,
            defaultTitle = "PERSONAL ETHOS",
            defaultSecondaryText = "Build things that respect people's attention."
        ),
        WidgetSpec(
            typeId = "studio_photo_quote",
            number = 68,
            name = "Photo + Quote Studio",
            subtitle = "Editorial split combining photo & quote — switch Circle or Square crop in Customize",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.NEXT_QUOTE,
            customFieldType = WidgetCustomFieldType.PHOTO_AND_QUOTE,
            defaultTitle = "STILLNESS",
            defaultSecondaryText = "Good design is as little design as possible.",
            defaultGoal = 0
        )
    )

    private val baseTime: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "time_matrix_digital",
            number = 91,
            name = "Matrix Digital Clock",
            subtitle = "Signature Nothing dot-matrix HH:MM with crisp date strip",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.WIDE_4X2
        ),
        WidgetSpec(
            typeId = "time_analog_60dot",
            number = 92,
            name = "60-Dot Analog Dial",
            subtitle = "Perimeter 60-dot precision dial with red second marker",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "time_split_flap",
            number = 93,
            name = "Split-Flap Dot Clock",
            subtitle = "Mechanical dual-tile monochrome flip-board timepiece",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.WIDE_4X2
        ),
        WidgetSpec(
            typeId = "time_dual_world",
            number = 94,
            name = "Dual World Clock",
            subtitle = "Local time side-by-side with your selected global city",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.WIDE_4X2,
            customFieldType = WidgetCustomFieldType.TIMEZONE,
            defaultTitle = "Tokyo"
        ),
        WidgetSpec(
            typeId = "time_quad_global",
            number = 95,
            name = "Quad Global Matrix",
            subtitle = "Four major world timezones aligned in a crisp 2×2 grid",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.LARGE_4X4
        ),
        WidgetSpec(
            typeId = "time_binary_bcd",
            number = 96,
            name = "Binary BCD Dot Clock",
            subtitle = "6-column binary-coded decimal dot matrix for purists",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "time_word_clock",
            number = 97,
            name = "Typographic Word Clock",
            subtitle = "Spelled-out uppercase dot-grid prose time readout",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "time_epoch_telemetry",
            number = 98,
            name = "Epoch & UTC Telemetry",
            subtitle = "Live Unix timestamp, UTC offset & ISO week number",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.WIDE_4X2
        )
    )

    private val baseSystem: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "sys_battery_ring",
            number = 121,
            name = "Battery Dot Ring",
            subtitle = "Live battery percentage radial dot ring & charge status",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "sys_battery_thermal",
            number = 122,
            name = "Battery Thermal & Volt",
            subtitle = "Live cell temperature °C, millivolts & hardware health",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "sys_storage_matrix",
            number = 123,
            name = "Storage Matrix Bar",
            subtitle = "Live internal flash storage used vs free dot bar",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.WIDE_4X2
        ),
        WidgetSpec(
            typeId = "sys_ram_gauge",
            number = 124,
            name = "RAM Memory Gauge",
            subtitle = "Real-time system RAM pressure & available memory",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "sys_network_signal",
            number = 125,
            name = "Network & Link Card",
            subtitle = "Active Wi-Fi/Cellular link, metered status & online pip",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.OPEN_INTERNET_PANEL
        ),
        WidgetSpec(
            typeId = "sys_uptime_counter",
            number = 126,
            name = "System Uptime Matrix",
            subtitle = "Live hours and minutes elapsed since last device boot",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "sys_trio_dashboard",
            number = 127,
            name = "Trio System Dashboard",
            subtitle = "Battery, Storage & RAM aligned in a single 4×2 monitor",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.WIDE_4X2
        ),
        WidgetSpec(
            typeId = "sys_power_footprint",
            number = 128,
            name = "Power Footprint Badge",
            subtitle = "Shows zero-network offline eco status & battery saver mode",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.SMALL_2X2
        )
    )

    private val baseFocus: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "focus_pomodoro_ring",
            number = 151,
            name = "Pomodoro Focus Ring",
            subtitle = "Tap-to-start monochrome focus timer with radial dot progress",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_POMODORO,
            customFieldType = WidgetCustomFieldType.POMODORO_MINUTES,
            defaultTitle = "DEEP FOCUS",
            defaultGoal = 25
        ),
        WidgetSpec(
            typeId = "focus_event_countdown",
            number = 152,
            name = "Event Countdown",
            subtitle = "Days and hours remaining to your milestone target date",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            customFieldType = WidgetCustomFieldType.COUNTDOWN_EVENT,
            defaultTitle = "LAUNCH DAY"
        ),
        WidgetSpec(
            typeId = "focus_year_365",
            number = 153,
            name = "Year Progress Matrix",
            subtitle = "Visual dot matrix of the year elapsed with red today pip",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.WIDE_4X2
        ),
        WidgetSpec(
            typeId = "focus_quick_checklist",
            number = 154,
            name = "Quick 3-Task Checklist",
            subtitle = "Tap to cycle & check off your 3 highest-priority tasks",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.CYCLE_CHECKLIST,
            customFieldType = WidgetCustomFieldType.CHECKLIST_ITEMS,
            defaultTitle = "TODAY",
            defaultSecondaryText = "Ship release build|Review design tokens|Evening run"
        ),
        WidgetSpec(
            typeId = "focus_sticky_note",
            number = 155,
            name = "Sticky Dot Note",
            subtitle = "Stark monospace quick memo pinned right on your home screen",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            customFieldType = WidgetCustomFieldType.NOTE_TEXT,
            defaultTitle = "MEMO",
            defaultSecondaryText = "Less noise. More signal."
        ),
        WidgetSpec(
            typeId = "cal_bold_date",
            number = 156,
            name = "Bold Date Tile",
            subtitle = "Oversized dot-matrix day numeral with weekday & month pill",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.SMALL_2X2
        ),
        WidgetSpec(
            typeId = "cal_month_grid",
            number = 157,
            name = "Monthly Dot Calendar",
            subtitle = "Full current month grid highlighting today in signature red",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.LARGE_4X4
        ),
        WidgetSpec(
            typeId = "cal_week_strip",
            number = 158,
            name = "7-Day Week Strip",
            subtitle = "Horizontal monochrome week ribbon with active day pill",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.WIDE_4X2
        )
    )

    private val baseWellness: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "well_habit_streak",
            number = 181,
            name = "7-Day Habit Streak",
            subtitle = "Tap to log today's check-in across a 7-dot streak bar",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_HABIT_TODAY,
            customFieldType = WidgetCustomFieldType.HABIT_GOAL,
            defaultTitle = "MORNING WALK",
            defaultGoal = 7
        ),
        WidgetSpec(
            typeId = "well_hydration_dots",
            number = 182,
            name = "Hydration 8-Dot Counter",
            subtitle = "Tap +1 glass to fill your daily monochrome hydration matrix",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.INCREMENT_HYDRATION,
            customFieldType = WidgetCustomFieldType.HABIT_GOAL,
            defaultTitle = "WATER",
            defaultGoal = 8
        ),
        WidgetSpec(
            typeId = "well_breathing_478",
            number = 183,
            name = "4-7-8 Breathing Pacer",
            subtitle = "Calming dot-ring breathing cadence for night wind-down",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            isNightingFeatured = true,
            interactiveAction = WidgetInteractiveAction.TOGGLE_BREATHING,
            defaultTitle = "BREATHE"
        ),
        WidgetSpec(
            typeId = "well_tally_counter",
            number = 184,
            name = "Minimal Tally Counter",
            subtitle = "One-tap counter for coffees, reps, pages, or daily wins",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.INCREMENT_TALLY,
            customFieldType = WidgetCustomFieldType.TALLY_LABEL,
            defaultTitle = "ESPRESSO",
            defaultGoal = 10
        ),
        WidgetSpec(
            typeId = "well_focus_word",
            number = 185,
            name = "Daily Focus Word",
            subtitle = "Single high-impact dot-matrix intention anchoring your day",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            customFieldType = WidgetCustomFieldType.FOCUS_WORD,
            defaultTitle = "CLARITY"
        ),
        WidgetSpec(
            typeId = "well_mood_dots",
            number = 186,
            name = "5-Dot Mood Logger",
            subtitle = "Tap to log current energy state across 5 tactile monochrome dots",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.CYCLE_MOOD,
            defaultTitle = "STATE"
        ),
        WidgetSpec(
            typeId = "well_reading_tracker",
            number = 187,
            name = "Reading Page Tracker",
            subtitle = "Tap +10 pages to advance your current book dot bar",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.INCREMENT_PAGE,
            customFieldType = WidgetCustomFieldType.READING_BOOK,
            defaultTitle = "DIETER RAMS",
            defaultGoal = 240
        ),
        WidgetSpec(
            typeId = "focus_stopwatch",
            number = 188,
            name = "Tap Stopwatch Matrix",
            subtitle = "Precision tap-to-toggle elapsed stopwatch with red active pip",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_STOPWATCH,
            defaultTitle = "STOPWATCH"
        )
    )

    private val allLegacySpecs: List<WidgetSpec> = (
        baseNighting + ExtendedWidgetCatalogA.nightingExtras + UniqueWidgetCatalogV2.nightingV2 +
            baseControls + ExtendedWidgetCatalogA.controlsExtras + UniqueWidgetCatalogV2.controlsV2 +
            baseStudio + ExtendedWidgetCatalogA.studioExtras + UniqueWidgetCatalogV2.studioV2 +
            baseTime + ExtendedWidgetCatalogB.timeExtras + UniqueWidgetCatalogV2.timeV2 +
            baseSystem + ExtendedWidgetCatalogB.systemExtras + UniqueWidgetCatalogV2.systemV2 +
            baseFocus + ExtendedWidgetCatalogB.focusExtras + UniqueWidgetCatalogV2.focusV2 +
            baseWellness + ExtendedWidgetCatalogB.wellnessExtras + UniqueWidgetCatalogV2.wellnessV2
        )

    private val curatedUniqueIds: Set<String> = setOf(
        // 1. Nighting & Bedside (15 genuinely distinct silhouettes)
        "night_bedside_clock", "night_vertical_stack", "night_lunar_matrix", "night_eclipse_ring",
        "night_solar_horizon", "night_sleep_cycles", "night_circadian_ribbon", "night_starlight_analog",
        "night_star_compass", "night_bedside_hub_4x4",
        "night_constellation_sky", "night_breathing_wave", "night_bedside_dock_flip",
        "night_moon_calendar", "night_dawn_countdown",
        // 2. Controls & Buds (18 genuinely distinct controls & audio gears)
        "ctl_wifi_toggle", "ctl_wifi_signal_bars", "ctl_wifi_wide_switch", "ctl_bluetooth_toggle",
        "ctl_bt_radar", "ctl_internet_switch", "ctl_quick_trio", "ctl_buds_card", "ctl_buds_volume",
        "ctl_volume_rotary", "ctl_vinyl_player", "ctl_tape_deck_wide", "ctl_command_hub_4x4",
        "ctl_eq_studio_sliders", "ctl_air_mode_radar", "ctl_sound_vu_meter",
        "ctl_buds_dual_pods", "ctl_media_cassette_mini",
        // 3. Photos & Quotes (12 truly distinct frames — shape & deck variants live inside Customize/Builder!)
        "studio_photo_mono", "studio_sprocket_wide", "studio_photo_polaroid", "studio_photo_quote",
        "studio_quote_stoic", "studio_japanese_concepts", "studio_poster_4x4",
        "studio_film_contact_sheet", "studio_camera_viewfinder", "studio_typewriter_slip",
        "studio_word_of_day", "studio_color_swatch_photo",
        // 4. Time & Clocks (19 distinct clock mechanisms)
        "time_matrix_digital", "time_analog_60dot", "time_orbital_watch", "time_split_flap",
        "time_vertical_split", "time_pendulum_tick", "time_dual_world", "time_triple_world",
        "time_quad_global", "time_binary_bcd", "time_word_clock", "time_epoch_telemetry",
        "time_metric_decimal", "time_monolith_4x4",
        "time_chronograph_dial", "time_matrix_bar_clock", "time_sun_dial_arc",
        "time_roman_minimal", "time_day_ring_clock",
        // 5. Telemetry & System (15 distinct hardware meters)
        "sys_battery_ring", "sys_battery_vertical_cell", "sys_battery_segmented", "sys_battery_thermal",
        "sys_storage_matrix", "sys_storage_blocks", "sys_ram_arc_gauge", "sys_uptime_counter",
        "sys_trio_dashboard", "sys_power_footprint", "sys_diagnostic_4x4",
        "sys_gauge_cluster_4x2", "sys_voltage_oscilloscope", "sys_storage_treemap",
        "sys_battery_pill_capsule",
        // 6. Focus & Calendar (16 distinct productivity & calendar layouts)
        "focus_pomodoro_ring", "focus_event_countdown", "focus_weekend_counter", "focus_day_progress",
        "focus_month_progress", "focus_year_4x4", "focus_quick_checklist", "focus_sticky_note",
        "cal_tear_off_desk", "cal_iso_week_badge", "cal_week_strip", "cal_month_grid",
        "focus_kanban_sprint", "focus_quarter_progress", "cal_year_dots_wide", "focus_deep_work_card",
        // 7. Habits & Life (15 distinct habit, wellness & mindful modules)
        "well_habit_streak", "well_commit_grid", "well_habit_30_4x4", "well_hydration_dots",
        "well_tally_counter", "well_breathing_478", "well_box_breathing", "well_focus_word",
        "well_mood_dots", "well_reading_tracker", "focus_stopwatch",
        "well_caffeine_curve", "well_meditation_gong", "well_weekly_scorecard", "well_step_odometer"
    )

    // Curated 110 genuinely distinct, zero-duplicate widgets across all 7 categories
    val allWidgets: List<WidgetSpec> = allLegacySpecs
        .filter { it.typeId in curatedUniqueIds }
        .mapIndexed { index, spec -> spec.copy(number = index + 1) }

    val customBuilderSpec: WidgetSpec = WidgetSpec(
        typeId = CUSTOM_BUILDER_TYPE_ID,
        number = 0,
        name = "Custom Widget",
        subtitle = "Modular multi-slot widget crafted in AnyWidgets Builder",
        category = WidgetCategory.STUDIO,
        defaultSize = WidgetGridSize.WIDE_4X2,
        defaultTitle = "MY CUSTOM WIDGET",
        badgeTag = "CUSTOM"
    )

    val byId: Map<String, WidgetSpec> = allLegacySpecs.associateBy { it.typeId } + allWidgets.associateBy { it.typeId }

    val quoteDeckLabels: List<String> = listOf(
        "STOIC", "DESIGN", "ZEN", "CRAFT", "DISCIPLINE", "HAIKU", "GRATITUDE", "CUSTOM"
    )

    fun resolveQuoteForDeck(deckIndex: Int, cycleIndex: Int, customText: String, customAuthor: String): Pair<String, String> {
        return when (deckIndex) {
            1 -> designQuotes[cycleIndex.mod(designQuotes.size)]
            2 -> zenQuotes[cycleIndex.mod(zenQuotes.size)]
            3 -> builderQuotes[cycleIndex.mod(builderQuotes.size)]
            4 -> disciplineQuotes[cycleIndex.mod(disciplineQuotes.size)]
            5 -> haikuQuotes[cycleIndex.mod(haikuQuotes.size)]
            6 -> gratitudePrompts[cycleIndex.mod(gratitudePrompts.size)]
            7 -> customText.ifBlank { "Build things that respect people's attention." } to customAuthor.ifBlank { "PERSONAL ETHOS" }
            else -> stoicQuotes[cycleIndex.mod(stoicQuotes.size)]
        }
    }

    fun getSpec(typeId: String): WidgetSpec =
        if (typeId == CUSTOM_BUILDER_TYPE_ID) customBuilderSpec else byId[typeId] ?: allWidgets.first()

    fun resolveInteractiveAction(config: WidgetConfig): WidgetInteractiveAction {
        return if (config.widgetTypeId == CUSTOM_BUILDER_TYPE_ID) {
            CustomWidgetBlueprint.fromJson(config.customNote, config.gridSize).resolveInteractiveAction()
        } else {
            getSpec(config.widgetTypeId).interactiveAction
        }
    }

    fun createCustomBuilderConfig(
        gridSize: WidgetGridSize = WidgetGridSize.WIDE_4X2,
        defaultTheme: WidgetThemeMode = WidgetThemeMode.DARK,
        use24Hour: Boolean = true
    ): WidgetConfig {
        val blueprint = CustomWidgetBlueprint.defaultForSize(gridSize)
        return WidgetConfig(
            widgetTypeId = CUSTOM_BUILDER_TYPE_ID,
            customName = "My Custom Widget",
            themeMode = defaultTheme,
            gridSize = gridSize,
            cornerRadiusDp = 24,
            backgroundOpacity = 1.0f,
            dotDensity = DotDensity.BALANCED,
            borderStyle = WidgetBorderStyle.HAIRLINE,
            showRedAccent = true,
            showDotBackdrop = true,
            use24Hour = use24Hour,
            monochromePhoto = true,
            photoPath = "",
            timezoneId = "Asia/Tokyo",
            customTitle = "CUSTOM",
            customNote = blueprint.toJson(),
            targetEpochMillis = System.currentTimeMillis() + 14L * 24L * 60L * 60L * 1000L,
            goalValue = 8,
            currentValue = 0,
            bitmaskState = 0
        )
    }

    fun createDefaultConfig(
        spec: WidgetSpec,
        defaultTheme: WidgetThemeMode = WidgetThemeMode.DARK,
        use24Hour: Boolean = true
    ): WidgetConfig {
        val defaultTarget = System.currentTimeMillis() + 14L * 24L * 60L * 60L * 1000L
        val defaultTz = when (spec.typeId) {
            "time_london_desk", "time_dual_strip" -> "Europe/London"
            "time_newyork_desk" -> "America/New_York"
            else -> "Asia/Tokyo"
        }
        return WidgetConfig(
            widgetTypeId = spec.typeId,
            customName = spec.name,
            themeMode = if (spec.category == WidgetCategory.NIGHTING) WidgetThemeMode.OLED_NIGHT else defaultTheme,
            gridSize = spec.defaultSize,
            cornerRadiusDp = 24,
            backgroundOpacity = 1.0f,
            dotDensity = DotDensity.BALANCED,
            borderStyle = WidgetBorderStyle.HAIRLINE,
            showRedAccent = true,
            showDotBackdrop = true,
            use24Hour = use24Hour,
            monochromePhoto = true,
            photoPath = "",
            timezoneId = defaultTz,
            customTitle = spec.defaultTitle.ifBlank { spec.name.uppercase() },
            customNote = spec.defaultSecondaryText,
            targetEpochMillis = defaultTarget,
            goalValue = spec.defaultGoal,
            currentValue = when (spec.typeId) {
                "well_hydration_dots", "well_hydration_wide" -> 5
                "well_caffeine_curve" -> 2
                "well_step_odometer" -> 42
                "well_mood_dots", "well_energy_dots" -> 4
                "well_reading_tracker" -> 90
                "well_pages_square" -> 120
                "well_tally_counter", "well_coffee_counter" -> 2
                "well_steps_goal" -> 6
                "well_pushups_tally" -> 3
                "well_protein_dots" -> 3
                "well_screen_free" -> 2
                else -> 0
            },
            bitmaskState = when {
                spec.typeId == "well_habit_streak" || spec.typeId == "well_weekly_scorecard" -> 0b0111011
                spec.typeId == "focus_quick_checklist" ||
                    spec.typeId == "focus_kanban_sprint" ||
                    spec.typeId == "focus_top3_compact" ||
                    spec.typeId == "focus_agenda_slot" ||
                    spec.typeId == "well_morning_routine" ||
                    spec.typeId == "well_evening_ritual" -> 0b001
                spec.renderTemplate == "well_habit_grid" -> 0b10110110111011
                else -> 0
            },
            timerDurationSec = if (spec.interactiveAction == WidgetInteractiveAction.TOGGLE_POMODORO) {
                spec.defaultGoal.coerceAtLeast(5) * 60
            } else {
                1500
            }
        )
    }

    val nightMantras: List<String> = listOf(
        "SILENCE IS A FORM OF CLARITY.",
        "REST NOW. BUILD TOMORROW.",
        "LESS LIGHT. DEEPER SLEEP.",
        "STILLNESS SHARPENS THE MIND.",
        "DISCONNECT TO RECONNECT.",
        "THE NIGHT BELONGS TO CALM."
    )

    val stoicQuotes: List<Pair<String, String>> = listOf(
        "You have power over your mind—not outside events. Realize this, and you will find strength." to "MARCUS AURELIUS",
        "Waste no more time arguing what a good person should be. Be one." to "MARCUS AURELIUS",
        "Luck is what happens when preparation meets opportunity." to "SENECA",
        "We suffer more often in imagination than in reality." to "SENECA",
        "Wealth consists not in having great possessions, but in having few wants." to "EPICTETUS",
        "The obstacle is the way." to "MARCUS AURELIUS"
    )

    val designQuotes: List<Pair<String, String>> = listOf(
        "Good design is as little design as possible." to "DIETER RAMS",
        "Simplicity is the ultimate sophistication." to "LEONARDO DA VINCI",
        "Perfection is achieved when there is nothing left to take away." to "SAINT-EXUPÉRY",
        "Make technology feel invisible, honest, and human." to "INDUSTRIAL ETHOS",
        "Details are not the details. They make the design." to "CHARLES EAMES",
        "Focus is saying no to a hundred good ideas." to "MINIMALISM"
    )

    val zenQuotes: List<Pair<String, String>> = listOf(
        "Before enlightenment, chop wood, carry water. After enlightenment, chop wood, carry water." to "ZEN PROVERB",
        "When you realize nothing is lacking, the whole world belongs to you." to "LAO TZU",
        "Nature does not hurry, yet everything is accomplished." to "TAO TE CHING",
        "Let go or be dragged." to "ZEN MAXIM",
        "The quieter you become, the more you are able to hear." to "STILLNESS"
    )

    val builderQuotes: List<Pair<String, String>> = listOf(
        "Craft is what remains when you care about the invisible seams." to "MAKER ETHOS",
        "Ship small, refine relentlessly, respect the user's calm." to "STUDIO NOTE",
        "Clear thinking becomes clear interfaces." to "SYSTEM DESIGN",
        "Measure twice, cut once, polish until it feels effortless." to "WORKSHOP",
        "Build tools that feel quiet in the hand and sharp in the mind." to "INDUSTRIAL CRAFT"
    )

    val disciplineQuotes: List<Pair<String, String>> = listOf(
        "Show up on the days when motivation stays home." to "DISCIPLINE",
        "Small daily reps compound into impossible results." to "CONSISTENCY",
        "Action cures anxiety." to "MOMENTUM",
        "Protect the morning; win the day." to "DEEP WORK",
        "Standards are what you tolerate when nobody is watching." to "CHARACTER"
    )

    val haikuQuotes: List<Pair<String, String>> = listOf(
        "Black glass holds the dark / One crimson dot marks the hour / Quiet fills the room" to "HAIKU · 01",
        "Cold rain on the screen / Monochrome beats keep the pace / Breathe in, let it pass" to "HAIKU · 02",
        "Silver lunar arc / Counting stillness dot by dot / Morning waits outside" to "HAIKU · 03",
        "Zero noise remains / Clean geometry of time / One step then the next" to "HAIKU · 04"
    )

    val gratitudePrompts: List<Pair<String, String>> = listOf(
        "What quiet moment today deserves a second look?" to "REFLECT",
        "Who made your week slightly lighter without asking?" to "GRATITUDE",
        "Name one simple tool or habit that served you well today." to "APPRECIATE",
        "What tiny win moved the needle forward this morning?" to "ACKNOWLEDGE"
    )

    val affirmations: List<Pair<String, String>> = listOf(
        "I move at a calm pace and finish what matters." to "DAILY ANCHOR",
        "My attention is valuable; I spend it deliberately." to "CLARITY",
        "Steady progress beats frantic perfection." to "GROUNDED",
        "I am present in this hour, unhurried and focused." to "STILLNESS"
    )

    val japaneseConcepts: List<Triple<String, String, String>> = listOf(
        Triple("IKIGAI", "生き甲斐", "A quiet reason for waking up each morning."),
        Triple("KAIZEN", "改善", "Continuous, humble improvement one small step at a time."),
        Triple("WABI-SABI", "侘寂", "Finding calm beauty in simplicity and imperfection."),
        Triple("SHOSHIN", "初心", "Beginner's mind — approaching craft with open curiosity."),
        Triple("MA", "間", "Intentional negative space that lets meaning breathe."),
        Triple("SHIBUI", "渋い", "Unobtrusive, timeless elegance free of excess.")
    )

    val curatedTimezones: List<Pair<String, String>> = listOf(
        "America/New_York" to "New York",
        "America/Los_Angeles" to "Los Angeles",
        "Europe/London" to "London",
        "Europe/Berlin" to "Berlin",
        "Asia/Dubai" to "Dubai",
        "Asia/Kolkata" to "Bengaluru",
        "Asia/Singapore" to "Singapore",
        "Asia/Tokyo" to "Tokyo",
        "Australia/Sydney" to "Sydney"
    )
}
