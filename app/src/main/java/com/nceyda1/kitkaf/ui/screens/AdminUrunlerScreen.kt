package com.nceyda1.kitkaf.ui.screens

// adminin ürün listesi satıştan kaldırılanlar da görünüyor
// satırdaki anahtar ürünü satışa sunuyor ya da kaldırıyor
// satıra dokununca düzenleme sağ alttaki + ile yeni ürün ekranı açılıyor

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.KATEGORI_KITAP
import com.nceyda1.kitkaf.data.Urun
import com.nceyda1.kitkaf.data.UrunDeposu
import com.nceyda1.kitkaf.data.gorselBul
import com.nceyda1.kitkaf.ui.components.GeriBasligi
import com.nceyda1.kitkaf.ui.components.UrunListesiDurumu

@Composable
fun AdminUrunlerScreen(
    onGeriDon: () -> Unit,
    // ürüne dokununca id si + ya basınca yeni geliyor
    onUrunDuzenle: (urunId: String) -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // Box listenin üstüne sağ alta + butonunu koymak için
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            GeriBasligi(baslik = stringResource(R.string.admin_urunler), onGeriDon = onGeriDon)

            if (UrunDeposu.urunler.isEmpty()) {
                // yükleniyor hata ya da ürün yok kutusu kitaplar ekranındakiyle aynı
                UrunListesiDurumu()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // alttaki 88.dp son ürün + butonunun altında kalmasın
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(UrunDeposu.urunler, key = { it.id }) { urun ->
                        AdminUrunSatiri(
                            urun = urun,
                            onClick = { onUrunDuzenle(urun.id) },
                            onSatistaDegisti = { yeniDeger ->
                                // stoğu 0 olan ürün satışa sunulamıyor
                                if (yeniDeger && urun.tukendiMi()) {
                                    Toast.makeText(
                                        context,
                                        resources.getString(R.string.hata_stok_yok_satisa_sunulamaz),
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    // liste dinlendiği için anahtar kendiliğinden değişiyor
                                    UrunDeposu.satistaDegistir(urun.id, yeniDeger) { hataId ->
                                        if (hataId != null) {
                                            Toast.makeText(context, resources.getString(hataId), Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // yeni ürün ekleme butonu sağ altta
        FloatingActionButton(
            onClick = { onUrunDuzenle(YENI_URUN) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(painterResource(R.drawable.ic_ekle), contentDescription = stringResource(R.string.admin_yeni_urun))
        }
    }
}

// bir ürün satırı resim ad kategori fiyat stok ve anahtar
@Composable
private fun AdminUrunSatiri(
    urun: Urun,
    onClick: () -> Unit,
    onSatistaDegisti: (Boolean) -> Unit
) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(gorselBul(urun.gorsel)),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))

            // weight(1f) yazılar kalan yeri kaplıyor anahtar en sağda
            Column(modifier = Modifier.weight(1f)) {
                Text(text = urun.ad, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val kategori = if (urun.kategori == KATEGORI_KITAP) stringResource(R.string.kategori_kitap)
                               else stringResource(R.string.kategori_kahve)
                Text(
                    text = stringResource(R.string.admin_urun_satiri, kategori, urun.fiyat.toInt(), urun.adet),
                    style = MaterialTheme.typography.bodyMedium,
                    // stok bittiyse kırmızı yazı
                    color = if (urun.tukendiMi()) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (urun.satista) stringResource(R.string.admin_satista)
                           else stringResource(R.string.admin_satista_degil),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (urun.satista) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(checked = urun.satista, onCheckedChange = onSatistaDegisti)
        }
    }
}
