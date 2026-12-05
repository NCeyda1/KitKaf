package com.nceyda1.kitkaf.ui.components

import android.content.Context
import android.content.res.Resources
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.SepetDeposu
import com.nceyda1.kitkaf.data.Urun
import com.nceyda1.kitkaf.ui.theme.KitKafTheme

// bir ürün kartı kitap ya da kahve
// solda resim ortada ad yazar fiyat sağda sepet butonu bir kere yazıp her ürün için çağırıyorum
@Composable
fun UrunKarti(
    @DrawableRes gorsel: Int,
    ad: String,
    altYazi: String,
    fiyatYazisi: String,
    onSepeteEkle: () -> Unit,
    // karta dokununca ürün detay açılıyor
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // stok bittiyse fiyat yerine tükendi yazıyor sepet butonu basılmıyor
    tukendi: Boolean = false
) {
    // ElevatedCard gölgeli kart
    // onClick verince kartın her yeri tıklanabiliyor
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        // Row içindekileri yan yana diziyor
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically // dikeyde ortalıyor
        ) {
            // ürün resmi kutuyu dolduracak şekilde kırpılıyor
            Image(
                painter = painterResource(gorsel),
                contentDescription = ad,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(80.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            // Column alt alta diziyor weight(1f) kalan boşluğu dolduruyor
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = ad,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = altYazi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                if (tukendi) {
                    Text(
                        text = stringResource(R.string.urun_tukendi),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text(
                        text = fiyatYazisi,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // sepete ekle butonu kahve rengi
            FilledIconButton(
                onClick = onSepeteEkle,
                enabled = !tukendi, // stok yoksa basılmıyor gri görünüyor
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_sepet),
                    contentDescription = stringResource(R.string.sepete_ekle)
                )
            }
        }
    }
}

// kitaplar kahve ve ürün detaydaki sepete ekle butonları bunu kullanıyor
// sepete eklemeyi deniyor sonucu toast ile gösteriyor
fun sepeteEkleVeBildir(context: Context, resources: Resources, urun: Urun) {
    val eklendi = SepetDeposu.urunEkle(urun)
    val mesaj = if (eklendi) {
        resources.getString(R.string.toast_sepete_eklendi, urun.ad)
    } else {
        resources.getString(R.string.toast_stok_yetersiz)
    }
    Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
}

@Preview(showBackground = true)
@Composable
fun UrunKartiPreview() {
    KitKafTheme {
        UrunKarti(
            gorsel = R.drawable.img_8,
            ad = "Latte",
            altYazi = "Espresso ve  sıcak süt",
            fiyatYazisi = "95 ₺",
            onSepeteEkle = {},
            onClick = {}
        )
    }
}
