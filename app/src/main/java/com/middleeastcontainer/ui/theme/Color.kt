package com.middleeastcontainer.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * "Steel & Signal" — drawn from the working container yard.
 *
 * Grounds are painted-steel blues rather than neutral grey or pure black: a
 * container in shade, not a UI chrome default. The accent is signal amber, the
 * colour of hi-vis and yard markings, chosen because it stays legible in direct
 * sunlight where inspectors actually work.
 */

// Steel — grounds and surfaces
val SteelDeep    = Color(0xFF0E151B)   // deepest ground
val SteelBase    = Color(0xFF15202A)   // app surface
val SteelRaised  = Color(0xFF1D2B37)   // cards, raised panels
val SteelHair    = Color(0xFF2B3D4C)   // hairlines, dividers

// Signal — the single accent
val SignalAmber  = Color(0xFFF2A33C)
val SignalDeep   = Color(0xFFC97F24)

// Status
val VerifiedGreen = Color(0xFF3FB27F)  // valid code, uploaded
val AlertRed      = Color(0xFFE5533D)  // rejected, failed

// Type on steel
val Mist       = Color(0xFFE7EEF4)     // primary
val MistMuted  = Color(0xFF8DA2B5)     // secondary

// Daylight scheme — for bright yards and desk review
val PaperCool    = Color(0xFFF3F6F9)
val PaperSurface = Color(0xFFFFFFFF)
val PaperHair    = Color(0xFFDCE4EC)
val Ink          = Color(0xFF0E151B)
val InkMuted     = Color(0xFF5A6B7B)
