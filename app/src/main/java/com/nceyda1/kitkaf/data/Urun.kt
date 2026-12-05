package com.nceyda1.kitkaf.data

// kitaplar ve kahve ekranındaki bir ürünün bilgileri
// ürünler firestoredaki urunler koleksiyonunda duruyor admin uygulamadan ekleyip değiştirebiliyor
// alanlar neden var ve varsayılan değerli Kullanici.kt de yazdım
data class Urun(
    var id: String = "",         // firestoredaki belge adı mesela suc-ve-ceza
    var ad: String = "",         // kartta görünen ad
    var yazar: String = "",      // sadece kitaplarda dolu
    var aciklama: String = "",   // ürün detayda görünen açıklama
    var kategori: String = KATEGORI_KITAP, // kitap ya da kahve
    var fiyat: Double = 0.0,
    var adet: Int = 0,           // stok kaç tane kaldı
    var satista: Boolean = true, // admin satıştan kaldırırsa false olur kullanıcılar görmez
    var gorsel: String = ""      // resmin adı mesela img_2 UrunGorselleri.kt ye bak
) {
    // kartta adın altındaki küçük yazı kitapta yazar kahvede açıklama
    fun altYazi(): String = if (kategori == KATEGORI_KITAP) yazar else aciklama

    // sepette görünen ad kitapsa sonuna (Kiralama) ekleniyor
    fun sepetAdi(): String = if (kategori == KATEGORI_KITAP) "$ad (Kiralama)" else ad

    fun tukendiMi(): Boolean = adet <= 0
}

const val KATEGORI_KITAP = "kitap"
const val KATEGORI_KAHVE = "kahve"
