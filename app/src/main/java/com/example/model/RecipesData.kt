package com.example.model

import com.example.R
import com.example.data.GeminiApiService
import kotlin.math.roundToInt

data class RecipeCatalogItem(
    val id: String,
    val number: Int,
    val title: String,
    val ingredients: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val aiSteps: List<String> = emptyList(),
    val isFromAiChat: Boolean = false
)

object RecipesCatalog {

    val ALL_RECIPES: List<RecipeCatalogItem> = listOf(
        RecipeCatalogItem("recipe_01", 1, "Haşlanmış Yumurta", "2 yumurta, tuz, baharat", 140, 13, 1, 9),
        RecipeCatalogItem("recipe_02", 2, "Sebzeli Omlet", "2 yumurta, kapya biber, yeşil biber, lor, maydanoz, zeytinyağı", 180, 14, 5, 12),
        RecipeCatalogItem("recipe_03", 3, "Menemen", "2 yumurta, domates, yeşil biber, zeytinyağı, baharat", 195, 12, 9, 12),
        RecipeCatalogItem("recipe_04", 4, "Yulaf Lapası", "yulaf ezmesi, süt/su, tarçın, meyve, badem", 260, 10, 38, 7),
        RecipeCatalogItem("recipe_05", 5, "Yoğurtlu Yulaf", "yoğurt, yulaf, chia, muz, tarçın", 240, 12, 34, 6),
        RecipeCatalogItem("recipe_06", 6, "Muzlu Pankek (Yulaflı)", "muz, yumurta, öğütülmüş yulaf, süt, tarçın", 280, 11, 41, 8),
        RecipeCatalogItem("recipe_07", 7, "Avokadolu Yumurta", "avokado, 2 yumurta, limon, baharat", 250, 13, 7, 19),
        RecipeCatalogItem("recipe_08", 8, "Lorlu Biber Dolması", "dolmalık biber, lor peyniri, yeşillik, zeytinyağı", 160, 15, 9, 7),
        RecipeCatalogItem("recipe_09", 9, "Mercimek Çorbası", "kırmızı mercimek, soğan, havuç, zeytinyağı, kimyon", 110, 6, 15, 3),
        RecipeCatalogItem("recipe_10", 10, "Yayla Çorbası", "pirinç/bulgur, yoğurt, yumurta, tam buğday unu, nane", 120, 4, 16, 4),
        RecipeCatalogItem("recipe_11", 11, "Domates Çorbası", "domates, zeytinyağı, un, su, fesleğen", 85, 2, 12, 3),
        RecipeCatalogItem("recipe_12", 12, "Tarhana Çorbası", "ev tarhanası, zeytinyağı, sarımsak, su", 105, 3, 15, 3),
        RecipeCatalogItem("recipe_13", 13, "Izgara Tavuk Göğsü", "tavuk göğsü, kekik, karabiber, sarımsak tozu, zeytinyağı", 210, 38, 1, 5),
        RecipeCatalogItem("recipe_14", 14, "Tavuk Sote", "kuşbaşı tavuk, soğan, kapya biber, yeşil biber, domates", 240, 32, 9, 8),
        RecipeCatalogItem("recipe_15", 15, "Fırında Tavuk Baget", "tavuk baget, zeytinyağı, kekik, toz biber, sarımsak", 260, 28, 3, 15),
        RecipeCatalogItem("recipe_16", 16, "Tavuklu Salata", "ızgara tavuk, marul, roka, salatalık, çeri domates, zeytinyağı, limon", 290, 34, 10, 12),
        RecipeCatalogItem("recipe_17", 17, "Izgara Köfte", "yağsız dana kıyma, soğan, kimyon, karabiber, maydanoz", 230, 24, 4, 13),
        RecipeCatalogItem("recipe_18", 18, "Fırın Mücver", "kabak, yumurta, tam buğday unu, lor, dereotu", 160, 8, 18, 6),
        RecipeCatalogItem("recipe_19", 19, "Zeytinyağlı Taze Fasulye", "taze fasulye, soğan, domates, zeytinyağı, su", 120, 3, 13, 6),
        RecipeCatalogItem("recipe_20", 20, "Zeytinyağlı Barbunya", "barbunya, havuç, patates, soğan, domates, zeytinyağı", 210, 9, 28, 7),
        RecipeCatalogItem("recipe_21", 21, "Nohut Yemeği", "nohut, soğan, salça, zeytinyağı, baharat", 220, 10, 30, 6),
        RecipeCatalogItem("recipe_22", 22, "Kuru Fasulye", "kuru fasulye, soğan, salça, zeytinyağı, baharat", 230, 11, 32, 6),
        RecipeCatalogItem("recipe_23", 23, "Kıymalı Ispanak", "ıspanak, yağsız kıyma, soğan, salça, zeytinyağı", 215, 18, 8, 12),
        RecipeCatalogItem("recipe_24", 24, "Yoğurtlu Ispanak", "ıspanak, sarımsaklı yoğurt, zeytinyağı", 145, 8, 9, 8),
        RecipeCatalogItem("recipe_25", 25, "Fırın Kabak", "kabak, lor/yoğurt, dereotu, zeytinyağı", 135, 7, 10, 7),
        RecipeCatalogItem("recipe_26", 26, "Kapuska", "beyaz lahana, soğan, salça, zeytinyağı, baharat", 130, 4, 15, 6),
        RecipeCatalogItem("recipe_27", 27, "Karnabahar Graten", "karnabahar, süt, yumurta, peynir, baharat", 205, 12, 14, 11),
        RecipeCatalogItem("recipe_28", 28, "Kinoa Salatası", "kinoa, salatalık, domates, maydanoz, limon, zeytinyağı", 225, 8, 29, 8),
        RecipeCatalogItem("recipe_29", 29, "Bulgur Pilavı", "bulgur, tereyağı/zeytinyağı, biber, domates", 190, 6, 30, 5),
        RecipeCatalogItem("recipe_30", 30, "Karabuğday Pilavı", "karabuğday, soğan, et/sebze suyu, zeytinyağı", 185, 7, 29, 4),
        RecipeCatalogItem("recipe_31", 31, "Ton Balıklı Salata", "süzme ton balığı, marul, mısır, limon, zeytinyağı", 250, 27, 11, 10),
        RecipeCatalogItem("recipe_32", 32, "Fırın Somon", "somon fileto, limon, dereotu, zeytinyağı", 310, 30, 2, 20),
        RecipeCatalogItem("recipe_33", 33, "Uskumru Izgara", "uskumru, limon, defne/kekik, zeytinyağı", 275, 26, 1, 18),
        RecipeCatalogItem("recipe_34", 34, "Peynirli Sandviç", "tam buğday ekmek, beyaz/lor peynir, domates, salatalık", 260, 14, 30, 9),
        RecipeCatalogItem("recipe_35", 35, "Humus & Havuç", "nohut, tahin, limon, sarımsak, havuç çubukları", 215, 8, 22, 10),
        RecipeCatalogItem("recipe_36", 36, "Cacık & Ceviz", "yoğurt, salatalık, nane, ceviz", 150, 7, 8, 10),
        RecipeCatalogItem("recipe_37", 37, "Süzme Yoğurt Kasesi", "süzme yoğurt, ceviz/badem, tarçın", 195, 15, 9, 11),
        RecipeCatalogItem("recipe_38", 38, "Meyveli Smoothie", "süt/kefir, çilek/orman meyvesi, yarım muz", 180, 8, 28, 4),
        RecipeCatalogItem("recipe_39", 39, "Elmalı Tarçınlı Yulaf", "yulaf, elma, tarçın, süt/su", 235, 8, 39, 5),
        RecipeCatalogItem("recipe_40", 40, "Fırın Patates Dilimleri", "patates, zeytinyağı, kekik, biberiye", 195, 4, 29, 7),
        RecipeCatalogItem("recipe_41", 41, "Mercimek Köftesi", "kırmızı mercimek, ince bulgur, yeşil soğan, maydanoz, limon", 175, 8, 26, 4),
        RecipeCatalogItem("recipe_42", 42, "Çoban Salata", "domates, salatalık, biber, soğan, limon, zeytinyağı", 110, 2, 11, 6),
        RecipeCatalogItem("recipe_43", 43, "Akdeniz Yeşil Salata", "roka, marul, zeytin, beyaz peynir, limon, zeytinyağı", 185, 8, 8, 13),
        RecipeCatalogItem("recipe_44", 44, "Mantar Sote", "mantar, soğan, sarımsak, kekik, zeytinyağı", 125, 6, 8, 7),
        RecipeCatalogItem("recipe_45", 45, "Krep (Tam Buğday)", "tam buğday unu, yumurta, süt, az yağ", 190, 9, 25, 6),
        RecipeCatalogItem("recipe_46", 46, "Ev Yapımı Granola", "yulaf, kuruyemiş, çekirdek, az bal/hurma", 270, 7, 31, 13),
        RecipeCatalogItem("recipe_47", 47, "Kabak Çorbası", "kabak, patates, soğan, süt/su, dereotu", 95, 3, 14, 3),
        RecipeCatalogItem("recipe_48", 48, "Brokoli Çorbası", "brokoli, soğan, sarımsak, süt/su, baharat", 100, 5, 13, 3),
        RecipeCatalogItem("recipe_49", 49, "Hindi Sote", "hindi göğüs, biber, mantar, kekik, zeytinyağı", 215, 34, 6, 6),
        RecipeCatalogItem("recipe_50", 50, "Fırın Sebze Tepsisi", "kabak, patlıcan, biber, havuç, zeytinyağı, kekik", 175, 5, 22, 7)
    )

