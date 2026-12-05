package com.nceyda1.kitkaf.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.mutableStateListOf

// sepet telefonda tutuluyor firestorea sadece onaylanan sipariş gidiyor

data class SepetUrunu(
    // sipariş verilince hangi ürünün stoğu düşecek bilmek için
    val urunId: String,
    val ad: String,
    val fiyat: Double,
    // siparişlerim ekranında küçük fotoğrafı göstermek için
    @DrawableRes val gorsel: Int
)

object SepetDeposu {
    // mutableStateListOf ürün eklenince ya da çıkınca listeyi gösteren ekranlar kendiliğinden yenileniyor
    val urunler = mutableStateListOf<SepetUrunu>()

    // stok yetiyorsa sepete ekleyip true döndürüyor yetmiyorsa eklemiyor false döndürüyor
    fun urunEkle(urun: Urun): Boolean {
        if (sepettekiAdet(urun.id) >= urun.adet) {
            return false
        }
        urunler.add(SepetUrunu(urun.id, urun.sepetAdi(), urun.fiyat, gorselBul(urun.gorsel)))
        return true
    }

    // sepette bu üründen kaç tane var aynı ürün birden fazla eklenebiliyor
    fun sepettekiAdet(urunId: String): Int {
        return urunler.count { it.urunId == urunId }
    }

    fun toplamTutar(): Double {
        return urunler.sumOf { it.fiyat }
    }

    fun urunCikar(index: Int) {
        if (index in urunler.indices) {
            urunler.removeAt(index)
        }

    }
    fun sepetiTemizle(){
        urunler.clear()
    }
}
