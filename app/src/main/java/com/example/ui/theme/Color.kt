package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// Default Warm Obsidian Stone & Smoked Glass Palette Constants
// (Zero neon glow, natural architectural materials)
// =========================================================================
val ObsidianBg = Color(0xFF111113)
val ObsidianBgDeep = Color(0xFF0B0B0D)
val ObsidianSurface = Color(0xFF17171A)
val ObsidianSurfaceContainer = Color(0xFF1C1C20)
val ObsidianSurfaceHigh = Color(0xFF242429)
val ObsidianSurfaceHighest = Color(0xFF2D2D33)
val ObsidianOutline = Color(0xFF2F2F35)
val ObsidianOutlineSubtle = Color(0xFF222227)

// Pure Neutral Smoked Glassmorphism Tokens
val GlassFillTop = Color(0xB326262B)
val GlassFillBottom = Color(0xD117171B)
val GlassDockFillTop = Color(0xCC242429)
val GlassDockFillBottom = Color(0xE6151519)
val GlassSpecularTop = Color(0x2EFFFFFF)
val GlassSpecularMid = Color(0x0DFFFFFF)
val GlassSpecularBottom = Color(0x59000000)
val GlassInnerSheen = Color(0x10FFFFFF)

// True Neutral Soft Dark Neumorphism Tokens
val NeumorphBase = Color(0xFF19191D)
val NeumorphConvexTop = Color(0xFF222227)
val NeumorphConvexBottom = Color(0xFF151519)
val NeumorphLightShadow = Color(0x47383840)
val NeumorphDarkShadow = Color(0xD9050507)
val NeumorphWellFill = Color(0xFF121215)
val NeumorphWellInnerDark = Color(0xB8040406)
val NeumorphWellInnerLight = Color(0x24FFFFFF)

// Organic Muted Botanical & Mineral Accents
val EmeraldPrimary = Color(0xFF5A9A7E)
val EmeraldBright = Color(0xFF7CB89D)
val EmeraldContainer = Color(0xFF1E332A)
val EmeraldOnPrimary = Color(0xFF0A1410)

val TacticalCyan = Color(0xFF90A8BC)
val TacticalCyanContainer = Color(0xFF1E2730)

val TacticalAmber = Color(0xFFC9A86A)
val TacticalAmberContainer = Color(0xFF332A19)

val BlunderCrimson = Color(0xFFC86D66)
val BlunderCrimsonContainer = Color(0xFF381E1C)

val TextPrimary = Color(0xFFF2F1EE)
val TextSecondary = Color(0xFF9E9D98)
val TextMuted = Color(0xFF6B6A66)

// Refined Move Quality Semantic Colors
val QualityBrilliant = Color(0xFF7BB3C4)
val QualityBest = Color(0xFF6BA68B)
val QualityGood = Color(0xFF94AC72)
val QualityBook = Color(0xFFA292B8)
val QualityInaccuracy = Color(0xFFC9A86A)
val QualityMistake = Color(0xFFC98B63)
val QualityBlunder = Color(0xFFC86D66)

// =========================================================================
// Full Architectural App Themes (Dark & Daylight Light Modes)
// =========================================================================
data class AcasAppThemePalette(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgDeep: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val outline: Color,
    val outlineSubtle: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassDockTop: Color,
    val glassDockBottom: Color,
    val glassSpecularTop: Color,
    val glassSpecularMid: Color,
    val glassSpecularBottom: Color,
    val glassInnerSheen: Color,
    val neuBase: Color,
    val neuConvexTop: Color,
    val neuConvexBottom: Color,
    val neuLightShadow: Color,
    val neuDarkShadow: Color,
    val neuWellFill: Color,
    val neuWellInnerDark: Color,
    val neuWellInnerLight: Color,
    val accentPrimary: Color,
    val accentBright: Color,
    val accentContainer: Color,
    val onAccent: Color,
    val secondary: Color,
    val tertiary: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val overheadGlow: Color,
    val ambientWarmth: Color
)

