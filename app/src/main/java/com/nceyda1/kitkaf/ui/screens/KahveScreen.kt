package com.nceyda1.kitkaf.ui.screens

// kahve sekmesi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.KATEGORI_KAHVE
import com.nceyda1.kitkaf.data.UrunDeposu
import com.nceyda1.kitkaf.data.WebApiDeposu
import com.nceyda1.kitkaf.data.gorselBul
import com.nceyda1.kitkaf.ui.components.UrunKarti
import com.nceyda1.kitkaf.ui.components.UrunListesiDurumu
import com.nceyda1.kitkaf.ui.components.sepeteEkleVeBildir
import com.nceyda1.kitkaf.ui.theme.KitKafTheme
import java.util.Locale

// kahveler firestoredan geliyor

@Composable
fun KahveScreen(
    // kahveye dokununca ürün detay açılıyor geçişi AnasayfaActivityScreen yapıyor
    onUrunTiklandi: (urunId: String) -> Unit
) {
    val context = LocalContext.current
    // strings.xml deki yazıları okumak için
    val resources = LocalResources.current

    // ürünlerden sadece satıştaki kahveler
    val kahveler = UrunDeposu.urunler.filter { it.kategori == KATEGORI_KAHVE && it.satista }

    // ikinci web api frankfurter döviz kurları gelmezse null kalıyor
    // o zaman sadece lira görünüyor
    val kurlar = WebApiDeposu.dovizKurlari

    // ekran açılınca kurları istiyor daha önce alındıysa tekrar gitmiyor
    LaunchedEffect(Unit) {
        WebApiDeposu.dovizKurlariniYukle()
    }

    // LazyColumn kaydırılabilen liste
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.kahve_baslik),
                style = MaterialTheme.typography.headlineSmall,
                // başlık yarı kalın
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // güncel kur bilgisi başlığın altında küçük yazı
        if (kurlar != null) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            R.string.doviz_kuru_bilgi,
                            paraYazisi(kurlar.dolarKac),
                            paraYazisi(kurlar.euroKac)
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = stringResource(R.string.doviz_kuru_kaynak, kurlar.tarih),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // liste boşsa kartların yerine yükleniyor hata ya da ürün yok yazısı
        if (kahveler.isEmpty()) {
            item { UrunListesiDurumu() }
        }

        // her kahve için bir kart
        items(kahveler, key = { it.id }) { kahve ->
            UrunKarti(
                gorsel = gorselBul(kahve.gorsel),
                ad = kahve.ad,
                altYazi = kahve.altYazi(),
                // kurlar geldiyse fiyatın yanına dolar ve euro da yazılıyor 95 ₺  (≈ 1,86 $ · 1,72 €)
                fiyatYazisi = if (kurlar != null) {
                    stringResource(
                        R.string.fiyat_doviz,
                        kahve.fiyat.toInt(),
                        paraYazisi(kahve.fiyat / kurlar.dolarKac),
                        paraYazisi(kahve.fiyat / kurlar.euroKac)
                    )
                } else {
                    stringResource(R.string.fiyat, kahve.fiyat.toInt())
                },
                tukendi = kahve.tukendiMi(),
                onClick = { onUrunTiklandi(kahve.id) },
                onSepeteEkle = { sepeteEkleVeBildir(context, resources, kahve) }
            )
        }
    }
}

// sayıyı virgülden sonra iki basamak yazıyor 1.8634 -> 1,86
private fun paraYazisi(sayi: Double): String {
    return String.format(Locale.forLanguageTag("tr"), "%.2f", sayi)
}

@Preview(showBackground = true)
@Composable
fun KahveScreenPreview() {
    KitKafTheme {
        KahveScreen(onUrunTiklandi = {})
    }
}
