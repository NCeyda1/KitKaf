package com.nceyda1.kitkaf.ui.screens

// yönetim paneli sadece admin görüyor
// anasayfadaki kart sadece admine çıkıyor firestore kuralları da admin olmayana izin vermiyor
// buradan ürün kullanıcı ve sipariş yönetimine gidiliyor yedek de buradan alınıyor

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.DURUM_BEKLIYOR
import com.nceyda1.kitkaf.data.KullaniciDeposu
import com.nceyda1.kitkaf.data.SiparisDeposu
import com.nceyda1.kitkaf.data.UrunDeposu
import com.nceyda1.kitkaf.data.YedekDeposu
import com.nceyda1.kitkaf.ui.components.GeriBasligi

@Composable
fun AdminPanelScreen(
    onGeriDon: () -> Unit,
    onUrunlerTiklandi: () -> Unit,
    onKullanicilarTiklandi: () -> Unit,
    onSiparislerTiklandi: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // ekran açılınca bütün kullanıcıları ve siparişleri dinlemeye başlıyor
    // ürünler zaten dinleniyor
    // kartlardaki sayılar bu listelerden geliyor
    LaunchedEffect(Unit) {
        KullaniciDeposu.dinlemeyeBasla()
        SiparisDeposu.tumSiparisleriDinle()
    }

    // işlem sürerken butonlar kapalı
    var yedekAliniyor by remember { mutableStateOf(false) }
    var ornekYukleniyor by remember { mutableStateOf(false) }

    val urunSayisi = UrunDeposu.urunler.size
    val kullaniciSayisi = KullaniciDeposu.kullanicilar.size
    // count şartı sağlayan kaç tane var
    val bekleyenSiparisSayisi = SiparisDeposu.tumSiparisler.count { it.durum == DURUM_BEKLIYOR }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        GeriBasligi(baslik = stringResource(R.string.admin_panel_baslik), onGeriDon = onGeriDon)

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AdminMenuKarti(
                ikon = R.drawable.baseline_menu_book_24,
                baslik = stringResource(R.string.admin_urunler),
                altYazi = stringResource(R.string.admin_urun_sayisi, urunSayisi),
                onClick = onUrunlerTiklandi
            )
            AdminMenuKarti(
                ikon = R.drawable.ic_profil,
                baslik = stringResource(R.string.admin_kullanicilar),
                altYazi = stringResource(R.string.admin_kullanici_sayisi, kullaniciSayisi),
                onClick = onKullanicilarTiklandi
            )
            AdminMenuKarti(
                ikon = R.drawable.ic_sepet,
                baslik = stringResource(R.string.admin_siparisler),
                altYazi = stringResource(R.string.admin_bekleyen_siparis_sayisi, bekleyenSiparisSayisi),
                onClick = onSiparislerTiklandi
            )

            Spacer(Modifier.height(8.dp))

            // veritabanı yedeği
            Text(
                text = stringResource(R.string.admin_yedek_baslik),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.admin_yedek_aciklama),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = {
                    yedekAliniyor = true
                    YedekDeposu.yedekAl(context) { dosyaAdi, hataId ->
                        yedekAliniyor = false
                        val mesaj = if (dosyaAdi != null) {
                            resources.getString(R.string.toast_yedek_alindi, dosyaAdi)
                        } else {
                            resources.getString(hataId ?: R.string.hata_bilinmeyen)
                        }
                        Toast.makeText(context, mesaj, Toast.LENGTH_LONG).show()
                    }
                },
                enabled = !yedekAliniyor,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (yedekAliniyor) {
                    // yedek alınırken butonda dönen simge
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.admin_yedek_al))
                }
            }

            // örnek ürünler
            // 14 örnek ürünü tekrar yazıyor silinenleri geri getiriyor
            // adminin eklediği ürünlere dokunmuyor
            OutlinedButton(
                onClick = {
                    ornekYukleniyor = true
                    UrunDeposu.ornekUrunleriYukle { hataId ->
                        ornekYukleniyor = false
                        val mesaj = if (hataId == null) {
                            resources.getString(R.string.toast_ornek_urunler_yuklendi)
                        } else {
                            resources.getString(hataId)
                        }
                        Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = !ornekYukleniyor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.ornek_urunleri_yukle))
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// paneldeki bir kart solda ikon yanında başlık ve sayı
@Composable
private fun AdminMenuKarti(
    @DrawableRes ikon: Int,
    baslik: String,
    altYazi: String,
    onClick: () -> Unit
) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(ikon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = baslik, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = altYazi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
