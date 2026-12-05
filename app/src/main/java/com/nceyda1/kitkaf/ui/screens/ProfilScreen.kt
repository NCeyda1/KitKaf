package com.nceyda1.kitkaf.ui.screens

// profil ekranı kullanıcının ve adminin kendi bilgileri
// ödevde istenenler bilgileri görme ad soyad e-posta şifre güncelleme
// şifre sıfırlama üyeliği pasifleştirme

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.HesapDeposu
import com.nceyda1.kitkaf.data.ROL_ADMIN
import java.text.SimpleDateFormat
import java.util.Locale

// hangi pencere açık
private enum class ProfilPenceresi { YOK, EPOSTA, SIFRE, PASIFLESTIR }

@Composable
fun ProfilScreen(
    // çıkış yapınca ya da pasifleştirince giriş ekranına dönmek için
    onCikisYapildi: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // giriş yapan kişinin bilgileri yüklenmediyse hiçbir şey çizilmiyor
    val kullanici = HesapDeposu.aktifKullanici ?: return

    // ad soyad kutuları remember(kullanici) kaydedince kutular da güncelleniyor
    var adMetni by remember(kullanici) { mutableStateOf(kullanici.ad) }
    var soyadMetni by remember(kullanici) { mutableStateOf(kullanici.soyad) }
    var adHatasi by remember { mutableStateOf<String?>(null) }
    var soyadHatasi by remember { mutableStateOf<String?>(null) }

    // cevap beklerken butonlar kapalı
    var yukleniyor by remember { mutableStateOf(false) }

    // hangi pencere açık
    var acikPencere by remember { mutableStateOf(ProfilPenceresi.YOK) }

    // ad soyad değiştiyse kaydet butonu açılıyor
    val degisiklikVar = adMetni.trim() != kullanici.ad || soyadMetni.trim() != kullanici.soyad

    // toast için kısa yol her seferinde Toast.makeText yazmamak için
    fun mesajGoster(metin: String) {
        Toast.makeText(context, metin, Toast.LENGTH_LONG).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.profil_baslik),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // bilgi kartı ad e-posta rol üyelik tarihi
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${kullanici.ad} ${kullanici.soyad}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = kullanici.eposta,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (kullanici.rol == ROL_ADMIN) stringResource(R.string.profil_rol_admin)
                           else stringResource(R.string.profil_rol_user),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                val kayitTarihi = kullanici.kayitTarihi
                if (kayitTarihi != null) {
                    val bicim = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("tr"))
                    Text(
                        text = stringResource(R.string.profil_uye_tarihi, bicim.format(kayitTarihi.toDate())),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ad soyad güncelleme
        Text(
            text = stringResource(R.string.profil_bilgileri_guncelle),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = adMetni,
            onValueChange = { adMetni = it; adHatasi = null },
            label = { Text(stringResource(R.string.kayit_ad_ipucu)) },
            singleLine = true,
            isError = adHatasi != null,
            supportingText = { adHatasi?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = soyadMetni,
            onValueChange = { soyadMetni = it; soyadHatasi = null },
            label = { Text(stringResource(R.string.kayit_soyad_ipucu)) },
            singleLine = true,
            isError = soyadHatasi != null,
            supportingText = { soyadHatasi?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val ad = adMetni.trim()
                val soyad = soyadMetni.trim()
                // kayıttaki kontrollerin aynısı FormKontrolleri.kt
                val adHataKodu = adKontrol(ad)
                val soyadHataKodu = soyadKontrol(soyad)
                adHatasi = if (adHataKodu != null) resources.getString(adHataKodu) else null
                soyadHatasi = if (soyadHataKodu != null) resources.getString(soyadHataKodu) else null

                if (adHataKodu == null && soyadHataKodu == null) {
                    yukleniyor = true
                    HesapDeposu.adSoyadGuncelle(ad, soyad) { hataMetniId ->
                        yukleniyor = false
                        mesajGoster(resources.getString(hataMetniId ?: R.string.toast_bilgiler_kaydedildi))
                    }
                }
            },
            enabled = degisiklikVar && !yukleniyor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.kaydet))
        }

        Spacer(Modifier.height(24.dp))

        // hesap ayarları
        Text(
            text = stringResource(R.string.profil_hesap_ayarlari),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { acikPencere = ProfilPenceresi.EPOSTA },
                enabled = !yukleniyor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.eposta_degistir))
            }
            OutlinedButton(
                onClick = { acikPencere = ProfilPenceresi.SIFRE },
                enabled = !yukleniyor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.sifre_degistir))
            }
            OutlinedButton(
                onClick = {
                    yukleniyor = true
                    HesapDeposu.sifreSifirlamaGonder(kullanici.eposta) { hataMetniId ->
                        yukleniyor = false
                        if (hataMetniId == null) {
                            mesajGoster(resources.getString(R.string.toast_sifre_sifirlama_profil, kullanici.eposta))
                        } else {
                            mesajGoster(resources.getString(hataMetniId))
                        }
                    }
                },
                enabled = !yukleniyor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.sifre_sifirlama_gonder))
            }

            // çıkış
            Button(
                onClick = {
                    HesapDeposu.cikisYap()
                    onCikisYapildi()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.cikis_yap))
            }

            // pasifleştirme tehlikeli olduğu için kırmızı yazı ve en altta
            TextButton(
                onClick = { acikPencere = ProfilPenceresi.PASIFLESTIR },
                enabled = !yukleniyor,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.uyeligi_pasiflestir))
            }
        }
    }

    // pencereler
    // when hangi pencere açıksa onu çiziyor kapatınca YOK oluyor
    when (acikPencere) {
        ProfilPenceresi.EPOSTA -> EpostaDegistirPenceresi(
            onKapat = { acikPencere = ProfilPenceresi.YOK },
            onBasarili = { yeniEposta ->
                acikPencere = ProfilPenceresi.YOK
                mesajGoster(resources.getString(R.string.toast_eposta_dogrulama_gonderildi, yeniEposta))
            }
        )
        ProfilPenceresi.SIFRE -> SifreDegistirPenceresi(
            onKapat = { acikPencere = ProfilPenceresi.YOK },
            onBasarili = {
                acikPencere = ProfilPenceresi.YOK
                mesajGoster(resources.getString(R.string.toast_sifre_degisti))
            }
        )
        ProfilPenceresi.PASIFLESTIR -> AlertDialog(
            onDismissRequest = { acikPencere = ProfilPenceresi.YOK },
            title = { Text(stringResource(R.string.uyeligi_pasiflestir)) },
            text = { Text(stringResource(R.string.pasiflestir_onay_metin)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        acikPencere = ProfilPenceresi.YOK
                        HesapDeposu.uyeligiPasiflestir { hataMetniId ->
                            if (hataMetniId == null) {
                                onCikisYapildi()
                            } else {
                                mesajGoster(resources.getString(hataMetniId))
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.pasiflestir))
                }
            },
            dismissButton = {
                TextButton(onClick = { acikPencere = ProfilPenceresi.YOK }) {
                    Text(stringResource(R.string.vazgec))
                }
            }
        )
        ProfilPenceresi.YOK -> {} // açık pencere yok
    }
}