val AcasAppThemes = listOf(
    AcasAppThemePalette(
        id = "warm_obsidian",
        displayName = "Warm Obsidian",
        subtitle = "Matte charcoal & heritage sage",
        isDark = true,
        bgTop = Color(0xFF151518),
        bgMid = ObsidianBg,
        bgDeep = ObsidianBgDeep,
        surface = ObsidianSurface,
        surfaceContainer = ObsidianSurfaceContainer,
        surfaceHigh = ObsidianSurfaceHigh,
        surfaceHighest = ObsidianSurfaceHighest,
        outline = ObsidianOutline,
        outlineSubtle = ObsidianOutlineSubtle,
        glassFillTop = GlassFillTop,
        glassFillBottom = GlassFillBottom,
        glassDockTop = GlassDockFillTop,
        glassDockBottom = GlassDockFillBottom,
        glassSpecularTop = GlassSpecularTop,
        glassSpecularMid = GlassSpecularMid,
        glassSpecularBottom = GlassSpecularBottom,
        glassInnerSheen = GlassInnerSheen,
        neuBase = NeumorphBase,
        neuConvexTop = NeumorphConvexTop,
        neuConvexBottom = NeumorphConvexBottom,
        neuLightShadow = NeumorphLightShadow,
        neuDarkShadow = NeumorphDarkShadow,
        neuWellFill = NeumorphWellFill,
        neuWellInnerDark = NeumorphWellInnerDark,
        neuWellInnerLight = NeumorphWellInnerLight,
        accentPrimary = EmeraldPrimary,
        accentBright = EmeraldBright,
        accentContainer = EmeraldContainer,
        onAccent = EmeraldOnPrimary,
        secondary = TacticalCyan,
        tertiary = TacticalAmber,
        danger = BlunderCrimson,
        textPrimary = TextPrimary,
        textSecondary = TextSecondary,
        textMuted = TextMuted,
        overheadGlow = Color(0x0DFFFFFF),
        ambientWarmth = Color(0x0AD8CFC0)
    ),
    AcasAppThemePalette(
        id = "espresso_walnut",
        displayName = "Espresso Walnut",
        subtitle = "Smoked wood & brushed brass",
        isDark = true,
        bgTop = Color(0xFF191512),
        bgMid = Color(0xFF13100E),
        bgDeep = Color(0xFF0C0A09),
        surface = Color(0xFF1C1714),
        surfaceContainer = Color(0xFF221C18),
        surfaceHigh = Color(0xFF2B241F),
        surfaceHighest = Color(0xFF342C26),
        outline = Color(0xFF3B322B),
        outlineSubtle = Color(0xFF28221D),
        glassFillTop = Color(0xB82B241E),
        glassFillBottom = Color(0xD61B1612),
        glassDockTop = Color(0xD129221C),
        glassDockBottom = Color(0xEB181310),
        glassSpecularTop = Color(0x2EFFF5E6),
        glassSpecularMid = Color(0x0DFFF5E6),
        glassSpecularBottom = Color(0x66000000),
        glassInnerSheen = Color(0x12FFF3DF),
        neuBase = Color(0xFF1E1915),
        neuConvexTop = Color(0xFF28211C),
        neuConvexBottom = Color(0xFF171310),
        neuLightShadow = Color(0x4A473B32),
        neuDarkShadow = Color(0xDF060403),
        neuWellFill = Color(0xFF14100D),
        neuWellInnerDark = Color(0xC2050302),
        neuWellInnerLight = Color(0x22FFF1DC),
        accentPrimary = Color(0xFFC49A5E),
        accentBright = Color(0xFFD9B67E),
        accentContainer = Color(0xFF332717),
        onAccent = Color(0xFF140E06),
        secondary = Color(0xFF8EA89B),
        tertiary = Color(0xFFC98B63),
        danger = Color(0xFFC96B5E),
        textPrimary = Color(0xFFF5F0E8),
        textSecondary = Color(0xFFA89E92),
        textMuted = Color(0xFF736A60),
        overheadGlow = Color(0x0EFFF0D8),
        ambientWarmth = Color(0x10C49A5E)
    ),
    AcasAppThemePalette(
        id = "nordic_slate",
        displayName = "Nordic Slate",
        subtitle = "Mineral fjord stone & mist",
        isDark = true,
        bgTop = Color(0xFF14181D),
        bgMid = Color(0xFF101317),
        bgDeep = Color(0xFF0A0C0F),
        surface = Color(0xFF161A20),
        surfaceContainer = Color(0xFF1C2128),
        surfaceHigh = Color(0xFF242A33),
        surfaceHighest = Color(0xFF2D3540),
        outline = Color(0xFF313A45),
        outlineSubtle = Color(0xFF222830),
        glassFillTop = Color(0xB8242B34),
        glassFillBottom = Color(0xD4161B21),
        glassDockTop = Color(0xD1222831),
        glassDockBottom = Color(0xE814181E),
        glassSpecularTop = Color(0x2EF0F6FC),
        glassSpecularMid = Color(0x0DF0F6FC),
        glassSpecularBottom = Color(0x5E000000),
        glassInnerSheen = Color(0x12E8F1FA),
        neuBase = Color(0xFF181D23),
        neuConvexTop = Color(0xFF212830),
        neuConvexBottom = Color(0xFF13171C),
        neuLightShadow = Color(0x47394452),
        neuDarkShadow = Color(0xDB040608),
        neuWellFill = Color(0xFF11151A),
        neuWellInnerDark = Color(0xBD030507),
        neuWellInnerLight = Color(0x22E8F1FA),
        accentPrimary = Color(0xFF6E94B2),
        accentBright = Color(0xFF93B6D1),
        accentContainer = Color(0xFF1B2B38),
        onAccent = Color(0xFF091118),
        secondary = Color(0xFF7CB89D),
        tertiary = Color(0xFFC9A86A),
        danger = Color(0xFFC86D66),
        textPrimary = Color(0xFFEEF2F5),
        textSecondary = Color(0xFF98A3AE),
        textMuted = Color(0xFF646E78),
        overheadGlow = Color(0x0EEBF4FC),
        ambientWarmth = Color(0x0A93B6D1)
    ),
    AcasAppThemePalette(
        id = "midnight_forest",
        displayName = "Midnight Forest",
        subtitle = "Deep pine velvet & moss",
        isDark = true,
        bgTop = Color(0xFF111714),
        bgMid = Color(0xFF0D120F),
        bgDeep = Color(0xFF080C0A),
        surface = Color(0xFF131A16),
        surfaceContainer = Color(0xFF18211C),
        surfaceHigh = Color(0xFF202B25),
        surfaceHighest = Color(0xFF29362E),
        outline = Color(0xFF2D3C33),
        outlineSubtle = Color(0xFF1E2922),
        glassFillTop = Color(0xB81E2B24),
        glassFillBottom = Color(0xD4121B16),
        glassDockTop = Color(0xD11C2821),
        glassDockBottom = Color(0xEB101813),
        glassSpecularTop = Color(0x2EEAF5EE),
        glassSpecularMid = Color(0x0DEAF5EE),
        glassSpecularBottom = Color(0x66000000),
        glassInnerSheen = Color(0x10E6F2EA),
        neuBase = Color(0xFF141C17),
        neuConvexTop = Color(0xFF1D2821),
        neuConvexBottom = Color(0xFF101612),
        neuLightShadow = Color(0x47304237),
        neuDarkShadow = Color(0xDE030604),
        neuWellFill = Color(0xFF0E1410),
        neuWellInnerDark = Color(0xBF020403),
        neuWellInnerLight = Color(0x20E6F2EA),
        accentPrimary = Color(0xFF5FA37D),
        accentBright = Color(0xFF84C4A0),
        accentContainer = Color(0xFF1A3426),
        onAccent = Color(0xFF07130C),
        secondary = Color(0xFFC4A76E),
        tertiary = Color(0xFF8AA8BC),
        danger = Color(0xFFC86D66),
        textPrimary = Color(0xFFEDF2EE),
        textSecondary = Color(0xFF93A398),
        textMuted = Color(0xFF606E65),
        overheadGlow = Color(0x0CEAF5EE),
        ambientWarmth = Color(0x0C5FA37D)
    ),
    AcasAppThemePalette(
        id = "crimson_velvet",
        displayName = "Burgundy Stone",
        subtitle = "Charcoal plum & clay rose",
        isDark = true,
        bgTop = Color(0xFF181315),
        bgMid = Color(0xFF120E10),
        bgDeep = Color(0xFF0B080A),
        surface = Color(0xFF1A1417),
        surfaceContainer = Color(0xFF211A1D),
        surfaceHigh = Color(0xFF2A2125),
        surfaceHighest = Color(0xFF342A2F),
        outline = Color(0xFF3B2F34),
        outlineSubtle = Color(0xFF261E22),
        glassFillTop = Color(0xB82B2125),
        glassFillBottom = Color(0xD61A1417),
        glassDockTop = Color(0xD1281F23),
        glassDockBottom = Color(0xEB161114),
        glassSpecularTop = Color(0x2EFFF0F3),
        glassSpecularMid = Color(0x0DFFF0F3),
        glassSpecularBottom = Color(0x66000000),
        glassInnerSheen = Color(0x10FFF0F3),
        neuBase = Color(0xFF1C1619),
        neuConvexTop = Color(0xFF261E22),
        neuConvexBottom = Color(0xFF161113),
        neuLightShadow = Color(0x4745363D),
        neuDarkShadow = Color(0xDE060405),
        neuWellFill = Color(0xFF130F11),
        neuWellInnerDark = Color(0xC2050304),
        neuWellInnerLight = Color(0x20FFF0F3),
        accentPrimary = Color(0xFFB86B77),
        accentBright = Color(0xFFD48E99),
        accentContainer = Color(0xFF361C21),
        onAccent = Color(0xFF17080B),
        secondary = Color(0xFFC9A86A),
        tertiary = Color(0xFF8AA8BC),
        danger = Color(0xFFD4726A),
        textPrimary = Color(0xFFF4EFF0),
        textSecondary = Color(0xFFA6989C),
        textMuted = Color(0xFF706468),
        overheadGlow = Color(0x0DFFF0F3),
        ambientWarmth = Color(0x0EB86B77)
    ),
    AcasAppThemePalette(
        id = "alabaster_daylight",
        displayName = "Alabaster Light",
        subtitle = "Warm linen glass & soft stone",
        isDark = false,
        bgTop = Color(0xFFF2EFE9),
        bgMid = Color(0xFFEAE6DE),
        bgDeep = Color(0xFFE1DCD2),
        surface = Color(0xFFF5F2EC),
        surfaceContainer = Color(0xFFEDE9E1),
        surfaceHigh = Color(0xFFE4DFD5),
        surfaceHighest = Color(0xFFDAD4C8),
        outline = Color(0xFFC9C2B6),
        outlineSubtle = Color(0xFFDCD6CB),
        glassFillTop = Color(0xCCFAF8F4),
        glassFillBottom = Color(0xBFEDE8DF),
        glassDockTop = Color(0xDCF8F6F1),
        glassDockBottom = Color(0xD4EAE4DA),
        glassSpecularTop = Color(0xE6FFFFFF),
        glassSpecularMid = Color(0x55FFFFFF),
        glassSpecularBottom = Color(0x26000000),
        glassInnerSheen = Color(0x59FFFFFF),
        neuBase = Color(0xFFECE8E0),
        neuConvexTop = Color(0xFFF7F4EE),
        neuConvexBottom = Color(0xFFE3DDD3),
        neuLightShadow = Color(0xD9FFFFFF),
        neuDarkShadow = Color(0x3D6E6658),
        neuWellFill = Color(0xFFE1DCD2),
        neuWellInnerDark = Color(0x36665F52),
        neuWellInnerLight = Color(0xCCFFFFFF),
        accentPrimary = Color(0xFF3E7B61),
        accentBright = Color(0xFF2F6950),
        accentContainer = Color(0xFFD4E6DC),
        onAccent = Color(0xFFF8FBF9),
        secondary = Color(0xFF4A6B82),
        tertiary = Color(0xFF9A7638),
        danger = Color(0xFFB34E47),
        textPrimary = Color(0xFF1F1E1C),
        textSecondary = Color(0xFF5A5751),
        textMuted = Color(0xFF868279),
        overheadGlow = Color(0x66FFFFFF),
        ambientWarmth = Color(0x14C49A5E)
    )
)

