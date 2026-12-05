package com.nceyda1.kitkaf.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nceyda1.kitkaf.data.HesapDeposu
import com.nceyda1.kitkaf.ui.screens.AnasayfaActivityScreen
import com.nceyda1.kitkaf.ui.screens.KayitScreen
import com.nceyda1.kitkaf.ui.screens.MainScreen

// ekranlar arası geçişler burada giriş kayıt ve anasayfa
// her composable bloğu bir ekran

// ekranların adresleri navigate ederken bu isimleri kullanıyorum
const val ROUTE_MAIN = "main"         // giriş ekranı
const val ROUTE_KAYIT = "kayit"       // kayıt ekranı
const val ROUTE_ANASAYFA = "anasayfa" // alt menülü ana kısım

@Composable
fun KitKafNavHost() {
    // navController hangi ekrandayız ve geri tuşu nereye döner onu tutuyor
    val navController = rememberNavController()

    // daha önce giriş yapıldıysa direkt anasayfadan başlıyor firebase oturumu hatırlıyor
    // remember sayesinde bu karar sadece uygulama açılırken bir kere veriliyor
    val baslangic = remember { if (HesapDeposu.girisYapildiMi()) ROUTE_ANASAYFA else ROUTE_MAIN }

    NavHost(
        navController = navController,
        startDestination = baslangic,
        // geçiş animasyonları GecisAnimasyonlari.kt de
        enterTransition = { ekranGirisAnimasyonu() },
        exitTransition = { ekranCikisAnimasyonu() },
        popEnterTransition = { geriDonusGirisAnimasyonu() },
        popExitTransition = { geriDonusCikisAnimasyonu() }
    ) {

        composable(ROUTE_MAIN) {
            MainScreen(
                onGirisBasarili = {
                    // giriş ekranını geçmişten siliyor ki geri tuşuna basınca tekrar girişe dönmesin
                    navController.navigate(ROUTE_ANASAYFA) {
                        popUpTo(ROUTE_MAIN) { inclusive = true }
                    }
                },
                onKayitOlTiklandi = {
                    navController.navigate(ROUTE_KAYIT)
                }
            )
        }

        composable(ROUTE_KAYIT) {
            KayitScreen(
                // giriş yap yazısına basınca da kayıt bitince de girişe dönüyor
                onGiriseDon = { navController.popBackStack() }
            )
        }

        composable(ROUTE_ANASAYFA) {
            AnasayfaActivityScreen(
                onCikisYapildi = {
                    // çıkış yapınca bütün ekranları silip girişe dönüyor geri tuşu anasayfaya götürmesin diye
                    navController.navigate(ROUTE_MAIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}
