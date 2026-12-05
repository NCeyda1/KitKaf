package com.nceyda1.kitkaf.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.DURUM_ONAYLANDI
import com.nceyda1.kitkaf.data.Siparis
import java.text.SimpleDateFormat
import java.util.Locale

// bir siparişin kartı üstte tarih ve durum ortada ürünler altta toplam
// iki ekranda kullanılıyor
// geçmiş siparişlerimde sadece sipariş görünüyor
// adminin siparişler ekranında müşterinin adı ve onay bekliyorsa onayla butonu da çıkıyor
@Composable
fun SiparisKarti(
    siparis: Siparis,
    // null ise müşteri adı yazılmıyor
    musteriAdi: String? = null,
    // null ise onayla butonu çıkmıyor
    onOnayla: (() -> Unit)? = null,
    // onaylanırken buton basılmasın diye
    onaylaniyor: Boolean = false
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = tarihYazisi(siparis),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                // onaylandıysa kahve rengi bekliyorsa açık kahve
                val onaylandi = siparis.durum == DURUM_ONAYLANDI
                Text(
                    text = if (onaylandi) stringResource(R.string.siparis_durum_onaylandi)
                           else stringResource(R.string.siparis_durum_bekliyor),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (onaylandi) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.secondary
                )
            }

            if (musteriAdi != null) {
                Text(
                    text = stringResource(R.string.admin_siparis_musteri, musteriAdi),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(8.dp))

            for (urun in siparis.urunler) {
                Text(
                    text = stringResource(R.string.siparis_urun_satiri, urun.ad, urun.fiyat.toString()),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.toplam, siparis.toplam.toString()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            // sadece admin ekranında ve sipariş onay bekliyorsa
            if (onOnayla != null && siparis.durum != DURUM_ONAYLANDI) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onOnayla,
                    enabled = !onaylaniyor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.admin_siparis_onayla))
                }
            }
        }
    }
}

// tarihi 5 Aralık 2026 21:30 gibi yazıya çeviriyor
private fun tarihYazisi(siparis: Siparis): String {
    val tarih = siparis.tarih ?: return ""
    val bicim = SimpleDateFormat("d MMMM yyyy HH:mm", Locale.forLanguageTag("tr"))
    return bicim.format(tarih.toDate())
}
