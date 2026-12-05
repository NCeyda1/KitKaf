package com.nceyda1.kitkaf.ui.screens

// adminin bütün siparişler ekranı en yenisi üstte
// onay bekleyen siparişte onayla butonu çıkıyor
// basınca onaylandı oluyor müşterinin geçmiş siparişlerinde de hemen öyle görünüyor

import android.widget.Toast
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.SiparisDeposu
import com.nceyda1.kitkaf.ui.components.GeriBasligi
import com.nceyda1.kitkaf.ui.components.OrtadaYazi
import com.nceyda1.kitkaf.ui.components.SiparisKarti

@Composable
fun AdminSiparislerScreen(onGeriDon: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // liste dolsun diye panelden gelindiyse zaten dinleniyor ikinci kez başlamıyor
    LaunchedEffect(Unit) {
        SiparisDeposu.tumSiparisleriDinle()
    }

    // onaylanmakta olan siparişin id si o kartın butonu kapalı dursun diye
    var onaylananId by remember { mutableStateOf<String?>(null) }

    val siparisler = SiparisDeposu.tumSiparisler
    val hataMetniId = SiparisDeposu.hataMetniId

    Column(modifier = Modifier.fillMaxSize()) {
        GeriBasligi(baslik = stringResource(R.string.admin_siparisler), onGeriDon = onGeriDon)

        if (SiparisDeposu.tumSiparislerYukleniyor) {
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
                    text = stringResource(R.string.admin_siparis_yok),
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
                    // aynı kart geçmiş siparişlerimde de var burada müşteri adı ve onayla butonu da çıkıyor
                    SiparisKarti(
                        siparis = siparis,
                        musteriAdi = siparis.kullaniciAdSoyad,
                        onaylaniyor = onaylananId == siparis.id,
                        onOnayla = {
                            onaylananId = siparis.id
                            SiparisDeposu.siparisOnayla(siparis.id) { hataId ->
                                onaylananId = null
                                val mesaj = resources.getString(hataId ?: R.string.toast_siparis_onaylandi)
                                Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}
