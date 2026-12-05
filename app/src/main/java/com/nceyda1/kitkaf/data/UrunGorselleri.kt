package com.nceyda1.kitkaf.data

import androidx.annotation.DrawableRes
import com.nceyda1.kitkaf.R

// ürün fotoğrafları uygulamanın içinde res/drawable da duruyor
// firestorea resmin sadece adını yazıyorum mesela img_2 bu liste adı resme çeviriyor
// firebase storage ücretli olduğu için böyle yaptım admin yeni ürün eklerken resmi buradan seçiyor
val urunGorselleri: Map<String, Int> = linkedMapOf(
    "img" to R.drawable.img,
    "img_1" to R.drawable.img_1,
    "img_2" to R.drawable.img_2,
    "img_4" to R.drawable.img_4,
    "img_5" to R.drawable.img_5,
    "img_6" to R.drawable.img_6,
    "img_7" to R.drawable.img_7,
    "img_8" to R.drawable.img_8,
    "img_9" to R.drawable.img_9,
    "img_10" to R.drawable.img_10,
    "img_11" to R.drawable.img_11,
    "img_12" to R.drawable.img_12,
    "img_13" to R.drawable.img_13,
    "img_14" to R.drawable.img_14
)

// resmin adından resmi buluyor ad listede yoksa uygulama çökmesin diye kitap ikonu gösteriyor
@DrawableRes
fun gorselBul(gorselAdi: String): Int {
    return urunGorselleri[gorselAdi] ?: R.drawable.baseline_menu_book_24
}