    fun drawableResForNumber(number: Int): Int? = when (number) {
        1 -> R.drawable.recipe_01
        2 -> R.drawable.recipe_02
        3 -> R.drawable.recipe_03
        4 -> R.drawable.recipe_04
        5 -> R.drawable.recipe_05
        6 -> R.drawable.recipe_06
        7 -> R.drawable.recipe_07
        8 -> R.drawable.recipe_08
        9 -> R.drawable.recipe_09
        10 -> R.drawable.recipe_10
        11 -> R.drawable.recipe_11
        12 -> R.drawable.recipe_12
        13 -> R.drawable.recipe_13
        14 -> R.drawable.recipe_14
        15 -> R.drawable.recipe_15
        16 -> R.drawable.recipe_16
        17 -> R.drawable.recipe_17
        18 -> R.drawable.recipe_18
        19 -> R.drawable.recipe_19
        20 -> R.drawable.recipe_20
        21 -> R.drawable.recipe_21
        22 -> R.drawable.recipe_22
        23 -> R.drawable.recipe_23
        24 -> R.drawable.recipe_24
        25 -> R.drawable.recipe_25
        26 -> R.drawable.recipe_26
        27 -> R.drawable.recipe_27
        28 -> R.drawable.recipe_28
        29 -> R.drawable.recipe_29
        30 -> R.drawable.recipe_30
        31 -> R.drawable.recipe_31
        32 -> R.drawable.recipe_32
        33 -> R.drawable.recipe_33
        34 -> R.drawable.recipe_34
        35 -> R.drawable.recipe_35
        36 -> R.drawable.recipe_36
        37 -> R.drawable.recipe_37
        38 -> R.drawable.recipe_38
        39 -> R.drawable.recipe_39
        40 -> R.drawable.recipe_40
        41 -> R.drawable.recipe_41
        42 -> R.drawable.recipe_42
        43 -> R.drawable.recipe_43
        44 -> R.drawable.recipe_44
        45 -> R.drawable.recipe_45
        46 -> R.drawable.recipe_46
        47 -> R.drawable.recipe_47
        48 -> R.drawable.recipe_48
        49 -> R.drawable.recipe_49
        50 -> R.drawable.recipe_50
        else -> null
    }

