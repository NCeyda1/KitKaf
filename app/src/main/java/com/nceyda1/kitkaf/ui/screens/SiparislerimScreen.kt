package com.nceyda1.kitkaf.ui.screens

// siparişlerim sekmesi yani sepet

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.SepetDeposu
import com.nceyda1.kitkaf.data.SiparisDeposu
import com.nceyda1.kitkaf.ui.theme.KitKafTheme

@Composable
fun SiparislerimScreen(
    // geçmiş siparişlerim butonu geçişi AnasayfaActivityScreen yapıyor
    onGecmisSiparislerTiklandi: () -> Unit
) {
    val context = LocalContext.current
    // strings.xml deki yazıları okumak için
    val resources = LocalResources.current

    // sepete ürün eklenip çıkınca bu ekran kendiliğinden yenileniyor
    val urunler = SepetDeposu.urunler

    // sipariş yazılırken true buton kapanıyor iki kere sipariş verilmesin diye
    var siparisVeriliyor by remember { mutableStateOf(false) }

    // başlık üstte liste ortada toplam ve buton altta
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp) // kenarlardan 16dp boşluk
    ) {
        Text(
            text = stringResource(R.string.siparislerim_baslik),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // önceki siparişler ve durumları ayrı ekranda
        TextButton(
            onClick = onGecmisSiparislerTiklandi,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(stringResource(R.string.siparis_gecmisi_butonu))
        }

        Spacer(Modifier.height(8.dp))

        // beyaz liste kutusu weight(1f) kalan yüksekliği kaplıyor
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // ekran açıldığında sepetteki ürünleri listele
            if (urunler.isEmpty()) {
                // sepet boşsa mesaj
                // Box ve Alignment.Center yazı kutunun tam ortasında duruyor
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.sepet_bos),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // itemsIndexed sepetteki her ürün için bir satır index çıkarırken lazım
                LazyColumn(modifier = Modifier.padding(horizontal = 12.dp)) {
                    itemsIndexed(urunler) { index, urun ->
                        // bir ürün satırı yan yana
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // ürünün küçük fotoğrafı
                            Image(
                                painter = painterResource(urun.gorsel),
                                contentDescription = null, // ürünün adı hemen yanında yazıyor
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )

                            Spacer(Modifier.width(12.dp))

                            // ürün adı ve fiyatı
                            Text(
                                text = stringResource(R.string.sepet_satiri, index + 1, urun.ad, urun.fiyat.toString()),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            // ürünü sepetten çıkarma butonu
                            Button(
                                onClick = {
                                    SepetDeposu.urunCikar(index)
                                    // liste değişince ekran kendini yeniliyor
                                },
                                // kırmızı çıkar butonu temanın error rengi
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            ) {
                                Text(stringResource(R.string.cikar))
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // toplam tutar sağa yaslı kalın
        Text(
            text = stringResource(R.string.toplam, SepetDeposu.toplamTutar().toString()),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        // siparişi onayla butonu
        Button(
            // siparişi onayla butonuna tıklanınca
            onClick = {
                // sipariş firestorea yazılıyor ve stok düşüyor SiparisDeposu yapıyor
                // başarılı olursa sepeti de o temizliyor
                siparisVeriliyor = true
                SiparisDeposu.siparisVer { hataMetniId ->
                    siparisVeriliyor = false
                    if (hataMetniId == null) {
                        Toast.makeText(context, resources.getString(R.string.toast_siparis_alindi), Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                    }
                }
            },
            // sepet boşken buton gri basılmıyor
            // sepete ürün eklenince kendiliğinden açılıyor
            enabled = urunler.isNotEmpty() && !siparisVeriliyor,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            // sipariş yazılırken yazı yerine dönen yükleniyor simgesi
            if (siparisVeriliyor) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text(
                    text = stringResource(R.string.siparisi_onayla),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SiparislerimScreenPreview() {
    KitKafTheme {
        SiparislerimScreen(onGecmisSiparislerTiklandi = {})
    }
}
