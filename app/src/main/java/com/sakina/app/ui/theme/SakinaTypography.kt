package com.sakina.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.sakina.app.R

@Suppress("unused")
object SakinaTypography {
    private val provider = GoogleFont.Provider(
        providerAuthority = "com.google.android.gms.fonts",
        providerPackage = "com.google.android.gms",
        certificates = R.array.com_google_android_gms_fonts_certs
    )

    private val manrope = FontFamily(Font(GoogleFont("Manrope"), provider))
    private val lora = FontFamily(Font(GoogleFont("Lora"), provider))

    val displayLarge = TextStyle(
        fontFamily = lora,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold
    )

    val titleLarge = TextStyle(
        fontFamily = lora,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold
    )

    val titleMedium = TextStyle(
        fontFamily = manrope,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold
    )

    val bodyLarge = TextStyle(
        fontFamily = manrope,
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal
    )

    val bodyMedium = TextStyle(
        fontFamily = manrope,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal
    )

    val labelLarge = TextStyle(
        fontFamily = manrope,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold
    )

    val labelSmall = TextStyle(
        fontFamily = manrope,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}
