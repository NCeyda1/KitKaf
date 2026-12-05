package com.nceyda1.kitkaf.ui.screens

// alt menülü ana kısım bütün sekmeler bunun içinde açılıyor

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.HesapDeposu
import com.nceyda1.kitkaf.data.SiparisDeposu
import com.nceyda1.kitkaf.data.UrunDeposu
import com.nceyda1.kitkaf.navigation.ekranCikisAnimasyonu
import com.nceyda1.kitkaf.navigation.ekranGirisAnimasyonu
import com.nceyda1.kitkaf.navigation.geriDonusCikisAnimasyonu
import com.nceyda1.kitkaf.navigation.geriDonusGirisAnimasyonu

// alt menüdeki sekmelerin adresleri
const val SEKME_ANASAYFA = "nav_home"
const val SEKME_KITAPLAR = "nav_books"
const val SEKME_KAHVE = "nav_coffee"
const val SEKME_SIPARISLERIM = "nav_siparislerim"
// profil sekmesi
const val SEKME_PROFIL = "nav_profil"

// ürün detayın adresi {urunId} yerine ürünün id si geliyor mesela urun_detay/simyaci
const val SEKME_URUN_DETAY = "urun_detay/{urunId}"
// geçmiş siparişler siparişlerim sekmesinden açılıyor
const val SEKME_SIPARIS_GECMISI = "siparis_gecmisi"

// yönetim paneli ekranları sadece admin anasayfadaki yönetim paneli kartından açılıyor
const val SEKME_ADMIN = "admin"
const val SEKME_ADMIN_URUNLER = "admin_urunler"
// {urunId} düzenlenecek ürünün id si yeni ürün için yeni yazıyor UrunDuzenleScreen.kt
const val SEKME_URUN_DUZENLE = "urun_duzenle/{urunId}"
const val SEKME_ADMIN_KULLANICILAR = "admin_kullanicilar"
const val SEKME_ADMIN_SIPARISLER = "admin_siparisler"

// alt menüdeki bir buton adresi ikonu ve yazısı
data class AltMenuSekmesi(
    val route: String,
    @DrawableRes val ikon: Int,
    @StringRes val baslik: Int
)

private val altMenuSekmeleri = listOf(
    AltMenuSekmesi(SEKME_ANASAYFA, R.drawable.ic_home, R.string.menu_anasayfa),
    AltMenuSekmesi(SEKME_KITAPLAR, R.drawable.baseline_menu_book_24, R.string.menu_kitaplar),
    AltMenuSekmesi(SEKME_KAHVE, R.drawable.ic_coffee, R.string.menu_kahve),
    // siparişlerime sepet ikonu verdim anasayfa ile karışmasın diye
    AltMenuSekmesi(SEKME_SIPARISLERIM, R.drawable.ic_sepet, R.string.menu_siparislerim),
    // profil ad soyad e-posta şifre pasifleştirme çıkış
    AltMenuSekmesi(SEKME_PROFIL, R.drawable.ic_profil, R.string.menu_profil)
)