    /**
     * Generates clean, TTS-safe step-by-step instructions locally whenever
     * BYOK Gemini is absent or unreachable.
     */
    fun generateAiStepsLocally(item: RecipeCatalogItem): List<String> {
        val t = item.title.lowercase()
        val steps = when {
            t.contains("çorba") -> listOf(
                "Ana malzemeleri temizleyip doğra ve tencereye çok az zeytinyağı ile al.",
                "Orta ateşte birkaç dakika hafifçe çevirerek kokusunu çıkar.",
                "Sıcak su veya sebze suyunu ekleyip kapağını kapat ve yumuşayana kadar pişir.",
                "İstersen el blenderı ile pürüzsüz hale getir, baharatlarını ekleyip sıcak servis et."
            )
            t.contains("salata") -> listOf(
                "Yeşillikleri ve sebzeleri bol suyla yıkayıp iyice süzdür.",
                "Tüm malzemeleri lokmalık parçalar halinde geniş bir kaseye al.",
                "Protein kaynağı varsa üzerine ekleyip dengeli dağıt.",
                "Limon ve çok az zeytinyağı ile soslayıp bekletmeden tüket."
            )
            t.contains("yulaf") || t.contains("granola") -> listOf(
                "Yulafı ve kuru malzemeleri ölçüye göre küçük bir tencere veya kasede buluştur.",
                "Süt veya su ekleyerek kıvam alana kadar kısık ateşte karıştır ya da fırında hafifçe kızart.",
                "Tarçın ve meyve gibi doğal aroma vericileri ekle.",
                "Ilındığında dengeli bir öğün olarak servis et."
            )
            t.contains("yumurta") || t.contains("omlet") || t.contains("menemen") -> listOf(
                "Sebzeleri ince doğrayıp tavayı çok az zeytinyağı ile orta ateşte ısıt.",
                "Sebzeler yumuşadığında yumurtaları ekle veya haşlama tercihinde kaynar suda yaklaşık sekiz dakika tut.",
                "İstediğin kıvama gelene kadar kısık ateşte pişir.",
                "Tuz ve baharatlarla tatlandırıp sıcak şekilde tüket."
            )
            t.contains("somon") || t.contains("uskumru") || t.contains("fırın") -> listOf(
                "Fırını önceden 190 dereceye ısıt ve tepsiye pişirme kağıdı ser.",
                "Ana malzemeyi (${item.ingredients}) fırın tepsisine düzenli yerleştir.",
                "Üzerine çok az zeytinyağı, limon ve baharat gezdir.",
                "İçi sulu, dışı hafif kızarık olana kadar yaklaşık yirmi yirmi beş dakika pişir."
            )
            t.contains("smoothie") -> listOf(
                "Meyveleri yıkayıp doğrayarak karıştırıcı haznesine al.",
                "Süt veya kefiri ekleyip pürüzsüz olana kadar yüksek devirde çek.",
                "İsteğe göre soğuk servis için birkaç dakika beklet veya hemen iç."
            )
            else -> listOf(
                "Hazırlık aşamasında tüm malzemeleri (${item.ingredients}) ölçülü şekilde hazırla.",
                "Tava veya tencereyi orta ateşte ısıtıp malzemeleri sırasıyla ekle.",
                "Lezzetin bütünleşmesi için kontrollü şekilde karıştırarak pişir.",
                "Tabakladıktan sonra baharat veya limon dokunuşu ile dengeli porsiyon halinde tüket."
            )
        }
        return steps.map { GeminiApiService.cleanForTts(it) }
    }

