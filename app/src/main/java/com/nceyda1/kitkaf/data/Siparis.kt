package com.nceyda1.kitkaf.data

import com.google.firebase.Timestamp

// firestoredaki siparisler koleksiyonundaki bir sipariş belgesi
// alanlar neden var ve varsayılan değerli Kullanici.kt de yazdım
data class Siparis(
    var id: String = "",
    var kullaniciId: String = "",        // siparişi veren kişinin id si
    var kullaniciAdSoyad: String = "",   // admin listesinde kim sipariş verdi görünsün diye
    var urunler: List<SiparisUrunu> = emptyList(),
    var toplam: Double = 0.0,
    var durum: String = DURUM_BEKLIYOR,  // bekliyor ya da onaylandi
    var tarih: Timestamp? = null
)

// siparişin içindeki bir ürün ad ve fiyatı sipariş anındaki haliyle kaydediyorum
// admin sonra fiyatı değiştirse de eski sipariş değişmesin diye
data class SiparisUrunu(
    var urunId: String = "",
    var ad: String = "",
    var fiyat: Double = 0.0
)

const val DURUM_BEKLIYOR = "bekliyor"
const val DURUM_ONAYLANDI = "onaylandi"
