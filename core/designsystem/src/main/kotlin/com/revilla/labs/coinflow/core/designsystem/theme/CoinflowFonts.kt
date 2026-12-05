package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.revilla.labs.coinflow.core.designsystem.R

private val GoogleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val SpaceGrotesk = GoogleFont("Space Grotesk")
private val Inter = GoogleFont("Inter")

internal val DisplayFontFamily = FontFamily(
    Font(googleFont = SpaceGrotesk, fontProvider = GoogleFontsProvider, weight = FontWeight.Medium),
    Font(googleFont = SpaceGrotesk, fontProvider = GoogleFontsProvider, weight = FontWeight.SemiBold),
)

internal val BodyFontFamily = FontFamily(
    Font(googleFont = Inter, fontProvider = GoogleFontsProvider, weight = FontWeight.Normal),
    Font(googleFont = Inter, fontProvider = GoogleFontsProvider, weight = FontWeight.Medium),
    Font(googleFont = Inter, fontProvider = GoogleFontsProvider, weight = FontWeight.SemiBold),
    Font(googleFont = Inter, fontProvider = GoogleFontsProvider, weight = FontWeight.Bold),
)
