package com.nceyda1.kitkaf.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// ödevde en az iki web api istendiği için iki tane kullandım
// open library kitabın sayfa sayısı ilk yayın yılı baskı sayısı okur puanı ürün detayda sadece kitaplarda çıkıyor
// frankfurter güncel döviz kurları kahve ekranında fiyatın dolar ve euro karşılığı için
// ikisi de ücretsiz api key istemiyor cevap json geliyor org.json ile okuyorum

// open libraryden gelen kitap bilgileri bilgi yoksa null
data class KitapBilgisi(
    val kayittakiAd: String?,   // open librarydeki adı yabancı kitaplarda genelde orijinal adı
    val ilkYayinYili: Int?,
    val sayfaSayisi: Int?,
    val baskiSayisi: Int?,
    val okurPuani: Double?      // 5 üzerinden
)

// 1 dolar ve 1 euro kaç lira
data class DovizKurlari(
    val dolarKac: Double,
    val euroKac: Double,
    val tarih: String           // kurun tarihi
)

object WebApiDeposu {

    // kurları bir kere alıp burada saklıyorum her seferinde internete gitmesin diye
    // kurlar gelince kahve ekranı kendiliğinden yenileniyor
    var dovizKurlari by mutableStateOf<DovizKurlari?>(null)
        private set

    // kitap bilgilerini de bir kere alınca ürün id siyle saklıyorum
    private val kitapBilgileri = mutableMapOf<String, KitapBilgisi>()

    // open library kitap bilgisi

    // suspend cevap gelene kadar bekliyor ama ekranı dondurmuyor ekranda LaunchedEffect içinden çağırıyorum
    // internet yoksa ya da kitap bulunamazsa null döndürüyor
    suspend fun kitapBilgisiGetir(urun: Urun): KitapBilgisi? {
        val kayitli = kitapBilgileri[urun.id]
        if (kayitli != null) return kayitli

        // Dispatchers.IO içindekiler arka planda çalışıyor android internet işini ana yerde yaptırmıyor çöküyor
        return withContext(Dispatchers.IO) {
            try {
                // kitabın adı ve yazarıyla arıyorum URLEncoder boşlukları ve türkçe harfleri adrese uygun yapıyor
                val arama = URLEncoder.encode("${urun.ad} ${urun.yazar}", "UTF-8")
                val adres = "https://openlibrary.org/search.json?q=$arama&limit=1" +
                    "&fields=title,first_publish_year,number_of_pages_median,edition_count,ratings_average"
                val cevap = JSONObject(internettenOku(adres))

                // cevap böyle geliyor { "numFound": 5, "docs": [ { "title": "O Alquimista", ... } ] }
                val sonuclar = cevap.getJSONArray("docs")
                if (sonuclar.length() == 0) {
                    null // kitap bulunamadı
                } else {
                    val kitap = sonuclar.getJSONObject(0)
                    val bilgi = KitapBilgisi(
                        kayittakiAd = if (kitap.has("title")) kitap.getString("title") else null,
                        ilkYayinYili = if (kitap.has("first_publish_year")) kitap.getInt("first_publish_year") else null,
                        sayfaSayisi = if (kitap.has("number_of_pages_median")) kitap.getInt("number_of_pages_median") else null,
                        baskiSayisi = if (kitap.has("edition_count")) kitap.getInt("edition_count") else null,
                        okurPuani = if (kitap.has("ratings_average")) kitap.getDouble("ratings_average") else null
                    )
                    kitapBilgileri[urun.id] = bilgi
                    bilgi
                }
            } catch (hata: Exception) {
                null // internet yok ya da site cevap vermedi
            }
        }
    }

    // frankfurter döviz kurları

    // kurları alıp dovizKurlari na koyuyor zaten alındıysa tekrar gitmiyor
    // sorun olursa null kalıyor ekran o zaman sadece lirayı gösteriyor
    suspend fun dovizKurlariniYukle() {
        if (dovizKurlari != null) return

        val kurlar = withContext(Dispatchers.IO) {
            try {
                // base=TRY 1 lira kaç dolar kaç euro onu veriyor
                val adres = "https://api.frankfurter.dev/v1/latest?base=TRY&symbols=USD,EUR"
                val cevap = JSONObject(internettenOku(adres))

                // cevap böyle geliyor { "base": "TRY", "date": "2026-12-04", "rates": { "EUR": 0.0181, "USD": 0.0196 } }
                val oranlar = cevap.getJSONObject("rates")
                val birLiraKacDolar = oranlar.getDouble("USD")
                val birLiraKacEuro = oranlar.getDouble("EUR")

                // bana tersi lazım 1 dolar kaç lira 1 / 0.0196 yaklaşık 51 lira
                DovizKurlari(
                    dolarKac = 1 / birLiraKacDolar,
                    euroKac = 1 / birLiraKacEuro,
                    tarih = cevap.getString("date")
                )
            } catch (hata: Exception) {
                null
            }
        }
        dovizKurlari = kurlar
    }

    // adresin cevabını yazı olarak okuyor iki api de bunu kullanıyor
    private fun internettenOku(adres: String): String {
        val baglanti = URL(adres).openConnection() as HttpURLConnection
        // 10 saniyede cevap gelmezse vazgeçiyor yoksa internet yavaşken sürekli bekliyor
        baglanti.connectTimeout = 10_000
        baglanti.readTimeout = 10_000
        // open library kullanan uygulamanın adını istiyor
        baglanti.setRequestProperty("User-Agent", "KitKaf/1.0 (Android ders projesi)")
        try {
            return baglanti.inputStream.bufferedReader().readText()
        } finally {
            baglanti.disconnect() // hata olsa bile bağlantıyı kapatıyor
        }
    }
}
