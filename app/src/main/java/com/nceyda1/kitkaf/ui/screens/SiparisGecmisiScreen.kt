package com.nceyda1.kitkaf.ui.screens

// geçmiş siparişlerim kullanıcının önceki siparişleri
// tarih ürünler toplam ve durum onay bekliyor ya da onaylandı görünüyor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.SiparisDeposu
import com.nceyda1.kitkaf.ui.components.GeriBasligi
import com.nceyda1.kitkaf.ui.components.OrtadaYazi
import com.nceyda1.kitkaf.ui.components.SiparisKarti

@Composable
fun SiparisGecmisiScreen(
    // geri butonu geçişi AnasayfaActivityScreen yapıyor
    onGeriDon: () -> Unit
) {
    // admin onaylayınca bu liste kendiliğinden güncelleniyor
    val siparisler = SiparisDeposu.siparislerim
    val hataMetniId = SiparisDeposu.hataMetniId

    Column(modifier = Modifier.fillMaxSize()) {
        // üstte geri butonu ve başlık EkranParcalari.kt
        GeriBasligi(baslik = stringResource(R.string.siparis_gecmisi_baslik), onGeriDon = onGeriDon)

        if (SiparisDeposu.yukleniyor) {
            // siparişler gelene kadar
            OrtadaYazi { CircularProgressIndicator() }
        } else if (hataMetniId != null) {
            OrtadaYazi {
                Text(
                    text = stringResource(hataMetniId),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        } else if (siparisler.isEmpty()) {
            OrtadaYazi {
                Text(
                    text = stringResource(R.string.siparis_yok),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(siparisler, key = { it.id }) { siparis ->
                    // sipariş kartı SiparisKarti.kt de admin ekranı da kullanıyor
                    SiparisKarti(siparis)
                }
            }
        }
    }
}
