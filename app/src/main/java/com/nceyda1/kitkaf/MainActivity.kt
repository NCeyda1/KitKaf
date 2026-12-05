package com.nceyda1.kitkaf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.nceyda1.kitkaf.navigation.KitKafNavHost
import com.nceyda1.kitkaf.ui.theme.KitKafTheme

// uygulamanın tek activitysi burası ekranların hepsi KitKafNavHost içinde açılıyor
// giriş ekranının kodu ui/screens/MainScreen.kt de
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // uygulama ekranın en üstüne ve en altına kadar uzansın diye
        enableEdgeToEdge()
        // alttaki geri tuşlarının arkasına android kendi beyazımsı rengini koymasın diye kapattım
        // o kısmın koyu rengini AnasayfaActivityScreen de kendim veriyorum
        window.isNavigationBarContrastEnforced = false
        // setContent içine ne yazarsam ekranda o görünüyor
        setContent {
            // uygulamanın renkleri ve yazı tipleri ui/theme klasöründe
            KitKafTheme {
                // ekran değişirken arkada beyaz bir an görünüyordu arkaya temanın rengini koyunca düzeldi
                Surface(color = MaterialTheme.colorScheme.background) {
                    KitKafNavHost()
                }
            }
        }
    }
}