// yeni e-posta ve şu anki şifreyi soran pencere
@Composable
private fun EpostaDegistirPenceresi(onKapat: () -> Unit, onBasarili: (yeniEposta: String) -> Unit) {
    val resources = LocalResources.current
    var yeniEposta by remember { mutableStateOf("") }
    var sifre by remember { mutableStateOf("") }
    var hata by remember { mutableStateOf<String?>(null) }
    var yukleniyor by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text(stringResource(R.string.eposta_degistir)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.eposta_degistir_aciklama),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = yeniEposta,
                    onValueChange = { yeniEposta = it; hata = null },
                    label = { Text(stringResource(R.string.yeni_eposta)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    value = sifre,
                    onValueChange = { sifre = it; hata = null },
                    label = { Text(stringResource(R.string.mevcut_sifre)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                // hata varsa kutuların altında kırmızı yazı
                hata?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val eposta = yeniEposta.trim()
                    val epostaHataKodu = epostaKontrol(eposta)
                    val sifreHataKodu = if (sifre.isEmpty()) R.string.hata_sifre_bos else null
                    if (epostaHataKodu != null) {
                        hata = resources.getString(epostaHataKodu)
                    } else if (sifreHataKodu != null) {
                        hata = resources.getString(sifreHataKodu)
                    } else {
                        yukleniyor = true
                        HesapDeposu.epostaDegistir(eposta, sifre) { hataMetniId ->
                            yukleniyor = false
                            if (hataMetniId == null) onBasarili(eposta) else hata = resources.getString(hataMetniId)
                        }
                    }
                },
                enabled = !yukleniyor
            ) {
                Text(stringResource(R.string.gonder))
            }
        },
        dismissButton = {
            TextButton(onClick = onKapat) { Text(stringResource(R.string.vazgec)) }
        }
    )
}

// şu anki ve yeni şifreyi soran pencere
@Composable
private fun SifreDegistirPenceresi(onKapat: () -> Unit, onBasarili: () -> Unit) {
    val resources = LocalResources.current
    var eskiSifre by remember { mutableStateOf("") }
    var yeniSifre by remember { mutableStateOf("") }
    var hata by remember { mutableStateOf<String?>(null) }
    var yukleniyor by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text(stringResource(R.string.sifre_degistir)) },
        text = {
            Column {
                OutlinedTextField(
                    value = eskiSifre,
                    onValueChange = { eskiSifre = it; hata = null },
                    label = { Text(stringResource(R.string.mevcut_sifre)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                OutlinedTextField(
                    value = yeniSifre,
                    onValueChange = { yeniSifre = it; hata = null },
                    label = { Text(stringResource(R.string.yeni_sifre)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                hata?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // yeni şifre de en az 6 karakter FormKontrolleri.kt
                    val yeniSifreHataKodu = sifreKontrol(yeniSifre)
                    if (eskiSifre.isEmpty()) {
                        hata = resources.getString(R.string.hata_sifre_bos)
                    } else if (yeniSifreHataKodu != null) {
                        hata = resources.getString(yeniSifreHataKodu)
                    } else {
                        yukleniyor = true
                        HesapDeposu.sifreDegistir(eskiSifre, yeniSifre) { hataMetniId ->
                            yukleniyor = false
                            if (hataMetniId == null) onBasarili() else hata = resources.getString(hataMetniId)
                        }
                    }
                },
                enabled = !yukleniyor
            ) {
                Text(stringResource(R.string.kaydet))
            }
        },
        dismissButton = {
            TextButton(onClick = onKapat) { Text(stringResource(R.string.vazgec)) }
        }
    )
}