fun appThemeById(id: String): AcasAppThemePalette =
    AcasAppThemes.firstOrNull { it.id == id } ?: AcasAppThemes.first()

// =========================================================================
// Board Surface Themes (Natural Wood, Stone, Slate & Tournament Finishes)
// =========================================================================
enum class BoardSurfaceStyle { FLAT, WOOD_GRAIN, GLASS_BEVEL, NEWSPRINT }

data class BoardThemeColors(
    val id: String,
    val displayName: String,
    val category: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val highlightFrom: Color,
    val highlightTo: Color,
    val coordLight: Color,
    val coordDark: Color,
    val surfaceStyle: BoardSurfaceStyle = BoardSurfaceStyle.FLAT
)

val AcasBoardThemes = listOf(
    BoardThemeColors(
        id = "chesscom_green",
        displayName = "Chess.com Green",
        category = "Classic",
        lightSquare = Color(0xFFEEEED2),
        darkSquare = Color(0xFF769656),
        highlightFrom = Color(0x8AF6F669),
        highlightTo = Color(0x9EBACA2B),
        coordLight = Color(0xFF769656),
        coordDark = Color(0xFFEEEED2)
    ),
    BoardThemeColors(
        id = "walnut_classic",
        displayName = "Walnut Wood",
        category = "Wood",
        lightSquare = Color(0xFFF0D9B5),
        darkSquare = Color(0xFFB58863),
        highlightFrom = Color(0x78E6C86E),
        highlightTo = Color(0x94C9A84C),
        coordLight = Color(0xFF946B49),
        coordDark = Color(0xFFF0D9B5),
        surfaceStyle = BoardSurfaceStyle.WOOD_GRAIN
    ),
    BoardThemeColors(
        id = "tournament_green",
        displayName = "Tournament",
        category = "Classic",
        lightSquare = Color(0xFFEAE8D1),
        darkSquare = Color(0xFF316548),
        highlightFrom = Color(0x78D8C96A),
        highlightTo = Color(0x96B5A448),
        coordLight = Color(0xFF316548),
        coordDark = Color(0xFFEAE8D1)
    ),
    BoardThemeColors(
        id = "icy_sea",
        displayName = "Icy Sea",
        category = "Modern",
        lightSquare = Color(0xFFEAEFF2),
        darkSquare = Color(0xFF718FA5),
        highlightFrom = Color(0x708DC6E6),
        highlightTo = Color(0x945FA3C9),
        coordLight = Color(0xFF5D7B91),
        coordDark = Color(0xFFEAEFF2)
    ),
    BoardThemeColors(
        id = "glass_board",
        displayName = "Glass",
        category = "Modern",
        lightSquare = Color(0xFF64707D),
        darkSquare = Color(0xFF2D353F),
        highlightFrom = Color(0x6B8CB4D2),
        highlightTo = Color(0x906D9AC0),
        coordLight = Color(0xFF252D36),
        coordDark = Color(0xFFB5C2CE),
        surfaceStyle = BoardSurfaceStyle.GLASS_BEVEL
    ),
    BoardThemeColors(
        id = "dark_wood",
        displayName = "Dark Wood",
        category = "Wood",
        lightSquare = Color(0xFFC8A67D),
        darkSquare = Color(0xFF6A472C),
        highlightFrom = Color(0x75DFBE6B),
        highlightTo = Color(0x94B89443),
        coordLight = Color(0xFF5C3C24),
        coordDark = Color(0xFFDDC09C),
        surfaceStyle = BoardSurfaceStyle.WOOD_GRAIN
    ),
    BoardThemeColors(
        id = "newspaper_print",
        displayName = "Newspaper",
        category = "Editorial",
        lightSquare = Color(0xFFECEAE4),
        darkSquare = Color(0xFF9E9C96),
        highlightFrom = Color(0x70B5B09B),
        highlightTo = Color(0x8E8A8570),
        coordLight = Color(0xFF6E6C66),
        coordDark = Color(0xFFF2F0EA),
        surfaceStyle = BoardSurfaceStyle.NEWSPRINT
    ),
    BoardThemeColors(
        id = "brown_classic",
        displayName = "Classic Brown",
        category = "Wood",
        lightSquare = Color(0xFFEDD6B0),
        darkSquare = Color(0xFF946F51),
        highlightFrom = Color(0x78E2C66E),
        highlightTo = Color(0x94C4A44C),
        coordLight = Color(0xFF805D42),
        coordDark = Color(0xFFEDD6B0),
        surfaceStyle = BoardSurfaceStyle.WOOD_GRAIN
    ),
    BoardThemeColors(
        id = "blue_ocean",
        displayName = "Blue Ocean",
        category = "Modern",
        lightSquare = Color(0xFFE4ECF2),
        darkSquare = Color(0xFF4B7399),
        highlightFrom = Color(0x757BB3D9),
        highlightTo = Color(0x96508FC0),
        coordLight = Color(0xFF4B7399),
        coordDark = Color(0xFFE4ECF2)
    ),
    BoardThemeColors(
        id = "purple_velvet",
        displayName = "Purple Velvet",
        category = "Modern",
        lightSquare = Color(0xFFEAE4F2),
        darkSquare = Color(0xFF846B9C),
        highlightFrom = Color(0x75B89CD4),
        highlightTo = Color(0x969572B8),
        coordLight = Color(0xFF705887),
        coordDark = Color(0xFFEAE4F2)
    ),
    BoardThemeColors(
        id = "obsidian_emerald",
        displayName = "Basalt & Sage",
        category = "Studio",
        lightSquare = Color(0xFF474947),
        darkSquare = Color(0xFF2B2E2C),
        highlightFrom = Color(0x665A9A7E),
        highlightTo = Color(0x8C7CB89D),
        coordLight = Color(0xFF252826),
        coordDark = Color(0xFF9E9D98)
    ),
    BoardThemeColors(
        id = "marble_onyx",
        displayName = "Marble & Onyx",
        category = "Studio",
        lightSquare = Color(0xFFDCDAD5),
        darkSquare = Color(0xFF43454A),
        highlightFrom = Color(0x668EA8BC),
        highlightTo = Color(0x886B8BA3),
        coordLight = Color(0xFF3E4045),
        coordDark = Color(0xFFDCDAD5),
        surfaceStyle = BoardSurfaceStyle.GLASS_BEVEL
    )
)

