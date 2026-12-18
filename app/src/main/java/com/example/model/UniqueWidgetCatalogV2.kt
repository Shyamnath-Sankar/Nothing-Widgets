package com.example.model

/**
 * 32 brand-new, visually unmistakable bespoke widgets across all 7 categories,
 * lifting the main curated gallery to 110 truly unique zero-duplicate designs.
 */
object UniqueWidgetCatalogV2 {

    val nightingV2: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "night_constellation_sky",
            number = 211,
            name = "Constellation Sky Map",
            subtitle = "Nocturnal vector starfield with crimson Polaris marker & live time",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "night_breathing_wave",
            number = 212,
            name = "Nocturnal Sine Wave",
            subtitle = "Dotted OLED sleep-rhythm sine wave with calm red crest indicator",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true,
            interactiveAction = WidgetInteractiveAction.TOGGLE_BREATHING,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "night_bedside_dock_flip",
            number = 213,
            name = "Nightstand Flip Dock",
            subtitle = "Low-glare OLED split-flip cards with live charging status & battery bar",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "night_moon_calendar",
            number = 214,
            name = "7-Night Lunar Strip",
            subtitle = "Seven consecutive astronomical moon phase spheres with tonight's red halo",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.WIDE_4X2,
            isNightingFeatured = true,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "night_dawn_countdown",
            number = 215,
            name = "Countdown to Dawn",
            subtitle = "Nocturnal horizon dome counting hours remaining until your Auto-Night wake",
            category = WidgetCategory.NIGHTING,
            defaultSize = WidgetGridSize.SMALL_2X2,
            isNightingFeatured = true,
            customFieldType = WidgetCustomFieldType.SLEEP_TARGET,
            defaultTitle = "06:30",
            badgeTag = "NEW"
        )
    )

    val controlsV2: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "ctl_eq_studio_sliders",
            number = 216,
            name = "5-Band Graphic EQ",
            subtitle = "Industrial vertical audio faders with live volume response — tap for audio HUD",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.OPEN_AUDIO_PANEL,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "ctl_air_mode_radar",
            number = 217,
            name = "Signal & Link Radar",
            subtitle = "Concentric RF radar rings displaying live Wi-Fi, 5G & Bluetooth link pips",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.OPEN_INTERNET_PANEL,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "ctl_sound_vu_meter",
            number = 218,
            name = "Analog VU Needle Meter",
            subtitle = "Semicircular studio decibel gauge with live volume needle — tap Play / Pause",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_MEDIA_PLAY_PAUSE,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "ctl_buds_dual_pods",
            number = 219,
            name = "L / R Buds Telemetry",
            subtitle = "Split Left & Right earbuds hardware schematic with BT link & volume bar",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.OPEN_BLUETOOTH_SETTINGS,
            customFieldType = WidgetCustomFieldType.BUDS_LABEL,
            defaultTitle = "EAR (OPEN)",
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "ctl_media_cassette_mini",
            number = 220,
            name = "Mini Reel Deck",
            subtitle = "Compact dual-spool studio tape hub — 1-tap direct Play / Pause control",
            category = WidgetCategory.CONTROLS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_MEDIA_PLAY_PAUSE,
            badgeTag = "NEW"
        )
    )

    val studioV2: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "studio_film_contact_sheet",
            number = 221,
            name = "35mm Contact Sheet",
            subtitle = "4-frame darkroom proof sheet with sprocket holes & red grease-pencil select",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.LARGE_4X4,
            customFieldType = WidgetCustomFieldType.PHOTO_PICKER,
            defaultTitle = "ROLL 04 · 35MM",
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "studio_camera_viewfinder",
            number = 222,
            name = "Rangefinder Photo HUD",
            subtitle = "Editorial photo framed in an optical camera viewfinder with ISO & shutter HUD",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.WIDE_4X2,
            customFieldType = WidgetCustomFieldType.PHOTO_PICKER,
            defaultTitle = "35MM · F/1.8",
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "studio_typewriter_slip",
            number = 223,
            name = "Typewriter Note Slip",
            subtitle = "Perforated industrial memo ticket with binder holes — tap to cycle quote",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.NEXT_QUOTE,
            customFieldType = WidgetCustomFieldType.CUSTOM_QUOTE,
            defaultTitle = "FIELD MEMO",
            defaultSecondaryText = "Clarity comes from removing everything unnecessary.",
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "studio_word_of_day",
            number = 224,
            name = "Lexicon Word Card",
            subtitle = "Typographic dictionary card cycling minimalist craft & philosophy terms on tap",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.NEXT_QUOTE,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "studio_color_swatch_photo",
            number = 225,
            name = "Industrial Swatch Frame",
            subtitle = "Spec-card photo frame paired with a lower monochrome archive label plate",
            category = WidgetCategory.STUDIO,
            defaultSize = WidgetGridSize.SMALL_2X2,
            customFieldType = WidgetCustomFieldType.PHOTO_PICKER,
            defaultTitle = "MONO · 01",
            badgeTag = "NEW"
        )
    )

    val timeV2: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "time_chronograph_dial",
            number = 226,
            name = "Tri-Compax Chronograph",
            subtitle = "Mechanical 4×4 watch face with 3 live sub-dials & crimson chronograph sweep",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.LARGE_4X4,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "time_matrix_bar_clock",
            number = 227,
            name = "Proportional Time Bars",
            subtitle = "Swiss-poster horizontal ruler bars measuring exact Hours, Minutes & Seconds",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.WIDE_4X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "time_sun_dial_arc",
            number = 228,
            name = "24H Daylight Sundial",
            subtitle = "Sweeping solar altitude dome tracking sun position above crisp digital time",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.WIDE_4X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "time_roman_minimal",
            number = 229,
            name = "Bauhaus Roman Dial",
            subtitle = "Architectural XII·III·VI·IX cardinal dial with stepped inner minute ring",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.SMALL_2X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "time_day_ring_clock",
            number = 230,
            name = "Radial Hour Bezel",
            subtitle = "24-hour rotating-bezel rim lighting the current hour in crimson around digital time",
            category = WidgetCategory.TIME,
            defaultSize = WidgetGridSize.SMALL_2X2,
            badgeTag = "NEW"
        )
    )

    val systemV2: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "sys_gauge_cluster_4x2",
            number = 231,
            name = "3-Dial Telemetry Cluster",
            subtitle = "Triple automotive instrument gauges tracking live Battery, RAM & Storage",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.WIDE_4X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "sys_voltage_oscilloscope",
            number = 232,
            name = "Power Oscilloscope",
            subtitle = "Grid oscilloscope plotting live cell voltage (mV), temperature (°C) & health",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.WIDE_4X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "sys_storage_treemap",
            number = 233,
            name = "Storage Treemap Tile",
            subtitle = "Geometric Mondrian block breakdown showing live Used vs. Free device GB",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.SMALL_2X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "sys_battery_pill_capsule",
            number = 234,
            name = "Industrial Power Cell",
            subtitle = "Horizontal cylindrical battery cell with terminal cap & live charge chambers",
            category = WidgetCategory.SYSTEM,
            defaultSize = WidgetGridSize.WIDE_4X2,
            badgeTag = "NEW"
        )
    )

    val focusV2: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "focus_kanban_sprint",
            number = 235,
            name = "3-Column Sprint Board",
            subtitle = "Miniature TODO · DOING · DONE board — tap to advance active sprint tasks",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.LARGE_4X4,
            interactiveAction = WidgetInteractiveAction.CYCLE_CHECKLIST,
            customFieldType = WidgetCustomFieldType.CHECKLIST_ITEMS,
            defaultTitle = "SPRINT BOARD",
            defaultSecondaryText = "Draft spec\nBuild UI\nShip release",
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "focus_quarter_progress",
            number = 236,
            name = "Q1–Q4 Quarter Matrix",
            subtitle = "Four fiscal quarter blocks highlighting live progress & days left in quarter",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "cal_year_dots_wide",
            number = 237,
            name = "52-Week Year Matrix",
            subtitle = "Crisp 13×4 dot grid of all 52 weeks with current week highlighted in red",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "focus_deep_work_card",
            number = 238,
            name = "Deep Work Tape Timer",
            subtitle = "Braun-inspired focus timer deck with live countdown ruler — tap Start / Pause",
            category = WidgetCategory.FOCUS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_POMODORO,
            customFieldType = WidgetCustomFieldType.POMODORO_MINUTES,
            defaultTitle = "DEEP WORK",
            defaultGoal = 45,
            badgeTag = "NEW"
        )
    )

    val wellnessV2: List<WidgetSpec> = listOf(
        WidgetSpec(
            typeId = "well_caffeine_curve",
            number = 239,
            name = "Caffeine Curve Counter",
            subtitle = "Tap +1 cup to log caffeine against a visual half-life decay curve & cap",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.INCREMENT_HYDRATION,
            customFieldType = WidgetCustomFieldType.HABIT_GOAL,
            defaultTitle = "CAFFEINE",
            defaultGoal = 4,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "well_meditation_gong",
            number = 240,
            name = "Zen Ripple Timer",
            subtitle = "Concentric acoustic ripples radiating from a red center — tap to toggle calm",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.SMALL_2X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_BREATHING,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "well_weekly_scorecard",
            number = 241,
            name = "7-Day Habit Bars",
            subtitle = "Vertical M–S pill columns showing weekly rhythm — tap to check off today",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.TOGGLE_HABIT_TODAY,
            customFieldType = WidgetCustomFieldType.HABIT_GOAL,
            defaultTitle = "DAILY HABIT",
            defaultGoal = 7,
            badgeTag = "NEW"
        ),
        WidgetSpec(
            typeId = "well_step_odometer",
            number = 242,
            name = "Mechanical Odometer",
            subtitle = "4-drum rolling mechanical counter with red unit reel — tap to increment",
            category = WidgetCategory.WELLNESS,
            defaultSize = WidgetGridSize.WIDE_4X2,
            interactiveAction = WidgetInteractiveAction.INCREMENT_TALLY,
            customFieldType = WidgetCustomFieldType.TALLY_LABEL,
            defaultTitle = "REPS LOG",
            defaultGoal = 100,
            badgeTag = "NEW"
        )
    )

    val allV2Specs: List<WidgetSpec> =
        nightingV2 + controlsV2 + studioV2 + timeV2 + systemV2 + focusV2 + wellnessV2

    val lexiconWords: List<Triple<String, String, String>> = listOf(
        Triple("SATORI", "/sa-TOR-ee/", "Sudden quiet awakening to clear perception."),
        Triple("TACTILE", "/TAK-tul/", "Honest physical feedback you feel at a glance."),
        Triple("KINETIC", "/ki-NET-ik/", "Purposeful motion distilled into pure geometry."),
        Triple("AETHER", "/EE-ther/", "Clear open space above noise and clutter."),
        Triple("MONOLITH", "/MON-o-lith/", "Single cohesive form built with zero excess."),
        Triple("CADENCE", "/KAY-dens/", "Steady rhythmic pulse guiding daily focus.")
    )
}
