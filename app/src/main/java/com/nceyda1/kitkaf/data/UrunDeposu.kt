package com.nceyda1.kitkaf.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import java.text.Collator
import java.util.Locale

// ürünlerle ilgili firestore işleri burada ekranlar firestorea direkt gitmiyor buraya soruyor
object UrunDeposu {

    // firestoredaki urunler koleksiyonu
    private val urunlerKoleksiyonu = Firebase.firestore.collection("urunler")

    // firestoredan gelen bütün ürünler satıştan kaldırılanlar da var ekranlar kendisi ayıklıyor
    // liste değişince ekranlar kendiliğinden yenileniyor
    val urunler = mutableStateListOf<Urun>()

    // liste gelene kadar true bu sırada ekranda dönen yükleniyor simgesi çıkıyor
    var yukleniyor by mutableStateOf(true)
        private set

    // ürünler okunamadıysa hata mesajı sorun yoksa null
    var hataMetniId by mutableStateOf<Int?>(null)
        private set

    // dinlemeyi sonra bırakabilmek için saklıyorum
    private var dinleyici: ListenerRegistration? = null

    // ürünleri okuyup dinlemeye devam ediyor admin ürünü değiştirince ya da stok düşünce liste kendiliğinden güncelleniyor
    // giriş yaptıktan sonra çağırıyorum çünkü ürünleri sadece giriş yapanlar görebiliyor
    fun dinlemeyeBasla() {
        if (dinleyici != null) return // zaten dinliyoruz

        dinleyici = urunlerKoleksiyonu.addSnapshotListener { sonuc, hata ->
            // bu kısım ilk okumada ve her değişiklikte tekrar çalışıyor
            if (hata != null) {
                hataMetniId = firebaseHataMetni(hata)
                yukleniyor = false
                return@addSnapshotListener
            }

            val yeniListe = mutableListOf<Urun>()
            if (sonuc != null) {
                for (belge in sonuc.documents) {
                    // toObject belgeyi Urun a çeviriyor id yi de kendim ekliyorum
                    val urun = belge.toObject(Urun::class.java)
                    if (urun != null) {
                        urun.id = belge.id
                        yeniListe.add(urun)
                    }
                }
            }

            // ada göre sıralama Collator türkçe harfleri doğru sıraya koyuyor yoksa çay en sona düşüyordu
            val turkceSiralama = Collator.getInstance(Locale.forLanguageTag("tr"))
            yeniListe.sortWith { a, b -> turkceSiralama.compare(a.ad, b.ad) }

            urunler.clear()
            urunler.addAll(yeniListe)
            hataMetniId = null
            yukleniyor = false
        }
    }

    // çıkış yaparken dinlemeyi bırakıp listeyi temizliyor
    fun dinlemeyiBirak() {
        dinleyici?.remove()
        dinleyici = null
        urunler.clear()
        yukleniyor = true
        hataMetniId = null
    }

    // ürün detay ekranı için id den ürünü buluyor yoksa null
    fun urunBul(id: String): Urun? {
        return urunler.find { it.id == id }
    }

    // admin işlemleri bunlara sadece admin izinli

    // id boşsa yeni ürün firestore yeni id veriyor doluysa eski ürünün üstüne yazıyor
    fun urunKaydet(urun: Urun, sonuc: (hataMetniId: Int?) -> Unit) {
        val belge = if (urun.id.isEmpty()) urunlerKoleksiyonu.document() else urunlerKoleksiyonu.document(urun.id)
        val kaydedilecek = urun.copy(id = belge.id)
        belge.set(kaydedilecek)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    fun urunSil(urunId: String, sonuc: (hataMetniId: Int?) -> Unit) {
        urunlerKoleksiyonu.document(urunId).delete()
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // true satışa sunar false satıştan kaldırır
    fun satistaDegistir(urunId: String, satista: Boolean, sonuc: (hataMetniId: Int?) -> Unit) {
        urunlerKoleksiyonu.document(urunId).update("satista", satista)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // OrnekUrunler.kt deki 14 ürünü firestorea yazıyor
    // batch hepsini tek seferde gönderiyor ya hepsi yazılıyor ya hiçbiri
    fun ornekUrunleriYukle(sonuc: (hataMetniId: Int?) -> Unit) {
        val toplu = Firebase.firestore.batch()
        for (urun in ornekKitaplar + ornekKahveler) {
            toplu.set(urunlerKoleksiyonu.document(urun.id), urun)
        }
        toplu.commit()
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }
}
