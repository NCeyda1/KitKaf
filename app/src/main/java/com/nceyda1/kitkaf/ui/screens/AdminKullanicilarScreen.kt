package com.nceyda1.kitkaf.ui.screens

// adminin kullanıcı yönetimi bütün kullanıcılar listeleniyor
// her kullanıcı için adını düzenle dondur çöz sil geri al
// silme ve dondurma belgeye işaret koyarak yapılıyor KullaniciDeposu.kt
// işaretli kişi bir sonraki girişte içeri alınmıyor

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.HesapDeposu
import com.nceyda1.kitkaf.data.Kullanici
import com.nceyda1.kitkaf.data.KullaniciDeposu
import com.nceyda1.kitkaf.data.ROL_ADMIN
import com.nceyda1.kitkaf.ui.components.GeriBasligi
import com.nceyda1.kitkaf.ui.components.OrtadaYazi

@Composable
fun AdminKullanicilarScreen(onGeriDon: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // liste dolsun diye panelden gelindiyse zaten dinleniyor ikinci kez başlamıyor
    LaunchedEffect(Unit) {
        KullaniciDeposu.dinlemeyeBasla()
    }

    // adı düzenlenen ya da silinmesi sorulan kullanıcı null ise pencere kapalı
    var duzenlenen by remember { mutableStateOf<Kullanici?>(null) }
    var silinecek by remember { mutableStateOf<Kullanici?>(null) }

    // iş bitince hata varsa gösteriyor başarılıysa liste kendiliğinden güncelleniyor
    fun sonucuGoster(hataId: Int?) {
        if (hataId != null) {
            Toast.makeText(context, resources.getString(hataId), Toast.LENGTH_SHORT).show()
        }
    }

    val hataMetniId = KullaniciDeposu.hataMetniId

    Column(modifier = Modifier.fillMaxSize()) {
        GeriBasligi(baslik = stringResource(R.string.admin_kullanicilar), onGeriDon = onGeriDon)

        if (KullaniciDeposu.yukleniyor) {
            OrtadaYazi { CircularProgressIndicator() }
        } else if (hataMetniId != null) {
            OrtadaYazi {
                Text(
                    text = stringResource(hataMetniId),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(KullaniciDeposu.kullanicilar, key = { it.id }) { kullanici ->
                    KullaniciKarti(
                        kullanici = kullanici,
                        // admin kendi hesabını dondurup silemesin yoksa kendini dışarıda bırakır
                        kendisiMi = kullanici.id == HesapDeposu.kullaniciId(),
                        onDuzenle = { duzenlenen = kullanici },
                        onDondur = {
                            KullaniciDeposu.dondur(kullanici.id, !kullanici.donduruldu) { sonucuGoster(it) }
                        },
                        onSil = {
                            if (kullanici.silindi) {
                                // silmeyi geri alırken soru sormaya gerek yok
                                KullaniciDeposu.sil(kullanici.id, false) { sonucuGoster(it) }
                            } else {
                                silinecek = kullanici
                            }
                        }
                    )
                }
            }
        }
    }

    // ad soyad düzenleme penceresi
    // let duzenlenen null değilse içi çalışıyor kullanıcıya k diye ulaşıyorum
    duzenlenen?.let { k ->
        AdSoyadDuzenlePenceresi(
            kullanici = k,
            onKapat = { duzenlenen = null },
            onKaydet = { ad, soyad ->
                duzenlenen = null
                KullaniciDeposu.adSoyadGuncelle(k.id, ad, soyad) { sonucuGoster(it) }
            }
        )
    }

    // silme sorusu
    silinecek?.let { k ->
        AlertDialog(
            onDismissRequest = { silinecek = null },
            title = { Text(stringResource(R.string.admin_kullanici_sil)) },
            text = { Text(stringResource(R.string.admin_kullanici_sil_soru, "${k.ad} ${k.soyad}")) },
            confirmButton = {
                TextButton(onClick = {
                    silinecek = null
                    KullaniciDeposu.sil(k.id, true) { sonucuGoster(it) }
                }) {
                    Text(stringResource(R.string.sil), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { silinecek = null }) {
                    Text(stringResource(R.string.vazgec))
                }
            }
        )
    }
}

// bir kullanıcının kartı ad e-posta rol durum altında butonlar
@Composable
private fun KullaniciKarti(
    kullanici: Kullanici,
    kendisiMi: Boolean,
    onDuzenle: () -> Unit,
    onDondur: () -> Unit,
    onSil: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
            Text(
                text = "${kullanici.ad} ${kullanici.soyad}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = kullanici.eposta,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // rol ve durum tek satırda mesela Kullanıcı · Donduruldu
            val rol = if (kullanici.rol == ROL_ADMIN) stringResource(R.string.profil_rol_admin)
                      else stringResource(R.string.profil_rol_user)
            val durum: String
            val durumRengi: Color
            if (kullanici.silindi) {
                durum = stringResource(R.string.admin_durum_silindi)
                durumRengi = MaterialTheme.colorScheme.error
            } else if (kullanici.donduruldu) {
                durum = stringResource(R.string.admin_durum_donduruldu)
                durumRengi = MaterialTheme.colorScheme.error
            } else if (!kullanici.aktif) {
                durum = stringResource(R.string.admin_durum_pasif)
                durumRengi = MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                durum = stringResource(R.string.admin_durum_aktif)
                durumRengi = MaterialTheme.colorScheme.primary
            }
            Row {
                Text(
                    text = "$rol · ",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = durum,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = durumRengi
                )
            }

            if (kendisiMi) {
                Text(
                    text = stringResource(R.string.admin_bu_sizsiniz),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                // butonlar sağa yaslı
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDuzenle) {
                        Text(stringResource(R.string.admin_duzenle))
                    }
                    TextButton(onClick = onDondur) {
                        Text(
                            if (kullanici.donduruldu) stringResource(R.string.admin_dondurmayi_kaldir)
                            else stringResource(R.string.admin_dondur)
                        )
                    }
                    TextButton(onClick = onSil) {
                        Text(
                            text = if (kullanici.silindi) stringResource(R.string.admin_silmeyi_geri_al)
                                   else stringResource(R.string.sil),
                            color = if (kullanici.silindi) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

// adminin kullanıcının ad soyadını düzelttiği pencere
@Composable
private fun AdSoyadDuzenlePenceresi(
    kullanici: Kullanici,
    onKapat: () -> Unit,
    onKaydet: (ad: String, soyad: String) -> Unit
) {
    val resources = LocalResources.current

    var ad by remember { mutableStateOf(kullanici.ad) }
    var soyad by remember { mutableStateOf(kullanici.soyad) }
    var adHatasi by remember { mutableStateOf<String?>(null) }
    var soyadHatasi by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text(stringResource(R.string.admin_kullanici_duzenle)) },
        text = {
            Column {
                OutlinedTextField(
                    value = ad,
                    onValueChange = { ad = it; adHatasi = null },
                    label = { Text(stringResource(R.string.kayit_ad_ipucu)) },
                    singleLine = true,
                    isError = adHatasi != null,
                    supportingText = { adHatasi?.let { Text(it) } }
                )
                OutlinedTextField(
                    value = soyad,
                    onValueChange = { soyad = it; soyadHatasi = null },
                    label = { Text(stringResource(R.string.kayit_soyad_ipucu)) },
                    singleLine = true,
                    isError = soyadHatasi != null,
                    supportingText = { soyadHatasi?.let { Text(it) } }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // kayıttaki kontrollerin aynısı FormKontrolleri.kt
                val adHataKodu = adKontrol(ad.trim())
                val soyadHataKodu = soyadKontrol(soyad.trim())
                adHatasi = if (adHataKodu != null) resources.getString(adHataKodu) else null
                soyadHatasi = if (soyadHataKodu != null) resources.getString(soyadHataKodu) else null
                if (adHataKodu == null && soyadHataKodu == null) {
                    onKaydet(ad.trim(), soyad.trim())
                }
            }) {
                Text(stringResource(R.string.kaydet))
            }
        },
        dismissButton = {
            TextButton(onClick = onKapat) {
                Text(stringResource(R.string.vazgec))
            }
        }
    )
}