    data class ExtractedRecipeDraft(
        val title: String,
        val needsManualTitle: Boolean,
        val ingredients: String,
        val calories: Int,
        val proteinG: Int,
        val carbsG: Int,
        val fatG: Int,
        val steps: List<String>
    )

    private val FILLER_TITLE_PREFIXES = listOf(
        "merhaba", "selam", "harika", "elbette", "tabii", "tabi", "işte", "bugün",
        "sana", "senin", "lütfen", "nasıl", "bu tarif", "bu yemek", "yerel", "evet",
        "afiyet", "güzel", "pratik bir", "kolay bir", "dengeli bir"
    )

    /**
     * Generates a clean, TTS-safe coaching reply with steps & a practical tip for any dish.
     */
    fun generateCoachTipLocally(item: RecipeCatalogItem): String {
        val steps = generateAiStepsLocally(item)
        val joinedSteps = steps.mapIndexed { idx, s -> "${idx + 1}. $s" }.joinToString(" ")
        val tip = when {
            item.proteinG >= 24 -> "Püf noktası: Protein kaynağını yüksek ateşte kısa mühürleyip ardından kısık ateşte pişirirsen içi sulu ve yumuşak kalır."
            item.title.lowercase().contains("menemen") -> "Püf noktası: Menemende domatesin suyunu biraz çektirip yumurtayı en son ekle ve çok fazla karıştırmadan kısık ateşte bağla."
            item.title.lowercase().contains("çorba") -> "Püf noktası: Baharatları ocaktan almadan hemen önce eklersen aroma çok daha canlı kalır."
            item.title.lowercase().contains("salata") -> "Püf noktası: Zeytinyağı ve limonu servisten hemen önce ekleyerek yeşilliklerin diri kalmasını sağla."
            item.title.lowercase().contains("yulaf") -> "Püf noktası: Tarçın ve meyveyi pişirme bittikten sonra eklersen doğal tatlılık daha belirgin olur."
            else -> "Püf noktası: Yağı kontrollü kullanıp baharat ve limon dokunuşu ile lezzeti artırabilirsin."
        }
        return GeminiApiService.cleanForTts(
            "${item.title} için malzemeler ${item.ingredients}. Yaklaşık ${item.calories} kcal ve ${item.proteinG} g protein içerir. Yapılışı: $joinedSteps $tip"
        )
    }

