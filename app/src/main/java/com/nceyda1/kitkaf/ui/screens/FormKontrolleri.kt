package com.nceyda1.kitkaf.ui.screens

import android.util.Patterns
import androidx.annotation.StringRes
import com.nceyda1.kitkaf.R

// giriş ve kayıt ekranının ortak kontrolleri ikisi de aynı kuralları kullansın diye burada
// sorun yoksa null döndürüyor varsa strings.xml deki hata mesajını
// her şey doğruysa ekran firebasee gidiyor

// firebase de en az 6 karakter şifre istiyor
const val EN_AZ_SIFRE_UZUNLUGU = 6

@StringRes
fun epostaKontrol(eposta: String): Int? {
    if (eposta.isEmpty()) { //empty bos mu dolu mu kontrol eden kod
        return R.string.hata_eposta_bos
    }
    if (!eposta.contains("@")) {
        return R.string.hata_eposta_et
    }
    if (!eposta.contains(".")) {
        return R.string.hata_eposta_nokta
    }
    // yukarıdakiler a@.com gibi hatalı adresleri yakalamıyor
    // Patterns.EMAIL_ADDRESS androidin hazır e-posta kontrolü adresin tamamına bakıyor
    if (!Patterns.EMAIL_ADDRESS.matcher(eposta).matches()) {
        return R.string.hata_eposta_gecersiz
    }
    return null
}

@StringRes
fun sifreKontrol(sifre: String): Int? {
    if (sifre.isEmpty()) {
        return R.string.hata_sifre_bos
    }
    if (sifre.length < EN_AZ_SIFRE_UZUNLUGU) {
        return R.string.hata_sifre_kisa
    }
    return null
}

// ad ve soyad ayrı kutularda ödevde ad ve soyad güncelleme ayrı geçiyor
@StringRes
fun adKontrol(ad: String): Int? {
    if (ad.isEmpty()) {
        return R.string.hata_ad_bos
    }
    return null
}

@StringRes
fun soyadKontrol(soyad: String): Int? {
    if (soyad.isEmpty()) {
        return R.string.hata_soyad_bos
    }
    return null
}
