package com.nceyda1.kitkaf.ui.screens

// ürün detay kitap ya da kahvenin ayrıntıları
// ödevde ürünlerin detaylı bilgilerini görme istendiği için

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.KATEGORI_KITAP
import com.nceyda1.kitkaf.data.KitapBilgisi
import com.nceyda1.kitkaf.data.WebApiDeposu
import com.nceyda1.kitkaf.data.UrunDeposu
import com.nceyda1.kitkaf.data.gorselBul
import com.nceyda1.kitkaf.ui.components.sepeteEkleVeBildir
import java.util.Locale

@Composable
fun UrunDetayScreen(
    // hangi ürün gösterilecek kitaplar ya da kahveden geliyor
    urunId: String,
    // geri butonu geçişi AnasayfaActivityScreen yapıyor
    onGeriDon: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // ürünü UrunDeposu ndan buluyorum ekran açıkken stok değişirse
    // mesela başkası sipariş verdi ekran kendiliğinden güncelleniyor
    val urun = UrunDeposu.urunBul(urunId)

    // birinci web api open library gelen bilgi ve yükleniyor mu
    var kitapBilgisi by remember { mutableStateOf<KitapBilgisi?>(null) }
    var kitapBilgisiYukleniyor by remember { mutableStateOf(false) }

    // ekran açılınca sadece kitaplarda open libraryden bilgi istiyor
    // cevap gelene kadar ekran donmuyor
    // urunId değişirse tekrar çalışıyor
    LaunchedEffect(urunId) {
        if (urun != null && urun.kategori == KATEGORI_KITAP) {
            kitapBilgisiYukleniyor = true
            kitapBilgisi = WebApiDeposu.kitapBilgisiGetir(urun)
            kitapBilgisiYukleniyor = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // üstte geri butonu
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onGeriDon) {
                Icon(painterResource(R.drawable.ic_geri), contentDescription = stringResource(R.string.geri))
            }
        }

        // ürün silindiyse ya da satıştan kaldırıldıysa
        if (urun == null || !urun.satista) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.urun_bulunamadi),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            // büyük fotoğraf ContentScale.Fit kitap kapağı kesilmeden görünüyor
            Image(
                painter = painterResource(gorselBul(urun.gorsel)),
                contentDescription = urun.ad,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = urun.ad,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // yazar sadece kitaplarda var
            if (urun.kategori == KATEGORI_KITAP && urun.yazar.isNotBlank()) {
                Text(
                    text = urun.yazar,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(Modifier.height(8.dp))

            // fiyat kitaplarda kiralama yazıyor
            val fiyatYazisi = if (urun.kategori == KATEGORI_KITAP) {
                stringResource(R.string.fiyat_kiralama, urun.fiyat.toInt())
            } else {
                stringResource(R.string.fiyat, urun.fiyat.toInt())
            }
            Text(
                text = fiyatYazisi,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // stok durumu
            if (urun.tukendiMi()) {
                Text(
                    text = stringResource(R.string.urun_tukendi),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(
                    text = stringResource(R.string.urun_detay_stok, urun.adet),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.urun_detay_aciklama),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = urun.aciklama,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // open libraryden gelen kitap bilgileri sadece kitaplarda
            if (urun.kategori == KATEGORI_KITAP) {
                Spacer(Modifier.height(16.dp))
                KitapBilgisiKarti(kitapBilgisi, kitapBilgisiYukleniyor)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { sepeteEkleVeBildir(context, resources, urun) },
                enabled = !urun.tukendiMi(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.sepete_ekle),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// open library bilgilerini gösteren kart
@Composable
private fun KitapBilgisiKarti(bilgi: KitapBilgisi?, yukleniyor: Boolean) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.kitap_bilgisi_baslik),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            if (yukleniyor) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else if (bilgi == null) {
                Text(
                    text = stringResource(R.string.kitap_bilgisi_yok),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // her bilgi sadece varsa yazılıyor
                if (bilgi.kayittakiAd != null) {
                    BilgiSatiri(stringResource(R.string.kitap_bilgisi_kayittaki_ad, bilgi.kayittakiAd))
                }
                if (bilgi.ilkYayinYili != null) {
                    BilgiSatiri(stringResource(R.string.kitap_bilgisi_ilk_yayin, bilgi.ilkYayinYili))
                }
                if (bilgi.sayfaSayisi != null) {
                    BilgiSatiri(stringResource(R.string.kitap_bilgisi_sayfa, bilgi.sayfaSayisi))
                }
                if (bilgi.baskiSayisi != null) {
                    BilgiSatiri(stringResource(R.string.kitap_bilgisi_baski, bilgi.baskiSayisi))
                }
                if (bilgi.okurPuani != null) {
                    // %.1f virgülden sonra tek basamak mesela 4,2
                    val puan = String.format(Locale.forLanguageTag("tr"), "%.1f", bilgi.okurPuani)
                    BilgiSatiri(stringResource(R.string.kitap_bilgisi_puan, puan))
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.kitap_bilgisi_kaynak),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BilgiSatiri(yazi: String) {
    Text(
        text = yazi,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
}

