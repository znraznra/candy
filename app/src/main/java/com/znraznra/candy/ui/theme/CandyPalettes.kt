package com.znraznra.candy.ui.theme

import androidx.compose.ui.graphics.Color

enum class ParlorThemeId(val displayName: String, val subtitle: String) {
    PASTEL_MACARON("Pastel Macaron Dream", "Lavender skies, mint hills & frosted sugar"),
    STRAWBERRY_PARLOR("Strawberry Parlor", "Berry cream, warm waffle & cherry glaze"),
    MIDNIGHT_NEON("Midnight Neon Arcade", "Twilight plum, electric cyan & starlight"),
    HIGH_CONTRAST_CITRUS("High-Contrast Citrus Shop", "Crisp lemon cream, tangerine & slate")
}

data class CandyParlorPalette(
    val id: ParlorThemeId,
    val isDark: Boolean,
    val skyTop: Color,
    val skyBottom: Color,
    val hillBack: Color,
    val hillMid: Color,
    val hillFront: Color,
    val frostingTrim: Color,
    val caneStripeA: Color,
    val caneStripeB: Color,
    val boardFrameOuter: Color,
    val boardFrameInner: Color,
    val tileDark: Color,
    val tileLight: Color,
    val hudPanelBg: Color,
    val hudPanelStripe: Color,
    val hudPanelBorder: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val goldAccent: Color,
    val titleTopColor: Color,
    val titleBottomColor: Color,
    val titleStrokeOuter: Color,
    val onSurfaceText: Color,
    val cardSurface: Color
)

object CandyPalettes {
    val PastelMacaron = CandyParlorPalette(
        id = ParlorThemeId.PASTEL_MACARON,
        isDark = false,
        skyTop = Color(0xFFCDE9FF),
        skyBottom = Color(0xFFFAD8FF),
        hillBack = Color(0xFFD5A6FF),
        hillMid = Color(0xFFB388EB),
        hillFront = Color(0xFF9DF0C5),
        frostingTrim = Color(0xFFFFFAFD),
        caneStripeA = Color(0xFFFF6E9C),
        caneStripeB = Color(0xFFFFFFFF),
        boardFrameOuter = Color(0xFFE69AE8),
        boardFrameInner = Color(0xFF474E7E),
        tileDark = Color(0xFF2B3156),
        tileLight = Color(0xFF353D69),
        hudPanelBg = Color(0xFFFFEFF7),
        hudPanelStripe = Color(0xFFFFD6EA),
        hudPanelBorder = Color(0xFFF48FB1),
        primaryAccent = Color(0xFFEC407A),
        secondaryAccent = Color(0xFF7E57C2),
        goldAccent = Color(0xFFFFD54F),
        titleTopColor = Color(0xFFFFF176),
        titleBottomColor = Color(0xFFFF80AB),
        titleStrokeOuter = Color(0xFF6A1B9A),
        onSurfaceText = Color(0xFF3C1E4E),
        cardSurface = Color(0xFFFFF8FC)
    )

    val StrawberryParlor = CandyParlorPalette(
        id = ParlorThemeId.STRAWBERRY_PARLOR,
        isDark = false,
        skyTop = Color(0xFFFFD6E5),
        skyBottom = Color(0xFFFFF3E0),
        hillBack = Color(0xFFFF9EBB),
        hillMid = Color(0xFFF06292),
        hillFront = Color(0xFFFFCC80),
        frostingTrim = Color(0xFFFFFBF7),
        caneStripeA = Color(0xFFE53935),
        caneStripeB = Color(0xFFFFF8E1),
        boardFrameOuter = Color(0xFF8D4E2A),
        boardFrameInner = Color(0xFF5D341C),
        tileDark = Color(0xFF472512),
        tileLight = Color(0xFF59311A),
        hudPanelBg = Color(0xFFFFF3F7),
        hudPanelStripe = Color(0xFFFFC1D6),
        hudPanelBorder = Color(0xFFD81B60),
        primaryAccent = Color(0xFFD81B60),
        secondaryAccent = Color(0xFF8D4E2A),
        goldAccent = Color(0xFFFFCA28),
        titleTopColor = Color(0xFFFFEB3B),
        titleBottomColor = Color(0xFFFF4081),
        titleStrokeOuter = Color(0xFF5D1030),
        onSurfaceText = Color(0xFF4A182B),
        cardSurface = Color(0xFFFFF9FA)
    )

    val MidnightNeon = CandyParlorPalette(
        id = ParlorThemeId.MIDNIGHT_NEON,
        isDark = true,
        skyTop = Color(0xFF0E1028),
        skyBottom = Color(0xFF261447),
        hillBack = Color(0xFF311B69),
        hillMid = Color(0xFF1F2B6C),
        hillFront = Color(0xFF0D4E6B),
        frostingTrim = Color(0xFF80DEEA),
        caneStripeA = Color(0xFFFF2A85),
        caneStripeB = Color(0xFF00E5FF),
        boardFrameOuter = Color(0xFF3E1F7A),
        boardFrameInner = Color(0xFF171A38),
        tileDark = Color(0xFF10132C),
        tileLight = Color(0xFF1A1F42),
        hudPanelBg = Color(0xFF1F234B),
        hudPanelStripe = Color(0xFF2B2F63),
        hudPanelBorder = Color(0xFF00E5FF),
        primaryAccent = Color(0xFFFF2A85),
        secondaryAccent = Color(0xFF00E5FF),
        goldAccent = Color(0xFFFFEA00),
        titleTopColor = Color(0xFF00E5FF),
        titleBottomColor = Color(0xFFFF2A85),
        titleStrokeOuter = Color(0xFF08091A),
        onSurfaceText = Color(0xFFF3F6FF),
        cardSurface = Color(0xFF1C2042)
    )

    val HighContrastCitrus = CandyParlorPalette(
        id = ParlorThemeId.HIGH_CONTRAST_CITRUS,
        isDark = false,
        skyTop = Color(0xFFFFF8C9),
        skyBottom = Color(0xFFFFE0B2),
        hillBack = Color(0xFFFFB74D),
        hillMid = Color(0xFFFF9800),
        hillFront = Color(0xFF69F0AE),
        frostingTrim = Color(0xFFFFFFFF),
        caneStripeA = Color(0xFFFF6D00),
        caneStripeB = Color(0xFFFFFFFF),
        boardFrameOuter = Color(0xFF263238),
        boardFrameInner = Color(0xFF1A2226),
        tileDark = Color(0xFF11171A),
        tileLight = Color(0xFF1D272C),
        hudPanelBg = Color(0xFFFFFFFF),
        hudPanelStripe = Color(0xFFFFECB3),
        hudPanelBorder = Color(0xFFE65100),
        primaryAccent = Color(0xFFE65100),
        secondaryAccent = Color(0xFF00897B),
        goldAccent = Color(0xFFFFD600),
        titleTopColor = Color(0xFFFFEE58),
        titleBottomColor = Color(0xFFFF6D00),
        titleStrokeOuter = Color(0xFF1B1B1B),
        onSurfaceText = Color(0xFF1B1B1B),
        cardSurface = Color(0xFFFFFFFF)
    )

    fun byId(id: ParlorThemeId): CandyParlorPalette = when (id) {
        ParlorThemeId.PASTEL_MACARON -> PastelMacaron
        ParlorThemeId.STRAWBERRY_PARLOR -> StrawberryParlor
        ParlorThemeId.MIDNIGHT_NEON -> MidnightNeon
        ParlorThemeId.HIGH_CONTRAST_CITRUS -> HighContrastCitrus
    }
}
