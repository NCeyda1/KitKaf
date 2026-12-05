package com.nceyda1.kitkaf.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import com.nceyda1.kitkaf.R

// sipariş verirken stok yetmezse bu hatayı atıyorum aşağıda siparisVer de kullanılıyor
class StokYetersizHatasi : Exception()

// siparişlerle ilgili firestore işleri
object SiparisDeposu {

    private val siparislerKoleksiyonu = Firebase.firestore.collection("siparisler")
    private val urunlerKoleksiyonu = Firebase.firestore.collection("urunler")

    // giriş yapan kişinin kendi siparişleri en yenisi üstte
    val siparislerim = mutableStateListOf<Siparis>()

    var yukleniyor by mutableStateOf(true)
        private set

    var hataMetniId by mutableStateOf<Int?>(null)
        private set

    private var dinleyici: ListenerRegistration? = null

    // admin için bütün siparişler
    val tumSiparisler = mutableStateListOf<Siparis>()
    var tumSiparislerYukleniyor by mutableStateOf(true)
        private set
    private var tumSiparislerDinleyici: ListenerRegistration? = null

    // sepetteki ürünlerle sipariş veriyor stokları düşürüp siparişi firestorea yazıyor
    // runTransaction içindekiler tek iş gibi yapılıyor ya hepsi olur ya hiçbiri
    // mesela son kitabı aynı anda iki kişi alırsa biri geri çevriliyor stok eksiye düşmüyor
    fun siparisVer(sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = HesapDeposu.kullaniciId()
        if (uid == null || SepetDeposu.urunler.isEmpty()) {
            sonuc(R.string.hata_bilinmeyen)
            return
        }

        // sepetin o anki kopyası işlem sürerken sepet değişse de bu değişmiyor
        val sepet = SepetDeposu.urunler.toList()

        // sepette her üründen kaç tane var mesela simyaci 2 latte 1
        val istenenAdetler = mutableMapOf<String, Int>()
        for (sepetUrunu in sepet) {
            val simdiki = istenenAdetler[sepetUrunu.urunId] ?: 0
            istenenAdetler[sepetUrunu.urunId] = simdiki + 1
        }

        // yeni sipariş belgesi document() rastgele bir id veriyor
        val yeniBelge = siparislerKoleksiyonu.document()
        val kullanici = HesapDeposu.aktifKullanici
        val siparisUrunleri = mutableListOf<SiparisUrunu>()
        for (sepetUrunu in sepet) {
            siparisUrunleri.add(SiparisUrunu(sepetUrunu.urunId, sepetUrunu.ad, sepetUrunu.fiyat))
        }
        val siparis = Siparis(
            id = yeniBelge.id,
            kullaniciId = uid,
            kullaniciAdSoyad = "${kullanici?.ad ?: ""} ${kullanici?.soyad ?: ""}".trim(),
            urunler = siparisUrunleri,
            toplam = SepetDeposu.toplamTutar(),
            durum = DURUM_BEKLIYOR,
            tarih = Timestamp.now()
        )

        Firebase.firestore.runTransaction { islem ->
            // önce her ürünün güncel stoğunu okuyorum burada önce okuma sonra yazma yapılmalı
            val guncelStoklar = mutableMapOf<String, Long>()
            for (urunId in istenenAdetler.keys) {
                val urunBelgesi = islem.get(urunlerKoleksiyonu.document(urunId))
                val stok = urunBelgesi.getLong("adet") ?: 0
                if (stok < istenenAdetler.getValue(urunId)) {
                    // stok yetmiyor işlem duruyor hiçbir şey yazılmıyor
                    throw StokYetersizHatasi()
                }
                guncelStoklar[urunId] = stok
            }

            // stokları düşürüyorum kurallar kullanıcıya üründe sadece adet alanını azaltma izni veriyor
            for (urunId in guncelStoklar.keys) {
                val yeniStok = guncelStoklar.getValue(urunId) - istenenAdetler.getValue(urunId)
                islem.update(urunlerKoleksiyonu.document(urunId), "adet", yeniStok)
            }

            // sonra siparişi yazıyorum
            islem.set(yeniBelge, siparis)

            null // bir şey döndürmesi gerekiyor döndürecek bir şey yok
        }
            .addOnSuccessListener {
                SepetDeposu.sepetiTemizle()
                sonuc(null)
            }
            .addOnFailureListener { hata ->
                if (hata is StokYetersizHatasi || hata.cause is StokYetersizHatasi) {
                    sonuc(R.string.hata_siparis_stok_yetersiz)
                } else {
                    sonuc(firebaseHataMetni(hata))
                }
            }
    }

    // giriş yapan kişinin siparişlerini dinliyor admin onaylayınca burada da kendiliğinden onaylandı oluyor
    fun dinlemeyeBasla() {
        if (dinleyici != null) return
        val uid = HesapDeposu.kullaniciId() ?: return

        // whereEqualTo sadece bu kişinin siparişlerini getiriyor kurallar başkasınınkini okumaya izin vermiyor
        dinleyici = siparislerKoleksiyonu
            .whereEqualTo("kullaniciId", uid)
            .addSnapshotListener { sonuc, hata ->
                if (hata != null) {
                    hataMetniId = firebaseHataMetni(hata)
                    yukleniyor = false
                    return@addSnapshotListener
                }

                val yeniListe = mutableListOf<Siparis>()
                if (sonuc != null) {
                    for (belge in sonuc.documents) {
                        val siparis = belge.toObject(Siparis::class.java)
                        if (siparis != null) {
                            siparis.id = belge.id
                            yeniListe.add(siparis)
                        }
                    }
                }
                // en yeni sipariş en üstte
                yeniListe.sortByDescending { it.tarih?.seconds ?: 0 }

                siparislerim.clear()
                siparislerim.addAll(yeniListe)
                hataMetniId = null
                yukleniyor = false
            }
    }

    // admin için bütün siparişleri dinliyor buna sadece admin izinli
    fun tumSiparisleriDinle() {
        if (tumSiparislerDinleyici != null) return
        tumSiparislerDinleyici = siparislerKoleksiyonu.addSnapshotListener { sonuc, hata ->
            if (hata != null) {
                hataMetniId = firebaseHataMetni(hata)
                tumSiparislerYukleniyor = false
                return@addSnapshotListener
            }
            val yeniListe = mutableListOf<Siparis>()
            if (sonuc != null) {
                for (belge in sonuc.documents) {
                    val siparis = belge.toObject(Siparis::class.java)
                    if (siparis != null) {
                        siparis.id = belge.id
                        yeniListe.add(siparis)
                    }
                }
            }
            yeniListe.sortByDescending { it.tarih?.seconds ?: 0 }
            tumSiparisler.clear()
            tumSiparisler.addAll(yeniListe)
            tumSiparislerYukleniyor = false
        }
    }

    // admin siparişi onaylıyor durum bekliyordan onaylandiya geçiyor
    fun siparisOnayla(siparisId: String, sonuc: (hataMetniId: Int?) -> Unit) {
        siparislerKoleksiyonu.document(siparisId).update("durum", DURUM_ONAYLANDI)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // çıkış yaparken çağırıyorum
    fun dinlemeyiBirak() {
        dinleyici?.remove()
        dinleyici = null
        siparislerim.clear()
        yukleniyor = true
        hataMetniId = null

        tumSiparislerDinleyici?.remove()
        tumSiparislerDinleyici = null
        tumSiparisler.clear()
        tumSiparislerYukleniyor = true
    }
}