// =========================================================================
// Arrow Palettes, Vector Styles, Piece Finishes & Motion Speed Presets
// =========================================================================
data class ArrowStylePalette(
    val id: String,
    val displayName: String,
    val pv1: Color,
    val pv2: Color,
    val pv3: Color,
    val maiaPrediction: Color,
    val premove: Color,
    val threat: Color
)

val AcasArrowPalettes = listOf(
    ArrowStylePalette(
        id = "acas_classic",
        displayName = "A.C.A.S Official",
        pv1 = Color(0xF000C875),
        pv2 = Color(0xE029B6F6),
        pv3 = Color(0xC8F59E0B),
        maiaPrediction = Color(0xDEFB923C),
        premove = Color(0xEBD946EF),
        threat = Color(0xE8EF4444)
    ),
    ArrowStylePalette(
        id = "chesscom_vivid",
        displayName = "Chess.com Pro",
        pv1 = Color(0xF0FFA800),
        pv2 = Color(0xE056B870),
        pv3 = Color(0xCC4BA3E3),
        maiaPrediction = Color(0xDEEF6C57),
        premove = Color(0xEBFF4081),
        threat = Color(0xE8E53935)
    ),
    ArrowStylePalette(
        id = "lichess_traditional",
        displayName = "Lichess Stockfish",
        pv1 = Color(0xF015781B),
        pv2 = Color(0xE0003088),
        pv3 = Color(0xCCE68F00),
        maiaPrediction = Color(0xDE882020),
        premove = Color(0xEB9C27B0),
        threat = Color(0xE8D32F2F)
    ),
    ArrowStylePalette(
        id = "emerald_tactical",
        displayName = "Natural Sage",
        pv1 = Color(0xEB3BB273),
        pv2 = Color(0xD964A6D8),
        pv3 = Color(0xBFA882DD),
        maiaPrediction = Color(0xDBE8A849),
        premove = Color(0xE6C06CF0),
        threat = Color(0xE6DC5B54)
    ),
    ArrowStylePalette(
        id = "high_contrast",
        displayName = "Ivory & Gold",
        pv1 = Color(0xF2F5F0E6),
        pv2 = Color(0xE0E5B95C),
        pv3 = Color(0xCC7FB8E0),
        maiaPrediction = Color(0xDE58C99A),
        premove = Color(0xEBF472B6),
        threat = Color(0xEBFF5252)
    )
)