@Composable
fun AnasayfaActivityScreen(
    // çıkış yapınca giriş ekranına dönmek için geçişi KitKafNavHost yapıyor
    onCikisYapildi: () -> Unit
) {
    // sekmeler arası geçiş için ikinci bir navController
    val sekmeNavController = rememberNavController()

    val context = LocalContext.current
    val resources = LocalResources.current

    // uygulama giriş yapılmış açıldıysa kişinin bilgileri daha yüklenmemiş oluyor
    // LaunchedEffect(Unit) ekran ilk açılınca bir kere çalışıyor
    // hesap dondurulmuş ya da silinmişse girişe geri gönderiyor
    LaunchedEffect(Unit) {
        // ürünleri dinlemeye başla kitaplar ve kahve buradan okuyor
        UrunDeposu.dinlemeyeBasla()
        // kişinin siparişlerini dinlemeye başla geçmiş siparişlerim buradan okuyor
        SiparisDeposu.dinlemeyeBasla()

        if (HesapDeposu.aktifKullanici == null) {
            HesapDeposu.bilgileriYukle { hataMetniId ->
                if (hataMetniId != null) {
                    Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                    // hesap pasifse oturum açık kalmıştı burada kapatıyorum
                    HesapDeposu.cikisYap()
                    onCikisYapildi()
                }
            }
        }
    }

    // hangi sekme açık alt menüde doğru sekme seçili görünsün diye
    // sekme değişince bu değer de değişiyor alt menü yenileniyor
    val aktifKayit by sekmeNavController.currentBackStackEntryAsState()
    val aktifSekme = aktifKayit?.destination?.route

    // alt menü çubuğu her sayfa değiştiğinde menü yeniden yüklenmesin diye sabit duruyor
    // sadece ortadaki ekran değişiyor
    Scaffold(
        bottomBar = {
            // Box içindekileri üst üste koyuyor
            Box {
                NavigationBar { //alt menüyü bağlama
                    //alt menü buton kısmı
                    altMenuSekmeleri.forEach { sekme ->
                        NavigationBarItem(
                            selected = aktifSekme == sekme.route,
                            onClick = { sekmeyeGit(sekmeNavController, sekme.route) },
                            icon = { Icon(painterResource(sekme.ikon), contentDescription = null) },
                            label = { Text(stringResource(sekme.baslik)) }
                        )
                    }
                }
                // alt menünün rengi alttaki geri tuşlarının arkasına da uzanıyor
                // o kısım ayrı dursun diye üstüne yarı saydam koyu bir şerit koydum
                // yüksekliği tam o çubuk kadar
                Spacer(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsBottomHeight(WindowInsets.navigationBars)
                )
            }
        }
    ) { innerPadding ->
        // sekmenin ekranı bu kutunun içinde gösteriliyor
        // innerPadding ile içerik alt menünün altında kalmıyor
        NavHost(
            navController = sekmeNavController,
            // ekran ilk açıldığında anasayfayı otomatik kutuya koyar
            startDestination = SEKME_ANASAYFA,
            modifier = Modifier.padding(innerPadding),
            // giriş kayıttaki geçişin aynısı GecisAnimasyonlari.kt
            // animasyon sadece ortadaki ekrana uygulanıyor alt menü dışarıda olduğu için sabit kalıyor
            enterTransition = { ekranGirisAnimasyonu() },
            exitTransition = { ekranCikisAnimasyonu() },
            popEnterTransition = { geriDonusGirisAnimasyonu() },
            popExitTransition = { geriDonusCikisAnimasyonu() }
        ) {
            composable(SEKME_ANASAYFA) { // anasayfa sekmesi
                AnasayfaScreen(
                    // ekran sadece butona basıldı diyor sekmeyi burada değiştiriyorum
                    onKitapKiralamaTiklandi = { sekmeyeGit(sekmeNavController, SEKME_KITAPLAR) },
                    onKahveSiparisTiklandi = { sekmeyeGit(sekmeNavController, SEKME_KAHVE) },
                    // sadece admine görünen yönetim paneli kartı
                    onYonetimPaneliTiklandi = { sekmeNavController.navigate(SEKME_ADMIN) }
                )
            }

            composable(SEKME_KITAPLAR) {
                //kitaplarım sekmesine basılınca gelicek kısım
                KitaplarScreen(
                    onUrunTiklandi = { urunId -> sekmeNavController.navigate("urun_detay/$urunId") }
                )
            }

            composable(SEKME_KAHVE) {
                KahveScreen(
                    onUrunTiklandi = { urunId -> sekmeNavController.navigate("urun_detay/$urunId") }
                )
            }

            // ürün detay arguments adresteki {urunId} nin yazı olduğunu söylüyor
            composable(
                route = SEKME_URUN_DETAY,
                arguments = listOf(navArgument("urunId") { type = NavType.StringType })
            ) { kayit ->
                val urunId = kayit.arguments?.getString("urunId") ?: ""
                UrunDetayScreen(
                    urunId = urunId,
                    // geri dönünce açıldığı sekmeye dönüyor kitaplar ya da kahve
                    onGeriDon = { sekmeNavController.popBackStack() }
                )
            }

            composable(SEKME_SIPARISLERIM) {
                //siparişlerim sekmesine basılınca gelicek kısım
                SiparislerimScreen(
                    onGecmisSiparislerTiklandi = { sekmeNavController.navigate(SEKME_SIPARIS_GECMISI) }
                )
            }

            // profil sekmesi
            composable(SEKME_PROFIL) {
                ProfilScreen(onCikisYapildi = onCikisYapildi)
            }

            // geçmiş siparişler ekranı
            composable(SEKME_SIPARIS_GECMISI) {
                SiparisGecmisiScreen(onGeriDon = { sekmeNavController.popBackStack() })
            }

            // yönetim paneli sadece admin
            composable(SEKME_ADMIN) {
                AdminPanelScreen(
                    onGeriDon = { sekmeNavController.popBackStack() },
                    onUrunlerTiklandi = { sekmeNavController.navigate(SEKME_ADMIN_URUNLER) },
                    onKullanicilarTiklandi = { sekmeNavController.navigate(SEKME_ADMIN_KULLANICILAR) },
                    onSiparislerTiklandi = { sekmeNavController.navigate(SEKME_ADMIN_SIPARISLER) }
                )
            }

            composable(SEKME_ADMIN_URUNLER) {
                AdminUrunlerScreen(
                    onGeriDon = { sekmeNavController.popBackStack() },
                    // urun_duzenle/simyaci ya da yeni ürün için urun_duzenle/yeni
                    onUrunDuzenle = { urunId -> sekmeNavController.navigate("urun_duzenle/$urunId") }
                )
            }

            composable(
                route = SEKME_URUN_DUZENLE,
                arguments = listOf(navArgument("urunId") { type = NavType.StringType })
            ) { kayit ->
                val urunId = kayit.arguments?.getString("urunId") ?: YENI_URUN
                UrunDuzenleScreen(
                    urunId = urunId,
                    onGeriDon = { sekmeNavController.popBackStack() }
                )
            }

            composable(SEKME_ADMIN_KULLANICILAR) {
                AdminKullanicilarScreen(onGeriDon = { sekmeNavController.popBackStack() })
            }

            composable(SEKME_ADMIN_SIPARISLER) {
                AdminSiparislerScreen(onGeriDon = { sekmeNavController.popBackStack() })
            }
        }
    }
}

// alt menüden sekmeye geçiş
// popUpTo sekmeler üst üste birikmiyor geri tuşu anasayfaya dönüyor
// launchSingleTop aynı sekmeye tekrar basınca ikinci kere açılmıyor
// saveState restoreState sekmeye dönünce kaydırma yeri falan korunuyor
private fun sekmeyeGit(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
