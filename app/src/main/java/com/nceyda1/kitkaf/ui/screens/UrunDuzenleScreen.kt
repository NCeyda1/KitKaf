package com.nceyda1.kitkaf.ui.screens

// adminin ürün ekleme ve düzenleme ekranı
// aynı ekran iki işi yapıyor
// urunId yeni ise boş form açılıyor kaydet yeni ürün ekliyor
// urunId bir ürünün id siyse form dolu açılıyor kaydet günceller sil siler

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.KATEGORI_KAHVE
import com.nceyda1.kitkaf.data.KATEGORI_KITAP
import com.nceyda1.kitkaf.data.Urun
import com.nceyda1.kitkaf.data.UrunDeposu
import com.nceyda1.kitkaf.data.urunGorselleri
import com.nceyda1.kitkaf.ui.components.GeriBasligi

// yeni ürün eklerken adrese id yerine bu yazılıyor urun_duzenle/yeni
const val YENI_URUN = "yeni"

@Composable
fun UrunDuzenleScreen(
    urunId: String,
    // geri butonu ve kaydet sil bitince listeye dönmek için
    onGeriDon: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val yeniUrunMu = urunId == YENI_URUN
    // düzenlenen ürün yeni üründe null remember her seferinde tekrar aramasın diye
    val mevcutUrun = remember { if (yeniUrunMu) null else UrunDeposu.urunBul(urunId) }

    // formdaki alanlar düzenlemede ürünün bilgileriyle yeni üründe boş başlıyor
    // fiyat ve adet kutuya yazı olarak girildiği için String tutuyorum
    var ad by remember { mutableStateOf(mevcutUrun?.ad ?: "") }
    var kategori by remember { mutableStateOf(mevcutUrun?.kategori ?: KATEGORI_KITAP) }
    var yazar by remember { mutableStateOf(mevcutUrun?.yazar ?: "") }
    var aciklama by remember { mutableStateOf(mevcutUrun?.aciklama ?: "") }
    var fiyat by remember { mutableStateOf(mevcutUrun?.fiyat?.toInt()?.toString() ?: "") }
    var adet by remember { mutableStateOf(mevcutUrun?.adet?.toString() ?: "") }
    var satista by remember { mutableStateOf(mevcutUrun?.satista ?: true) }
    var gorsel by remember { mutableStateOf(mevcutUrun?.gorsel ?: "") }

    // hatalı alanların altındaki kırmızı yazılar sorun yoksa null
    var adHatasi by remember { mutableStateOf<String?>(null) }
    var yazarHatasi by remember { mutableStateOf<String?>(null) }
    var fiyatHatasi by remember { mutableStateOf<String?>(null) }
    var adetHatasi by remember { mutableStateOf<String?>(null) }

    var kaydediliyor by remember { mutableStateOf(false) }
    var silmeSorusuAcik by remember { mutableStateOf(false) }

    fun mesajGoster(metinId: Int) {
        Toast.makeText(context, resources.getString(metinId), Toast.LENGTH_SHORT).show()
    }

    // kaydete basınca önce alanları kontrol ediyor sorun yoksa firestorea yazıyor
    fun kaydet() {
        // toIntOrNull sayıya çevrilemezse null
        val fiyatSayi = fiyat.trim().toIntOrNull()
        val adetSayi = adet.trim().toIntOrNull()

        adHatasi = if (ad.isBlank()) resources.getString(R.string.hata_urun_ad_bos) else null
        yazarHatasi = if (kategori == KATEGORI_KITAP && yazar.isBlank()) resources.getString(R.string.hata_urun_yazar_bos) else null
        fiyatHatasi = if (fiyatSayi == null || fiyatSayi <= 0) resources.getString(R.string.hata_urun_fiyat) else null
        adetHatasi = if (adetSayi == null || adetSayi < 0) {
            resources.getString(R.string.hata_urun_adet)
        } else if (satista && adetSayi == 0) {
            // stoğu 0 olan ürün satışa sunulamıyor
            resources.getString(R.string.hata_stok_yok_satisa_sunulamaz)
        } else {
            null
        }

        if (adHatasi != null || yazarHatasi != null || fiyatHatasi != null || adetHatasi != null) return
        if (fiyatSayi == null || adetSayi == null) return // yukarıda kontrol ettim burası sadece kotlin sayı olduğunu bilsin diye

        val urun = Urun(
            id = mevcutUrun?.id ?: "", // boş id ise UrunDeposu yeni belge açıyor
            ad = ad.trim(),
            // kahvelerde yazar yok
            yazar = if (kategori == KATEGORI_KITAP) yazar.trim() else "",
            aciklama = aciklama.trim(),
            kategori = kategori,
            fiyat = fiyatSayi.toDouble(),
            adet = adetSayi,
            satista = satista,
            gorsel = gorsel
        )

        kaydediliyor = true
        UrunDeposu.urunKaydet(urun) { hataId ->
            kaydediliyor = false
            if (hataId == null) {
                mesajGoster(R.string.toast_urun_kaydedildi)
                onGeriDon()
            } else {
                mesajGoster(hataId)
            }
        }
    }

    // ürün bulunamadıysa başka admin silmiş olabilir
    if (!yeniUrunMu && mevcutUrun == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            GeriBasligi(baslik = stringResource(R.string.admin_urun_duzenle), onGeriDon = onGeriDon)
            Text(
                text = stringResource(R.string.urun_bulunamadi),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        GeriBasligi(
            baslik = if (yeniUrunMu) stringResource(R.string.admin_yeni_urun)
                     else stringResource(R.string.admin_urun_duzenle),
            onGeriDon = onGeriDon
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // kategori kitap ya da kahve
            // FilterChip seçilebilen küçük etiket ikisinden biri seçili oluyor
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = kategori == KATEGORI_KITAP,
                    onClick = { kategori = KATEGORI_KITAP },
                    label = { Text(stringResource(R.string.kategori_kitap)) }
                )
                FilterChip(
                    selected = kategori == KATEGORI_KAHVE,
                    onClick = { kategori = KATEGORI_KAHVE; yazarHatasi = null },
                    label = { Text(stringResource(R.string.kategori_kahve)) }
                )
            }

            OutlinedTextField(
                value = ad,
                onValueChange = { ad = it; adHatasi = null },
                label = { Text(stringResource(R.string.urun_formu_ad)) },
                singleLine = true,
                isError = adHatasi != null,
                supportingText = { adHatasi?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            // yazar alanı sadece kitaplarda görünüyor
            if (kategori == KATEGORI_KITAP) {
                OutlinedTextField(
                    value = yazar,
                    onValueChange = { yazar = it; yazarHatasi = null },
                    label = { Text(stringResource(R.string.urun_formu_yazar)) },
                    singleLine = true,
                    isError = yazarHatasi != null,
                    supportingText = { yazarHatasi?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // minLines açıklama kutusu birkaç satır yüksekliğinde başlıyor
            OutlinedTextField(
                value = aciklama,
                onValueChange = { aciklama = it },
                label = { Text(stringResource(R.string.urun_formu_aciklama)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // fiyat ve adet yan yana klavye sadece rakamla açılıyor
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fiyat,
                    onValueChange = { fiyat = it; fiyatHatasi = null },
                    label = { Text(stringResource(R.string.urun_formu_fiyat)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = fiyatHatasi != null,
                    supportingText = { fiyatHatasi?.let { Text(it) } },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = adet,
                    onValueChange = { adet = it; adetHatasi = null },
                    label = { Text(stringResource(R.string.urun_formu_adet)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = adetHatasi != null,
                    supportingText = { adetHatasi?.let { Text(it) } },
                    modifier = Modifier.weight(1f)
                )
            }

            // satışta mı
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.admin_satista),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.urun_formu_satista_aciklama),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = satista, onCheckedChange = { satista = it; adetHatasi = null })
            }

            Spacer(Modifier.height(8.dp))

            // fotoğraf
            // fotoğraflar uygulamanın içinde UrunGorselleri.kt admin aralarından seçiyor
            // ilk kutu fotoğraf yok ona basınca fotoğraf kalkıyor
            Text(
                text = stringResource(R.string.urun_formu_fotograf),
                style = MaterialTheme.typography.titleMedium
            )
            // LazyRow yana kaydırılan liste
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FotografKutusu(secili = gorsel.isEmpty(), onClick = { gorsel = "" }) {
                        Text(
                            text = stringResource(R.string.urun_formu_fotograf_yok),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // urunGorselleri resim adı ve resmin kendisi
                for ((gorselAdi, resim) in urunGorselleri) {
                    item {
                        FotografKutusu(secili = gorsel == gorselAdi, onClick = { gorsel = gorselAdi }) {
                            Image(
                                painter = painterResource(resim),
                                contentDescription = gorselAdi,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { kaydet() },
                enabled = !kaydediliyor,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (kaydediliyor) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.kaydet))
                }
            }

            // sil butonu sadece var olan ürün düzenlenirken çıkıyor kırmızı çerçeveli
            if (!yeniUrunMu) {
                OutlinedButton(
                    onClick = { silmeSorusuAcik = true },
                    enabled = !kaydediliyor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.admin_urunu_sil))
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // silmeden önce emin misiniz sorusu
    if (silmeSorusuAcik) {
        AlertDialog(
            onDismissRequest = { silmeSorusuAcik = false },
            title = { Text(stringResource(R.string.admin_urunu_sil)) },
            text = { Text(stringResource(R.string.admin_urun_sil_soru, ad)) },
            confirmButton = {
                TextButton(onClick = {
                    silmeSorusuAcik = false
                    kaydediliyor = true
                    UrunDeposu.urunSil(urunId) { hataId ->
                        kaydediliyor = false
                        if (hataId == null) {
                            mesajGoster(R.string.toast_urun_silindi)
                            onGeriDon()
                        } else {
                            mesajGoster(hataId)
                        }
                    }
                }) {
                    Text(stringResource(R.string.sil), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { silmeSorusuAcik = false }) {
                    Text(stringResource(R.string.vazgec))
                }
            }
        )
    }
}

// fotoğraf seçicideki bir kutu seçiliyse kalın kahve çerçeve
@Composable
private fun FotografKutusu(
    secili: Boolean,
    onClick: () -> Unit,
    icerik: @Composable () -> Unit
) {
    val sekil = RoundedCornerShape(8.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(72.dp)
            .clip(sekil)
            .border(
                width = if (secili) 3.dp else 1.dp,
                color = if (secili) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = sekil
            )
            .clickable(onClick = onClick)
            .padding(if (secili) 3.dp else 1.dp)
    ) {
        icerik()
    }
}

