package com.nceyda1.kitkaf.data

// uygulamanın ilk 14 ürünü admin panelde örnek ürünleri yükle butonuna basınca firestorea yazılıyor
// ödevde her tabloda en az 10 kayıt istendiği için ekledim
// id ler sabit olduğu için butona iki kere basılsa da ürünler çoğalmıyor üstüne yazılıyor

val ornekKitaplar = listOf(
    Urun("suc-ve-ceza", "Suç ve Ceza", "Dostoyevski",
        "Yoksul bir öğrenci olan Raskolnikov'un işlediği cinayetten sonra yaşadığı vicdan azabını anlatan klasik roman.",
        KATEGORI_KITAP, 50.0, 5, true, "img"),
    Urun("simyaci", "Simyacı", "Paulo Coelho",
        "Endülüslü çoban Santiago'nun bir hazineyi bulmak için çıktığı ve kendini keşfettiği yolculuğun hikâyesi.",
        KATEGORI_KITAP, 45.0, 5, true, "img_2"),
    Urun("uzuntu-kapini-caldiginda", "Üzüntü Kapını Çaldığında", "Eva Eland",
        "Çocuklara üzüntü duygusunu tanımayı ve onunla birlikte yaşamayı anlatan resimli kitap.",
        KATEGORI_KITAP, 45.0, 5, true, "img_1"),
    Urun("donusum", "Dönüşüm", "Franz Kafka",
        "Bir sabah dev bir böceğe dönüşmüş olarak uyanan Gregor Samsa'nın ve ailesinin hikâyesi.",
        KATEGORI_KITAP, 40.0, 5, true, "img_4"),
    Urun("hayvan-ciftligi", "Hayvan Çiftliği", "George Orwell",
        "Sahibine başkaldıran çiftlik hayvanlarının kurduğu düzenin zamanla nasıl bozulduğunu anlatan roman.",
        KATEGORI_KITAP, 40.0, 5, true, "img_5"),
    Urun("tutunamayanlar", "Tutunamayanlar", "Oğuz Atay",
        "Turgut Özben'in, hayatını kaybeden arkadaşı Selim Işık'ın izini sürerken kendini sorguladığı roman.",
        KATEGORI_KITAP, 45.0, 5, true, "img_6"),
    Urun("kurk-mantolu-madonna", "Kürk Mantolu Madonna", "Sabahattin Ali",
        "Raif Efendi'nin defterinden, Berlin'de tanıştığı Maria Puder'e duyduğu aşkın hikâyesi.",
        KATEGORI_KITAP, 45.0, 5, true, "img_7")
)

// kahvelerde kartta görünen ad ile sepete giden ad aynı
val ornekKahveler = listOf(
    Urun("latte", "Latte", "", "Espresso ve sıcak süt", KATEGORI_KAHVE, 95.0, 50, true, "img_8"),
    Urun("americano", "Americano", "", "Espresso ve sıcak su", KATEGORI_KAHVE, 85.0, 50, true, "img_9"),
    Urun("filtre-kahve", "Filtre Kahve", "", "Öğütülmüş kahve çekirdeği ve sıcak su", KATEGORI_KAHVE, 80.0, 50, true, "img_10"),
    Urun("cay", "Çay", "", "Taze demlenmiş siyah çay", KATEGORI_KAHVE, 40.0, 50, true, "img_11"),
    Urun("iced-americano", "Iced Americano", "", "Espresso üzerine su ve buz", KATEGORI_KAHVE, 90.0, 50, true, "img_12"),
    Urun("iced-latte", "Iced Latte", "", "Espresso üstüne süt ve buz", KATEGORI_KAHVE, 95.0, 50, true, "img_13"),
    Urun("matcha", "Matcha", "", "Yeşil çay ve süt", KATEGORI_KAHVE, 95.0, 50, true, "img_14")
)
