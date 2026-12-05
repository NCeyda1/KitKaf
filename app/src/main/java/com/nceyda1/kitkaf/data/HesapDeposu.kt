package com.nceyda1.kitkaf.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.nceyda1.kitkaf.R

// kayıt giriş çıkış ve profil işleri burada ekranlar firebasee direkt gitmiyor buraya soruyor
// authentication e-posta ve şifreyi tutuyor firestore da ad soyad rol gibi bilgileri kullanicilar koleksiyonunda
// firebase internete gidip geldiği için cevap hemen gelmiyor iş bitince sonuc çağrılıyor
// sonuc null ise başarılı değilse strings.xml deki hata mesajı
object HesapDeposu {

    // useAppLanguage şifre sıfırlama gibi mailler telefonun dilinde türkçe gelsin diye
    private val auth = Firebase.auth.apply { useAppLanguage() }

    // firestoredaki kullanicilar koleksiyonu
    private val kullanicilar = Firebase.firestore.collection("kullanicilar")

    // giriş yapan kişinin bilgileri giriş yoksa null
    // değişince bunu gösteren ekranlar kendiliğinden yenileniyor mesela hoş geldin yazısı
    // private set sadece bu dosya değiştirebilsin ekranlar sadece okusun diye
    var aktifKullanici by mutableStateOf<Kullanici?>(null)
        private set

    // daha önce giriş yapılmış mı firebase telefonda hatırlıyor
    fun girisYapildiMi(): Boolean = auth.currentUser != null

    // giriş yapan kişinin id si giriş yoksa null
    fun kullaniciId(): String? = auth.currentUser?.uid

