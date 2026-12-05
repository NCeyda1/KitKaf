package com.nceyda1.kitkaf.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nceyda1.kitkaf.R

// birçok ekranda tekrar eden küçük parçalar

// en üstteki satır solda geri butonu yanında başlık
// geçmiş siparişler ve yönetim paneli ekranlarında kullanıyorum
@Composable
fun GeriBasligi(baslik: String, onGeriDon: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onGeriDon) {
            Icon(painterResource(R.drawable.ic_geri), contentDescription = stringResource(R.string.geri))
        }
        Text(
            text = baslik,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// ekranın ortasında yükleniyor simgesi ya da mesaj göstermek için
@Composable
fun OrtadaYazi(icerik: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icerik()
    }
}
