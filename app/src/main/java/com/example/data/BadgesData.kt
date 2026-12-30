package com.example.data

import com.example.R

enum class BadgeCategory(val labelTr: String, val labelEn: String) {
    ALL("Tümü", "All"),
    MEAL("Yemek", "Meals"),
    SPORT("Spor", "Fitness"),
    FASTING("Oruç", "Fasting"),
    WATER("Su", "Water"),
    WEIGHT("Kilo", "Weight"),
    STREAK("Seri", "Streak"),
    COACH("Koç", "Coach"),
    SPECIAL("Özel", "Special")
}

data class BadgeDefinition(
    val id: Int,
    val title: String,
    val shortDesc: String,
    val condition: String,
    val category: BadgeCategory,
    val drawableResId: Int? = null,
    val mediaSlot: String = "badge_slot_$id"
)

object BadgesCatalog {
    val ALL_BADGES: List<BadgeDefinition> = listOf(
        // 1-8: Yemek
        BadgeDefinition(1, "İlk Lokma", "İlk yemeği işaretle", "İlk yemeği günlük listeye ekleyip Yedim işaretlemek.", BadgeCategory.MEAL),
        BadgeDefinition(2, "Etiket Kaşifi", "İlk etiket taraması", "İlk ürün etiketini okutmak.", BadgeCategory.MEAL),
        BadgeDefinition(3, "Makro Ustası", "Dengeli makro günü", "Tek günde karbonhidrat, protein ve yağ hedeflerine yaklaşmak.", BadgeCategory.MEAL),
        BadgeDefinition(4, "Protein Odaklı", "Protein hedefi tamam", "Tek günde protein hedefine ulaşmak.", BadgeCategory.MEAL),
        BadgeDefinition(5, "Hafif Öğün", "400 kcal altı öğün", "400 kcal altı dengeli bir öğün kaydetmek.", BadgeCategory.MEAL),
        BadgeDefinition(6, "Temiz Liste", "10 farklı yemek", "10 farklı yemek kaydı oluşturmak.", BadgeCategory.MEAL),
        BadgeDefinition(7, "Etiket Koleksiyoncusu", "25 etiket taraması", "25 farklı etiket taraması yapmak.", BadgeCategory.MEAL),
        BadgeDefinition(8, "Denge Koruyucu", "5 gün hedef bandında", "5 gün üst üste hedef kalori bandında kalmak.", BadgeCategory.MEAL),

        // 9-14: Spor
        BadgeDefinition(9, "İlk Adım", "İlk spor kaydı", "İlk spor veya hareket kaydını girmek.", BadgeCategory.SPORT),
        BadgeDefinition(10, "1000 Kalori Yakma", "Toplam 1000 kcal", "Toplamda 1000 kcal spor kalorisi yakmak.", BadgeCategory.SPORT),
        BadgeDefinition(11, "5000 Kalori Yakma", "Toplam 5000 kcal", "Toplamda 5000 kcal spor kalorisi yakmak.", BadgeCategory.SPORT),
        BadgeDefinition(12, "Tempo Artışı", "400 kcal üzeri seans", "Tek seansta 400 kcal üzeri spor yapmak.", BadgeCategory.SPORT),
        BadgeDefinition(13, "Hareket Haftası", "Haftada 5 gün spor", "7 gün içinde en az 5 gün spor kaydetmek.", BadgeCategory.SPORT),
        BadgeDefinition(14, "Düşüm Stratejisi", "10 kez kalori düşümü", "Spor kalorisini günlük net kaloriden 10 kez düşürmek.", BadgeCategory.SPORT),

        // 15-20: Oruç
        BadgeDefinition(15, "İlk Oruç", "İlk orucu tamamla", "İlk oruç seansını başlatıp tamamlamak.", BadgeCategory.FASTING),
        BadgeDefinition(16, "16 Saatlik Ritm", "16:8 veya 16:9 oruç", "16:8 veya 16:9 oruç planını eksiksiz bitirmek.", BadgeCategory.FASTING),
        BadgeDefinition(17, "18 Saatlik Odak", "18 saatlik oruç", "18 saatlik oruç penceresini tamamlamak.", BadgeCategory.FASTING),
        BadgeDefinition(18, "24 Saatlik Oruç", "24 saat kesintisiz", "Kesintisiz 24 saatlik orucu tamamlamak.", BadgeCategory.FASTING),
        BadgeDefinition(19, "Gece Disiplini", "5 gün son yemek saati", "Son yemek saatine 5 gün üst üste uymak.", BadgeCategory.FASTING),
        BadgeDefinition(20, "Oruç Zinciri", "10 oruç seansı", "10 oruç seansını başarıyla bitirmek.", BadgeCategory.FASTING),

        // 21-25: Su (extracted from attached sprite sheet)
        BadgeDefinition(21, "İlk Yudum", "İlk bardağını kaydet", "Günlük su takibinde ilk bardağı işaretlemek.", BadgeCategory.WATER, R.drawable.badge_21),
        BadgeDefinition(22, "Hedef Tamam", "Günlük su hedefine ulaş", "Kendi belirlediğin günlük su ml hedefine ilk kez ulaşmak.", BadgeCategory.WATER, R.drawable.badge_22),
        BadgeDefinition(23, "Hidrasyon Serisi", "3 gün üst üste su hedefi", "3 gün üst üste su hedefine ulaşmak.", BadgeCategory.WATER, R.drawable.badge_23),
        BadgeDefinition(24, "Okyanus Disiplini", "14 gün su hedefi tuttur", "14 gün su hedefine ulaşmak.", BadgeCategory.WATER, R.drawable.badge_24),
        BadgeDefinition(25, "Akıllı Hatırlatıcı", "7 gün hatırlatıcı takibi", "Su hatırlatıcısını aktif edip 7 gün aksatmamak.", BadgeCategory.WATER, R.drawable.badge_25),

        // 26-30: Kilo (extracted from attached sprite sheet)
        BadgeDefinition(26, "Tartı Başlangıcı", "İlk kilo kaydını gir", "İlk kilo kaydını girmek.", BadgeCategory.WEIGHT, R.drawable.badge_26),
        BadgeDefinition(27, "Grafik Canlandı", "5 farklı kilo ölçümü", "Kilo grafiğinde en az 5 farklı ölçüm biriktirmek.", BadgeCategory.WEIGHT, R.drawable.badge_27),
        BadgeDefinition(28, "İlk İniş", "Hedef yönünde 1 kg", "Hedef yönünde ilk 1 kg değişimi kaydetmek.", BadgeCategory.WEIGHT, R.drawable.badge_28),
        BadgeDefinition(29, "Dönüm Noktası", "Yolun yarısına ulaş", "Hedef kiloya giden yolun yarısına ulaşmak.", BadgeCategory.WEIGHT, R.drawable.badge_29),
        BadgeDefinition(30, "İstikrarlı Tartı", "4 hafta düzenli ölçüm", "4 hafta boyunca her hafta kilo girmek.", BadgeCategory.WEIGHT, R.drawable.badge_30),

        // 31-35: Seri (extracted from attached sprite sheet)
        BadgeDefinition(31, "3 Gün Serisi", "3 gün üst üste kullanım", "Uygulamayı 3 gün üst üste açıp kullanmak.", BadgeCategory.STREAK, R.drawable.badge_31),
        BadgeDefinition(32, "7 Gün Serisi", "7 günlük kesintisiz seri", "7 günlük kesintisiz seriye ulaşmak.", BadgeCategory.STREAK, R.drawable.badge_32),
        BadgeDefinition(33, "14 Gün Serisi", "14 günlük kesintisiz seri", "14 günlük kesintisiz seriye ulaşmak.", BadgeCategory.STREAK, R.drawable.badge_33),
        BadgeDefinition(34, "30 Gün Serisi", "30 günlük büyük seri", "30 günlük kesintisiz seriye ulaşmak.", BadgeCategory.STREAK, R.drawable.badge_34),
        BadgeDefinition(35, "100 Gün Efsanesi", "100 günlük efsanevi seri", "100 günlük kesintisiz seriye ulaşmak.", BadgeCategory.STREAK, R.drawable.badge_35),

        // 36-38: Koç (extracted from attached sprite sheet)
        BadgeDefinition(36, "İlk Sohbet", "Koç AI ile ilk danışma", "Koç AI ile ilk danışmayı yapmak.", BadgeCategory.COACH, R.drawable.badge_36),
        BadgeDefinition(37, "Akıllı Revizyon", "Koç önerisiyle hedef güncelle", "Koç önerisine göre öğün veya hedef güncellemek.", BadgeCategory.COACH, R.drawable.badge_37),
        BadgeDefinition(38, "Haftalık Özet", "Haftalık değerlendirme", "Koç ile haftalık değerlendirmeyi tamamlamak.", BadgeCategory.COACH, R.drawable.badge_38),

        // 39-40: Özel (extracted from attached sprite sheet)
        BadgeDefinition(39, "Kendi Planım", "Özel hedef ve oruç tanımla", "Özel hedef kalori ve oruç saati tanımlamak.", BadgeCategory.SPECIAL, R.drawable.badge_39),
        BadgeDefinition(40, "F Kalori Ustası", "25 ve üzeri rozet kazan", "En az 25 rozet açarak koleksiyonu üst seviyeye taşımak.", BadgeCategory.SPECIAL, R.drawable.badge_40),

        // 41-60: Yeni 20 Rozet (F Gallery Genişletmesi)
        BadgeDefinition(41, "İlk 7 Gün Zinciri", "7 gün program zinciri", "Program tablosunda 7 günlük zinciri tamamlamak.", BadgeCategory.STREAK),
        BadgeDefinition(42, "Erken Kapatmada Dürüstlük", "Gerçek süreyi kaydet", "Antrenmanı erken bitirdiğinde yalnızca yaptığın süreyi kaydetmek.", BadgeCategory.SPORT),
        BadgeDefinition(43, "4 Dakika Plank Sabrı", "Toplam 4 dk plank", "Plank hareketinde toplamda 4 dakikayı tamamlamak.", BadgeCategory.SPORT),
        BadgeDefinition(44, "Oruç Penceresi Sadakati", "5 kez pencereye uy", "5 kez belirlediğin oruç penceresine sadık kalmak.", BadgeCategory.FASTING),
        BadgeDefinition(45, "Su Sınırı Aşımı", "Hedef üzeri serbest su", "Günlük su hedefini aşarak serbest su kaydı eklemek.", BadgeCategory.WATER),
        BadgeDefinition(46, "Çok Dilli Seri", "Farklı dil deneyimi", "Uygulamayı en az 2 farklı dilde deneyimlemek.", BadgeCategory.SPECIAL),
        BadgeDefinition(47, "Hafta Sonu Dinlenme Ustası", "Dinlenme gününe sadakat", "Programındaki dinlenme gününü bilinçli şekilde korumak.", BadgeCategory.STREAK),
        BadgeDefinition(48, "Bench Press Formu", "Bench Press seansı", "Bench Press veya varyasyonlarından birini tamamlamak.", BadgeCategory.SPORT),
        BadgeDefinition(49, "Squat Maratonu", "3 Squat seansı", "Squat hareketini 3 farklı seansta tamamlamak.", BadgeCategory.SPORT),
        BadgeDefinition(50, "Kalori Hedefi Kilidi", "Otomatik kalori tiki", "Günlük kalori hedefini otomatik doldurarak kilitlemek.", BadgeCategory.MEAL),
        BadgeDefinition(51, "Sıfır Manuel İşaretleme", "Dürüst otomatik gün", "Günü tamamen otomatik takip kurallarıyla kapatmak.", BadgeCategory.SPECIAL),
        BadgeDefinition(52, "İlk BYOK Bağlantısı", "API anahtarı doğrulandı", "Kendi Gemini API anahtarını test edip bağlamak.", BadgeCategory.COACH),
        BadgeDefinition(53, "JSON Yedek Koruyucu", "İlk JSON yedeklemesi", "Verilerini JSON yedeği olarak dışa aktarmak.", BadgeCategory.SPECIAL),
        BadgeDefinition(54, "Gece Yarısı X Kilidi", "Geçmiş gün kuralı", "Geçen günün X kilidiyle korunduğunu takip edip bugüne odaklanmak.", BadgeCategory.STREAK),
        BadgeDefinition(55, "Sabah Rutini", "Sabah 10 öncesi kayıt", "Saat 10:00 öncesi ilk öğün veya su kaydını girmek.", BadgeCategory.MEAL),
        BadgeDefinition(56, "Akşam Dengesi", "Akşam hedef kontrolü", "Akşam saatlerinde kalori hedef bandını dengede tutmak.", BadgeCategory.MEAL),
        BadgeDefinition(57, "30 Günlük Tablo", "30 günlük görünüm", "Program ekranında 30 günlük takip tablosunu incelemek.", BadgeCategory.SPECIAL),
        BadgeDefinition(58, "360 Açı İnceleme", "3B manken açıları", "3B spor mankenini farklı açılardan döndürerek incelemek.", BadgeCategory.SPORT),
        BadgeDefinition(59, "Tekrar Yok Serisi", "Çeşitli akış tamamlama", "Art arda aynı hareket olmadan planlanan seansı tamamlamak.", BadgeCategory.SPORT),
        BadgeDefinition(60, "Ay Sonu Tamamlama", "Aylık yüksek istikrar", "Aylık programda en az 20 aktif günü başarıyla tamamlamak.", BadgeCategory.SPECIAL)
    )

    fun byId(id: Int): BadgeDefinition? = ALL_BADGES.firstOrNull { it.id == id }
}