enum class ArrowShapeStyle(val id: String, val displayName: String) {
    ACAS_GRADIENT("acas_gradient", "A.C.A.S Gradient"),
    ACAS_FLAT("acas_flat", "A.C.A.S Bold"),
    COLORED_SQUARES("colored_squares", "Colored Squares"),
    MINIMAL_OUTLINE("minimal_outline", "Minimal Hollow");

    companion object {
        fun fromId(id: String): ArrowShapeStyle = when (id) {
            "acas_gradient", "sleek_tapered", "tactical_glow" -> ACAS_GRADIENT
            "acas_flat", "classic_bold" -> ACAS_FLAT
            "colored_squares" -> COLORED_SQUARES
            "minimal_outline" -> MINIMAL_OUTLINE
            else -> ACAS_GRADIENT
        }
    }
}

enum class PieceVisualStyle(
    val id: String,
    val displayName: String,
    val subtitle: String
) {
    NEO("neo", "Neo", "Chess.com modern sleek"),
    CLASSIC("classic", "Classic", "Tournament Staunton"),
    WOOD("wood", "Wood", "Carved maple & walnut"),
    GLASS("glass", "Glass", "Frosted crystal sheen"),
    ALPHA("alpha", "Alpha", "Sharp graphic silhouette"),
    METAL("metal", "Metal", "Brushed silver & gunmetal"),
    GOTHIC("gothic", "Gothic", "Royal dark & warm gold"),
    ICY_SEA("icy_sea", "Icy Sea", "Glacial frost & deep navy");

    companion object {
        fun fromId(id: String): PieceVisualStyle = when (id) {
            "neo", "classic_staunton" -> NEO
            "classic" -> CLASSIC
            "wood", "royal_gold" -> WOOD
            "glass" -> GLASS
            "alpha", "modern_mono" -> ALPHA
            "metal", "tournament_contrast" -> METAL
            "gothic" -> GOTHIC
            "icy_sea" -> ICY_SEA
            else -> NEO
        }
    }
}

enum class MotionSpeedPreset(val id: String, val displayName: String, val pieceStiffness: Float, val arrowDurationMs: Int) {
    INSTANT("instant", "Instant", 5000f, 0),
    SNAPPY("snappy", "Snappy", 680f, 150),
    SMOOTH("smooth", "Smooth", 380f, 240),
    FLUID("fluid", "Fluid", 220f, 340);

    companion object {
        fun fromId(id: String): MotionSpeedPreset = entries.firstOrNull { it.id == id } ?: SMOOTH
    }
}