    fun kayitOl(ad: String, soyad: String, eposta: String, sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        auth.createUserWithEmailAndPassword(eposta, sifre)
            .addOnSuccessListener { kayit ->
                val uid = kayit.user?.uid ?: ""
                val yeniKullanici = Kullanici(
                    id = uid,
                    ad = ad,
                    soyad = soyad,
                    eposta = eposta,
                    kayitTarihi = Timestamp.now()
                )
                // bilgileri kullanicilar/{uid} belgesine yazıyorum belge adı kullanıcının id si
                kullanicilar.document(uid).set(yeniKullanici)
                    .addOnCompleteListener {
                        // belge yazılamasa da hesap açılmış oluyor o zaman ilk girişte bilgileriYukle oluşturuyor

                        // firebase kayıttan sonra otomatik giriş yapıyor kullanıcı girişe dönüp kendi girsin diye çıkış yaptırıyorum
                        auth.signOut()
                        sonuc(null)
                    }
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    fun girisYap(eposta: String, sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        auth.signInWithEmailAndPassword(eposta, sifre)
            // şifre doğruysa bilgileri okuyor hesap dondurulmuş ya da silinmiş mi ona da orada bakıyor
            .addOnSuccessListener { bilgileriYukle(sonuc) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // kişinin bilgilerini okuyup aktifKullanici ya koyuyor girişte ve uygulama giriş yapılmış açılınca çağrılıyor
    // hesap silinmiş dondurulmuş ya da okunamadıysa çıkış yaptırıyor
    fun bilgileriYukle(sonuc: (hataMetniId: Int?) -> Unit) {
        val firebaseKullanicisi = auth.currentUser
        if (firebaseKullanicisi == null) {
            sonuc(R.string.hata_bilinmeyen)
            return
        }
        val belgeAdresi = kullanicilar.document(firebaseKullanicisi.uid)

        belgeAdresi.get()
            .addOnSuccessListener { belge ->
                // toObject belgeyi Kullanici ya çeviriyor belge yoksa null
                val bilgiler = belge.toObject(Kullanici::class.java)

                if (bilgiler == null) {
                    // hesap var ama belge yok kayıtta yazılamamış boş adla oluşturuyorum adını profilden düzeltebilir
                    val yeniKullanici = Kullanici(
                        id = firebaseKullanicisi.uid,
                        eposta = firebaseKullanicisi.email ?: "",
                        kayitTarihi = Timestamp.now()
                    )
                    belgeAdresi.set(yeniKullanici)
                        .addOnSuccessListener {
                            aktifKullanici = yeniKullanici
                            sonuc(null)
                        }
                        .addOnFailureListener { hata ->
                            cikisYap()
                            sonuc(firebaseHataMetni(hata))
                        }
                } else if (bilgiler.silindi) {
                    cikisYap()
                    sonuc(R.string.hata_hesap_silindi)
                } else if (bilgiler.donduruldu) {
                    cikisYap()
                    sonuc(R.string.hata_hesap_donduruldu)
                } else {
                    // e-posta profilden değiştiyse firestoredaki eski kaldıysa burada güncelliyorum
                    val guncelEposta = firebaseKullanicisi.email
                    if (guncelEposta != null && guncelEposta != bilgiler.eposta) {
                        bilgiler.eposta = guncelEposta
                        belgeAdresi.update("eposta", guncelEposta)
                    }
                    // bazı kayıtlarda id boş olabiliyor belge adıyla dolduruyorum
                    bilgiler.id = firebaseKullanicisi.uid
                    aktifKullanici = bilgiler

                    if (!bilgiler.aktif) {
                        // üyeliği kendi pasifleştirmiş çıkış yaptırmıyorum giriş ekranı hesabı tekrar açmak ister misin diye soruyor
                        sonuc(R.string.hesap_pasif_soru)
                    } else {
                        sonuc(null)
                    }
                }
            }
            .addOnFailureListener { hata ->
                cikisYap()
                sonuc(firebaseHataMetni(hata))
            }
    }

    // profil işlemleri ProfilScreen kullanıyor

    // ad soyadı güncelliyor
    fun adSoyadGuncelle(ad: String, soyad: String, sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = kullaniciId() ?: return sonuc(R.string.hata_bilinmeyen)
        // update sadece verilen alanları değiştiriyor rol eposta falan aynı kalıyor
        kullanicilar.document(uid).update("ad", ad, "soyad", soyad)
            .addOnSuccessListener {
                // copy ad soyadı değişmiş kopyası ekran bunu görünce yenileniyor
                aktifKullanici = aktifKullanici?.copy(ad = ad, soyad = soyad)
                sonuc(null)
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // e-posta değiştirme önce şifreyi tekrar soruyor sonra yeni adrese doğrulama maili gidiyor
    // linke tıklanınca adres değişiyor firebase çıkış yaptırıyor yeni mail ile tekrar giriş yapılıyor
    fun epostaDegistir(yeniEposta: String, sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        yenidenDogrula(sifre) { hataId ->
            if (hataId != null) {
                sonuc(hataId)
            } else {
                auth.currentUser!!.verifyBeforeUpdateEmail(yeniEposta)
                    .addOnSuccessListener { sonuc(null) }
                    .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
            }
        }
    }

    // önce eski şifreyi kontrol ediyor sonra yenisini kaydediyor
    fun sifreDegistir(eskiSifre: String, yeniSifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        yenidenDogrula(eskiSifre) { hataId ->
            if (hataId != null) {
                sonuc(hataId)
            } else {
                auth.currentUser!!.updatePassword(yeniSifre)
                    .addOnSuccessListener { sonuc(null) }
                    .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
            }
        }
    }

    // şifre sıfırlama maili gönderiyor şifremi unuttum ve profildeki buton kullanıyor
    // adres kayıtlı olmasa da gönderildi diyor kimin üye olduğu anlaşılmasın diye
    fun sifreSifirlamaGonder(eposta: String, sonuc: (hataMetniId: Int?) -> Unit) {
        auth.sendPasswordResetEmail(eposta)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // üyeliği geçici kapatıyor aktif false olup çıkış yapılıyor tekrar girince hesabı açmak ister misin diye soruyor
    fun uyeligiPasiflestir(sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = kullaniciId() ?: return sonuc(R.string.hata_bilinmeyen)
        kullanicilar.document(uid).update("aktif", false)
            .addOnSuccessListener {
                cikisYap()
                sonuc(null)
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // girişte evet hesabımı aç denince pasif hesabı tekrar açıyor
    fun hesabiEtkinlestir(sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = kullaniciId() ?: return sonuc(R.string.hata_bilinmeyen)
        kullanicilar.document(uid).update("aktif", true)
            .addOnSuccessListener {
                aktifKullanici = aktifKullanici?.copy(aktif = true)
                sonuc(null)
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // e-posta ve şifre değiştirmeden önce firebase şifreyi tekrar istiyor
    private fun yenidenDogrula(sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        val kullanici = auth.currentUser
        val eposta = kullanici?.email
        if (kullanici == null || eposta == null) {
            sonuc(R.string.hata_bilinmeyen)
            return
        }
        val kimlik = EmailAuthProvider.getCredential(eposta, sifre)
        kullanici.reauthenticate(kimlik)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata ->
                // burada yanlış şifre şu anki şifre yanlış demek
                if (hata is FirebaseAuthInvalidCredentialsException) {
                    sonuc(R.string.hata_mevcut_sifre_yanlis)
                } else {
                    sonuc(firebaseHataMetni(hata))
                }
            }
    }

    fun cikisYap() {
        // önce dinlemeleri bırakıyorum çıkış yapınca firestore okumaya izin vermiyor hata veriyordu
        UrunDeposu.dinlemeyiBirak()
        SiparisDeposu.dinlemeyiBirak()
        KullaniciDeposu.dinlemeyiBirak()
        auth.signOut()
        aktifKullanici = null
        // başka biri giriş yaparsa öncekinin sepetini görmesin
        SepetDeposu.sepetiTemizle()
    }
}
