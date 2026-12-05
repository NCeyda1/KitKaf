package com.nceyda1.kitkaf.ui.screens

// kayıt ekranı

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nceyda1.kitkaf.R
import com.nceyda1.kitkaf.data.HesapDeposu
import com.nceyda1.kitkaf.ui.theme.KitKafTheme

@Composable
fun KayitScreen(
    // giriş ekranına dönmek için geçişi KitKafNavHost yapıyor
    onGiriseDon: () -> Unit
) {
    val context = LocalContext.current
    // strings.xml deki yazıları okumak için
    val resources = LocalResources.current

    // kutulara yazılanları burada tutuyorum
    var adMetni by remember { mutableStateOf("") }
    var soyadMetni by remember { mutableStateOf("") }
    var epostaMetni by remember { mutableStateOf("") }
    var sifreMetni by remember { mutableStateOf("") }

    // firebaseden cevap beklerken true buton iki kere basılmasın diye kapanıyor
    var yukleniyor by remember { mutableStateOf(false) }

    // her kutunun kendi hata yazısı null ise hata yok
    var adHatasi by remember { mutableStateOf<String?>(null) }
    var soyadHatasi by remember { mutableStateOf<String?>(null) }
    var epostaHatasi by remember { mutableStateOf<String?>(null) }
    var sifreHatasi by remember { mutableStateOf<String?>(null) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp), // kenarlardan 24dp boşluk
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            // başlık
            Text(
                text = stringResource(R.string.kayit_baslik),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.kayit_alt_baslik),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(32.dp))

            // ad soyad girdisi
            OutlinedTextField(
                value = adMetni,
                onValueChange = {
                    adMetni = it
                    adHatasi = null // yazmaya başlayınca hata kalkıyor
                },
                label = { Text(stringResource(R.string.kayit_ad_ipucu)) },
                singleLine = true,
                isError = adHatasi != null,
                supportingText = { adHatasi?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = soyadMetni,
                onValueChange = {
                    soyadMetni = it
                    soyadHatasi = null
                },
                label = { Text(stringResource(R.string.kayit_soyad_ipucu)) },
                singleLine = true,
                isError = soyadHatasi != null,
                supportingText = { soyadHatasi?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // e-posta girdisi
            OutlinedTextField(
                value = epostaMetni,
                onValueChange = {
                    epostaMetni = it
                    epostaHatasi = null
                },
                label = { Text(stringResource(R.string.kayit_eposta_ipucu)) },
                singleLine = true,
                isError = epostaHatasi != null,
                supportingText = { epostaHatasi?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // şifre girdisi
            OutlinedTextField(
                value = sifreMetni,
                onValueChange = {
                    sifreMetni = it
                    sifreHatasi = null
                },
                label = { Text(stringResource(R.string.kayit_sifre_ipucu)) },
                singleLine = true,
                isError = sifreHatasi != null,
                supportingText = { sifreHatasi?.let { Text(it) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            // kayıt ol butonu
            Button(
                onClick = {
                    val ad = adMetni.trim()
                    val soyad = soyadMetni.trim()
                    val eposta = epostaMetni.trim()
                    // şifreye trim yapmıyorum boşluk da şifrenin parçası olabilir
                    val sifre = sifreMetni

                    // boş alan kontrolü
                    // giriş ekranıyla aynı kurallar FormKontrolleri.kt de her hata kendi kutusunun altında çıkıyor
                    val adHataKodu = adKontrol(ad)
                    val soyadHataKodu = soyadKontrol(soyad)
                    val epostaHataKodu = epostaKontrol(eposta)
                    val sifreHataKodu = sifreKontrol(sifre)

                    adHatasi = if (adHataKodu != null) resources.getString(adHataKodu) else null
                    soyadHatasi = if (soyadHataKodu != null) resources.getString(soyadHataKodu) else null
                    epostaHatasi = if (epostaHataKodu != null) resources.getString(epostaHataKodu) else null
                    sifreHatasi = if (sifreHataKodu != null) resources.getString(sifreHataKodu) else null

                    // bir hata varsa kayıt kısmı hiç çalışmıyor
                    if (adHataKodu != null || soyadHataKodu != null || epostaHataKodu != null || sifreHataKodu != null) {
                    } else {
                        // hesabı HesapDeposu açıyor cevap gelince süslü parantezin içi çalışıyor
                        // hataMetniId null ise kayıt başarılı
                        yukleniyor = true
                        HesapDeposu.kayitOl(ad, soyad, eposta, sifre) { hataMetniId ->
                            yukleniyor = false
                            if (hataMetniId == null) {
                                Toast.makeText(context, resources.getString(R.string.toast_kayit_basarili), Toast.LENGTH_LONG).show()

                                // giriş ekranına yönlendir
                                onGiriseDon()
                            } else {
                                Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                // cevap beklerken butona tekrar basılamıyor
                enabled = !yukleniyor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                // beklerken yazı yerine dönen yükleniyor simgesi çıkıyor
                if (yukleniyor) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.kayit_tamamla), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(8.dp))

            // giriş ekranına dönüş butonu
            // zaten hesabın var mı giriş yap yazısına tıklanırsa
            TextButton(
                onClick = {
                    onGiriseDon() // mevcut kayıt ekranını kapatıp alttaki giriş ekranına döner
                }
            ) {
                Text(stringResource(R.string.kayit_girise_don), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun KayitScreenPreview() {
    KitKafTheme {
        KayitScreen(onGiriseDon = {})
    }
}