    /**
     * Checks if an AI chat message likely contains a recipe or meal suggestion
     * that can be extracted and saved directly into Favorites.
     */
    fun looksLikeRecipeMessage(text: String): Boolean {
        val lower = text.lowercase()
        val hits = listOf(
            "malzeme", "tarif", "kalori", "kcal", "protein",
            "hazırla", "pişir", "karıştır", "fırın", "ingredient", "recipe"
        ).count { lower.contains(it) }
        return hits >= 2 && text.length >= 45
    }

    /**
     * Extracts a validated draft from an AI chat message.
     * Sets needsManualTitle = true whenever a real dish name cannot be extracted reliably.
     */
    fun extractRecipeDraft(text: String): ExtractedRecipeDraft {
        val cleanLines = text.lines()
            .map { GeminiApiService.cleanForTts(it).trim() }
            .filter { it.isNotBlank() }

        // 1. Check explicit label prefix (Tarif:, Yemek:, Başlık:, Öneri:, Recipe:, Dish:)
        val labeledMatch = Regex(
            """(?im)^(?:tarif|yemek|başlık|öneri|recipe|dish)\s*:\s*(.{3,48})$"""
        ).find(text)?.groupValues?.getOrNull(1)
            ?.let { GeminiApiService.cleanForTts(it).trim().trimEnd('.', ':') }

        // 2. Check if message mentions a known catalog recipe title
        val lowerAll = text.lowercase()
        val knownMatch = ALL_RECIPES
            .sortedByDescending { it.title.length }
            .firstOrNull { lowerAll.contains(it.title.lowercase()) }
            ?.title

        // 3. Check short first line if it does not look like a greeting/filler sentence
        val firstCandidate = cleanLines.firstOrNull()?.trimEnd('.', ':')?.trim()
        val firstLineValid = firstCandidate != null &&
            firstCandidate.length in 3..42 &&
            !firstCandidate.contains("?") &&
            !firstCandidate.contains("!") &&
            !firstCandidate.contains(",") &&
            !firstCandidate.lowercase().startsWith("malzeme") &&
            !firstCandidate.lowercase().startsWith("yaklaşık") &&
            !firstCandidate.lowercase().contains("kcal") &&
            !firstCandidate.lowercase().contains("kalori") &&
            !firstCandidate.lowercase().contains("protein") &&
            !firstCandidate.lowercase().contains("hazırla") &&
            !firstCandidate.lowercase().contains("pişir") &&
            !firstCandidate.lowercase().contains("karıştır") &&
            FILLER_TITLE_PREFIXES.none { firstCandidate.lowercase().startsWith(it) } &&
            firstCandidate.split(" ").size <= 5

        val detectedTitle = when {
            !labeledMatch.isNullOrBlank() -> labeledMatch
            !knownMatch.isNullOrBlank() -> knownMatch
            firstLineValid && firstCandidate != null -> firstCandidate
            else -> ""
        }

        val kcalMatch = Regex("""(\d{2,4})\s*(kcal|kalori)""", RegexOption.IGNORE_CASE).find(text)
        val calories = kcalMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(60, 1500) ?: 240

        val proteinMatch = Regex("""(\d{1,3})\s*(g|gr)?\s*protein""", RegexOption.IGNORE_CASE).find(text)
            ?: Regex("""protein\s*:?\s*(\d{1,3})""", RegexOption.IGNORE_CASE).find(text)
        val proteinG = proteinMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(2, 120)
            ?: (calories * 0.25f / 4f).roundToInt().coerceAtLeast(8)

        val carbMatch = Regex("""(\d{1,3})\s*(?:g|gr)?\s*karb\w*""", RegexOption.IGNORE_CASE).find(text)
            ?: Regex("""karb\w*\s*:?\s*(\d{1,3})""", RegexOption.IGNORE_CASE).find(text)
        val fatMatch = Regex("""(\d{1,3})\s*(?:g|gr)?\s*yağ""", RegexOption.IGNORE_CASE).find(text)
            ?: Regex("""yağ\s*:?\s*(\d{1,3})""", RegexOption.IGNORE_CASE).find(text)

        val remainingCal = (calories - proteinG * 4).coerceAtLeast(40)
        val carbsG = carbMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 180)
            ?: ((remainingCal * 0.55f) / 4f).roundToInt().coerceAtLeast(4)
        val fatG = fatMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 90)
            ?: ((remainingCal * 0.45f) / 9f).roundToInt().coerceAtLeast(3)

        val ingredientLine = cleanLines.firstOrNull {
            it.lowercase().contains("malzeme") || it.contains(",")
        }?.replace(Regex("""(?i)malzemeler\s*:?"""), "")?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: "Belirtilmedi"

        val steps = cleanLines.drop(if (firstLineValid) 1 else 0).take(6).ifEmpty {
            listOf(GeminiApiService.cleanForTts(text.take(220)))
        }

        return ExtractedRecipeDraft(
            title = detectedTitle,
            needsManualTitle = detectedTitle.isBlank(),
            ingredients = ingredientLine,
            calories = calories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            steps = steps
        )
    }

    /**
     * Extracts a structured recipe entry from an AI chat message.
     * Note: UI callers should prefer extractRecipeDraft so nameless messages prompt for a title.
     */
    fun extractRecipeFromChatMessage(text: String, manualTitleOverride: String? = null): RecipeCatalogItem {
        val draft = extractRecipeDraft(text)
        val safeTitle = manualTitleOverride?.trim()?.takeIf { it.isNotBlank() }
            ?: draft.title.takeIf { it.isNotBlank() }
            ?: ""
        val id = "ai_${System.currentTimeMillis()}"
        return RecipeCatalogItem(
            id = id,
            number = 0,
            title = safeTitle.ifBlank { "Özel Tarif" },
            ingredients = draft.ingredients,
            calories = draft.calories,
            proteinG = draft.proteinG,
            carbsG = draft.carbsG,
            fatG = draft.fatG,
            aiSteps = draft.steps,
            isFromAiChat = true
        )
    }
}
