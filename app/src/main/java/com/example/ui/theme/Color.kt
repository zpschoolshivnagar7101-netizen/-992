package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Eye-friendly warm sunlit cream background (#FFFDF5 / #FEF9E7) & deep navy text (#1D3557)
val SunlitBackground = Color(0xFFFFFDF5)
val SunlitSurface = Color(0xFFFFFFFF)
val SunlitSurfaceVariant = Color(0xFFFEF9E7)
val WarmOutline = Color(0xFFECDDB8)
val InkDark = Color(0xFF1D3557)
val InkMuted = Color(0xFF526680)

// Color-Coded Module Themes requested by user:
// 1. स्वर व बाराखडी: तेजस्वी केशरी आणि पिवळा (#FF9F1C / #FFBF69)
val SaffronPrimary = Color(0xFFFF9F1C)
val SaffronDark = Color(0xFFE07F00)
val SaffronLight = Color(0xFFFFBF69)
val SaffronContainer = Color(0xFFFFF0D1)
val OnSaffronContainer = Color(0xFF5A3100)

// 2. शब्द भांडार: फिरोजी आणि आकाशी निळा (#2EC4B6 / #3A86FF)
val TealSecondary = Color(0xFF2EC4B6)
val TealLight = Color(0xFF7DE2D8)
val TealContainer = Color(0xFFD6F7F3)
val OnTealContainer = Color(0xFF06443E)
val SkyWordAccent = Color(0xFF3A86FF)

// 3. वाक्य वाचन: पोपटी हिरवा (#8AC926 / #52B788)
val ParrotGreen = Color(0xFF52B788)
val LimeSentenceAccent = Color(0xFF8AC926)
val SentenceContainer = Color(0xFFE9F8D4)

// 4. उतारा वाचन: जांभळा आणि गुलाबी (#8338EC / #FF006E)
val IndigoTertiary = Color(0xFF8338EC)
val IndigoLight = Color(0xFFB589F5)
val IndigoContainer = Color(0xFFEDE1FC)
val OnIndigoContainer = Color(0xFF2F0D61)
val StoryPinkAccent = Color(0xFFFF006E)

// 5. खेळ आणि सराव: लाल आणि सोनेरी (#FF595E / #FFCA3A)
val GameRedAccent = Color(0xFFFF595E)
val StarGold = Color(0xFFFFCA3A)
val StarGoldSoft = Color(0xFFFFF6D6)

// Harmonious Module & Matra Highlight Accents
val AccentOrange = SaffronPrimary
val AccentCoral = GameRedAccent
val AccentTeal = TealSecondary
val AccentSky = SkyWordAccent
val AccentPurple = IndigoTertiary
val AccentIndigo = ParrotGreen
val AccentGreen = Color(0xFF2E9E5B)
val AccentAmber = Color(0xFFFFA800)
val AccentPink = StoryPinkAccent
val AccentEmerald = ParrotGreen
val AccentRose = StoryPinkAccent
val AccentViolet = IndigoTertiary
val AccentCyan = TealSecondary
val AccentLime = LimeSentenceAccent
val AccentBlue = SkyWordAccent

// Soft Module Card Backgrounds
val ModuleBgSwar = Color(0xFFFFF1D6)
val ModuleBgWords = Color(0xFFDDF7F6)
val ModuleBgSentences = Color(0xFFEAF7D8)
val ModuleBgPassages = Color(0xFFF3E6FF)
val ModuleBgGames = Color(0xFFFFE5E6)

// Karaoke word highlight
val KaraokeHighlightBg = Color(0xFFFFCA3A)
val KaraokeHighlightText = Color(0xFF1D3557)

// Success / Error feedback
val SuccessGreen = Color(0xFF2B9348)
val SuccessGreenBg = Color(0xFFE2F7E6)
val ErrorCoral = Color(0xFFD9383E)
val ErrorCoralBg = Color(0xFFFFE5E6)

// Dark Theme variants
val DarkBackground = Color(0xFF161E2B)
val DarkSurface = Color(0xFF202B3D)
val DarkSurfaceVariant = Color(0xFF2A384F)
val DarkOutline = Color(0xFF435570)
val DarkInk = Color(0xFFF7F4EA)
val DarkInkMuted = Color(0xFFB7C4D6)
val DarkSaffronContainer = Color(0xFF5C3500)
val DarkTealContainer = Color(0xFF0A4A44)
val DarkIndigoContainer = Color(0xFF39186A)

fun matraColorByName(name: String): Color = when (name) {
    "orange" -> SaffronPrimary
    "coral" -> GameRedAccent
    "teal" -> TealSecondary
    "sky" -> SkyWordAccent
    "purple" -> IndigoTertiary
    "indigo" -> Color(0xFF5E60CE)
    "green" -> ParrotGreen
    "amber" -> AccentAmber
    "pink" -> StoryPinkAccent
    "emerald" -> ParrotGreen
    "rose" -> StoryPinkAccent
    "violet" -> IndigoTertiary
    "cyan" -> TealSecondary
    "lime" -> LimeSentenceAccent
    "blue" -> SkyWordAccent
    else -> SaffronPrimary
}
