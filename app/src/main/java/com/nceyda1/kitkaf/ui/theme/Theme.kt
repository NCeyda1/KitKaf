package com.nceyda1.kitkaf.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// uygulamanın teması renkler colorScheme ile veriliyor
// bütün ekranlar MaterialTheme.colorScheme.xxx diye bu renkleri okuyor

private val LightColorScheme = lightColorScheme(
    primary = Kahve,
    onPrimary = KahveUzeri,
    primaryContainer = KahveKap,
    onPrimaryContainer = KahveKapUzeri,
    secondary = AcikKahve,
    onSecondary = AcikKahveUzeri,
    secondaryContainer = AcikKahveKap,
    onSecondaryContainer = AcikKahveKapUzeri,
    background = Krem,
    onBackground = KoyuYazi,
    surface = Krem,
    onSurface = KoyuYazi,
    onSurfaceVariant = GriYazi,
    // kartlar surfaceContainerLow alt menü surfaceContainer rengini kullanıyor ikisini de beyaz yaptım
    surfaceContainerLowest = Beyaz,
    surfaceContainerLow = Beyaz,
    surfaceContainer = Beyaz,
    surfaceContainerHigh = YuzeyYuksek,
    surfaceContainerHighest = YuzeyEnYuksek,
    outline = CizgiAcik,
    outlineVariant = CizgiAcikHafif,
    error = Hata,
    onError = Beyaz
)

private val DarkColorScheme = darkColorScheme(
    primary = KahveKoyu,
    onPrimary = KahveUzeriKoyu,
    primaryContainer = KahveKapKoyu,
    onPrimaryContainer = KahveKapUzeriKoyu,
    secondary = AcikKahveKoyu,
    onSecondary = AcikKahveUzeriKoyu,
    secondaryContainer = AcikKahveKapKoyu,
    onSecondaryContainer = AcikKahveKapUzeriKoyu,
    background = ArkaPlanKoyu,
    onBackground = YaziKoyu,
    surface = ArkaPlanKoyu,
    onSurface = YaziKoyu,
    onSurfaceVariant = GriYaziKoyu,
    surfaceContainerLowest = YuzeyEnAlcakKoyu,
    surfaceContainerLow = YuzeyAlcakKoyu,
    surfaceContainer = YuzeyKoyu,
    surfaceContainerHigh = YuzeyYuksekKoyu,
    surfaceContainerHighest = YuzeyEnYuksekKoyu,
    outline = CizgiKoyu,
    outlineVariant = CizgiKoyuHafif,
    error = HataKoyu,
    onError = HataUzeriKoyu
)

@Composable
fun KitKafTheme(
    // telefon koyu moddaysa koyu renkler kullanılıyor
    darkTheme: Boolean = isSystemInDarkTheme(),
    // duvar kağıdı renklerini kapattım yoksa kahve renkleri görünmüyor
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
