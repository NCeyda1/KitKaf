package com.nceyda1.kitkaf.ui.screens

// kitaplar sekmesi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.KATEGORI_KITAP
import com.nceyda1.kitkaf.data.UrunDeposu
import com.nceyda1.kitkaf.data.gorselBul
import com.nceyda1.kitkaf.ui.components.UrunKarti
import com.nceyda1.kitkaf.ui.components.UrunListesiDurumu
import com.nceyda1.kitkaf.ui.components.sepeteEkleVeBildir
import com.nceyda1.kitkaf.ui.theme.KitKafTheme

// kitaplar firestoredan geliyor admin yeni kitap ekleyince burada da görünüyor

@Composable
fun KitaplarScreen(
    // kitaba dokununca ürün detay açılıyor geçişi AnasayfaActivityScreen yapıyor
    onUrunTiklandi: (urunId: String) -> Unit
) {
    val context = LocalContext.current
    // strings.xml deki yazıları okumak için
    val resources = LocalResources.current

    // ürünlerden sadece satıştaki kitaplar
    // ürünler değişince bu liste de kendiliğinden yenileniyor
    val kitaplar = UrunDeposu.urunler.filter { it.kategori == KATEGORI_KITAP && it.satista }

    // LazyColumn kaydırılabilen liste sadece ekranda görünen kartları çiziyor
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.kitaplar_baslik),
                style = MaterialTheme.typography.headlineSmall,
                // başlık yarı kalın
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // liste boşsa kartların yerine yükleniyor hata ya da ürün yok yazısı
        if (kitaplar.isEmpty()) {
            item { UrunListesiDurumu() }
        }

        // her kitap için bir kart sepete ekle hepsinde aynı ad ve fiyat listeden geliyor
        // key her kartı ürünün id siyle tanıyor liste değişince doğru kart güncelleniyor
        items(kitaplar, key = { it.id }) { kitap ->
            UrunKarti(
                gorsel = gorselBul(kitap.gorsel),
                ad = kitap.ad,
                altYazi = kitap.altYazi(),
                fiyatYazisi = stringResource(R.string.fiyat_kiralama, kitap.fiyat.toInt()),
                tukendi = kitap.tukendiMi(),
                onClick = { onUrunTiklandi(kitap.id) },
                onSepeteEkle = { sepeteEkleVeBildir(context, resources, kitap) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun KitaplarScreenPreview() {
    KitKafTheme {
        KitaplarScreen(onUrunTiklandi = {})
    }
}
