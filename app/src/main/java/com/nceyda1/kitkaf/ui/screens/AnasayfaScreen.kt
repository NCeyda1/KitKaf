package com.nceyda1.kitkaf.ui.screens

// anasayfa sekmesi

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
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.HesapDeposu
import com.nceyda1.kitkaf.data.ROL_ADMIN
import com.nceyda1.kitkaf.ui.theme.KitKafTheme

@Composable
fun AnasayfaScreen(
    // kitap ve kahve butonlarına basılınca sekmeyi AnasayfaActivityScreen değiştiriyor
    onKitapKiralamaTiklandi: () -> Unit,
    onKahveSiparisTiklandi: () -> Unit,
    // yönetim paneli kartı sadece admin görüyor
    onYonetimPaneliTiklandi: () -> Unit
) {
    // giriş yapan kişinin adı bilgiler gelmediyse boş yüklenince ekran kendiliğinden yenileniyor
    val ad = HesapDeposu.aktifKullanici?.ad ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            // ad biliniyorsa hoş geldin ayşe bilinmiyorsa hoş geldiniz
            text = if (ad.isNotBlank()) stringResource(R.string.anasayfa_hos_geldin_isim, ad)
                   else stringResource(R.string.anasayfa_hos_geldiniz),
            style = MaterialTheme.typography.headlineSmall,
            // başlık yarı kalın
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )


        Spacer(Modifier.height(32.dp))

        //tıklanabilir buton veya alanları bu kısma tanımlayabiliriz
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // kitap kiralama butonu
            AnasayfaKisayolu(
                ikon = R.drawable.baseline_menu_book_24,
                yazi = stringResource(R.string.anasayfa_kitap_kiralama),
                onClick = onKitapKiralamaTiklandi,
                modifier = Modifier.weight(1f)
            )
            // kahve sipariş et butonu
            AnasayfaKisayolu(
                ikon = R.drawable.ic_coffee,
                yazi = stringResource(R.string.anasayfa_kahve_siparis),
                onClick = onKahveSiparisTiklandi,
                modifier = Modifier.weight(1f)
            )
        }

        // sadece rolü admin olana görünen yönetim paneli kartı
        if (HesapDeposu.aktifKullanici?.rol == ROL_ADMIN) {
            Spacer(Modifier.height(16.dp))
            ElevatedCard(onClick = onYonetimPaneliTiklandi, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_yonetim),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.admin_panel_baslik),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.admin_panel_kart_aciklama),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// anasayfadaki büyük ikonlu kart ikon ve altında yazı
@Composable
private fun AnasayfaKisayolu(
    @DrawableRes ikon: Int,
    yazi: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(ikon),
                contentDescription = null, // yazı zaten altında
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(text = yazi, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AnasayfaScreenPreview() {
    KitKafTheme {
        AnasayfaScreen(onKitapKiralamaTiklandi = {}, onKahveSiparisTiklandi = {}, onYonetimPaneliTiklandi = {})
    }
}
