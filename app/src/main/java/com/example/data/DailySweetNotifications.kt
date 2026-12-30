package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Pool of 30 short, sweet, completely symbol-free Turkish daily notification messages.
 * Contains zero asterisks, hashes, underscores, slashes, bullets, backticks, or emojis.
 */
object DailySweetNotifications {
    val POOL: List<String> = listOf(
        "Bugün bir bardak ılık suyla başlamak iyi gelir.",
        "Hava nasıl olursa olsun sofranda sıcacık bir huzur olsun.",
        "Dolabındaki taze malzemeler küçük bir sürpriz bekliyor olabilir.",
        "Kendine bugün biraz daha nazik davranmayı unutma.",
        "Mutfaktan gelen güzel bir koku bütün günü değiştirebilir.",
        "Su içmeyi unutma, bedenin bunu sessizce sever.",
        "Bugün sevdiğin bir meyveye yer açabilirsin.",
        "Dışarısı serin olabilir, sıcak bir çorba iyi gidebilir.",
        "Küçük bir yürüyüş ve derin bir nefes zihni tazeler.",
        "Bugün tabağını biraz daha renkli hazırlamaya ne dersin.",
        "Hafif bir akşam öğünü geceyi daha rahat geçirmeni sağlar.",
        "Kahveni içerken kısa bir mola verip dinlenmeyi hak ettin.",
        "Yağmurlu bir günse evde mis gibi bir çay güzel eşlik eder.",
        "Güneşli havalar enerji verir, biraz gün ışığı almayı unutma.",
        "Alışveriş listeni gözden geçirmek mutfağını kolaylaştırır.",
        "Bugün acele etmeden, tadını çıkararak yemek yemeyi dene.",
        "Dolaptaki birkaç malzemeyle bile nefis bir tabak çıkabilir.",
        "Düzenli su tüketimi gün boyu enerjini dengede tutar.",
        "Taze sebzeler sofraya hem canlılık hem hafiflik katar.",
        "Kendine küçük bir iyilik yap ve bugün biraz erken dinlen.",
        "Sevdiklerinle paylaşılan basit bir öğün her şeyden güzeldir.",
        "Hava değiştiğinde mevsime uygun beslenmek iyi hissettirir.",
        "Bugün yeni bir baharat deneyip tadını keşfedebilirsin.",
        "Kısa bir esneme hareketi omuzlarındaki yorgunluğu hafifletir.",
        "Mutfakta küçük hazırlıklar yarınki işini çok kolaylaştırır.",
        "Bugün şekeri biraz azaltıp meyvenin doğal tadına şans ver.",
        "Rüzgarlı havada evde sıcak bir içecek insana iyi gelir.",
        "Gün içinde kendini yorgun hissedersen bir bardak su iyi bir başlangıçtır.",
        "Küçük ve sürdürülebilir alışkanlıklar büyük fark yaratır.",
        "Bugün de buradayım, ihtiyacın olduğunda sohbet etmeye hazırım."
    )

    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /**
     * Picks a random message index different from yesterday's index when possible.
     */
    fun pickRandomIndex(previousIndex: Int): Int {
        if (POOL.size <= 1) return 0
        var candidate = Random.nextInt(POOL.size)
        if (candidate == previousIndex) {
            candidate = (candidate + 1) % POOL.size
        }
        return candidate
    }
}
